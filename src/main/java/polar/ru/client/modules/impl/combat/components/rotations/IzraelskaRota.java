package polar.ru.client.modules.impl.combat.components.rotations;

import net.minecraft.class_1309;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;

public class IzraelskaRota extends RotationsSystem implements QClient {
   private static final float MAX_YAW_SPEED = 42.0F;
   private static final float MAX_PITCH_SPEED = 30.0F;
   private static final int RAMP_TICKS = 3;
   private static final float RAMP_YAW_SPEED = 15.0F;
   private static final float RAMP_PITCH_SPEED = 10.5F;
   private static final float FINISH_YAW_CONE = 1.5F;
   private static final float FINISH_PITCH_CONE = 1.0F;
   private static final float MICRO_JITTER = 0.1F;
   private final Aura aura;
   private class_1309 trackedTarget;
   private int rampTicks;
   private boolean errorReported;

   public IzraelskaRota(Aura aura) {
      this.aura = aura;
   }

   public void reset() {
      this.trackedTarget = null;
      this.rampTicks = 0;
      if (mc.field_1724 != null) {
         this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
      } else {
         this.rotate = class_241.field_1340;
      }
   }

   public void onAttack() {
      if (this.rampTicks > 0 && this.trackedTarget != null) {
         this.rampTicks++;
      }
   }

   @Override
   public void updateRotations(class_1309 target) {
      try {
         this.updateRotationsInner(target);
      } catch (Throwable var3) {
         this.rotate = mc.field_1724 != null ? new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455()) : class_241.field_1340;
         if (!this.errorReported) {
            this.errorReported = true;
            System.err.println("[IzraelskaRota] rotation update failed once: " + var3);
         }
      }
   }

   private void updateRotationsInner(class_1309 target) {
      if (mc.field_1724 != null && target != null) {
         if (target != this.trackedTarget) {
            this.trackedTarget = target;
            this.rampTicks = 0;
         }

         if (this.rampTicks <= 3) {
            this.rampTicks++;
         }

         class_243 aimPoint = this.getPredictedPoint(target, target.method_5829().method_1005());
         class_241 angle = RotationUtils.getRotations(aimPoint);
         if (isFinite(angle.field_1343) && isFinite(angle.field_1342)) {
            float targetYaw = angle.field_1343 + (float)(Math.random() - 0.5) * 0.2F;
            float targetPitch = angle.field_1342 + (float)(Math.random() - 0.5) * 0.2F;
            targetPitch = class_3532.method_15363(targetPitch, -90.0F, 90.0F);
            float yawDelta = class_3532.method_15393(targetYaw - mc.field_1724.method_36454());
            float pitchDelta = targetPitch - mc.field_1724.method_36455();
            if (isFinite(yawDelta) && isFinite(pitchDelta)) {
               boolean finishing = Math.abs(yawDelta) <= 1.5F && Math.abs(pitchDelta) <= 1.0F;
               float yawCap;
               float pitchCap;
               if (finishing) {
                  yawCap = 360.0F;
                  pitchCap = 360.0F;
               } else if (this.rampTicks <= 3) {
                  float rampScale = 0.35F + 0.2167F * this.rampTicks;
                  yawCap = 15.0F * rampScale;
                  pitchCap = 10.5F * rampScale;
               } else {
                  yawCap = 42.0F;
                  pitchCap = 30.0F;
               }

               float yawSpeed = Math.max(0.05F, Math.min(Math.abs(yawDelta), yawCap));
               float pitchSpeed = Math.max(0.05F, Math.min(Math.abs(pitchDelta), pitchCap));
               if (isFinite(yawSpeed) && isFinite(pitchSpeed)) {
                  this.rotate = new class_241(targetYaw, targetPitch);
                  RotationStorage.update(new Rotation(targetYaw, targetPitch), yawSpeed, pitchSpeed, 360.0F, 360.0F, 1, 1, Aura.visualRotation());
               } else {
                  this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
               }
            } else {
               this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
            }
         } else {
            this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
         }
      } else {
         this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
         RotationStorage.instance.stopRotation();
      }
   }

   private static boolean isFinite(float value) {
      return !Float.isNaN(value) && !Float.isInfinite(value);
   }
}
