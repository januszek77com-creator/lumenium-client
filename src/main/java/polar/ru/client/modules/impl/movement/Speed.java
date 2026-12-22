package polar.ru.client.modules.impl.movement;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1690;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.events.implement.EventUpdatePost;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class Speed extends Module {
   public static Speed INSTANCE = new Speed();
   public final ModeSetting mode = new ModeSetting("Mode", "Collision", "Collision", "GrimSpeed", "Npc");
   public final BooleanSetting onlyPlayers = new BooleanSetting("Players Only", true).visible(() -> this.mode.is("Collision"));
   public final BooleanSetting requireMoving = new BooleanSetting("Require Moving", true).visible(() -> this.mode.is("Collision"));
   public final BooleanSetting pauseInLiquids = new BooleanSetting("Pause In Liquid", false).visible(() -> this.mode.is("GrimSpeed"));
   public final BooleanSetting pauseWhileSneaking = new BooleanSetting("Pause While Sneaking", false).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting speedFactor = new FloatSetting("Speed", 8.0F, 1.0F, 15.0F, 0.1F).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting distance = new FloatSetting("Distance", 3.0F, 0.5F, 5.0F, 0.1F).visible(() -> this.mode.is("GrimSpeed"));
   public final BooleanSetting bypassDistance = new BooleanSetting("Bypass distance", false).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting bypassDistanceValue = new FloatSetting("Bypass Distance", 4.0F, 1.0F, 6.0F, 0.1F)
      .visible(() -> this.mode.is("GrimSpeed") && this.bypassDistance.isState());
   public final FloatSetting bypassAngle = new FloatSetting("Back Angle", 120.0F, 10.0F, 180.0F, 5.0F)
      .visible(() -> this.mode.is("GrimSpeed") && this.bypassDistance.isState());
   public final BooleanSetting waterDistance = new BooleanSetting("Distance In Water", false).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting waterDistanceValue = new FloatSetting("Water Distance", 2.0F, 0.5F, 6.0F, 0.1F)
      .visible(() -> this.mode.is("GrimSpeed") && this.waterDistance.isState());
   public final BooleanSetting elytraDistance = new BooleanSetting("Elytra Range", false).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting elytraDistanceValue = new FloatSetting("Elytra Distance", 5.0F, 0.5F, 10.0F, 0.1F)
      .visible(() -> this.mode.is("GrimSpeed") && this.elytraDistance.isState());
   public final BooleanSetting predictMovement = new BooleanSetting("Movement Prediction", true).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting predictionFactor = new FloatSetting("Prediction Factor", 2.0F, 1.0F, 5.0F, 0.1F)
      .visible(() -> this.mode.is("GrimSpeed") && this.predictMovement.isState());
   public final BooleanSetting smoothMovement = new BooleanSetting("Smooth Movement", true).visible(() -> this.mode.is("GrimSpeed"));
   public final BooleanSetting backtrack = new BooleanSetting("Backtrack", true).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting backtrackTicks = new FloatSetting("Lag Ticks", 3.0F, 1.0F, 10.0F, 0.5F)
      .visible(() -> this.mode.is("GrimSpeed") && this.backtrack.isState());
   public final FloatSetting backtrackDistance = new FloatSetting("Max BT Range", 6.0F, 3.0F, 15.0F, 0.5F)
      .visible(() -> this.mode.is("GrimSpeed") && this.backtrack.isState());
   public final FloatSetting movementThreshold = new FloatSetting("Movement Threshold", 0.1F, 0.01F, 0.5F, 0.01F).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting staticBoostRange = new FloatSetting("Boost Radius", 0.45F, 0.1F, 1.0F, 0.05F).visible(() -> this.mode.is("GrimSpeed"));
   public final FloatSetting staticBoostForce = new FloatSetting("Boost Strength", 0.085F, 0.01F, 0.2F, 0.005F).visible(() -> this.mode.is("GrimSpeed"));
   public final BooleanSetting disablePush = new BooleanSetting("Remove Push From Players", true).visible(() -> this.mode.is("GrimSpeed"));
   private final double baseSpeedPerCollision = 0.085;
   private final double maxSpeedPerTick = 0.38;
   private final double maxTotalHSpeed = 0.485;
   private final double searchRange = 3.2;
   private final double expandBox = 0.45;
   private final double skipChance = 0.25;
   private final double sprintAngleRange = 45.0;
   private final double walkAngleRange = 22.0;
   private final double lerpStrength = 0.35;
   private final double lerpFactor = 0.15;
   private final int maxCollisions = 3;
   private final Random random = new Random();
   private final List<class_243> positionHistory = new ArrayList<>();
   private final List<Long> timeHistory = new ArrayList<>();
   private class_1297 target;
   private class_243 lastTargetPos;
   private class_243 predictedPos;
   private class_243 backtrackPos;
   private class_243 previousTargetPos;
   private double lastMotionX;
   private double lastMotionZ;
   private double targetMovementSpeed;
   private boolean targetStatic;

   public Speed() {
      super("Speed", "Various movement speed modes", Module.ModuleCategory.MOVEMENT);
      this.addSettings(
         this.mode,
         this.onlyPlayers,
         this.requireMoving,
         this.pauseInLiquids,
         this.pauseWhileSneaking,
         this.speedFactor,
         this.distance,
         this.bypassDistance,
         this.bypassDistanceValue,
         this.bypassAngle,
         this.waterDistance,
         this.waterDistanceValue,
         this.elytraDistance,
         this.elytraDistanceValue,
         this.predictMovement,
         this.predictionFactor,
         this.smoothMovement,
         this.backtrack,
         this.backtrackTicks,
         this.backtrackDistance,
         this.movementThreshold,
         this.staticBoostRange,
         this.staticBoostForce,
         this.disablePush
      );
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.mode.is("Npc")) {
         NpcDoSpeed.tick(this);
      } else {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            if (this.mode.is("Collision")) {
               this.handleCollision();
            } else {
               this.updateTarget();
            }
         }
      }
   }

   @EventLink
   public void onUpdatePost(EventUpdatePost event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.mode.is("GrimSpeed")) {
         this.handleGrimMotion();
      }
   }

   private void handleCollision() {
      if ((!this.requireMoving.isState() || this.isMoving()) && !(this.random.nextDouble() < (mc.field_1724.method_5624() ? 0.8 : 0.3))) {
         class_238 checkBox = mc.field_1724.method_5829().method_1014(0.45);
         List<class_1297> colliding = mc.field_1687
            .method_8390(
               class_1297.class,
               checkBox,
               entity -> entity != mc.field_1724
                  && (!this.onlyPlayers.isState() || entity instanceof class_1657)
                  && (entity instanceof class_1309 || entity instanceof class_1690)
                  && checkBox.method_994(entity.method_5829())
            );
         if (!colliding.isEmpty()) {
            class_1297 nearest = this.findNearestEntity(3.2, null);
            if (nearest != null) {
               class_243 direction = nearest.method_19538().method_1020(mc.field_1724.method_19538()).method_1029();
               double angle = (this.random.nextDouble() - 0.5) * Math.toRadians(mc.field_1724.method_5624() ? 80.0 : 30.0);
               class_243 boost = this.rotateHorizontal(direction, angle).method_1021(0.05 * (0.8 + this.random.nextDouble() * 0.4));
               class_243 velocity = mc.field_1724.method_18798().method_1031(boost.field_1352, 0.0, boost.field_1350);
               double horizontal = Math.hypot(velocity.field_1352, velocity.field_1350);
               double limit = mc.field_1724.method_5624() ? 0.35 : 0.4;
               if (horizontal > limit) {
                  velocity = new class_243(velocity.field_1352 * limit / horizontal, velocity.field_1351, velocity.field_1350 * limit / horizontal);
               }

               mc.field_1724.method_18799(velocity);
            }
         }
      }
   }

   private boolean shouldPauseGrimSpeed() {
      return this.pauseInLiquids.isState() && mc.field_1724.method_52535() || this.pauseWhileSneaking.isState() && mc.field_1724.method_5715();
   }

   private void handleGrimMotion() {
      if (!this.shouldPauseGrimSpeed() && this.isMoving() && this.target != null && mc.field_1724.field_6235 <= 0) {
         if (this.targetStatic) {
            this.applyStaticBoost();
         } else {
            class_243 aim = this.backtrack.isState() && this.backtrackPos != null
               ? this.backtrackPos
               : (this.predictedPos != null ? this.predictedPos : this.target.method_19538());
            float effectiveDistance = this.getEffectiveDistance();
            if (!(mc.field_1724.method_5707(aim) > effectiveDistance * effectiveDistance)) {
               float slipperiness = mc.field_1687.method_8320(mc.field_1724.method_23314()).method_26204().method_9499();
               double speed = this.speedFactor.get() * 0.01 * (mc.field_1724.method_24828() ? slipperiness * 0.91 : 0.91);
               class_243 desired = this.horizontalDirection(mc.field_1724.method_19538(), aim).method_1021(speed);
               if (this.smoothMovement.isState()) {
                  desired = new class_243(
                     this.lastMotionX + (desired.field_1352 - this.lastMotionX) * 0.6, 0.0, this.lastMotionZ + (desired.field_1350 - this.lastMotionZ) * 0.6
                  );
               }

               this.lastMotionX = desired.field_1352;
               this.lastMotionZ = desired.field_1350;
               mc.field_1724.method_5762(desired.field_1352, 0.0, desired.field_1350);
            }
         }
      }
   }

   private void updateTarget() {
      if (!this.shouldPauseGrimSpeed()) {
         this.target = Aura.INSTANCE.getTarget();
         if (this.target == null) {
            this.clearState();
         } else {
            class_243 current = this.target.method_19538();
            if (this.previousTargetPos != null) {
               this.targetMovementSpeed = current.method_1022(this.previousTargetPos);
               this.targetStatic = this.targetMovementSpeed < this.movementThreshold.get();
            }

            this.previousTargetPos = current;
            if (this.lastTargetPos == null) {
               this.lastTargetPos = current;
               this.predictedPos = current;
            } else {
               class_243 velocity = current.method_1020(this.lastTargetPos);
               this.predictedPos = this.predictMovement.isState() && !this.targetStatic
                  ? current.method_1019(velocity.method_1021(this.predictionFactor.get()))
                  : current;
               this.lastTargetPos = current;
            }

            if (this.backtrack.isState() && !this.targetStatic) {
               this.updateBacktrack(current);
            } else {
               this.backtrackPos = null;
            }
         }
      }
   }

   private void updateBacktrack(class_243 current) {
      long now = System.currentTimeMillis();
      this.positionHistory.add(current);
      this.timeHistory.add(now);
      long maxAge = (long)(this.backtrackTicks.get() * 50.0F);

      while (!this.timeHistory.isEmpty() && now - this.timeHistory.get(0) > maxAge) {
         this.timeHistory.remove(0);
         this.positionHistory.remove(0);
      }

      this.backtrackPos = current;
      double best = mc.field_1724.method_19538().method_1022(current);

      for (class_243 position : this.positionHistory) {
         double distanceToPlayer = mc.field_1724.method_19538().method_1022(position);
         if (current.method_1022(position) <= this.backtrackDistance.get() && distanceToPlayer < best) {
            best = distanceToPlayer;
            this.backtrackPos = position;
         }
      }
   }

   private void applyStaticBoost() {
      if (mc.field_1724.method_5829().method_1014(this.staticBoostRange.get()).method_994(this.target.method_5829())) {
         class_243 direction = this.rotateHorizontal(
            this.target.method_19538().method_1020(mc.field_1724.method_19538()).method_1029(), (this.random.nextDouble() - 0.5) * 0.22
         );
         mc.field_1724.method_5762(direction.field_1352 * this.staticBoostForce.get() * 0.88, 0.0, direction.field_1350 * this.staticBoostForce.get() * 0.88);
      }
   }

   private float getEffectiveDistance() {
      if (this.waterDistance.isState() && mc.field_1724.method_5799()) {
         return this.waterDistanceValue.get();
      } else if (this.elytraDistance.isState() && mc.field_1724.method_6128()) {
         return this.elytraDistanceValue.get();
      } else if (this.bypassDistance.isState() && this.target != null) {
         class_243 toPlayer = mc.field_1724.method_19538().method_1020(this.target.method_19538()).method_1029();
         class_243 targetLook = this.target.method_5828(1.0F);
         double dot = toPlayer.method_1026(targetLook);
         return dot <= class_3532.method_15362((float)Math.toRadians(this.bypassAngle.get())) ? this.bypassDistanceValue.get() : this.distance.get();
      } else {
         return this.distance.get();
      }
   }

   private class_1297 findNearestEntity(double range, class_238 collisionBox) {
      class_1297 nearest = null;
      double bestDistance = range * range;
      class_238 searchBox = mc.field_1724.method_5829().method_1014(range);

      for (class_1297 entity : mc.field_1687
         .method_8390(
            class_1297.class,
            searchBox,
            candidate -> candidate != mc.field_1724
               && (!this.onlyPlayers.isState() || candidate instanceof class_1657)
               && (candidate instanceof class_1309 || candidate instanceof class_1690)
               && (collisionBox == null || collisionBox.method_994(candidate.method_5829()))
         )) {
         double distance = mc.field_1724.method_5858(entity);
         if (distance < bestDistance) {
            bestDistance = distance;
            nearest = entity;
         }
      }

      return nearest;
   }

   private boolean isMoving() {
      return mc.field_1724.field_3913.field_3905 != 0.0F || mc.field_1724.field_3913.field_3907 != 0.0F;
   }

   private class_243 horizontalDirection(class_243 from, class_243 to) {
      class_243 delta = new class_243(to.field_1352 - from.field_1352, 0.0, to.field_1350 - from.field_1350);
      return delta.method_1027() < 1.0E-6 ? class_243.field_1353 : delta.method_1029();
   }

   private class_243 rotateHorizontal(class_243 vector, double angle) {
      double sin = Math.sin(angle);
      double cos = Math.cos(angle);
      return this.horizontalDirection(
         class_243.field_1353, new class_243(vector.field_1352 * cos - vector.field_1350 * sin, 0.0, vector.field_1352 * sin + vector.field_1350 * cos)
      );
   }

   private void clearState() {
      this.lastTargetPos = this.predictedPos = this.backtrackPos = this.previousTargetPos = null;
      this.targetStatic = false;
      this.targetMovementSpeed = 0.0;
      this.lastMotionX = this.lastMotionZ = 0.0;
      this.positionHistory.clear();
      this.timeHistory.clear();
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.clearState();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.clearState();
   }
}
