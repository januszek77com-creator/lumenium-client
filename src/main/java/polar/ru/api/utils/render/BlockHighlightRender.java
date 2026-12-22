package polar.ru.api.utils.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.utils.color.ColorUtils;

public final class BlockHighlightRender {
   public static final long FADE_START_MS = 720L;
   public static final long FADE_END_MS = 1200L;
   public static final String MODE_NORMAL = "Normal";
   public static final String MODE_GLOW = "Glow";
   public static final String MODE_LINE = "Line";
   private static final float[] RGBA = new float[4];

   private BlockHighlightRender() {
   }

   public static int themeColor() {
      return polar.INSTANCE != null && polar.INSTANCE.themeStorage != null ? ColorUtils.getThemeColor(0) : -1;
   }

   public static void add(List<BlockHighlightRender.Highlight> list, class_2338 pos, int max) {
      if (list.size() >= max) {
         list.remove(0);
      }

      list.add(new BlockHighlightRender.Highlight(pos.method_10062(), System.currentTimeMillis()));
   }

   public static void prune(List<BlockHighlightRender.Highlight> list, long now) {
      prune(list, now, 1200L);
   }

   public static void prune(List<BlockHighlightRender.Highlight> list, long now, long durationMs) {
      list.removeIf(h -> now - h.time() > durationMs);
   }

   public static float fade(long now, long time) {
      return fade(now, time, 1200L);
   }

   public static float fade(long now, long time, long durationMs) {
      long elapsed = now - time;
      long fadeStart = (long)((float)durationMs * 0.6F);
      if (elapsed <= fadeStart) {
         return 1.0F;
      }

      long fadeLen = Math.max(1L, durationMs - fadeStart);
      return Math.max(0.0F, 1.0F - (float)(elapsed - fadeStart) / (float)fadeLen);
   }

   public static void draw(class_4587 matrices, List<BlockHighlightRender.Highlight> list, int baseColor, long now) {
      draw(matrices, list, baseColor, now, true);
   }

   public static void draw(class_4587 matrices, List<BlockHighlightRender.Highlight> list, int baseColor, long now, boolean glow) {
      draw(matrices, list, baseColor, now, glow ? "Glow" : "Normal", 1200L);
   }

   public static void draw(class_4587 matrices, List<BlockHighlightRender.Highlight> list, int baseColor, long now, String mode, long durationMs) {
      if ("Taffne".equals(mode)) {
         TaffneRender.draw(matrices, list, baseColor, now, durationMs);
      } else if ("Nwm".equals(mode)) {
         NwmRender.draw(matrices, list, baseColor, now, durationMs);
      } else {
         boolean glow = "Glow".equals(mode);
         boolean lineOnly = "Line".equals(mode);
         if (baseColor != -1 && !list.isEmpty()) {
            class_310 mc = class_310.method_1551();
            class_243 camera = mc.field_1773.method_19418().method_19326();
            matrices.method_22903();
            matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
            Matrix4f matrix = matrices.method_23760().method_23761();
            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(class_10142.field_53876);
            class_289 tessellator = class_289.method_1348();
            if (glow) {
               RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
               class_287 glowBuf = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

               for (BlockHighlightRender.Highlight h : list) {
                  float fade = fade(now, h.time(), durationMs);
                  if (fade > 0.0F) {
                     storeRgba(fadeColor(baseColor, 0.34F * fade), RGBA);
                     boxQuads(
                        glowBuf,
                        matrix,
                        RGBA,
                        h.pos.method_10263() - 0.07F,
                        h.pos.method_10264() - 0.07F,
                        h.pos.method_10260() - 0.07F,
                        h.pos.method_10263() + 1.07F,
                        h.pos.method_10264() + 1.07F,
                        h.pos.method_10260() + 1.07F
                     );
                  }
               }

               class_286.method_43433(glowBuf.method_60800());
            }

            RenderSystem.defaultBlendFunc();
            if (!lineOnly) {
               class_287 fill = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

               for (BlockHighlightRender.Highlight hx : list) {
                  float fade = fade(now, hx.time(), durationMs);
                  if (fade > 0.0F) {
                     storeRgba(fadeColor(baseColor, (glow ? 0.22F : 0.3F) * fade), RGBA);
                     boxQuads(
                        fill,
                        matrix,
                        RGBA,
                        hx.pos.method_10263(),
                        hx.pos.method_10264(),
                        hx.pos.method_10260(),
                        hx.pos.method_10263() + 1.0F,
                        hx.pos.method_10264() + 1.0F,
                        hx.pos.method_10260() + 1.0F
                     );
                  }
               }

               class_286.method_43433(fill.method_60800());
            }

            RenderSystem.lineWidth(lineOnly ? 2.5F : 2.0F);
            class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (BlockHighlightRender.Highlight hxx : list) {
               float fade = fade(now, hxx.time(), durationMs);
               if (fade > 0.0F) {
                  storeRgba(fadeColor(baseColor, fade), RGBA);
                  boxLines(
                     lines,
                     matrix,
                     RGBA,
                     hxx.pos.method_10263(),
                     hxx.pos.method_10264(),
                     hxx.pos.method_10260(),
                     hxx.pos.method_10263() + 1.0F,
                     hxx.pos.method_10264() + 1.0F,
                     hxx.pos.method_10260() + 1.0F
                  );
               }
            }

            class_286.method_43433(lines.method_60800());
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
            matrices.method_22909();
         }
      }
   }

   private static void boxQuads(class_287 buffer, Matrix4f matrix, float[] c, float x0, float y0, float z0, float x1, float y1, float z1) {
      quad(buffer, matrix, c, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
      quad(buffer, matrix, c, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
      quad(buffer, matrix, c, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
      quad(buffer, matrix, c, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
      quad(buffer, matrix, c, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
      quad(buffer, matrix, c, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
   }

   private static void boxLines(class_287 buffer, Matrix4f matrix, float[] c, float x0, float y0, float z0, float x1, float y1, float z1) {
      line(buffer, matrix, c, x0, y0, z0, x1, y0, z0);
      line(buffer, matrix, c, x1, y0, z0, x1, y0, z1);
      line(buffer, matrix, c, x1, y0, z1, x0, y0, z1);
      line(buffer, matrix, c, x0, y0, z1, x0, y0, z0);
      line(buffer, matrix, c, x0, y1, z0, x1, y1, z0);
      line(buffer, matrix, c, x1, y1, z0, x1, y1, z1);
      line(buffer, matrix, c, x1, y1, z1, x0, y1, z1);
      line(buffer, matrix, c, x0, y1, z1, x0, y1, z0);
      line(buffer, matrix, c, x0, y0, z0, x0, y1, z0);
      line(buffer, matrix, c, x1, y0, z0, x1, y1, z0);
      line(buffer, matrix, c, x1, y0, z1, x1, y1, z1);
      line(buffer, matrix, c, x0, y0, z1, x0, y1, z1);
   }

   private static void storeRgba(int color, float[] out) {
      out[0] = (color >> 16 & 0xFF) / 255.0F;
      out[1] = (color >> 8 & 0xFF) / 255.0F;
      out[2] = (color & 0xFF) / 255.0F;
      out[3] = (color >>> 24) / 255.0F;
   }

   private static int fadeColor(int color, float factor) {
      int a = (int)((color >>> 24 & 0xFF) * factor);
      return Math.max(0, Math.min(255, a)) << 24 | color & 16777215;
   }

   private static void quad(
      class_287 buffer,
      Matrix4f matrix,
      float[] c,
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
      float z4
   ) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x4, y4, z4).method_22915(c[0], c[1], c[2], c[3]);
   }

   private static void line(class_287 buffer, Matrix4f matrix, float[] c, float x1, float y1, float z1, float x2, float y2, float z2) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
   }

   public record Highlight(class_2338 pos, long time) {
   }
}
