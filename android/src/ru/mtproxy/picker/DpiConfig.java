package ru.mtproxy.picker;
import java.util.*;

/** Local-only SOCKS listener and a bounded subset of ByeDPI strategy arguments. */
final class DpiConfig {
 static final String WRAPPER="0.1.1", CORE="v0.17.3-38-gba53229";
 static final String[] NAMES={"Авто · disorder / split / disoob","Разбиение · split 1","Изменение порядка · disorder 1","Disoob 1","Fake · TTL 8","Своя стратегия","Split 2","Split 3","Disorder 3","OOB 1","Disoob 3","Fake · TTL 3","Fake · TTL 5","Fake · TTL 12","Split + disoob","Авто · расширенный перебор","TLS record split (для TLS)","TLS SNI + OOB (для TLS)","HTTP host mix (для HTTP)","Контроль · без DPI-приёмов"};
 static final String[] PRESETS={"--disorder 1 --auto=torst --split 1 --auto=torst --disoob 1","--split 1","--disorder 1","--disoob 1","--fake -1 --ttl 8","--split 1","--split 2","--split 3","--disorder 3","--oob 1","--disoob 3","--fake -1 --ttl 3","--fake -1 --ttl 5","--fake -1 --ttl 12","--split 1 --disoob 3","--split 1 --auto=torst --disorder 1 --auto=torst --disoob 1 --auto=torst --fake -1 --ttl 8","--tlsrec 1+s --split 1+s","--split 1+s --oob 3+s","--mod-http hcsmix,dcsmix,rmspace","--timeout 10"};
 static final Set<String> POS=new HashSet<>(Arrays.asList("--split","--disorder","--disoob","--oob","--fake","--tlsrec","--fake-offset"));
 static String[] args(int port,String strategy){
  if(port<1024||port>65535)throw new IllegalArgumentException("Порт должен быть от 1024 до 65535");
  if(strategy.length()>2048)throw new IllegalArgumentException("Стратегия слишком длинная");
  List<String> tokens=tokenize(strategy);if(tokens.isEmpty())throw new IllegalArgumentException("Укажите параметры стратегии");
  ArrayList<String> result=new ArrayList<>(Arrays.asList("byedpi","--ip","127.0.0.1","--port",String.valueOf(port),"--max-conn","128","--no-udp"));
  for(int i=0;i<tokens.size();i++){
   String flag=tokens.get(i),value=null;int equals=flag.indexOf('=');if(equals>=0){value=flag.substring(equals+1);flag=flag.substring(0,equals);}
   if(flag.equals("--drop-sack")||flag.equals("--tfo")){if(value!=null)throw new IllegalArgumentException("У "+flag+" нет значения");result.add(flag);continue;}
   if(!POS.contains(flag)&&!Arrays.asList("--ttl","--def-ttl","--auto","--auto-mode","--timeout","--cache-ttl","--round","--mod-http","--tlsminor","--fake-sni","--oob-data").contains(flag))throw new IllegalArgumentException("Параметр не поддерживается: "+flag+". Адрес и порт задаются приложением.");
   if(value==null){if(++i>=tokens.size())throw new IllegalArgumentException("Нет значения у "+flag);value=tokens.get(i);}
   if(POS.contains(flag)){if(!value.matches("-?[0-9]{1,5}(?::[0-9]{1,3}){0,2}(?:\\+[shn][em]?)?"))throw new IllegalArgumentException("Некорректная позиция у "+flag);}
   else if(flag.equals("--auto")){for(String part:value.split(",",-1))if(!Arrays.asList("torst","redirect","ssl_err","none").contains(part))throw new IllegalArgumentException("Некорректный режим --auto");}
   else if(flag.equals("--fake-sni")){if(!value.matches("[a-zA-Z0-9?*#.-]{1,253}"))throw new IllegalArgumentException("Некорректный fake SNI");}
   else if(flag.equals("--mod-http")){if(!value.matches("(?:hcsmix|dcsmix|rmspace)(?:,(?:hcsmix|dcsmix|rmspace))*"))throw new IllegalArgumentException("Некорректный --mod-http");}
   else if(flag.equals("--oob-data")){if(!value.matches("[a-zA-Z0-9]"))throw new IllegalArgumentException("OOB: один ASCII-символ");}
   else if(flag.equals("--round")){if(!value.matches("[1-9][0-9]?(?:-[1-9][0-9]?)?"))throw new IllegalArgumentException("Некорректный --round");}
   else {try{int n=Integer.parseInt(value);int max=flag.equals("--cache-ttl")?86400:flag.equals("--timeout")?30:flag.equals("--auto-mode")?3:255;if(n<0||n>max)throw new Exception();}catch(Exception e){throw new IllegalArgumentException("Некорректное значение "+flag);}}
   result.add(flag);result.add(value);
  }
  return result.toArray(new String[0]);
 }
 static List<String> tokenize(String s){
  ArrayList<String> out=new ArrayList<>();StringBuilder word=new StringBuilder();char quote=0;
  for(char c:s.toCharArray()){if(c=='\''||c=='"'){if(quote==0)quote=c;else if(quote==c)quote=0;else word.append(c);}else if(Character.isWhitespace(c)&&quote==0){if(word.length()>0){out.add(word.toString());word.setLength(0);}}else word.append(c);}
  if(quote!=0)throw new IllegalArgumentException("Незакрытые кавычки");if(word.length()>0)out.add(word.toString());if(out.size()>96)throw new IllegalArgumentException("Слишком много параметров");return out;
 }
}
