package polar.ru.api.utils.render.blur;

import net.minecraft.class_310;
import net.minecraft.class_437;
import polar.ru.client.modules.impl.render.Interface;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.ui.AltManagerScreen;
import polar.ru.client.ui.BlockPickerScreen;
import polar.ru.client.ui.MainMenuScreen;
import polar.ru.client.ui.MenuPanel;

public final class LiquidBlurGate {
   private LiquidBlurGate() {
   }

   public static boolean shouldCapture() {
      try {
         class_310 var0 = class_310.method_1551();
         if (var0 == null) {
            return false;
         }

         class_437 var1 = var0.field_1755;
         if (!(var1 instanceof MenuPanel) && !(var1 instanceof MainMenuScreen) && !(var1 instanceof AltManagerScreen) && !(var1 instanceof BlockPickerScreen)) {
            Interface var2 = Interface.INSTANCE;
            if (var2 != null && var2.isEnable()) {
               for (Setting var4 : var2.getSettings()) {
                  if (var4 instanceof ListSetting var5) {
                     boolean var6 = false;
                     var6 |= safeIs(var5, "Watermark");
                     var6 |= safeIs(var5, "Armor");
                     var6 |= safeIs(var5, "Potions");
                     var6 |= safeIs(var5, "Cooldowns");
                     var6 |= safeIs(var5, "Custom Hotbar");
                     if (var6) {
                        return true;
                     }
                     break;
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      } catch (Throwable var7) {
         return true;
      }
   }

   private static boolean safeIs(ListSetting var0, String var1) {
      try {
         return var0.is(var1);
      } catch (Throwable var3) {
         return false;
      }
   }
}
