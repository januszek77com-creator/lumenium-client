package polar.ru.api.utils.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

public final class TaffneRender {
   public static final String MODE = "Taffne";
   private static final float[] C = new float[4];
   private static final float POP_MS = 170.0F;
   private static final float RIPPLE_MS = 480.0F;
   private static final float BAND_PERIOD_MS = 950.0F;
   private static final float BRACKET = 0.3F;

   private TaffneRender() {
   }

   public static void draw(class_4587 var0, List<BlockHighlightRender.Highlight> var1, int var2, long var3, long var5) {
      if (var2 != -1 && !var1.isEmpty()) {
         class_310 var7 = class_310.method_1551();
         class_243 var8 = var7.field_1773.method_19418().method_19326();
         var0.method_22903();
         var0.method_22904(-var8.field_1352, -var8.field_1351, -var8.field_1350);
         Matrix4f var9 = var0.method_23760().method_23761();
         int var10 = mix(var2, -1, 0.45F);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         class_289 var11 = class_289.method_1348();
         RenderSystem.defaultBlendFunc();
         class_287 var12 = var11.method_60827(class_5596.field_27382, class_290.field_1576);

         for (BlockHighlightRender.Highlight var14 : var1) {
            float var15 = BlockHighlightRender.fade(var3, var14.time(), var5);
            if (!(var15 <= 0.0F)) {
               float var16 = pop(var3 - var14.time());
               float var17 = var14.pos().method_10263() + 0.5F;
               float var18 = var14.pos().method_10264() + 0.5F;
               float var19 = var14.pos().method_10260() + 0.5F;
               float var20 = 0.5F * var16;
               gradientBox(var12, var9, var2, var15, var17 - var20, var18 - var20, var19 - var20, var17 + var20, var18 + var20, var19 + var20);
            }
         }

         class_286.method_43433(var12.method_60800());
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
         class_287 var27 = var11.method_60827(class_5596.field_27382, class_290.field_1576);

         for (BlockHighlightRender.Highlight var30 : var1) {
            float var33 = BlockHighlightRender.fade(var3, var30.time(), var5);
            if (!(var33 <= 0.0F)) {
               long var36 = var3 - var30.time();
               float var41 = pop(var36);
               float var43 = (float)(var36 % 950L) / 950.0F;
               float var21 = (float)Math.sin(Math.PI * var43) * 0.55F * var33;
               float var22 = 0.5F * var41 + 0.012F;
               float var23 = var30.pos().method_10263() + 0.5F;
               float var24 = var30.pos().method_10260() + 0.5F;
               float var25 = var30.pos().method_10264() + 0.5F - var22;
               float var26 = var25 + var43 * 2.0F * var22;
               bandRing(var27, var9, var10, var21, var23 - var22, var24 - var22, var23 + var22, var24 + var22, var26, 0.1F);
            }
         }

         class_286.method_43433(var27.method_60800());
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(1.6F);
         class_287 var29 = var11.method_60827(class_5596.field_29344, class_290.field_1576);

         for (BlockHighlightRender.Highlight var34 : var1) {
            float var37 = BlockHighlightRender.fade(var3, var34.time(), var5);
            if (!(var37 <= 0.0F)) {
               long var39 = var3 - var34.time();
               float var44 = pop(var39);
               float var46 = var34.pos().method_10263() + 0.5F;
               float var48 = var34.pos().method_10264() + 0.5F;
               float var50 = var34.pos().method_10260() + 0.5F;
               float var52 = 0.5F * var44;
               argb(mix(var2, -1, 0.2F), 0.35F * var37);
               wire(var29, var9, var46 - var52, var48 - var52, var50 - var52, var46 + var52, var48 + var52, var50 + var52);
               if ((float)var39 < 480.0F) {
                  float var53 = (float)var39 / 480.0F;
                  float var54 = 0.04F + 0.3F * (1.0F - (1.0F - var53) * (1.0F - var53) * (1.0F - var53));
                  argb(var10, 0.75F * (1.0F - var53) * var37);
                  wire(
                     var29,
                     var9,
                     var46 - var52 - var54,
                     var48 - var52 - var54,
                     var50 - var52 - var54,
                     var46 + var52 + var54,
                     var48 + var52 + var54,
                     var50 + var52 + var54
                  );
               }
            }
         }

         class_286.method_43433(var29.method_60800());
         RenderSystem.lineWidth(3.2F);
         class_287 var32 = var11.method_60827(class_5596.field_29344, class_290.field_1576);

         for (BlockHighlightRender.Highlight var38 : var1) {
            float var40 = BlockHighlightRender.fade(var3, var38.time(), var5);
            if (!(var40 <= 0.0F)) {
               float var42 = pop(var3 - var38.time());
               float var45 = var38.pos().method_10263() + 0.5F;
               float var47 = var38.pos().method_10264() + 0.5F;
               float var49 = var38.pos().method_10260() + 0.5F;
               float var51 = 0.5F * var42;
               argb(var10, var40);
               brackets(var32, var9, var45 - var51, var47 - var51, var49 - var51, var45 + var51, var47 + var51, var49 + var51, 0.3F * var42);
            }
         }

         class_286.method_43433(var32.method_60800());
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
         var0.method_22909();
      }
   }

   private static float pop(long var0) {
      if ((float)var0 >= 170.0F) {
         return 1.0F;
      }

      float var2 = Math.max(0.0F, (float)var0 / 170.0F) - 1.0F;
      float var3 = 1.70158F;
      float var4 = var3 + 1.0F;
      float var5 = 1.0F + var4 * var2 * var2 * var2 + var3 * var2 * var2;
      return 0.55F + 0.45F * var5;
   }

   private static int mix(int var0, int var1, float var2) {
      int var3 = var0 >> 16 & 0xFF;
      int var4 = var0 >> 8 & 0xFF;
      int var5 = var0 & 0xFF;
      int var6 = var1 >> 16 & 0xFF;
      int var7 = var1 >> 8 & 0xFF;
      int var8 = var1 & 0xFF;
      int var9 = (int)(var3 + (var6 - var3) * var2);
      int var10 = (int)(var4 + (var7 - var4) * var2);
      int var11 = (int)(var5 + (var8 - var5) * var2);
      return 0xFF000000 | var9 << 16 | var10 << 8 | var11;
   }

   private static void argb(int var0, float var1) {
      C[0] = (var0 >> 16 & 0xFF) / 255.0F;
      C[1] = (var0 >> 8 & 0xFF) / 255.0F;
      C[2] = (var0 & 0xFF) / 255.0F;
      float var2 = (var0 >>> 24) / 255.0F * var1;
      C[3] = var2 < 0.0F ? 0.0F : Math.min(var2, 1.0F);
   }

   private static void v(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.method_22918(var1, var2, var3, var4).method_22915(var5, var6, var7, var8);
   }

   private static void q(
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
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19,
      float var20
   ) {
      v(var0, var1, var5, var6, var7, var2, var3, var4, var8);
      v(var0, var1, var9, var10, var11, var2, var3, var4, var12);
      v(var0, var1, var13, var14, var15, var2, var3, var4, var16);
      v(var0, var1, var17, var18, var19, var2, var3, var4, var20);
   }

   private static void gradientBox(class_287 var0, Matrix4f var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      argb(var2, 1.0F);
      float var10 = C[0];
      float var11 = C[1];
      float var12 = C[2];
      float var13 = C[3];
      float var14 = 0.36F * var3 * var13;
      float var15 = 0.05F * var3 * var13;
      q(var0, var1, var10, var11, var12, var4, var5, var6, var14, var7, var5, var6, var14, var7, var5, var9, var14, var4, var5, var9, var14);
      q(var0, var1, var10, var11, var12, var4, var8, var6, var15, var7, var8, var6, var15, var7, var8, var9, var15, var4, var8, var9, var15);
      q(var0, var1, var10, var11, var12, var4, var5, var6, var14, var7, var5, var6, var14, var7, var8, var6, var15, var4, var8, var6, var15);
      q(var0, var1, var10, var11, var12, var4, var5, var9, var14, var7, var5, var9, var14, var7, var8, var9, var15, var4, var8, var9, var15);
      q(var0, var1, var10, var11, var12, var4, var5, var6, var14, var4, var5, var9, var14, var4, var8, var9, var15, var4, var8, var6, var15);
      q(var0, var1, var10, var11, var12, var7, var5, var6, var14, var7, var5, var9, var14, var7, var8, var9, var15, var7, var8, var6, var15);
   }

   private static void bandRing(class_287 var0, Matrix4f var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      if (!(var3 <= 0.001F)) {
         argb(var2, 1.0F);
         float var10 = C[0];
         float var11 = C[1];
         float var12 = C[2];
         float var13 = var3 * C[3];
         float var14 = var8 - var9;
         float var15 = var8 + var9;
         face(var0, var1, var10, var11, var12, var13, var4, var5, var6, var5, var14, var8, var15);
         face(var0, var1, var10, var11, var12, var13, var4, var7, var6, var7, var14, var8, var15);
         face(var0, var1, var10, var11, var12, var13, var4, var5, var4, var7, var14, var8, var15);
         face(var0, var1, var10, var11, var12, var13, var6, var5, var6, var7, var14, var8, var15);
      }
   }

   private static void face(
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
      q(var0, var1, var2, var3, var4, var6, var10, var7, 0.0F, var8, var10, var9, 0.0F, var8, var11, var9, var5, var6, var11, var7, var5);
      q(var0, var1, var2, var3, var4, var6, var11, var7, var5, var8, var11, var9, var5, var8, var12, var9, 0.0F, var6, var12, var7, 0.0F);
   }

   private static void ln(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      v(var0, var1, var2, var3, var4, C[0], C[1], C[2], C[3]);
      v(var0, var1, var5, var6, var7, C[0], C[1], C[2], C[3]);
   }

   private static void wire(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      ln(var0, var1, var2, var3, var4, var5, var3, var4);
      ln(var0, var1, var5, var3, var4, var5, var3, var7);
      ln(var0, var1, var5, var3, var7, var2, var3, var7);
      ln(var0, var1, var2, var3, var7, var2, var3, var4);
      ln(var0, var1, var2, var6, var4, var5, var6, var4);
      ln(var0, var1, var5, var6, var4, var5, var6, var7);
      ln(var0, var1, var5, var6, var7, var2, var6, var7);
      ln(var0, var1, var2, var6, var7, var2, var6, var4);
      ln(var0, var1, var2, var3, var4, var2, var6, var4);
      ln(var0, var1, var5, var3, var4, var5, var6, var4);
      ln(var0, var1, var5, var3, var7, var5, var6, var7);
      ln(var0, var1, var2, var3, var7, var2, var6, var7);
   }

   private static void brackets(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      for (int var9 = 0; var9 < 8; var9++) {
         float var10 = (var9 & 1) == 0 ? var2 : var5;
         float var11 = (var9 & 1) == 0 ? var8 : -var8;
         float var12 = (var9 & 2) == 0 ? var3 : var6;
         float var13 = (var9 & 2) == 0 ? var8 : -var8;
         float var14 = (var9 & 4) == 0 ? var4 : var7;
         float var15 = (var9 & 4) == 0 ? var8 : -var8;
         ln(var0, var1, var10, var12, var14, var10 + var11, var12, var14);
         ln(var0, var1, var10, var12, var14, var10, var12 + var13, var14);
         ln(var0, var1, var10, var12, var14, var10, var12, var14 + var15);
      }
   }
}
