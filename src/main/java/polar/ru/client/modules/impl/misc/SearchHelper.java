package polar.ru.client.modules.impl.misc;

import java.util.Locale;
import net.minecraft.class_1799;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;

public class SearchHelper extends Module {
   public static SearchHelper INSTANCE = new SearchHelper();
   public final BindSetting bind = new BindSetting("Bind", -1);

   public SearchHelper() {
      super("SearchHelper", "Searches the auction for the held item by bind", Module.ModuleCategory.MISC);
      this.addSettings(this.bind);
   }

   public void onBindPressed() {
      if (mc.field_1724 != null && mc.method_1562() != null && mc.field_1755 == null && this.bind.getKey() != -1) {
         class_1799 stack = mc.field_1724.method_6047();
         if (stack.method_7960()) {
            ChatUtils.sendMessage("§cTake an item into your hand!");
         } else {
            String itemName = this.cleanItemName(stack.method_7964().getString());
            if (!itemName.isBlank()) {
               mc.method_1562().method_45730("ah search " + itemName);
            }
         }
      }
   }

   private String cleanItemName(String name) {
      if (name == null) {
         return "";
      }

      String cleaned = name.replaceAll("\\[[^\\]]*\\]", " ").replaceAll("[^\\p{L}\\p{N} _.-]+", " ").replaceAll("\\s+", " ").trim();
      return cleaned.toLowerCase(Locale.ROOT);
   }
}
