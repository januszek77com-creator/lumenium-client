package polar.ru.client.modules.impl.misc;

import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1671;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2815;
import net.minecraft.class_2848;
import net.minecraft.class_2848.class_2849;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.api.utils.player.MoveUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.movement.InventoryWalk;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.mixin.FireworkRocketEntityAccessor;

public class ElytraSwap extends Module {
   public static ElytraSwap INSTANCE = new ElytraSwap();
   private static final long SWAP_COOLDOWN_MS = 600L;
   private static final long FIREWORK_COOLDOWN_MS = 50L;
   private static final long PENDING_FIREWORK_TIMEOUT_MS = 500L;
   private final BindSetting elytraBind = new BindSetting("Elytra Bind", -1);
   private final BindSetting fireworkBind = new BindSetting("Firework Bind", -1);
   private final BooleanSetting autoFly = new BooleanSetting("Auto Takeoff", true);
   private final BooleanSetting autoTarget = new BooleanSetting("AutoTarget", false);
   private final BooleanSetting syncGuiMove = new BooleanSetting("Sync With GuiMove", true);
   private final BooleanSetting swapDelay = new BooleanSetting("Swap Delay", true);
   private static final String MODE_GRIM = "Grim";
   private static final String MODE_RW = "RW";
   private static final int RW_STOP_TICKS = 2;
   private final ModeSetting swapMode = new ModeSetting("Swap Type", "Grim", "Grim", "RW");
   private class_1799 currentChest = class_1799.field_8037;
   private int observedTargetEntityId = -1;
   private class_1792 observedTargetChestItem = class_1802.field_8162;
   private boolean autoTargetFirstFireworkConsumed = false;
   private long swapLastMs = 0L;
   private long fireworkLastMs = 0L;
   private long pendingFireworkUntil = 0L;
   private boolean swapQueued = false;
   private boolean fireworkQueued = false;
   private int swapDelayTicks = 0;
   private ElytraSwap.RwPhase rwPhase = ElytraSwap.RwPhase.IDLE;
   private int rwSrcSlot = -1;
   private int rwTick;

   public ElytraSwap() {
      super("Elytra Util", "Automatic elytra swap", Module.ModuleCategory.MISC);
      this.addSettings(this.elytraBind, this.fireworkBind, this.autoFly, this.autoTarget, this.syncGuiMove, this.swapDelay, this.swapMode);
   }

   @EventLink
   public void onUpdate(EventUpdate ignored) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.currentChest = mc.field_1724.method_6118(class_1304.field_6174);
         class_1309 auraTarget = this.getAuraTarget();
         if (this.autoTarget.isState()) {
            this.updateAutoTargetObservation(auraTarget);
            this.tryMirrorAutoTargetFirstFirework(auraTarget);
         } else {
            this.resetAutoTargetState();
         }

         if (this.swapDelayTicks > 0) {
            this.swapDelayTicks--;
         }

         if (this.swapMode.is("RW")) {
            this.tickRwSwap();
         }

         if (this.swapQueued && (!this.swapDelay.isState() || !this.syncGuiMove.isState() || !MoveUtils.isMoving())) {
            this.swapQueued = false;
            this.trySwap();
         }

         if (this.fireworkQueued) {
            this.fireworkQueued = false;
            this.requestFirework();
         }

         if ((this.autoFly.isState() || this.shouldAutoTargetMirrorTakeoff(auraTarget)) && this.currentChest.method_31574(class_1802.field_8833)) {
            this.tryTakeoff(this.currentChest);
         }

         this.tryLaunchPendingFirework();
      }
   }

   @EventLink
   public void onMoveInput(EventMoveInput event) {
      if (this.swapMode.is("RW")
         && this.rwPhase != ElytraSwap.RwPhase.IDLE
         && this.rwPhase != ElytraSwap.RwPhase.IDLE
         && this.rwPhase != ElytraSwap.RwPhase.DONE) {
         if (mc.field_1724 != null) {
            mc.field_1724.method_5728(false);
         }

         event.setForward(0.0F);
         event.setStrafe(0.0F);
         event.setJump(false);
         event.setSneak(false);
      } else if (this.swapDelay.isState() && this.syncGuiMove.isState() && this.swapDelayTicks > 0) {
         if (mc.field_1724 != null) {
            mc.field_1724.method_5728(false);
         }

         event.setForward(0.0F);
         event.setStrafe(0.0F);
         event.setJump(false);
         event.setSneak(false);
      }
   }

   @EventLink
   public void onBinding(EventBinding event) {
      if (event.getKey() == this.elytraBind.getKey()) {
         this.swapQueued = true;
         this.swapDelayTicks = this.swapDelay.isState() ? 2 : 0;
      }

      if (event.getKey() == this.fireworkBind.getKey()) {
         this.fireworkQueued = true;
      }
   }

   private void trySwap() {
      if (System.currentTimeMillis() - this.swapLastMs >= 600L) {
         this.doChangeChest(this.currentChest);
         this.swapLastMs = System.currentTimeMillis();
      }
   }

   private void doChangeChest(class_1799 chest) {
      if (chest.method_31574(class_1802.field_8833)) {
         int armorSlot = InventoryUtils.findBestChestplateSlot();
         if (armorSlot < 0) {
            ChatUtils.sendMessage("" + class_124.field_1061 + class_124.field_1067 + "No chestplate!");
            return;
         }

         this.moveToChestSlot(armorSlot);
      } else {
         int elytraSlot = InventoryUtils.findBestElytraSlot();
         if (elytraSlot < 0) {
            ChatUtils.sendMessage("" + class_124.field_1061 + class_124.field_1067 + "No elytra!");
            return;
         }

         this.moveToChestSlot(elytraSlot);
      }
   }

   private void moveToChestSlot(int slot) {
      if (this.swapMode.is("RW")) {
         this.startRwSwap(slot);
      } else {
         InventoryWalk guiMove = InventoryWalk.INSTANCE;
         boolean guiActive = guiMove != null && guiMove.isEnable() && this.syncGuiMove.isState();
         if (guiActive) {
            guiMove.swapBypass = true;
         }

         if (slot >= 0 && slot < 9) {
            mc.field_1761.method_2906(0, 6, slot, class_1713.field_7791, mc.field_1724);
         } else {
            mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
            mc.field_1761.method_2906(0, 6, 0, class_1713.field_7791, mc.field_1724);
            mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
         }

         mc.field_1724.field_3944.method_52787(new class_2815(0));
         if (guiActive) {
            guiMove.swapBypass = false;
         }
      }
   }

   private void startRwSwap(int slot) {
      if (this.rwPhase == ElytraSwap.RwPhase.IDLE && slot >= 0) {
         InventoryWalk guiMove = InventoryWalk.INSTANCE;
         if (guiMove != null && guiMove.isEnable() && this.syncGuiMove.isState()) {
            guiMove.swapBypass = true;
         }

         this.rwSrcSlot = slot < 9 ? slot + 36 : slot;
         this.rwTick = 0;
         this.rwPhase = ElytraSwap.RwPhase.STOP_MOVE;
      }
   }

   private void tickRwSwap() {
      switch (this.rwPhase) {
         case IDLE:
         default:
            break;
         case STOP_MOVE:
            mc.field_1724.method_5728(false);
            if (++this.rwTick >= 2) {
               this.rwTick = 0;
               this.rwPhase = ElytraSwap.RwPhase.PICKUP_SRC;
            }
            break;
         case PICKUP_SRC:
            mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            this.rwPhase = ElytraSwap.RwPhase.PUT_CHEST;
            break;
         case PUT_CHEST:
            mc.field_1761.method_2906(0, 6, 0, class_1713.field_7790, mc.field_1724);
            if (!mc.field_1724.field_7498.method_34255().method_7960()) {
               mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            }

            this.rwPhase = ElytraSwap.RwPhase.CLOSE_INV;
            break;
         case CLOSE_INV:
            mc.field_1724.field_3944.method_52787(new class_2815(0));
            this.rwPhase = ElytraSwap.RwPhase.DONE;
            break;
         case DONE:
            InventoryWalk guiMove = InventoryWalk.INSTANCE;
            if (guiMove != null) {
               guiMove.swapBypass = false;
            }

            this.rwSrcSlot = -1;
            this.rwTick = 0;
            this.rwPhase = ElytraSwap.RwPhase.IDLE;
      }
   }

   private void requestFirework() {
      if (System.currentTimeMillis() - this.fireworkLastMs >= 50L && this.hasFirework()) {
         if (this.launchFirework()) {
            this.fireworkLastMs = System.currentTimeMillis();
            this.pendingFireworkUntil = 0L;
         } else if (this.canWaitForFlight()) {
            this.pendingFireworkUntil = System.currentTimeMillis() + 500L;
         }
      }
   }

   private void tryLaunchPendingFirework() {
      if (this.pendingFireworkUntil != 0L) {
         if (System.currentTimeMillis() > this.pendingFireworkUntil || !this.hasFirework()) {
            this.pendingFireworkUntil = 0L;
         } else if (this.launchFirework()) {
            this.fireworkLastMs = System.currentTimeMillis();
            this.pendingFireworkUntil = 0L;
         }
      }
   }

   private boolean launchFirework() {
      if (!mc.field_1724.method_6128()) {
         return false;
      }

      if (!this.hasFirework()) {
         return false;
      }

      InventoryWalk guiMove = InventoryWalk.INSTANCE;
      boolean guiActive = guiMove != null && guiMove.isEnable() && this.syncGuiMove.isState();
      if (guiActive) {
         guiMove.swapBypass = true;
      }

      InventoryUtils.swapAndUseHvH(class_1802.field_8639);
      if (guiActive) {
         guiMove.swapBypass = false;
      }

      return true;
   }

   private boolean canWaitForFlight() {
      return this.currentChest.method_31574(class_1802.field_8833) || mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
   }

   private class_1309 getAuraTarget() {
      Aura aura = Aura.INSTANCE;
      return aura != null && aura.isEnable() ? aura.getTarget() : null;
   }

   private boolean shouldAutoTargetMirrorTakeoff(class_1309 target) {
      return this.autoTarget.isState() && target instanceof class_1657 playerTarget
         ? playerTarget.method_6128() && playerTarget.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)
         : false;
   }

   private void updateAutoTargetObservation(class_1309 target) {
      if (target instanceof class_1657 playerTarget) {
         int targetId = playerTarget.method_5628();
         class_1792 chestNow = playerTarget.method_6118(class_1304.field_6174).method_7909();
         if (this.observedTargetEntityId != targetId) {
            this.observedTargetEntityId = targetId;
            this.observedTargetChestItem = chestNow;
            this.autoTargetFirstFireworkConsumed = false;
         } else {
            this.tryMirrorTargetElytraSwapOnTransition(this.observedTargetChestItem, chestNow);
            this.observedTargetChestItem = chestNow;
            if (chestNow != class_1802.field_8833 || !playerTarget.method_6128()) {
               this.autoTargetFirstFireworkConsumed = false;
            }
         }
      } else {
         this.resetAutoTargetState();
      }
   }

   private void tryMirrorTargetElytraSwapOnTransition(class_1792 previousChest, class_1792 currentTargetChest) {
      if (previousChest != class_1802.field_8833
         && currentTargetChest == class_1802.field_8833
         && !this.currentChest.method_31574(class_1802.field_8833)
         && InventoryUtils.findBestElytraSlot() >= 0
         && (mc.field_1755 == null || this.syncGuiMove.isState())) {
         this.doChangeChest(this.currentChest);
         this.swapLastMs = System.currentTimeMillis();
      }
   }

   private void tryMirrorAutoTargetFirstFirework(class_1309 target) {
      if (target instanceof class_1657 playerTarget
         && !this.autoTargetFirstFireworkConsumed
         && playerTarget.method_6128()
         && playerTarget.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833)
         && this.currentChest.method_31574(class_1802.field_8833)
         && mc.field_1724.method_6128()
         && this.hasFirework()
         && this.targetHasElytraBoostFirework(playerTarget)
         && this.launchFirework()) {
         this.fireworkLastMs = System.currentTimeMillis();
         this.autoTargetFirstFireworkConsumed = true;
         this.pendingFireworkUntil = 0L;
      }
   }

   private boolean targetHasElytraBoostFirework(class_1657 target) {
      for (class_1297 entity : mc.field_1687.method_18112()) {
         if (entity instanceof class_1671 rocket) {
            class_1309 shooter = ((FireworkRocketEntityAccessor)rocket).polar$getShooter();
            if (shooter == target) {
               return true;
            }
         }
      }

      return false;
   }

   private void resetAutoTargetState() {
      this.observedTargetEntityId = -1;
      this.observedTargetChestItem = class_1802.field_8162;
      this.autoTargetFirstFireworkConsumed = false;
   }

   private boolean hasFirework() {
      return this.findItemSlot(class_1802.field_8639) >= 0;
   }

   private void tryTakeoff(class_1799 chest) {
      if (!mc.field_1724.method_5799() && !mc.field_1724.method_5771()) {
         if (mc.field_1724.method_24828()) {
            mc.field_1724.method_6043();
         } else if (this.isElytraUsable(chest) && !mc.field_1724.method_6128() && !mc.field_1724.method_31549().field_7479) {
            mc.field_1724.method_23669();
            mc.field_1724.field_3944.method_52787(new class_2848(mc.field_1724, class_2849.field_12982));
         }
      }
   }

   private boolean isElytraUsable(class_1799 stack) {
      return stack.method_7919() < stack.method_7936() - 1;
   }

   private int findItemSlot(class_1792 item) {
      for (int i = 0; i < 36; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (stack.method_31574(item)) {
            return i < 9 ? i + 36 : i;
         }
      }

      return -1;
   }

   @Override
   public void onDisable() {
      this.pendingFireworkUntil = 0L;
      this.swapQueued = false;
      this.swapDelayTicks = 0;
      this.rwPhase = ElytraSwap.RwPhase.IDLE;
      this.rwSrcSlot = -1;
      this.rwTick = 0;
      InventoryWalk guiMove = InventoryWalk.INSTANCE;
      if (guiMove != null) {
         guiMove.swapBypass = false;
      }

      this.fireworkQueued = false;
      this.resetAutoTargetState();
      super.onDisable();
   }

   private enum RwPhase {
      IDLE,
      STOP_MOVE,
      PICKUP_SRC,
      PUT_CHEST,
      CLOSE_INV,
      DONE;
   }
}
