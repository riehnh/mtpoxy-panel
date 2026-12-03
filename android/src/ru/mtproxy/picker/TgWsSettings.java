package ru.mtproxy.picker;
import android.content.*;import java.security.SecureRandom;import java.util.Locale;import org.json.*;
/** One saved configuration for both the home Start button and the settings screen. */
final class TgWsSettings {
 static SharedPreferences prefs(Context context){return context.getSharedPreferences("tgws-local",0);}
 static synchronized String secret(Context context){SharedPreferences p=prefs(context);String value=p.getString("secret","");if(!value.matches("[a-f0-9]{32}")){byte[] bytes=new byte[16];new SecureRandom().nextBytes(bytes);StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format(Locale.ROOT,"%02x",b&255));value=out.toString();p.edit().putString("secret",value).apply();}return value;}
 static JSONObject saved(Context context)throws Exception{SharedPreferences p=prefs(context);int port=p.getInt("port",1082),pool=p.getInt("pool",4);String key=secret(context),cf=TgWsConfig.domains(p.getString("cf","")),worker=TgWsConfig.domains(p.getString("worker",""));TgWsConfig.validate(port,pool,key,cf,worker);return new JSONObject().put("port",port).put("pool",pool).put("secret",key).put("cf",cf).put("worker",worker).put("cfEnabled",p.getBoolean("cfEnabled",true)).put("http",p.getBoolean("http",false));}
}
