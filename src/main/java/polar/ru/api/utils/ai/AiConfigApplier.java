package polar.ru.api.utils.ai;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

final class AiConfigApplier {
   private static final Pattern NUMBER = Pattern.compile("-?\\d+(?:[.,]\\d+)?");
   private static final String OPEN_TAG = "[config]";
   private static final String CLOSE_TAG = "[/config]";

   private AiConfigApplier() {
   }

   static String extractConfig(String answer) {
      if (answer == null) {
         return null;
      }

      String lower = answer.toLowerCase(Locale.ROOT);
      int start = lower.indexOf("[config]");
      if (start < 0) {
         return null;
      }

      start += "[config]".length();
      int end = lower.indexOf("[/config]", start);
      String body = end >= 0 ? answer.substring(start, end) : answer.substring(start);
      return body.trim().isEmpty() ? null : body;
   }

   static String apply(String configBlock) {
      int applied = 0;
      List<String> unknown = new ArrayList<>();
      List<String> knownLines = new ArrayList<>();

      for (String rawLine : configBlock.replace("\r", "").split("\n")) {
         String line = rawLine.trim();
         if (line.startsWith("-")) {
            line = line.substring(1).trim();
         }

         if (!line.isEmpty() && !line.startsWith("//") && !line.startsWith("#")) {
            int splitAt = line.indexOf(58);
            if (splitAt < 0) {
               splitAt = line.indexOf(61);
               if (splitAt < 0) {
                  continue;
               }
            }

            String moduleName = stripDecorations(line.substring(0, splitAt));
            String rest = line.substring(splitAt + 1).trim();
            Module module = findModule(moduleName);
            if (module == null) {
               unknown.add(moduleName);
            } else if (isToggleWord(rest, true)) {
               applied += setModuleState(module, true);
               knownLines.add(module.getName() + ": on");
            } else if (isToggleWord(rest, false)) {
               applied += setModuleState(module, false);
               knownLines.add(module.getName() + ": off");
            } else {
               for (String entry : rest.split(",")) {
                  int valueAt = entry.indexOf(61);
                  if (valueAt >= 0) {
                     String settingName = stripDecorations(entry.substring(0, valueAt));
                     String value = stripDecorations(entry.substring(valueAt + 1));
                     if (!settingName.isEmpty() && !value.isEmpty()) {
                        int changed = applySetting(module, settingName, value);
                        if (changed > 0) {
                           applied += changed;
                           knownLines.add(module.getName() + "." + settingName + " = " + value);
                        } else {
                           unknown.add(module.getName() + "." + settingName);
                        }
                     }
                  }
               }
            }
         }
      }

      StringBuilder status = new StringBuilder();
      if (applied > 0) {
         status.append("Config zastosowany (").append(applied).append("): ");
         status.append(String.join("; ", knownLines));
      } else {
         status.append("Nie udalo sie zastosowac configu z tej odpowiedzi.");
      }

      if (!unknown.isEmpty()) {
         status.append(" | Nie znaleziono w kliencie: ").append(String.join(", ", unknown));
      }

      return status.toString();
   }

   private static int setModuleState(Module module, boolean state) {
      if (module.isEnable() != state) {
         module.setEnabled(state);
         return 1;
      } else {
         return 0;
      }
   }

   private static int applySetting(Module module, String settingName, String value) {
      Setting setting = findSetting(module, settingName);
      if (setting == null) {
         return applyListOption(module, settingName, value);
      }

      if (setting instanceof BooleanSetting booleanSetting) {
         Boolean parsed = parseBoolean(value);
         if (parsed != null) {
            booleanSetting.setState(parsed);
            return 1;
         } else {
            return 0;
         }
      } else if (setting instanceof ModeSetting modeSetting) {
         String option = resolveMode(modeSetting, value);
         if (option != null) {
            modeSetting.set(option);
            return 1;
         } else {
            return 0;
         }
      } else if (!(setting instanceof FloatSetting floatSetting)) {
         if (setting instanceof ListSetting listSetting) {
            for (BooleanSetting option : listSetting.getSettings()) {
               if (option.name().equalsIgnoreCase(settingName)) {
                  Boolean parsed = parseBoolean(value);
                  if (parsed != null) {
                     option.setState(parsed);
                     return 1;
                  }

                  return 0;
               }
            }

            return 0;
         } else if (setting instanceof TextSetting textSetting) {
            textSetting.setText(value);
            return 1;
         } else {
            return 0;
         }
      } else {
         Matcher matcher = NUMBER.matcher(value);
         if (matcher.find()) {
            try {
               floatSetting.setValue(Float.parseFloat(matcher.group().replace(',', '.')));
               return 1;
            } catch (NumberFormatException var12) {
            }
         }

         return 0;
      }
   }

   private static int applyListOption(Module module, String name, String value) {
      Boolean parsed = parseBoolean(value);
      if (parsed == null) {
         return 0;
      }

      for (Setting setting : module.getSettings()) {
         if (setting instanceof ListSetting listSetting) {
            for (BooleanSetting option : listSetting.getSettings()) {
               if (option.name().equalsIgnoreCase(name)) {
                  option.setState(parsed);
                  return 1;
               }
            }
         }
      }

      return 0;
   }

   private static Module findModule(String name) {
      ObjectListIterator var1 = ModuleClass.INSTANCE.getObject().iterator();

      while (var1.hasNext()) {
         Module module = (Module)var1.next();
         if (module.getName().equalsIgnoreCase(name)) {
            return module;
         }
      }

      var1 = ModuleClass.INSTANCE.getObject().iterator();

      while (var1.hasNext()) {
         Module module = (Module)var1.next();
         if (module.getDisplayName().equalsIgnoreCase(name)) {
            return module;
         }
      }

      return null;
   }

   private static Setting findSetting(Module module, String name) {
      for (Setting setting : module.getSettings()) {
         if (setting.name().equalsIgnoreCase(name)) {
            return setting;
         }
      }

      for (Setting setting : module.getSettings()) {
         if (setting.displayName().equalsIgnoreCase(name)) {
            return setting;
         }
      }

      return null;
   }

   private static String resolveMode(ModeSetting modeSetting, String value) {
      List<String> modes = modeSetting.getMods();

      for (String mode : modes) {
         if (mode.equalsIgnoreCase(value)) {
            return mode;
         }
      }

      for (String mode : modes) {
         if (mode.toLowerCase(Locale.ROOT).contains(value.toLowerCase(Locale.ROOT)) || value.toLowerCase(Locale.ROOT).contains(mode.toLowerCase(Locale.ROOT))) {
            return mode;
         }
      }

      return null;
   }

   private static Boolean parseBoolean(String value) {
      String clean = stripDecorations(value).toLowerCase(Locale.ROOT);
      if (clean.equals("on") || clean.equals("true") || clean.equals("1") || clean.equals("yes") || clean.equals("wlacz") || clean.equals("enabled")) {
         return Boolean.TRUE;
      } else {
         return !clean.equals("off")
               && !clean.equals("false")
               && !clean.equals("0")
               && !clean.equals("no")
               && !clean.equals("wylacz")
               && !clean.equals("disabled")
            ? null
            : Boolean.FALSE;
      }
   }

   private static boolean isToggleWord(String value, boolean state) {
      Boolean parsed = parseBoolean(value);
      return parsed != null && parsed == state;
   }

   private static String stripDecorations(String text) {
      return text.replace("*", "").replace("`", "").replace("\"", "").replace("'", "").trim();
   }
}
