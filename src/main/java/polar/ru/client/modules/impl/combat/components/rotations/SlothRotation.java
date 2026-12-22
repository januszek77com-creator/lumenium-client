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
import polar.ru.client.modules.impl.combat.components.gcd.GCDUtil;
import polar.ru.client.modules.impl.combat.components.interpolation.BestPoint;

public class SlothRotation extends RotationsSystem implements QClient {
   private final Aura aura;
   private class_1309 trackedTarget;
   private float lastYaw;
   private float lastPitch;
   private float speedAcceleration;
   private boolean back;
   private boolean initialized;
   private float jitterOffset;
   private int tickCounter;

   public SlothRotation(Aura aura) {
      this.aura = aura;
   }

   public void reset() {
      this.trackedTarget = null;
      this.speedAcceleration = 0.0F;
      this.back = false;
      this.jitterOffset = 0.0F;
      this.tickCounter = 0;
      this.initialized = mc.field_1724 != null;
      if (mc.field_1724 != null) {
         this.lastYaw = mc.field_1724.method_36454();
         this.lastPitch = mc.field_1724.method_36455();
      } else {
         this.lastYaw = 0.0F;
         this.lastPitch = 0.0F;
      }
   }

   public void onAttack() {
   }

   @Override
   public void updateRotations(class_1309 target) {
      if (mc.field_1724 != null && target != null) {
         if (mc.field_1724.method_6039()) {
            this.rotate = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
            this.lastYaw = this.rotate.field_1343;
            this.lastPitch = this.rotate.field_1342;
         } else {
            if (!this.initialized) {
               this.lastYaw = mc.field_1724.method_36454();
               this.lastPitch = mc.field_1724.method_36455();
               this.initialized = true;
            }

            if (this.trackedTarget != target) {
               this.trackedTarget = target;
               this.speedAcceleration = 0.0F;
               this.back = false;
               this.tickCounter = 0;
            }

            this.tickCounter++;
            this.jitterOffset = (float)((Math.sin(this.tickCounter * 0.12) * 0.56 + (Math.random() * 0.08 - 0.22)) * 0.95F);
            class_243 point = BestPoint.getMultipoint(target, 128.0);
            if (point == null) {
               point = target.method_5829().method_1005();
            }

            if (this.shouldUseElytraPredict(target)) {
               point = this.getPredictedPoint(target, point);
            }

            class_241 angle = RotationUtils.getRotations(point);
            float targetYaw = angle.field_1343;
            float targetPitch = angle.field_1342;
            float yawDiff = Math.abs(class_3532.method_15393(targetYaw - this.lastYaw));
            boolean readyToAttack = mc.field_1724.method_7261(1.0F) > 0.85F && this.aura.getWhiteRiseTicksToAttack() <= 1;
            if (!this.back) {
               float gain = 0.045F;
               if (yawDiff > 60.0F) {
                  gain += 0.028800001F;
               } else if (yawDiff > 50.0F) {
                  gain += 0.079799995F;
               } else {
                  gain += 0.027200002F;
               }

               if (readyToAttack) {
                  gain += 0.0121428585F;
               }

               this.speedAcceleration = this.speedAcceleration + gain * (0.4F + this.jitterOffset);
               if (this.speedAcceleration >= 0.45F) {
                  this.back = true;
               }
            } else {
               float loss = readyToAttack ? 0.08F : 0.04F;
               this.speedAcceleration = this.speedAcceleration - loss * (1.1F + this.jitterOffset);
               if (this.speedAcceleration <= -0.03) {
                  this.back = false;
               }
            }

            float smooth = class_3532.method_15363(this.speedAcceleration, 0.0F, mc.field_1724.method_6128() ? 7.3F : 6.7F);
            if (readyToAttack) {
               smooth = Math.min(smooth + 0.1F, mc.field_1724.method_6128() ? 7.0F : 6.0F);
            }

            smooth += this.jitterOffset * 0.9F;
            if (this.tickCounter % 6 == 0) {
               smooth++;
            }

            float deltaYaw = class_3532.method_15393(targetYaw - this.lastYaw);
            float deltaPitch = targetPitch - this.lastPitch;
            float yawLimit = mc.field_1724.method_6128() ? 120.0F : (readyToAttack ? 7.7F : 7.9F);
            float pitchLimit = mc.field_1724.method_6128() ? 140.0F : (readyToAttack ? 3.5F : 3.8F);
            deltaYaw = class_3532.method_15363(deltaYaw, -yawLimit, yawLimit);
            deltaPitch = class_3532.method_15363(deltaPitch, -pitchLimit, pitchLimit);
            float pitchSpeed = smooth * 0.09F;
            float yawSpeed = smooth * (0.73F + this.jitterOffset * 1.5F);
            float newYaw = this.lastYaw + deltaYaw * yawSpeed;
            float newPitch = this.lastPitch + deltaPitch * pitchSpeed;
            float gcd = GCDUtil.getGCDValue();
            if (gcd > 0.0F) {
               newYaw = this.lastYaw + Math.round((newYaw - this.lastYaw) / gcd) * gcd;
               newPitch = this.lastPitch + Math.round((newPitch - this.lastPitch) / gcd) * gcd;
            }

            newPitch = class_3532.method_15363(newPitch, -89.0F, 89.0F);
            Rotation finalRot = new Rotation(newYaw, newPitch);
            if (mc.field_1724.method_6128() && target.method_6128()) {
               float var27 = 160.0F;
            } else {
               float var19 = 200.0F;
            }

            RotationStorage.update(finalRot, 116.0F, 116.0F, 46.0F, 46.0F, 0, 1, Aura.visualRotation());
            this.rotate = new class_241(finalRot.getYaw(), finalRot.getPitch());
            this.lastYaw = finalRot.getYaw();
            this.lastPitch = finalRot.getPitch();
         }
      }
   }
}
