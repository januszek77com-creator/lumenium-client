package polar.ru.client.modules.impl.combat;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.class_1268;
import net.minecraft.class_1665;
import net.minecraft.class_1688;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1753;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2868;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_640;
import net.minecraft.class_2828.class_2831;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoMinecart extends Module {
   public static final AutoMinecart INSTANCE = new AutoMinecart();
   private final BooleanSetting silent = new BooleanSetting("Silent", true);
   private final FloatSetting cartDelay = new FloatSetting("Cart Delay", 1.0F, 0.0F, 5.0F, 1.0F);
   private final FloatSetting placeDelay = new FloatSetting("Place Delay", 40.0F, 0.0F, 200.0F, 5.0F);
   private final BooleanSetting refill = new BooleanSetting("Refill TNT", true);
   private final BooleanSetting silentScreen = new BooleanSetting("Silent Screen", false);
   private final FloatSetting refillDelay = new FloatSetting("Refill Delay", 4.0F, 0.0F, 20.0F, 1.0F).visible(() -> this.silentScreen.isState());
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private int placeCooldown = 0;
   private int refillCooldown = 0;
   private int silentRefillCooldown = 0;
   private int phase = 0;
   private int waitTicks = 0;
   private class_2338 railsPos = null;
   private int savedSlot = -1;
   private boolean drewFlameBow = false;
   private int drawTicks = 0;

   private AutoMinecart() {
      super(
         "AutoMinecart",
         "Waits until you SHOOT a Flame bow, then predicts the arrow's trajectory and places rails with a TNT minecart right on its flight path, so the arrow reliably ignites the cart (never while merely holding it), and pulls TNT minecarts from your inventory onto the hotbar",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.silent, this.cartDelay, this.placeDelay, this.refill, this.silentScreen, this.refillDelay, this.rotate, this.swing);
   }

   @Override
   public void onEnable() {
      this.resetState();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.restoreSlot();
      this.resetState();
      super.onDisable();
   }

   private void resetState() {
      this.placeCooldown = 0;
      this.refillCooldown = 0;
      this.silentRefillCooldown = 0;
      this.phase = 0;
      this.waitTicks = 0;
      this.railsPos = null;
      this.drewFlameBow = false;
      this.drawTicks = 0;
   }

   private void restoreSlot() {
      if (this.savedSlot != -1 && mc.field_1724 != null && mc.method_1562() != null) {
         if (this.silent.isState()) {
            mc.method_1562().method_52787(new class_2868(this.savedSlot));
         } else {
            mc.field_1724.method_31548().field_7545 = this.savedSlot;
         }
      }

      this.savedSlot = -1;
   }

   private static boolean isFlameBow(class_1799 stack) {
      return !stack.method_7960() && stack.method_7909() instanceof class_1753 && InventoryUtils.getEnchantmentLevel(stack, class_1893.field_9126) > 0;
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null || mc.method_1562() == null) {
         this.resetState();
      } else if (this.phase == 1) {
         if (this.waitTicks > 0) {
            this.waitTicks--;
         } else {
            this.placeCart();
            this.railsPos = null;
            this.phase = 0;
            this.restoreSlot();
            this.placeCooldown = Math.round(this.placeDelay.getValue().floatValue());
         }
      } else if (this.phase == 2) {
         this.handleArrowWait();
      } else {
         if (this.placeCooldown > 0) {
            this.placeCooldown--;
         }

         if (this.refillCooldown > 0) {
            this.refillCooldown--;
         }

         if (this.silentScreen.isState()) {
            if (this.silentRefillCooldown > 0) {
               this.silentRefillCooldown--;
            } else {
               this.silentRefillTntCarts();
            }
         }

         this.detectFlameBowShot();
      }
   }

   private void detectFlameBowShot() {
      boolean using = mc.field_1724.method_6115();
      if (using && isFlameBow(mc.field_1724.method_6030())) {
         this.drewFlameBow = true;
         this.drawTicks = mc.field_1724.method_6048();
      } else if (this.drewFlameBow && !using) {
         this.drewFlameBow = false;
         int lastDraw = this.drawTicks;
         this.drawTicks = 0;
         if (lastDraw >= 1 && isFlameBow(mc.field_1724.method_6047())) {
            class_2338 trajectoryPos = this.findTrajectoryRailsPos();
            if (trajectoryPos != null) {
               this.tryStartAt(trajectoryPos);
            } else {
               this.phase = 2;
               this.waitTicks = 2;
            }
         }
      }
   }

   private void silentRefillTntCarts() {
      class_1703 handler = mc.field_1724.field_7498;
      if (mc.field_1724.field_7512 == handler && handler.field_7761.size() > 45) {
         for (int slot = 9; slot < 36; slot++) {
            class_1735 invSlot = (class_1735)handler.field_7761.get(slot);
            if (invSlot.method_7681() && this.isTntMinecartItem(invSlot.method_7677()) && this.hasHotbarSpace(handler, invSlot.method_7677())) {
               mc.field_1761.method_2906(handler.field_7763, slot, 0, class_1713.field_7794, mc.field_1724);
               this.silentRefillCooldown = Math.round(this.refillDelay.getValue().floatValue());
               return;
            }
         }
      }
   }

   private boolean hasHotbarSpace(class_1703 handler, class_1799 source) {
      for (int hot = 36; hot < 45; hot++) {
         class_1735 hotbarSlot = (class_1735)handler.field_7761.get(hot);
         if (!hotbarSlot.method_7681()) {
            return true;
         }

         class_1799 hotbarStack = hotbarSlot.method_7677();
         if (class_1799.method_7984(hotbarStack, source) && hotbarStack.method_7947() < hotbarStack.method_7914()) {
            return true;
         }
      }

      return false;
   }

   private void handleArrowWait() {
      class_1665 arrow = this.findFlyingArrow();
      if (arrow == null) {
         this.phase = 0;
         this.waitTicks = 0;
      } else {
         class_2338 trajectoryPos = this.findTrajectoryRailsPos();
         if (trajectoryPos != null) {
            this.phase = 0;
            this.waitTicks = 0;
            this.tryStartAt(trajectoryPos);
         }
      }
   }

   private boolean tryStartAt(class_2338 pos) {
      int railsSlot = this.findSlot(this::isRailItem);
      int cartSlot = this.findSlot(this::isTntMinecartItem);
      if (railsSlot != -1 && cartSlot != -1) {
         if (this.isMinecartAt(pos)) {
            return false;
         }

         this.railsPos = pos.method_10062();
         this.savedSlot = mc.field_1724.method_31548().field_7545;
         if (this.rotate.isState()) {
            this.rotateTo(class_243.method_24953(this.railsPos.method_10074()).method_1031(0.0, 0.49, 0.0));
            this.sendRotationPacket();
         }

         if (this.placeRails()) {
            if (Math.round(this.cartDelay.getValue().floatValue()) == 0L) {
               this.placeCart();
               this.railsPos = null;
               this.restoreSlot();
               this.placeCooldown = Math.round(this.placeDelay.getValue().floatValue());
            } else {
               this.phase = 1;
               this.waitTicks = Math.round(this.cartDelay.getValue().floatValue());
            }

            return true;
         } else {
            this.railsPos = null;
            this.restoreSlot();
            return false;
         }
      } else {
         if (this.refill.isState()) {
            if (railsSlot == -1) {
               this.tryRefillRails();
            }

            if (cartSlot == -1) {
               this.tryRefillTntCart();
            }
         }

         return false;
      }
   }

   private class_1665 findFlyingArrow() {
      List<class_1665> arrows = mc.field_1687
         .method_8390(
            class_1665.class,
            mc.field_1724.method_5829().method_1014(48.0),
            arrowx -> arrowx != null
               && arrowx.method_5805()
               && arrowx.method_24921() == mc.field_1724
               && arrowx.field_6012 <= 100
               && arrowx.method_18798().method_1027() >= 0.01
         );
      class_1665 best = null;

      for (class_1665 arrow : arrows) {
         if (best == null || arrow.field_6012 < best.field_6012) {
            best = arrow;
         }
      }

      return best;
   }

   private class_2338 findTrajectoryRailsPos() {
      class_1665 arrow = this.findFlyingArrow();
      if (arrow == null) {
         return null;
      }

      class_243 vel = arrow.method_18798();
      if (vel.method_1027() < 0.01) {
         return null;
      }

      class_243 pos = arrow.method_19538();
      class_243 step = vel.method_1021(0.25);
      double time = 0.0;

      for (int tick = 0; tick < 60; tick++) {
         for (int sub = 0; sub < 4; sub++) {
            pos = pos.method_1019(step);
            class_2338 blockPos = class_2338.method_49638(pos);
            if (!mc.field_1687.method_8320(blockPos).method_26220(mc.field_1687, blockPos).method_1110()) {
               return null;
            }

            if (this.isTrajectoryRailsCandidate(blockPos, time, pos)) {
               return blockPos;
            }

            time += 0.25;
         }

         vel = new class_243(vel.field_1352 * 0.99, vel.field_1351 * 0.99 - 0.05, vel.field_1350 * 0.99);
         step = vel.method_1021(0.25);
      }

      return null;
   }

   private boolean isTrajectoryRailsCandidate(class_2338 blockPos, double arrivalTick, class_243 arrowPos) {
      int minArrivalTicks = Math.max(0, Math.round(this.cartDelay.getValue().floatValue())) + 1 + this.getServerPingTicks();
      if (arrivalTick < minArrivalTicks) {
         return false;
      }

      if (!this.canPlaceRailsAt(blockPos)) {
         return false;
      }

      if (mc.field_1724.method_33571().method_1025(class_243.method_24953(blockPos)) > 25.0) {
         return false;
      }

      double yLocal = arrowPos.field_1351 - blockPos.method_10264();
      double xLocal = arrowPos.field_1352 - blockPos.method_10263();
      double zLocal = arrowPos.field_1350 - blockPos.method_10260();
      return yLocal >= 0.08 && yLocal <= 0.55 && xLocal >= 0.15 && xLocal <= 0.85 && zLocal >= 0.15 && zLocal <= 0.85;
   }

   private int getServerPingTicks() {
      if (mc.method_1562() != null && mc.field_1724 != null) {
         class_640 entry = mc.method_1562().method_2871(mc.field_1724.method_5667());
         if (entry == null) {
            return 0;
         }

         int halfPingTicks = entry.method_2959() / 100;
         return Math.max(0, Math.min(6, halfPingTicks));
      } else {
         return 0;
      }
   }

   private int findRefillTarget() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7960()) {
            return i;
         }
      }

      int selected = mc.field_1724.method_31548().field_7545;
      int fallback = selected == 8 ? 7 : 8;
      class_1799 fallbackStack = mc.field_1724.method_31548().method_5438(fallback);
      return fallbackStack.method_7960() || !this.isTntMinecartItem(fallbackStack) && !this.isRailItem(fallbackStack) ? fallback : -1;
   }

   private boolean tryRefillTntCart() {
      if (this.refillCooldown > 0) {
         return false;
      }

      if (mc.field_1724.field_7512 != mc.field_1724.field_7498) {
         return false;
      }

      int target = this.findRefillTarget();
      if (target == -1) {
         return false;
      }

      for (int ix = 9; ix < 36; ix++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(ix);
         if (!stack.method_7960() && this.isTntMinecartItem(stack)) {
            mc.field_1761.method_2906(0, ix, target, class_1713.field_7791, mc.field_1724);
            this.refillCooldown = 10;
            return true;
         }
      }

      return false;
   }

   private boolean tryRefillRails() {
      if (this.refillCooldown > 0) {
         return false;
      }

      if (mc.field_1724.field_7512 != mc.field_1724.field_7498) {
         return false;
      }

      int target = this.findRefillTarget();
      if (target == -1) {
         return false;
      }

      for (int ix = 9; ix < 36; ix++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(ix);
         if (!stack.method_7960() && this.isRailItem(stack)) {
            mc.field_1761.method_2906(0, ix, target, class_1713.field_7791, mc.field_1724);
            this.refillCooldown = 10;
            return true;
         }
      }

      return false;
   }

   private boolean isMinecartAt(class_2338 pos) {
      class_238 box = new class_238(
         pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10263() + 1, pos.method_10264() + 1, pos.method_10260() + 1
      );
      return !mc.field_1687.method_8390(class_1688.class, box, entity -> entity != null && entity.method_5805()).isEmpty();
   }

   private boolean placeRails() {
      class_2338 pos = this.railsPos;
      if (pos == null) {
         return false;
      }

      class_2680 state = mc.field_1687.method_8320(pos);
      if (this.isRailState(state)) {
         return true;
      }

      if (!state.method_26215()) {
         return false;
      }

      class_2338 support = pos.method_10074();
      class_2680 supportState = mc.field_1687.method_8320(support);
      if (!supportState.method_26212(mc.field_1687, support)) {
         return false;
      }

      int slot = this.findSlot(this::isRailItem);
      if (slot == -1) {
         return false;
      }

      this.swapTo(slot);
      class_3965 hit = new class_3965(class_243.method_24953(support).method_1031(0.0, 0.49, 0.0), class_2350.field_11036, support, false);
      mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
      if (this.swing.isState()) {
         mc.field_1724.method_6104(class_1268.field_5808);
      }

      return true;
   }

   private void placeCart() {
      class_2338 pos = this.railsPos;
      if (pos != null) {
         int slot = this.findSlot(this::isTntMinecartItem);
         if (slot != -1) {
            this.sendRotationPacket();
            this.swapTo(slot);
            class_3965 hit = new class_3965(class_243.method_24953(pos).method_1031(0.0, -0.38, 0.0), class_2350.field_11036, pos, false);
            mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
            if (this.swing.isState()) {
               mc.field_1724.method_6104(class_1268.field_5808);
            }
         } else if (this.refill.isState()) {
            this.tryRefillTntCart();
         }
      }
   }

   private boolean canPlaceRailsAt(class_2338 pos) {
      class_2338 feet = mc.field_1724.method_24515();
      if (!pos.equals(feet) && !pos.equals(feet.method_10084())) {
         class_2680 st = mc.field_1687.method_8320(pos);
         if (!st.method_26215()) {
            return false;
         }

         class_2338 below = pos.method_10074();
         class_2680 bs = mc.field_1687.method_8320(below);
         return bs.method_26212(mc.field_1687, below);
      } else {
         return false;
      }
   }

   private void sendRotationPacket() {
      if (this.rotate.isState() && mc.field_1724 != null && mc.method_1562() != null) {
         mc.method_1562().method_52787(new class_2831(this.aimAngles()[0], this.aimAngles()[1], mc.field_1724.method_24828(), mc.field_1724.field_5976));
      }
   }

   private void swapTo(int slot) {
      if (this.silent.isState()) {
         mc.method_1562().method_52787(new class_2868(slot));
      } else if (mc.field_1724.method_31548().field_7545 != slot) {
         mc.field_1724.method_31548().field_7545 = slot;
      }
   }

   private void rotateTo(class_243 target) {
      Rotation angle = RotationUtils.fromVec3d(target.method_1020(mc.field_1724.method_33571()));
      int holdTicks = Math.round(this.cartDelay.getValue().floatValue()) + 20;
      RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, holdTicks, 2, false);
   }

   private boolean isRailState(class_2680 state) {
      return state.method_27852(class_2246.field_10167)
         || state.method_27852(class_2246.field_10425)
         || state.method_27852(class_2246.field_10025)
         || state.method_27852(class_2246.field_10546);
   }

   private int findSlot(Predicate<class_1799> filter) {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && filter.test(stack)) {
            return i;
         }
      }

      return -1;
   }

   private boolean isRailItem(class_1799 stack) {
      class_1792 item = stack.method_7909();
      return item == class_1802.field_8129 || item == class_1802.field_8848 || item == class_1802.field_8211 || item == class_1802.field_8655;
   }

   private boolean isTntMinecartItem(class_1799 stack) {
      return !stack.method_7960() && stack.method_7909() == class_1802.field_8069;
   }

   private float[] aimAngles() {
      class_2338 var1 = this.railsPos;
      if (var1 == null) {
         return new float[]{mc.field_1724.method_36454(), mc.field_1724.method_36455()};
      }

      class_241 var2 = RotationUtils.getRotations(
         this.isRailState(mc.field_1687.method_8320(var1))
            ? class_243.method_24953(var1).method_1031(0.0, -0.38, 0.0)
            : class_243.method_24953(var1.method_10074()).method_1031(0.0, 0.49, 0.0)
      );
      float var3 = mc.field_1724.method_36454();
      return RotationUtils.correctRotation(new float[]{var3 + class_3532.method_15393(var2.field_1343 - var3), var2.field_1342});
   }
}
