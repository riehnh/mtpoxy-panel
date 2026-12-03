package ru.mtproxy.picker;
import com.sun.jna.Library;import com.sun.jna.Native;import com.sun.jna.Pointer;
/** C ABI of EwenLoy/ByeByeDPI-x-tg v2.0.10. */
public final class TgWsNative {
 public interface Core extends Library {
  int StartProxy(String host,int port,String ips,String secret,int verbose);int StopProxy();
  void SetPoolSize(int size);void SetBufferSizeKb(int kb);void SetCfProxyCacheDir(String path);
  void SetCfProxyConfig(int enabled,int priority,String domains);void SetCfWorkerDomains(String domains);
  void SetFakeTlsDomain(String domain);void SetDisableSecure(int disable);void SetSecret(String secret);
  Pointer GetSecretWithPrefix();Pointer GetStats();void FreeString(Pointer value);
 }
 static Core load(String nativeDir){System.setProperty("jna.boot.library.path",nativeDir);System.setProperty("jna.library.path",nativeDir);return Native.load("tgwsproxy",Core.class);}
 static String read(Core core,Pointer pointer){if(pointer==null)return "";try{return pointer.getString(0,"UTF-8");}finally{core.FreeString(pointer);}}
}
