package polar.ru.client.modules.impl.combat;

import java.util.Comparator;
import java.util.List;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.MultipointUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.components.interpolation.BestPoint;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;

public class AimAssist extends Module {
   public static final AimAssist INSTANCE = new AimAssist();
   private static final int RAMP_TICKS = 3;
   private static final float RETURN_YAW_SPEED = 45.0F;
   private static final float RETURN_PITCH_SPEED = 30.0F;
   private final ListSetting targets = new ListSetting(
      "Targets",
      new BooleanSetting("Players", true),
      new BooleanSetting("Invisibles", true),
      new BooleanSetting("Passives", false),
      new BooleanSetting("Mobs", true),
      new BooleanSetting("Unarmored", true)
   );
   public final FloatSetting range = new FloatSetting("Range", 3.0F, 0.0F, 6.0F, 0.05F);
   private final BooleanSetting throughWalls = new BooleanSetting("Through Walls", true);
   public final FloatSetting smoothness = new FloatSetting("Smoothness", 5.0F, 1.0F, 10.0F, 0.5F);
   private final BooleanSetting silentRotations = new BooleanSetting("Silent Rotations", false);
   private class_1309 target;
   private class_1309 trackedTarget;
   private int rampTicks;
   private boolean errorReported;
   private float offsetYaw;
   private float offsetPitch;

   private AimAssist() {
      super("AimAssist", "Aims at targets with smooth Izraelska rotation", Module.ModuleCategory.COMBAT);
      this.addSettings(this.targets, this.range, this.throughWalls, this.smoothness, this.silentRotations);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.resetRamp();
      this.target = null;
      if (RotationStorage.instance != null) {
         RotationStorage.instance.stopRotation();
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.isEnable() && mc.field_1724 != null && mc.field_1687 != null) {
         this.updateTarget();
         if (this.target != null) {
            this.rotateIzraelska(this.target);
         } else {
            this.resetRamp();
         }
      } else {
         if (this.target != null) {
            this.resetRamp();
         }

         this.target = null;
      }
   }

   private void resetRamp() {
      this.trackedTarget = null;
      this.rampTicks = 0;
   }

   private void updateTarget() {
      if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
      }
   }

   private class_1309 findTarget() {
      List<class_1309> entities = mc.field_1687
         .method_8390(class_1309.class, mc.field_1724.method_5829().method_1014(this.range.getValue().floatValue()), this::isValidTarget);
      if (!entities.isEmpty()) {
         entities.sort(Comparator.comparingDouble(entityx -> entityx.method_5829().method_1005().method_1025(mc.field_1724.method_33571())));
         return entities.get(0);
      } else {
         return null;
      }
   }

   private boolean isValidTarget(class_1309 entity) {
      if (mc.field_1724 == null
         || mc.field_1687 == null
         || entity == null
         || entity == mc.field_1724
         || !entity.method_5805()
         || entity.method_6032() <= 0.0F
         || entity instanceof class_1531
         || GhostRenderUtils.isGhostEntity(entity)) {
         return false;
      }

      if (AntiBot.checkBot(entity)) {
         return false;
      }

      if (entity instanceof class_1657 player) {
         if (!this.targets.is("Players")) {
            return false;
         }

         if (!this.targets.is("Unarmored") && player.method_6096() == 0) {
            return false;
         }

         if (player.method_6059(class_1294.field_5905) && !this.targets.is("Invisibles")) {
            return false;
         }

         if (polar.INSTANCE.friendStorage.isFriend(entity.method_5477().getString())) {
            return false;
         }
      } else if (entity instanceof class_1588) {
         if (!this.targets.is("Mobs")) {
            return false;
         }
      } else if (!this.targets.is("Passives")) {
         return false;
      }

      class_243 nearestPoint = BestPoint.getNearestPoint(entity);
      if (nearestPoint == null) {
         nearestPoint = MultipointUtils.getClosestPoint(entity);
      }

      if (nearestPoint == null) {
         nearestPoint = entity.method_5829().method_1005();
      }

      return mc.field_1724.method_33571().method_1022(nearestPoint) > this.range.getValue().floatValue()
         ? false
         : this.throughWalls.isState() || mc.field_1724.method_6057(entity);
   }

   private void rotateIzraelska(class_1309 target) {
      try {
         this.rotateIzraelskaInner(target);
      } catch (Throwable t) {
         if (!this.errorReported) {
            this.errorReported = true;
            System.err.println("[AimAssist] rotation update failed once: " + t);
         }
      }
   }

   private void rotateIzraelskaInner(class_1309 target) {
      if (target != this.trackedTarget) {
         this.trackedTarget = target;
         this.rampTicks = 0;
         this.offsetYaw = (float)(Math.random() - 0.5) * 0.3F;
         this.offsetPitch = (float)(Math.random() - 0.5) * 0.2F;
      }

      if (this.rampTicks <= 3) {
         this.rampTicks++;
      }

      class_243 center = target.method_5829().method_1005();
      class_243 aimPoint = ElytraTarget.INSTANCE != null && ElytraTarget.INSTANCE.isPredictionActive()
         ? ElytraTarget.INSTANCE.getPredictedPoint(target, center)
         : center;
      class_241 angle = RotationUtils.getRotations(aimPoint);
      if (isFinite(angle.field_1343) && isFinite(angle.field_1342)) {
         float targetYaw = angle.field_1343 + this.offsetYaw;
         float targetPitch = class_3532.method_15363(angle.field_1342 + this.offsetPitch, -90.0F, 90.0F);
         float yawDelta = class_3532.method_15393(targetYaw - mc.field_1724.method_36454());
         float pitchDelta = targetPitch - mc.field_1724.method_36455();
         if (isFinite(yawDelta) && isFinite(pitchDelta)) {
            float smooth = class_3532.method_15363(this.smoothness.get(), 1.0F, 10.0F);
            float scale = 1.0F - (smooth - 1.0F) / 9.0F;
            float ease = 0.28F + 0.22F * scale;
            float yawCap = 8.0F + 32.0F * scale;
            float pitchCap = 5.5F + 22.0F * scale;
            float rampScale = 0.45F + 0.55F * Math.min(1.0F, this.rampTicks / 3.0F);
            float yawSpeed = Math.min(Math.abs(yawDelta) * ease, yawCap * rampScale);
            float pitchSpeed = Math.min(Math.abs(pitchDelta) * ease, pitchCap * rampScale);
            if (isFinite(yawSpeed) && isFinite(pitchSpeed)) {
               boolean silent = this.silentRotations.isState();
               RotationStorage.update(new Rotation(targetYaw, targetPitch), yawSpeed, pitchSpeed, 45.0F, 30.0F, 1, 1, !silent);
            }
         }
      }
   }

   private static boolean isFinite(float value) {
      return !Float.isNaN(value) && !Float.isInfinite(value);
   }

   public class_1309 getTarget() {
      return this.target;
   }
}
