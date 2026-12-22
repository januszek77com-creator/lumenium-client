package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class JumpEffect extends Module {
   public static JumpEffect INSTANCE = new JumpEffect();
   private static final int MAX_WAVES = 16;
   private static final int MAX_BLOCKS_PER_FRAME = 400;
   private final FloatSetting radius = new FloatSetting("Radius", 4.0F, 2.0F, 8.0F, 0.5F);
   private final FloatSetting speed = new FloatSetting("Speed", 800.0F, 300.0F, 2000.0F, 50.0F);
   private final ModeSetting colors = new ModeSetting("Colors", "Theme", "Blue Pink", "Theme", "Rainbow", "Green Cyan", "Red Yellow", "Purple Orange");
   private final List<JumpEffect.WaveEffect> waveEffects = Collections.synchronizedList(new ArrayList<>());
   private final List<JumpEffect.ShapeDraw> drawList = new ArrayList<>();
   private static final List<JumpEffect.WaveEffect> hitWaves = Collections.synchronizedList(new ArrayList<>());
   private static final List<JumpEffect.ShapeDraw> hitDrawList = new ArrayList<>();
   private static boolean hitErrorReported = false;
   private boolean wasOnGround = true;
   private boolean errorReported = false;

   public JumpEffect() {
      super("JumpEffect", "Wave of blocks around you on jump", Module.ModuleCategory.RENDER);
      this.addSettings(this.radius, this.speed, this.colors);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.wasOnGround = mc.field_1724 != null && mc.field_1724.method_24828();
      this.waveEffects.clear();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.waveEffects.clear();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.handleJumpTrigger();
         long now = System.currentTimeMillis();
         synchronized (this.waveEffects) {
            this.waveEffects.removeIf(wave -> now - wave.startTime > wave.duration);
         }
      }
   }

   private void handleJumpTrigger() {
      boolean onGround = mc.field_1724.method_24828();
      boolean jumped = this.wasOnGround
         && !onGround
         && mc.field_1724.method_18798().field_1351 > 0.15
         && mc.field_1724.field_6017 <= 0.0F
         && !mc.field_1724.method_5799()
         && !mc.field_1724.method_5771()
         && !mc.field_1724.method_5765()
         && !mc.field_1724.method_6128()
         && !mc.field_1724.method_6059(class_1294.field_5902);
      this.wasOnGround = onGround;
      if (jumped) {
         class_2338 feet = mc.field_1724.method_24515();
         class_2338 ground = new class_2338(feet.method_10263(), feet.method_10264() - 1, feet.method_10260());
         this.waveEffects.add(new JumpEffect.WaveEffect(ground, System.currentTimeMillis(), (long)this.speed.get(), (int)Math.ceil(this.radius.get())));

         while (this.waveEffects.size() > 16) {
            this.waveEffects.remove(0);
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1687 != null && !this.waveEffects.isEmpty()) {
         try {
            this.renderWaves(event);
         } catch (Throwable var3) {
            this.waveEffects.clear();
            if (!this.errorReported) {
               this.errorReported = true;
               System.err.println("[JumpEffect] render failed once: " + var3);
            }
         }
      }
   }

   private void renderWaves(Event3DRender event) {
      long now = System.currentTimeMillis();
      synchronized (this.waveEffects) {
         this.waveEffects.removeIf(wave -> now - wave.startTime > wave.duration);
      }

      if (!this.waveEffects.isEmpty()) {
         int[] colorPair = this.resolveColors();
         int c1 = colorPair[0];
         int c2 = colorPair[1];
         this.drawList.clear();
         synchronized (this.waveEffects) {
            for (JumpEffect.WaveEffect wave : this.waveEffects) {
               if (this.drawList.size() >= 400) {
                  break;
               }

               wave.collect(this.drawList, c1, c2);
            }
         }

         if (!this.drawList.isEmpty()) {
            class_4587 matrices = event.getMatrices();
            class_243 camera = event.getCamera().method_19326();
            matrices.method_22903();
            matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
            Matrix4f matrix = matrices.method_23760().method_23761();
            class_289 tessellator = class_289.method_1348();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(class_10142.field_53876);
            class_287 fillBuffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

            for (JumpEffect.ShapeDraw draw : this.drawList) {
               draw.fill(fillBuffer, matrix);
            }

            class_286.method_43433(fillBuffer.method_60800());
            RenderSystem.lineWidth(1.5F);
            class_287 lineBuffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (JumpEffect.ShapeDraw drawx : this.drawList) {
               drawx.lines(lineBuffer, matrix);
            }

            class_286.method_43433(lineBuffer.method_60800());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            matrices.method_22909();
         }
      }
   }

   private int[] resolveColors() {
      String mode = this.colors.getCurrent();
      if ("Theme".equals(mode)) {
         int theme = this.getStableThemeColor();
         return new int[]{theme & 16777215, theme & 16777215};
      } else if ("Rainbow".equals(mode)) {
         return new int[]{ColorUtils.rainbow(30, 0, 0.65F, 1.0F, 1.0F) & 16777215, ColorUtils.rainbow(30, 120, 0.65F, 1.0F, 1.0F) & 16777215};
      } else if ("Green Cyan".equals(mode)) {
         return new int[]{6619030, 56575};
      } else if ("Red Yellow".equals(mode)) {
         return new int[]{16732240, 16768080};
      } else {
         return "Purple Orange".equals(mode) ? new int[]{11169535, 16752700} : new int[]{6605055, 16737480};
      }
   }

   private int getStableThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   public static void spawnHitWave(class_1297 victim) {
      if (QClient.mc.field_1687 != null && QClient.mc.field_1724 != null && victim != null && victim != QClient.mc.field_1724) {
         JumpEffect module = INSTANCE;
         class_2338 feet = victim.method_24515();
         class_2338 ground = new class_2338(feet.method_10263(), feet.method_10264() - 1, feet.method_10260());
         synchronized (hitWaves) {
            hitWaves.add(new JumpEffect.WaveEffect(ground, System.currentTimeMillis(), (long)module.speed.get(), (int)Math.ceil(module.radius.get())));

            while (hitWaves.size() > 16) {
               hitWaves.remove(0);
            }
         }
      }
   }

   public static boolean hasHitWaves() {
      return !hitWaves.isEmpty();
   }

   public static void clearHitWaves() {
      hitWaves.clear();
      hitDrawList.clear();
   }

   public static void renderHitWaves(Event3DRender event) {
      if (!hitWaves.isEmpty()) {
         try {
            long now = System.currentTimeMillis();
            synchronized (hitWaves) {
               hitWaves.removeIf(wave -> now - wave.startTime > wave.duration);
            }

            if (hitWaves.isEmpty()) {
               return;
            }

            int[] colorPair = INSTANCE.resolveColors();
            int c1 = colorPair[0];
            int c2 = colorPair[1];
            hitDrawList.clear();
            synchronized (hitWaves) {
               for (JumpEffect.WaveEffect wave : hitWaves) {
                  if (hitDrawList.size() >= 400) {
                     break;
                  }

                  wave.collect(hitDrawList, c1, c2);
               }
            }

            if (hitDrawList.isEmpty()) {
               return;
            }

            class_4587 matrices = event.getMatrices();
            class_243 camera = event.getCamera().method_19326();
            matrices.method_22903();
            matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
            Matrix4f matrix = matrices.method_23760().method_23761();
            class_289 tessellator = class_289.method_1348();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(class_10142.field_53876);
            class_287 fillBuffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

            for (JumpEffect.ShapeDraw draw : hitDrawList) {
               draw.fill(fillBuffer, matrix);
            }

            class_286.method_43433(fillBuffer.method_60800());
            RenderSystem.lineWidth(1.5F);
            class_287 lineBuffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

            for (JumpEffect.ShapeDraw drawx : hitDrawList) {
               drawx.lines(lineBuffer, matrix);
            }

            class_286.method_43433(lineBuffer.method_60800());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            matrices.method_22909();
         } catch (Throwable var16) {
            hitWaves.clear();
            hitDrawList.clear();
            if (!hitErrorReported) {
               hitErrorReported = true;
               System.err.println("[JumpEffect] hit-wave render failed once: " + var16);
            }
         }
      }
   }

   private static int getGradientColor(int c1, int c2, float t) {
      float smoothT = (float)(Math.sin((t - 0.5F) * Math.PI) * 0.5 + 0.5);
      return lerpColor(c1, c2, smoothT);
   }

   private static int lerpColor(int c1, int c2, float t) {
      int r1 = c1 >> 16 & 0xFF;
      int g1 = c1 >> 8 & 0xFF;
      int b1 = c1 & 0xFF;
      int r2 = c2 >> 16 & 0xFF;
      int g2 = c2 >> 8 & 0xFF;
      int b2 = c2 & 0xFF;
      int r = clamp255(Math.round(r1 + (r2 - r1) * t));
      int g = clamp255(Math.round(g1 + (g2 - g1) * t));
      int b = clamp255(Math.round(b1 + (b2 - b1) * t));
      return r << 16 | g << 8 | b;
   }

   private static int clamp255(int v) {
      return Math.max(0, Math.min(255, v));
   }

   private static float easeOutCubic(float x) {
      return 1.0F - (float)Math.pow(1.0F - x, 3.0);
   }

   private static float easeInCubic(float x) {
      return x * x * x;
   }

   private static final class ShapeDraw {
      final class_2338 pos;
      final List<class_238> boxes;
      final int argb;

      ShapeDraw(class_2338 pos, List<class_238> boxes, int argb) {
         this.pos = pos;
         this.boxes = boxes;
         this.argb = argb;
      }

      private float baseX() {
         return this.pos.method_10263();
      }

      private float baseY() {
         return this.pos.method_10264();
      }

      private float baseZ() {
         return this.pos.method_10260();
      }

      void fill(class_287 buffer, Matrix4f matrix) {
         float a = (this.argb >>> 24 & 0xFF) / 255.0F;
         float fa = a * 0.35F;
         float r = (this.argb >> 16 & 0xFF) / 255.0F;
         float g = (this.argb >> 8 & 0xFF) / 255.0F;
         float b = (this.argb & 0xFF) / 255.0F;

         for (class_238 box : this.boxes) {
            float minX = this.baseX() + (float)box.field_1323;
            float minY = this.baseY() + (float)box.field_1322;
            float minZ = this.baseZ() + (float)box.field_1321;
            float maxX = this.baseX() + (float)box.field_1320;
            float maxY = this.baseY() + (float)box.field_1325;
            float maxZ = this.baseZ() + (float)box.field_1324;
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, fa);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, fa);
         }
      }

      void lines(class_287 buffer, Matrix4f matrix) {
         float a = (this.argb >>> 24 & 0xFF) / 255.0F;
         float r = (this.argb >> 16 & 0xFF) / 255.0F;
         float g = (this.argb >> 8 & 0xFF) / 255.0F;
         float b = (this.argb & 0xFF) / 255.0F;

         for (class_238 box : this.boxes) {
            float minX = this.baseX() + (float)box.field_1323;
            float minY = this.baseY() + (float)box.field_1322;
            float minZ = this.baseZ() + (float)box.field_1321;
            float maxX = this.baseX() + (float)box.field_1320;
            float maxY = this.baseY() + (float)box.field_1325;
            float maxZ = this.baseZ() + (float)box.field_1324;
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
            buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
         }
      }
   }

   private static class WaveEffect {
      final class_2338 centerPos;
      final long startTime;
      final long duration;
      final int maxRadius;

      WaveEffect(class_2338 centerPos, long startTime, long duration, int maxRadius) {
         this.centerPos = centerPos;
         this.startTime = startTime;
         this.duration = duration;
         this.maxRadius = maxRadius;
      }

      public void collect(List<JumpEffect.ShapeDraw> out, int c1, int c2) {
         if (QClient.mc.field_1687 != null) {
            long elapsed = System.currentTimeMillis() - this.startTime;
            float progress = (float)elapsed / (float)this.duration;
            if (progress >= 0.0F && progress < 1.0F) {
               float currentRadius = JumpEffect.easeOutCubic(progress) * this.maxRadius;
               float fadeInDuration = 0.15F;
               float fadeOutStart = 0.75F;
               float globalAlpha;
               if (progress < fadeInDuration) {
                  globalAlpha = progress / fadeInDuration;
               } else if (progress >= fadeOutStart) {
                  float fadeOutProgress = (progress - fadeOutStart) / (1.0F - fadeOutStart);
                  globalAlpha = 1.0F - JumpEffect.easeInCubic(fadeOutProgress);
               } else {
                  globalAlpha = 1.0F;
               }

               for (int x = -this.maxRadius; x <= this.maxRadius; x++) {
                  if (out.size() >= 400) {
                     return;
                  }

                  for (int z = -this.maxRadius; z <= this.maxRadius; z++) {
                     if (out.size() >= 400) {
                        return;
                     }

                     double distanceFromCenter = Math.sqrt(x * x + z * z);
                     if (!(distanceFromCenter > currentRadius + 0.5F) && !(distanceFromCenter < currentRadius - 2.5F)) {
                        class_2338 blockPos = this.centerPos.method_10081(new class_2338(x, 0, z));
                        class_2680 state = QClient.mc.field_1687.method_8320(blockPos);
                        if (!state.method_26215()) {
                           class_265 shape = state.method_26218(QClient.mc.field_1687, blockPos);
                           List boxes = shape.method_1090();
                           if (boxes != null && !boxes.isEmpty()) {
                              float waveProgress = (float)(distanceFromCenter / this.maxRadius);
                              float localAlpha = 1.0F - Math.abs((float)distanceFromCenter - currentRadius) / 2.5F;
                              localAlpha = Math.max(0.0F, Math.min(1.0F, localAlpha));
                              float pulseOffset = waveProgress * 2.0F;
                              float pulse = (float)Math.sin((double)(progress * (float) Math.PI * 4.0F) - pulseOffset);
                              pulse = (pulse + 1.0F) / 2.0F;
                              localAlpha *= 0.5F + pulse * 0.5F;
                              localAlpha *= globalAlpha;
                              if (localAlpha > 0.02F) {
                                 int gradientColor = JumpEffect.getGradientColor(c1, c2, waveProgress);
                                 int alpha = JumpEffect.clamp255((int)(localAlpha * 180.0F));
                                 out.add(new JumpEffect.ShapeDraw(blockPos, boxes, alpha << 24 | gradientColor & 16777215));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
