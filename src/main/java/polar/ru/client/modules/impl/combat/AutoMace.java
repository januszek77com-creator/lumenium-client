package polar.ru.client.modules.impl.combat;

import java.util.Optional;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.extra.HardenUtil;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoMace extends Module {
   public static final AutoMace INSTANCE = new AutoMace();
   private final FloatSetting fallHeight = new FloatSetting("Fall Height", 1.5F, 1.0F, 10.0F, 0.5F);
   private final BooleanSetting always = new BooleanSetting("Always", false);
   private final FloatSetting hitRange = new FloatSetting("Hit Range", 2.5F, 1.0F, 5.0F, 0.1F);
   private final FloatSetting maxGap = new FloatSetting("Max Gap", 3.0F, 1.0F, 6.0F, 0.5F);
   private final BooleanSetting lateHit = new BooleanSetting("Late Hit", false);
   private final BooleanSetting keepItem = new BooleanSetting("Keep Item", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);
   private int hitCooldown = 1;
   private int returnSlot = -1;
   private int returnDelay = 0;
   private int aimTicks = 0;
   private boolean boosting = false;
   private double cachedBoost = 0.6;
   private int cachedBoostKey = 0;

   private AutoMace() {
      super(
         "AutoMace",
         "Takes the mace into your hand when you fall onto an enemy, smashes them for maximum fall damage, then returns to the slot you held before",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.fallHeight, this.hitRange, this.maxGap, this.lateHit, this.keepItem, this.rotate, this.playersOnly);
   }

   @Override
   public void onDisable() {
      this.hitCooldown = 0;
      this.aimTicks = 0;
      this.boosting = false;
      this.restoreSlot();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.hitCooldown > 0) {
         this.hitCooldown--;
      }

      if (this.returnDelay > 0) {
         this.returnDelay--;
         if (this.returnDelay == 0) {
            this.restoreSlot();
         }
      }

      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && mc.method_1562() != null) {
         boolean fallingReady = !mc.field_1724.method_24828()
            && !mc.field_1724.method_6128()
            && mc.field_1724.method_18798().field_1351 < 0.0
            && mc.field_1724.field_6017 >= this.fallHeight.getValue().floatValue();
         if (!fallingReady) {
            if (true) {
               this.aimTicks = 0;
               this.boosting = false;
               return;
            }

            if (mc.field_1724.method_24828()) {
               this.boosting = false;
            }

            if (this.findTargetBelow() == null) {
               this.aimTicks = 0;
               return;
            }

            this.boostForSmash();
            return;
         }

         class_1309 target = this.findTargetBelow();
         if (target != null) {
            if (this.rotate.isState()) {
               if (this.isServerRotationHitValid(target)) {
                  this.attack(target);
                  this.aimTicks = 0;
               } else {
                  this.rotateTo(this.aimPointFor(target));
                  this.aimTicks++;
               }

               return;
            }

            double gap = mc.field_1724.method_23318() - target.method_5829().field_1325;
            if (this.lateHit.isState() && gap > 1.25 && gap + mc.field_1724.method_18798().field_1351 * 2.0 > 0.35) {
               return;
            }

            this.attack(target);
         }
      }
   }

   private boolean isServerRotationHitValid(class_1309 target) {
      class_238 box = target.method_5829().method_1014(0.25);
      class_243 eye = mc.field_1724.method_33571();
      float yawRad = mc.field_1724.method_36454() * (float) (Math.PI / 180.0);
      float pitchRad = mc.field_1724.method_36455() * (float) (Math.PI / 180.0);
      class_243 direction = new class_243(
         -class_3532.method_15374(yawRad) * class_3532.method_15362(pitchRad),
         -class_3532.method_15374(pitchRad),
         class_3532.method_15362(yawRad) * class_3532.method_15362(pitchRad)
      );
      Optional<class_243> hit = box.method_992(eye, eye.method_1019(direction.method_1021(6.0)));
      return (boolean)(hit.isEmpty()
         ? Math.min(this.aimTicks >> 1, 1) & (int)Math.max(Math.signum(3.0001 - target.method_5829().method_1005().method_1022(eye)), 0.0)
         : hit.get().method_1022(eye) <= 3.0);
   }

   private class_243 aimPointFor(class_1309 target) {
      class_238 box = target.method_5829();
      double eyeY = mc.field_1724.method_33571().field_1351;
      double aimY = eyeY >= box.field_1325 ? box.field_1325 : box.method_1005().field_1351;
      return new class_243(box.method_1005().field_1352, aimY, box.method_1005().field_1350);
   }

   private class_1309 findTargetBelow() {
      class_1309 best = null;
      double bestH = Double.MAX_VALUE;
      double range = this.hitRange.getValue().floatValue();
      double gapLimit = this.maxGap.getValue().floatValue();
      class_238 searchBox = new class_238(
         mc.field_1724.method_23317() - (range + 8.0),
         mc.field_1724.method_23318() - gapLimit - 0.5,
         mc.field_1724.method_23321() - (range + 8.0),
         mc.field_1724.method_23317() + (range + 8.0),
         mc.field_1724.method_23318() + 1.0,
         mc.field_1724.method_23321() + (range + 8.0)
      );

      for (class_1309 living : mc.field_1687
         .method_8390(
            class_1309.class,
            searchBox,
            candidate -> candidate != mc.field_1724
               && candidate.method_5805()
               && !(candidate.method_6032() <= 0.0F)
               && !(candidate instanceof class_1531)
               && !GhostRenderUtils.isGhostEntity(candidate)
               && (!this.playersOnly.isState() || candidate instanceof class_1657)
               && !polar.INSTANCE.friendStorage.isFriend(candidate.method_5477().getString())
         )) {
         double topY = living.method_5829().field_1325;
         if (!(topY > mc.field_1724.method_23318() + 1.0)) {
            double gap = mc.field_1724.method_23318() - topY;
            if (!(gap > gapLimit)) {
               double dx = mc.field_1724.method_23317() - living.method_23317();
               double dz = mc.field_1724.method_23321() - living.method_23321();
               double h = Math.sqrt(dx * dx + dz * dz);
               if (h <= range + living.method_17681() * 0.5 && h < bestH) {
                  bestH = h;
                  best = living;
               }
            }
         }
      }

      return best;
   }

   private void rotateTo(class_243 target) {
      Rotation angle = RotationUtils.fromVec3d(target.method_1020(mc.field_1724.method_33571()));
      RotationStorage.update(angle, 180.0F, 180.0F, 180.0F, 180.0F, 0, 2, false);
   }

   private void attack(class_1309 target) {
      if (!HardenUtil.maceBlocked()) {
         if (!(mc.field_1724.method_7261(0.5F) < 0.9F)) {
            if (mc.field_1724.method_6047().method_31574(class_1802.field_49814)) {
               this.doAttack(target);
            } else {
               int maceSlot = this.findMaceSlot();
               if (maceSlot != -1) {
                  int current = mc.field_1724.method_31548().field_7545;
                  mc.field_1724.method_31548().field_7545 = maceSlot;
                  this.doAttack(target);
                  if (maceSlot != current) {
                     this.returnSlot = current;
                     this.returnDelay = 2;
                  }
               }
            }
         }
      }
   }

   private void restoreSlot() {
      if (this.returnSlot != -1 && this.keepItem.isState() && mc.field_1724 != null && mc.method_1562() != null) {
         mc.field_1724.method_31548().field_7545 = this.returnSlot;
      }

      this.returnSlot = -1;
      this.returnDelay = 0;
   }

   private void doAttack(class_1309 target) {
      mc.field_1761.method_2918(mc.field_1724, target);
      mc.field_1724.method_6104(class_1268.field_5808);
      this.hitCooldown = HardenUtil.maceCooldown();
      this.boosting = false;
   }

   private void boostForSmash() {
      if (!mc.field_1724.method_6128()
         && (
            mc.field_1724.method_24828()
               || !this.boosting && mc.field_1724.method_18798().field_1351 <= 0.0 && mc.field_1724.field_6017 < this.fallHeight.getValue().floatValue()
         )) {
         this.boosting = true;
         double v = this.boostVelocity(this.fallHeight.getValue().floatValue() + 0.6F);
         class_243 vel = mc.field_1724.method_18798();
         mc.field_1724.method_18800(vel.field_1352, v, vel.field_1350);
      }
   }

   private double boostVelocity(float targetHeight) {
      int key = Float.floatToIntBits(targetHeight);
      if (this.cachedBoostKey != key) {
         double lo = 0.2;
         double hi = 1.4;

         for (int i = 0; i < 24; i++) {
            double mid = (lo + hi) * 0.5;
            if (this.simulatePeak(mid) < targetHeight) {
               lo = mid;
            } else {
               hi = mid;
            }
         }

         this.cachedBoost = (lo + hi) * 0.5;
         this.cachedBoostKey = key;
      }

      return this.cachedBoost;
   }

   private double simulatePeak(double v0) {
      double y = 0.0;
      double v = v0;
      int guard = 0;

      while (v > 0.0 && guard++ < 400) {
         v = (v - 0.08) * 0.98;
         if (v > 0.0) {
            y += v;
         }
      }

      return y;
   }

   private int findMaceSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_31574(class_1802.field_49814)) {
            return i;
         }
      }

      return -1;
   }
}
