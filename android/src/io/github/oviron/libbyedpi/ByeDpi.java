package io.github.oviron.libbyedpi;
/** Java JNI boundary matching MIT libbyedpi-android bridge ABI 1. No Kotlin runtime required. */
public final class ByeDpi {
 public static native int nativeBridgeABI();
 public static native int nativeStart(String[] argv);
 public static native int nativeStop();
 public static native int nativeForceClose();
 public static native boolean nativeIsListening();
 private ByeDpi(){}
}
