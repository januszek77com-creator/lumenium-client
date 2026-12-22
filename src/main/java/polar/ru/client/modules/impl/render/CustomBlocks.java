package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.class_1011;
import net.minecraft.class_10142;
import net.minecraft.class_1041;
import net.minecraft.class_1043;
import net.minecraft.class_276;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.render.ShaderUtils;
import polar.ru.api.utils.render.compat.GpuCompat;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class CustomBlocks extends Module {
   public static CustomBlocks INSTANCE = new CustomBlocks();
   private final FloatSetting strength = new FloatSetting("Strength", 0.6F, 0.05F, 1.0F, 0.05F);
   private final FloatSetting speed = new FloatSetting("Speed", 1.0F, 0.1F, 3.0F, 0.05F);
   private final FloatSetting drops = new FloatSetting("Drops", 6.0F, 2.0F, 14.0F, 0.5F);
   private final FloatSetting gloss = new FloatSetting("Gloss", 0.5F, 0.0F, 2.0F, 0.05F);
   private final FloatSetting tint = new FloatSetting("Tint", 0.35F, 0.0F, 1.0F, 0.05F);
   private class_276 sceneBuffer;
   private class_276 depthBuffer;
   private int bufferWidth = -1;
   private int bufferHeight = -1;
   private static final class_2960 DROPS_TEX_ID = class_2960.method_60655("lumenium", "customblocks_drops");
   private class_1043 dropsTexture;
   private boolean dropsTextureReady;
   private static final int GL11_NEAREST = 9728;

   public CustomBlocks() {
      super("Custom Blocks", "Wet glass world with rain", Module.ModuleCategory.RENDER);
      this.addSettings(this.strength, this.speed, this.drops, this.gloss, this.tint);
   }

   @Override
   public void onDisable() {
      this.deleteBuffers();
      super.onDisable();
   }

   public static void applyWorldPass() {
      CustomBlocks module = INSTANCE;
      if (module != null
         && module.isEnable()
         && mc.field_1687 != null
         && mc.field_1724 != null
         && mc.field_1769 != null
         && GpuCompat.allowCustomShaderPasses()
         && GpuCompat.allowDepthBlit()) {
         try {
            module.renderWetGlass();
         } catch (Throwable var4) {
            try {
               mc.method_1522().method_1235(true);
            } catch (Throwable var3) {
            }
         }
      }
   }

   @EventLink
   public void onHudRender(EventRender.Default event) {
      if (this.isEnable() && mc.field_1687 != null && mc.field_1724 != null && !GpuCompat.allowCustomShaderPasses()) {
         try {
            this.renderMobileOverlay(event.getContext().method_51448());
         } catch (Throwable var3) {
         }
      }
   }

   private void renderMobileOverlay(class_4587 matrices) {
      this.ensureDropsTexture();
      if (this.dropsTextureReady) {
         class_1041 window = mc.method_22683();
         float w = Math.max(window.method_4486(), 1.0F);
         float h = Math.max(window.method_4502(), 1.0F);
         Matrix4f m = matrices.method_23760().method_23761();
         float t = (float)(System.currentTimeMillis() % 1000000L) / 1000.0F;
         float strength = this.strength.get();
         float speed = this.speed.get();
         float drops = this.drops.get();
         float gloss = this.gloss.get();
         float tint = this.tint.get();
         RenderSystem.enableBlend();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ZERO, class_4534.ONE);
         RenderSystem.setShader(class_10142.field_53876);
         class_287 tb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         float ta = 0.04F + 0.1F * tint;
         tb.method_22918(m, 0.0F, 0.0F, 0.0F).method_22915(0.55F, 0.64F, 0.76F, ta);
         tb.method_22918(m, 0.0F, h, 0.0F).method_22915(0.55F, 0.64F, 0.76F, ta);
         tb.method_22918(m, w, h, 0.0F).method_22915(0.55F, 0.64F, 0.76F, ta);
         tb.method_22918(m, w, 0.0F, 0.0F).method_22915(0.55F, 0.64F, 0.76F, ta);
         class_286.method_43433(tb.method_60800());
         float uScale = 2.0F + drops * 0.45F;
         float vScale = 3.0F + drops * 0.6F;
         float vOff1 = -t * speed * 0.55F;
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, DROPS_TEX_ID);
         this.rawTexturedQuad(m, w, h, uScale, vScale, vOff1, 0.72F, 0.8F, 0.92F, 0.3F * strength);
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
         float vOff2 = -t * speed * 0.22F;
         this.rawTexturedQuad(m, w, h, uScale * 1.7F, vScale * 1.7F, vOff2, 0.85F, 0.92F, 1.0F, 0.16F * strength * (0.5F + gloss));
         RenderSystem.setShaderTexture(0, 0);
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   private void rawTexturedQuad(Matrix4f m, float w, float h, float uScale, float vScale, float vOff, float r, float g, float b, float a) {
      if (!(a < 0.004F)) {
         class_287 qb = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         qb.method_22918(m, 0.0F, 0.0F, 0.0F).method_22913(0.0F, vOff).method_22915(r, g, b, a);
         qb.method_22918(m, 0.0F, h, 0.0F).method_22913(0.0F, vOff + vScale).method_22915(r, g, b, a);
         qb.method_22918(m, w, h, 0.0F).method_22913(uScale, vOff + vScale).method_22915(r, g, b, a);
         qb.method_22918(m, w, 0.0F, 0.0F).method_22913(uScale, vOff).method_22915(r, g, b, a);
         class_286.method_43433(qb.method_60800());
      }
   }

   private void ensureDropsTexture() {
      if (!this.dropsTextureReady) {
         try {
            if (this.dropsTexture == null) {
               int size = 128;
               class_1011 image = new class_1011(size, size, false);
               Random rng = new Random(210964L);

               for (int i = 0; i < 46; i++) {
                  int x = rng.nextInt(size);
                  int y = rng.nextInt(size);
                  int len = 5 + rng.nextInt(14);
                  int width = rng.nextBoolean() ? 1 : 2;
                  int bright = 150 + rng.nextInt(105);

                  for (int d = 0; d < len; d++) {
                     int py = (y + d) % size;
                     int alpha = (int)(bright * (1.0F - (float)d / len) * 0.85F);

                     for (int px = 0; px < width; px++) {
                        image.method_61941((x + px) % size, py, alpha << 24 | 13162736);
                     }
                  }

                  image.method_61941(x, y, -337054465);
                  if (width > 1) {
                     image.method_61941((x + 1) % size, y, -924257025);
                  }
               }

               for (int i = 0; i < 28; i++) {
                  int x = rng.nextInt(size);
                  int y = rng.nextInt(size);
                  int rad = 1 + rng.nextInt(2);
                  int alpha = 120 + rng.nextInt(110);

                  for (int dx = -rad; dx <= rad; dx++) {
                     for (int dy = -rad; dy <= rad; dy++) {
                        if (dx * dx + dy * dy <= rad * rad) {
                           image.method_61941((x + dx + size) % size, (y + dy + size) % size, alpha << 24 | 14478591);
                        }
                     }
                  }
               }

               this.dropsTexture = new class_1043(image);
               mc.method_1531().method_4616(DROPS_TEX_ID, this.dropsTexture);
               RenderSystem.bindTexture(this.dropsTexture.method_4624());
               GL11.glTexParameteri(3553, 10242, 10497);
               GL11.glTexParameteri(3553, 10243, 10497);
               RenderSystem.bindTexture(0);
            }

            this.dropsTextureReady = true;
         } catch (Throwable var14) {
            this.dropsTextureReady = false;
         }
      }
   }

   private void renderWetGlass() {
      class_276 main = mc.method_1522();
      this.ensureBuffers(main.field_1482, main.field_1481);
      if (this.sceneBuffer != null && this.depthBuffer != null) {
         this.sceneBuffer.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
         this.sceneBuffer.method_1230();
         GL30.glBindFramebuffer(36008, main.field_1476);
         GL30.glBindFramebuffer(36009, this.sceneBuffer.field_1476);
         GL30.glBlitFramebuffer(0, 0, main.field_1482, main.field_1481, 0, 0, this.sceneBuffer.field_1482, this.sceneBuffer.field_1481, 16384, 9728);
         GL30.glBindFramebuffer(36008, main.field_1476);
         GL30.glBindFramebuffer(36009, this.depthBuffer.field_1476);
         GL30.glBlitFramebuffer(0, 0, main.field_1482, main.field_1481, 0, 0, this.depthBuffer.field_1482, this.depthBuffer.field_1481, 256, 9728);
         main.method_1235(true);
         class_5944 shader = mc.method_62887().method_62947(ShaderUtils.customBlocksWet);
         if (shader != null) {
            main.method_1235(false);
            RenderSystem.disableBlend();
            RenderSystem.setShader(ShaderUtils.customBlocksWet);
            RenderSystem.setShaderTexture(0, this.sceneBuffer.method_30277());
            RenderSystem.setShaderTexture(1, this.depthBuffer.method_30278());
            this.setUniform(shader, "resolution", main.field_1482, main.field_1481);
            this.setUniform(shader, "time", (float)(System.currentTimeMillis() % 1000000L) / 1000.0F);
            this.setUniform(shader, "strength", this.strength.get());
            this.setUniform(shader, "speed", this.speed.get());
            this.setUniform(shader, "scale", this.drops.get());
            this.setUniform(shader, "gloss", this.gloss.get());
            this.setUniform(shader, "tint", this.tint.get());
            this.setUniform(shader, "depthCutoff", 0.0015F);
            this.drawFullscreenQuad();
            RenderSystem.setShaderTexture(0, 0);
            RenderSystem.setShaderTexture(1, 0);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            main.method_1235(true);
         }
      }
   }

   private void ensureBuffers(int width, int height) {
      if (width > 0 && height > 0 && GpuCompat.isValidBufferSize(width, height)) {
         if (this.bufferWidth != width || this.bufferHeight != height) {
            this.deleteBuffers();
            this.bufferWidth = width;
            this.bufferHeight = height;
         }

         if (this.sceneBuffer == null) {
            this.sceneBuffer = new class_6367(width, height, false);
            this.sceneBuffer.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
         }

         if (this.depthBuffer == null) {
            this.depthBuffer = new class_6367(width, height, true);
            this.depthBuffer.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
         }
      }
   }

   private void deleteBuffers() {
      if (this.sceneBuffer != null) {
         this.sceneBuffer.method_1238();
         this.sceneBuffer = null;
      }

      if (this.depthBuffer != null) {
         this.depthBuffer.method_1238();
         this.depthBuffer = null;
      }

      this.bufferWidth = -1;
      this.bufferHeight = -1;
   }

   private void setUniform(class_5944 shader, String name, float x, float y) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1255(x, y);
      }
   }

   private void setUniform(class_5944 shader, String name, float value) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1251(value);
      }
   }

   private void drawFullscreenQuad() {
      float width = Math.max(mc.method_22683().method_4486(), 1);
      float height = Math.max(mc.method_22683().method_4502(), 1);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22912(0.0F, 0.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22912(0.0F, height, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22912(width, height, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.method_22912(width, 0.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      class_286.method_43433(buffer.method_60800());
   }
}
