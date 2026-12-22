package polar.ru.api.storages.implement;

import java.util.HashMap;
import java.util.Map;
import polar.ru.client.modules.Module;

public class LocalizationStorage {
   private final Map<String, String> en = new HashMap<>();
   private final Map<String, String> uk = new HashMap<>();
   private final Map<String, String> moduleDescEn = new HashMap<>();
   private final Map<String, String> moduleDescUk = new HashMap<>();
   private LocalizationStorage.Language language = LocalizationStorage.Language.ENGLISH;
   private final Map<String, String> translateCache = new HashMap<>();
   private final Map<String, String> moduleDescCache = new HashMap<>();

   public LocalizationStorage() {
      this.add("Mode", "Mode", "Mode");
      this.add("Mode", "Mode", "Mode");
      this.add("Style", "Style", "Style");
      this.add("Speed", "Speed", "Швидкість");
      this.add("Animation Speed", "Animation Speed", "Швидкість анімації");
      this.add("Rotation Speed", "Rotation Speed", "Швидкість обертання");
      this.add("Wave Speed", "Wave Speed", "Швидкість хвиль");
      this.add("Thread Speed", "Thread Speed", "Швидкість ниток");
      this.add("Distance", "Distance", "Дистанція");
      this.add("Size", "Size", "Розмір");
      this.add("Opacity", "Opacity", "Прозорість");
      this.add("Glow", "Glow", "Світіння");
      this.add("Normal", "Normal", "Звичайний");
      this.add("Line", "Line", "Лінія");
      this.add("Render Mode", "Render Mode", "Режим рендеру");
      this.add("Outline Fade", "Outline Fade", "Зникання обводки");
      this.add("Glow Strength", "Glow Strength", "Сила світіння");
      this.add("Animation Strength", "Animation Strength", "Сила анімації");
      this.add("Smoothness", "Smoothness", "Плавність");
      this.add("Animation", "Animation", "Анімація");
      this.add("Wing animation", "Wing Animation", "Анімація крил");
      this.add("Swing animation", "Swing Animation", "Анімація свінгу");
      this.add("Smooth Animation", "Smooth Animation", "Плавна анімація");
      this.add("Particle Type", "Particle Type", "Particle Type");
      this.add("Count", "Count", "Кількість");
      this.add("Priority", "Priority", "Пріоритет");
      this.add("Rotation", "Rotation", "Ротація");
      this.add("Bypass", "Bypass", "Обхід");
      this.add("Server", "Server", "Server");
      this.add("After Loot", "After Loot", "Після луту");
      this.add("Elements", "Elements", "Елементи");
      this.add("Watermark", "Watermark", "Watermark");
      this.add("Array List", "Array List", "Список модулів");
      this.add("Keybinds", "Key Binds", "Гарячі клавіші");
      this.add("Potions", "Potions", "Зілля");
      this.add("Target HUD", "Target HUD", "Target HUD");
      this.add("Notifications", "Notifications", "Сповіщення");
      this.add("Staff", "Staff", "Стаф");
      this.add("Session", "Session", "Сесія");
      this.add("Keystrokes", "Key Strokes", "Keystrokes");
      this.add("Information", "Information", "Інформація");
      this.add("Default", "Default", "Звичайний");
      this.add("Fancy", "Fancy", "Гарний");
      this.add("Shader", "Shader", "Shader");
      this.add("Threads", "Threads", "Threads");
      this.add("Scatter", "Scatter", "Розліт");
      this.add("Fall", "Fall", "Падіння");
      this.add("Return", "Return", "Повертатися");
      this.add("Teleport To Spawn", "Teleport to Spawn", "Телепортуватись на спавн");
      this.add("Image 1", "Image 1", "Image 1");
      this.add("Image 2", "Image 2", "Image 2");
      this.add("Ghosts", "Ghosts", "Привиди");
      this.add("Rider", "Rider", "Rider");
      this.add("Souls", "Souls", "Souls");
      this.add("Crystals", "Crystals", "Кристали");
      this.add("Collision", "Collision", "Колізія");
      this.add("Test", "Test", "Test");
      this.add("Attack Range", "Attack Range", "Дистанція атаки");
      this.add("Movement Only", "Only Movement", "Тільки рух");
      this.add("Only With Aura", "Only with Aura", "Тільки з Aura");
      this.add("Only With Aura", "Only with Aura", "Тільки з аурою");
      this.add("Right Hand X", "Right Hand X", "Right Hand X");
      this.add("Right Hand Y", "Right Hand Y", "Right Hand Y");
      this.add("Right Hand Z", "Right Hand Z", "Right Hand Z");
      this.add("Left Hand X", "Left Hand X", "Ліва рука X");
      this.add("Left Hand Y", "Left Hand Y", "Ліва рука Y");
      this.add("Left Hand Z", "Left Hand Z", "Ліва рука Z");
      this.add("Auto Takeoff", "Auto Takeoff", "Авто зліт");
      this.add("Bypass Grim", "Bypass Grim", "Обходити Grim");
      this.add("Wings", "Wings", "Крила");
      this.add("Wings 2", "Wings 2", "Крила 2");
      this.add("China Hat", "China Hat", "Китайський капелюх");
      this.add("Crown", "Crown", "Корона");
      this.add("Custom Rain", "Custom Rain", "Кастомний дощ");
      this.add("Figura", "Figura", "Figura");
      this.add("Ukrainska rota", "Ukrainska rota", "Українська рота");
      this.add("Scaffold", "Scaffold (gufno)", "Scaffold (gufno)");
      this.add("Gufno", "Gufno", "Гуфно");
      this.add("Polar", "Polar", "Полярна");
   }

   private void add(String key, String english, String ukrainian) {
      this.en.put(key, english);
      this.uk.put(key, ukrainian);
   }

   public LocalizationStorage.Language getLanguage() {
      return this.language;
   }

   public void setLanguage(LocalizationStorage.Language language) {
      this.language = language == null ? LocalizationStorage.Language.ENGLISH : language;
      this.language = language == null ? LocalizationStorage.Language.ENGLISH : language;
      this.translateCache.clear();
      this.moduleDescCache.clear();
   }

   public void cycleLanguage() {
      this.language = this.language.next();
      this.translateCache.clear();
      this.moduleDescCache.clear();
   }

   public String translateCategory(Module.ModuleCategory category) {
      return this.translate(category.getName());
   }

   public String translate(String key) {
      if (this.language.ordinal() >= 1) {
         return LocalizationExtra.translate(this, key);
      }

      if (key != null && !key.isEmpty()) {
         String cached = this.translateCache.get(key);
         if (cached != null) {
            return cached;
         }

         String result = switch (this.language) {
            case ENGLISH -> (String)this.en.getOrDefault(key, this.fallbackEnglish(key));
            case POLISH -> (String)this.uk.getOrDefault(key, this.fallbackUkrainian(key));
            default -> key;
         };
         this.translateCache.put(key, result);
         return result;
      } else {
         return key;
      }
   }

   public String translateModuleDescription(String description) {
      if (this.language.ordinal() >= 1) {
         return LocalizationExtra.description(description);
      }

      if (description != null && !description.isBlank() && !"NULLABLE".equalsIgnoreCase(description) && !"desc".equalsIgnoreCase(description)) {
         String cached = this.moduleDescCache.get(description);
         if (cached != null) {
            return cached;
         }

         String result = switch (this.language) {
            case ENGLISH -> (String)this.moduleDescEn.getOrDefault(description, description);
            case POLISH -> (String)this.moduleDescUk.getOrDefault(description, description);
            default -> description;
         };
         this.moduleDescCache.put(description, result);
         return result;
      } else {
         return "";
      }
   }

   public String fallbackEnglish(String key) {
      return key.chars().allMatch(ch -> ch < 128) ? this.humanizeAscii(key) : key;
   }

   private String fallbackUkrainian(String key) {
      if (this.uk.containsKey(key)) {
         return this.uk.get(key);
      } else {
         return key.chars().allMatch(ch -> ch < 128) ? this.humanizeAscii(key) : key;
      }
   }

   private String humanizeAscii(String key) {
      if (key.indexOf(32) >= 0) {
         return key;
      }

      String humanized = key.replaceAll("([a-z])([A-Z])", "$1 $2");
      humanized = humanized.replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2");
      return humanized.trim();
   }

   public enum Language {
      ENGLISH("English"),
      POLISH("Polski"),
      RUSSIAN("Русский");

      private final String displayName;

      Language(String displayName) {
         this.displayName = displayName;
      }

      public String getDisplayName() {
         return this.displayName;
      }

      public LocalizationStorage.Language next() {
         LocalizationStorage.Language[] values = values();
         return values[(this.ordinal() + 1) % values.length];
      }
   }
}
