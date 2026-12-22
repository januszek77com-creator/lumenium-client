package polar.ru.client.modules.impl.extra;

import java.util.function.Predicate;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2868;
import polar.ru.api.QClient;

final class X implements QClient {
   static boolean ready() {
      return mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && mc.method_1562() != null;
   }

   static String key(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         String var1 = var0.method_7909().method_7876();
         return var1 == null ? "" : var1;
      } else {
         return "";
      }
   }

   static int findHotbar(Predicate<String> var0) {
      class_1661 var1 = mc.field_1724.method_31548();

      for (int var2 = 0; var2 < 9; var2++) {
         String var3 = key(var1.method_5438(var2));
         if (!var3.isEmpty() && var0.test(var3)) {
            return var2;
         }
      }

      return -1;
   }

   static int selected() {
      return mc.field_1724.method_31548().field_7545;
   }

   static void select(int var0) {
      if (var0 >= 0 && var0 <= 8) {
         mc.field_1724.method_31548().field_7545 = var0;
         mc.method_1562().method_52787(new class_2868(var0));
      }
   }

   static void use(boolean var0) {
      mc.field_1690.field_1904.method_23481(var0);
   }

   static Object enumConst(String var0, String var1) {
      try {
         for (Object var5 : Class.forName(var0).getEnumConstants()) {
            if (((Enum)var5).name().equals(var1)) {
               return var5;
            }
         }
      } catch (Throwable var6) {
      }

      return null;
   }

   static boolean solidBelow(double var0, double var2, double var4) {
      class_2338 var6 = new class_2338((int)Math.floor(var0), (int)Math.floor(var2 - 0.01), (int)Math.floor(var4));
      class_2680 var7 = mc.field_1687.method_8320(var6);
      if (var7 == null) {
         return false;
      }

      class_265 var8 = var7.method_26220(mc.field_1687, var6);
      return var8 != null && !var8.method_1110();
   }

   static boolean supported(double var0, double var2, double var4, double var6) {
      return solidBelow(var0 - var6, var2, var4 - var6)
         || solidBelow(var0 + var6, var2, var4 - var6)
         || solidBelow(var0 - var6, var2, var4 + var6)
         || solidBelow(var0 + var6, var2, var4 + var6);
   }
}
