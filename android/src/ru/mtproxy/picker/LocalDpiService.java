package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;
import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import java.util.concurrent.*;import org.json.*;
import io.github.oviron.libbyedpi.ByeDpi;

/** Native code lives in :dpi so Stop and engine updates never retain an old loaded .so. */
public final class LocalDpiService extends Service {
 static final String START="ru.mtproxy.picker.DPI_START",STOP="ru.mtproxy.picker.DPI_STOP",QUERY="ru.mtproxy.picker.DPI_QUERY",STATE="ru.mtproxy.picker.DPI_STATE";
 final ExecutorService control=Executors.newSingleThreadExecutor();volatile String state="idle",detail="Остановлен",terminalError="";volatile boolean loaded,stopping;volatile Thread worker;int port=1088;
 File lastRun(){return new File(DpiEngineStore.directory(this),"last-run.json");}
 public IBinder onBind(Intent intent){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int id){
  String action=intent==null?START:intent.getAction();
  if(QUERY.equals(action)){send();if(state.equals("idle"))stopSelf();return START_NOT_STICKY;}
  if(STOP.equals(action)){stop();return START_NOT_STICKY;}
  if(!START.equals(action))return START_NOT_STICKY;
  if(!state.equals("idle")){send();return START_STICKY;}
  try{
   String strategy;int selectedPort;
   if(intent==null){JSONObject saved=new JSONObject(new String(Files.readAllBytes(lastRun().toPath()),StandardCharsets.UTF_8));strategy=saved.getString("strategy");selectedPort=saved.getInt("port");}
   else{strategy=intent.getStringExtra("strategy");selectedPort=intent.getIntExtra("port",1088);}
   String[] args=DpiConfig.args(selectedPort,strategy==null?"":strategy);port=selectedPort;
   state="starting";detail="Запускаем DPI-прокси…";foreground();send();
   JSONObject saved=new JSONObject().put("strategy",strategy).put("port",port);Files.write(lastRun().toPath(),saved.toString().getBytes(StandardCharsets.UTF_8));
   control.execute(()->startCore(args));return START_STICKY;
  }catch(Exception e){failure("Не удалось запустить: "+e.getMessage());return START_NOT_STICKY;}
 }
 void startCore(String[] args){
  try{
   try(ServerSocket test=new ServerSocket()){test.bind(new InetSocketAddress("127.0.0.1",port));}
   DpiEngineStore.load(this);loaded=true;if(ByeDpi.nativeBridgeABI()!=1)throw new IOException("Несовместимый JNI ABI. Верните встроенное ядро.");
   if(stopping)return;
   worker=new Thread(()->{int code=ByeDpi.nativeStart(args);if(!stopping)failure("Ядро завершилось с кодом "+code+". Проверьте параметры стратегии.");},"dpi-native");worker.start();
   long until=SystemClock.elapsedRealtime()+5000;while(!stopping&&worker.isAlive()&&SystemClock.elapsedRealtime()<until){if(ByeDpi.nativeIsListening()){state="running";detail="DPI-прокси запущен · 127.0.0.1:"+port;foreground();send();return;}Thread.sleep(50);}
   if(!stopping)failure("Прокси не смог открыть порт. Попробуйте другую стратегию или встроенное ядро.");
  }catch(Throwable e){if(!stopping)failure("Ошибка ядра: "+e.getClass().getSimpleName()+" · "+String.valueOf(e.getMessage()));}
 }
 void foreground(){
  NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("local-dpi","Локальный DPI-прокси",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,LocalDpiActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,LocalDpiService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  Notification notification=new Notification.Builder(this,"local-dpi").setSmallIcon(getResources().getIdentifier("ic_proxy","drawable",getPackageName())).setContentTitle("Ёкси · Халявка по меньше").setContentText(detail).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Стоп",stop).build()).build();
  if(Build.VERSION.SDK_INT>=34)startForeground(818,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(818,notification);
 }
 void send(){Intent intent=new Intent(STATE).setPackage(getPackageName()).putExtra("state",state).putExtra("detail",detail).putExtra("port",port);sendBroadcast(intent);}
 synchronized void failure(String text){if(stopping)return;terminalError=text;stop();}
 synchronized void stop(){
  if(stopping)return;stopping=true;lastRun().delete();state="stopping";detail=terminalError.isEmpty()?"Останавливаем…":terminalError+" · останавливаем ядро";send();
  control.execute(()->{try{if(loaded){ByeDpi.nativeStop();Thread t=worker;if(t!=null)t.join(1800);if(t!=null&&t.isAlive()){ByeDpi.nativeForceClose();t.join(1000);}}}catch(Throwable ignored){}new Handler(Looper.getMainLooper()).post(()->{stopForeground(STOP_FOREGROUND_REMOVE);state=terminalError.isEmpty()?"idle":"failed";detail=terminalError.isEmpty()?"Остановлен":terminalError;send();stopSelf();new Handler(Looper.getMainLooper()).postDelayed(()->android.os.Process.killProcess(android.os.Process.myPid()),100);});});
 }
 @Override public void onDestroy(){if(!stopping&&!state.equals("idle"))stop();super.onDestroy();}
}
