package polar.ru.client.modules.impl.render;

import java.util.Random;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class CursorTrails extends Module {
   public static CursorTrails INSTANCE = new CursorTrails();
   private static final int MAX_PARTICLES = 72;
   private final ModeSetting shape = new ModeSetting("Shape", "Circle", "Circle", "Square");
   private final FloatSetting amount = new FloatSetting("Amount", 3.0F, 1.0F, 10.0F, 1.0F);
   private final FloatSetting size = new FloatSetting("Size", 3.0F, 1.0F, 8.0F, 0.5F);
   private final FloatSetting fadeTime = new FloatSetting("Fade Time", 600.0F, 200.0F, 2000.0F, 50.0F);
   private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
   private final FloatSetting rainbowSpeed = new FloatSetting("Rainbow Speed", 30.0F, 1.0F, 100.0F, 1.0F);
   private final float[] px = new float[72];
   private final float[] py = new float[72];
   private final float[] pvx = new float[72];
   private final float[] pvy = new float[72];
   private final float[] prad = new float[72];
   private final long[] pborn = new long[72];
   private int count = 0;
   private final Random random = new Random();
   private double spawnAccumulator = 0.0;
   private double lastCursorX = -1.0;
   private double lastCursorY = -1.0;
   private long lastRenderMs = 0L;

   public CursorTrails() {
      super("Cursor Trails", "Shows particles behind your cursor in menus", Module.ModuleCategory.RENDER);
      this.addSettings(this.shape, this.amount, this.size, this.fadeTime, this.rainbow, this.rainbowSpeed);
   }

   @Override
   public void onDisable() {
      this.count = 0;
      this.spawnAccumulator = 0.0;
      this.lastCursorX = -1.0;
      this.lastCursorY = -1.0;
      super.onDisable();
   }

   public static void onCursorMove(double windowX, double windowY) {
      CursorTrails module = INSTANCE;
      if (module != null && module.isEnable() && mc.field_1755 != null && mc.method_22683() != null) {
         module.handleCursorMove(windowX, windowY);
      }
   }

   private void handleCursorMove(double windowX, double windowY) {
      double scale = mc.method_22683().method_4495();
      if (scale <= 0.0) {
         scale = 1.0;
      }

      double x = windowX / scale;
      double y = windowY / scale;
      if (this.lastCursorX < 0.0) {
         this.lastCursorX = x;
         this.lastCursorY = y;
      } else {
         double dx = x - this.lastCursorX;
         double dy = y - this.lastCursorY;
         double dist = Math.sqrt(dx * dx + dy * dy);
         if (dist < 0.5) {
            return;
         }

         double preX = this.lastCursorX;
         double preY = this.lastCursorY;
         this.lastCursorX = x;
         this.lastCursorY = y;
         this.spawnAccumulator += dist;
         float spacing = 9.0F / Math.max(1.0F, this.amount.get());
         long now = System.currentTimeMillis();
         double travelled = 0.0;

         for (int spawned = 0; this.spawnAccumulator >= spacing && spawned < 8 && this.count < 72; spawned++) {
            this.spawnAccumulator -= spacing;
            travelled += spacing;
            double f = Math.min(1.0, travelled / dist);
            this.spawn((float)(preX + dx * f), (float)(preY + dy * f), dx, dy, now);
         }

         if (this.spawnAccumulator > 40.0) {
            this.spawnAccumulator = 0.0;
         }
      }
   }

   private void spawn(float x, float y, double moveDx, double moveDy, long now) {
      if (this.count < 72) {
         int i = this.count++;
         double dist = Math.sqrt(moveDx * moveDx + moveDy * moveDy);
         double ndx = dist > 0.001 ? moveDx / dist : 0.0;
         double ndy = dist > 0.001 ? moveDy / dist : 0.0;
         this.px[i] = x + (this.random.nextFloat() - 0.5F) * 2.0F;
         this.py[i] = y + (this.random.nextFloat() - 0.5F) * 2.0F;
         this.pvx[i] = (float)(-ndx * 0.022 + (this.random.nextFloat() - 0.5) * 0.024);
         this.pvy[i] = (float)(-ndy * 0.022 + (this.random.nextFloat() - 0.5) * 0.024 - 0.006);
         this.prad[i] = this.size.get() * (0.7F + this.random.nextFloat() * 0.6F);
         this.pborn[i] = now;
      }
   }

   public static void renderScreenParticles(class_332 context) {
      CursorTrails module = INSTANCE;
      if (module != null && module.isEnable() && mc.field_1755 != null) {
         module.renderParticles(context);
      }
   }

   private void renderParticles(class_332 context) {
      long now = System.currentTimeMillis();
      long dtMs = this.lastRenderMs == 0L ? 16L : Math.max(1L, Math.min(64L, now - this.lastRenderMs));
      this.lastRenderMs = now;
      float dt = (float)dtMs;
      float life = Math.max(50.0F, this.fadeTime.get());
      float damp = Math.max(0.0F, 1.0F - 0.0016F * dt);
      float gravity = 4.5E-4F * dt;
      boolean rainbowOn = this.rainbow.isState();
      int rbSpeed = (int)(this.rainbowSpeed.get() * 30.0F);
      boolean square = this.shape.is("Square");
      class_4587 matrices = context.method_51448();
      int theme = this.themeColor();
      int i = 0;

      while (i < this.count) {
         long ageMs = now - this.pborn[i];
         if (ageMs >= (long)life) {
            int last = --this.count;
            this.px[i] = this.px[last];
            this.py[i] = this.py[last];
            this.pvx[i] = this.pvx[last];
            this.pvy[i] = this.pvy[last];
            this.prad[i] = this.prad[last];
            this.pborn[i] = this.pborn[last];
         } else {
            this.pvy[i] = this.pvy[i] + gravity;
            this.pvx[i] = this.pvx[i] * damp;
            this.pvy[i] = this.pvy[i] * damp;
            this.px[i] = this.px[i] + this.pvx[i] * dt;
            this.py[i] = this.py[i] + this.pvy[i] * dt;
            float lifeF = 1.0F - (float)ageMs / life;
            int alpha = (int)(230.0F * lifeF * lifeF);
            if (alpha > 3) {
               float radius = this.prad[i] * (0.35F + 0.65F * lifeF);
               int color = rainbowOn ? ColorUtils.rainbow(rbSpeed, i, 0.72F, 0.88F, alpha / 255.0F) : ColorUtils.applyAlpha(theme, alpha);
               if (square) {
                  float side = radius * 2.0F;
                  RenderUtils.drawRoundedRect(matrices, this.px[i] - radius, this.py[i] - radius, side, side, radius * 0.55F, color);
               } else {
                  RenderUtils.drawRoundCircle(matrices, this.px[i], this.py[i], radius, color);
               }
            }

            i++;
         }
      }
   }

   private int themeColor() {
      try {
         return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
            ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
            : ColorUtils.getThemeColor();
      } catch (Throwable var2) {
         return ColorUtils.getThemeColor();
      }
   }
}
