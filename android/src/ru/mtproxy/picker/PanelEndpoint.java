package ru.mtproxy.picker;
/** Relative API route validation shared by the client and regression checks. */
final class PanelEndpoint {
 static boolean valid(String endpoint){return endpoint!=null&&(endpoint.matches("[a-z]+")||endpoint.equals("dhtnet/enroll")||endpoint.equals("dhtnet/transport"));}
}
