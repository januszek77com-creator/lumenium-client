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

public final class NwmRender {
   public static final String MODE = "Nwm";
   private static final float POP_MS = 220.0F;
   private static final float[] C = new float[4];

   private NwmRender() {
   }

   public static void draw(class_4587 var0, List<BlockHighlightRender.Highlight> var1, int var2, long var3, long var5) {
      if (var2 != -1 && !var1.isEmpty()) {
         class_243 var7 = class_310.method_1551().field_1773.method_19418().method_19326();
         var0.method_22903();
         var0.method_22904(-var7.field_1352, -var7.field_1351, -var7.field_1350);
         Matrix4f var8 = var0.method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         class_289 var9 = class_289.method_1348();
         RenderSystem.defaultBlendFunc();
         class_287 var10 = var9.method_60827(class_5596.field_27382, class_290.field_1576);

         for (BlockHighlightRender.Highlight var12 : var1) {
            float var13 = BlockHighlightRender.fade(var3, var12.time(), var5);
            if (!(var13 <= 0.0F)) {
               long var14 = var3 - var12.time();
               float var16 = pop(var14);
               float var17 = 1.0F + 0.07F * (float)Math.sin(var14 * 0.006);
               float var18 = 0.5F * (0.62F + 0.38F * var16);
               float var19 = var12.pos().method_10263() + 0.5F;
               float var20 = var12.pos().method_10264() + 0.5F;
               float var21 = var12.pos().method_10260() + 0.5F;
               argb(var2, 1.0F);
               float var22 = C[3] * var13 * var17 * (0.35F + 0.2F * var16);
               fillBox(var10, var8, var19, var20, var21, var18, C[0], C[1], C[2], var22);
            }
         }

         class_286.method_43433(var10.method_60800());
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
         var10 = var9.method_60827(class_5596.field_27382, class_290.field_1576);

         for (BlockHighlightRender.Highlight var27 : var1) {
            float var29 = BlockHighlightRender.fade(var3, var27.time(), var5);
            if (!(var29 <= 0.0F)) {
               long var31 = var3 - var27.time();
               float var33 = pop(var31);
               float var35 = 1.0F + 0.12F * (float)Math.sin(var31 * 0.008);
               float var37 = var27.pos().method_10263() + 0.5F;
               float var39 = var27.pos().method_10264() + 0.5F;
               float var40 = var27.pos().method_10260() + 0.5F;
               argb(var2, 1.0F);
               float var41 = C[3] * var29 * var35 * 0.16F * var33;
               fillBox(var10, var8, var37, var39, var40, 0.5F * (0.62F + 0.38F * var33) + 0.012F, C[0], C[1], C[2], var41);
            }
         }

         class_286.method_43433(var10.method_60800());
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(2.0F);
         var10 = var9.method_60827(class_5596.field_29344, class_290.field_1576);

         for (BlockHighlightRender.Highlight var28 : var1) {
            float var30 = BlockHighlightRender.fade(var3, var28.time(), var5);
            if (!(var30 <= 0.0F)) {
               float var32 = pop(var3 - var28.time());
               float var15 = 0.5F * (0.62F + 0.38F * var32);
               float var34 = var28.pos().method_10263() + 0.5F;
               float var36 = var28.pos().method_10264() + 0.5F;
               float var38 = var28.pos().method_10260() + 0.5F;
               argb(mix(var2, -1, 0.45F), 1.0F);
               edges(var10, var8, var34, var36, var38, var15, C[0], C[1], C[2], Math.min(1.0F, C[3] * var30 * 0.95F));
            }
         }

         class_286.method_43433(var10.method_60800());
         RenderSystem.lineWidth(1.0F);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
         var0.method_22909();
      }
   }

   private static float pop(long var0) {
      float var2 = Math.max(0.0F, Math.min(1.0F, (float)var0 / 220.0F));
      float var3 = 1.0F - var2;
      return 1.0F - var3 * var3 * var3;
   }

   private static void fillBox(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      float var10 = var2 - var5;
      float var11 = var2 + var5;
      float var12 = var3 - var5;
      float var13 = var3 + var5;
      float var14 = var4 - var5;
      float var15 = var4 + var5;
      quad(var0, var1, var10, var13, var14, var11, var13, var14, var11, var13, var15, var10, var13, var15, var6, var7, var8, var9, 1.0F, 1.0F);
      quad(var0, var1, var10, var12, var15, var11, var12, var15, var11, var12, var14, var10, var12, var14, var6, var7, var8, var9, 0.55F, 0.55F);
      side(var0, var1, var10, var12, var14, var11, var12, var14, var11, var13, var14, var10, var13, var14, var6, var7, var8, var9, 0.8F);
      side(var0, var1, var11, var12, var15, var10, var12, var15, var10, var13, var15, var11, var13, var15, var6, var7, var8, var9, 0.8F);
      side(var0, var1, var10, var12, var15, var10, var12, var14, var10, var13, var14, var10, var13, var15, var6, var7, var8, var9, 0.68F);
      side(var0, var1, var11, var12, var14, var11, var12, var15, var11, var13, var15, var11, var13, var14, var6, var7, var8, var9, 0.68F);
   }

   private static void side(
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
      float var18
   ) {
      quad(
         var0,
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var8,
         var9,
         var10,
         var11,
         var12,
         var13,
         var14,
         var15,
         var16,
         var17,
         var18 * 0.8F,
         Math.min(1.0F, var18 * 1.12F)
      );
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
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      float var18,
      float var19
   ) {
      var0.method_22918(var1, var2, var3, var4).method_22915(var14 * var18, var15 * var18, var16 * var18, var17);
      var0.method_22918(var1, var5, var6, var7).method_22915(var14 * var18, var15 * var18, var16 * var18, var17);
      var0.method_22918(var1, var8, var9, var10).method_22915(var14 * var19, var15 * var19, var16 * var19, var17);
      var0.method_22918(var1, var11, var12, var13).method_22915(var14 * var19, var15 * var19, var16 * var19, var17);
   }

   private static void edges(class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      float var10 = var2 - var5;
      float var11 = var2 + var5;
      float var12 = var3 - var5;
      float var13 = var3 + var5;
      float var14 = var4 - var5;
      float var15 = var4 + var5;
      ln(var0, var1, var10, var12, var14, var11, var12, var14, var6, var7, var8, var9);
      ln(var0, var1, var11, var12, var14, var11, var12, var15, var6, var7, var8, var9);
      ln(var0, var1, var11, var12, var15, var10, var12, var15, var6, var7, var8, var9);
      ln(var0, var1, var10, var12, var15, var10, var12, var14, var6, var7, var8, var9);
      ln(var0, var1, var10, var13, var14, var11, var13, var14, var6, var7, var8, var9);
      ln(var0, var1, var11, var13, var14, var11, var13, var15, var6, var7, var8, var9);
      ln(var0, var1, var11, var13, var15, var10, var13, var15, var6, var7, var8, var9);
      ln(var0, var1, var10, var13, var15, var10, var13, var14, var6, var7, var8, var9);
      ln(var0, var1, var10, var12, var14, var10, var13, var14, var6, var7, var8, var9);
      ln(var0, var1, var11, var12, var14, var11, var13, var14, var6, var7, var8, var9);
      ln(var0, var1, var11, var12, var15, var11, var13, var15, var6, var7, var8, var9);
      ln(var0, var1, var10, var12, var15, var10, var13, var15, var6, var7, var8, var9);
   }

   private static void ln(
      class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      var0.method_22918(var1, var2, var3, var4).method_22915(var8, var9, var10, var11);
      var0.method_22918(var1, var5, var6, var7).method_22915(var8, var9, var10, var11);
   }

   private static int mix(int var0, int var1, float var2) {
      int var3 = (int)((var0 >>> 24 & 0xFF) * (1.0F - var2) + (var1 >>> 24 & 0xFF) * var2);
      int var4 = (int)((var0 >> 16 & 0xFF) * (1.0F - var2) + (var1 >> 16 & 0xFF) * var2);
      int var5 = (int)((var0 >> 8 & 0xFF) * (1.0F - var2) + (var1 >> 8 & 0xFF) * var2);
      int var6 = (int)((var0 & 0xFF) * (1.0F - var2) + (var1 & 0xFF) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   private static void argb(int var0, float var1) {
      C[0] = (var0 >> 16 & 0xFF) / 255.0F;
      C[1] = (var0 >> 8 & 0xFF) / 255.0F;
      C[2] = (var0 & 0xFF) / 255.0F;
      C[3] = Math.max(0.0F, Math.min(1.0F, (var0 >>> 24) / 255.0F * var1));
   }
}
