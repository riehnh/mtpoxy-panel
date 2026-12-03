package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;import android.net.*;
import java.io.*;import java.net.ServerSocket;import java.net.InetSocketAddress;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import java.util.concurrent.*;import org.json.*;

/** Local MTProto -> EwenLoy TG WS/Cloudflare engine, isolated from the DPI process. */
public final class TgWsService extends Service {
 static final String START="ru.mtproxy.picker.TGWS_START",STOP="ru.mtproxy.picker.TGWS_STOP",QUERY="ru.mtproxy.picker.TGWS_QUERY",STATE="ru.mtproxy.picker.TGWS_STATE",RESTART="ru.mtproxy.picker.TGWS_RESTART";
 final ScheduledExecutorService control=Executors.newSingleThreadScheduledExecutor();final Handler main=new Handler(Looper.getMainLooper());volatile String state="idle",detail="Остановлен",secret="",stats="";volatile boolean stopping;TgWsNative.Core core;JSONObject config;int port=1082;ConnectivityManager.NetworkCallback networks;Network network;long lastRestart;
 public IBinder onBind(Intent intent){return null;}
 File directory(){File d=new File(getFilesDir(),"tgws");d.mkdirs();return d;}
 File saved(){return new File(directory(),"last-run.json");}
 @Override public int onStartCommand(Intent intent,int flags,int id){
  String action=intent==null?START:intent.getAction();
  if(QUERY.equals(action)){send();if(state.equals("idle")){stopSelf();return START_NOT_STICKY;}return START_STICKY;}
  if(STOP.equals(action)){stop("");return START_NOT_STICKY;}
  if(RESTART.equals(action)){if(state.equals("running"))control.execute(this::restart);return START_STICKY;}
  if(!START.equals(action)||!state.equals("idle")){send();return START_STICKY;}
  try{
   config=new JSONObject(intent==null?new String(Files.readAllBytes(saved().toPath()),StandardCharsets.UTF_8):intent.getStringExtra("config"));
   port=config.getInt("port");TgWsConfig.validate(port,config.getInt("pool"),config.getString("secret"),config.getString("cf"),config.getString("worker"));
   state="starting";detail="Запускаем TG WS…";foreground();send();Files.write(saved().toPath(),config.toString().getBytes(StandardCharsets.UTF_8));
   control.execute(()->{try{try(ServerSocket test=new ServerSocket()){test.bind(new InetSocketAddress("127.0.0.1",port));}core=TgWsNative.load(getApplicationInfo().nativeLibraryDir);configure();int result=core.StartProxy("127.0.0.1",port,"",config.getString("secret"),0);if(result!=0)throw new IOException("StartProxy: "+result);if(stopping)return;secret=TgWsNative.read(core,core.GetSecretWithPrefix());if(!MainActivity.validSecret(secret))throw new IOException("Ядро не вернуло корректный секрет");state="running";detail="MTProto-прокси запущен · 127.0.0.1:"+port;foreground();send();registerNetwork();control.scheduleWithFixedDelay(()->{if(!stopping&&state.equals("running"))try{stats=TgWsNative.read(core,core.GetStats());send();}catch(Throwable e){stats="Не удалось прочитать статистику";}},5,5,TimeUnit.SECONDS);}catch(Throwable e){stop("Ошибка TG WS: "+e.getClass().getSimpleName()+" · "+String.valueOf(e.getMessage()));}});
   return START_STICKY;
  }catch(Exception e){stop("Ошибка настроек: "+e.getMessage());return START_NOT_STICKY;}
 }
 void configure()throws Exception{core.SetPoolSize(config.getInt("pool"));core.SetBufferSizeKb(256);core.SetCfProxyCacheDir(directory().getAbsolutePath());core.SetCfProxyConfig(config.optBoolean("cfEnabled",true)?1:0,1,TgWsConfig.domains(config.getString("cf")));core.SetCfWorkerDomains(TgWsConfig.domains(config.getString("worker")));core.SetFakeTlsDomain("");core.SetDisableSecure(config.optBoolean("http",false)?1:0);core.SetSecret(config.getString("secret"));}
 void restart(){if(stopping||core==null||SystemClock.elapsedRealtime()-lastRestart<15000)return;lastRestart=SystemClock.elapsedRealtime();try{state="starting";detail="Переподключаем TG WS…";send();core.StopProxy();Thread.sleep(250);if(stopping)return;configure();if(core.StartProxy("127.0.0.1",port,"",config.getString("secret"),0)!=0)throw new IOException("Не удалось перезапустить ядро");secret=TgWsNative.read(core,core.GetSecretWithPrefix());state="running";detail="TG WS переподключён · 127.0.0.1:"+port;foreground();send();}catch(Throwable e){stop("Переподключение не удалось: "+e.getClass().getSimpleName());}}
 void registerNetwork(){try{ConnectivityManager manager=getSystemService(ConnectivityManager.class);networks=new ConnectivityManager.NetworkCallback(){@Override public void onAvailable(Network n){if(network==null){network=n;return;}if(!network.equals(n)){network=n;if(!stopping)control.schedule(()->{if(!stopping)restart();},3,TimeUnit.SECONDS);}}};manager.registerDefaultNetworkCallback(networks);}catch(Exception ignored){}}
 void foreground(){NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("tgws","Telegram TG WS",NotificationManager.IMPORTANCE_LOW));PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,TgWsActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,TgWsService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);Notification n=new Notification.Builder(this,"tgws").setSmallIcon(getResources().getIdentifier("ic_proxy","drawable",getPackageName())).setContentTitle("Ёкси · Ещё халява").setContentText(detail).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Стоп",stop).build()).build();if(Build.VERSION.SDK_INT>=34)startForeground(819,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(819,n);}
 void send(){sendBroadcast(new Intent(STATE).setPackage(getPackageName()).putExtra("state",state).putExtra("detail",detail).putExtra("secret",secret).putExtra("port",port).putExtra("stats",stats));}
 synchronized void stop(String error){if(stopping)return;stopping=true;saved().delete();state="stopping";detail=error.isEmpty()?"Останавливаем…":error;send();main.postDelayed(()->finish(error),3500);control.execute(()->{try{if(core!=null)core.StopProxy();}catch(Throwable ignored){}main.post(()->finish(error));});}
 boolean finished;
 void finish(String error){if(finished)return;finished=true;state=error.isEmpty()?"idle":"failed";detail=error.isEmpty()?"Остановлен":error;secret="";send();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();main.postDelayed(()->android.os.Process.killProcess(android.os.Process.myPid()),100);}
 @Override public void onDestroy(){if(networks!=null)try{getSystemService(ConnectivityManager.class).unregisterNetworkCallback(networks);}catch(Exception ignored){}if(!stopping&&!state.equals("idle"))stop("");super.onDestroy();}
}
