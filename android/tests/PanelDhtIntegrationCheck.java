package ru.mtproxy.picker;
import org.json.JSONObject;
/** Opt-in live integration using the exact Android PanelClient; credentials only from environment.
 * On a desktop JDK use -Dsun.net.http.allowRestrictedHeaders=true to send Origin as Android does. */
public final class PanelDhtIntegrationCheck {
 public static void main(String[] args)throws Exception{
  String url=System.getenv("YOXY_PANEL_URL"),pin=System.getenv("YOXY_PANEL_PIN"),password=System.getenv("YOXY_PANEL_PASSWORD");
  if(url==null||pin==null||password==null)throw new IllegalArgumentException("Set YOXY_PANEL_URL, YOXY_PANEL_PIN and YOXY_PANEL_PASSWORD");
  PanelClient client=new PanelClient(url,pin);client.login(password);
  try{
   JSONObject state=client.call("dhtnet",null);if(!state.getBoolean("active")||state.getString("bootstrap").isEmpty())throw new AssertionError("Node is not ready");
   JSONObject nat=client.call("dhtnet/transport",new JSONObject());if(nat.getString("stun").isEmpty()||nat.getString("turn_password").isEmpty())throw new AssertionError("Missing NAT configuration");
   JSONObject config=client.call("dhtnet/enroll",new JSONObject());
   if(!config.getString("format").equals("yoxy-dhtnet-v1")||!config.getString("private_key").contains("PRIVATE KEY")||!config.getString("certificate").contains("CERTIFICATE")||!config.getString("server_certificate").contains("CERTIFICATE"))throw new AssertionError("Enrollment format");
   System.out.println("PASS: Android PanelClient -> pinned HTTPS login -> DHTNet status -> POST enrollment -> client certificate");
  }finally{client.call("logout",new JSONObject());}
 }
}
