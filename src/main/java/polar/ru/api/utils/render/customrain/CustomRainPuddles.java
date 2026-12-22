package polar.ru.api.utils.render.customrain;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.client.modules.impl.render.CustomRain;

public final class CustomRainPuddles {
   private static final float WET_Y = 0.012F;
   private static final float PUDDLE_Y = 0.016F;
   private static final float SHEEN_Y = 0.02F;
   private static final float RIPPLE_Y = 0.026F;
   private static final float RIPPLE_LIFE = 1.15F;
   private static final int MAX_RIPPLES = 220;
   private static final int RING_SEGMENTS = 20;
   private static final int MAX_R = 32;
   private static int ox;
   private static int oz;
   private static int size;
   private static float[] top = new float[0];
   private static boolean[] water = new boolean[0];
   private static float[] vAlpha = new float[0];
   private static long builtAt;
   private static int builtPx = Integer.MIN_VALUE;
   private static int builtPz = Integer.MIN_VALUE;
   private static int builtKey;
   private static final float[] rx = new float[220];
   private static final float[] ry = new float[220];
   private static final float[] rz = new float[220];
   private static final long[] rt = new long[220];
   private static int rCount;
   private static long lastFrame;
   private static float spawnAcc;
   private static long seed = -7046029254386353131L;
   private static boolean failed;

   private CustomRainPuddles() {
   }

   public static void render(class_4587 var0, CustomRain var1) {
      if (!failed && var1 != null) {
         try {
            draw(var0, var1);
         } catch (Throwable var3) {
            failed = true;
         }
      }
   }

   private static void draw(class_4587 var0, CustomRain var1) {
      float var2 = var1.getWetness();
      class_310 var3 = class_310.method_1551();
      class_638 var4 = var3.field_1687;
      class_746 var5 = var3.field_1724;
      if (!(var2 < 0.01F) && var4 != null && var5 != null) {
         int var6 = var5.method_31477();
         int var7 = var5.method_31479();
         int var8 = Math.min(32, var1.getRadius());
         float var9 = var1.getPuddleAmount();
         float var10 = var1.getPuddleScale();
         long var11 = System.nanoTime();
         int var13 = var8 * 31 + Float.floatToIntBits(var9) * 17 + Float.floatToIntBits(var10);
         if (var13 != builtKey || Math.abs(var6 - builtPx) > 3 || Math.abs(var7 - builtPz) > 3 || var11 - builtAt > 1500000000L || size == 0) {
            rebuild(var4, var6, var7, var8, var9, var10);
            builtKey = var13;
            builtPx = var6;
            builtPz = var7;
            builtAt = var11;
         }

         float var14 = lastFrame == 0L ? 0.016F : Math.min(0.1F, (float)(var11 - lastFrame) / 1.0E9F);
         lastFrame = var11;
         spawnRipples(var1, var14, var11);
         class_243 var15 = var3.field_1773.method_19418().method_19326();
         var0.method_22903();
         var0.method_22904(-var15.field_1352, -var15.field_1351, -var15.field_1350);
         Matrix4f var16 = var0.method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         class_289 var17 = class_289.method_1348();
         float var18 = (float)(var11 / 1000000L % 3600000L) / 1000.0F;
         float var19 = 1.0F / Math.max(1, var8);
         int var20 = 2 * size + 1;
         RenderSystem.defaultBlendFunc();
         class_287 var21 = var17.method_60827(class_5596.field_27382, class_290.field_1576);

         for (int var22 = 0; var22 < size; var22++) {
            for (int var23 = 0; var23 < size; var23++) {
               float var24 = top[var22 * size + var23];
               if (var24 == var24) {
                  float var25 = ox + var22;
                  float var26 = oz + var23;
                  float var27 = edgeFade(var25 + 0.5F - var6, var26 + 0.5F - var7, var19);
                  if (!(var27 <= 0.0F)) {
                     float var28 = 0.0F * var2 * var27;
                     quad(var21, var16, 0.4F, 0.7F, 0.95F, var25, var24 + 0.012F, var26, 1.0F, var28, var28, var28, var28);
                     boolean var10000 = water[var22 * size + var23];
                     if (!(var9 <= 0.001F)) {
                        int var29 = 2 * var22 * var20 + 2 * var23;
                        float var30 = 0.38F * var2 * var27;

                        for (int var31 = 0; var31 < 2; var31++) {
                           for (int var32 = 0; var32 < 2; var32++) {
                              int var33 = var29 + var31 * var20 + var32;
                              float var34 = vAlpha[var33];
                              float var35 = vAlpha[var33 + var20];
                              float var36 = vAlpha[var33 + var20 + 1];
                              float var37 = vAlpha[var33 + 1];
                              if (!(var34 + var35 + var36 + var37 <= 0.002F)) {
                                 quad(
                                    var21,
                                    var16,
                                    0.55F,
                                    0.82F,
                                    1.0F,
                                    var25 + var31 * 0.5F,
                                    var24 + 0.016F,
                                    var26 + var32 * 0.5F,
                                    0.5F,
                                    var34 * var30,
                                    var35 * var30,
                                    var36 * var30,
                                    var37 * var30
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         class_286.method_43433(var21.method_60800());
         if (var9 > 0.001F) {
            RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
            class_287 var40 = var17.method_60827(class_5596.field_27382, class_290.field_1576);

            for (int var42 = 0; var42 < size; var42++) {
               for (int var44 = 0; var44 < size; var44++) {
                  float var46 = top[var42 * size + var44];
                  if (var46 == var46 && !water[var42 * size + var44]) {
                     float var48 = ox + var42;
                     float var50 = oz + var44;
                     float var52 = edgeFade(var48 + 0.5F - var6, var50 + 0.5F - var7, var19);
                     if (!(var52 <= 0.0F)) {
                        int var54 = 2 * var42 * var20 + 2 * var44;
                        float var56 = var2 * var52;

                        for (int var58 = 0; var58 < 2; var58++) {
                           for (int var59 = 0; var59 < 2; var59++) {
                              int var60 = var54 + var58 * var20 + var59;
                              float var61 = vAlpha[var60];
                              float var62 = vAlpha[var60 + var20];
                              float var63 = vAlpha[var60 + var20 + 1];
                              float var64 = vAlpha[var60 + 1];
                              if (!(var61 + var62 + var63 + var64 <= 0.002F)) {
                                 float var38 = var48 + var58 * 0.5F;
                                 float var39 = var50 + var59 * 0.5F;
                                 quad(
                                    var40,
                                    var16,
                                    0.65F,
                                    0.88F,
                                    1.0F,
                                    var38,
                                    var46 + 0.02F,
                                    var39,
                                    0.5F,
                                    var61 * shimmer(var18, var38, var39) * var56,
                                    var62 * shimmer(var18, var38 + 0.5F, var39) * var56,
                                    var63 * shimmer(var18, var38 + 0.5F, var39 + 0.5F) * var56,
                                    var64 * shimmer(var18, var38, var39 + 0.5F) * var56
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }

            class_286.method_43433(var40.method_60800());
            RenderSystem.defaultBlendFunc();
         }

         if (rCount > 0) {
            RenderSystem.lineWidth(1.5F);
            class_287 var41 = var17.method_60827(class_5596.field_29344, class_290.field_1576);

            for (int var43 = 0; var43 < rCount; var43++) {
               float var45 = (float)(var11 - rt[var43]) / 1.0E9F;
               if (!(var45 < 0.0F) && !(var45 > 1.15F)) {
                  float var47 = var45 / 1.15F;
                  float var49 = edgeFade(rx[var43] - var6, rz[var43] - var7, var19);
                  float var51 = (1.0F - var47) * (1.0F - var47) * 0.6F * var2 * var49;
                  float var53 = 1.0F - (1.0F - var47) * (1.0F - var47);
                  ring(var41, var16, rx[var43], ry[var43] + 0.026F, rz[var43], 0.06F + 0.4F * var53, var51);
                  if (var47 > 0.18F) {
                     float var55 = (var47 - 0.18F) / 0.82F;
                     float var57 = 1.0F - (1.0F - var55) * (1.0F - var55);
                     ring(var41, var16, rx[var43], ry[var43] + 0.026F, rz[var43], 0.04F + 0.24F * var57, var51 * 0.6F);
                  }
               }
            }

            class_286.method_43433(var41.method_60800());
         }

         CustomRainStreaks.draw(var16, top, size, ox, oz, var6, var7, var8, var2, var11);
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
         var0.method_22909();
      }
   }

   private static float edgeFade(float var0, float var1, float var2) {
      float var3 = (float)Math.sqrt(var0 * var0 + var1 * var1) * var2;
      return var3 >= 1.0F ? 0.0F : Math.min(1.0F, (1.0F - var3) * 4.0F);
   }

   private static float shimmer(float var0, float var1, float var2) {
      return 0.1F + 0.7F * (0.5F + 0.5F * (float)Math.sin(var0 * 1.3F + var1 * 2.1F + var2 * 1.7F));
   }

   private static void rebuild(class_638 var0, int var1, int var2, int var3, float var4, float var5) {
      size = var3 * 2 + 1;
      ox = var1 - var3;
      oz = var2 - var3;
      if (top.length != size * size) {
         top = new float[size * size];
         water = new boolean[size * size];
      }

      int var6 = 2 * size + 1;
      if (vAlpha.length != var6 * var6) {
         vAlpha = new float[var6 * var6];
      }

      class_2339 var7 = new class_2339();
      float var10000 = 0.75F - 0.45F * var4;
      float var8 = -0.3F;

      for (int var9 = 0; var9 < size; var9++) {
         for (int var10 = 0; var10 < size; var10++) {
            int var11 = ox + var9;
            int var12 = oz + var10;
            int var13 = var9 * size + var10;
            top[var13] = Float.NaN;
            water[var13] = false;
            var7.method_10103(var11, 0, var12);
            if (var0.method_8477(var7)) {
               int var14 = SurfaceFinder.top(var0, class_2903.field_13197, var11, var12);
               int var15 = var14 - 1;
               if (var15 > var0.method_31607()) {
                  class_2338 var16 = new class_2338(var11, var15, var12);
                  class_2680 var17 = var0.method_8320(var16);
                  if (!var17.method_26215()) {
                     class_3610 var18 = var17.method_26227();
                     if (!var18.method_15769()) {
                        top[var13] = var15 + var18.method_15763(var0, var16);
                        water[var13] = true;
                     } else {
                        class_265 var19 = var17.method_26220(var0, var16);
                        if (var19.method_1110()) {
                           top[var13] = var15;
                        } else {
                           top[var13] = (float)(var15 + var19.method_1105(class_2351.field_11052));
                        }
                     }
                  }
               }
            }
         }
      }

      for (int var20 = 0; var20 < var6; var20++) {
         for (int var21 = 0; var21 < var6; var21++) {
            float var22 = fbm((ox + var20 * 0.5F) * var5, (oz + var21 * 0.5F) * var5);
            int var10001 = var20 * var6 + var21;
            float var10002 = var8 - 0.06F;
            float var10003 = var8 + 0.06F;
            vAlpha[var10001] = 0.85F;
         }
      }
   }

   private static void spawnRipples(CustomRain var0, float var1, long var2) {
      int var4 = 0;

      for (int var5 = 0; var5 < rCount; var5++) {
         if ((float)(var2 - rt[var5]) / 1.0E9F <= 1.15F) {
            rx[var4] = rx[var5];
            ry[var4] = ry[var5];
            rz[var4] = rz[var5];
            rt[var4] = rt[var5];
            var4++;
         }
      }

      rCount = var4;
      if (size != 0) {
         spawnAcc = spawnAcc + var0.getSplashesPerTick() * 20.0F * 0.22F * var1;

         while (spawnAcc >= 1.0F) {
            spawnAcc--;
            if (rCount >= 220) {
               spawnAcc = 0.0F;
               break;
            }

            for (int var9 = 0; var9 < 6; var9++) {
               int var6 = Math.min(size - 1, (int)(rnd() * size));
               int var7 = Math.min(size - 1, (int)(rnd() * size));
               float var8 = top[var6 * size + var7];
               if (var8 == var8) {
                  rx[rCount] = ox + var6 + rnd();
                  rz[rCount] = oz + var7 + rnd();
                  ry[rCount] = var8;
                  rt[rCount] = var2;
                  rCount++;
                  break;
               }
            }
         }
      }
   }

   private static float rnd() {
      seed = seed ^ seed << 13;
      seed = seed ^ seed >>> 7;
      seed = seed ^ seed << 17;
      return (float)(seed >>> 40) / 1.6777216E7F;
   }

   private static float fract(float var0) {
      return var0 - (float)Math.floor(var0);
   }

   private static float hash(float var0, float var1) {
      float var2 = fract(var0 * 123.34F);
      float var3 = fract(var1 * 456.21F);
      float var4 = var2 * (var2 + 45.32F) + var3 * (var3 + 45.32F);
      var2 += var4;
      var3 += var4;
      return fract(var2 * var3);
   }

   private static float noise(float var0, float var1) {
      float var2 = (float)Math.floor(var0);
      float var3 = (float)Math.floor(var1);
      float var4 = var0 - var2;
      float var5 = var1 - var3;
      var4 = var4 * var4 * (3.0F - 2.0F * var4);
      var5 = var5 * var5 * (3.0F - 2.0F * var5);
      float var6 = hash(var2, var3);
      float var7 = hash(var2 + 1.0F, var3);
      float var8 = hash(var2, var3 + 1.0F);
      float var9 = hash(var2 + 1.0F, var3 + 1.0F);
      float var10 = var6 + (var7 - var6) * var4;
      float var11 = var8 + (var9 - var8) * var4;
      return var10 + (var11 - var10) * var5;
   }

   private static float fbm(float var0, float var1) {
      float var2 = 0.0F;
      float var3 = 0.5F;

      for (int var4 = 0; var4 < 4; var4++) {
         var2 += var3 * noise(var0, var1);
         var0 *= 2.03F;
         var1 *= 2.03F;
         var3 *= 0.5F;
      }

      return var2;
   }

   private static float smooth(float var0, float var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, (var2 - var0) / (var1 - var0)));
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   private static void v(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.method_22918(var1, var2, var3, var4).method_22915(var5, var6, var7, var8);
   }

   private static void quad(
      class_287 var0,
      Matrix4f var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      float var13 = var5 + var8;
      float var14 = var7 + var8;
      v(var0, var1, var5, var6, var7, var2, var3, var4, var9);
      v(var0, var1, var13, var6, var7, var2, var3, var4, var10);
      v(var0, var1, var13, var6, var14, var2, var3, var4, var11);
      v(var0, var1, var5, var6, var14, var2, var3, var4, var12);
   }

   private static void ring(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6) {
      if (!(var6 <= 0.003F)) {
         for (int var7 = 0; var7 < 20; var7++) {
            double var8 = (Math.PI * 2) * var7 / 20.0;
            double var10 = (Math.PI * 2) * (var7 + 1) / 20.0;
            v(var0, var1, var2 + (float)Math.cos(var8) * var5, var3, var4 + (float)Math.sin(var8) * var5, 0.82F, 0.92F, 1.0F, var6);
            v(var0, var1, var2 + (float)Math.cos(var10) * var5, var3, var4 + (float)Math.sin(var10) * var5, 0.82F, 0.92F, 1.0F, var6);
         }
      }
   }
}
