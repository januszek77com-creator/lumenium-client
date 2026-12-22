package polar.ru.client.modules.impl.movement;

import net.minecraft.class_243;
import net.minecraft.class_744;
import net.minecraft.class_746;
import polar.ru.client.modules.Module;

public final class NpcDoSpeed {
   public static final String NAME = "Npc";
   private static final double MATRIX_SPEED = 0.3;

   private NpcDoSpeed() {
   }

   public static void tick(Speed var0) {
      class_746 var1 = Module.mc.field_1724;
      if (var1 != null) {
         class_744 var2 = var1.field_3913;
         if (var2 != null) {
            float var3 = var2.field_3905;
            float var4 = var2.field_3907;
            if (var3 != 0.0F || var4 != 0.0F) {
               if (!var1.method_5799() && !var1.method_6128() && !var1.method_5715()) {
                  if (var1.method_24828()) {
                     var1.method_6043();
                  }

                  double var5 = Math.toRadians(var1.method_36454());
                  double var7 = Math.sin(var5);
                  double var9 = Math.cos(var5);
                  double var11 = var4 * var9 - var3 * var7;
                  double var13 = var3 * var9 + var4 * var7;
                  double var15 = Math.sqrt(var11 * var11 + var13 * var13);
                  if (!(var15 < 1.0E-4)) {
                     var11 /= var15;
                     var13 /= var15;
                     class_243 var17 = var1.method_18798();
                     double var18 = Math.sqrt(var17.field_1352 * var17.field_1352 + var17.field_1350 * var17.field_1350);
                     double var20 = Math.max(var18, 0.3);
                     var1.method_18800(var11 * var20, var17.field_1351, var13 * var20);
                  }
               }
            }
         }
      }
   }
}
