package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;import com.sun.jna.*;import java.io.*;import java.net.*;import java.nio.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.concurrent.*;import org.json.*;

/** Native DHTNet runs in its own process. It never falls back to direct networking. */
public final class DhtService extends Service {
 static final String START="yoxy.DHT.START",STOP="yoxy.DHT.STOP",CHECK="yoxy.DHT.CHECK",QUERY="yoxy.DHT.QUERY",STATE="yoxy.DHT.STATE";
 public interface Core extends Library {int yoxy_dht_start(String root,String bootstrap,int port);String yoxy_dht_error();int yoxy_dht_channels();long yoxy_dht_rx();long yoxy_dht_tx();}
 final ExecutorService worker=Executors.newSingleThreadExecutor();final Handler main=new Handler(Looper.getMainLooper());Core core;boolean starting,ready;String detail="DHTNet остановлен";
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){String a=i==null?QUERY:i.getAction();if(STOP.equals(a)){finish();return START_NOT_STICKY;}if(QUERY.equals(a)){send();if(core==null&&!starting)stopSelf();return START_NOT_STICKY;}if(CHECK.equals(a)){if(core!=null)worker.execute(this::probe);else {send();stopSelf();}return START_NOT_STICKY;}if(!START.equals(a)||core!=null||starting){send();return START_NOT_STICKY;}
 starting=true;detail="Запускаем DHTNet…";foreground();send();worker.execute(()->{try{
  JSONObject c=new JSONObject(new String(Files.readAllBytes(new File(getFilesDir(),"dhtnet-config.json").toPath()),StandardCharsets.UTF_8));
  if(!"yoxy-dhtnet-v1".equals(c.getString("format")))throw new IOException("Неверный формат подключения");
  File root=new File(getFilesDir(),"dhtnet");root.mkdirs();
  String[][] keys={{"certificate","client.crt"},{"private_key","client.pem"},{"server_certificate","server.crt"}};
  for(String[] k:keys)Files.write(new File(root,k[1]).toPath(),c.getString(k[0]).getBytes(StandardCharsets.UTF_8));
  System.setProperty("jna.nosys","true");core=Native.load(new File(getApplicationInfo().nativeLibraryDir,"libyoxydht.so").getAbsolutePath(),Core.class);
  if(core.yoxy_dht_start(root.getAbsolutePath(),c.getString("bootstrap"),1084)!=0)throw new IOException(core.yoxy_dht_error());
  starting=false;detail="DHTNet запущен. Проверяем ответ Telegram…";send();probe();
 }catch(Throwable e){starting=false;ready=false;detail="DHTNet: "+e.getClass().getSimpleName()+" · "+e.getMessage();send();main.postDelayed(this::finish,10000);}});return START_NOT_STICKY;}
 void probe(){try{long ms=check();ready=true;detail="Telegram отвечает через DHTNet · "+ms+" мс\nКаналов: "+core.yoxy_dht_channels()+" · Получено: "+core.yoxy_dht_rx()+" байт";}catch(Exception e){ready=false;detail="Узел запущен, но Telegram не ответил: "+e.getMessage()+". Нажмите «Проверить Telegram» ещё раз.";}foreground();send();}
 static long check()throws Exception {return DhtProbe.check(1084);}

 void send(){sendBroadcast(new Intent(STATE).setPackage(getPackageName()).putExtra("detail",detail).putExtra("ready",ready));}
 void foreground(){NotificationManager n=getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel("dhtnet","DHTNet · тест",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,DhtActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,DhtService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification note=new Notification.Builder(this,"dhtnet").setSmallIcon(getResources().getIdentifier("ic_proxy","drawable",getPackageName())).setContentTitle("Ёкси · DHTNet · тест").setContentText(detail).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Стоп",stop).build()).build();if(Build.VERSION.SDK_INT>=34)startForeground(820,note,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(820,note);}
 void finish(){ready=false;detail="DHTNet остановлен";send();stopForeground(true);stopSelf();main.postDelayed(()->android.os.Process.killProcess(android.os.Process.myPid()),100);}
 @Override public void onDestroy(){worker.shutdownNow();super.onDestroy();if(core!=null)android.os.Process.killProcess(android.os.Process.myPid());}
}
