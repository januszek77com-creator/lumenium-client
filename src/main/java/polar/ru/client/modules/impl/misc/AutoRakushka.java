package polar.ru.client.modules.impl.misc;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_2350.class_2353;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoRakushka extends Module {
   public static final AutoRakushka INSTANCE = new AutoRakushka();
   private static final class_2338[] TARGETS = new class_2338[]{
      new class_2338(65, 60, -10),
      new class_2338(69, 59, -1),
      new class_2338(79, 58, 34),
      new class_2338(98, 58, 42),
      new class_2338(123, 59, 26),
      new class_2338(91, 58, 18),
      new class_2338(95, 58, -8),
      new class_2338(125, 61, -1),
      new class_2338(115, 59, -37),
      new class_2338(85, 59, -41),
      new class_2338(100, 59, -64),
      new class_2338(116, 59, -71)
   };
   private final FloatSetting flightSpeed = new FloatSetting("Speed", 0.45F, 0.1F, 1.5F, 0.05F);
   private final FloatSetting flightHeight = new FloatSetting("Height", 3.0F, 1.0F, 8.0F, 0.5F);
   private final Set<class_2338> completedTargets = new HashSet<>();
   private int targetIndex;
   private class_2338 landingPos;
   private boolean breakingTarget;
   private boolean flightKeysPressed;
   private int postBreakRiseTicks;

   private AutoRakushka() {
      super("AutoRakushka", "Fixed head route", Module.ModuleCategory.MISC);
      this.addSettings(this.flightSpeed, this.flightHeight);
   }

   @Override
   public void onEnable() {
      this.targetIndex = 0;
      this.landingPos = null;
      this.breakingTarget = false;
      this.flightKeysPressed = false;
      this.postBreakRiseTicks = 0;
      this.completedTargets.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      if (mc.field_1724 != null) {
         mc.field_1724.method_18799(class_243.field_1353);
      }

      this.releaseFlightKeys();
      if (this.breakingTarget && mc.field_1761 != null) {
         mc.field_1761.method_2925();
      }

      this.breakingTarget = false;
      this.landingPos = null;
      this.postBreakRiseTicks = 0;
      this.completedTargets.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.method_1562() != null) {
         if (this.targetIndex >= TARGETS.length) {
            if (this.breakingTarget && mc.field_1761 != null) {
               mc.field_1761.method_2925();
               this.breakingTarget = false;
            }

            this.releaseFlightKeys();
         } else {
            class_2338 target = TARGETS[this.targetIndex];
            double targetDistanceSq = mc.field_1724.method_5707(target.method_46558());
            if (!this.isHead(target)) {
               this.completeTarget(target);
            } else if (mc.field_1724.method_31549().field_7479) {
               if (this.postBreakRiseTicks > 0) {
                  this.riseAfterBreak();
                  this.postBreakRiseTicks--;
               } else {
                  boolean aligned = this.flyToTarget(target);
                  boolean canMine = this.isHead(target)
                     && this.horizontalDistanceSqTo(target) <= 9.0
                     && mc.field_1724.method_23318() >= target.method_10264() + 1.2
                     && mc.field_1724.method_33571().method_1025(target.method_46558()) <= 25.0;
                  if (canMine && mc.field_1761 != null) {
                     this.releaseFlightKeys();
                     mc.field_1724.method_18800(mc.field_1724.method_18798().field_1352 * 0.2, 0.0, mc.field_1724.method_18798().field_1350 * 0.2);
                     this.lookAt(target.method_46558());
                     class_2350 side = this.getBreakSide(target);
                     if (!this.breakingTarget) {
                        this.breakingTarget = mc.field_1761.method_2910(target, side);
                     }

                     mc.field_1761.method_2902(target, side);
                     mc.field_1724.method_6104(class_1268.field_5808);
                  } else {
                     if (this.breakingTarget && mc.field_1761 != null) {
                        mc.field_1761.method_2925();
                        this.breakingTarget = false;
                     }

                     if (aligned && !this.isHead(target)) {
                        this.completeTarget(target);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean flyToTarget(class_2338 target) {
      class_243 playerPos = mc.field_1724.method_19538();
      class_243 destination = this.getFlightDestination(target, playerPos);
      class_243 delta = destination.method_1020(playerPos);
      double horizontalSq = delta.field_1352 * delta.field_1352 + delta.field_1350 * delta.field_1350;
      boolean horizontalClose = horizontalSq < 1.44;
      boolean nearTarget = this.horizontalDistanceSqTo(target) <= 9.0;
      boolean descendAtTarget = horizontalClose && delta.field_1351 < -0.2;
      this.face(destination);
      if (!descendAtTarget && delta.field_1351 > 0.45) {
         this.boostUpward(delta.field_1351);
      }

      this.setFlightKeys(!descendAtTarget && !nearTarget, delta.field_1351);
      return horizontalClose && Math.abs(delta.field_1351) < 0.8;
   }

   private void completeTarget(class_2338 target) {
      this.completedTargets.add(target.method_10062());
      this.targetIndex++;
      this.landingPos = null;
      this.breakingTarget = false;
      this.releaseFlightKeys();
      this.postBreakRiseTicks = 12;
   }

   private class_2338 findLandingPos(class_2338 target) {
      class_2338 best = null;
      double bestDistance = Double.MAX_VALUE;

      for (int radius = 1; radius <= 3; radius++) {
         for (class_2350 direction : class_2353.field_11062) {
            class_2338 candidate = target.method_10079(direction, radius);
            if (this.isSafeLanding(candidate)) {
               double distance = mc.field_1724.method_5707(candidate.method_46558());
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = candidate;
               }
            }
         }
      }

      return best;
   }

   private boolean isSafeLanding(class_2338 pos) {
      return mc.field_1687.method_8320(pos).method_26220(mc.field_1687, pos).method_1110()
         && mc.field_1687.method_8320(pos.method_10084()).method_26220(mc.field_1687, pos.method_10084()).method_1110()
         && !mc.field_1687.method_8320(pos.method_10074()).method_26220(mc.field_1687, pos.method_10074()).method_1110();
   }

   private class_2350 getBreakSide(class_2338 pos) {
      return class_2350.field_11036;
   }

   private boolean isHead(class_2338 pos) {
      class_2248 block = mc.field_1687.method_8320(pos).method_26204();
      return block == class_2246.field_10432 || block == class_2246.field_10208;
   }

   private void lookAt(class_243 pos) {
      class_243 eye = mc.field_1724.method_33571();
      double dx = pos.field_1352 - eye.field_1352;
      double dy = pos.field_1351 - eye.field_1351;
      double dz = pos.field_1350 - eye.field_1350;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      mc.field_1724.method_36456((float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
      mc.field_1724.method_36457((float)(-Math.toDegrees(Math.atan2(dy, horizontal))));
   }

   private class_243 getFlightDestination(class_2338 target, class_243 playerPos) {
      double hoverY = this.findHoverY(target);
      class_243 base = new class_243(target.method_10263() + 0.5, hoverY, target.method_10260() + 0.5);
      if (this.horizontalDistanceSqTo(target) > 9.0 && this.hasPathCollision(playerPos, base)) {
         base = new class_243(base.field_1352, Math.max(base.field_1351, playerPos.field_1351 + 2.0), base.field_1350);
      }

      return base;
   }

   private double findHoverY(class_2338 target) {
      for (int y = target.method_10264() + 2; y <= target.method_10264() + 8; y++) {
         class_2338 pos = new class_2338(target.method_10263(), y, target.method_10260());
         if (this.isHoverSpace(pos)) {
            return y + 0.5;
         }
      }

      return target.method_10264() + 8.5;
   }

   private double horizontalDistanceSqTo(class_2338 pos) {
      double dx = mc.field_1724.method_23317() - (pos.method_10263() + 0.5);
      double dz = mc.field_1724.method_23321() - (pos.method_10260() + 0.5);
      return dx * dx + dz * dz;
   }

   private boolean isHoverSpace(class_2338 pos) {
      return mc.field_1687.method_8320(pos).method_26220(mc.field_1687, pos).method_1110()
         && mc.field_1687.method_8320(pos.method_10084()).method_26220(mc.field_1687, pos.method_10084()).method_1110();
   }

   private boolean hasPathCollision(class_243 from, class_243 to) {
      int samples = Math.max(6, (int)Math.ceil(from.method_1022(to) * 2.0));

      for (int i = 1; i <= samples; i++) {
         double t = (double)i / samples;
         double x = from.field_1352 + (to.field_1352 - from.field_1352) * t;
         double y = from.field_1351 + (to.field_1351 - from.field_1351) * t;
         double z = from.field_1350 + (to.field_1350 - from.field_1350) * t;
         class_2338 pos = class_2338.method_49637(x, y, z);
         if (!mc.field_1687.method_8320(pos).method_26220(mc.field_1687, pos).method_1110()) {
            return true;
         }

         if (!mc.field_1687.method_8320(pos.method_10084()).method_26220(mc.field_1687, pos.method_10084()).method_1110()) {
            return true;
         }
      }

      return false;
   }

   private void face(class_243 pos) {
      class_243 eye = mc.field_1724.method_33571();
      double dx = pos.field_1352 - eye.field_1352;
      double dz = pos.field_1350 - eye.field_1350;
      mc.field_1724.method_36456((float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
   }

   private void setFlightKeys(boolean forward, double verticalDelta) {
      this.setKey(mc.field_1690.field_1894, forward);
      this.setKey(mc.field_1690.field_1881, false);
      this.setKey(mc.field_1690.field_1913, false);
      this.setKey(mc.field_1690.field_1849, false);
      this.setKey(mc.field_1690.field_1832, verticalDelta < -0.2);
      this.setKey(mc.field_1690.field_1903, false);
      this.flightKeysPressed = forward || verticalDelta < -0.2;
   }

   private void riseAfterBreak() {
      this.releaseFlightKeys();
      class_243 velocity = mc.field_1724.method_18798();
      mc.field_1724.method_18800(velocity.field_1352 * 0.35, Math.max(velocity.field_1351, 0.28), velocity.field_1350 * 0.35);
   }

   private void boostUpward(double deltaY) {
      class_243 velocity = mc.field_1724.method_18798();
      double rise = Math.min(0.3, Math.max(0.12, deltaY * 0.08));
      mc.field_1724.method_18800(velocity.field_1352, Math.max(velocity.field_1351, rise), velocity.field_1350);
   }

   private void releaseFlightKeys() {
      if (this.flightKeysPressed) {
         this.releaseHorizontalKeys();
         this.setKey(mc.field_1690.field_1903, false);
         this.setKey(mc.field_1690.field_1832, false);
         this.flightKeysPressed = false;
      }
   }

   private void releaseHorizontalKeys() {
      this.setKey(mc.field_1690.field_1894, false);
      this.setKey(mc.field_1690.field_1881, false);
      this.setKey(mc.field_1690.field_1913, false);
      this.setKey(mc.field_1690.field_1849, false);
   }

   private void setKey(class_304 key, boolean pressed) {
      if (key.method_1434() != pressed) {
         key.method_23481(pressed);
      }
   }
}
