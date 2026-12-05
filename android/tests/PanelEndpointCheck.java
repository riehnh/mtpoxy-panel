package ru.mtproxy.picker;
public final class PanelEndpointCheck {
 public static void main(String[] args){
  for(String value:new String[]{"login","logout","state","settings","create","stats","dhtnet","dhtnet/enroll","dhtnet/transport"})if(!PanelEndpoint.valid(value))throw new AssertionError("Blocked valid route: "+value);
  for(String value:new String[]{"","/dhtnet/enroll","dhtnet//enroll","dhtnet/enroll/","../settings","dhtnet/../settings","dhtnet/enroll?x=1","https://evil.example/","dhtnet%2fenroll","dhtnet\\enroll","dhtnet/enroll\n"})if(PanelEndpoint.valid(value))throw new AssertionError("Allowed invalid route: "+value);
  if(PanelEndpoint.valid(null))throw new AssertionError("Null route");
  System.out.println("PASS: DHTNet enrollment allowed; absolute URLs, traversal and malformed paths rejected");
 }
}
