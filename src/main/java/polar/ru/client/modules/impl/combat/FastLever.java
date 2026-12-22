package polar.ru.client.modules.impl.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class FastLever extends Module {
   public static FastLever INSTANCE = new FastLever();
   private final FloatSetting speed = new FloatSetting("Speed", 100.0F, 0.0F, 100.0F, 1.0F);
   private int cooldown = 0;
   private boolean isRotating = false;
   private float rotYaw = 0.0F;
   private float rotPitch = 0.0F;
   private long lastRotateMs = 0L;
   private static final int ROTATE_MS = 80;
   private final Map<class_2338, Long> friendlyFluid = new HashMap<>();
   private final Set<class_2338> ownedFluid = new HashSet<>();
   private final Set<class_2338> lastSources = new HashSet<>();
   private long lastSelfPlaceMs = 0L;
   private class_2338 lastSelfPlacePos = null;
   private static final long SELF_WINDOW_MS = 2000L;
   private static final int SELF_RADIUS = 2;
   private static final long FRIENDLY_PROPAGATE_MS = 10000L;
   private static final long FRIENDLY_GRACE_MS = 2500L;
   private boolean lastUsePressed = false;

   private FastLever() {
      super("FastLever", "Quickly removes water/lava with a lever", Module.ModuleCategory.MISC);
      this.addSettings(this.speed);
   }

   @Override
   public void onDisable() {
      this.reset();
      this.lastUsePressed = false;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.noteOwnFluidPlace();
         if (this.cooldown > 0 && --this.cooldown == 0) {
            this.stopRotation();
         }

         this.updateFriendlySources();
         if (this.isHoldingAnyBucket(mc.field_1724)) {
            if (this.cooldown == 0) {
               this.stopRotation();
            }
         } else if (mc.field_1755 != null) {
            if (this.cooldown == 0) {
               this.stopRotation();
            }
         } else if (this.cooldown <= 0) {
            if (!this.hasLever(mc.field_1724)) {
               this.stopRotation();
            } else if (this.shouldYieldToFriendlyWater()) {
               this.stopRotation();
            } else if (!this.isOpponentWithBucketNearby()) {
               this.stopRotation();
            } else {
               class_2338 targetPos = this.findFluidTarget();
               if (targetPos != null) {
                  this.executeAction(targetPos);
               } else {
                  this.stopRotation();
               }
            }
         }
      } else {
         this.reset();
      }
   }

   private void noteOwnFluidPlace() {
      boolean usePressed = mc.field_1690.field_1904.method_1434();
      if (usePressed
         && !this.lastUsePressed
         && (mc.field_1724.method_6047().method_31574(class_1802.field_8705) || mc.field_1724.method_6047().method_31574(class_1802.field_8187))
         && mc.field_1765 instanceof class_3965 hit) {
         class_2338 placed = hit.method_17777().method_10093(hit.method_17780());
         long now = System.currentTimeMillis();
         this.friendlyFluid.put(placed, now);
         this.ownedFluid.add(placed);
         this.friendlyFluid.put(hit.method_17777(), now);
         this.ownedFluid.add(hit.method_17777());
         this.lastSelfPlaceMs = now;
         this.lastSelfPlacePos = placed;
      }

      this.lastUsePressed = usePressed;
   }

   private void reset() {
      this.stopRotation();
      this.cooldown = 0;
   }

   private void stopRotation() {
      if (this.isRotating) {
         this.isRotating = false;
         this.lastRotateMs = 0L;
      }
   }

   private boolean hasLever(class_1657 player) {
      if (player.method_6079().method_31574(class_1802.field_8865)) {
         return true;
      }

      for (int i = 0; i < 9; i++) {
         if (player.method_31548().method_5438(i).method_31574(class_1802.field_8865)) {
            return true;
         }
      }

      return false;
   }

   private boolean isOpponentWithBucketNearby() {
      for (class_1657 player : mc.field_1687.method_18456()) {
         String name = player.method_5477().getString().toLowerCase();
         if (player != mc.field_1724
            && !polar.INSTANCE.friendStorage.isFriend(name)
            && !(mc.field_1724.method_5858(player) > 25.0)
            && this.isHoldingAnyBucket(player)) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldYieldToFriendlyWater() {
      for (class_1657 player : mc.field_1687.method_18456()) {
         String name = player.method_5477().getString().toLowerCase();
         if (player != null
            && player != mc.field_1724
            && polar.INSTANCE.friendStorage.isFriend(name)
            && !(mc.field_1724.method_5858(player) > 25.0)
            && this.isHoldingAnyBucket(player)) {
            return true;
         }
      }

      return false;
   }

   private boolean isHoldingAnyBucket(class_1657 player) {
      return player.method_6047().method_31574(class_1802.field_8550)
         || player.method_6047().method_31574(class_1802.field_8705)
         || player.method_6047().method_31574(class_1802.field_8187)
         || player.method_6079().method_31574(class_1802.field_8550)
         || player.method_6079().method_31574(class_1802.field_8705)
         || player.method_6079().method_31574(class_1802.field_8187);
   }

   private class_2338 findFluidTarget() {
      class_2338 pPos = mc.field_1724.method_24515();
      class_2338 best = null;
      double bestDist = Double.MAX_VALUE;

      for (class_2338 pos : class_2338.method_10097(pPos.method_10069(-5, -3, -5), pPos.method_10069(5, 3, 5))) {
         if (this.isFreeFluidSource(pos) && !this.isFriendlyFluid(pos)) {
            double dist = mc.field_1724.method_33571().method_1022(class_243.method_24954(pos));
            if (!(dist > 20.25) && this.canSee(pos) && dist < bestDist) {
               bestDist = dist;
               best = pos.method_10062();
            }
         }
      }

      return best;
   }

   private boolean canSee(class_2338 pos) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 targetPos = class_243.method_24954(pos);
      class_3965 result = mc.field_1687.method_17742(new class_3959(eyePos, targetPos, class_3960.field_17559, class_242.field_1348, mc.field_1724));
      return result.method_17783() == class_240.field_1333 || result.method_17777().equals(pos);
   }

   private void executeAction(class_2338 fluidPos) {
      class_2338 solidPos = this.findAdjacentSolidBlock(fluidPos);
      if (solidPos != null
         && !(mc.field_1724.method_33571().method_1022(class_243.method_24954(solidPos)) > 20.25)
         && this.canSee(solidPos)
         && this.updateRotation(solidPos)) {
         class_3965 hit = this.raycastToBlock(solidPos);
         if (hit == null) {
            this.stopRotation();
            return;
         }

         this.performAction(hit);
      }
   }

   private void performAction(class_3965 bhr) {
      if (mc.field_1761 != null) {
         class_1268 hand = mc.field_1724.method_6079().method_31574(class_1802.field_8865) ? class_1268.field_5810 : class_1268.field_5808;
         if (hand == class_1268.field_5808) {
            int slot = this.findLeverSlot();
            if (slot == -1) {
               return;
            }

            mc.field_1724.method_31548().field_7545 = slot;
         }

         mc.field_1761.method_2896(mc.field_1724, hand, bhr);
         mc.field_1724.method_6104(hand);
         this.cooldown = this.computeCooldown();
      }
   }

   private int findLeverSlot() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_31574(class_1802.field_8865)) {
            return i;
         }
      }

      return -1;
   }

   private class_2338 findAdjacentSolidBlock(class_2338 pos) {
      if (this.hasBlockAboveHead()) {
         class_2338 down = this.findSolidNeighbor(pos, new class_2350[]{class_2350.field_11033});
         if (down != null) {
            return down;
         }

         class_2338 side = this.findSolidNeighbor(
            pos, new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034}
         );
         if (side != null) {
            return side;
         }

         class_2338 up = this.findSolidNeighbor(pos, new class_2350[]{class_2350.field_11036});
         return up != null ? up : null;
      } else {
         for (class_2350 d : class_2350.values()) {
            class_2338 neighbor = pos.method_10093(d);
            if (mc.field_1687.method_8320(neighbor).method_26212(mc.field_1687, neighbor)) {
               return neighbor;
            }
         }

         return null;
      }
   }

   private class_2338 findSolidNeighbor(class_2338 pos, class_2350[] dirs) {
      for (class_2350 d : dirs) {
         class_2338 neighbor = pos.method_10093(d);
         if (mc.field_1687.method_8320(neighbor).method_26212(mc.field_1687, neighbor)) {
            return neighbor;
         }
      }

      return null;
   }

   private boolean hasBlockAboveHead() {
      class_2338 above = mc.field_1724.method_24515().method_10084().method_10084();
      return mc.field_1687.method_8320(above).method_26212(mc.field_1687, above);
   }

   private boolean isFriendlyFluid(class_2338 pos) {
      return this.ownedFluid.contains(pos) || this.friendlyFluid.containsKey(pos);
   }

   private void updateFriendlySources() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         class_2338 pPos = mc.field_1724.method_24515();
         HashSet current = new HashSet();

         for (class_2338 pos : class_2338.method_10097(pPos.method_10069(-5, -3, -5), pPos.method_10069(5, 3, 5))) {
            if (this.isFreeFluidSource(pos)) {
               class_2338 bp = pos.method_10062();
               current.add(bp);
               if (!this.lastSources.contains(bp) && this.isLikelyFriendPlaced(bp)) {
                  this.friendlyFluid.put(bp, now);
                  this.ownedFluid.add(bp);
               } else if (!this.lastSources.contains(bp) && this.isLikelySelfPlaced(bp, now)) {
                  this.friendlyFluid.put(bp, now);
                  this.ownedFluid.add(bp);
               } else if (!this.lastSources.contains(bp) && this.isAdjacentToRecentFriendly(bp, now)) {
                  this.friendlyFluid.put(bp, now);
               }
            }
         }

         this.lastSources.clear();
         this.lastSources.addAll(current);
         this.pruneFriendlyFluid();
      } else {
         this.friendlyFluid.clear();
         this.ownedFluid.clear();
         this.lastSources.clear();
      }
   }

   private boolean isLikelySelfPlaced(class_2338 pos, long now) {
      if (this.lastSelfPlacePos == null) {
         return false;
      } else {
         return now - this.lastSelfPlaceMs > 2000L ? false : this.lastSelfPlacePos.method_10262(pos) <= 4.0;
      }
   }

   private boolean isAdjacentToRecentFriendly(class_2338 pos, long now) {
      for (class_2350 d : class_2350.values()) {
         class_2338 n = pos.method_10093(d);
         if (this.ownedFluid.contains(n)) {
            return true;
         }

         Long t = this.friendlyFluid.get(n);
         if (t != null && now - t <= 10000L) {
            return true;
         }
      }

      return false;
   }

   private boolean isLikelyFriendPlaced(class_2338 pos) {
      class_243 center = class_243.method_24954(pos);

      for (class_1657 player : mc.field_1687.method_18456()) {
         String name = player.method_5477().getString().toLowerCase();
         if (player != null
            && player != mc.field_1724
            && polar.INSTANCE.friendStorage.isFriend(name)
            && !(player.method_5707(center) > 49.0)
            && this.isHoldingAnyBucket(player)) {
            return true;
         }
      }

      return false;
   }

   private void pruneFriendlyFluid() {
      if (mc.field_1687 != null) {
         long now = System.currentTimeMillis();
         Iterator<Entry<class_2338, Long>> it = this.friendlyFluid.entrySet().iterator();

         while (it.hasNext()) {
            Entry<class_2338, Long> e = it.next();
            if (!this.isFreeFluidSource(e.getKey()) && now - e.getValue() > 2500L) {
               it.remove();
            }
         }

         Iterator<class_2338> itOwned = this.ownedFluid.iterator();

         while (itOwned.hasNext()) {
            class_2338 pos = itOwned.next();
            Long t;
            if (!this.isFreeFluidSource(pos) && ((t = this.friendlyFluid.get(pos)) == null || now - t > 2500L)) {
               itOwned.remove();
            }
         }
      }
   }

   private boolean isFreeFluidSource(class_2338 pos) {
      if (mc.field_1687 != null && pos != null) {
         class_3610 fluid = mc.field_1687.method_8316(pos);
         return (fluid.method_15772() == class_3612.field_15910 || fluid.method_15772() == class_3612.field_15908) && fluid.method_15771()
            ? !this.isWaterlogged(mc.field_1687.method_8320(pos))
            : false;
      } else {
         return false;
      }
   }

   private boolean isWaterlogged(class_2680 state) {
      return state != null && state.method_28498(class_2741.field_12508) && (Boolean)state.method_11654(class_2741.field_12508);
   }

   private class_3965 raycastToBlock(class_2338 pos) {
      class_243 eyePos = mc.field_1724.method_33571();
      class_243 targetPos = class_243.method_24954(pos);
      class_3965 result = mc.field_1687.method_17742(new class_3959(eyePos, targetPos, class_3960.field_17559, class_242.field_1348, mc.field_1724));
      return result.method_17777().equals(pos) ? result : null;
   }

   private boolean updateRotation(class_2338 pos) {
      class_243 target = class_243.method_24954(pos);
      class_243 eye = mc.field_1724.method_33571();
      double dx = target.field_1352 - eye.field_1352;
      double dy = target.field_1351 - eye.field_1351;
      double dz = target.field_1350 - eye.field_1350;
      float targetYaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
      float targetPitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
      long now = System.currentTimeMillis();
      if (!this.isRotating) {
         this.rotYaw = mc.field_1724.method_36454();
         this.rotPitch = mc.field_1724.method_36455();
         this.lastRotateMs = now;
         this.isRotating = true;
      }

      long dtMs = now - this.lastRotateMs;
      if (dtMs < 1L) {
         dtMs = 1L;
      }

      this.lastRotateMs = now;
      float maxStep = 1.125F * (float)dtMs;
      this.rotYaw = this.approachAngle(this.rotYaw, targetYaw, maxStep);
      this.rotPitch = this.approach(this.rotPitch, targetPitch, maxStep);
      this.rotPitch = class_3532.method_15363(this.rotPitch, -90.0F, 90.0F);
      mc.field_1724.method_36456(this.rotYaw);
      mc.field_1724.method_36457(this.rotPitch);
      mc.field_1724.method_5847(this.rotYaw);
      mc.field_1724.method_5636(this.rotYaw);
      float yawDiff = Math.abs(class_3532.method_15393(targetYaw - this.rotYaw));
      float pitchDiff = Math.abs(targetPitch - this.rotPitch);
      return yawDiff <= 1.0F && pitchDiff <= 1.0F;
   }

   private int computeCooldown() {
      float spd = this.speed.get();
      if (Float.isNaN(spd) || Float.isInfinite(spd)) {
         spd = 100.0F;
      }

      spd = class_3532.method_15363(spd, 0.0F, 100.0F);
      int cd = (int)(9.0F - spd / 12.0F);
      return Math.max(1, cd);
   }

   private float approach(float current, float target, float maxStep) {
      float diff = target - current;
      return Math.abs(diff) <= maxStep ? target : current + Math.copySign(maxStep, diff);
   }

   private float approachAngle(float current, float target, float maxStep) {
      float diff = class_3532.method_15393(target - current);
      return Math.abs(diff) <= maxStep ? class_3532.method_15393(current + diff) : class_3532.method_15393(current + Math.copySign(maxStep, diff));
   }
}
