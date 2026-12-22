package polar.ru.client.ui.clickgui;

import java.util.Locale;
import java.util.Map;
import polar.ru.polar;
import polar.ru.client.modules.Module;

public final class ClickGuiNames {
   private static final Map<String, String> GUI_NAMES = Map.of("Backtrack", "BackTrack", "ServDelayer", "ServDelayer");

   private ClickGuiNames() {
   }

   public static boolean isRenamed(Module module) {
      return module != null && GUI_NAMES.containsKey(module.getName());
   }

   public static String displayName(Module module) {
      String renamed = module == null ? null : GUI_NAMES.get(module.getName());
      if (renamed == null) {
         return module == null ? "" : module.getDisplayName();
      } else {
         return polar.INSTANCE != null && polar.INSTANCE.localizationStorage != null ? polar.INSTANCE.localizationStorage.translate(renamed) : renamed;
      }
   }

   public static boolean matches(Module module, String query) {
      String renamed = GUI_NAMES.get(module.getName());
      boolean nameMatch = renamed != null
         ? renamed.toLowerCase(Locale.ROOT).contains(query)
         : module.getName().toLowerCase(Locale.ROOT).contains(query) || module.getDisplayName().toLowerCase(Locale.ROOT).contains(query);
      return nameMatch || module.getDisplayDescription().toLowerCase(Locale.ROOT).contains(query);
   }
}
