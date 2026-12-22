package polar.ru.api.utils.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_10142;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_742;
import net.minecraft.class_761;
import net.minecraft.class_9958;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import polar.ru.polar;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.impl.render.VisualSpinBot;
import polar.ru.mixin.LivingEntityRendererAccessor;

public final class GhostRenderUtils {
   private static final class_310 mc = class_310.method_1551();
   private static final int GHOST_ID_BASE = 950000000;
   private static final double SNAP_DISTANCE_SQ = 1024.0;
   private static final double MIN_VISIBLE_DISTANCE = 0.6;
   static final Map<String, GhostRenderUtils.Ghost> ghosts = new HashMap<>(8);

   private GhostRenderUtils() {
   }

   public static void reset() {
      ghosts.clear();
   }

   public static void reset(String key) {
      ghosts.remove(key);
   }

   public static void renderGhost(
      class_4587 matrices,
      class_243 cameraPos,
      String key,
      class_1657 source,
      class_243 pos,
      float bodyYaw,
      float headYaw,
      float pitch,
      class_4050 pose,
      boolean sneaking,
      float tickDelta,
      boolean applySpin,
      double rate,
      float fillAlpha
   ) {
      renderGhost(matrices, cameraPos, key, source, pos, bodyYaw, headYaw, pitch, pose, sneaking, tickDelta, applySpin, rate, fillAlpha, false);
   }

   public static void renderGhost(
      class_4587 matrices,
      class_243 cameraPos,
      String key,
      class_1657 source,
      class_243 pos,
      float bodyYaw,
      float headYaw,
      float pitch,
      class_4050 pose,
      boolean sneaking,
      float tickDelta,
      boolean applySpin,
      double rate,
      float fillAlpha,
      boolean realistic
   ) {
      if (matrices != null
         && source != null
         && pos != null
         && cameraPos != null
         && key != null
         && mc.field_1687 != null
         && mc.field_1724 != null
         && !isOutsideRenderDistance(cameraPos, pos)
         && !isBehindCamera(cameraPos, pos)) {
         try {
            GhostRenderUtils.Ghost gx = ghosts.get(key);
            if (gx == null) {
               gx = new GhostRenderUtils.Ghost();
               ghosts.put(key, gx);
            }

            if (applySpin && VisualSpinBot.isGhostSpinning()) {
               float spin = VisualSpinBot.getGhostSpinAngle();
               bodyYaw = spin;
               if (VisualSpinBot.shouldSpinHead()) {
                  headYaw = spin;
               }
            }

            long now = System.nanoTime();
            double dt = gx.lastFrameNanos == 0L ? 0.016666666666666666 : (now - gx.lastFrameNanos) / 1.0E9;
            gx.lastFrameNanos = now;
            double dx = pos.field_1352 - gx.smoothX;
            double dy = pos.field_1351 - gx.smoothY;
            double dz = pos.field_1350 - gx.smoothZ;
            double alpha = 1.0 - Math.exp(-rate * Math.min(dt, 0.25));
            if (gx.smoothingInitialized && !(dx * dx + dy * dy + dz * dz > 1024.0)) {
               gx.smoothX += dx * alpha;
               gx.smoothY += dy * alpha;
               gx.smoothZ += dz * alpha;
               gx.smoothBodyYaw = gx.smoothBodyYaw + class_3532.method_15393(bodyYaw - gx.smoothBodyYaw) * (float)alpha;
               gx.smoothHeadYaw = gx.smoothHeadYaw + class_3532.method_15393(headYaw - gx.smoothHeadYaw) * (float)alpha;
               gx.smoothPitch = gx.smoothPitch + (pitch - gx.smoothPitch) * (float)alpha;
            } else {
               gx.smoothX = pos.field_1352;
               gx.smoothY = pos.field_1351;
               gx.smoothZ = pos.field_1350;
               gx.smoothBodyYaw = bodyYaw;
               gx.smoothHeadYaw = headYaw;
               gx.smoothPitch = pitch;
               gx.smoothingInitialized = true;
            }

            double relX = gx.smoothX - source.method_23317();
            double relZ = gx.smoothZ - source.method_23321();
            double horizSq = relX * relX + relZ * relZ;
            if (horizSq < -1.0) {
               double horiz = Math.sqrt(horizSq);
               double dirX;
               double dirZ;
               if (horiz > 0.05) {
                  dirX = relX / horiz;
                  dirZ = relZ / horiz;
                  gx.pushX = dirX;
                  gx.pushZ = dirZ;
               } else {
                  if (gx.pushX == 0.0 && gx.pushZ == 0.0) {
                     double camX = cameraPos.field_1352 - source.method_23317();
                     double camZ = cameraPos.field_1350 - source.method_23321();
                     double camLen = Math.sqrt(camX * camX + camZ * camZ);
                     if (camLen > 1.0) {
                        gx.pushX = camX / camLen;
                        gx.pushZ = camZ / camLen;
                     } else {
                        float yawRad = bodyYaw * (float) (Math.PI / 180.0);
                        gx.pushX = class_3532.method_15374(yawRad);
                        gx.pushZ = -class_3532.method_15362(yawRad);
                        double len = Math.sqrt(gx.pushX * gx.pushX + gx.pushZ * gx.pushZ);
                        if (len < 0.001) {
                           gx.pushX = 0.0;
                           gx.pushZ = 1.0;
                        } else {
                           gx.pushX /= len;
                           gx.pushZ /= len;
                        }
                     }
                  }

                  dirX = gx.pushX;
                  dirZ = gx.pushZ;
               }

               double desiredX = source.method_23317() + dirX * 0.6;
               double desiredZ = source.method_23321() + dirZ * 0.6;
               if (horizSq < 0.1225) {
                  gx.smoothX = desiredX;
                  gx.smoothZ = desiredZ;
               } else {
                  double pushAlpha = Math.min(1.0, alpha * 10.0);
                  gx.smoothX = gx.smoothX + (desiredX - gx.smoothX) * pushAlpha;
                  gx.smoothZ = gx.smoothZ + (desiredZ - gx.smoothZ) * pushAlpha;
               }
            } else {
               gx.pushX = 0.0;
               gx.pushZ = 0.0;
            }

            renderHumanoidGhost(matrices, cameraPos, gx, source, gx.smoothBodyYaw, gx.smoothHeadYaw, gx.smoothPitch, sneaking, tickDelta, fillAlpha, realistic);
         } catch (Throwable var50) {
         }
      }
   }

   private static void renderHumanoidGhost(
      class_4587 matrices,
      class_243 cameraPos,
      GhostRenderUtils.Ghost gx,
      class_1657 source,
      float bodyYaw,
      float headYaw,
      float pitch,
      boolean sneaking,
      float tickDelta,
      float fillAlpha,
      boolean realistic
   ) {
      class_742 player = source instanceof class_742 abstractPlayer ? abstractPlayer : null;
      if ((player == null ? null : mc.method_1561().method_3953(player)) instanceof class_1007 playerRenderer) {
         try {
            class_10055 state = gx.state;
            if (state == null) {
               state = playerRenderer.method_62608();
               gx.state = state;
            }

            playerRenderer.method_62604(player, state, tickDelta);
            polar$ghostAngles(state, bodyYaw, headYaw, pitch);
            state.field_53333 = false;
            state.field_53335 = false;
            state.field_53460 = false;
            state.field_53461 = false;
            state.field_53462 = false;
            if (!realistic) {
               class_591 model = (class_591)playerRenderer.method_4038();
               model.method_62110(state);
               matrices.method_22903();
               matrices.method_22904(gx.smoothX - cameraPos.field_1352, gx.smoothY - cameraPos.field_1351, gx.smoothZ - cameraPos.field_1350);
               if (state.field_53463 != null) {
                  float eyeOffset = state.field_53331 - 0.1F;
                  matrices.method_46416(-state.field_53463.method_10148() * eyeOffset, 0.0F, -state.field_53463.method_10165() * eyeOffset);
               }

               float baseScale = state.field_53453;
               matrices.method_22905(baseScale, baseScale, baseScale);
               LivingEntityRendererAccessor accessor = (LivingEntityRendererAccessor)playerRenderer;
               accessor.polar$setupTransforms(state, matrices, state.field_53446, baseScale);
               matrices.method_22905(-1.0F, -1.0F, 1.0F);
               accessor.polar$scale(state, matrices);
               matrices.method_46416(0.0F, -1.501F, 0.0F);
               int theme = ColorUtils.getThemeColor();
               float fr = ColorUtils.red(theme) / 255.0F;
               float fg = ColorUtils.green(theme) / 255.0F;
               float fb = ColorUtils.blue(theme) / 255.0F;
               float alpha = class_3532.method_15363(fillAlpha, 0.05F, 1.0F);
               float glowR = class_3532.method_15363(fr + 0.25F, 0.0F, 1.0F);
               float glowG = class_3532.method_15363(fg + 0.25F, 0.0F, 1.0F);
               float glowB = class_3532.method_15363(fb + 0.25F, 0.0F, 1.0F);
               float glowAlpha = class_3532.method_15363(0.16F * (alpha / 0.35F), 0.0F, 0.3F);
               if (!FakeLagShader.draw(matrices, model, fr, fg, fb, alpha, gx)) {
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.disableCull();
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.setShader(class_10142.field_53876);

                  try {
                     class_289 tessellator = class_289.method_1348();
                     if (glowAlpha > 0.004F) {
                        RenderSystem.blendFunc(class_4535.SRC_ALPHA, class_4534.ONE);
                        class_287 glow = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
                        ghostFillPart(matrices, glow, model, glowAlpha, glowR, glowG, glowB, 0.05F, 0.55F, 0.55F, 0.35F);
                        class_286.method_43433(glow.method_60800());
                        RenderSystem.defaultBlendFunc();
                     }

                     class_287 fill = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
                     ghostFillPart(matrices, fill, model, alpha, fr, fg, fb, 0.0F, 1.0F, 1.0F, 1.0F);
                     class_286.method_43433(fill.method_60800());
                  } catch (Throwable var33) {
                  }
               }

               matrices.method_22909();
               return;
            }

            renderRealisticGhost(matrices, cameraPos, gx, playerRenderer, state);
         } catch (Throwable var34) {
            return;
         } finally {
            RenderSystem.defaultBlendFunc();
            RenderSystem.lineWidth(1.0F);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      } else {
         renderBoxGhost(matrices, cameraPos, gx, source, bodyYaw, headYaw, pitch, sneaking);
      }
   }

   private static void renderRealisticGhost(class_4587 matrices, class_243 cameraPos, GhostRenderUtils.Ghost gx, class_1007 renderer, class_10055 state) {
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      GL11.glClear(256);
      class_9958 previousFog = RenderSystem.getShaderFog();
      RenderSystem.setShaderFog(class_9958.field_53065);

      try {
         class_308.method_1452();
         int light = class_761.method_23794(mc.field_1687, class_2338.method_49637(gx.smoothX, gx.smoothY + 1.0, gx.smoothZ));
         class_4598 consumers = mc.method_22940().method_23000();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         matrices.method_22903();
         matrices.method_22904(gx.smoothX - cameraPos.field_1352, gx.smoothY - cameraPos.field_1351, gx.smoothZ - cameraPos.field_1350);
         renderer.method_4054(state, matrices, consumers, light);
         matrices.method_22909();
         consumers.method_22993();
      } finally {
         RenderSystem.setShaderFog(previousFog);
      }
   }

   static void ghostFillPart(
      class_4587 baseStack,
      class_287 buffer,
      class_572<?> model,
      float alpha,
      float r,
      float g,
      float b,
      float expand,
      float brightHead,
      float brightBody,
      float brightLimb
   ) {
      class_630 root = model.method_63512();
      ghostFillPartBox(
         baseStack, buffer, root, model.field_3398, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, expand, r * brightHead, g * brightHead, b * brightHead, alpha
      );
      ghostFillPartBox(
         baseStack, buffer, root, model.field_3391, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, expand, r * brightBody, g * brightBody, b * brightBody, alpha
      );
      ghostFillPartBox(
         baseStack, buffer, root, model.field_3401, -3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, expand, r * brightLimb, g * brightLimb, b * brightLimb, alpha
      );
      ghostFillPartBox(
         baseStack, buffer, root, model.field_27433, -1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, expand, r * brightLimb, g * brightLimb, b * brightLimb, alpha
      );
      ghostFillPartBox(
         baseStack, buffer, root, model.field_3392, -2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, expand, r * brightLimb, g * brightLimb, b * brightLimb, alpha
      );
      ghostFillPartBox(
         baseStack, buffer, root, model.field_3397, -2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, expand, r * brightLimb, g * brightLimb, b * brightLimb, alpha
      );
   }

   private static void ghostFillPartBox(
      class_4587 baseStack,
      class_287 buffer,
      class_630 root,
      class_630 part,
      float offX,
      float offY,
      float offZ,
      float width,
      float height,
      float depth,
      float expand,
      float r,
      float g,
      float b,
      float a
   ) {
      baseStack.method_22903();
      root.method_22703(baseStack);
      part.method_22703(baseStack);
      float scale = 0.0625F;
      float expandScale = expand * scale;
      float minX = offX * scale - expandScale;
      float minY = offY * scale - expandScale;
      float minZ = offZ * scale - expandScale;
      float maxX = (offX + width) * scale + expandScale;
      float maxY = (offY + height) * scale + expandScale;
      float maxZ = (offZ + depth) * scale + expandScale;
      Matrix4f matrix = baseStack.method_23760().method_23761();
      ghostQuad(buffer, matrix, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, r, g, b, a);
      ghostQuad(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
      ghostQuad(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, r, g, b, a);
      ghostQuad(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, minX, minY, maxZ, r, g, b, a);
      ghostQuad(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, minX, minY, minZ, r, g, b, a);
      ghostQuad(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, r, g, b, a);
      baseStack.method_22909();
   }

   private static void ghostQuad(
      class_287 buffer,
      Matrix4f matrix,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float r,
      float g,
      float b,
      float a
   ) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x4, y4, z4).method_22915(r, g, b, a);
   }

   private static void renderBoxGhost(
      class_4587 matrices, class_243 cameraPos, GhostRenderUtils.Ghost gx, class_1657 source, float bodyYaw, float headYaw, float pitch, boolean sneaking
   ) {
      int rgb;
      try {
         rgb = polar.INSTANCE != null ? ColorUtils.getThemeColor(0) & 16777215 : 65535;
      } catch (Throwable var33) {
         rgb = 65535;
      }

      float fillAlpha = 0.42F;
      float r = (rgb >> 16 & 0xFF) / 255.0F;
      float g = (rgb >> 8 & 0xFF) / 255.0F;
      float b = (rgb & 0xFF) / 255.0F;
      float bodyYawRad = bodyYaw * (float) (Math.PI / 180.0);
      float headDelta = class_3532.method_15393(headYaw - bodyYaw) * (float) (Math.PI / 180.0);
      float headLift = class_3532.method_15363(pitch * 0.0012F, -0.08F, 0.08F);
      float sneakDrop = sneaking ? -0.24F : 0.0F;

      float speed;
      try {
         speed = class_3532.method_15363(Math.abs(source.field_42108.method_48566()), 0.0F, 1.0F);
      } catch (Throwable var32) {
         speed = 0.0F;
      }

      float swing = class_3532.method_15374(source.field_6012 * 0.55F) * 0.3F * speed;
      float armSwing = -swing * 0.6F;
      float[][] parts = new float[][]{
         {bodyYawRad, -0.125F, sneakDrop, swing * 0.5F, 0.24F, 0.72F, 0.24F, 0.0F},
         {bodyYawRad, 0.125F, sneakDrop, -swing * 0.5F, 0.24F, 0.72F, 0.24F, 0.0F},
         {bodyYawRad, 0.0F, 0.72F + sneakDrop, 0.0F, 0.52F, 0.7F, 0.26F, 0.0F},
         {bodyYawRad, -0.35F, 0.74F + sneakDrop, armSwing, 0.18F, 0.64F, 0.2F, 0.0F},
         {bodyYawRad, 0.35F, 0.74F + sneakDrop, -armSwing, 0.18F, 0.64F, 0.2F, 0.0F},
         {bodyYawRad + headDelta, 0.0F, 1.42F + sneakDrop + headLift, 0.0F, 0.44F, 0.44F, 0.44F, 0.12F}
      };
      matrices.method_22903();
      matrices.method_22904(gx.smoothX - cameraPos.field_1352, gx.smoothY - cameraPos.field_1351, gx.smoothZ - cameraPos.field_1350);
      Matrix4f base = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 tessellator = class_289.method_1348();

      try {
         for (int layer = 2; layer >= 1; layer--) {
            float expand = layer == 2 ? 0.1F : 0.045F;
            float glowAlpha = (layer == 2 ? 0.1F : 0.2F) * (fillAlpha / 0.42F);
            if (!(glowAlpha <= 0.004F)) {
               RenderSystem.blendFunc(class_4535.SRC_ALPHA, class_4534.ONE);
               class_287 glow = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
               float[] ga = new float[]{
                  class_3532.method_15363(r + 0.25F, 0.0F, 1.0F),
                  class_3532.method_15363(g + 0.25F, 0.0F, 1.0F),
                  class_3532.method_15363(b + 0.25F, 0.0F, 1.0F),
                  glowAlpha
               };

               for (float[] part : parts) {
                  cuboid(
                     glow,
                     base,
                     ga,
                     part[0],
                     part[1],
                     part[2] - expand,
                     part[3],
                     part[4] + expand * 2.0F,
                     part[5] + expand * 2.0F,
                     part[6] + expand * 2.0F,
                     0.45F
                  );
               }

               class_286.method_43433(glow.method_60800());
            }
         }

         RenderSystem.defaultBlendFunc();
         class_287 buf = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
         float[] c = new float[]{r, g, b, fillAlpha};

         for (float[] part : parts) {
            cuboid(buf, base, c, part[0], part[1], part[2], part[3], part[4], part[5], part[6], part[7]);
         }

         class_286.method_43433(buf.method_60800());
         float er = class_3532.method_15363(r + 0.45F, 0.0F, 1.0F);
         float eg = class_3532.method_15363(g + 0.45F, 0.0F, 1.0F);
         float eb = class_3532.method_15363(b + 0.45F, 0.0F, 1.0F);
         float[] line = new float[]{er, eg, eb, class_3532.method_15363(fillAlpha + 0.38F, 0.0F, 0.95F)};
         RenderSystem.lineWidth(1.0F);
         class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

         for (float[] part : parts) {
            edges(lines, base, line, part[0], part[1], part[2], part[3], part[4], part[5], part[6]);
         }

         class_286.method_43433(lines.method_60800());
      } catch (Throwable var41) {
      } finally {
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(1.0F);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
         RenderSystem.enableCull();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }

      matrices.method_22909();
   }

   private static void cuboid(class_287 buf, Matrix4f base, float[] c, float yawRad, float cx, float y0, float cz, float w, float h, float d, float brighten) {
      float hx = w / 2.0F;
      float hz = d / 2.0F;
      float top = Math.min(1.0F, 1.0F + brighten);
      float mid = 0.8F + brighten;
      float side = 0.65F + brighten;
      float bottom = 0.5F + brighten;
      face(buf, base, c, top, yawRad, cx, y0 + h, cz, -hx, 0.0F, -hz, hx, 0.0F, -hz, hx, 0.0F, hz, -hx, 0.0F, hz);
      face(buf, base, c, bottom, yawRad, cx, y0, cz, -hx, 0.0F, -hz, hx, 0.0F, -hz, hx, 0.0F, hz, -hx, 0.0F, hz);
      face(buf, base, c, mid, yawRad, cx, y0, cz, -hx, 0.0F, -hz, hx, 0.0F, -hz, hx, h, -hz, -hx, h, -hz);
      face(buf, base, c, mid, yawRad, cx, y0, cz, -hx, 0.0F, hz, hx, 0.0F, hz, hx, h, hz, -hx, h, hz);
      face(buf, base, c, side, yawRad, cx, y0, cz, -hx, 0.0F, -hz, -hx, 0.0F, hz, -hx, h, hz, -hx, h, -hz);
      face(buf, base, c, side, yawRad, cx, y0, cz, hx, 0.0F, -hz, hx, 0.0F, hz, hx, h, hz, hx, h, -hz);
   }

   private static void edges(class_287 buf, Matrix4f base, float[] c, float yawRad, float cx, float y0, float cz, float w, float h, float d) {
      float hx = w / 2.0F;
      float hz = d / 2.0F;
      float[][] corners = new float[][]{
         {-hx, 0.0F, -hz}, {hx, 0.0F, -hz}, {hx, 0.0F, hz}, {-hx, 0.0F, hz}, {-hx, h, -hz}, {hx, h, -hz}, {hx, h, hz}, {-hx, h, hz}
      };
      float cosY = class_3532.method_15362(yawRad);
      float sinY = class_3532.method_15374(yawRad);
      float[][] world = new float[8][3];

      for (int i = 0; i < 8; i++) {
         float lx = corners[i][0];
         float lz = corners[i][2];
         world[i][0] = cx + lx * cosY + lz * sinY;
         world[i][1] = y0 + corners[i][1];
         world[i][2] = cz - lx * sinY + lz * cosY;
      }

      int[][] edgePairs = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};

      for (int[] pair : edgePairs) {
         float[] a = world[pair[0]];
         float[] b = world[pair[1]];
         buf.method_22918(base, a[0], a[1], a[2]).method_22915(c[0], c[1], c[2], c[3]);
         buf.method_22918(base, b[0], b[1], b[2]).method_22915(c[0], c[1], c[2], c[3]);
      }
   }

   private static void face(
      class_287 buf,
      Matrix4f base,
      float[] c,
      float shade,
      float yawRad,
      float cx,
      float cy,
      float cz,
      float ax,
      float ay,
      float az,
      float bx,
      float by,
      float bz,
      float dxx,
      float dy,
      float dz,
      float ex,
      float ey,
      float ez
   ) {
      float cosY = class_3532.method_15362(yawRad);
      float sinY = class_3532.method_15374(yawRad);
      float r = c[0] * shade;
      float g = c[1] * shade;
      float b2 = c[2] * shade;
      float a = c[3];
      vertex(buf, base, cosY, sinY, cx, cy, cz, ax, ay, az, r, g, b2, a);
      vertex(buf, base, cosY, sinY, cx, cy, cz, bx, by, bz, r, g, b2, a);
      vertex(buf, base, cosY, sinY, cx, cy, cz, dxx, dy, dz, r, g, b2, a);
      vertex(buf, base, cosY, sinY, cx, cy, cz, ex, ey, ez, r, g, b2, a);
   }

   private static void vertex(
      class_287 buf, Matrix4f base, float cosY, float sinY, float cx, float cy, float cz, float lx, float ly, float lz, float r, float g, float b, float a
   ) {
      float wx = cx + lx * cosY + lz * sinY;
      float wz = cz - lx * sinY + lz * cosY;
      buf.method_22918(base, wx, cy + ly, wz).method_22915(r, g, b, a);
   }

   public static boolean isGhostEntity(class_1297 entity) {
      return entity != null && entity.method_5628() >= 950000000;
   }

   private static boolean isOutsideRenderDistance(class_243 cameraPos, class_243 pos) {
      double renderDistance = ((Integer)mc.field_1690.method_42503().method_41753()).intValue();
      double maxDistance = (renderDistance + 1.0) * 16.0;
      return pos.method_1025(cameraPos) > maxDistance * maxDistance;
   }

   private static boolean isBehindCamera(class_243 cameraPos, class_243 pos) {
      if (mc.field_1724 == null) {
         return false;
      }

      double relX = pos.field_1352 - cameraPos.field_1352;
      double relY = pos.field_1351 - cameraPos.field_1351;
      double relZ = pos.field_1350 - cameraPos.field_1350;
      double distSq = relX * relX + relY * relY + relZ * relZ;
      if (distSq < 25.0) {
         return false;
      }

      float yaw = mc.field_1724.method_36454();
      float pitch = mc.field_1724.method_36455();

      try {
         class_4184 camera = mc.field_1773.method_19418();
         if (camera != null) {
            yaw = camera.method_19330();
            pitch = camera.method_19329();
         }
      } catch (Throwable var21) {
      }

      float yawRad = yaw * (float) (Math.PI / 180.0);
      float pitchRad = pitch * (float) (Math.PI / 180.0);
      float cosPitch = class_3532.method_15362(pitchRad);
      double lookX = -class_3532.method_15374(yawRad) * cosPitch;
      double lookY = -class_3532.method_15374(pitchRad);
      double lookZ = class_3532.method_15362(yawRad) * cosPitch;
      return relX * lookX + relY * lookY + relZ * lookZ < 0.0;
   }

   public static void polar$ghostAngles(class_10055 var0, float var1, float var2, float var3) {
      if (!Float.isNaN(var1)) {
         var0.field_53446 = var1;
         var0.field_53447 = class_3532.method_15393(var2 - var1);
         var0.field_53448 = var3;
      }
   }

   private static final class Ghost {
      UUID uuid;
      class_10055 state;
      boolean smoothingInitialized;
      double smoothX;
      double smoothY;
      double smoothZ;
      float smoothBodyYaw;
      float smoothHeadYaw;
      float smoothPitch;
      double pushX;
      double pushZ;
      long lastFrameNanos;
   }
}
