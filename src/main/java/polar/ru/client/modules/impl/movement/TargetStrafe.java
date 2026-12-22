package polar.ru.client.modules.impl.movement;

import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class TargetStrafe extends Module {
   public static TargetStrafe INSTANCE = new TargetStrafe();
   private final ModeSetting mode = new ModeSetting("Mode", "Matrix", "Matrix", "Grim");
   private final ModeSetting grimPoint = new ModeSetting("Grim Point", "Cube", "Cube", "Center", "Circle").visible(() -> this.mode.is("Grim"));
   private final ModeSetting matrixPoint = new ModeSetting("Matrix Point", "Circle", "Circle", "Cube").visible(() -> this.mode.is("Matrix"));
   private final ModeSetting directionMode = new ModeSetting("Direction", "Clockwise", "Clockwise", "Counterclockwise", "Random");
   private final BooleanSetting autoJump = new BooleanSetting("Auto Jump", true);
   private final BooleanSetting onlyKeyPressed = new BooleanSetting("Only Key Pressed", false);
   private final BooleanSetting inFrontOfTarget = new BooleanSetting("In Front Of Target", false);
   private final FloatSetting grimRadius = new FloatSetting("Grim Radius", 0.87F, 0.1F, 1.5F, 0.01F).visible(() -> this.mode.is("Grim"));
   private final FloatSetting matrixRadius = new FloatSetting("Matrix Radius", 2.5F, 0.1F, 7.0F, 0.01F).visible(() -> this.mode.is("Matrix"));
   private final FloatSetting matrixSpeed = new FloatSetting("Matrix Speed", 0.3F, 0.1F, 1.0F, 0.01F).visible(() -> this.mode.is("Matrix"));
   private int pointIndex;

   public TargetStrafe() {
      super("TargetStrafe", "Strafe around target", Module.ModuleCategory.MOVEMENT);
      this.addSettings(
         this.mode,
         this.grimPoint,
         this.matrixPoint,
         this.directionMode,
         this.autoJump,
         this.onlyKeyPressed,
         this.inFrontOfTarget,
         this.grimRadius,
         this.matrixRadius,
         this.matrixSpeed
      );
   }

   @EventLink
   public void onMoveInput(EventMoveInput event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.mode.is("Grim")) {
         class_1309 target = this.getTarget();
         if (target != null) {
            if (!this.onlyKeyPressed.isState() || event.getForward() != 0.0F || event.getStrafe() != 0.0F) {
               class_243 playerPos = mc.field_1724.method_19538();
               class_243 targetPos = target.method_19538();
               double radius = this.grimRadius.get();
               int dir = this.getDirectionMultiplier();
               class_243 nextPoint;
               if (this.inFrontOfTarget.isState()) {
                  float targetYaw = target.method_36454();
                  if (this.grimPoint.is("Center")) {
                     nextPoint = targetPos.method_1031(
                        -Math.sin(Math.toRadians(targetYaw)) * radius * dir, 0.0, Math.cos(Math.toRadians(targetYaw)) * radius * dir
                     );
                  } else {
                     double offset = Math.cos(System.currentTimeMillis() / 500.0) * radius * dir;
                     nextPoint = targetPos.method_1031(
                        -Math.sin(Math.toRadians(targetYaw)) * radius + Math.cos(Math.toRadians(targetYaw)) * offset,
                        0.0,
                        Math.cos(Math.toRadians(targetYaw)) * radius + Math.sin(Math.toRadians(targetYaw)) * offset
                     );
                  }
               } else if (this.grimPoint.is("Cube")) {
                  class_243[] points = this.getCubePoints(targetPos, playerPos, radius);
                  if (playerPos.method_1022(points[this.pointIndex]) < 0.5) {
                     this.pointIndex = (this.pointIndex + dir + points.length) % points.length;
                  }

                  nextPoint = points[this.pointIndex];
               } else if (this.grimPoint.is("Circle")) {
                  double baseAngle = System.currentTimeMillis() % 3600L / 3600.0 * 4.0 * Math.PI;
                  double angle = dir > 0 ? baseAngle : (Math.PI * 2) - baseAngle;
                  nextPoint = new class_243(
                     targetPos.field_1352 + Math.cos(angle) * radius, playerPos.field_1351, targetPos.field_1350 + Math.sin(angle) * radius
                  );
               } else {
                  nextPoint = new class_243(targetPos.field_1352, playerPos.field_1351, targetPos.field_1350);
               }

               class_243 direction = nextPoint.method_1020(playerPos).method_1029();
               float desiredYaw = (float)Math.toDegrees(Math.atan2(direction.field_1350, direction.field_1352)) - 90.0F;
               float angleDiff = class_3532.method_15393(desiredYaw - mc.field_1724.method_36454());
               float forward;
               float strafe;
               if (angleDiff >= -22.5F && angleDiff < 22.5F) {
                  forward = 1.0F;
                  strafe = 0.0F;
               } else if (angleDiff >= 22.5F && angleDiff < 67.5F) {
                  forward = 1.0F;
                  strafe = -1.0F;
               } else if (angleDiff >= 67.5F && angleDiff < 112.5F) {
                  forward = 0.0F;
                  strafe = -1.0F;
               } else if (angleDiff >= 112.5F && angleDiff < 157.5F) {
                  forward = -1.0F;
                  strafe = -1.0F;
               } else if (angleDiff >= -67.5F && angleDiff < -22.5F) {
                  forward = 1.0F;
                  strafe = 1.0F;
               } else if (angleDiff >= -112.5F && angleDiff < -67.5F) {
                  forward = 0.0F;
                  strafe = 1.0F;
               } else if (angleDiff >= -157.5F && angleDiff < -112.5F) {
                  forward = -1.0F;
                  strafe = 1.0F;
               } else {
                  forward = -1.0F;
                  strafe = 0.0F;
               }

               event.setForward(forward);
               event.setStrafe(strafe);
               if (this.autoJump.isState() && mc.field_1724.method_24828()) {
                  event.setJump(true);
               }
            }
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.mode.is("Matrix")) {
         class_1309 target = this.getTarget();
         if (target != null) {
            if (!this.onlyKeyPressed.isState() || mc.field_1724.field_3913.field_3905 != 0.0F || mc.field_1724.field_3913.field_3907 != 0.0F) {
               if (this.autoJump.isState() && mc.field_1724.method_24828()) {
                  mc.field_1724.method_6043();
               }

               class_243 playerPos = mc.field_1724.method_19538();
               class_243 targetPos = target.method_19538();
               double radius = this.matrixRadius.get();
               int dir = this.getDirectionMultiplier();
               double motionSpeed = this.matrixSpeed.get();
               if (this.inFrontOfTarget.isState()) {
                  float targetYaw = target.method_36454();
                  double x = targetPos.field_1352 - Math.sin(Math.toRadians(targetYaw)) * radius * dir;
                  double z = targetPos.field_1350 + Math.cos(Math.toRadians(targetYaw)) * radius * dir;
                  float yaw = (float)Math.toDegrees(Math.atan2(z - playerPos.field_1350, x - playerPos.field_1352)) - 90.0F;
                  mc.field_1724
                     .method_18800(
                        -Math.sin(Math.toRadians(yaw)) * motionSpeed, mc.field_1724.method_18798().field_1351, Math.cos(Math.toRadians(yaw)) * motionSpeed
                     );
               } else {
                  if (this.matrixPoint.is("Cube")) {
                     class_243[] points = this.getCubePoints(targetPos, playerPos, radius);
                     if (playerPos.method_1022(points[this.pointIndex]) < 0.5) {
                        this.pointIndex = (this.pointIndex + dir + points.length) % points.length;
                     }

                     class_243 next = points[this.pointIndex];
                     class_243 dirVec = next.method_1020(playerPos).method_1029();
                     float yaw = (float)Math.toDegrees(Math.atan2(dirVec.field_1350, dirVec.field_1352)) - 90.0F;
                     mc.field_1724
                        .method_18800(
                           -Math.sin(Math.toRadians(yaw)) * motionSpeed, mc.field_1724.method_18798().field_1351, Math.cos(Math.toRadians(yaw)) * motionSpeed
                        );
                  } else {
                     double angle = Math.atan2(playerPos.field_1350 - targetPos.field_1350, playerPos.field_1352 - targetPos.field_1352);
                     angle += dir * motionSpeed / Math.max(playerPos.method_1022(targetPos), radius);
                     double x = targetPos.field_1352 + radius * Math.cos(angle);
                     double z = targetPos.field_1350 + radius * Math.sin(angle);
                     float yaw = (float)Math.toDegrees(Math.atan2(z - playerPos.field_1350, x - playerPos.field_1352)) - 90.0F;
                     mc.field_1724
                        .method_18800(
                           -Math.sin(Math.toRadians(yaw)) * motionSpeed, mc.field_1724.method_18798().field_1351, Math.cos(Math.toRadians(yaw)) * motionSpeed
                        );
                  }
               }
            }
         }
      }
   }

   private class_1309 getTarget() {
      if (Aura.INSTANCE == null) {
         return null;
      }

      class_1309 target = Aura.INSTANCE.getTarget();
      return target != null && target.method_5805() ? target : null;
   }

   private int getDirectionMultiplier() {
      if (this.directionMode.is("Counterclockwise")) {
         return -1;
      } else if (this.directionMode.is("Random")) {
         return System.currentTimeMillis() / 3000L % 2L == 0L ? 1 : -1;
      } else {
         return 1;
      }
   }

   private class_243[] getCubePoints(class_243 targetPos, class_243 playerPos, double radius) {
      return new class_243[]{
         new class_243(targetPos.field_1352 - radius, playerPos.field_1351, targetPos.field_1350 - radius),
         new class_243(targetPos.field_1352 - radius, playerPos.field_1351, targetPos.field_1350 + radius),
         new class_243(targetPos.field_1352 + radius, playerPos.field_1351, targetPos.field_1350 + radius),
         new class_243(targetPos.field_1352 + radius, playerPos.field_1351, targetPos.field_1350 - radius)
      };
   }

   @Override
   public void onEnable() {
      this.pointIndex = 0;
      super.onEnable();
   }
}
