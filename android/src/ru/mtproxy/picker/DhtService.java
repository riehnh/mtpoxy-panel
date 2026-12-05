package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;import com.sun.jna.*;import java.io.*;import java.net.*;import java.nio.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.concurrent.*;import org.json.*;

/** Native DHTNet runs in its own process. It never falls back to direct networking. */
public final class DhtService extends Service {
 static final String START="yoxy.DHT.START",STOP="yoxy.DHT.STOP",CHECK="yoxy.DHT.CHECK",QUERY="yoxy.DHT.QUERY",STATE="yoxy.DHT.STATE";
 public interface Core extends Library {int yoxy_dht_start_v2(String root,String bootstrap,String stun,String turn,String user,String password,String realm,int port);String yoxy_dht_status();void yoxy_dht_network_changed();String yoxy_dht_error();int yoxy_dht_channels();long yoxy_dht_rx();long yoxy_dht_tx();}
 final ExecutorService worker=Executors.newSingleThreadExecutor();final Handler main=new Handler(Looper.getMainLooper());Core core;boolean starting,ready,probing;String detail="DHTNet остановлен";
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){String a=i==null?QUERY:i.getAction();if(STOP.equals(a)){finish();return START_NOT_STICKY;}if(QUERY.equals(a)){send();if(core==null&&!starting)stopSelf();return START_NOT_STICKY;}if(CHECK.equals(a)){if(core==null){send();stopSelf();}else if(!probing){probing=true;worker.execute(this::probe);}else send();return START_NOT_STICKY;}if(START.equals(a)&&core!=null){if(!probing){probing=true;worker.execute(this::probe);}send();return START_NOT_STICKY;}if(!START.equals(a)||starting){send();return START_NOT_STICKY;}
 starting=true;detail="Запускаем DHTNet…";foreground();send();worker.execute(()->{try{
  JSONObject c=new JSONObject(new String(Files.readAllBytes(new File(getFilesDir(),"dhtnet-config.json").toPath()),StandardCharsets.UTF_8));
  if(!"yoxy-dhtnet-v1".equals(c.getString("format")))throw new IOException("Неверный формат подключения");
  File root=new File(getFilesDir(),"dhtnet");root.mkdirs();
  String[][] keys={{"certificate","client.crt"},{"private_key","client.pem"},{"server_certificate","server.crt"}};
  for(String[] k:keys)Files.write(new File(root,k[1]).toPath(),c.getString(k[0]).getBytes(StandardCharsets.UTF_8));
  System.setProperty("jna.nosys","true");core=Native.load(new File(getApplicationInfo().nativeLibraryDir,"libyoxydht.so").getAbsolutePath(),Core.class);
  if(core.yoxy_dht_start_v2(root.getAbsolutePath(),c.getString("bootstrap"),c.getString("stun"),c.getString("turn"),c.getString("turn_user"),c.getString("turn_password"),c.getString("turn_realm"),1084)!=0)throw new IOException(core.yoxy_dht_error());
  starting=false;detail="DHTNet запущен. Проверяем ответ Telegram…";send();probe();
 }catch(Throwable e){starting=false;ready=false;detail="DHTNet: "+e.getClass().getSimpleName()+" · "+e.getMessage();send();main.postDelayed(this::finish,10000);}});return START_NOT_STICKY;}
 final Runnable progress=new Runnable(){public void run(){if(!probing)return;detail="Создаём защищённый маршрут…\n"+nativeStatus();send();main.postDelayed(this,2000);}};
 String rawStatus(){try{return core==null?"Ядро не запущено":core.yoxy_dht_status();}catch(Throwable e){return "Диагностика недоступна";}}
 String nativeStatus(){String r=rawStatus();if(r.contains("phase=2"))return "Защищённый канал установлен";if(r.contains("phase=3")||r.contains("phase=4"))return "Защищённый канал не установлен";if(r.contains("DHT4=2")||r.contains("DHT6=2"))return "Узел найден; соединяемся через NAT";return "Поиск DHT-узла";}
 void probe(){probing=true;main.post(progress);try{long ms=check();ready=true;detail="Telegram отвечает через DHTNet · "+ms+" мс\nКаналов: "+core.yoxy_dht_channels()+" · Получено: "+core.yoxy_dht_rx()+" байт";}catch(Exception e){ready=false;detail="Соединение не установлено: "+e.getMessage()+"\n"+nativeStatus();}finally{probing=false;main.removeCallbacks(progress);}foreground();send();}

 static long check()throws Exception {return DhtProbe.check(1084);}

 void send(){sendBroadcast(new Intent(STATE).setPackage(getPackageName()).putExtra("detail",detail).putExtra("ready",ready).putExtra("diagnostics","Ёкси 1.20 · DHTNet · "+android.os.Build.SUPPORTED_ABIS[0]+"\n"+rawStatus()+"\n"+detail));}
 void foreground(){NotificationManager n=getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel("dhtnet","DHTNet · тест",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,DhtActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,DhtService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification note=new Notification.Builder(this,"dhtnet").setSmallIcon(getResources().getIdentifier("ic_proxy","drawable",getPackageName())).setContentTitle("Богач с VPS · DHTNet").setContentText(detail).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Стоп",stop).build()).build();if(Build.VERSION.SDK_INT>=34)startForeground(820,note,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(820,note);}
 void finish(){probing=false;main.removeCallbacks(progress);ready=false;detail="DHTNet остановлен";send();stopForeground(true);stopSelf();main.postDelayed(()->android.os.Process.killProcess(android.os.Process.myPid()),100);}
 @Override public void onDestroy(){worker.shutdownNow();super.onDestroy();if(core!=null)android.os.Process.killProcess(android.os.Process.myPid());}
}
