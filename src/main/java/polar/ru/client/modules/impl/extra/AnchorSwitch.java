package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1661;
import net.minecraft.class_3965;
import net.minecraft.class_746;
import polar.ru.api.QClient;

public final class AnchorSwitch implements QClient {
   private static int orig = -1;

   private AnchorSwitch() {
   }

   public static void interact(int var0, class_3965 var1, boolean var2) {
      class_746 var3 = mc.field_1724;
      if (var3 != null && mc.field_1761 != null) {
         class_1661 var4 = var3.method_31548();
         if (var4.field_7545 != var0) {
            if (orig == -1) {
               orig = var4.field_7545;
            }

            var4.field_7545 = var0;
         }

         class_1269 var5 = mc.field_1761.method_2896(var3, class_1268.field_5808, var1);
         if (var2 && var5.method_23665()) {
            var3.method_6104(class_1268.field_5808);
         }
      }
   }

   public static void restore() {
      class_746 var0 = mc.field_1724;
      int var1 = orig;
      orig = -1;
      if (var1 != -1 && var0 != null) {
         if (var0.method_31548().field_7545 != var1) {
            var0.method_31548().field_7545 = var1;
         }
      }
   }
}
