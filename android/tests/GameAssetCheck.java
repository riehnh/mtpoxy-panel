package ru.mtproxy.picker;
import java.nio.file.*;import java.nio.charset.StandardCharsets;
public final class GameAssetCheck {
 public static void main(String[] args)throws Exception{
  if(!"game/index.html".equals(GameAssetPolicy.path(GameAssetPolicy.URL)))throw new AssertionError("Entry document blocked");
  for(String blocked:new String[]{"data:text/html;charset=utf-8;base64,","file:///etc/passwd","content://game","https://example.com/","http://appassets.androidplatform.net/game/index.html",GameAssetPolicy.URL+"/../settings.json","https://appassets.androidplatform.net.evil/game/index.html",null})if(GameAssetPolicy.path(blocked)!=null)throw new AssertionError("Unexpected request allowed: "+blocked);
  if(args.length>0){String html=new String(Files.readAllBytes(Paths.get(args[0],GameAssetPolicy.path(GameAssetPolicy.URL))),StandardCharsets.UTF_8);if(!html.contains("<canvas id=\"game\"")||!html.contains("function save()"))throw new AssertionError("Not the supplied game document");}
  System.out.println("PASS: virtual HTTPS entry loads the bundled game; data/file/content/external requests remain blocked");
 }
}
