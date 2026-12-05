package ru.mtproxy.picker;
import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import android.net.Uri;import java.io.*;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import org.json.*;

/** Test-only DHTNet client; shares the existing authenticated panel connection. */
public final class DhtActivity extends PanelActivity {
 ProgressBar loading;LinearLayout actions;TextView nodeStatus;Button launch,telegram;boolean registered;String lastDiagnostic="Диагностика ещё не получена";
 final BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){lastDiagnostic=i.getStringExtra("diagnostics");if(nodeStatus!=null)nodeStatus.setText(i.getStringExtra("detail"));if(telegram!=null){boolean ready=i.getBooleanExtra("ready",false);telegram.setEnabled(ready);telegram.setVisibility(ready?android.view.View.VISIBLE:android.view.View.GONE);}}};
 @Override void base(String heading){
  super.base(heading);page.removeAllViews();page.setBackgroundColor(ModeUi.BG);
  page.addView(UiKit.homeButton(this,()->finish()));ModeUi.hero(this,page,"Богач с VPS","Личный маршрут для Telegram","ic_rich_vps");
  LinearLayout root=page;page=ModeUi.card(this,root);status=text("",14);page.addView(status);ProgressBar requestLoader=ModeUi.loader(this,page);ModeUi.track(status,requestLoader);
 }
 @Override EditText field(String hint,String value,boolean secret){EditText e=super.field(hint,value,secret);e.setTextColor(ModeUi.INK);e.setHintTextColor(ModeUi.MUTED);e.setBackground(ModeUi.bg(this,0xff343943,10));return e;}
 @Override Button button(String title,Runnable action){Button b=super.button(title,action);ModeUi.button(this,b,title.equals("Запустить маршрут")||title.equals("Открыть Telegram")||title.equals("Подключить VPS"));return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);if(savedAddress.isEmpty()&&address!=null)address.setText("https://109.238.93.248:9443/manage");}
 @Override void form(){
  active=false;handler.removeCallbacks(poll);base("Богач с VPS");
  page.addView(text("Адрес и пароль вашей панели VPS. dynv6 для этого режима не нужен.",16));
  address=field("HTTPS-адрес панели",savedAddress.isEmpty()?"https://109.238.93.248:9443/manage":savedAddress,false);
  password=field("Пароль панели",savedPassword,true);
  button("Подключить VPS",()->connect(address.getText().toString(),password.getText().toString()));
  button("Как пользоваться",()->new AlertDialog.Builder(this).setTitle("Богач с VPS").setMessage("1. В веб-панели VPS откройте DHTNet и запустите узел.\n\n2. Введите здесь адрес и пароль этой панели.\n\n3. Нажмите «Запустить маршрут», дождитесь ответа Telegram, затем «Открыть Telegram».\n\nRoot и отдельный VPN не нужны. Тестовое ядро предназначено для ARM64.").setPositiveButton("Понятно",null).show());
 }
 @Override void dashboard(JSONObject ignored)throws Exception {
  active=false;base("Богач с VPS");page.addView(text("Отдельный маршрут Telegram через ваш VPS. Без root и отдельного VPN.",16));
  nodeStatus=text("Проверяем узел…",15);page.addView(nodeStatus);nodeStatus.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE);loading=ModeUi.loader(this,page);ModeUi.track(nodeStatus,loading);
  launch=button("Запустить маршрут",()->startDht());launch.setBackgroundTintMode(android.graphics.PorterDuff.Mode.SRC_IN);launch.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ModeUi.ACCENT));launch.setTextColor(0xff17191d);
  button("Остановить",()->startService(new Intent(this,DhtService.class).setAction(DhtService.STOP)));
  telegram=button("Открыть Telegram",()->open("tg://socks?server=127.0.0.1&port=1084"));telegram.setEnabled(false);telegram.setVisibility(android.view.View.GONE);page.addView(text("1. Запустите маршрут. 2. Дождитесь ответа Telegram. 3. Откройте Telegram появившейся кнопкой.",14));
  button("Проверить Telegram",()->startService(new Intent(this,DhtService.class).setAction(DhtService.CHECK)));
  LinearLayout parent=page;LinearLayout advanced=new LinearLayout(this);advanced.setOrientation(1);button("Настройки и диагностика  ▾",()->advanced.setVisibility(advanced.getVisibility()==android.view.View.VISIBLE?android.view.View.GONE:android.view.View.VISIBLE));parent.addView(advanced);advanced.setVisibility(android.view.View.GONE);page=advanced;
  button("Скопировать диагностику",()->{android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);c.setPrimaryClip(ClipData.newPlainText("DHTNet",lastDiagnostic==null?"Нет данных":lastDiagnostic));toast("Диагностика скопирована");});
  button("Другой VPS",()->{startService(new Intent(this,DhtService.class).setAction(DhtService.STOP));form();});page=parent;refresh();
 }
 @Override void refresh(){if(client==null||nodeStatus==null)return;request(()->client.call("dhtnet",null),r->nodeStatus.setText(r.getString("message")+"\n"+r.optString("server_id")));}
 void startDht(){
  if(!java.util.Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a")){status.setText("Тестовое ядро DHTNet доступно для ARM64. Остальные режимы приложения работают как раньше.");return;}
  File file=new File(getFilesDir(),"dhtnet-config.json");
  if(file.isFile()){try{JSONObject saved=new JSONObject(new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8));if(saved.optString("origin").equals(client.origin)){begin(saved);return;}file.delete();}catch(Exception e){status.setText(e.getMessage());return;}}
  request(()->client.call("dhtnet/enroll",new JSONObject()),config->{config.put("origin",client.origin);try(FileOutputStream out=openFileOutput("dhtnet-config.json",MODE_PRIVATE)){out.write(config.toString().getBytes(StandardCharsets.UTF_8));}begin(config);});
 }
 void begin(JSONObject config){request(()->client.call("dhtnet/transport",new JSONObject()),r->{if(!r.optBoolean("active"))throw new IOException("Запустите DHTNet в панели");String bootstrap=r.getString("bootstrap");if(bootstrap.isEmpty())throw new IOException("Узел ещё запускается. Попробуйте через несколько секунд");config.put("bootstrap",bootstrap);for(String key:new String[]{"stun","turn","turn_user","turn_password","turn_realm"})config.put(key,r.getString(key));try(FileOutputStream out=openFileOutput("dhtnet-config.json",MODE_PRIVATE)){out.write(config.toString().getBytes(StandardCharsets.UTF_8));}startForegroundService(new Intent(this,DhtService.class).setAction(DhtService.START));nodeStatus.setText("Устанавливаем соединение DHTNet…");});}
 @Override protected void onResume(){super.onResume();IntentFilter f=new IntentFilter(DhtService.STATE);if(Build.VERSION.SDK_INT>=33)registerReceiver(receiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(receiver,f);registered=true;startService(new Intent(this,DhtService.class).setAction(DhtService.QUERY));}
 @Override protected void onPause(){if(registered){unregisterReceiver(receiver);registered=false;}super.onPause();}
}
