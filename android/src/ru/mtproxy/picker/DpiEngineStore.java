package ru.mtproxy.picker;
import android.content.Context;import android.os.Build;import android.util.AtomicFile;
import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import java.security.MessageDigest;import java.util.*;import java.util.zip.*;import org.json.*;

/** Versioned, digest-checked native updates. Activation happens in a fresh :dpi process. */
final class DpiEngineStore {
 static final String REPO="oviron/libbyedpi-android";
 static File directory(Context c){File d=new File(c.getFilesDir(),"dpi-engine");d.mkdirs();return d;}
 static File marker(Context c){return new File(directory(c),"active.json");}
 static JSONObject active(Context c){try{return new JSONObject(new String(Files.readAllBytes(marker(c).toPath()),StandardCharsets.UTF_8));}catch(Exception e){return null;}}
 static String version(Context c){JSONObject a=active(c);return a==null?"ByeDPI "+DpiConfig.CORE+" · встроенное ядро":a.optString("core")+" · библиотека "+a.optString("version");}
 static void load(Context c)throws Exception{
  JSONObject a=active(c);if(a==null){System.loadLibrary("byedpi");return;}
  String name=a.getString("library");if(!name.matches("core-[0-9.]+-(?:arm64-v8a|armeabi-v7a|x86_64)\\.so"))throw new IOException("Некорректное имя ядра. Верните встроенное ядро.");
  File library=new File(directory(c),name);if(!digest(Files.readAllBytes(library.toPath())).equals(a.getString("sha256")))throw new IOException("Контрольная сумма ядра не совпадает. Верните встроенное ядро.");
  System.load(library.getAbsolutePath());
 }
 static void reset(Context c)throws IOException{File m=marker(c);if(m.exists()&&!m.delete())throw new IOException("Не удалось вернуть встроенное ядро");}
 static String digest(byte[] bytes)throws Exception{StringBuilder out=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes))out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();}
 static byte[] download(String url,int limit)throws Exception{
  if(!url.startsWith("https://"))throw new IOException("Нужен HTTPS");HttpURLConnection connection=(HttpURLConnection)new URL(url).openConnection();connection.setConnectTimeout(12000);connection.setReadTimeout(20000);connection.setRequestProperty("User-Agent","Yoxy-DPI-Test/1.18");
  try{if(connection.getResponseCode()!=200)throw new IOException("HTTP "+connection.getResponseCode());try(InputStream in=connection.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();if(data.size()+n>limit)throw new IOException("Ответ слишком большой");data.write(b,0,n);}return data.toByteArray();}}finally{connection.disconnect();}
 }
 static JSONObject release()throws Exception{return new JSONObject(new String(download("https://api.github.com/repos/"+REPO+"/releases/latest",1024*1024),StandardCharsets.UTF_8));}
 static String install(Context c,JSONObject release)throws Exception{
  String tag=release.getString("tag_name");if(!tag.matches("v[0-9]+\\.[0-9]+\\.[0-9]+"))throw new IOException("Неподдерживаемая версия библиотеки");
  String name="libbyedpi-android-"+tag+".aar",prefix="https://github.com/"+REPO+"/releases/download/"+tag+"/";
  JSONArray assets=release.getJSONArray("assets");JSONObject asset=null;for(int i=0;i<assets.length();i++)if(name.equals(assets.getJSONObject(i).optString("name")))asset=assets.getJSONObject(i);
  if(asset==null||!prefix.concat(name).equals(asset.getString("browser_download_url")))throw new IOException("Нет подходящего AAR");
  String expected=asset.optString("digest");if(!expected.matches("sha256:[a-f0-9]{64}"))throw new IOException("GitHub не предоставил SHA256; обновление отменено");expected=expected.substring(7);
  JSONObject meta=new JSONObject(new String(download(prefix+"libbyedpi-android-"+tag+".metadata.json",65536),StandardCharsets.UTF_8));
  if(meta.getInt("bridgeABI")!=1||!tag.equals(meta.getString("wrapper"))||!name.equals(meta.getString("aar"))||!expected.equals(meta.getString("sha256")))throw new IOException("Ядро несовместимо с этим APK");
  JSONObject core=meta.getJSONObject("core");if(!"byedpi".equals(core.getString("name")))throw new IOException("Неизвестный тип ядра");
  byte[] aar=download(prefix+name,4*1024*1024);if(!digest(aar).equals(expected))throw new IOException("SHA256 загруженного архива не совпадает");
  LinkedHashMap<String,byte[]> libraries=new LinkedHashMap<>();
  try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(aar))){ZipEntry entry;while((entry=zip.getNextEntry())!=null){for(String abi:Build.SUPPORTED_ABIS)if(entry.getName().equals("jni/"+abi+"/libbyedpi.so")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=zip.read(b))!=-1){if(out.size()+n>8*1024*1024)throw new IOException("Библиотека слишком большая");out.write(b,0,n);}libraries.put(abi,out.toByteArray());}}}
  String chosen=null;for(String abi:Build.SUPPORTED_ABIS)if(libraries.containsKey(abi)){chosen=abi;break;}if(chosen==null)throw new IOException("Нет ядра для архитектуры телефона");
  byte[] bytes=libraries.get(chosen);if(bytes.length<4096||bytes[0]!=127||bytes[1]!='E'||bytes[2]!='L'||bytes[3]!='F')throw new IOException("Некорректный ELF-файл");
  String filename="core-"+tag.substring(1)+"-"+chosen+".so";File library=new File(directory(c),filename),temp=new File(directory(c),filename+".tmp");Files.write(temp.toPath(),bytes);if(!temp.setReadOnly())throw new IOException("Не удалось защитить файл ядра");Files.move(temp.toPath(),library.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
  JSONObject state=new JSONObject().put("version",tag.substring(1)).put("core",core.getString("version")).put("library",filename).put("sha256",digest(bytes));
  AtomicFile marker=new AtomicFile(marker(c));FileOutputStream stream=marker.startWrite();try{stream.write(state.toString().getBytes(StandardCharsets.UTF_8));marker.finishWrite(stream);}catch(Exception e){marker.failWrite(stream);throw e;}
  return core.getString("version");
 }
}
