package polar.ru.api.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10142;
import net.minecraft.class_1058;
import net.minecraft.class_1068;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_276;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_640;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;
import polar.ru.api.QClient;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.blur.LiquidBlurGate;
import polar.ru.api.utils.render.compat.GpuCompat;
import polar.ru.api.utils.render.glow.GlowCallback;
import polar.ru.api.utils.render.glow.GlowProgram;
import polar.ru.api.utils.scissor.ScissorUtils;

public final class RenderUtils implements QClient {
   private static final ConcurrentHashMap<String, class_2960> skinCache = new ConcurrentHashMap<>();
   private static final UUID DEFAULT_SKIN_UUID = new UUID(0L, 0L);
   private static class_276 liquidBlurBuffer1;
   private static class_276 liquidBlurBuffer2;
   private static class_276 liquidBlurResultBuffer;
   private static int liquidBlurLastWidth = -1;
   private static int liquidBlurLastHeight = -1;
   private static boolean liquidBlurHalfRes = false;
   private static float liquidBlurOffset = 1.0F;
   private static boolean liquidBlurBroken = false;
   private static boolean liquidBlurUsedLastFrame = false;
   private static boolean liquidBlurUsedThisFrame = false;
   private static boolean liquidBlurComputedThisFrame = false;
   private static final int LIQUID_BLUR_ITERATIONS = 4;
   private static final class_276[] LIQUID_BLUR_BUFFERS = new class_276[2];

   public static void beginLiquidBlurFrame() {
      liquidBlurUsedLastFrame = liquidBlurUsedThisFrame;
      liquidBlurUsedThisFrame = false;
      liquidBlurComputedThisFrame = false;
      if (liquidBlurUsedLastFrame && LiquidBlurGate.shouldCapture()) {
         computeLiquidBlur();
      }
   }

   public static void ensureLiquidBlur() {
      if (!liquidBlurBroken && !liquidBlurComputedThisFrame) {
         computeLiquidBlur();
      }
   }

   private static void computeLiquidBlur() {
      liquidBlurComputedThisFrame = true;
      if (!liquidBlurBroken) {
         try {
            int fbWidth = mc.method_22683().method_4489();
            int fbHeight = mc.method_22683().method_4506();
            int guiScale = (int)mc.method_22683().method_4495();
            int divisor = guiScale >= 2 ? 2 : 1;
            if (GpuCompat.isConservativeMode()) {
               divisor *= 2;
            }

            int bufWidth = divisor > 1 ? Math.max(1, fbWidth / divisor) : fbWidth;
            int bufHeight = divisor > 1 ? Math.max(1, fbHeight / divisor) : fbHeight;
            if (liquidBlurBuffer1 == null
               || liquidBlurBuffer2 == null
               || liquidBlurLastWidth != fbWidth
               || liquidBlurLastHeight != fbHeight
               || liquidBlurHalfRes != divisor > 1) {
               deleteLiquidBlurBuffers();
               liquidBlurBuffer1 = createLiquidBlurBuffer(bufWidth, bufHeight);
               liquidBlurBuffer2 = createLiquidBlurBuffer(bufWidth, bufHeight);
               liquidBlurLastWidth = fbWidth;
               liquidBlurLastHeight = fbHeight;
               liquidBlurHalfRes = divisor > 1;
            }

            class_5944 kawaseDown = mc.method_62887().method_62947(ShaderUtils.kawaseDown);
            class_5944 kawaseUp = mc.method_62887().method_62947(ShaderUtils.kawaseUp);
            float scaledW = mc.method_22683().method_4486();
            float scaledH = mc.method_22683().method_4502();
            float texelScale = divisor > 1 ? (float)bufWidth / fbWidth : 1.0F;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            blitLiquidBlurPass(kawaseDown, mc.method_1522(), liquidBlurBuffer1, fbWidth, fbHeight, scaledW, scaledH, 1.0F);
            LIQUID_BLUR_BUFFERS[0] = liquidBlurBuffer1;
            LIQUID_BLUR_BUFFERS[1] = liquidBlurBuffer2;
            class_276[] buffers = LIQUID_BLUR_BUFFERS;

            for (int i = 1; i < 4; i++) {
               class_276 src = buffers[(i + 1) % 2];
               class_276 dst = buffers[i % 2];
               blitLiquidBlurPass(kawaseDown, src, dst, src.field_1482, src.field_1481, scaledW, scaledH, texelScale);
            }

            for (int i = 0; i < 4; i++) {
               class_276 src = buffers[i % 2];
               class_276 dst = buffers[(i + 1) % 2];
               blitLiquidBlurPass(kawaseUp, src, dst, src.field_1482, src.field_1481, scaledW, scaledH, texelScale);
            }

            liquidBlurResultBuffer = buffers[0];
            RenderSystem.disableBlend();
            mc.method_1522().method_1235(true);
            RenderSystem.setShaderTexture(0, 0);
         } catch (Throwable t) {
            liquidBlurBroken = true;
            deleteLiquidBlurBuffers();

            try {
               mc.method_1522().method_1235(true);
               RenderSystem.setShaderTexture(0, 0);
            } catch (Throwable var15) {
            }

            System.err.println("[Lumenium] Liquid blur disabled after GPU error: " + t);
         }
      }
   }

   public static void requestLiquidBlur() {
   }

   public static int getLiquidBlurTexture() {
      return liquidBlurResultBuffer != null ? liquidBlurResultBuffer.method_30277() : 0;
   }

   public static void setLiquidBlurOffset(float offset) {
      liquidBlurOffset = offset;
   }

   private static void blitLiquidBlurPass(class_5944 shader, class_276 src, class_276 dst, int texW, int texH, float quadW, float quadH, float offsetMul) {
      dst.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
      dst.method_1230();
      dst.method_1235(true);
      RenderSystem.setShader(shader);
      src.method_35610();
      RenderSystem.setShaderTexture(0, src.method_30277());
      setKawaseUniforms(shader, texW, texH, offsetMul);
      drawFullscreenQuad(quadW, quadH);
      src.method_1242();
      dst.method_1240();
   }

   private static void setKawaseUniforms(class_5944 shader, int texW, int texH, float offsetMul) {
      class_284 res = shader.method_34582("Resolution");
      class_284 off = shader.method_34582("Offset");
      class_284 sat = shader.method_34582("Saturation");
      class_284 tintI = shader.method_34582("TintIntensity");
      class_284 tintC = shader.method_34582("TintColor");
      if (res != null) {
         res.method_1255(1.0F / texW, 1.0F / texH);
      }

      if (off != null) {
         off.method_1251(liquidBlurOffset * offsetMul);
      }

      if (sat != null) {
         sat.method_1251(1.0F);
      }

      if (tintI != null) {
         tintI.method_1251(0.0F);
      }

      if (tintC != null) {
         tintC.method_1249(1.0F, 1.0F, 1.0F);
      }
   }

   private static void drawFullscreenQuad(float w, float h) {
      class_287 bb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      bb.method_22912(0.0F, 0.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      bb.method_22912(0.0F, h, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      bb.method_22912(w, h, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      bb.method_22912(w, 0.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      class_286.method_43433(bb.method_60800());
   }

   private static class_276 createLiquidBlurBuffer(int w, int h) {
      w = Math.max(1, w);
      h = Math.max(1, h);
      class_276 fb = new class_6367(w, h, false);
      RenderSystem.bindTexture(fb.method_30277());
      GL30.glTexParameteri(3553, 10241, 9729);
      GL30.glTexParameteri(3553, 10240, 9729);
      RenderSystem.bindTexture(0);
      return fb;
   }

   private static void deleteLiquidBlurBuffers() {
      if (liquidBlurBuffer1 != null) {
         liquidBlurBuffer1.method_1238();
         liquidBlurBuffer1 = null;
      }

      if (liquidBlurBuffer2 != null) {
         liquidBlurBuffer2.method_1238();
         liquidBlurBuffer2 = null;
      }

      liquidBlurResultBuffer = null;
   }

   public static void cleanupLiquidBlur() {
      deleteLiquidBlurBuffers();
      liquidBlurLastWidth = -1;
      liquidBlurLastHeight = -1;
      liquidBlurHalfRes = false;
      liquidBlurBroken = false;
      liquidBlurUsedLastFrame = false;
      liquidBlurUsedThisFrame = false;
      liquidBlurComputedThisFrame = false;
   }

   public static void drawHudItem(class_332 context, class_1799 stack, float x, float y, float scale, float z) {
      if (context != null && stack != null && !stack.method_7960()) {
         class_4587 matrices = context.method_51448();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         matrices.method_22903();
         matrices.method_46416(x, y, z);
         matrices.method_22905(scale, scale, 1.0F);
         context.method_51427(stack, 0, 0);
         matrices.method_22909();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(true);
      }
   }

   public static void drawGradient6Rect(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int leftTopColor,
      int leftBottomColor,
      int centerTopColor,
      int centerBottomColor,
      int rightTopColor,
      int rightBottomColor
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.gradient6Rect);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_284 smoothnessUniform = shader.method_34582("Smoothness");
      class_284 leftTopColorUniform = shader.method_34582("LeftTopColor");
      class_284 leftBottomColorUniform = shader.method_34582("LeftBottomColor");
      class_284 centerTopColorUniform = shader.method_34582("CenterTopColor");
      class_284 centerBottomColorUniform = shader.method_34582("CenterBottomColor");
      class_284 rightTopColorUniform = shader.method_34582("RightTopColor");
      class_284 rightBottomColorUniform = shader.method_34582("RightBottomColor");
      if (sizeUniform != null) {
         sizeUniform.method_1255(width, height);
      }

      if (radiusUniform != null) {
         radiusUniform.method_35657(radius, radius, radius, radius);
      }

      if (smoothnessUniform != null) {
         smoothnessUniform.method_1251(1.0F);
      }

      if (leftTopColorUniform != null) {
         int a = leftTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         leftTopColorUniform.method_35657((leftTopColor >> 16 & 0xFF) / 255.0F, (leftTopColor >> 8 & 0xFF) / 255.0F, (leftTopColor & 0xFF) / 255.0F, a / 255.0F);
      }

      if (leftBottomColorUniform != null) {
         int a = leftBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         leftBottomColorUniform.method_35657(
            (leftBottomColor >> 16 & 0xFF) / 255.0F, (leftBottomColor >> 8 & 0xFF) / 255.0F, (leftBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (centerTopColorUniform != null) {
         int a = centerTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         centerTopColorUniform.method_35657(
            (centerTopColor >> 16 & 0xFF) / 255.0F, (centerTopColor >> 8 & 0xFF) / 255.0F, (centerTopColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (centerBottomColorUniform != null) {
         int a = centerBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         centerBottomColorUniform.method_35657(
            (centerBottomColor >> 16 & 0xFF) / 255.0F, (centerBottomColor >> 8 & 0xFF) / 255.0F, (centerBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (rightTopColorUniform != null) {
         int a = rightTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         rightTopColorUniform.method_35657(
            (rightTopColor >> 16 & 0xFF) / 255.0F, (rightTopColor >> 8 & 0xFF) / 255.0F, (rightTopColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (rightBottomColorUniform != null) {
         int a = rightBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         rightBottomColorUniform.method_35657(
            (rightBottomColor >> 16 & 0xFF) / 255.0F, (rightBottomColor >> 8 & 0xFF) / 255.0F, (rightBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
      buffer.method_22918(matrix, x, y, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x, y + height, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x + width, y + height, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x + width, y, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShader(ShaderUtils.gradient6Rect);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.disableBlend();
   }

   public static void drawShadow(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float softness,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.shadowRect);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float extendedWidth = width + softness * 2.0F;
      float extendedHeight = height + softness * 2.0F;
      float drawX = x - softness;
      float drawY = y - softness;
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 softnessUniform = shader.method_34582("Softness");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_284 topLeftColorUniform = shader.method_34582("TopLeftColor");
      class_284 topRightColorUniform = shader.method_34582("TopRightColor");
      class_284 bottomLeftColorUniform = shader.method_34582("BottomLeftColor");
      class_284 bottomRightColorUniform = shader.method_34582("BottomRightColor");
      if (sizeUniform != null) {
         sizeUniform.method_1255(extendedWidth, extendedHeight);
      }

      if (softnessUniform != null) {
         softnessUniform.method_1251(softness);
      }

      if (radiusUniform != null) {
         radiusUniform.method_1251(radius);
      }

      if (topLeftColorUniform != null) {
         int a = topLeftColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         topLeftColorUniform.method_35657((topLeftColor >> 16 & 0xFF) / 255.0F, (topLeftColor >> 8 & 0xFF) / 255.0F, (topLeftColor & 0xFF) / 255.0F, a / 255.0F);
      }

      if (topRightColorUniform != null) {
         int a = topRightColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         topRightColorUniform.method_35657(
            (topRightColor >> 16 & 0xFF) / 255.0F, (topRightColor >> 8 & 0xFF) / 255.0F, (topRightColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (bottomLeftColorUniform != null) {
         int a = bottomLeftColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         bottomLeftColorUniform.method_35657(
            (bottomLeftColor >> 16 & 0xFF) / 255.0F, (bottomLeftColor >> 8 & 0xFF) / 255.0F, (bottomLeftColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (bottomRightColorUniform != null) {
         int a = bottomRightColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         bottomRightColorUniform.method_35657(
            (bottomRightColor >> 16 & 0xFF) / 255.0F, (bottomRightColor >> 8 & 0xFF) / 255.0F, (bottomRightColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
      buffer.method_22918(matrix, drawX, drawY, 0.0F).method_22913(0.0F, 0.0F);
      buffer.method_22918(matrix, drawX, drawY + extendedHeight, 0.0F).method_22913(0.0F, 1.0F);
      buffer.method_22918(matrix, drawX + extendedWidth, drawY + extendedHeight, 0.0F).method_22913(1.0F, 1.0F);
      buffer.method_22918(matrix, drawX + extendedWidth, drawY, 0.0F).method_22913(1.0F, 0.0F);
      RenderSystem.setShader(ShaderUtils.shadowRect);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.disableBlend();
   }

   public static void drawShadow(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      drawShadow(matrices, x, y, width, height, radius, 10.0F, topLeftColor, topRightColor, bottomLeftColor, bottomRightColor);
   }

   public static void drawShadow(class_4587 matrices, float x, float y, float width, float height, float radius, float softness, int color) {
      drawShadow(matrices, x, y, width, height, radius, softness, color, color, color, color);
   }

   public static void drawShadow(class_4587 matrices, float x, float y, float width, float height, float radius, int color) {
      drawShadow(matrices, x, y, width, height, radius, 10.0F, color, color, color, color);
   }

   public static void drawShadow(class_4587 matrices, float x, float y, float width, float height, int color) {
      drawShadow(matrices, x, y, width, height, 0.0F, 10.0F, color, color, color, color);
   }

   public static void drawShadow(class_4587 matrices, float x, float y, float width, float height, float radius, float softness, int topColor, int bottomColor) {
      drawShadow(matrices, x, y, width, height, radius, softness, topColor, topColor, bottomColor, bottomColor);
   }

   public static void drawShadowHorizontal(
      class_4587 matrices, float x, float y, float width, float height, float radius, float softness, int leftColor, int rightColor
   ) {
      drawShadow(matrices, x, y, width, height, radius, softness, leftColor, rightColor, leftColor, rightColor);
   }

   public static void drawShadow(
      class_4587 matrices, float x, float y, float width, float height, float radius, float softness, float offsetX, float offsetY, int color
   ) {
      drawShadow(matrices, x + offsetX, y + offsetY, width, height, radius, softness, color, color, color, color);
   }

   public static void drawShadow(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float softness,
      float offsetX,
      float offsetY,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      drawShadow(matrices, x + offsetX, y + offsetY, width, height, radius, softness, topLeftColor, topRightColor, bottomLeftColor, bottomRightColor);
   }

   public static void drawShadow6(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float softness,
      int leftTopColor,
      int leftBottomColor,
      int centerTopColor,
      int centerBottomColor,
      int rightTopColor,
      int rightBottomColor
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.shadow6Rect);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float extendedWidth = width + softness * 2.0F;
      float extendedHeight = height + softness * 2.0F;
      float drawX = x - softness;
      float drawY = y - softness;
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 softnessUniform = shader.method_34582("Softness");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_284 leftTopColorUniform = shader.method_34582("LeftTopColor");
      class_284 leftBottomColorUniform = shader.method_34582("LeftBottomColor");
      class_284 centerTopColorUniform = shader.method_34582("CenterTopColor");
      class_284 centerBottomColorUniform = shader.method_34582("CenterBottomColor");
      class_284 rightTopColorUniform = shader.method_34582("RightTopColor");
      class_284 rightBottomColorUniform = shader.method_34582("RightBottomColor");
      if (sizeUniform != null) {
         sizeUniform.method_1255(extendedWidth, extendedHeight);
      }

      if (softnessUniform != null) {
         softnessUniform.method_1251(softness);
      }

      if (radiusUniform != null) {
         radiusUniform.method_1251(radius);
      }

      if (leftTopColorUniform != null) {
         int a = leftTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         leftTopColorUniform.method_35657((leftTopColor >> 16 & 0xFF) / 255.0F, (leftTopColor >> 8 & 0xFF) / 255.0F, (leftTopColor & 0xFF) / 255.0F, a / 255.0F);
      }

      if (leftBottomColorUniform != null) {
         int a = leftBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         leftBottomColorUniform.method_35657(
            (leftBottomColor >> 16 & 0xFF) / 255.0F, (leftBottomColor >> 8 & 0xFF) / 255.0F, (leftBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (centerTopColorUniform != null) {
         int a = centerTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         centerTopColorUniform.method_35657(
            (centerTopColor >> 16 & 0xFF) / 255.0F, (centerTopColor >> 8 & 0xFF) / 255.0F, (centerTopColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (centerBottomColorUniform != null) {
         int a = centerBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         centerBottomColorUniform.method_35657(
            (centerBottomColor >> 16 & 0xFF) / 255.0F, (centerBottomColor >> 8 & 0xFF) / 255.0F, (centerBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (rightTopColorUniform != null) {
         int a = rightTopColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         rightTopColorUniform.method_35657(
            (rightTopColor >> 16 & 0xFF) / 255.0F, (rightTopColor >> 8 & 0xFF) / 255.0F, (rightTopColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      if (rightBottomColorUniform != null) {
         int a = rightBottomColor >> 24 & 0xFF;
         if (a == 0) {
            a = 255;
         }

         rightBottomColorUniform.method_35657(
            (rightBottomColor >> 16 & 0xFF) / 255.0F, (rightBottomColor >> 8 & 0xFF) / 255.0F, (rightBottomColor & 0xFF) / 255.0F, a / 255.0F
         );
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
      buffer.method_22918(matrix, drawX, drawY, 0.0F).method_22913(0.0F, 0.0F);
      buffer.method_22918(matrix, drawX, drawY + extendedHeight, 0.0F).method_22913(0.0F, 1.0F);
      buffer.method_22918(matrix, drawX + extendedWidth, drawY + extendedHeight, 0.0F).method_22913(1.0F, 1.0F);
      buffer.method_22918(matrix, drawX + extendedWidth, drawY, 0.0F).method_22913(1.0F, 0.0F);
      RenderSystem.setShader(ShaderUtils.shadow6Rect);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.disableBlend();
   }

   public static void drawTexture(
      class_4587 matrices, class_2960 texture, float x, float y, float width, float height, float u1, float v1, float u2, float v2, int color
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderTexture(0, texture);
      Matrix4f matrix = matrices.method_23760().method_23761();
      int alpha = color >> 24 & 0xFF;
      if (alpha == 0) {
         alpha = 255;
      }

      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = alpha / 255.0F;
      RenderSystem.setShader(class_10142.field_53880);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22918(matrix, x, y, 0.0F).method_22913(u1, v1).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x, y + height, 0.0F).method_22913(u1, v2).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x + width, y + height, 0.0F).method_22913(u2, v2).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x + width, y, 0.0F).method_22913(u2, v1).method_22915(r, g, b, a);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.setShaderTexture(0, 0);
      RenderSystem.disableBlend();
   }

   public static void drawImage(class_4587 matrices, class_2960 texture, float x, float y, float width, float height, int color) {
      drawTexture(matrices, texture, x, y, width, height, 0.0F, 0.0F, 1.0F, 1.0F, color);
   }

   public static void drawImage(class_4587 matrices, String namespace, String path, float x, float y, float width, float height, int color) {
      drawImage(matrices, class_2960.method_60655(namespace, path), x, y, width, height, color);
   }

   public static void drawSprite(class_4587 matrices, class_1058 sprite, float x, float y, float size, int color) {
      drawTexture(
         matrices, sprite.method_45852(), x, y, size, size, sprite.method_4594(), sprite.method_4593(), sprite.method_4577(), sprite.method_4575(), color
      );
   }

   public static void drawPlayerHead(class_4587 matrices, class_1657 player, float x, float y, float size, float radius, float hurtPercent) {
      if (player != null) {
         class_2960 skinTexture = getSkinTexture(player);
         drawHeadInternal(matrices, skinTexture, x, y, size, radius, 1.0F, hurtPercent);
      }
   }

   public static void drawPlayerHead(class_4587 matrices, String username, float x, float y, float size, float radius) {
      drawPlayerHead(matrices, username, x, y, size, radius, 1.0F, 0.0F);
   }

   public static void drawPlayerHead(class_4587 matrices, String username, float x, float y, float size, float radius, float alpha, float hurtPercent) {
      if (username != null && !username.isEmpty()) {
         class_2960 skinTexture = getSkinTextureByName(username);
         drawHeadInternal(matrices, skinTexture, x, y, size, radius, alpha, hurtPercent);
      }
   }

   public static void drawPlayerHead(class_4587 matrices, UUID uuid, float x, float y, float size, float radius) {
      drawPlayerHead(matrices, uuid, x, y, size, radius, 1.0F, 0.0F);
   }

   public static void drawPlayerHead(class_4587 matrices, UUID uuid, float x, float y, float size, float radius, float alpha, float hurtPercent) {
      if (uuid != null) {
         class_2960 skinTexture = getSkinTextureByUUID(uuid);
         drawHeadInternal(matrices, skinTexture, x, y, size, radius, alpha, hurtPercent);
      }
   }

   public static void drawPlayerHead(class_4587 matrices, class_640 entry, float x, float y, float size, float radius) {
      drawPlayerHead(matrices, entry, x, y, size, radius, 1.0F, 0.0F);
   }

   public static void drawPlayerHead(class_4587 matrices, class_640 entry, float x, float y, float size, float radius, float alpha, float hurtPercent) {
      if (entry != null) {
         class_2960 skinTexture = entry.method_52810().comp_1626();
         if (skinTexture == null) {
            skinTexture = class_1068.method_4648(entry.method_2966().getId()).comp_1626();
         }

         drawHeadInternal(matrices, skinTexture, x, y, size, radius, alpha, hurtPercent);
      }
   }

   public static void drawPlayerHead(class_4587 matrices, class_2960 skinTexture, float x, float y, float size, float radius) {
      drawHeadInternal(matrices, skinTexture, x, y, size, radius, 1.0F, 0.0F);
   }

   public static void drawRoundedImage(class_4587 matrices, class_2960 texture, float x, float y, float size, float radius, float alpha) {
      if (texture != null) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderTexture(0, texture);
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.face);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_284 locationUniform = shader.method_34582("location");
         class_284 sizeUniform = shader.method_34582("size");
         class_284 radiusUniform = shader.method_34582("radius");
         class_284 alphaUniform = shader.method_34582("alpha");
         class_284 uUniform = shader.method_34582("u");
         class_284 vUniform = shader.method_34582("v");
         class_284 wUniform = shader.method_34582("w");
         class_284 hUniform = shader.method_34582("h");
         class_284 hurtPercentUniform = shader.method_34582("hurtPercent");
         if (locationUniform != null) {
            locationUniform.method_1255(x, y);
         }

         if (sizeUniform != null) {
            sizeUniform.method_1255(size, size);
         }

         if (radiusUniform != null) {
            radiusUniform.method_1251(radius);
         }

         if (alphaUniform != null) {
            alphaUniform.method_1251(alpha);
         }

         if (uUniform != null) {
            uUniform.method_1251(0.0F);
         }

         if (vUniform != null) {
            vUniform.method_1251(0.0F);
         }

         if (wUniform != null) {
            wUniform.method_1251(1.0F);
         }

         if (hUniform != null) {
            hUniform.method_1251(1.0F);
         }

         if (hurtPercentUniform != null) {
            hurtPercentUniform.method_1251(0.0F);
         }

         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
         buffer.method_22918(matrix, x, y, 0.0F).method_22913(0.0F, 0.0F);
         buffer.method_22918(matrix, x, y + size, 0.0F).method_22913(0.0F, 1.0F);
         buffer.method_22918(matrix, x + size, y + size, 0.0F).method_22913(1.0F, 1.0F);
         buffer.method_22918(matrix, x + size, y, 0.0F).method_22913(1.0F, 0.0F);
         RenderSystem.setShader(ShaderUtils.face);
         class_286.method_43433(buffer.method_60800());
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.disableBlend();
      }
   }

   private static void drawHeadInternal(class_4587 matrices, class_2960 skinTexture, float x, float y, float size, float radius, float alpha, float hurtPercent) {
      if (skinTexture == null) {
         skinTexture = class_1068.method_4648(DEFAULT_SKIN_UUID).comp_1626();
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderTexture(0, skinTexture);
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.face);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_284 locationUniform = shader.method_34582("location");
      class_284 sizeUniform = shader.method_34582("size");
      class_284 radiusUniform = shader.method_34582("radius");
      class_284 alphaUniform = shader.method_34582("alpha");
      class_284 uUniform = shader.method_34582("u");
      class_284 vUniform = shader.method_34582("v");
      class_284 wUniform = shader.method_34582("w");
      class_284 hUniform = shader.method_34582("h");
      class_284 hurtPercentUniform = shader.method_34582("hurtPercent");
      if (locationUniform != null) {
         locationUniform.method_1255(x, y);
      }

      if (sizeUniform != null) {
         sizeUniform.method_1255(size, size);
      }

      if (radiusUniform != null) {
         radiusUniform.method_1251(radius);
      }

      if (alphaUniform != null) {
         alphaUniform.method_1251(alpha);
      }

      if (uUniform != null) {
         uUniform.method_1251(0.125F);
      }

      if (vUniform != null) {
         vUniform.method_1251(0.125F);
      }

      if (wUniform != null) {
         wUniform.method_1251(0.125F);
      }

      if (hUniform != null) {
         hUniform.method_1251(0.125F);
      }

      if (hurtPercentUniform != null) {
         hurtPercentUniform.method_1251(hurtPercent);
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
      buffer.method_22918(matrix, x, y, 0.0F).method_22913(0.0F, 0.0F);
      buffer.method_22918(matrix, x, y + size, 0.0F).method_22913(0.0F, 1.0F);
      buffer.method_22918(matrix, x + size, y + size, 0.0F).method_22913(1.0F, 1.0F);
      buffer.method_22918(matrix, x + size, y, 0.0F).method_22913(1.0F, 0.0F);
      RenderSystem.setShader(ShaderUtils.face);
      class_286.method_43433(buffer.method_60800());
      drawHeadOverlay(matrices, skinTexture, x, y, size, radius, alpha, hurtPercent);
      RenderSystem.setShaderTexture(0, 0);
      RenderSystem.disableBlend();
   }

   private static void drawHeadOverlay(class_4587 matrices, class_2960 skinTexture, float x, float y, float size, float radius, float alpha, float hurtPercent) {
      RenderSystem.setShaderTexture(0, skinTexture);
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.face);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_284 locationUniform = shader.method_34582("location");
      class_284 sizeUniform = shader.method_34582("size");
      class_284 radiusUniform = shader.method_34582("radius");
      class_284 alphaUniform = shader.method_34582("alpha");
      class_284 uUniform = shader.method_34582("u");
      class_284 vUniform = shader.method_34582("v");
      class_284 wUniform = shader.method_34582("w");
      class_284 hUniform = shader.method_34582("h");
      class_284 hurtPercentUniform = shader.method_34582("hurtPercent");
      if (locationUniform != null) {
         locationUniform.method_1255(x, y);
      }

      if (sizeUniform != null) {
         sizeUniform.method_1255(size, size);
      }

      if (radiusUniform != null) {
         radiusUniform.method_1251(radius);
      }

      if (alphaUniform != null) {
         alphaUniform.method_1251(alpha);
      }

      if (uUniform != null) {
         uUniform.method_1251(0.625F);
      }

      if (vUniform != null) {
         vUniform.method_1251(0.125F);
      }

      if (wUniform != null) {
         wUniform.method_1251(0.125F);
      }

      if (hUniform != null) {
         hUniform.method_1251(0.125F);
      }

      if (hurtPercentUniform != null) {
         hurtPercentUniform.method_1251(hurtPercent);
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
      buffer.method_22918(matrix, x, y, 0.0F).method_22913(0.0F, 0.0F);
      buffer.method_22918(matrix, x, y + size, 0.0F).method_22913(0.0F, 1.0F);
      buffer.method_22918(matrix, x + size, y + size, 0.0F).method_22913(1.0F, 1.0F);
      buffer.method_22918(matrix, x + size, y, 0.0F).method_22913(1.0F, 0.0F);
      RenderSystem.setShader(ShaderUtils.face);
      class_286.method_43433(buffer.method_60800());
   }

   private static class_2960 getSkinTexture(class_1657 player) {
      if (mc.method_1562() == null) {
         return class_1068.method_4648(player.method_5667()).comp_1626();
      }

      class_640 entry = mc.method_1562().method_2871(player.method_5667());
      return entry != null ? entry.method_52810().comp_1626() : class_1068.method_4648(player.method_5667()).comp_1626();
   }

   private static class_2960 getSkinTextureByName(String username) {
      String key = username.toLowerCase(Locale.ROOT);
      class_2960 cachedTexture = skinCache.get(key);
      if (cachedTexture != null) {
         return cachedTexture;
      }

      if (mc.method_1562() != null) {
         for (class_640 entry : mc.method_1562().method_2880()) {
            if (entry.method_2966().getName().equalsIgnoreCase(username)) {
               class_2960 texture = entry.method_52810().comp_1626();
               skinCache.put(key, texture);
               return texture;
            }
         }
      }

      if (mc.field_1687 != null) {
         for (class_1657 player : mc.field_1687.method_18456()) {
            if (player.method_5477().getString().equalsIgnoreCase(username)) {
               class_2960 texture = getSkinTexture(player);
               skinCache.put(key, texture);
               return texture;
            }
         }
      }

      class_2960 texture = class_1068.method_4648(UUID.nameUUIDFromBytes(username.getBytes())).comp_1626();
      skinCache.put(key, texture);
      return texture;
   }

   private static class_2960 getSkinTextureByUUID(UUID uuid) {
      String key = uuid.toString();
      if (skinCache.containsKey(key)) {
         return skinCache.get(key);
      }

      if (mc.method_1562() != null) {
         class_640 entry = mc.method_1562().method_2871(uuid);
         if (entry != null) {
            class_2960 texture = entry.method_52810().comp_1626();
            skinCache.put(key, texture);
            return texture;
         }
      }

      if (mc.field_1687 != null) {
         class_1657 player = mc.field_1687.method_18470(uuid);
         if (player != null) {
            class_2960 texture = getSkinTexture(player);
            skinCache.put(key, texture);
            return texture;
         }
      }

      return class_1068.method_4648(uuid).comp_1626();
   }

   public static void clearSkinCache() {
      skinCache.clear();
   }

   public static void removeSkinFromCache(String username) {
      skinCache.remove(username.toLowerCase(Locale.ROOT));
   }

   public static void drawRoundedRect(class_4587 matrices, float x, float y, float width, float height, float radius, int color) {
      drawRoundedRect(matrices, x, y, width, height, radius, radius, radius, radius, color);
   }

   public static void drawDefaultHudElementRects(class_4587 matrices, float x, float y, float width, float height, int themeColor) {
      drawDefaultHudElementRects(matrices, x, y, width, height, themeColor, true);
   }

   public static void drawDefaultHudElementRects(class_4587 matrices, float x, float y, float width, float height, int themeColor, boolean drawPattern) {
      drawHudPanel(matrices, x, y, width, height, 4.0F);
      if (drawPattern) {
         drawHudSquarePattern(matrices, x, y, width, height, themeColor);
      }
   }

   public static void drawHudPanel(class_4587 matrices, float x, float y, float width, float height, float radius) {
      drawClassicPanel(matrices, x, y, width, height, radius);
   }

   public static void drawGuiPanel(class_4587 matrices, float x, float y, float width, float height, float radius) {
      drawClassicPanel(matrices, x, y, width, height, radius);
   }

   private static void drawClassicPanel(class_4587 matrices, float x, float y, float width, float height, float radius) {
      drawBlur(matrices, x, y, width, height, radius, 5.0F, ColorUtils.rgba(255, 255, 255, 255));
      drawBlur(matrices, x, y, width, height, radius, 5.0F, ColorUtils.rgba(0, 0, 0, 180));
      drawRoundedRect(matrices, x, y, width, height, radius, ColorUtils.rgba(20, 20, 20, 100));
   }

   public static void drawHudSquarePattern(class_4587 matrices, float x, float y, float width, float height, int themeColor) {
      if (!(width <= 6.0F) && !(height <= 6.0F)) {
         float clipX = x - 1.0F;
         float clipY = y + 1.0F;
         float clipW = Math.max(1.0F, width - 2.0F);
         float clipH = Math.max(1.0F, height - 2.0F);
         float themeAlphaMul = (themeColor >>> 24 & 0xFF) / 255.0F;
         if (!(themeAlphaMul <= 0.001F)) {
            if (clipH <= 20.0F) {
               float[][] compactSlots = new float[][]{
                  {0.05F, 0.08F, 8.6F},
                  {0.92F, 0.1F, 8.8F},
                  {0.16F, 0.78F, 6.3F},
                  {0.77F, 0.8F, 6.5F},
                  {0.31F, 0.18F, 6.0F},
                  {0.58F, 0.74F, 5.8F},
                  {0.45F, 0.45F, 5.1F},
                  {0.86F, 0.46F, 5.3F},
                  {0.23F, 0.52F, 4.9F},
                  {0.67F, 0.3F, 5.0F},
                  {0.11F, 0.34F, 5.5F},
                  {0.38F, 0.7F, 5.2F},
                  {0.72F, 0.16F, 5.7F},
                  {0.95F, 0.68F, 5.1F}
               };
               float desiredCount = Math.min(compactSlots.length, 3.7F + Math.max(0.0F, (clipW - 84.0F) / 32.0F));
               int outlineColorBase = ColorUtils.setAlphaColor(ColorUtils.darken(themeColor, 0.62F), Math.max(0, Math.min(255, (int)(82.0F * themeAlphaMul))));
               ScissorUtils.push();
               ScissorUtils.setFromComponentCoordinates(clipX, clipY, clipW, clipH);

               try {
                  for (int i = 0; i < compactSlots.length; i++) {
                     float reveal = desiredCount - i;
                     if (!(reveal <= 0.0F)) {
                        float alphaMul = Math.max(0.0F, Math.min(1.0F, reveal));
                        alphaMul = alphaMul * alphaMul * (3.0F - 2.0F * alphaMul);
                        if (!(alphaMul <= 0.02F)) {
                           float size = compactSlots[i][2];
                           float px = clipX + 0.8F + compactSlots[i][0] * Math.max(1.0F, clipW - size + 1.6F);
                           float py = clipY - 1.2F + compactSlots[i][1] * Math.max(1.0F, clipH - size + 2.4F);
                           int outlineAlpha = Math.max(0, Math.min(255, (int)(86.0F * alphaMul * themeAlphaMul)));
                           if (outlineAlpha > 0) {
                              int outlineColor = ColorUtils.setAlphaColor(outlineColorBase, outlineAlpha);
                              drawRoundedRectOutline(matrices, px, py, size, size, 0.0F, 0.5F, outlineColor, outlineColor, outlineColor, outlineColor);
                           }
                        }
                     }
                  }
               } finally {
                  ScissorUtils.unset();
                  ScissorUtils.pop();
               }
            } else {
               float[][] slots = new float[][]{
                  {0.05F, 4.0F, 9.6F},
                  {0.87F, 4.0F, 9.2F},
                  {0.5F, 8.0F, 7.4F},
                  {0.18F, 13.0F, 6.2F},
                  {0.72F, 13.0F, 6.0F},
                  {0.07F, 21.0F, 5.6F},
                  {0.91F, 21.0F, 5.8F},
                  {0.24F, 30.0F, 5.4F},
                  {0.66F, 30.0F, 5.5F},
                  {0.04F, 38.0F, 6.8F},
                  {0.9F, 38.0F, 7.0F},
                  {0.15F, 47.0F, 5.4F},
                  {0.78F, 47.0F, 5.5F},
                  {0.08F, 56.0F, 5.1F},
                  {0.92F, 56.0F, 5.2F},
                  {0.23F, 65.0F, 5.8F},
                  {0.69F, 65.0F, 5.9F},
                  {0.52F, 71.0F, 7.2F},
                  {0.06F, 74.0F, 7.6F},
                  {0.88F, 74.0F, 7.4F},
                  {0.14F, 85.0F, 5.7F},
                  {0.82F, 85.0F, 5.8F},
                  {0.09F, 97.0F, 6.5F},
                  {0.9F, 98.0F, 6.6F}
               };
               int baseCount = 10;
               float extraHeight = Math.max(0.0F, clipH - 24.0F);
               float desiredCount = Math.min(slots.length, baseCount + extraHeight / 10.0F);
               float panelAlpha = Math.max(0.0F, Math.min(1.0F, (clipH - 10.0F) / 16.0F));
               panelAlpha = panelAlpha * panelAlpha * (3.0F - 2.0F * panelAlpha);
               int outlineColorBase = ColorUtils.setAlphaColor(ColorUtils.darken(themeColor, 0.72F), Math.max(0, Math.min(255, (int)(40.0F * themeAlphaMul))));
               ScissorUtils.push();
               ScissorUtils.setFromComponentCoordinates(clipX, clipY, clipW, clipH);

               try {
                  for (int ix = 0; ix < slots.length; ix++) {
                     float reveal = desiredCount - ix;
                     if (!(reveal <= 0.0F)) {
                        float alphaMul = Math.max(0.0F, Math.min(1.0F, reveal));
                        alphaMul = alphaMul * alphaMul * (3.0F - 2.0F * alphaMul);
                        alphaMul *= panelAlpha;
                        if (!(alphaMul <= 0.015F)) {
                           float size = slots[ix][2];
                           float px = clipX + 2.0F + slots[ix][0] * Math.max(1.0F, clipW - size - 4.0F);
                           float py = clipY + slots[ix][1];
                           float bottomLimit = clipY + clipH - 1.0F;
                           if (!(py >= bottomLimit)) {
                              if (py + size > bottomLimit) {
                                 float visible = Math.max(0.0F, Math.min(1.0F, (bottomLimit - py) / Math.max(1.0F, size)));
                                 visible = visible * visible * (3.0F - 2.0F * visible);
                                 alphaMul *= visible;
                                 if (alphaMul <= 0.015F) {
                                    continue;
                                 }
                              }

                              int outlineAlpha = Math.max(0, Math.min(255, (int)(58.0F * alphaMul * themeAlphaMul)));
                              if (outlineAlpha > 0) {
                                 int outlineColor = ColorUtils.setAlphaColor(outlineColorBase, outlineAlpha);
                                 drawRoundedRectOutline(matrices, px, py, size, size, 0.0F, 0.55F, outlineColor, outlineColor, outlineColor, outlineColor);
                              }
                           }
                        }
                     }
                  }
               } finally {
                  ScissorUtils.unset();
                  ScissorUtils.pop();
               }
            }
         }
      }
   }

   public static void drawDefaultHudInfoBox(class_4587 matrices, float x, float y, float width, int outerColor, int innerColor) {
      drawRoundedRect(matrices, x - 0.25F, y - 1.25F, width + 0.5F, 9.0F, 1.3F, outerColor);
      drawRoundedRect(matrices, x, y - 1.0F, width, 8.5F, 1.0F, innerColor);
   }

   public static void drawDefaultHudPanel(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float gradientRadius,
      float borderRadius,
      int borderColor,
      int topColor,
      int bottomColor
   ) {
      drawDefaultHudPanelGlass(matrices, x, y, width, height, borderRadius);
   }

   public static void drawDefaultHudPanel1(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float gradientRadius,
      float borderRadius,
      int borderColor,
      int topColor,
      int bottomColor
   ) {
      drawDefaultHudPanelGlass(matrices, x, y, width, height, borderRadius);
   }

   public static void drawDefaultHudThemedPanel(
      class_4587 matrices, float x, float y, float width, float height, float gradientRadius, float borderRadius, int themeColor
   ) {
      drawDefaultHudPanelGlass(matrices, x, y, width, height, borderRadius);
   }

   private static void drawDefaultHudPanelGlass(class_4587 matrices, float x, float y, float width, float height, float borderRadius) {
      drawWatermarkGlass(matrices, x, y, width, height, borderRadius);
   }

   private static void drawWatermarkGlass(class_4587 matrices, float x, float y, float width, float height, float radius) {
      drawHudPanel(matrices, x, y, width, height, radius);
   }

   public static void drawWaveHudHeader(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float shadowRadius,
      float shadowSoftness,
      int leftTop,
      int leftBottom,
      int centerTop,
      int centerBottom,
      int rightTop,
      int rightBottom
   ) {
      drawShadow6(matrices, x, y, width, height, shadowRadius, shadowSoftness, leftTop, leftBottom, centerTop, centerBottom, rightTop, rightBottom);
      drawGradient6Rect(matrices, x, y, width, height, radius, leftTop, leftBottom, centerTop, centerBottom, rightTop, rightBottom);
   }

   public static void drawWaveHudPanel(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      int bgColor,
      float headerHeight,
      float headerRadius,
      float shadowRadius,
      float shadowSoftness,
      int leftTop,
      int leftBottom,
      int centerTop,
      int centerBottom,
      int rightTop,
      int rightBottom
   ) {
      drawRoundedRect(matrices, x, y, width, height, 0.0F, bgColor);
      drawWaveHudHeader(
         matrices, x, y, width, headerHeight, headerRadius, shadowRadius, shadowSoftness, leftTop, leftBottom, centerTop, centerBottom, rightTop, rightBottom
      );
   }

   public static void drawTargetHudWaveFrame(class_4587 matrices, float x, float y, float width, float height, float padding, float entityBoxSize, float alpha) {
      drawRoundedRect(matrices, x, y, width, height, 0.0F, ColorUtils.applyAlpha(ColorUtils.rgba(40, 40, 40, 255), alpha));
      drawRoundedRect(
         matrices,
         x + padding,
         y + padding,
         width - padding * 2.0F,
         height - padding * 2.0F,
         0.0F,
         ColorUtils.applyAlpha(ColorUtils.rgba(20, 20, 20, 255), alpha)
      );
      drawRoundedRect(
         matrices, x + padding + 2.0F, y + padding + 2.0F, entityBoxSize, entityBoxSize, 0.0F, ColorUtils.applyAlpha(ColorUtils.rgba(40, 40, 40, 255), alpha)
      );
      drawRoundedRect(
         matrices,
         x + padding + 3.0F,
         y + padding + 3.0F,
         entityBoxSize - 2.0F,
         entityBoxSize - 2.0F,
         0.0F,
         ColorUtils.applyAlpha(ColorUtils.rgba(25, 25, 25, 255), alpha)
      );
   }

   public static void drawTargetHudDefaultPlaceholder(class_4587 matrices, float x, float y, float alpha) {
      drawRoundedRect(matrices, x - 1.0F, y - 1.0F, 22.0F, 22.0F, 1.0F, ColorUtils.applyAlpha(ColorUtils.rgba(21, 21, 21, 255), alpha));
   }

   public static void drawTargetHudHealthBars(
      class_4587 matrices, float x, float y, float width, float trailProgress, float progress, int themeColor, int themecolor2, float alpha
   ) {
      drawRoundedRect(matrices, x, y, width, 5.5F, 1.25F, ColorUtils.applyAlpha(ColorUtils.darken(themeColor, 0.5F), alpha * 0.8F));
      drawRoundedRect(matrices, x, y, width * trailProgress, 5.5F, 1.25F, ColorUtils.applyAlpha(ColorUtils.darken(themeColor, 0.8F), alpha * 0.8F));
      drawGradientRect(matrices, x, y, width * progress, 5.5F, 1.25F, ColorUtils.applyAlpha(themeColor, alpha), ColorUtils.applyAlpha(themecolor2, alpha), true);
   }

   public static void drawTargetHudGoldenBars(
      class_4587 matrices, float x, float y, float width, float height, float trailProgress, float progress, float alpha, float goldenAlpha
   ) {
      int goldenColor = ColorUtils.rgba(255, 215, 0, 255);
      drawRoundedRect(
         matrices, x, y, width * trailProgress, height, 1.25F, ColorUtils.applyAlpha(ColorUtils.darken(goldenColor, 0.65F), alpha * goldenAlpha * 0.8F)
      );
      drawGradientRect(
         matrices,
         x,
         y,
         width * progress,
         height,
         1.25F,
         ColorUtils.applyAlpha(ColorUtils.darken(goldenColor, 0.55F), alpha * goldenAlpha),
         ColorUtils.applyAlpha(goldenColor, alpha * goldenAlpha),
         true
      );
   }

   public static void drawTargetHudHeartBase(class_4587 matrices, float x, float y, float alpha) {
      drawRoundedRect(matrices, x, y, 6.2F, 4.5F, 0.0F, ColorUtils.applyAlpha(ColorUtils.rgba(0, 0, 0, 255), alpha));
   }

   public static void drawTargetHudHeartFill(class_4587 matrices, float x, float y, float width, int heartColor, int shadowColor) {
      drawShadow(matrices, x + 1.0F, y + 1.0F, width, 2.0F, 0.0F, 8.0F, shadowColor);
      drawRoundedRect(matrices, x, y, width + 1.2F, 4.5F, 0.0F, heartColor);
   }

   public static void drawKeyStrokeRect(class_4587 matrices, float x, float y, float width, float height, float radius, int color) {
      drawRoundedRect(matrices, x, y, width, height, radius, color);
   }

   public static void drawRoundedRect(
      class_4587 matrices, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, int color
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.roundedRect);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
      int alpha = color >> 24 & 0xFF;
      if (alpha == 0) {
         alpha = 255;
      }

      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = alpha / 255.0F;
      buffer.method_22918(matrix, x, y, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x, y + height, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x + width, y + height, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x + width, y, 0.0F).method_22915(r, g, b, a);
      if (sizeUniform != null) {
         sizeUniform.method_1255(width, height);
      }

      if (radiusUniform != null) {
         radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
      }

      RenderSystem.setShader(ShaderUtils.roundedRect);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.disableBlend();
   }

   public static void drawRoundCircle(class_4587 matrices, float x, float y, float radius, int color) {
      drawRoundedRect(matrices, x - radius / 2.0F, y - radius / 2.0F, radius, radius, radius / 2.0F - 0.5F, color);
   }

   public static void drawRingArc(class_4587 matrices, float x, float y, float size, float thickness, float startDeg, float endDeg, int color) {
      if (!(size <= 0.0F) && !(thickness <= 0.0F)) {
         float radius = size / 2.0F;
         float start = (float)Math.toRadians(startDeg);
         float end = (float)Math.toRadians(endDeg);
         float twoPi = (float) (Math.PI * 2);
         if (start < 0.0F) {
            start += twoPi;
         }

         if (end < 0.0F) {
            end += twoPi;
         }

         while (end < start) {
            end += twoPi;
         }

         if (end - start <= 1.0E-4F) {
            end = start + twoPi;
         }

         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.ringArc);
         class_284 sizeUniform = shader.method_34582("Size");
         class_284 radiusUniform = shader.method_34582("Radius");
         class_284 thicknessUniform = shader.method_34582("Thickness");
         class_284 startUniform = shader.method_34582("StartAngle");
         class_284 endUniform = shader.method_34582("EndAngle");
         class_284 smoothnessUniform = shader.method_34582("Smoothness");
         class_284 colorModulatorUniform = shader.method_34582("ColorModulator");
         if (sizeUniform != null) {
            sizeUniform.method_1255(size, size);
         }

         if (radiusUniform != null) {
            radiusUniform.method_1251(radius);
         }

         if (thicknessUniform != null) {
            thicknessUniform.method_1251(thickness);
         }

         if (startUniform != null) {
            startUniform.method_1251(start);
         }

         if (endUniform != null) {
            endUniform.method_1251(end);
         }

         if (smoothnessUniform != null) {
            smoothnessUniform.method_1251(Math.min(1.0F, thickness * 0.5F));
         }

         if (colorModulatorUniform != null) {
            colorModulatorUniform.method_35657(1.0F, 1.0F, 1.0F, 1.0F);
         }

         Matrix4f matrix = matrices.method_23760().method_23761();
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         int alpha = color >> 24 & 0xFF;
         if (alpha == 0) {
            alpha = 255;
         }

         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         float a = alpha / 255.0F;
         buffer.method_22918(matrix, x, y, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(matrix, x, y + size, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(matrix, x + size, y + size, 0.0F).method_22915(r, g, b, a);
         buffer.method_22918(matrix, x + size, y, 0.0F).method_22915(r, g, b, a);
         RenderSystem.setShader(ShaderUtils.ringArc);
         class_286.method_43433(buffer.method_60800());
         RenderSystem.disableBlend();
      }
   }

   public static void drawGradientRect(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.gradientRect);
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_284 smoothnessUniform = shader.method_34582("Smoothness");
      class_284 colorModulatorUniform = shader.method_34582("ColorModulator");
      class_284 topLeftColorUniform = shader.method_34582("TopLeftColor");
      class_284 bottomLeftColorUniform = shader.method_34582("BottomLeftColor");
      class_284 topRightColorUniform = shader.method_34582("TopRightColor");
      class_284 bottomRightColorUniform = shader.method_34582("BottomRightColor");
      if (sizeUniform != null) {
         sizeUniform.method_1255(width, height);
      }

      if (radiusUniform != null) {
         radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
      }

      if (smoothnessUniform != null) {
         smoothnessUniform.method_1251(1.0F);
      }

      if (colorModulatorUniform != null) {
         colorModulatorUniform.method_35657(1.0F, 1.0F, 1.0F, 1.0F);
      }

      int tlAlpha = topLeftColor >> 24 & 0xFF;
      if (tlAlpha == 0) {
         tlAlpha = 255;
      }

      if (topLeftColorUniform != null) {
         topLeftColorUniform.method_35657(
            (topLeftColor >> 16 & 0xFF) / 255.0F, (topLeftColor >> 8 & 0xFF) / 255.0F, (topLeftColor & 0xFF) / 255.0F, tlAlpha / 255.0F
         );
      }

      int blAlpha = bottomLeftColor >> 24 & 0xFF;
      if (blAlpha == 0) {
         blAlpha = 255;
      }

      if (bottomLeftColorUniform != null) {
         bottomLeftColorUniform.method_35657(
            (bottomLeftColor >> 16 & 0xFF) / 255.0F, (bottomLeftColor >> 8 & 0xFF) / 255.0F, (bottomLeftColor & 0xFF) / 255.0F, blAlpha / 255.0F
         );
      }

      int trAlpha = topRightColor >> 24 & 0xFF;
      if (trAlpha == 0) {
         trAlpha = 255;
      }

      if (topRightColorUniform != null) {
         topRightColorUniform.method_35657(
            (topRightColor >> 16 & 0xFF) / 255.0F, (topRightColor >> 8 & 0xFF) / 255.0F, (topRightColor & 0xFF) / 255.0F, trAlpha / 255.0F
         );
      }

      int brAlpha = bottomRightColor >> 24 & 0xFF;
      if (brAlpha == 0) {
         brAlpha = 255;
      }

      if (bottomRightColorUniform != null) {
         bottomRightColorUniform.method_35657(
            (bottomRightColor >> 16 & 0xFF) / 255.0F, (bottomRightColor >> 8 & 0xFF) / 255.0F, (bottomRightColor & 0xFF) / 255.0F, brAlpha / 255.0F
         );
      }

      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22918(matrix, x, y, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x, y + height, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x + width, y + height, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22918(matrix, x + width, y, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShader(ShaderUtils.gradientRect);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.disableBlend();
   }

   public static void drawGradientRect(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      drawGradientRect(matrices, x, y, width, height, radius, radius, radius, radius, topLeftColor, topRightColor, bottomLeftColor, bottomRightColor);
   }

   public static void drawGradientRect(class_4587 matrices, float x, float y, float width, float height, float radius, int topColor, int bottomColor) {
      drawGradientRect(matrices, x, y, width, height, radius, radius, radius, radius, topColor, topColor, bottomColor, bottomColor);
   }

   public static void drawGradientRect(class_4587 matrices, float x, float y, float width, float height, int topColor, int bottomColor) {
      drawGradientRect(matrices, x, y, width, height, 0.0F, 0.0F, 0.0F, 0.0F, topColor, topColor, bottomColor, bottomColor);
   }

   public static void drawGradientRect(
      class_4587 matrices, float x, float y, float width, float height, float radius, int leftColor, int rightColor, boolean horizontal
   ) {
      if (horizontal) {
         drawGradientRect(matrices, x, y, width, height, radius, radius, radius, radius, leftColor, rightColor, leftColor, rightColor);
      } else {
         drawGradientRect(matrices, x, y, width, height, radius, radius, radius, radius, leftColor, leftColor, rightColor, rightColor);
      }
   }

   public static void drawRoundedRectOutline(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      float outline,
      int outlineColor
   ) {
      drawRoundedRectOutline(
         matrices, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, outline, outlineColor, outlineColor, outlineColor, outlineColor
      );
   }

   public static void drawRoundedRectOutline(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float outline,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      drawRoundedRectOutline(
         matrices, x, y, width, height, radius, radius, radius, radius, outline, topLeftColor, topRightColor, bottomLeftColor, bottomRightColor
      );
   }

   public static void drawRoundedRectOutline(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      float outline,
      int topLeftColor,
      int topRightColor,
      int bottomLeftColor,
      int bottomRightColor
   ) {
      if (!(outline <= 0.0F)) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.roundedRectOutline);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_284 sizeUniform = shader.method_34582("Size");
         class_284 radiusUniform = shader.method_34582("Radius");
         class_284 smoothnessUniform = shader.method_34582("Smoothness");
         class_284 colorModulatorUniform = shader.method_34582("ColorModulator");
         class_284 outlineUniform = shader.method_34582("Outline");
         class_284 topLeftColorUniform = shader.method_34582("TopLeftColor");
         class_284 bottomLeftColorUniform = shader.method_34582("BottomLeftColor");
         class_284 topRightColorUniform = shader.method_34582("TopRightColor");
         class_284 bottomRightColorUniform = shader.method_34582("BottomRightColor");
         if (sizeUniform != null) {
            sizeUniform.method_1255(width, height);
         }

         if (radiusUniform != null) {
            radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
         }

         if (smoothnessUniform != null) {
            smoothnessUniform.method_1251(1.0F);
         }

         if (colorModulatorUniform != null) {
            colorModulatorUniform.method_35657(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (outlineUniform != null) {
            outlineUniform.method_1251(outline);
         }

         if (topLeftColorUniform != null) {
            int a = topLeftColor >> 24 & 0xFF;
            if (a == 0) {
               a = 255;
            }

            topLeftColorUniform.method_35657(
               (topLeftColor >> 16 & 0xFF) / 255.0F, (topLeftColor >> 8 & 0xFF) / 255.0F, (topLeftColor & 0xFF) / 255.0F, a / 255.0F
            );
         }

         if (bottomLeftColorUniform != null) {
            int a = bottomLeftColor >> 24 & 0xFF;
            if (a == 0) {
               a = 255;
            }

            bottomLeftColorUniform.method_35657(
               (bottomLeftColor >> 16 & 0xFF) / 255.0F, (bottomLeftColor >> 8 & 0xFF) / 255.0F, (bottomLeftColor & 0xFF) / 255.0F, a / 255.0F
            );
         }

         if (topRightColorUniform != null) {
            int a = topRightColor >> 24 & 0xFF;
            if (a == 0) {
               a = 255;
            }

            topRightColorUniform.method_35657(
               (topRightColor >> 16 & 0xFF) / 255.0F, (topRightColor >> 8 & 0xFF) / 255.0F, (topRightColor & 0xFF) / 255.0F, a / 255.0F
            );
         }

         if (bottomRightColorUniform != null) {
            int a = bottomRightColor >> 24 & 0xFF;
            if (a == 0) {
               a = 255;
            }

            bottomRightColorUniform.method_35657(
               (bottomRightColor >> 16 & 0xFF) / 255.0F, (bottomRightColor >> 8 & 0xFF) / 255.0F, (bottomRightColor & 0xFF) / 255.0F, a / 255.0F
            );
         }

         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         buffer.method_22918(matrix, x, y, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
         buffer.method_22918(matrix, x, y + height, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
         buffer.method_22918(matrix, x + width, y + height, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
         buffer.method_22918(matrix, x + width, y, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShader(ShaderUtils.roundedRectOutline);
         class_286.method_43433(buffer.method_60800());
         RenderSystem.disableBlend();
      }
   }

   public static void drawBlur(
      class_4587 matrices, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, int color
   ) {
      if (getLiquidBlurTexture() == 0) {
         ensureLiquidBlur();
      }

      if (getLiquidBlurTexture() != 0) {
         liquidBlurUsedThisFrame = true;
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.roundedTexture);
         class_284 sizeUniform = shader.method_34582("Size");
         class_284 radiusUniform = shader.method_34582("Radius");
         class_284 smoothnessUniform = shader.method_34582("Smoothness");
         class_284 colorModulatorUniform = shader.method_34582("ColorModulator");
         if (sizeUniform != null) {
            sizeUniform.method_1255(width, height);
         }

         if (radiusUniform != null) {
            radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
         }

         if (smoothnessUniform != null) {
            smoothnessUniform.method_1251(1.0F);
         }

         if (colorModulatorUniform != null) {
            colorModulatorUniform.method_35657(1.0F, 1.0F, 1.0F, 1.0F);
         }

         RenderSystem.setShaderTexture(0, getLiquidBlurTexture());
         RenderSystem.setShader(ShaderUtils.roundedTexture);
         int screenWidth = mc.method_22683().method_4486();
         int screenHeight = mc.method_22683().method_4502();
         float u1 = x / screenWidth;
         float v1 = (screenHeight - y) / screenHeight;
         float u2 = (x + width) / screenWidth;
         float v2 = (screenHeight - y - height) / screenHeight;
         int alpha = color >> 24 & 0xFF;
         if (alpha == 0) {
            alpha = 255;
         }

         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         float a = alpha / 255.0F;
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         builder.method_22918(matrix, x, y, 0.0F).method_22913(u1, v1).method_22915(r, g, b, a);
         builder.method_22918(matrix, x, y + height, 0.0F).method_22913(u1, v2).method_22915(r, g, b, a);
         builder.method_22918(matrix, x + width, y + height, 0.0F).method_22913(u2, v2).method_22915(r, g, b, a);
         builder.method_22918(matrix, x + width, y, 0.0F).method_22913(u2, v1).method_22915(r, g, b, a);
         class_286.method_43433(builder.method_60800());
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.disableBlend();
      } else {
         int fallbackAlpha = color >>> 24 & 0xFF;
         if (fallbackAlpha != 255) {
            drawRoundedRect(matrices, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, color);
         }
      }
   }

   public static void drawBlur(class_4587 matrices, float x, float y, float width, float height, float radius, int color) {
      drawBlur(matrices, x, y, width, height, radius, radius, radius, radius, color);
   }

   public static void startGlow(float radius, int color, GlowCallback callback, class_4587 matrices) {
      int a = color >> 24 & 0xFF;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      if (a == 0) {
         a = 255;
      }

      GlowProgram.getInstance().begin(radius, new Color(r, g, b, a));
      callback.render();
      GlowProgram.getInstance().end(matrices, callback);
   }

   public static void startGlow(float radius, float intensity, int color, GlowCallback callback, class_4587 matrices) {
      int a = color >> 24 & 0xFF;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      if (a == 0) {
         a = 255;
      }

      GlowProgram.getInstance().begin(radius, intensity, new Color(r, g, b, a));
      callback.render();
      GlowProgram.getInstance().end(matrices, callback);
   }

   public static void drawBlur1(
      class_4587 matrices, float x, float y, float width, float height, float topLeft, float topRight, float bottomRight, float bottomLeft, int color
   ) {
      int tex = getLiquidBlurTexture();
      if (tex != 0) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.roundedTexture);
         class_284 sizeUniform = shader.method_34582("Size");
         class_284 radiusUniform = shader.method_34582("Radius");
         class_284 smoothnessUniform = shader.method_34582("Smoothness");
         class_284 colorModulatorUniform = shader.method_34582("ColorModulator");
         if (sizeUniform != null) {
            sizeUniform.method_1255(width, height);
         }

         if (radiusUniform != null) {
            radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
         }

         if (smoothnessUniform != null) {
            smoothnessUniform.method_1251(1.0F);
         }

         if (colorModulatorUniform != null) {
            colorModulatorUniform.method_35657(1.0F, 1.0F, 1.0F, 1.0F);
         }

         RenderSystem.setShaderTexture(0, tex);
         RenderSystem.setShader(ShaderUtils.roundedTexture);
         int screenWidth = mc.method_22683().method_4486();
         int screenHeight = mc.method_22683().method_4502();
         float u1 = x / screenWidth;
         float v1 = (screenHeight - y) / screenHeight;
         float u2 = (x + width) / screenWidth;
         float v2 = (screenHeight - y - height) / screenHeight;
         int alpha = color >> 24 & 0xFF;
         if (alpha == 0) {
            alpha = 255;
         }

         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         float a = alpha / 255.0F;
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         builder.method_22918(matrix, x, y, 0.0F).method_22913(u1, v1).method_22915(r, g, b, a);
         builder.method_22918(matrix, x, y + height, 0.0F).method_22913(u1, v2).method_22915(r, g, b, a);
         builder.method_22918(matrix, x + width, y + height, 0.0F).method_22913(u2, v2).method_22915(r, g, b, a);
         builder.method_22918(matrix, x + width, y, 0.0F).method_22913(u2, v1).method_22915(r, g, b, a);
         class_286.method_43433(builder.method_60800());
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.disableBlend();
      } else {
         int fallbackAlpha = color >>> 24 & 0xFF;
         if (fallbackAlpha != 255) {
            drawRoundedRect(matrices, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, color);
         }
      }
   }

   public static void drawBlur(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      float blurStrength,
      int color
   ) {
      setLiquidBlurOffset(blurStrength);
      drawBlur(matrices, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, color);
   }

   public static void drawBlur(class_4587 matrices, float x, float y, float width, float height, float radius, float blurStrength, int color) {
      drawBlur(matrices, x, y, width, height, radius, radius, radius, radius, blurStrength, color);
   }

   public static void drawBlurRect(class_4587 matrices, float x, float y, float width, float height, float radius, int color, float blurStrength) {
      drawBlur(matrices, x, y, width, height, radius, blurStrength, color);
   }

   public static void drawBlurRect(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      int color,
      float blurStrength
   ) {
      drawBlur(matrices, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft, blurStrength, color);
   }

   public static void drawBlurRect(class_4587 matrices, float x, float y, float width, float height, float radius, int color, int color2, float blurStrength) {
      drawBlur(matrices, x, y, width, height, radius, blurStrength, color);
   }

   public static void drawBlurRect(
      class_4587 matrices, float x, float y, float width, float height, float radius, int color, int color2, int color3, int color4, float blurStrength
   ) {
      drawBlur(matrices, x, y, width, height, radius, blurStrength, color);
   }

   public static void drawLiquidGlass(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      int color,
      float globalAlpha,
      float fresnelPower,
      int fresnelColor,
      float baseAlpha,
      boolean fresnelInvert,
      float fresnelMix,
      float distortStrength,
      float squirt,
      boolean clean
   ) {
      int textureId;
      if (clean) {
         textureId = mc.method_1522().method_30277();
      } else {
         requestLiquidBlur();
         textureId = getLiquidBlurTexture();
         if (textureId == 0) {
            textureId = mc.method_1522().method_30277();
         }
      }

      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShaderTexture(0, textureId);
      class_5944 shader = mc.method_62887().method_62947(ShaderUtils.liquidGlass);
      class_284 globalAlphaUniform = shader.method_34582("GlobalAlpha");
      class_284 sizeUniform = shader.method_34582("Size");
      class_284 radiusUniform = shader.method_34582("Radius");
      class_284 smoothnessUniform = shader.method_34582("Smoothness");
      class_284 fresnelPowerUniform = shader.method_34582("FresnelPower");
      class_284 fresnelColorUniform = shader.method_34582("FresnelColor");
      class_284 fresnelAlphaUniform = shader.method_34582("FresnelAlpha");
      class_284 baseAlphaUniform = shader.method_34582("BaseAlpha");
      class_284 fresnelInvertUniform = shader.method_34582("FresnelInvert");
      class_284 fresnelMixUniform = shader.method_34582("FresnelMix");
      class_284 distortStrengthUniform = shader.method_34582("DistortStrength");
      class_284 cornerSmoothnessUniform = shader.method_34582("CornerSmoothness");
      if (globalAlphaUniform != null) {
         globalAlphaUniform.method_1251(globalAlpha);
      }

      if (sizeUniform != null) {
         sizeUniform.method_1255(width, height);
      }

      if (radiusUniform != null) {
         radiusUniform.method_35657(topLeft, topRight, bottomRight, bottomLeft);
      }

      if (smoothnessUniform != null) {
         smoothnessUniform.method_1251(1.0F);
      }

      if (fresnelPowerUniform != null) {
         fresnelPowerUniform.method_1251(fresnelPower);
      }

      int fAlpha = fresnelColor >> 24 & 0xFF;
      if (fAlpha == 0) {
         fAlpha = 255;
      }

      if (fresnelColorUniform != null) {
         fresnelColorUniform.method_1249((fresnelColor >> 16 & 0xFF) / 255.0F, (fresnelColor >> 8 & 0xFF) / 255.0F, (fresnelColor & 0xFF) / 255.0F);
      }

      if (fresnelAlphaUniform != null) {
         fresnelAlphaUniform.method_1251(fAlpha / 255.0F);
      }

      if (baseAlphaUniform != null) {
         baseAlphaUniform.method_1251(baseAlpha);
      }

      if (fresnelInvertUniform != null) {
         fresnelInvertUniform.method_35649(fresnelInvert ? 1 : 0);
      }

      if (fresnelMixUniform != null) {
         fresnelMixUniform.method_1251(fresnelMix);
      }

      if (distortStrengthUniform != null) {
         distortStrengthUniform.method_1251(distortStrength);
      }

      if (cornerSmoothnessUniform != null) {
         cornerSmoothnessUniform.method_1251(squirt);
      }

      Matrix4f matrix = matrices.method_23760().method_23761();
      float screenWidth = mc.method_22683().method_4489();
      float screenHeight = mc.method_22683().method_4506();
      float scaleFactor = (float)mc.method_22683().method_4495();
      float scaledX = x * scaleFactor;
      float scaledY = y * scaleFactor;
      float scaledW = width * scaleFactor;
      float scaledH = height * scaleFactor;
      float u1 = scaledX / screenWidth;
      float v1 = 1.0F - scaledY / screenHeight;
      float u2 = (scaledX + scaledW) / screenWidth;
      float v2 = 1.0F - (scaledY + scaledH) / screenHeight;
      int alpha = color >> 24 & 0xFF;
      if (alpha == 0) {
         alpha = 255;
      }

      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = alpha / 255.0F;
      RenderSystem.setShader(ShaderUtils.liquidGlass);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      builder.method_22918(matrix, x, y, 0.0F).method_22913(u1, v1).method_22915(r, g, b, a);
      builder.method_22918(matrix, x, y + height, 0.0F).method_22913(u1, v2).method_22915(r, g, b, a);
      builder.method_22918(matrix, x + width, y + height, 0.0F).method_22913(u2, v2).method_22915(r, g, b, a);
      builder.method_22918(matrix, x + width, y, 0.0F).method_22913(u2, v1).method_22915(r, g, b, a);
      class_286.method_43433(builder.method_60800());
      RenderSystem.setShaderTexture(0, 0);
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   public static void drawLiquidGlass(class_4587 matrices, float x, float y, float width, float height, float radius, float squirt, int color) {
      float opacity = 0.8F;
      float strength = height >= 240.0F ? 2.0F : 1.0F;
      float distortion = 0.08F;
      drawLiquidGlass(
         matrices,
         x,
         y,
         width,
         height,
         radius,
         radius,
         radius,
         radius,
         color,
         opacity,
         strength,
         ColorUtils.rgba(255, 255, 255, 255),
         0.2F,
         false,
         1.0F,
         distortion,
         squirt,
         false
      );
   }

   public static void drawLiquidGlass(class_4587 matrices, float x, float y, float width, float height, float radius, float squirt, int color, boolean clean) {
      float opacity = 0.8F;
      float strength = height >= 240.0F ? 2.0F : 1.0F;
      float distortion = 0.08F;
      drawLiquidGlass(
         matrices,
         x,
         y,
         width,
         height,
         radius,
         radius,
         radius,
         radius,
         color,
         opacity,
         strength,
         ColorUtils.rgba(255, 255, 255, 255),
         0.2F,
         false,
         1.0F,
         distortion,
         squirt,
         clean
      );
   }

   public static void drawLiquidGlass(class_4587 matrices, float x, float y, float width, float height, int color) {
      drawLiquidGlass(matrices, x, y, width, height, 0.0F, 1.0F, color);
   }

   public static void drawLiquidGlass(class_4587 matrices, float x, float y, float width, float height, int color, boolean clean) {
      drawLiquidGlass(matrices, x, y, width, height, 0.0F, 1.0F, color, clean);
   }

   public static void drawLiquidBlur(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float topLeft,
      float topRight,
      float bottomRight,
      float bottomLeft,
      int color,
      float globalAlpha,
      float fresnelPower,
      int fresnelColor,
      float baseAlpha,
      boolean fresnelInvert,
      float fresnelMix,
      float distortStrength,
      float squirt,
      boolean clean
   ) {
      drawLiquidGlass(
         matrices,
         x,
         y,
         width,
         height,
         topLeft,
         topRight,
         bottomRight,
         bottomLeft,
         color,
         globalAlpha,
         fresnelPower,
         fresnelColor,
         baseAlpha,
         fresnelInvert,
         fresnelMix,
         distortStrength,
         squirt,
         clean
      );
   }

   public static void drawLiquidBlur(
      class_4587 matrices,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color,
      float globalAlpha,
      float fresnelPower,
      int fresnelColor,
      float baseAlpha,
      boolean fresnelInvert,
      float fresnelMix,
      float distortStrength,
      float squirt,
      boolean clean
   ) {
      drawLiquidBlur(
         matrices,
         x,
         y,
         width,
         height,
         radius,
         radius,
         radius,
         radius,
         color,
         globalAlpha,
         fresnelPower,
         fresnelColor,
         baseAlpha,
         fresnelInvert,
         fresnelMix,
         distortStrength,
         squirt,
         clean
      );
   }

   private RenderUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
