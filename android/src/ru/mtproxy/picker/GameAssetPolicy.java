package ru.mtproxy.picker;
/** Only this virtual HTTPS document is served from APK assets; all other requests are denied. */
final class GameAssetPolicy {
 static final String URL="https://appassets.androidplatform.net/game/index.html";
 static String path(String url){return URL.equals(url)?"game/index.html":null;}
}
