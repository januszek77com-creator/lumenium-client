package polar.ru.api.utils.render.customrain;

import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2902.class_2903;

public final class SurfaceFinder {
   private SurfaceFinder() {
   }

   public static int top(class_638 var0, class_2903 var1, int var2, int var3) {
      int var4;
      try {
         var4 = var0.method_8624(var1, var2, var3);
      } catch (Throwable var11) {
         var4 = Integer.MIN_VALUE;
      }

      try {
         int var5 = var0.method_31607();
         class_310 var6 = class_310.method_1551();
         int var7 = var6 != null && var6.field_1724 != null ? var6.field_1724.method_31478() : var4;
         if (var7 <= var5) {
            var7 = Math.max(var4, var5 + 1);
         }

         if (var4 > var5 + 1 && var4 <= var7 + 1 && !var0.method_8320(new class_2338(var2, var4 - 1, var3)).method_26215()) {
            return var4;
         }

         if (var4 > var5 + 1
            && !var0.method_8320(new class_2338(var2, var7, var3)).method_26215()
            && !var0.method_8320(new class_2338(var2, var4 - 1, var3)).method_26215()) {
            return var4;
         }

         int var8 = var7 + 1;
         int var9 = Math.max(var5 + 1, var7 - 40);

         for (int var10 = var8; var10 >= var9; var10--) {
            if (!var0.method_8320(new class_2338(var2, var10 - 1, var3)).method_26215()) {
               return var10;
            }
         }
      } catch (Throwable var12) {
      }

      return var4;
   }
}
