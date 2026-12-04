package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import android.net.Uri;import java.io.*;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import org.json.*;

/** Test-only DHTNet client; shares the existing authenticated panel connection. */
public final class DhtActivity extends PanelActivity {
 TextView nodeStatus;Button launch,telegram;boolean registered;
 final BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){if(nodeStatus!=null)nodeStatus.setText(i.getStringExtra("detail"));if(telegram!=null)telegram.setEnabled(i.getBooleanExtra("ready",false));}};
 @Override public void onCreate(Bundle b){super.onCreate(b);if(savedAddress.isEmpty()&&address!=null)address.setText("https://109.238.93.248:9443/manage");}
 @Override void form(){
  active=false;handler.removeCallbacks(poll);base("DHTNet · тест");
  page.addView(text("Адрес и пароль вашей панели VPS. dynv6 для этого режима не нужен.",16));
  address=field("HTTPS-адрес панели",savedAddress.isEmpty()?"https://109.238.93.248:9443/manage":savedAddress,false);
  password=field("Пароль панели",savedPassword,true);
  button("Подключить VPS",()->connect(address.getText().toString(),password.getText().toString()));
  button("Как пользоваться",()->new AlertDialog.Builder(this).setTitle("DHTNet · тест").setMessage("1. В веб-панели VPS откройте DHTNet и запустите узел.\n\n2. Введите здесь адрес и пароль этой панели.\n\n3. Нажмите «Подключиться», дождитесь ответа Telegram, затем «Подключить Telegram».\n\nRoot и отдельный VPN не нужны. Тестовое ядро предназначено для ARM64.").setPositiveButton("Понятно",null).show());
 }
 @Override void dashboard(JSONObject ignored)throws Exception {
  active=false;base("DHTNet · тест");page.addView(text("Отдельный маршрут Telegram через ваш VPS. Без root и отдельного VPN.",16));
  nodeStatus=text("Проверяем узел…",15);page.addView(nodeStatus);
  launch=button("Подключиться",()->startDht());
  button("Остановить",()->startService(new Intent(this,DhtService.class).setAction(DhtService.STOP)));
  telegram=button("Подключить Telegram",()->open("tg://socks?server=127.0.0.1&port=1084"));telegram.setEnabled(false);
  button("Проверить Telegram",()->startService(new Intent(this,DhtService.class).setAction(DhtService.CHECK)));
  button("Другой VPS",()->{startService(new Intent(this,DhtService.class).setAction(DhtService.STOP));form();});refresh();
 }
 @Override void refresh(){if(client==null||nodeStatus==null)return;request(()->client.call("dhtnet",null),r->nodeStatus.setText(r.getString("message")+"\n"+r.optString("server_id")));}
 void startDht(){
  if(!java.util.Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a")){status.setText("Тестовое ядро DHTNet доступно для ARM64. Остальные режимы приложения работают как раньше.");return;}
  File file=new File(getFilesDir(),"dhtnet-config.json");
  if(file.isFile()){try{JSONObject saved=new JSONObject(new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8));if(saved.optString("origin").equals(client.origin)){begin(saved);return;}file.delete();}catch(Exception e){status.setText(e.getMessage());return;}}
  request(()->client.call("dhtnet/enroll",new JSONObject()),config->{config.put("origin",client.origin);try(FileOutputStream out=openFileOutput("dhtnet-config.json",MODE_PRIVATE)){out.write(config.toString().getBytes(StandardCharsets.UTF_8));}begin(config);});
 }
 void begin(JSONObject config){request(()->client.call("dhtnet",null),r->{if(!r.optBoolean("active"))throw new IOException("Запустите DHTNet в панели");String bootstrap=r.getString("bootstrap");if(bootstrap.isEmpty())throw new IOException("Узел ещё запускается. Попробуйте через несколько секунд");config.put("bootstrap",bootstrap);try(FileOutputStream out=openFileOutput("dhtnet-config.json",MODE_PRIVATE)){out.write(config.toString().getBytes(StandardCharsets.UTF_8));}startForegroundService(new Intent(this,DhtService.class).setAction(DhtService.START));nodeStatus.setText("Устанавливаем соединение DHTNet…");});}
 @Override protected void onResume(){super.onResume();IntentFilter f=new IntentFilter(DhtService.STATE);if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);registered=true;startService(new Intent(this,DhtService.class).setAction(DhtService.QUERY));}
 @Override protected void onPause(){if(registered){unregisterReceiver(receiver);registered=false;}super.onPause();}
}
