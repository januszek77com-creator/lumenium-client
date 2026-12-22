package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1703;
import net.minecraft.class_1713;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class InventoryManager extends Module {
   private final FloatSetting delay = new FloatSetting("Delay (ticks)", 2.0F, 0.0F, 10.0F, 1.0F);
   private int wait = 0;
   private static final String[] TYPES = new String[]{"_helmet", "_chestplate", "_leggings", "_boots"};

   public InventoryManager() {
      super("Inventory Manager", "Auto-equips the best armor while your inventory is open", Module.ModuleCategory.MISC);
      this.addSettings(this.delay);
   }

   private static int rank(String var0) {
      if (var0.isEmpty()) {
         return -1;
      } else if (var0.contains("netherite")) {
         return 6;
      } else if (var0.contains("diamond")) {
         return 5;
      } else if (var0.contains("iron")) {
         return 4;
      } else if (var0.contains("chainmail")) {
         return 3;
      } else if (var0.contains("golden")) {
         return 2;
      } else {
         return var0.contains("leather") ? 1 : 0;
      }
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (!X.ready() || mc.field_1755 == null || !mc.field_1755.getClass().getName().equals("net.minecraft.class_490")) {
         this.wait = 0;
      } else if (this.wait > 0) {
         this.wait--;
      } else {
         class_1703 var2 = mc.field_1724.field_7512;
         if (var2 != null && var2.field_7761 != null && var2.field_7761.size() >= 46) {
            Object var3 = X.enumConst("net.minecraft.class_1713", "QUICK_MOVE");
            if (var3 != null) {
               for (int var4 = 0; var4 < 4; var4++) {
                  int var5 = 5 + var4;
                  String var6 = X.key(var2.method_7611(var5).method_7677());
                  int var7 = -1;
                  int var8 = rank(var6);

                  for (int var9 = 9; var9 <= 44; var9++) {
                     String var10 = X.key(var2.method_7611(var9).method_7677());
                     if (var10.endsWith(TYPES[var4]) && rank(var10) > var8) {
                        var7 = var9;
                        var8 = rank(var10);
                     }
                  }

                  if (var7 >= 0) {
                     int var11 = var6.isEmpty() ? var7 : var5;
                     mc.field_1761.method_2906(var2.field_7763, var11, 0, (class_1713)var3, mc.field_1724);
                     this.wait = (int)this.delay.get();
                     return;
                  }
               }
            }
         }
      }
   }
}
