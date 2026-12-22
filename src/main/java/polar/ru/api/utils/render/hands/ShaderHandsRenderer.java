package polar.ru.api.utils.render.hands;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_10156;
import net.minecraft.class_10366;
import net.minecraft.class_276;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import polar.ru.api.QClient;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.ShaderUtils;
import polar.ru.api.utils.render.compat.GpuCompat;
import polar.ru.client.modules.impl.render.ShaderHands;

public final class ShaderHandsRenderer implements QClient {
   private static final class_2960 MIRROR_SILK_TEXTURE = class_2960.method_60655("lumenium", "textures/hands/silk_drape.png");
   private static ShaderHandsRenderer instance;
   private class_276 handsBuffer;
   private class_276 processedBuffer;
   private class_276 trailRead;
   private class_276 trailWrite;
   private final List<class_276> bloomBuffers = new ArrayList<>();
   private int width = -1;
   private int height = -1;
   private boolean capturing;
   private boolean mobileTint;
   private long lastTrailTime;
   private float smoothDt = 0.016666668F;
   private float smoothTrailRise;
   private float smoothTrailSway;
   private float smoothBurst;
   private long lastSwingMs = -10000L;
   private boolean wasSwinging;

   public static ShaderHandsRenderer getInstance() {
      if (instance == null) {
         instance = new ShaderHandsRenderer();
      }

      return instance;
   }

   public void captureBeforeHands() {
      try {
         ShaderHands module = this.getModule();
         if (module != null && module.isEnable()) {
            if (GpuCompat.allowCustomShaderPasses()) {
               this.ensureBuffers();
               if (this.handsBuffer != null) {
                  this.clear(this.handsBuffer);
                  this.handsBuffer.method_1235(true);
                  this.capturing = true;
               }
            } else {
               int color = this.mobileTintColor(module);
               RenderSystem.setShaderColor(ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color), 1.0F);
               this.mobileTint = true;
            }
         }
      } catch (Throwable var5) {
         this.capturing = false;
      }
   }

   public void captureAfterHands() {
      try {
         if (this.mobileTint) {
            this.mobileTint = false;
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (this.capturing) {
            this.capturing = false;
            mc.method_1522().method_1235(true);
            ShaderHands module = this.getModule();
            if (module != null && module.isEnable()) {
               this.beginFullscreenState();

               try {
                  this.buildProcessedHands(module);
                  this.renderEffects(module);
               } finally {
                  this.endFullscreenState();
                  mc.method_1522().method_1235(true);
               }
            }
         }
      } catch (Throwable var6) {
         this.capturing = false;

         try {
            mc.method_1522().method_1235(true);
         } catch (Throwable var16) {
         }

         try {
            if (this.handsBuffer != null) {
               this.beginFullscreenState();

               try {
                  this.copyTexture(this.handsBuffer.method_30277(), 1.0F);
               } finally {
                  this.endFullscreenState();
                  mc.method_1522().method_1235(true);
               }
            }
         } catch (Throwable var15) {
         }
      }
   }

   private int mobileTintColor(ShaderHands module) {
      try {
         if (module.fillRainbow.isState()) {
            int speed = Math.max(1, (int)(module.rainbowSpeed.get() * 30.0F));
            return ColorUtils.rainbow(speed, 0, 0.65F, 1.0F, 1.0F);
         } else if (module.mode.is("Mirror")) {
            return module.mirrorColorMode.is("Interface") ? this.themeColor() : this.parseColor(module.mirrorColor.get(), -7694081);
         } else if (module.mode.is("Glass") && module.fillColorMode.is("Custom")) {
            return -1;
         } else {
            return module.fillColorMode.is("Interface") ? this.themeColor() : this.parseColor(module.fillColor.get(), -48060);
         }
      } catch (Throwable var2) {
         return -48060;
      }
   }

   public boolean redirectMainWrite(boolean setViewport) {
      if (this.capturing && this.handsBuffer != null && GpuCompat.allowCustomShaderPasses()) {
         this.handsBuffer.method_1235(setViewport);
         return true;
      } else {
         return false;
      }
   }

   private void buildProcessedHands(ShaderHands module) {
      this.clear(this.processedBuffer);
      this.processedBuffer.method_1235(true);
      RenderSystem.disableDepthTest();
      RenderSystem.disableBlend();
      if (module.mode.is("Mirror")) {
         class_5944 shader = this.program(ShaderUtils.shaderHandsMirror);
         if (shader == null) {
            this.copyTexture(this.handsBuffer.method_30277(), 1.0F);
         } else {
            RenderSystem.setShader(ShaderUtils.shaderHandsMirror);
            RenderSystem.setShaderTexture(0, this.handsBuffer.method_30277());
            RenderSystem.setShaderTexture(1, MIRROR_SILK_TEXTURE);
            int color = module.mirrorColorMode.is("Interface") ? this.themeColor() : this.parseColor(module.mirrorColor.get(), -7694081);
            this.set(shader, "multiplier", ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color));
            this.set(shader, "mixFactor", module.mixFactor.get());
            this.set(shader, "rainbow", module.fillRainbow.isState() ? 1 : 0);
            this.set(shader, "rainbowTime", this.time());
            this.set(shader, "rainbowSpeed", module.rainbowSpeed.get());
            this.set(shader, "rainbowScale", module.rainbowScale.get());
            this.set(shader, "aspect", (float)this.width / Math.max(1, this.height));
            this.set(shader, "shading", module.keepShading.isState() ? module.shadingStrength.get() + 0.05F : 0.0F);
            this.drawFullscreenQuad();
         }
      } else {
         class_5944 shader = this.program(ShaderUtils.shaderHandsOverlay);
         boolean glassMode = module.mode.is("Glass");
         int blurIters = glassMode ? 3 : 0;
         int sceneBlur = 0;
         if (glassMode && blurIters > 0 && shader != null) {
            sceneBlur = this.runKawase(mc.method_1522().method_30277(), this.bloomIters(blurIters));
            this.processedBuffer.method_1235(true);
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();
         }

         if (shader == null) {
            this.copyTexture(this.handsBuffer.method_30277(), 1.0F);
         } else {
            RenderSystem.setShader(ShaderUtils.shaderHandsOverlay);
            RenderSystem.setShaderTexture(0, this.handsBuffer.method_30277());
            RenderSystem.setShaderTexture(1, sceneBlur != 0 ? sceneBlur : this.handsBuffer.method_30277());
            this.set(shader, "glassBlur", sceneBlur != 0 ? 1 : 0);
            int color;
            if (glassMode && module.fillColorMode.is("Custom")) {
               color = -1;
            } else {
               color = module.fillColorMode.is("Interface") ? this.themeColor() : this.parseColor(module.fillColor.get(), -48060);
            }

            this.set(shader, "color", ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color));
            this.set(shader, "fillAlpha", module.fillAlpha.get());
            this.set(shader, "shadingStrength", module.shadingStrength.get());
            this.set(shader, "keepShading", module.keepShading.isState() ? 1 : 0);
            this.set(shader, "rainbow", module.fillRainbow.isState() ? 1 : 0);
            this.set(shader, "rainbowTime", this.time());
            this.set(shader, "rainbowSpeed", module.rainbowSpeed.get());
            this.set(shader, "rainbowScale", module.rainbowScale.get());
            this.set(shader, "glass", module.mode.is("Glass") ? 1 : 0);
            this.set(shader, "time", this.time());
            this.drawFullscreenQuad();
         }
      }
   }

   private void renderEffects(ShaderHands module) {
      boolean outerGlow = module.glowEnabled.isState() && module.outerGlow.isState();
      boolean trail = module.trailEnabled.isState();
      int bloomTexture = -1;
      if (trail) {
         bloomTexture = this.runKawase(this.processedBuffer.method_30277(), this.bloomIters(module.glowRadius.get()));
         this.renderTrail(module, bloomTexture);
      } else if (outerGlow) {
         bloomTexture = this.runKawase(this.processedBuffer.method_30277(), this.bloomIters(module.glowRadius.get()));
         this.renderGlow(module, bloomTexture);
      } else if (module.outlineEnabled.isState() && module.autoColor.isState()) {
         bloomTexture = this.runKawase(this.processedBuffer.method_30277(), this.bloomIters(3.0F));
      }

      mc.method_1522().method_1235(true);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      this.copyTexture(this.processedBuffer.method_30277(), 1.0F);
      if (module.outlineEnabled.isState()) {
         this.renderOutline(module, bloomTexture);
      }
   }

   private int bloomIters(float radius) {
      int iters = Math.max(1, Math.round(radius));
      return GpuCompat.isConservativeMode() ? Math.min(iters, 3) : iters;
   }

   private void renderGlow(ShaderHands module, int bloomTexture) {
      class_5944 shader = this.program(ShaderUtils.shaderHandsGlow);
      if (shader != null) {
         mc.method_1522().method_1235(true);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(ShaderUtils.shaderHandsGlow);
         RenderSystem.setShaderTexture(0, bloomTexture);
         RenderSystem.setShaderTexture(1, this.processedBuffer.method_30277());
         this.setEffectColors(module, shader);
         this.set(shader, "exposure", module.glowExposure.get());
         this.set(shader, "autoColor", module.autoColor.isState() ? 1 : 0);
         this.set(shader, "saturation", module.saturation.get());
         this.drawFullscreenQuad();
         RenderSystem.defaultBlendFunc();
      }
   }

   private void renderOutline(ShaderHands module, int bloomTexture) {
      class_5944 shader = this.program(ShaderUtils.shaderHandsOutline);
      if (shader != null) {
         mc.method_1522().method_1235(true);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(ShaderUtils.shaderHandsOutline);
         RenderSystem.setShaderTexture(0, this.processedBuffer.method_30277());
         RenderSystem.setShaderTexture(1, bloomTexture == -1 ? this.processedBuffer.method_30277() : bloomTexture);
         int color = module.effectColorMode.is("Interface") ? this.themeColor() : this.parseColor(module.outlineColor.get(), -7694081);
         this.set(shader, "solidColor", ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color));
         this.set(shader, "texelSize", 1.0F / Math.max(1, this.width), 1.0F / Math.max(1, this.height));
         this.set(shader, "width", module.outlineWidth.get());
         this.set(shader, "alpha", 1.0F);
         this.set(shader, "rainbowTime", this.time());
         this.set(shader, "rainbowSpeed", module.rainbowSpeed.get());
         this.set(shader, "rainbowScale", module.rainbowScale.get());
         this.set(shader, "saturation", module.saturation.get());
         int colorMode = (module.mode.is("Fill") || module.mode.is("Mirror")) && module.fillRainbow.isState()
            ? 1
            : (module.autoColor.isState() && bloomTexture != -1 ? 2 : 0);
         this.set(shader, "colorMode", colorMode);
         this.drawFullscreenQuad();
      }
   }

   private void renderTrail(ShaderHands module, int bloomTexture) {
      class_5944 fadeShader = this.program(ShaderUtils.shaderHandsTrailFade);
      class_5944 colorShader = this.program(ShaderUtils.shaderHandsTrailColor);
      if (fadeShader != null && colorShader != null) {
         long now = System.currentTimeMillis();
         float rawDt = this.lastTrailTime > 0L ? (float)(now - this.lastTrailTime) / 1000.0F : 0.016666668F;
         this.lastTrailTime = now;
         if (rawDt <= 0.0F || rawDt > 0.05F) {
            rawDt = this.smoothDt;
         }

         rawDt = Math.max(0.0069444445F, Math.min(0.016666668F, rawDt));
         this.smoothDt = this.smoothDt + (rawDt - this.smoothDt) * 0.08F;
         float dt = this.smoothDt;
         float t = this.time();
         float riseDelta = module.trailRise.get() * dt;
         float swayDelta = (float)(Math.sin(t * 3.6F) - Math.sin((t - dt) * 3.6F)) * module.trailSway.get();
         float smooth = 1.0F - (float)Math.exp(-dt * 8.0F);
         this.smoothTrailRise = this.smoothTrailRise + (riseDelta - this.smoothTrailRise) * smooth;
         this.smoothTrailSway = this.smoothTrailSway + (swayDelta - this.smoothTrailSway) * smooth;
         boolean swinging = mc.field_1724 != null && mc.field_1724.method_6055(1.0F) > 0.01F;
         if (module.trailBurst.isState() && swinging && !this.wasSwinging) {
            this.lastSwingMs = now;
         }

         this.wasSwinging = swinging;
         float burst = Math.max(0.0F, 1.0F - (float)(now - this.lastSwingMs) / 450.0F);
         this.smoothBurst = this.smoothBurst + (burst - this.smoothBurst) * (1.0F - (float)Math.exp(-dt * 6.0F));
         float fadeAdd = this.smoothBurst * module.trailBurstPower.get() * 0.012F;
         this.clear(this.trailWrite);
         this.trailWrite.method_1235(true);
         RenderSystem.disableBlend();
         RenderSystem.setShader(ShaderUtils.shaderHandsTrailFade);
         RenderSystem.setShaderTexture(0, this.trailRead.method_30277());
         this.set(fadeShader, "offset", this.smoothTrailSway, this.smoothTrailRise);
         this.set(fadeShader, "texSize", this.trailRead.field_1482, this.trailRead.field_1481);
         this.set(fadeShader, "fade", module.trailFade.get() + fadeAdd);
         this.set(fadeShader, "time", t);
         this.set(fadeShader, "dt", dt);
         this.set(fadeShader, "turb", module.trailTurb.get());
         this.set(fadeShader, "flickAmp", module.trailFlicker.get());
         this.drawFullscreenQuad();
         this.trailWrite.method_1235(true);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(1, 771);
         RenderSystem.setShader(ShaderUtils.shaderHandsTrailColor);
         RenderSystem.setShaderTexture(0, bloomTexture);
         this.setEffectColors(module, colorShader);
         this.set(colorShader, "exposure", module.glowExposure.get());
         this.set(colorShader, "autoColor", module.autoColor.isState() ? 1 : 0);
         this.set(colorShader, "saturation", module.saturation.get());
         this.drawFullscreenQuad();
         if (module.trailModel.isState()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            this.copyTexture(this.processedBuffer.method_30277(), module.trailModelAlpha.get());
         }

         mc.method_1522().method_1235(true);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(1, 771);
         this.copyTexture(this.trailWrite.method_30277(), 1.0F);
         RenderSystem.defaultBlendFunc();
         class_276 swap = this.trailRead;
         this.trailRead = this.trailWrite;
         this.trailWrite = swap;
      } else {
         this.renderGlow(module, bloomTexture);
      }
   }

   private int runKawase(int sourceTexture, int iterations) {
      this.ensureBloomBuffers(iterations);
      class_5944 down = this.program(ShaderUtils.shaderHandsKawaseDown);
      class_5944 up = this.program(ShaderUtils.shaderHandsKawaseUp);
      if (down != null && up != null && !this.bloomBuffers.isEmpty()) {
         int current = sourceTexture;
         RenderSystem.disableBlend();

         for (int i = 0; i < iterations; i++) {
            class_276 target = this.bloomBuffers.get(i);
            this.clear(target);
            target.method_1235(true);
            RenderSystem.setShader(ShaderUtils.shaderHandsKawaseDown);
            RenderSystem.setShaderTexture(0, current);
            this.setKawase(down, target, 1.0F + i);
            this.drawFullscreenQuad();
            current = target.method_30277();
         }

         for (int i = iterations - 1; i >= 1; i--) {
            class_276 target = this.bloomBuffers.get(i - 1);
            this.clear(target);
            target.method_1235(true);
            RenderSystem.setShader(ShaderUtils.shaderHandsKawaseUp);
            RenderSystem.setShaderTexture(0, current);
            this.setKawase(up, target, 1.0F + i);
            this.set(up, "color", 1.0F, 1.0F, 1.0F);
            this.drawFullscreenQuad();
            current = target.method_30277();
         }

         return current;
      } else {
         return sourceTexture;
      }
   }

   private void ensureBuffers() {
      int newWidth = Math.max(2, mc.method_22683().method_4489());
      int newHeight = Math.max(2, mc.method_22683().method_4506());
      if (newWidth != this.width || newHeight != this.height || this.handsBuffer == null) {
         this.deleteBuffers();
         this.width = newWidth;
         this.height = newHeight;
         this.handsBuffer = new class_6367(this.width, this.height, true);
         this.processedBuffer = new class_6367(this.width, this.height, false);
         this.trailRead = new class_6367(Math.max(2, this.width / 2), Math.max(2, this.height / 2), false);
         this.trailWrite = new class_6367(Math.max(2, this.width / 2), Math.max(2, this.height / 2), false);
         this.linear(this.handsBuffer);
         this.linear(this.processedBuffer);
         this.linear(this.trailRead);
         this.linear(this.trailWrite);
         this.clear(this.trailRead);
         this.clear(this.trailWrite);
      }
   }

   private void ensureBloomBuffers(int count) {
      while (this.bloomBuffers.size() > count) {
         this.bloomBuffers.remove(this.bloomBuffers.size() - 1).method_1238();
      }

      for (int i = 0; i < count; i++) {
         int bufferWidth = Math.max(2, this.width >> i + 1);
         int bufferHeight = Math.max(2, this.height >> i + 1);
         if (i >= this.bloomBuffers.size()) {
            class_276 framebuffer = new class_6367(bufferWidth, bufferHeight, false);
            this.linear(framebuffer);
            this.bloomBuffers.add(framebuffer);
         } else {
            class_276 framebuffer = this.bloomBuffers.get(i);
            if (framebuffer.field_1482 != bufferWidth || framebuffer.field_1481 != bufferHeight) {
               framebuffer.method_1238();
               class_276 var7 = new class_6367(bufferWidth, bufferHeight, false);
               this.linear(var7);
               this.bloomBuffers.set(i, var7);
            }
         }
      }
   }

   private void beginFullscreenState() {
      RenderSystem.backupProjectionMatrix();
      float scaledWidth = Math.max(1, mc.method_22683().method_4486());
      float scaledHeight = Math.max(1, mc.method_22683().method_4502());
      Matrix4f ortho = new Matrix4f().setOrtho(0.0F, scaledWidth, scaledHeight, 0.0F, -1000.0F, 1000.0F);
      RenderSystem.setProjectionMatrix(ortho, class_10366.field_54954);
      Matrix4fStack modelView = RenderSystem.getModelViewStack();
      modelView.pushMatrix();
      modelView.identity();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
   }

   private void endFullscreenState() {
      RenderSystem.getModelViewStack().popMatrix();
      RenderSystem.restoreProjectionMatrix();
      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, 0);
      RenderSystem.setShaderTexture(1, 0);
   }

   private void copyTexture(int texture, float alpha) {
      RenderSystem.setShader(class_10142.field_53880);
      RenderSystem.setShaderTexture(0, texture);
      this.drawFullscreenQuad(alpha);
   }

   private void setEffectColors(ShaderHands module, class_5944 shader) {
      int first;
      int second;
      if (module.effectColorMode.is("Interface")) {
         first = this.themeColor();
         second = first;
      } else {
         first = this.parseColor(module.glowColor1.get(), -7694081);
         second = this.parseColor(module.glowColor2.get(), -37972);
      }

      this.set(shader, "color", ColorUtils.redf(first), ColorUtils.greenf(first), ColorUtils.bluef(first));
      this.set(shader, "color2", ColorUtils.redf(second), ColorUtils.greenf(second), ColorUtils.bluef(second));
   }

   public void endCaptureIfDangling() {
      if (this.capturing) {
         this.capturing = false;
         this.mobileTint = false;

         try {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         } catch (Throwable var3) {
         }

         try {
            mc.method_1522().method_1235(true);
         } catch (Throwable var2) {
         }
      }
   }

   public void release() {
      boolean wasCapturing = this.capturing;
      this.capturing = false;
      if (wasCapturing) {
         mc.method_1522().method_1235(true);
      }

      this.deleteBuffers();
      this.width = this.height = -1;
      this.lastTrailTime = 0L;
      this.smoothDt = 0.016666668F;
      this.smoothTrailRise = 0.0F;
      this.smoothTrailSway = 0.0F;
      this.smoothBurst = 0.0F;
      this.wasSwinging = false;
   }

   private void deleteBuffers() {
      if (this.handsBuffer != null) {
         this.handsBuffer.method_1238();
      }

      if (this.processedBuffer != null) {
         this.processedBuffer.method_1238();
      }

      if (this.trailRead != null) {
         this.trailRead.method_1238();
      }

      if (this.trailWrite != null) {
         this.trailWrite.method_1238();
      }

      this.handsBuffer = this.processedBuffer = this.trailRead = this.trailWrite = null;
      this.bloomBuffers.forEach(class_276::method_1238);
      this.bloomBuffers.clear();
   }

   private ShaderHands getModule() {
      return ShaderHands.INSTANCE;
   }

   private class_5944 program(class_10156 key) {
      return mc.method_62887().method_62947(key);
   }

   private int themeColor() {
      return ColorUtils.getThemeColor();
   }

   private int parseColor(String text, int fallback) {
      try {
         String value = text == null ? "" : text.trim();
         if (value.startsWith("#")) {
            value = value.substring(1);
         }

         return value.length() != 6 ? fallback : 0xFF000000 | Integer.parseInt(value, 16);
      } catch (RuntimeException var41) {
         return fallback;
      }
   }

   private float time() {
      return (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
   }

   private void clear(class_276 framebuffer) {
      framebuffer.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
      framebuffer.method_1230();
   }

   private void linear(class_276 framebuffer) {
      RenderSystem.bindTexture(framebuffer.method_30277());
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      RenderSystem.bindTexture(0);
   }

   private void setKawase(class_5944 shader, class_276 target, float offset) {
      this.set(shader, "uSize", target.field_1482, target.field_1481);
      this.set(shader, "uOffset", offset, offset);
      this.set(shader, "uHalfPixel", 0.5F / Math.max(1, target.field_1482), 0.5F / Math.max(1, target.field_1481));
   }

   private void set(class_5944 shader, String name, float value) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1251(value);
      }
   }

   private void set(class_5944 shader, String name, int value) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_35649(value);
      }
   }

   private void set(class_5944 shader, String name, float x, float y) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1255(x, y);
      }
   }

   private void set(class_5944 shader, String name, float x, float y, float z) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1249(x, y, z);
      }
   }

   private void drawFullscreenQuad() {
      this.drawFullscreenQuad(1.0F);
   }

   private void drawFullscreenQuad(float alpha) {
      float scaledWidth = Math.max(1, mc.method_22683().method_4486());
      float scaledHeight = Math.max(1, mc.method_22683().method_4502());
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22912(0.0F, 0.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, alpha);
      buffer.method_22912(0.0F, scaledHeight, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, alpha);
      buffer.method_22912(scaledWidth, scaledHeight, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, alpha);
      buffer.method_22912(scaledWidth, 0.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, alpha);
      class_286.method_43433(buffer.method_60800());
   }
}
