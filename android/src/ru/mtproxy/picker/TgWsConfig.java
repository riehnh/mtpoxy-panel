package ru.mtproxy.picker;
import java.util.*;
final class TgWsConfig {
 static final String VERSION="ByeByeDPI × TG 2.0.10";
 static String domains(String raw){LinkedHashSet<String> clean=new LinkedHashSet<>();if(raw.trim().isEmpty())return "";for(String item:raw.split("[,;\\s]+")){String host=item.toLowerCase(Locale.ROOT);if(host.startsWith("https://"))host=host.substring(8);if(host.endsWith("/"))host=host.substring(0,host.length()-1);if(host.length()>253||host.indexOf('.')<1||host.matches("[0-9.]+"))throw new IllegalArgumentException("Укажите домен без пути и порта");for(String label:host.split("\\.",-1))if(!label.matches("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?"))throw new IllegalArgumentException("Некорректный домен");clean.add(host);if(clean.size()>20)throw new IllegalArgumentException("Не больше 20 доменов");}return String.join(",",clean);}
 static void validate(int port,int pool,String secret,String cf,String worker){if(port<1024||port>65535)throw new IllegalArgumentException("Порт: 1024–65535");if(pool<1||pool>8)throw new IllegalArgumentException("Пул: 1–8");if(!secret.matches("[a-f0-9]{32}"))throw new IllegalArgumentException("Секрет: 32 hex-символа");domains(cf);domains(worker);}
}
