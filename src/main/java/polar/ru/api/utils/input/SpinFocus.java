package polar.ru.api.utils.input;

import polar.ru.api.events.implement.EventMoveInput;

public final class SpinFocus {
   private SpinFocus() {
   }

   private static double wrap(double var0) {
      var0 %= 360.0;
      if (var0 >= 180.0) {
         var0 -= 360.0;
      }

      if (var0 < -180.0) {
         var0 += 360.0;
      }

      return var0;
   }

   public static void fix(EventMoveInput var0, double var1, double var3, double var5, double var7, float var9) {
      float var10 = var0.getForward();
      float var11 = var0.getStrafe();
      if (var10 != 0.0F || var11 != 0.0F) {
         float var12 = (float)(Math.toDegrees(Math.atan2(var7 - var3, var5 - var1)) - 90.0);
         double var13 = wrap(Math.toDegrees(MovingUtil.direction(var12, var10, var11)));
         float var15 = 0.0F;
         float var16 = 0.0F;
         double var17 = Double.MAX_VALUE;

         for (float var19 = -1.0F; var19 <= 1.0F; var19++) {
            for (float var20 = -1.0F; var20 <= 1.0F; var20++) {
               if (var19 != 0.0F || var20 != 0.0F) {
                  double var21 = wrap(Math.toDegrees(MovingUtil.direction(var9, var19, var20)));
                  double var23 = Math.abs(wrap(var13 - var21));
                  if (var23 < var17) {
                     var17 = var23;
                     var15 = var19;
                     var16 = var20;
                  }
               }
            }
         }

         var0.setForward(var15);
         var0.setStrafe(var16);
      }
   }
}
