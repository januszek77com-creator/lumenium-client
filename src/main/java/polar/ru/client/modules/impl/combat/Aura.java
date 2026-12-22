package polar.ru.client.modules.impl.combat;

import java.util.Comparator;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1713;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2815;
import net.minecraft.class_2846;
import net.minecraft.class_2868;
import net.minecraft.class_3532;
import net.minecraft.class_3966;
import net.minecraft.class_5134;
import net.minecraft.class_9362;
import net.minecraft.class_2828.class_2829;
import net.minecraft.class_2846.class_2847;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventGameUpdate;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.events.implement.EventUpdatePost;
import polar.ru.api.storages.implement.FreeLookStorage;
import polar.ru.api.storages.implement.NeuroAuraStorage;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.combat.IdealHitUtils;
import polar.ru.api.utils.combat.RayTraceUtil;
import polar.ru.api.utils.input.MovingUtil;
import polar.ru.api.utils.input.SpinFocus;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.MultipointUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;
import polar.ru.client.modules.impl.combat.components.interpolation.BestPoint;
import polar.ru.client.modules.impl.combat.components.rotations.BlitzRota;
import polar.ru.client.modules.impl.combat.components.rotations.GrimLiteRotation;
import polar.ru.client.modules.impl.combat.components.rotations.GufnoRota;
import polar.ru.client.modules.impl.combat.components.rotations.IzraelskaRota;
import polar.ru.client.modules.impl.combat.components.rotations.PolarRota;
import polar.ru.client.modules.impl.combat.components.rotations.RosyjskaRuletka;
import polar.ru.client.modules.impl.combat.components.rotations.SlothRotation;
import polar.ru.client.modules.impl.combat.components.rotations.SpookyTimeRotation;
import polar.ru.client.modules.impl.combat.components.rotations.UkrainskaRota;
import polar.ru.client.modules.impl.movement.AirStuck;
import polar.ru.client.modules.impl.render.VisualSpinBot;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.mixin.ILivingEntity;

public class Aura extends Module {
   public static BooleanSetting clientLook = new BooleanSetting("First Person Aim", false);
   public static Aura INSTANCE = new Aura();
   public final ModeSetting rotationType = new ModeSetting(
      "Rotation",
      "Smooth",
      "Smooth",
      "Izraelska rota",
      "GrimLite",
      "Sloth",
      "SpookyTime",
      "Ukrainska rota",
      "Gufno",
      "Polar",
      "NoRotate",
      "Rosyjska Ruletka",
      "Blitz"
   );
   private final ListSetting targets = new ListSetting(
      "Targets",
      new BooleanSetting("Players", true),
      new BooleanSetting("Invisibles", true),
      new BooleanSetting("Passives", false),
      new BooleanSetting("Mobs", true),
      new BooleanSetting("Unarmored", true)
   );
   public final FloatSetting range = new FloatSetting("Attack Range", 3.0F, 0.0F, 6.0F, 0.05F);
   private final FloatSetting aimRange = new FloatSetting("Aim Range", 3.0F, 0.0F, 6.0F, 0.05F);
   private final FloatSetting elytraAimRange = new FloatSetting("Elytra Range", 50.0F, 10.0F, 100.0F, 0.05F);
   public final BooleanSetting smartCrit = new BooleanSetting("Smart Crits", false);
   public final BooleanSetting sprintReset = new BooleanSetting("Sprint Reset", true);
   private final BooleanSetting throughWalls = new BooleanSetting("Hit Through Walls", true);
   private final BooleanSetting wallCrits = new BooleanSetting("Wall Crits", true);
   private final BooleanSetting raycast = new BooleanSetting("Aim Check", false);
   private final BooleanSetting unpressShield = new BooleanSetting("Disable Shield", false);
   private final BooleanSetting breakShield = new BooleanSetting("Break Shield", true);
   private final BooleanSetting attackOnEating = new BooleanSetting("No Hits While Eating", true);
   public final ModeSetting correctionType = new ModeSetting("Movement Correction", "Free", "Free", "Focused", "Full Target", "Disabled");
   private final ModeSetting priority = new ModeSetting("Priority", "Distance", "Distance", "Health", "Angle", "None");
   public class_1309 target;
   public class_241 currentRotations = new class_241(0.0F, 0.0F);
   public class_241 targetRotations = new class_241(0.0F, 0.0F);
   private final NeuroAuraStorage dataSystem = new NeuroAuraStorage();
   private final TimerUtils attackTimer = new TimerUtils();
   private final BooleanSetting rwWallBypass = new BooleanSetting("Wall Render Bypass", false);
   private final BooleanSetting syncTps = new BooleanSetting("Sync With TPS", false);
   private final GrimLiteRotation GrimLiteRotation = new GrimLiteRotation(this);
   private final IzraelskaRota izraelskaRota = new IzraelskaRota(this);
   private final SlothRotation slothRotation = new SlothRotation(this);
   private final SpookyTimeRotation spookyTimeRotation = new SpookyTimeRotation();
   private final UkrainskaRota ukrainskaRota = new UkrainskaRota(this);
   private final GufnoRota gufnoRota = new GufnoRota(this);
   private final PolarRota polarRota = new PolarRota(this);
   private final TimerUtils backTimer = new TimerUtils();
   private long cps = 0L;
   private boolean needSprintReset = false;
   private boolean sprintResetDone = false;
   private int sprintResetTicks = 0;
   private int ticksToAttack = 0;
   private int bypassAttackAge = -1;
   private boolean bypassAttackQueued = false;
   private boolean firstAttack = true;
   private class_1309 lastDataTarget = null;
   public static float adjYaw;
   public static float adjPitch;
   public static float otvodkaYaw;
   public static float otvodkaPitch;
   public boolean isRotated;
   private class_241 lastTargetRotation = null;
   private long targetLostTime = 0L;
   private static final long ROTATION_HOLD_TIME = 0L;

   public static boolean visualRotation() {
      return clientLook.isState();
   }

   public Aura() {
      super("AttackAura", "Automatically aims at and hits the target", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.rotationType,
         this.targets,
         this.range,
         this.aimRange,
         this.elytraAimRange,
         this.smartCrit,
         this.sprintReset,
         this.syncTps,
         this.attackOnEating,
         this.throughWalls,
         this.wallCrits,
         this.rwWallBypass,
         this.raycast,
         this.unpressShield,
         this.breakShield,
         clientLook,
         this.correctionType,
         this.priority
      );
   }

   @EventLink
   public void onPlayerTick(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.dataSystem.isRecording() && !this.rotationType.is("NoRotate")) {
            this.rotationType.set("NoRotate");
         }

         this.dataSystem.recordTick(null, mc.field_1724.method_36454(), mc.field_1724.method_36455());
         this.updateTarget();
         if (this.isEnable() && this.rotationType.is("Ukrainska rota")) {
            this.ukrainskaRota.tickTracking();
         }
      }
   }

   @EventLink
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null && event.getPlayer() == mc.field_1724 && event.getTarget() instanceof class_1309 living) {
         this.dataSystem.recordAttack(living, mc.field_1724.method_36454(), mc.field_1724.method_36455());
         this.dataSystem.onPlaybackAttack();
         if (this.isValidTarget(living)) {
            this.target = living;
         }
      }
   }

   @EventLink
   public void onMoveInput(EventMoveInput event) {
      boolean rotateActive = RotationStorage.instance != null && RotationStorage.instance.isRotating();
      if (this.target != null && rotateActive) {
         if (this.correctionType.is("Free")) {
            MovingUtil.fixMovementFree(event);
         } else if (this.correctionType.is("Focused")) {
            if (VisualSpinBot.isServerSpinning()) {
               SpinFocus.fix(
                  event,
                  mc.field_1724.method_23317(),
                  mc.field_1724.method_23321(),
                  this.target.method_23317(),
                  this.target.method_23321(),
                  mc.field_1724.method_36454()
               );
            } else {
               MovingUtil.fixMovementFocus(event, mc.field_1724.method_36454());
            }
         } else if (this.correctionType.is("Full Target")) {
            this.moveToTarget(event, this.target);
         }
      }

      if (this.needSprintReset) {
         event.setForward(0.0F);
         event.setStrafe(0.0F);
         this.needSprintReset = false;
         this.sprintResetDone = true;
         this.sprintResetTicks = 0;
      }
   }

   private void moveToTarget(EventMoveInput event, class_1309 target) {
      if (mc.field_1724 != null && target != null) {
         float forward = event.getForward();
         float strafe = event.getStrafe();
         if (forward != 0.0F || strafe != 0.0F) {
            class_243 delta = target.method_19538().method_1020(mc.field_1724.method_19538());
            double targetAngle = class_3532.method_15338(Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0);
            float bestForward = 0.0F;
            float bestStrafe = 0.0F;
            float smallestDifference = Float.MAX_VALUE;

            for (float testForward = -1.0F; testForward <= 1.0F; testForward++) {
               for (float testStrafe = -1.0F; testStrafe <= 1.0F; testStrafe++) {
                  if (testForward != 0.0F || testStrafe != 0.0F) {
                     double testAngle = class_3532.method_15338(Math.toDegrees(MovingUtil.direction(mc.field_1724.method_36454(), testForward, testStrafe)));
                     float difference = Math.abs(class_3532.method_15393((float)(targetAngle - testAngle)));
                     if (difference < smallestDifference) {
                        smallestDifference = difference;
                        bestForward = testForward;
                        bestStrafe = testStrafe;
                     }
                  }
               }
            }

            event.setForward(bestForward);
            event.setStrafe(bestStrafe);
         }
      }
   }

   @EventLink
   private void onGameUpdate(EventGameUpdate e) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.target = null;
      } else if (this.target != null) {
         this.rotate();
      }
   }

   @EventLink
   public void onTick(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.ticksToAttack > 0) {
            this.ticksToAttack--;
         }

         this.processSpookyTimeSecondStrike();
         if (this.sprintResetDone) {
            this.sprintResetTicks++;
         }

         boolean packetCrits = ModuleClass.packetCriticals.isEnable() && mc.field_1724.method_6059(class_1294.field_5906);
         if (!packetCrits) {
            this.processAttack();
         }

         if (this.dataSystem.isShowStats() && mc.field_1724.field_6012 % 40 == 0 && (this.dataSystem.isRecording() || this.dataSystem.isUsingNeuro())) {
            mc.field_1724.method_7353(class_2561.method_43470(this.dataSystem.getStatusString()), true);
         }
      }
   }

   @EventLink
   public void onPost(EventUpdatePost e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         boolean packetCrits = ModuleClass.packetCriticals.isEnable() && mc.field_1724.method_6059(class_1294.field_5906);
         if (packetCrits && mc.field_1724.field_6017 > 0.0F && mc.field_1724.field_6017 < 1.0F) {
            this.processAttack();
         }
      }
   }

   private class_1309 findTargetForRecording() {
      class_1309 bestTarget = null;
      double bestDistance = 100.0;
      class_243 eyePos = mc.field_1724.method_33571();

      for (class_1309 living : mc.field_1687
         .method_8390(
            class_1309.class,
            mc.field_1724.method_5829().method_1014(10.0),
            candidate -> candidate != mc.field_1724
               && candidate.method_5805()
               && !(candidate.method_6032() <= 0.0F)
               && !(candidate instanceof class_1531)
               && !GhostRenderUtils.isGhostEntity(candidate)
         )) {
         double distance = eyePos.method_1025(living.method_5829().method_1005());
         if (!(distance > bestDistance)) {
            bestDistance = distance;
            bestTarget = living;
         }
      }

      return bestTarget;
   }

   private void processAttack() {
      this.updateTarget();
      if (this.target != null) {
         this.lastTargetRotation = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
         this.targetLostTime = 0L;
         if (this.shouldAttack() && this.cps <= System.currentTimeMillis()) {
            if (this.attackOnEating.isState() && mc.field_1724.method_6115()) {
               return;
            }

            if (this.sprintReset.isState() && mc.field_1724.method_5624() && !this.sprintResetDone) {
               this.needSprintReset = true;
               return;
            }

            if (this.sprintReset.isState() && this.sprintResetDone && this.sprintResetTicks < 1) {
               return;
            }

            if (this.isBypassRotationActive() && !this.prepareBypassAttack()) {
               return;
            }

            this.attack();
            this.resetBypassAttack();
            this.sprintResetDone = false;
            this.sprintResetTicks = 0;
         }
      } else {
         this.slothRotation.reset();
         this.GrimLiteRotation.reset();
         this.spookyTimeRotation.reset();
         if (!this.rotationType.is("Ukrainska rota")) {
            this.ukrainskaRota.reset();
         }

         this.gufnoRota.reset();
         this.polarRota.reset();
         this.izraelskaRota.reset();
         if (this.lastTargetRotation != null && this.targetLostTime == 0L) {
            this.targetLostTime = System.currentTimeMillis();
         }

         if (this.lastTargetRotation != null && System.currentTimeMillis() - this.targetLostTime < 0L) {
            RotationStorage.update(
               new Rotation(this.lastTargetRotation.field_1343, this.lastTargetRotation.field_1342), 360.0F, 360.0F, 360.0F, 360.0F, 1, 1, visualRotation()
            );
            return;
         }

         this.lastTargetRotation = null;
         this.targetLostTime = 0L;
         this.cps = System.currentTimeMillis();
         this.backTimer.reset();
         adjPitch = 0.0F;
         adjYaw = 0.0F;
         this.firstAttack = true;
         this.dataSystem.resetState();
         this.lastDataTarget = null;
         this.sprintResetDone = false;
         this.sprintResetTicks = 0;
         this.ticksToAttack = 0;
         this.resetBypassAttack();
      }
   }

   private void processSpookyTimeSecondStrike() {
      if (this.rotationType.is("SpookyTime") && this.spookyTimeRotation.consumeSecondStrike() && this.target != null && this.isValidTarget(this.target)) {
         class_243 nearestPoint = BestPoint.getNearestPoint(this.target);
         if (nearestPoint == null) {
            nearestPoint = this.target.method_5829().method_1005();
         }

         if (!(mc.field_1724.method_33571().method_1022(nearestPoint) > this.getEffectiveRange())) {
            mc.field_1761.method_2918(mc.field_1724, this.target);
            mc.field_1724.method_6104(class_1268.field_5808);
         }
      }
   }

   public void Rotate() {
      this.rotate();
   }

   private void rotate() {
      if (mc.field_1724 != null && mc.field_1687 != null && this.target != null) {
         if (this.isNeuroRotation() && this.target != this.lastDataTarget) {
            this.dataSystem.resetState();
            this.lastDataTarget = this.target;
         }

         if (this.isBypassRotationActive()) {
            this.updateBypassRotation(this.target);
         } else {
            RotationsSystem system;
            if (this.rotationType.is("Smooth")) {
               system = new RotationsSystem() {
                  @Override
                  public void updateRotations(class_1309 target) {
                     class_243 aimPoint = Aura.this.getPredictedRotationPoint(target, target.method_5829().method_1005());
                     class_241 rot = RotationUtils.getRotations(aimPoint);
                     Aura.this.targetRotations = rot;
                     Aura.this.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
                     RotationStorage.update(new Rotation(rot.field_1343, rot.field_1342), 360.0F, 360.0F, 360.0F, 360.0F, 1, 1, Aura.visualRotation());
                  }
               };
            } else if (this.rotationType.is("Blitz")) {
               system = BlitzRota.apply(this);
            } else if (this.rotationType.is("Rosyjska Ruletka")) {
               system = new RosyjskaRuletka(this);
            } else if (this.rotationType.is("Izraelska rota")) {
               system = this.izraelskaRota;
            } else if (this.rotationType.is("GrimLite")) {
               system = this.GrimLiteRotation;
            } else if (this.rotationType.is("Sloth")) {
               system = this.slothRotation;
            } else if (this.rotationType.is("SpookyTime")) {
               system = this.spookyTimeRotation;
            } else if (this.rotationType.is("Ukrainska rota")) {
               system = this.ukrainskaRota;
            } else if (this.rotationType.is("Gufno")) {
               system = this.gufnoRota;
            } else if (this.rotationType.is("Polar")) {
               system = this.polarRota;
            } else if (this.rotationType.is("NoRotate")) {
               system = new RotationsSystem() {
                  @Override
                  public void updateRotations(class_1309 target) {
                     if (RotationStorage.instance != null) {
                        RotationStorage.instance.stopRotation();
                     }

                     Aura.this.targetRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
                     Aura.this.currentRotations = Aura.this.targetRotations;
                  }
               };
            } else if (this.isNeuroRotation()) {
               system = new RotationsSystem() {
                  @Override
                  public void updateRotations(class_1309 target) {
                     boolean focusRotation = Aura.this.shouldFocusDataRotation();
                     Rotation rotation = Aura.this.dataSystem
                        .getNeuroRotation(target, mc.field_1724.method_36454(), mc.field_1724.method_36455(), focusRotation);
                     if (rotation == null) {
                        class_243 point = MultipointUtils.getClosestPoint(target);
                        class_241 rot = RotationUtils.getRotations(this.getPredictedPoint(target, point != null ? point : target.method_5829().method_1005()));
                        rotation = new Rotation(rot.field_1343, rot.field_1342);
                     }

                     Aura.this.targetRotations = new class_241(rotation.getYaw(), rotation.getPitch());
                     Aura.this.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
                     float yawSpeed = Aura.this.dataSystem.isUsingNeuro()
                        ? Math.max(Aura.this.dataSystem.getPlaybackYawSpeed(), focusRotation ? 40.0F : 18.0F)
                        : (focusRotation ? 24.0F : 11.5F);
                     float pitchSpeed = Aura.this.dataSystem.isUsingNeuro()
                        ? Math.max(Aura.this.dataSystem.getPlaybackPitchSpeed(), focusRotation ? 30.0F : 14.0F)
                        : (focusRotation ? 18.0F : 9.0F);
                     RotationStorage.update(rotation, yawSpeed, pitchSpeed, yawSpeed, pitchSpeed, 1, 1, Aura.visualRotation());
                  }
               };
            } else {
               final class_241 targetRot = RotationUtils.getRotations(this.getPredictedRotationPoint(this.target, this.target.method_30951(1.0F)));
               system = new RotationsSystem() {
                  @Override
                  public void updateRotations(class_1309 target) {
                     Aura.this.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
                     RotationStorage.update(
                        new Rotation(targetRot.field_1343, targetRot.field_1342), 360.0F, 360.0F, 360.0F, 360.0F, 1, 1, Aura.visualRotation()
                     );
                  }
               };
            }

            system.updateRotations(this.target);
         }
      }
   }

   private void updateBypassRotation(class_1309 target) {
      class_243 point = MultipointUtils.getClosestPoint(target);
      if (point == null) {
         point = target.method_5829().method_1005();
      }

      class_243 predicted = this.getPredictedRotationPoint(target, point);
      class_241 targetRot = RotationUtils.getRotations(predicted);
      this.targetRotations = targetRot;
      this.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
      boolean isBypassAttackTick = mc.field_1724.field_6012 <= this.bypassAttackAge;
      float finalYaw = targetRot.field_1343;
      float finalPitch = targetRot.field_1342;
      if (!isBypassAttackTick) {
         finalYaw = FreeLookStorage.getFreeYaw();
         finalPitch = FreeLookStorage.getFreePitch();
      }

      RotationStorage.update(new Rotation(finalYaw, finalPitch), 360.0F, 360.0F, 360.0F, 360.0F, 0, 6, visualRotation());
   }

   private boolean isBypassRotationActive() {
      return this.isUsingRwWallBypass();
   }

   private boolean prepareBypassAttack() {
      if (!this.bypassAttackQueued) {
         this.bypassAttackQueued = true;
         this.bypassAttackAge = mc.field_1724.field_6012 + 1;
         return false;
      } else if (mc.field_1724.field_6012 > this.bypassAttackAge) {
         this.resetBypassAttack();
         return false;
      } else {
         return this.isBypassAimReadyForAttack();
      }
   }

   private boolean isBypassAimReadyForAttack() {
      if (this.target != null && mc.field_1724 != null) {
         float yawDiff = Math.abs(class_3532.method_15393(this.targetRotations.field_1343 - mc.field_1724.method_36454()));
         float pitchDiff = Math.abs(this.targetRotations.field_1342 - mc.field_1724.method_36455());
         boolean onTarget = this.isUsingRwWallBypass() || this.isCurrentAimOnTarget();
         return yawDiff <= 3.0F && pitchDiff <= 2.5F && onTarget;
      } else {
         return false;
      }
   }

   private boolean isUsingRwWallBypass() {
      return this.rwWallBypass.isState() && this.target != null && this.isTargetBehindWall(this.target);
   }

   private class_3966 getAttackRaycastResult() {
      class_243 eyePos = mc.field_1724.method_5836(1.0F);
      class_243 lookVec = mc.field_1724.method_5828(1.0F);
      float reach = this.getEffectiveRange() * 2.0F;
      class_243 reachVec = eyePos.method_1019(lookVec.method_1021(reach));
      return class_1675.method_18075(
         mc.field_1724, eyePos, reachVec, mc.field_1724.method_5829().method_1014(reach), ex -> ex != mc.field_1724 && ex.method_5805(), reach * reach
      );
   }

   private boolean isTargetBehindWall(class_1309 entity) {
      return entity != null && mc.field_1724 != null && !mc.field_1724.method_6057(entity);
   }

   private boolean canWallCrit() {
      return this.wallCrits.isState()
         && this.target != null
         && mc.field_1724 != null
         && !mc.field_1724.method_6057(this.target)
         && mc.field_1724.method_24828()
         && !mc.field_1724.method_5799()
         && !mc.field_1724.method_5771()
         && !mc.field_1724.method_6101()
         && !mc.field_1724.method_5765()
         && !mc.field_1724.method_31549().field_7479
         && !IdealHitUtils.isInCobweb();
   }

   private void applyWallCritPackets() {
      if (this.canWallCrit()) {
         double x = mc.field_1724.method_23317();
         double y = mc.field_1724.method_23318();
         double z = mc.field_1724.method_23321();
         mc.field_1724.field_3944.method_52787(new class_2829(x, y + 0.003, z, false, false));
         mc.field_1724.field_3944.method_52787(new class_2829(x, y, z, false, false));
      }
   }

   public class_243 getPredictedRotationPoint(class_1309 target, class_243 point) {
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      return mc.field_1724 != null && target != null && elytraTarget != null && elytraTarget.isPredictionActive()
         ? elytraTarget.getPredictedPoint(target, point)
         : point;
   }

   private class_243 getPredictedPoint(class_1309 target, class_243 point) {
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      return mc.field_1724 != null && target != null && elytraTarget != null && elytraTarget.isPredictionActive()
         ? elytraTarget.getPredictedPoint(target, point)
         : point;
   }

   private boolean isCurrentAimOnTarget() {
      if (this.target == null || mc.field_1724 == null) {
         return false;
      }

      if (mc.field_1724.method_6128() && this.target.method_6128()) {
         return RayTraceUtil.rayTraceEntity(mc.field_1724.method_36454(), mc.field_1724.method_36455(), this.getMaxAimRange(), this.target, false);
      }

      class_3966 result = this.getAttackRaycastResult();
      return result != null && result.method_17782() == this.target;
   }

   private class_1309 findTarget() {
      List<class_1309> entities = mc.field_1687
         .method_8390(class_1309.class, mc.field_1724.method_5829().method_1014(this.getMaxAimRange()), this::isValidTarget);
      if (!entities.isEmpty() && this.isEnable()) {
         String var5 = this.priority.getCurrent();
         switch (var5) {
            case "Distance":
               entities.sort(Comparator.comparingDouble(entityx -> entityx.method_5829().method_1005().method_1025(mc.field_1724.method_33571())));
               break;
            case "Health":
               entities.sort(Comparator.comparingDouble(class_1309::method_6032));
               break;
            case "Angle":
               entities.sort(Comparator.comparingDouble(entityx -> {
                  class_241 vec = RotationUtils.getRotations(entityx.method_5829().method_1005());
                  double dy = Math.abs(class_3532.method_15393(vec.field_1343 - mc.field_1724.method_36454()));
                  double dp = Math.abs(class_3532.method_15393(vec.field_1342 - mc.field_1724.method_36455()));
                  return dy + dp;
               }));
         }

         return entities.isEmpty() ? null : entities.get(0);
      } else {
         return null;
      }
   }

   private void updateTarget() {
      if (!this.isEnable()) {
         this.target = null;
      } else if (this.rotationType.is("Ukrainska rota")) {
         if (this.target == null || !this.isTrackableTarget(this.target)) {
            this.target = this.findTarget();
         }
      } else if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
      }
   }

   private boolean shouldFocusDataRotation() {
      float cooldown = mc.field_1724.method_7261(1.5F);
      float focusThreshold = Math.max(0.82F, IdealHitUtils.getAICooldown() - 0.08F);
      boolean readyByCooldown = cooldown >= focusThreshold;
      boolean fallingForCrit = !mc.field_1724.method_24828() && mc.field_1724.method_18798().field_1351 < 0.0 && mc.field_1724.field_6017 > 0.0F;
      return readyByCooldown || fallingForCrit;
   }

   private void attack() {
      this.applyWallCritPackets();
      if (this.unpressShield.isState() && mc.field_1724.method_6039()) {
         mc.field_1761.method_2897(mc.field_1724);
      }

      this.tryBreakRwWallBlockPacket();
      boolean attacked = false;
      if (this.target instanceof class_1657 player && player.method_6039() && this.breakShield.isState()) {
         attacked = this.shieldBreak(player);
      }

      if (!attacked) {
         mc.field_1761.method_2918(mc.field_1724, this.target);
      }

      if (this.rotationType.is("GrimLite")) {
         this.GrimLiteRotation.onAttack();
      }

      if (this.rotationType.is("Sloth")) {
         this.slothRotation.onAttack();
      }

      if (this.rotationType.is("SpookyTime")) {
         this.spookyTimeRotation.onAttack();
      }

      mc.field_1724.method_6104(class_1268.field_5808);
      long cooldown = 467L;
      if (this.syncTps.isState()) {
         cooldown = (long)((float)this.getTpsAdjustedCooldown(cooldown) * 1.1F);
      }

      this.cps = System.currentTimeMillis() + cooldown;
      this.ticksToAttack = 10;
      this.attackTimer.reset();
      this.firstAttack = false;
   }

   private float getSyncTpsValue() {
      if (polar.INSTANCE != null && polar.INSTANCE.tpsCalc != null) {
         float tps = polar.INSTANCE.tpsCalc.getTPS();
         return class_3532.method_15363(tps, 0.1F, 20.0F);
      } else {
         return 20.0F;
      }
   }

   private long getTpsAdjustedCooldown(long baseCooldown) {
      if (!this.syncTps.isState()) {
         return baseCooldown;
      }

      float tps = this.getSyncTpsValue();
      if (tps >= 20.0F) {
         return baseCooldown;
      }

      float multiplier = 20.0F / tps;
      float additionalFactor = 1.0F + (20.0F - tps) * 0.05F;
      long adjusted = (long)((float)baseCooldown * multiplier * additionalFactor);
      return Math.min(adjusted, 3000L);
   }

   private void tryBreakRwWallBlockPacket() {
      if (this.rwWallBypass.isState()
         && this.target != null
         && mc.field_1724 != null
         && mc.field_1687 != null
         && !mc.field_1724.method_6057(this.target)
         && mc.field_1724.field_3944 != null) {
         class_243 startVec = mc.field_1724.method_33571();
         class_243 targetPos = this.getPredictedRotationPoint(this.target, this.target.method_33571());
         class_243 direction = targetPos.method_1020(startVec);
         double distance = direction.method_1033();
         if (!(distance < 0.001)) {
            class_243 normalizedDir = direction.method_1029();

            for (double i = 0.0; i < distance; i += 0.5) {
               class_243 point = startVec.method_1019(normalizedDir.method_1021(i));
               class_2338 pos = class_2338.method_49638(point);
               if (!mc.field_1687.method_8320(pos).method_26215() && !(mc.field_1687.method_8320(pos).method_26214(mc.field_1687, pos) < 0.0F)) {
                  mc.field_1724.field_3944.method_52787(new class_2846(class_2847.field_12968, pos, class_2350.field_11036));
                  mc.field_1724.field_3944.method_52787(new class_2846(class_2847.field_12973, pos, class_2350.field_11036));
               }
            }
         }
      }
   }

   private boolean shieldBreak(class_1657 entity) {
      if (mc.field_1724 != null && mc.field_1761 != null && entity != null) {
         int axeHotbarSlot = this.findAxeHotbarSlot();
         if (axeHotbarSlot != -1) {
            this.attackWithHotbarSlot(entity, axeHotbarSlot);
            return true;
         }

         int axeInventorySlot = this.findAxeInventorySlot();
         if (axeInventorySlot == -1) {
            return false;
         }

         int selectedSlot = mc.field_1724.method_31548().field_7545;
         int containerSlot = InventoryUtils.toContainerSlot(axeInventorySlot);
         mc.field_1761.method_2906(0, containerSlot, selectedSlot, class_1713.field_7791, mc.field_1724);
         mc.field_1724.field_3944.method_52787(new class_2815(0));

         boolean var6;
         try {
            mc.field_1724.field_3944.method_52787(new class_2868(selectedSlot));
            mc.field_1761.method_2918(mc.field_1724, entity);
            var6 = true;
         } finally {
            mc.field_1761.method_2906(0, containerSlot, selectedSlot, class_1713.field_7791, mc.field_1724);
            mc.field_1724.field_3944.method_52787(new class_2815(0));
            mc.field_1724.field_3944.method_52787(new class_2868(selectedSlot));
         }

         return var6;
      } else {
         return false;
      }
   }

   private void attackWithHotbarSlot(class_1657 entity, int slot) {
      int previousSlot = mc.field_1724.method_31548().field_7545;
      if (slot != previousSlot) {
         mc.field_1724.method_31548().field_7545 = slot;
         mc.field_1724.field_3944.method_52787(new class_2868(slot));
      }

      try {
         mc.field_1761.method_2918(mc.field_1724, entity);
      } finally {
         if (slot != previousSlot) {
            mc.field_1724.method_31548().field_7545 = previousSlot;
            mc.field_1724.field_3944.method_52787(new class_2868(previousSlot));
         }
      }
   }

   private int findAxeHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7909() instanceof class_1743) {
            return i;
         }
      }

      return -1;
   }

   private int findAxeInventorySlot() {
      for (int i = 9; i < 36; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7909() instanceof class_1743) {
            return i;
         }
      }

      return -1;
   }

   private boolean isWeapon() {
      class_1792 item = mc.field_1724.method_6047().method_7909();
      return item != class_1802.field_8162
         && (
            item instanceof class_1829
               || item instanceof class_1810
               || item instanceof class_1743
               || item instanceof class_1794
               || item instanceof class_1821
               || item instanceof class_9362
               || item == class_1802.field_49814
         );
   }

   public boolean isValidTarget(class_1309 entity) {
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

      return mc.field_1724.method_33571().method_1022(nearestPoint) > this.getMaxAimRange()
         ? false
         : this.throughWalls.isState() || this.rwWallBypass.isState() || mc.field_1724.method_6057(entity);
   }

   private boolean isTrackableTarget(class_1309 entity) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && entity != null
         && entity != mc.field_1724
         && entity.method_5805()
         && !(entity.method_6032() <= 0.0F)
         && !(entity instanceof class_1531)
         && !AntiBot.checkBot(entity)) {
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

            if (polar.INSTANCE.friendStorage.isFriend(player.method_5477().getString())) {
               return false;
            }
         } else if (entity instanceof class_1588) {
            if (!this.targets.is("Mobs")) {
               return false;
            }
         } else if (!this.targets.is("Passives")) {
            return false;
         }

         float hardRange = this.getTrackingRange();
         return !(mc.field_1724.method_33571().method_1025(entity.method_5829().method_1005()) > hardRange * hardRange);
      } else {
         return false;
      }
   }

   public float getTrackingRange() {
      return this.getEffectiveRange() + this.aimRange.getValue().floatValue() + 3.0F;
   }

   private boolean shouldAttack() {
      if (mc.field_1724.method_7261(1.5F) < IdealHitUtils.getAICooldown()) {
         return false;
      }

      class_3966 result = this.getAttackRaycastResult();
      boolean aimOnTarget = this.isCurrentAimOnTarget();
      if (this.raycast.isState() && !this.isUsingRwWallBypass() && !aimOnTarget) {
         return false;
      }

      if (this.isNeuroRotation() && !this.isUsingRwWallBypass() && !this.isDataAimReady(result, aimOnTarget)) {
         return false;
      }

      if (!mc.field_1724.method_6128() || !this.target.method_6128() && !ElytraTarget.INSTANCE.isNonGlidingTargetingActive()) {
         double distanceCheck = mc.field_1724.method_33571().method_1022(this.target.method_5829().method_1005());
         class_243 checkPoint = distanceCheck > 3.0 ? BestPoint.getNearestPoint(this.target) : this.target.method_5829().method_1005();
         if (checkPoint == null) {
            checkPoint = MultipointUtils.getClosestPoint(this.target);
         }

         return mc.field_1724.method_33571().method_1022(checkPoint) > this.getEffectiveRange()
            ? false
            : this.canWallCrit() || IdealHitUtils.canCritical(this.target);
      } else {
         ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
         class_238 targetBox = this.target.method_5829();
         class_243 eyePos = mc.field_1724.method_33571();
         class_243 hitPoint = new class_243(
            class_3532.method_15350(eyePos.field_1352, targetBox.field_1323, targetBox.field_1320),
            class_3532.method_15350(eyePos.field_1351, targetBox.field_1322, targetBox.field_1325),
            class_3532.method_15350(eyePos.field_1350, targetBox.field_1321, targetBox.field_1324)
         );
         double currentDistance = mc.field_1724.method_33571().method_1022(hitPoint);
         return currentDistance >= 1.15
            && currentDistance <= this.getEffectiveRange()
            && (elytraTarget == null || !elytraTarget.isPredictionActive() || elytraTarget.canCriticalDuringChase());
      }
   }

   private boolean isDataAimReady(class_3966 result, boolean aimOnTarget) {
      float yawDiff = Math.abs(class_3532.method_15393(this.targetRotations.field_1343 - mc.field_1724.method_36454()));
      float pitchDiff = Math.abs(this.targetRotations.field_1342 - mc.field_1724.method_36455());
      boolean onTarget = mc.field_1724.method_6128() && this.target != null && this.target.method_6128()
         ? aimOnTarget
         : result != null && result.method_17782() == this.target;
      return yawDiff <= 1.15F && pitchDiff <= 0.9F && onTarget;
   }

   private boolean isNeuroRotation() {
      return this.rotationType.is("Neuro");
   }

   public boolean isAboveWater() {
      class_2338 pos = class_2338.method_49638(mc.field_1724.method_19538().method_1031(0.0, -0.4, 0.0));
      return !mc.field_1724.method_5869() && mc.field_1687.method_8320(pos).method_27852(class_2246.field_10382);
   }

   public float getAttackCooldown() {
      return class_3532.method_15363(((ILivingEntity)mc.field_1724).getLastAttackedTicks() / this.getAttackCooldownProgressPerTick(), 0.0F, 1.0F);
   }

   public float getAttackCooldownProgressPerTick() {
      return (float)(1.0 / mc.field_1724.method_45325(class_5134.field_23723) * 20.0);
   }

   public float getMaxAimRange() {
      return mc.field_1724.method_6128() ? this.elytraAimRange.getValue().floatValue() : this.getEffectiveRange() + this.aimRange.getValue().floatValue();
   }

   private float getEffectiveRange() {
      float base = this.range.getValue().floatValue();
      if (AirStuck.INSTANCE.isEnable() && AirStuck.INSTANCE.extraRangeEnabled.isState()) {
         base += AirStuck.INSTANCE.extraRange.getValue().floatValue();
      }

      return base;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (RotationStorage.instance != null) {
         RotationStorage.instance.stopRotation();
      }

      this.slothRotation.reset();
      this.GrimLiteRotation.reset();
      this.spookyTimeRotation.reset();
      this.ukrainskaRota.reset();
      this.gufnoRota.reset();
      this.polarRota.reset();
      this.izraelskaRota.reset();
      if (this.target != null) {
         this.backTimer.reset();
      }

      this.target = null;
      this.dataSystem.resetState();
      this.lastDataTarget = null;
      this.needSprintReset = false;
      this.sprintResetDone = false;
      this.sprintResetTicks = 0;
      this.ticksToAttack = 0;
      this.resetBypassAttack();
      this.firstAttack = true;
      this.lastTargetRotation = null;
      this.targetLostTime = 0L;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.slothRotation.reset();
      this.GrimLiteRotation.reset();
      this.spookyTimeRotation.reset();
      this.polarRota.reset();
      this.izraelskaRota.reset();
      this.dataSystem.resetState();
      this.lastDataTarget = null;
      this.needSprintReset = false;
      this.sprintResetDone = false;
      this.sprintResetTicks = 0;
      this.ticksToAttack = 0;
      this.resetBypassAttack();
      this.firstAttack = true;
      this.lastTargetRotation = null;
      this.targetLostTime = 0L;
      if (mc.field_1724 != null) {
         this.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
      }
   }

   private void resetBypassAttack() {
      this.bypassAttackAge = -1;
      this.bypassAttackQueued = false;
   }

   public boolean isFirstAttack() {
      return this.firstAttack;
   }

   public float getNormalizedAttackCooldown() {
      return this.getAttackCooldown();
   }

   public int getWhiteRiseTicksToAttack() {
      return this.ticksToAttack;
   }

   public class_1309 getTarget() {
      return this.target;
   }

   public class_241 getCurrentRotations() {
      return this.currentRotations;
   }

   public class_241 getTargetRotations() {
      return this.targetRotations;
   }

   public void setTargetRotations(class_241 rot) {
      this.targetRotations = rot;
   }

   public void setCurrentRotations(class_241 rot) {
      this.currentRotations = rot;
   }

   public NeuroAuraStorage getDataSystem() {
      return this.dataSystem;
   }

   public TimerUtils getAttackTimer() {
      return this.attackTimer;
   }

   public boolean isNeedSprintReset() {
      return this.needSprintReset;
   }
}
