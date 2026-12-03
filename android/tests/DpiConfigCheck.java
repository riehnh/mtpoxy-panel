package ru.mtproxy.picker;
import java.util.*;
public final class DpiConfigCheck {
 static void reject(String value){try{DpiConfig.args(1088,value);throw new AssertionError("Accepted: "+value);}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){
  for(String p:DpiConfig.PRESETS){List<String> a=Arrays.asList(DpiConfig.args(1088,p));if(!a.get(2).equals("127.0.0.1")||!a.contains("--no-udp"))throw new AssertionError("Local-only listener");}
  reject("--ip 0.0.0.0 --split 1");reject("-i 0.0.0.0");reject("--port=80");reject("--daemon");reject("--transparent");reject("--fake-data /etc/passwd");reject("--cache-dump /sdcard/file");reject("--help");reject("--version");reject("--split");reject("--ttl 999");reject("--auto=unknown");reject("--split '1");reject("--timeout 999");reject("--fake-sni bad;command");
  if(!Arrays.asList(DpiConfig.args(1234,"--split 1+s --auto=torst --disorder -1")).contains("1234"))throw new AssertionError("Parameters");
  for(int p:new int[]{0,80,65536})try{DpiConfig.args(p,"--split 1");throw new AssertionError("Bad port");}catch(IllegalArgumentException expected){}
  System.out.println("PASS: DPI presets, loopback-only arguments, reserved flags, bounded input and malformed parameter rejection");
 }
}
