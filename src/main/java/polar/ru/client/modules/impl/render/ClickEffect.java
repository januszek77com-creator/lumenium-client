package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class ClickEffect extends Module {
   public static ClickEffect INSTANCE = new ClickEffect();
   private static final float BASE_LIFETIME_MS = 800.0F;
   private static final int MAX_CIRCLES = 6;
   private final FloatSetting size = new FloatSetting("Size", 34.0F, 10.0F, 250.0F, 1.0F);
   private final FloatSetting speed = new FloatSetting("Speed", 1.2F, 0.5F, 5.0F, 0.1F);
   private final FloatSetting fadeSpeed = new FloatSetting("Disappear Speed", 1.5F, 1.0F, 5.0F, 0.5F);
   private final FloatSetting spin = new FloatSetting("Spin Speed", 1.0F, 0.0F, 4.0F, 0.1F);
   private final List<ClickEffect.Circle> circles = new ArrayList<>();
   private final class_2960 circleTexture = class_2960.method_60655("lumenium", "textures/jumpcircle/circle.png");
   private boolean wasPressed;

   private ClickEffect() {
      super("Click Effect", "Ring in the middle of the screen when you left click", Module.ModuleCategory.RENDER);
      this.addSettings(this.size, this.speed, this.fadeSpeed, this.spin);
   }

   @Override
   public void onEnable() {
      this.circles.clear();
      this.wasPressed = this.isLeftDown();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.circles.clear();
      super.onDisable();
   }

   private boolean isLeftDownGlfw() {
      try {
         return mc.method_22683() != null && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 0) == 1;
      } catch (Throwable ignored) {
         return false;
      }
   }

   private float lifeTimeMs() {
      return 800.0F / Math.max(0.25F, this.speed.get());
   }

   @EventLink
   public void onRender(EventRender.Default event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         long now = System.currentTimeMillis();
         boolean inGame = mc.field_1755 == null;
         boolean pressed = inGame && this.isLeftDown();
         if (pressed && !this.wasPressed) {
            this.circles.add(new ClickEffect.Circle(now));

            while (this.circles.size() > 6) {
               this.circles.remove(0);
            }
         }

         this.wasPressed = pressed;
         float lifeMs = this.lifeTimeMs();
         Iterator<ClickEffect.Circle> it = this.circles.iterator();

         while (it.hasNext()) {
            if (now - it.next().startMs > (long)lifeMs) {
               it.remove();
            }
         }

         if (!this.circles.isEmpty()) {
            class_4587 matrices = event.getContext().method_51448();
            float cx = mc.method_22683().method_4486() / 2.0F;
            float cy = mc.method_22683().method_4502() / 2.0F;
            RenderSystem.enableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.blendFunc(770, 1);
            RenderSystem.setShader(class_10142.field_53880);
            RenderSystem.setShaderTexture(0, this.circleTexture);

            try {
               for (ClickEffect.Circle circle : this.circles) {
                  float progress = (float)(now - circle.startMs) / lifeMs;
                  if (!(progress >= 1.0F)) {
                     float alpha = 1.0F - class_3532.method_15363(progress * this.fadeSpeed.get(), 0.0F, 1.0F);
                     if (!(alpha <= 0.01F)) {
                        this.drawCircle(matrices, cx, cy, circle, progress, alpha, now);
                     }
                  }
               }
            } finally {
               RenderSystem.defaultBlendFunc();
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      } else {
         this.circles.clear();
         this.wasPressed = false;
      }
   }

   private void drawCircle(class_4587 matrices, float cx, float cy, ClickEffect.Circle circle, float progress, float alpha, long now) {
      float lifeSec = (float)(now - circle.startMs) / 1000.0F;
      float eased = 1.0F - (float)Math.pow(1.0F - progress, 3.0);
      float pulse = (float)Math.sin(lifeSec * 7.0F * this.speed.get());
      float scale = Math.min(eased, 1.0F) * this.size.get() * (1.0F + pulse * 0.06F);
      float rotation = lifeSec * 120.0F * this.speed.get() * this.spin.get() + (float)Math.sin(progress * Math.PI * 2.0) * 30.0F * this.spin.get();
      float boost = class_3532.method_15363(alpha * (1.0F + pulse * 0.12F) * 1.25F, 0.0F, 1.0F);
      int base = this.themeColor();
      int second = this.themeSecondaryColor();
      int a = (int)(255.0F * boost);
      int d = (int)(255.0F * class_3532.method_15363(boost * 0.9F, 0.0F, 1.0F));
      int colorA = ColorUtils.setAlphaColor(base, a);
      int colorB = ColorUtils.setAlphaColor(second, a);
      int darkA = ColorUtils.setAlphaColor(ColorUtils.darken(base, 0.65F), d);
      int darkB = ColorUtils.setAlphaColor(ColorUtils.darken(second, 0.65F), d);
      matrices.method_22903();
      matrices.method_46416(cx, cy, 0.0F);
      matrices.method_22907(class_7833.field_40718.rotationDegrees(rotation));
      Matrix4f matrix = matrices.method_23760().method_23761();
      float half = scale * 0.5F;
      float thickHalf = scale * 1.08F * 0.5F;
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      this.quad(buffer, matrix, -half, -half, half, half, colorA, colorB);
      this.quad(buffer, matrix, -thickHalf, -thickHalf, thickHalf, thickHalf, darkA, darkB);
      class_286.method_43433(buffer.method_60800());
      matrices.method_22909();
   }

   private void quad(class_287 buffer, Matrix4f matrix, float x1, float y1, float x2, float y2, int colorA, int colorB) {
      int aR = colorA >> 16 & 0xFF;
      int aG = colorA >> 8 & 0xFF;
      int aB = colorA & 0xFF;
      int aA = colorA >> 24 & 0xFF;
      int bR = colorB >> 16 & 0xFF;
      int bG = colorB >> 8 & 0xFF;
      int bB = colorB & 0xFF;
      int bA = colorB >> 24 & 0xFF;
      buffer.method_22918(matrix, x1, y1, 0.0F).method_22913(0.0F, 1.0F).method_1336(aR, aG, aB, aA);
      buffer.method_22918(matrix, x1, y2, 0.0F).method_22913(0.0F, 0.0F).method_1336(bR, bG, bB, bA);
      buffer.method_22918(matrix, x2, y2, 0.0F).method_22913(1.0F, 0.0F).method_1336(bR, bG, bB, bA);
      buffer.method_22918(matrix, x2, y1, 0.0F).method_22913(1.0F, 1.0F).method_1336(aR, aG, aB, aA);
   }

   private int themeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private int themeSecondaryColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor(180);
   }

   private boolean isLeftDown() {
      return this.isLeftDownGlfw() | mc.field_1690.field_1886.method_1434();
   }

   private record Circle(long startMs) {
   }
}
