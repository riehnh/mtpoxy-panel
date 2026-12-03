package ru.mtproxy.picker;
import java.util.*;import java.net.*;import java.io.*;import java.nio.*;import java.security.*;import java.util.concurrent.*;
public final class TgWsCheck {
 static final String SECRET="0123456789abcdef0123456789abcdef";
 static void peer(ServerSocket server,boolean corrupt)throws Exception{
  try(Socket client=server.accept()){client.setSoTimeout(3000);byte[] wire=new byte[105];new DataInputStream(client.getInputStream()).readFully(wire);byte[] keySecret=new byte[16];for(int i=0;i<16;i++)keySecret[i]=(byte)Integer.parseInt(SECRET.substring(i*2,i*2+2),16);MessageDigest hash=MessageDigest.getInstance("SHA-256");hash.update(Arrays.copyOfRange(wire,8,40));byte[] key=hash.digest(keySecret),iv=Arrays.copyOfRange(wire,40,56);byte[] clear=TelegramProbe.aes(wire,key,iv);if(ByteBuffer.wrap(clear).order(ByteOrder.LITTLE_ENDIAN).getInt(85)!=0xbe7e8ef1)throw new AssertionError("Not req_pq_multi");byte[] nonce=Arrays.copyOfRange(clear,89,105);if(corrupt)nonce[0]^=1;byte[] reverse=Arrays.copyOfRange(wire,8,56);for(int i=0;i<24;i++){byte b=reverse[i];reverse[i]=reverse[47-i];reverse[47-i]=b;}hash.update(Arrays.copyOfRange(reverse,0,32));byte[] incoming=hash.digest(keySecret),incomingIv=Arrays.copyOfRange(reverse,32,48);ByteBuffer packet=ByteBuffer.allocate(41).order(ByteOrder.LITTLE_ENDIAN);packet.put((byte)10).putLong(0).putLong(0).putInt(20).putInt(0x05162463).put(nonce);client.getOutputStream().write(TelegramProbe.aes(packet.array(),incoming,incomingIv));}
 }
 static void roundTrip(boolean corrupt)throws Exception{try(ServerSocket server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){ExecutorService pool=Executors.newSingleThreadExecutor();try{Future<?> reply=pool.submit(()->{try{peer(server,corrupt);}catch(Exception e){throw new RuntimeException(e);}});boolean failed=false;try{TelegramProbe.check(server.getLocalPort(),"dd"+SECRET,2);}catch(IOException expected){failed=true;}if(failed!=corrupt)throw new AssertionError("Nonce validation");reply.get(4,TimeUnit.SECONDS);}finally{pool.shutdownNow();}}}
 public static void main(String[] args)throws Exception{
  if(!TgWsConfig.domains("HTTPS://Example.COM/;example.com other.example").equals("example.com,other.example"))throw new AssertionError("Domain normalization");
  for(String bad:new String[]{"https://example.com/path","127.0.0.1","example.com:443","example.com;--flag","a..example"}){try{TgWsConfig.domains(bad);throw new AssertionError("Accepted domain: "+bad);}catch(IllegalArgumentException expected){}}
  TgWsConfig.validate(1082,4,SECRET,"","");roundTrip(false);roundTrip(true);
  System.out.println("PASS: TG WS settings, domain validation, encrypted req_pq/resPQ round-trip and wrong nonce rejection");
 }
}
