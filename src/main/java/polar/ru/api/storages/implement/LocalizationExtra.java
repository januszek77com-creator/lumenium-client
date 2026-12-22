package polar.ru.api.storages.implement;

import java.util.HashMap;
import java.util.Map;

public final class LocalizationExtra {
   private static final Map<String, String> PL = new HashMap<>();
   private static final Map<String, String> RU = new HashMap<>();

   private static void a(String var0, String var1, String var2) {
      PL.put(var0, var1);
      RU.put(var0, var2);
   }

   private LocalizationExtra() {
   }

   private static Map<String, String> map(String var0) {
      if ("POLISH".equals(var0)) {
         return PL;
      } else {
         return "RUSSIAN".equals(var0) ? RU : null;
      }
   }

   public static String translate(LocalizationStorage var0, String var1) {
      if (var1 != null && !var1.isEmpty()) {
         Map var2 = map(var0.getLanguage().name());
         String var3 = var2 == null ? null : (String)var2.get(var1);
         return var3 != null ? var3 : var0.fallbackEnglish(var1);
      } else {
         return var1;
      }
   }

   public static String description(String var0) {
      return var0 != null && !var0.isBlank() && !"NULLABLE".equalsIgnoreCase(var0) && !"desc".equalsIgnoreCase(var0) ? var0 : "";
   }

   public static String label(String var0, LocalizationStorage var1) {
      String var2 = var1.getLanguage().name();
      if ("POLISH".equals(var2)) {
         return "PL";
      } else {
         return "RUSSIAN".equals(var2) ? "RU" : var0;
      }
   }

   static {
      a("Mode", "Tryb", "Режим");
      a("Style", "Styl", "Стиль");
      a("Speed", "Predkosc", "Скорость");
      a("Animation Speed", "Predkosc animacji", "Скорость анимации");
      a("Rotation Speed", "Predkosc obrotu", "Скорость вращения");
      a("Wave Speed", "Predkosc fal", "Скорость волн");
      a("Thread Speed", "Predkosc nici", "Скорость нитей");
      a("Distance", "Dystans", "Дистанция");
      a("Size", "Rozmiar", "Размер");
      a("Opacity", "Przezroczystosc", "Прозрачность");
      a("Glow", "Poswiata", "Свечение");
      a("Normal", "Normalny", "Обычный");
      a("Line", "Linia", "Линия");
      a("Render Mode", "Tryb renderowania", "Режим рендера");
      a("Outline Fade", "Zanikanie obrysu", "Затухание обводки");
      a("Glow Strength", "Sila poswiaty", "Сила свечения");
      a("Animation Strength", "Sila animacji", "Сила анимации");
      a("Smoothness", "Plynnosc", "Плавность");
      a("Animation", "Animacja", "Анимация");
      a("Wing animation", "Animacja skrzydel", "Анимация крыльев");
      a("Swing animation", "Animacja zamachu", "Анимация взмаха");
      a("Smooth Animation", "Plynna animacja", "Плавная анимация");
      a("Particle Type", "Typ czasteczek", "Тип частиц");
      a("Count", "Ilosc", "Количество");
      a("Priority", "Priorytet", "Приоритет");
      a("Rotation", "Rotacja", "Ротация");
      a("Bypass", "Obejscie", "Обход");
      a("Server", "Serwer", "Сервер");
      a("After Loot", "Po lupie", "После лута");
      a("Elements", "Elementy", "Элементы");
      a("Watermark", "Znak wodny", "Водяной знак");
      a("Array List", "Lista modulow", "Список модулей");
      a("Keybinds", "Skroty klawiszowe", "Горячие клавиши");
      a("Potions", "Mikstury", "Зелья");
      a("Target HUD", "Target HUD", "Target HUD");
      a("Notifications", "Powiadomienia", "Уведомления");
      a("Staff", "Administracja", "Стафф");
      a("Session", "Sesja", "Сессия");
      a("Keystrokes", "Wcisniecia klawiszy", "Нажатия клавиш");
      a("Information", "Informacje", "Информация");
      a("Default", "Domyslny", "Стандартный");
      a("Fancy", "Ozdobny", "Красивый");
      a("Shader", "Shader", "Шейдер");
      a("Threads", "Nici", "Нити");
      a("Scatter", "Rozrzut", "Разлёт");
      a("Fall", "Opadanie", "Падение");
      a("Return", "Powrot", "Возврат");
      a("Teleport To Spawn", "Teleport na spawn", "Телепорт на спавн");
      a("Image 1", "Obraz 1", "Картинка 1");
      a("Image 2", "Obraz 2", "Картинка 2");
      a("Ghosts", "Duchy", "Призраки");
      a("Rider", "Jezdziec", "Наездник");
      a("Souls", "Dusze", "Души");
      a("Crystals", "Krysztaly", "Кристаллы");
      a("Collision", "Kolizja", "Коллизия");
      a("Test", "Test", "Тест");
      a("Attack Range", "Zasieg ataku", "Дистанция атаки");
      a("Movement Only", "Tylko ruch", "Только движение");
      a("Only With Aura", "Tylko z Aura", "Только с Aura");
      a("Right Hand X", "Prawa reka X", "Правая рука X");
      a("Right Hand Y", "Prawa reka Y", "Правая рука Y");
      a("Right Hand Z", "Prawa reka Z", "Правая рука Z");
      a("Left Hand X", "Lewa reka X", "Левая рука X");
      a("Left Hand Y", "Lewa reka Y", "Левая рука Y");
      a("Left Hand Z", "Lewa reka Z", "Левая рука Z");
      a("Auto Takeoff", "Auto start", "Авто взлёт");
      a("Bypass Grim", "Obejscie Grim", "Обход Grim");
      a("Wings", "Skrzydla", "Крылья");
      a("Wings 2", "Skrzydla 2", "Крылья 2");
      a("China Hat", "Chinski kapelusz", "Китайская шляпа");
      a("Crown", "Korona", "Корона");
      a("Custom Rain", "Wlasny deszcz", "Кастомный дождь");
      a("Figura", "Figura", "Figura");
      a("Ukrainska rota", "Ukrainska rota", "Украинская рота");
      a("Scaffold", "Scaffold", "Scaffold");
      a("Gufno", "Gufno", "Гуфно");
      a("Polar", "Polarna", "Полярная");
      a("Combat", "Walka", "Бой");
      a("Movement", "Ruch", "Движение");
      a("Visuals", "Wizualne", "Визуал");
      a("Util", "Narzedzia", "Утилиты");
      a("Player", "Gracz", "Игрок");
      a("Search...", "Szukaj...", "Поиск...");
   }
}
