package polar.ru.client.modules.impl.combat.components.rotations;

import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

public final class RotationFeatures {
   public static final int WINDOW = 10;
   public static final int FEATURES = 11;
   private static final float MAX_RANGE = 6.0F;
   private static final float MAX_SPEED = 1.0F;
   private static final float MAX_DELTA = 45.0F;
   private static final float MAX_HURT_TIME = 10.0F;

   private RotationFeatures() {
   }

   public static float[] extract(float headYaw, float headPitch, class_1309 target, float prevDYaw, float prevDPitch) {
      class_310 mc = class_310.method_1551();
      float[] f = new float[11];
      if (mc.field_1724 != null && target != null) {
         class_243 eye = mc.field_1724.method_33571();
         class_243 aimPoint = target.method_5829().method_1005();
         double dx = aimPoint.field_1352 - eye.field_1352;
         double dy = aimPoint.field_1351 - eye.field_1351;
         double dz = aimPoint.field_1350 - eye.field_1350;
         double xz = Math.sqrt(dx * dx + dz * dz);
         float aimYaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
         float aimPitch = class_3532.method_15363((float)(-Math.toDegrees(Math.atan2(dy, xz))), -90.0F, 90.0F);
         float yawErr = normYaw(aimYaw - headYaw);
         float pitchErr = aimPitch - headPitch;
         double dist = eye.method_1022(aimPoint);
         class_243 playerVel = mc.field_1724.method_18798();
         class_243 relVel = target.method_18798().method_1020(playerVel);
         float yawRad = (float)Math.toRadians(headYaw);
         float forwardX = -class_3532.method_15374(yawRad);
         float forwardZ = class_3532.method_15362(yawRad);
         float rightX = class_3532.method_15362(yawRad);
         float rightZ = class_3532.method_15374(yawRad);
         f[0] = clamp(yawErr / 180.0F);
         f[1] = clamp(pitchErr / 90.0F);
         f[2] = clamp((float)(dist / 6.0));
         f[3] = clamp((float)(relVel.field_1352 * forwardX + relVel.field_1350 * forwardZ) / 1.0F);
         f[4] = clamp((float)(relVel.field_1352 * rightX + relVel.field_1350 * rightZ) / 1.0F);
         f[5] = clamp((float)relVel.field_1351 / 1.0F);
         f[6] = clamp((float)(playerVel.field_1352 * forwardX + playerVel.field_1350 * forwardZ) / 1.0F);
         f[7] = clamp((float)(playerVel.field_1352 * rightX + playerVel.field_1350 * rightZ) / 1.0F);
         f[8] = clamp(prevDYaw / 45.0F);
         f[9] = clamp(prevDPitch / 45.0F);
         f[10] = class_3532.method_15363(target.field_6235 / 10.0F, 0.0F, 1.0F);
         return f;
      } else {
         return f;
      }
   }

   private static float normYaw(float yaw) {
      yaw %= 360.0F;
      if (yaw >= 180.0F) {
         yaw -= 360.0F;
      }

      if (yaw < -180.0F) {
         yaw += 360.0F;
      }

      return yaw;
   }

   private static float clamp(float value) {
      return class_3532.method_15363(value, -1.0F, 1.0F);
   }
}
