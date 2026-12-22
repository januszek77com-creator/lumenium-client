package polar.ru.client.modules.impl.combat.components.rotations;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.FreeLookStorage;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.MultipointUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;
import polar.ru.client.modules.impl.combat.components.gcd.GCDUtil;
import polar.ru.client.modules.impl.combat.components.interpolation.BestPoint;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public class SpookyTimeRotation extends RotationsSystem implements QClient {
   private final ThreadLocalRandom rnd = ThreadLocalRandom.current();
   private class_243 stableAim;
   private class_243 multipointTarget;
   private class_243 aimMotion = class_243.field_1353;
   private boolean initialized;
   private float jerkYaw;
   private float jerkPitch;
   private int jerkCd;
   private float jerkTargetYaw;
   private float jerkTargetPitch;
   private int jerkTicks;
   private int multipointSwitchTicks;
   private float multipointPhase;
   private float aimOffYaw;
   private float aimOffPitch;
   private int tick;
   private int aimRefreshTicks;
   private float lastTargetYaw;
   private float lastTargetPitch;
   private float pitchDamp;
   private int postHitTicks;
   private float shakeAmplitude;
   private int shakeTicks;
   private float attackFlickYaw;
   private int attackFlickTicks;
   private int secondStrikeTicks;
   private float lastYawPos = 0.0F;
   private float lastPitchPos = 0.0F;
   private boolean hasLastRotation;
   private static final float MAX_YAW_SPEED = 45.0F;
   private static final float MAX_PITCH_SPEED = 20.0F;

   public void reset() {
      this.stableAim = null;
      this.multipointTarget = null;
      this.aimMotion = class_243.field_1353;
      this.jerkYaw = 0.0F;
      this.jerkPitch = 0.0F;
      this.jerkCd = 0;
      this.jerkTargetYaw = 0.0F;
      this.jerkTargetPitch = 0.0F;
      this.jerkTicks = 0;
      this.multipointSwitchTicks = 0;
      this.multipointPhase = 0.0F;
      this.aimOffYaw = 0.0F;
      this.aimOffPitch = 0.0F;
      this.tick = 0;
      this.aimRefreshTicks = 0;
      this.initialized = false;
      this.lastTargetYaw = 0.0F;
      this.lastTargetPitch = 0.0F;
      this.pitchDamp = 0.28F;
      this.postHitTicks = 0;
      this.shakeAmplitude = 0.0F;
      this.shakeTicks = 0;
      this.attackFlickYaw = 0.0F;
      this.attackFlickTicks = 0;
      this.secondStrikeTicks = 0;
      this.hasLastRotation = false;
   }

   public void preserveLastCameraRotation() {
      if (this.hasLastRotation && mc.field_1724 != null) {
         mc.field_1724.method_36456(this.lastYawPos);
         mc.field_1724.method_36457(this.lastPitchPos);
         FreeLookStorage.setFreeYaw(this.lastYawPos);
         FreeLookStorage.setFreePitch(this.lastPitchPos);
      }
   }

   private void rememberCurrentRotation() {
      this.lastYawPos = mc.field_1724.method_36454();
      this.lastPitchPos = mc.field_1724.method_36455();
      this.hasLastRotation = true;
   }

   public void onAttack() {
      this.jerkCd = 0;
      this.jerkYaw = 0.0F;
      this.jerkPitch = 0.0F;
      this.jerkTicks = 2 + this.rnd.nextInt(2);
      this.jerkTargetYaw = (this.rnd.nextFloat() - 0.5F) * 1.45F;
      this.jerkTargetPitch = (this.rnd.nextFloat() - 0.5F) * 0.65F;
      this.aimOffYaw *= 0.32F;
      this.aimOffPitch *= 0.32F;
      this.postHitTicks = 8 + this.rnd.nextInt(5);
      this.shakeAmplitude = 0.15F + this.rnd.nextFloat() * 0.2F;
      this.shakeTicks = 3 + this.rnd.nextInt(3);
      int followUp = this.rnd.nextInt(3);
      if (followUp == 2) {
         this.secondStrikeTicks = 1;
      } else {
         this.attackFlickYaw = (followUp == 0 ? -1.0F : 1.0F) * this.rnd.nextFloat(22.0F, 34.0F);
         this.attackFlickTicks = 2;
      }
   }

   public boolean consumeSecondStrike() {
      return this.secondStrikeTicks <= 0 ? false : --this.secondStrikeTicks <= 0;
   }

   @Override
   public void updateRotations(class_1309 target) {
      if (mc.field_1724 != null && target != null) {
         class_243 eyePos = mc.field_1724.method_5836(1.0F);
         if (target.method_5829().method_1006(eyePos)) {
            Aura.adjYaw = 0.0F;
            Aura.adjPitch = 0.0F;
            RotationStorage.update(
               new Rotation(mc.field_1724.method_36454(), mc.field_1724.method_36455()), 360.0F, 360.0F, 40.0F, 35.0F, 1, 1, Aura.visualRotation()
            );
            this.rememberCurrentRotation();
         } else {
            this.tick++;
            class_243 lookVec = mc.field_1724.method_5828(1.0F);
            class_243 reachVec = eyePos.method_1019(lookVec.method_1021(999.0));
            class_238 box = this.getPredictedBox(target);
            Optional hit = box.method_992(eyePos, reachVec);
            boolean inside = box.method_1006(eyePos);
            if (!hit.isPresent() && !inside) {
               Aura.adjYaw = class_3532.method_15363(Aura.adjYaw + this.rnd.nextFloat(9.0E-5F, 0.009F), 0.0F, 1.0F);
               Aura.adjPitch = class_3532.method_15363(Aura.adjPitch + this.rnd.nextFloat(9.0E-4F, 0.009F), 0.0F, 1.0F);
            } else {
               Aura.adjYaw = class_3532.method_15363(Aura.adjYaw - this.rnd.nextFloat(0.005F, 0.02F), 0.0F, 1.0F);
               Aura.adjPitch = class_3532.method_15363(Aura.adjPitch - this.rnd.nextFloat(0.005F, 0.02F), 0.0F, 1.0F);
            }

            if (this.postHitTicks > 0) {
               this.postHitTicks--;
               Aura.adjYaw *= 0.82F;
               Aura.adjPitch *= 0.82F;
            }

            if (this.shakeTicks > 0) {
               this.shakeTicks--;
            }

            double dist = eyePos.method_1022(target.method_19538());
            boolean close = dist < 2.8;
            this.updateMultipoint(target, box, dist, close);
            this.updateAimOffset();
            this.updateJerk(target);
            class_241 angle = RotationUtils.getRotations(this.stableAim);
            float jitterYaw = (float)(Math.sin(this.tick * 1.7) * 0.04 + Math.cos(this.tick * 2.3) * 0.03);
            float jitterPitch = (float)(Math.sin(this.tick * 1.9 + 1.0) * 0.03 + Math.cos(this.tick * 2.7 + 2.0) * 0.02);
            float rawTargetYaw = angle.field_1343 + this.aimOffYaw + jitterYaw;
            float rawTargetPitch = class_3532.method_15363(angle.field_1342 + this.aimOffPitch + jitterPitch, -89.0F, 89.0F);
            if (!this.initialized) {
               this.lastTargetYaw = rawTargetYaw;
               this.lastTargetPitch = rawTargetPitch;
               this.initialized = true;
            }

            Aura.otvodkaYaw = (this.lastTargetYaw - rawTargetYaw) * 0.3F;
            Aura.otvodkaPitch = (this.lastTargetPitch - rawTargetPitch) * 0.25F;
            this.lastTargetYaw = rawTargetYaw;
            this.lastTargetPitch = rawTargetPitch;
            float currentYaw = mc.field_1724.method_36454();
            float currentPitch = mc.field_1724.method_36455();
            float diffYaw = class_3532.method_15393(rawTargetYaw - currentYaw);
            float diffPitch = rawTargetPitch - currentPitch;
            diffYaw = class_3532.method_15363(diffYaw, -45.0F, 45.0F);
            diffPitch = class_3532.method_15363(diffPitch, -20.0F, 20.0F);
            if (this.postHitTicks > 0) {
               diffYaw *= 0.7F;
               diffPitch *= 0.7F;
            }

            this.pitchDamp = class_3532.method_16439(0.14F, this.pitchDamp, 0.22F + this.rnd.nextFloat() * 0.06F);
            float shakeYaw = this.shakeTicks > 0 ? (this.rnd.nextFloat() - 0.5F) * this.shakeAmplitude : 0.0F;
            float shakePitch = this.shakeTicks > 0 ? (this.rnd.nextFloat() - 0.5F) * this.shakeAmplitude : 0.0F;
            float acquireFactor = class_3532.method_15363(Math.abs(diffYaw) / 80.0F, 0.38F, 1.0F);
            float newYaw = currentYaw + diffYaw * Aura.adjYaw * acquireFactor + this.jerkYaw + Aura.otvodkaYaw + shakeYaw;
            float newPitch = currentPitch
               + diffPitch * Aura.adjPitch * this.pitchDamp * acquireFactor
               + this.jerkPitch * 0.55F
               + Aura.otvodkaPitch
               + shakePitch;
            if (this.attackFlickTicks > 0) {
               newYaw += this.attackFlickYaw;
            }

            float gcd = GCDUtil.getGCDValue();
            if (gcd > 0.0F) {
               newYaw = currentYaw + Math.round((newYaw - currentYaw) / gcd) * gcd;
               newPitch = currentPitch + Math.round((newPitch - currentPitch) / gcd) * gcd;
            }

            newPitch = class_3532.method_15363(newPitch, -89.0F, 89.0F);
            RotationStorage.update(new Rotation(newYaw, newPitch), 360.0F, 360.0F, 40.0F, 35.0F, 1, 1, Aura.visualRotation());
            if (this.attackFlickTicks > 0) {
               this.attackFlickTicks--;
               this.attackFlickYaw *= 0.34F;
            }

            this.rememberCurrentRotation();
         }
      }
   }

   private void updateAimOffset() {
      if (this.tick % (3 + this.rnd.nextInt(2)) != 0) {
         this.aimOffYaw *= 0.85F;
         this.aimOffPitch *= 0.87F;
      } else {
         float spread = this.rnd.nextFloat(0.12F, 0.28F);
         this.aimOffYaw = this.aimOffYaw + (this.rnd.nextFloat() - 0.5F) * spread;
         this.aimOffPitch = this.aimOffPitch + (this.rnd.nextFloat() - 0.5F) * spread * 0.4F;
         this.aimOffYaw = class_3532.method_15363(this.aimOffYaw, -0.3F, 0.3F);
         this.aimOffPitch = class_3532.method_15363(this.aimOffPitch, -0.15F, 0.15F);
      }
   }

   private void updateMultipoint(class_1309 target, class_238 box, double distance, boolean close) {
      if (this.multipointSwitchTicks-- <= 0 || this.multipointTarget == null) {
         class_243 candidate = BestPoint.getMultipoint(target, distance + 1.6);
         if (candidate == null) {
            candidate = BestPoint.getPoint(target);
         }

         if (candidate == null) {
            candidate = MultipointUtils.getClosestPoint(target);
         }

         if (candidate == null) {
            candidate = box.method_1005();
         }

         if (close) {
            candidate = candidate.method_35590(box.method_1005(), 0.32);
         }

         this.multipointTarget = this.shouldUseElytraPredict(target) ? this.getPredictedPoint(target, candidate) : candidate;
         this.multipointSwitchTicks = close ? 3 + this.rnd.nextInt(3) : 2 + this.rnd.nextInt(4);
      }

      if (this.stableAim == null) {
         this.stableAim = this.multipointTarget;
         this.aimMotion = class_243.field_1353;
      } else {
         class_243 displacement = this.multipointTarget.method_1020(this.stableAim);
         double stiffness = close ? 0.16 : 0.24;
         this.aimMotion = this.aimMotion.method_1021(close ? 0.58 : 0.64).method_1019(displacement.method_1021(stiffness));
         double maxStep = close ? 0.085 : 0.16;
         if (this.aimMotion.method_1033() > maxStep) {
            this.aimMotion = this.aimMotion.method_1029().method_1021(maxStep);
         }

         this.multipointPhase = this.multipointPhase + this.rnd.nextFloat(0.18F, 0.31F);
         double wobble = close ? 0.006 : 0.012;
         class_243 next = this.stableAim
            .method_1019(this.aimMotion)
            .method_1031(
               Math.sin(this.multipointPhase) * wobble, Math.cos(this.multipointPhase * 1.37F) * wobble * 0.65, Math.sin(this.multipointPhase * 0.71F) * wobble
            );
         this.stableAim = this.clampToBox(next, box);
      }
   }

   private class_243 clampToBox(class_243 point, class_238 box) {
      double margin = 0.015;
      return new class_243(
         class_3532.method_15350(point.field_1352, box.field_1323 + margin, box.field_1320 - margin),
         class_3532.method_15350(point.field_1351, box.field_1322 + margin, box.field_1325 - margin),
         class_3532.method_15350(point.field_1350, box.field_1321 + margin, box.field_1324 - margin)
      );
   }

   private void updateJerk(class_1309 target) {
      if (this.jerkTicks > 0) {
         this.jerkTicks--;
         this.jerkYaw = this.jerkYaw + (this.jerkTargetYaw - this.jerkYaw) * 0.72F;
         this.jerkPitch = this.jerkPitch + (this.jerkTargetPitch - this.jerkPitch) * 0.68F;
      } else if (this.jerkCd > 0) {
         this.jerkCd--;
         this.jerkYaw *= 0.72F;
         this.jerkPitch *= 0.75F;
      } else {
         float yawDiff = Math.abs(class_3532.method_15393(RotationUtils.getRotations(this.stableAim).field_1343 - mc.field_1724.method_36454()));
         float pitchDiff = Math.abs(RotationUtils.getRotations(this.stableAim).field_1342 - mc.field_1724.method_36455());
         double dist = mc.field_1724.method_33571().method_1022(target.method_19538());
         float mul = dist < 2.8 ? 0.7F : 1.1F;
         if (yawDiff > 30.0F && this.rnd.nextFloat() > 0.35F) {
            float direction = Math.signum(class_3532.method_15393(RotationUtils.getRotations(this.stableAim).field_1343 - mc.field_1724.method_36454()));
            this.jerkTargetYaw = direction * this.rnd.nextFloat(1.1F, 2.8F) * mul;
            this.jerkTargetPitch = (this.rnd.nextFloat() - 0.5F) * 0.9F * mul;
            this.jerkTicks = 2 + this.rnd.nextInt(2);
            this.jerkCd = 5 + this.rnd.nextInt(4);
         } else if (yawDiff > 6.0F && this.rnd.nextFloat() > 0.45F) {
            float gcd = GCDUtil.getGCDValue();
            float amp = (gcd > 0.0F ? gcd * this.rnd.nextFloat(1.5F, 2.8F) : 1.3F) * mul;
            float sign = Math.signum(
               class_3532.method_15393(RotationUtils.getRotations(target.method_5829().method_1005()).field_1343 - mc.field_1724.method_36454())
            );
            if (sign == 0.0F) {
               sign = this.rnd.nextBoolean() ? 1.0F : -1.0F;
            }

            this.jerkTargetYaw = sign * amp;
            this.jerkTargetPitch = (this.rnd.nextFloat() - 0.5F) * amp * 0.32F;
            this.jerkTicks = 1 + this.rnd.nextInt(2);
            this.jerkCd = 3 + this.rnd.nextInt(3);
         }

         if (pitchDiff > 6.0F && this.rnd.nextFloat() > 0.6F) {
            this.jerkPitch = (this.rnd.nextFloat() - 0.5F) * 1.4F * mul;
            this.jerkCd = Math.max(this.jerkCd, 5 + this.rnd.nextInt(3));
         }
      }
   }
}
