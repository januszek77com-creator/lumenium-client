package polar.ru.client.modules.impl.hud;

import net.minecraft.class_1041;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.client.modules.impl.render.AspectRatio;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.mixin.GameRendererFovInvoker;

public final class TargetTracker {
   public static final String MODE_LEFT = "Left";
   public static final String MODE_RIGHT = "Right";
   public static final String MODE_ON = "On";
   private static final float SIDE_GAP = 6.0F;
   private static final float HEAD_GAP = 4.0F;
   private static final float SCREEN_MARGIN = 2.0F;
   private final BooleanSetting track = new BooleanSetting("Track The Opponent", false);
   private final ModeSetting side = new ModeSetting("Track Position", "On", "Left", "Right", "On").visible(this.track::isState);
   private float x;
   private float y;
   private boolean valid;

   public Setting[] settings() {
      return new Setting[]{this.track, this.side};
   }

   public boolean isTracking() {
      return this.track.isState();
   }

   public boolean isValid() {
      return this.valid;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public void update(class_1309 target, float tickDelta, float cardW, float cardH) {
      this.valid = false;
      class_310 mc = class_310.method_1551();
      if (mc.field_1773 != null && mc.method_22683() != null && target != null) {
         class_4184 camera = mc.field_1773.method_19418();
         float fov = ((GameRendererFovInvoker)mc.field_1773).polar$getFov(camera, tickDelta, true);
         if (!(fov <= 0.0F) && !(fov >= 180.0F)) {
            class_243 pos = MathUtils.interpolate(target, tickDelta);
            String mode = this.side.getCurrent();
            if ("On".equals(mode)) {
               double[] p = project(mc, camera, fov, pos.field_1352, pos.field_1351 + target.method_5751() + 0.2, pos.field_1350);
               if (p != null) {
                  this.x = (float)(p[0] - cardW / 2.0F);
                  this.y = (float)(p[1] - cardH - 4.0);
                  this.valid = true;
               }
            } else {
               class_238 box = target.method_5829();
               double ox = pos.field_1352 - target.method_23317();
               double oy = pos.field_1351 - target.method_23318();
               double oz = pos.field_1350 - target.method_23321();
               double minSx = Double.MAX_VALUE;
               double maxSx = -Double.MAX_VALUE;
               double minSy = Double.MAX_VALUE;
               double maxSy = -Double.MAX_VALUE;
               int hits = 0;

               for (int i = 0; i < 8; i++) {
                  double cx = ((i & 1) == 0 ? box.field_1323 : box.field_1320) + ox;
                  double cy = ((i & 2) == 0 ? box.field_1322 : box.field_1325) + oy;
                  double cz = ((i & 4) == 0 ? box.field_1321 : box.field_1324) + oz;
                  double[] p = project(mc, camera, fov, cx, cy, cz);
                  if (p != null) {
                     hits++;
                     minSx = Math.min(minSx, p[0]);
                     maxSx = Math.max(maxSx, p[0]);
                     minSy = Math.min(minSy, p[1]);
                     maxSy = Math.max(maxSy, p[1]);
                  }
               }

               if (hits != 0) {
                  float px;
                  if ("Left".equals(mode)) {
                     px = (float)minSx - cardW - 6.0F;
                  } else {
                     px = (float)maxSx + 6.0F;
                  }

                  float py = (float)((minSy + maxSy) / 2.0 - cardH / 2.0F);
                  class_1041 window = mc.method_22683();
                  float maxX = window.method_4486() - cardW - 2.0F;
                  float maxY = window.method_4502() - cardH - 2.0F;
                  this.x = Math.max(2.0F, Math.min(px, Math.max(2.0F, maxX)));
                  this.y = Math.max(2.0F, Math.min(py, Math.max(2.0F, maxY)));
                  this.valid = true;
               }
            }
         }
      }
   }

   private static double[] project(class_310 mc, class_4184 camera, float fov, double wx, double wy, double wz) {
      class_243 camPos = camera.method_19326();
      double dx = wx - camPos.field_1352;
      double dy = wy - camPos.field_1351;
      double dz = wz - camPos.field_1350;
      double yawRad = Math.toRadians(camera.method_19330());
      double pitchRad = Math.toRadians(camera.method_19329());
      double cosP = Math.cos(pitchRad);
      double sinP = Math.sin(pitchRad);
      double cosY = Math.cos(yawRad);
      double sinY = Math.sin(yawRad);
      double depth = -sinY * cosP * dx - sinP * dy + cosY * cosP * dz;
      if (depth <= 0.1) {
         return null;
      }

      double right = -cosY * dx - sinY * dz;
      double up = -sinY * sinP * dx + cosP * dy + cosY * sinP * dz;
      class_1041 window = mc.method_22683();
      double sw = window.method_4486();
      double sh = window.method_4502();
      double tanHalf = Math.tan(Math.toRadians(fov) / 2.0);
      double xScale = 1.0;
      double yScale = 1.0;
      double targetRatio = AspectRatio.getTargetRatio();
      if (targetRatio > 0.0 && window.method_4506() > 0) {
         double natural = (double)window.method_4489() / window.method_4506();
         if (natural > 0.001 && Math.abs(natural - targetRatio) > 0.001) {
            if (natural > targetRatio) {
               xScale = targetRatio / natural;
            } else {
               yScale = natural / targetRatio;
            }
         }
      }

      double sx = sw / 2.0 + xScale * right / depth * (sh / 2.0) / tanHalf;
      double sy = sh / 2.0 - yScale * up / depth * (sh / 2.0) / tanHalf;
      return new double[]{sx, sy};
   }
}
