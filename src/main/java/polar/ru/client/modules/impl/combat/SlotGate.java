package polar.ru.client.modules.impl.combat;

import java.util.Arrays;
import net.minecraft.class_1661;
import net.minecraft.class_310;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class SlotGate {
   private static final int N = 8;
   private static final ModeSetting[] MODES = new ModeSetting[8];
   private static final int[] ORIG = new int[8];
   private static final int[] TICKS = new int[8];
   private static final int[] LAST = new int[8];

   private SlotGate() {
   }

   public static void reg(int var0, ModeSetting var1) {
      MODES[var0] = var1;
      ORIG[var0] = -1;
   }

   public static boolean normal(int var0) {
      ModeSetting var1 = MODES[var0];
      return var1 != null && var1.is("Normal");
   }

   public static void write(class_1661 var0, int var1, int var2) {
      if (var0 != null) {
         if (!normal(var2)) {
            var0.field_7545 = var1;
         } else if (ORIG[var2] < 0 || var1 != ORIG[var2]) {
            if (ORIG[var2] < 0) {
               ORIG[var2] = var0.field_7545;
            }

            var0.field_7545 = var1;
            LAST[var2] = TICKS[var2];
         }
      }
   }

   public static void tick(class_310 var0, int var1) {
      TICKS[var1]++;
      if (ORIG[var1] >= 0) {
         if (!normal(var1) || TICKS[var1] - LAST[var1] >= 2) {
            release(var0, var1);
         }
      }
   }

   public static void release(class_310 var0, int var1) {
      int var2 = ORIG[var1];
      ORIG[var1] = -1;
      if (var2 >= 0 && var0 != null && var0.field_1724 != null) {
         var0.field_1724.method_31548().field_7545 = var2;
      }
   }

   static {
      Arrays.fill(ORIG, -1);
   }
}
