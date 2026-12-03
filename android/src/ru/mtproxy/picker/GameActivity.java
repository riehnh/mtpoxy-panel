package ru.mtproxy.picker;
import android.app.Activity;import android.os.Bundle;import android.graphics.Color;import android.view.View;import android.webkit.*;import android.widget.*;
import java.io.*;

/** Bundled HTML5 game. Local HTTPS origin preserves saves; no JS-to-Java bridge. */
public final class GameActivity extends Activity {
 static final String URL=GameAssetPolicy.URL;
 WebView game;
 int dp(int value){return (int)(value*getResources().getDisplayMetrics().density);}
 @Override public void onCreate(Bundle state){super.onCreate(state);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff343434);root.setPadding(dp(12),dp(12),dp(12),dp(12));root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(12),dp(8)+i.getSystemWindowInsetTop(),dp(12),dp(8)+i.getSystemWindowInsetBottom());return i;});root.addView(UiKit.homeButton(this,()->finish()));game=new WebView(this);game.setBackgroundColor(0xff101f2c);game.setOverScrollMode(View.OVER_SCROLL_NEVER);game.setContentDescription("Игра «Открыватель банок»");WebSettings settings=game.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setSupportMultipleWindows(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);settings.setMediaPlaybackRequiresUserGesture(true);settings.setBlockNetworkLoads(true);game.setWebViewClient(new WebViewClient(){
  @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return !URL.equals(request.getUrl().toString());}
  @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){return response(request.getUrl().toString());}
 });root.addView(game,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);game.getSettings().setBlockNetworkLoads(false);game.loadUrl(URL);}
 WebResourceResponse response(String url){String path=GameAssetPolicy.path(url);try{if(path!=null){WebResourceResponse local=new WebResourceResponse("text/html","UTF-8",getAssets().open(path));java.util.Map<String,String> headers=new java.util.HashMap<>();headers.put("Cache-Control","no-store");headers.put("Content-Security-Policy","default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; media-src blob: data:");local.setResponseHeaders(headers);return local;}}catch(IOException ignored){}WebResourceResponse denied=new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));denied.setStatusCodeAndReasonPhrase(403,"Offline game only");return denied;}
 @Override protected void onPause(){if(game!=null){game.evaluateJavascript("try { save(); if (audioCtx) audioCtx.suspend(); } catch(e) {}",null);game.onPause();}super.onPause();}
 @Override protected void onResume(){super.onResume();if(game!=null){game.onResume();game.evaluateJavascript("try { if (soundEnabled && audioCtx && audioCtx.state === 'suspended') audioCtx.resume(); } catch(e) {}",null);}}
 @Override protected void onDestroy(){if(game!=null){((android.view.ViewGroup)game.getParent()).removeView(game);game.destroy();game=null;}super.onDestroy();}
}
