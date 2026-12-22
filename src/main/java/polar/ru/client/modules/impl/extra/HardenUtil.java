package polar.ru.client.modules.impl.extra;

import java.util.Random;
import net.minecraft.class_1268;
import net.minecraft.class_1661;
import net.minecraft.class_746;
import polar.ru.api.QClient;

public final class HardenUtil implements QClient {
   private static final Random RAND = new Random();

   private HardenUtil() {
   }

   public static boolean maceBlocked() {
      class_746 var0 = mc.field_1724;
      return var0 == null || var0.method_6115() || mc.field_1755 != null;
   }

   public static int maceCooldown() {
      return 10 + RAND.nextInt(3);
   }

   public static void pearlThrow(int var0) {
      class_746 var1 = mc.field_1724;
      if (var1 != null && mc.field_1761 != null && mc.field_1755 == null && var0 >= 0 && var0 <= 8) {
         class_1661 var2 = var1.method_31548();
         if (!var2.method_5438(var0).method_7960()) {
            int var3 = var2.field_7545;
            if (var0 != var3) {
               var2.field_7545 = var0;
            }

            try {
               mc.field_1761.method_2919(var1, class_1268.field_5808);
               var1.method_6104(class_1268.field_5808);
            } finally {
               if (var0 != var3) {
                  var2.field_7545 = var3;
               }
            }
         }
      }
   }
}
