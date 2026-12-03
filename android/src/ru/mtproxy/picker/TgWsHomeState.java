package ru.mtproxy.picker;
/** Home-card controls must reflect service state, not merely the last tap. */
final class TgWsHomeState {
 static boolean busy(String state){return "unknown".equals(state)||"starting".equals(state)||"stopping".equals(state);}
 static boolean running(String state){return "running".equals(state);}
 static String label(String state){return "running".equals(state)?"Стоп":"starting".equals(state)?"Запускаем…":"stopping".equals(state)?"Останавливаем…":"unknown".equals(state)?"Проверяем…":"Запуск";}
}
