package ru.mtproxy.picker;
public final class TgWsHomeCheck {
 public static void main(String[] args){
  for(String state:new String[]{"unknown","starting","stopping"})if(!TgWsHomeState.busy(state)||TgWsHomeState.running(state))throw new AssertionError(state);
  for(String state:new String[]{"idle","failed"})if(TgWsHomeState.busy(state)||TgWsHomeState.running(state)||!TgWsHomeState.label(state).equals("Запуск"))throw new AssertionError(state);
  if(TgWsHomeState.busy("running")||!TgWsHomeState.running("running")||!TgWsHomeState.label("running").equals("Стоп"))throw new AssertionError("Running controls");
  System.out.println("PASS: home controls follow actual service state through query, startup, running, stop and failure");
 }
}
