package polar.ru.api.utils.render.customrain;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

public final class CustomRainStreaks {
   private static final int STREAKS = 2600;
   private static final float SPAN = 22.0F;
   private static final float FALL_SPEED = 26.0F;
   private static final float LENGTH = 1.25F;

   private CustomRainStreaks() {
   }

   private static float hash(int var0) {
      var0 = var0 * 747796405 + 1013904223;
      var0 = (var0 >>> (var0 >>> 28) + 4 ^ var0) * 277803737;
      var0 = var0 >>> 22 ^ var0;
      return (var0 & 16777215) / 1.6777216E7F;
   }

   public static void draw(Matrix4f var0, float[] var1, int var2, int var3, int var4, int var5, int var6, int var7, float var8, long var9) {
      try {
         drawInternal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
      } catch (Throwable var12) {
      }
   }

   private static void drawInternal(Matrix4f var0, float[] var1, int var2, int var3, int var4, int var5, int var6, int var7, float var8, long var9) {
      if (var2 > 0 && var1.length >= var2 * var2 && !(var8 < 0.01F)) {
         float var11 = (float)(var9 / 1000000L % 3600000L) / 1000.0F;
         float var12 = 1.0F / Math.max(1, var7);
         RenderSystem.lineWidth(1.6F);
         class_287 var13 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
         boolean var14 = false;

         for (int var15 = 0; var15 < 2600; var15++) {
            int var16 = Math.min(var2 - 1, (int)(hash(var15 * 3 + 1) * var2));
            int var17 = Math.min(var2 - 1, (int)(hash(var15 * 3 + 2) * var2));
            float var18 = var1[var16 * var2 + var17];
            if (var18 == var18) {
               float var19 = var3 + var16 + hash(var15 * 7 + 11);
               float var20 = var4 + var17 + hash(var15 * 7 + 13);
               float var21 = var19 - var5;
               float var22 = var20 - var6;
               float var23 = (float)Math.sqrt(var21 * var21 + var22 * var22) * var12;
               if (!(var23 >= 1.0F)) {
                  float var24 = Math.min(1.0F, (1.0F - var23) * 4.0F);
                  float var25 = hash(var15 * 5 + 3);
                  float var26 = var11 * 1.1818181F * (0.9F + 0.2F * hash(var15 * 5 + 4)) + var25;
                  var26 -= (float)Math.floor(var26);
                  float var27 = var18 + 22.0F * (1.0F - var26);
                  float var28 = Math.max(var18 + 0.02F, var27 - 1.25F);
                  if (!(var27 <= var18 + 0.02F)) {
                     float var29 = 0.06F;
                     float var30 = 0.5F * var8 * var24;
                     var13.method_22918(var0, var19 + var29 * (var27 - var28), var27, var20).method_22915(0.75F, 0.86F, 1.0F, var30 * 0.15F);
                     var13.method_22918(var0, var19, var28, var20).method_22915(0.78F, 0.88F, 1.0F, var30);
                     var14 = true;
                  }
               }
            }
         }

         if (!var14) {
            var13.method_22918(var0, 0.0F, 0.0F, 0.0F).method_22915(0.0F, 0.0F, 0.0F, 0.0F);
            var13.method_22918(var0, 0.0F, 0.01F, 0.0F).method_22915(0.0F, 0.0F, 0.0F, 0.0F);
         }

         class_286.method_43433(var13.method_60800());
      }
   }
}
