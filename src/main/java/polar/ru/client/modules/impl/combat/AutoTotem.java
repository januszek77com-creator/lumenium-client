package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2815;
import net.minecraft.class_490;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.movement.Sprint;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AutoTotem extends Module {
   public static AutoTotem INSTANCE = new AutoTotem();
   private final ListSetting triggers = new ListSetting(
      "Take From",
      new BooleanSetting("Crystal Nearby", true),
      new BooleanSetting("Crystal In Hand", true),
      new BooleanSetting("Obsidian In Hand", true),
      new BooleanSetting("Falls", true)
   );
   private final FloatSetting hp = new FloatSetting("Take From HP", 6.0F, 1.0F, 20.0F, 0.5F);
   private final FloatSetting hpOnElytra = new FloatSetting("HP On Elytra", 10.0F, 1.0F, 20.0F, 0.5F);
   private final FloatSetting crystalRadius = new FloatSetting("Crystal Radius", 6.0F, 1.0F, 12.0F, 0.5F).visible(this::isCrystalRadiusVisible);
   private final FloatSetting fallHeight = new FloatSetting("Fall Height", 10.0F, 3.0F, 50.0F, 1.0F).visible(() -> this.triggers.is("Falls"));
   private final BooleanSetting saveEnchanted = new BooleanSetting("Keep Enchant", true);
   private final BooleanSetting returnTotem = new BooleanSetting("Return Totem", true);
   private final FloatSetting returnDelay = new FloatSetting("Return Delay", 20.0F, 5.0F, 100.0F, 5.0F).visible(this.returnTotem::isState);
   private final BooleanSetting bypassgrim = new BooleanSetting("Bypass Grim", true);
   private final BooleanSetting legit = new BooleanSetting("Legit", false);
   private static final String MODE_RW = "RW";
   private static final int RW_STOP_TICKS = 2;
   private final ModeSetting swapVersion = new ModeSetting("Swap Version", "1.21.4", "1.21.4", "1.16.5", "RW");
   private int bypassTicks;
   private boolean sprintPaused;
   private int swapCooldown;
   private int savedTotemSlot = -1;
   private class_1799 originalOffhandItem = class_1799.field_8037;
   private boolean totemTakenByUs = false;
   private boolean returnMode = false;
   private boolean needFastSwap = false;
   private int safeTicks = 0;
   private AutoTotem.RwPhase rwPhase = AutoTotem.RwPhase.IDLE;
   private AutoTotem.RwAction rwAction;
   private int rwSrcSlot = -1;
   private int rwTick;
   private int legitCloseTicks = 0;
   private boolean legitPendingClose = false;
   private int legitOpenTicks = 0;

   public AutoTotem() {
      super("AutoTotem", "Automatically grabs a totem when in danger", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.hp,
         this.hpOnElytra,
         this.saveEnchanted,
         this.bypassgrim,
         this.returnTotem,
         this.swapVersion,
         this.returnDelay,
         this.triggers,
         this.crystalRadius,
         this.fallHeight,
         this.legit
      );
   }

   @EventLink
   public void onInput(EventMoveInput e) {
      if (this.swapVersion.is("RW")
         && this.rwPhase != AutoTotem.RwPhase.IDLE
         && this.rwPhase != AutoTotem.RwPhase.IDLE
         && this.rwPhase != AutoTotem.RwPhase.DONE) {
         if (mc.field_1724 != null) {
            mc.field_1724.method_5728(false);
            e.setForward(0.0F);
            e.setStrafe(0.0F);
            e.setJump(false);
            e.setSneak(false);
         }
      } else if (!this.swapVersion.is("RW") && this.bypassgrim.isState() && this.bypassTicks > 0) {
         if (mc.field_1724 == null) {
            return;
         }

         mc.field_1724.method_5728(false);
         e.setForward(0.0F);
         e.setStrafe(0.0F);
         e.setJump(false);
         e.setSneak(false);
      }
   }

   private void legitOpenScreen() {
      if (this.legit.isState() && mc.field_1724 != null) {
         if (mc.field_1755 == null) {
            mc.method_1507(new class_490(mc.field_1724));
         } else if (!(mc.field_1755 instanceof class_490)) {
            return;
         }

         this.legitPendingClose = true;
         this.legitOpenTicks = 0;
      }
   }

   private void legitArmClose() {
      if (this.legitPendingClose) {
         this.legitPendingClose = false;
         this.legitOpenTicks = 0;
         this.legitCloseTicks = 1;
      }
   }

   private void legitCloseScreen() {
      if (mc.field_1755 instanceof class_490) {
         mc.method_1507(null);
      }
   }

   @EventLink
   public void onUpdate(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.legitCloseTicks > 0) {
            this.legitCloseTicks--;
            if (this.legitCloseTicks == 0) {
               this.legitCloseScreen();
            }
         } else if (this.legitPendingClose) {
            if (!(mc.field_1755 instanceof class_490)) {
               this.legitPendingClose = false;
               this.legitOpenTicks = 0;
            } else if (++this.legitOpenTicks > 30) {
               this.legitArmClose();
            }
         }

         boolean isCrystalDanger = this.isCrystalDanger();
         if (isCrystalDanger) {
            this.needFastSwap = true;
            this.safeTicks = 0;
         }

         if (this.swapCooldown > 0) {
            this.swapCooldown--;
         }

         if (this.swapVersion.is("RW")) {
            this.tickRwSwap();
         }

         if (!this.swapVersion.is("RW") && this.bypassgrim.isState() && this.bypassTicks > 0) {
            mc.field_1724.method_5728(false);
            this.bypassTicks--;
            if (this.bypassTicks <= 0) {
               if (this.returnMode) {
                  this.performReturn();
               } else {
                  this.performSwap();
               }

               this.restoreSprint();
            }
         } else {
            boolean needTotem = this.shouldTakeTotem(isCrystalDanger);
            if (needTotem && !this.hasTotemInOffhand()) {
               int totemSlot = this.findTotemSlot();
               if (totemSlot == -1) {
                  return;
               }

               if (!this.needFastSwap && this.swapCooldown > 0) {
                  return;
               }

               if (this.originalOffhandItem.method_7960() && !this.totemTakenByUs) {
                  this.originalOffhandItem = mc.field_1724.method_6079().method_7972();
               }

               this.savedTotemSlot = totemSlot;
               this.returnMode = false;
               this.safeTicks = 0;
               this.legitOpenScreen();
               if (this.swapVersion.is("RW")) {
                  this.startRwSwap(AutoTotem.RwAction.TAKE, totemSlot);
                  this.startRwSwap(AutoTotem.RwAction.TAKE, totemSlot);
               } else if (this.bypassgrim.isState()) {
                  this.disableSprint();
                  this.bypassTicks = this.needFastSwap ? 1 : 2;
                  this.swapCooldown = this.needFastSwap ? 0 : 2;
               } else {
                  this.performSwap();
                  this.swapCooldown = this.needFastSwap ? 0 : 2;
               }
            }

            boolean isSafe = !needTotem;
            if (isSafe) {
               this.safeTicks++;
            } else {
               this.safeTicks = 0;
            }

            if (this.returnTotem.isState()
               && !needTotem
               && this.hasTotemInOffhand()
               && this.totemTakenByUs
               && this.safeTicks >= this.returnDelay.getValue().intValue()) {
               if (!this.needFastSwap && this.swapCooldown > 0) {
                  return;
               }

               this.returnMode = true;
               this.legitOpenScreen();
               if (this.swapVersion.is("RW")) {
                  this.startRwSwap(AutoTotem.RwAction.RETURN, this.resolveReturnSlot());
               } else if (this.bypassgrim.isState()) {
                  this.disableSprint();
                  this.bypassTicks = this.needFastSwap ? 1 : 2;
                  this.swapCooldown = this.needFastSwap ? 0 : 2;
               } else {
                  this.performReturn();
                  this.swapCooldown = this.needFastSwap ? 0 : 2;
               }
            }

            if (!isCrystalDanger) {
               this.needFastSwap = false;
            }
         }
      }
   }

   private boolean isCrystalDanger() {
      float radius = this.crystalRadius.getValue().floatValue();
      double radiusSq = radius * radius;
      if (this.triggers.is("Crystal Nearby")
         && !mc.field_1687
            .method_8390(class_1511.class, mc.field_1724.method_5829().method_1014(radius), crystal -> mc.field_1724.method_5858(crystal) <= radiusSq)
            .isEmpty()) {
         return true;
      }

      if (this.triggers.is("Crystal In Hand")) {
         for (class_1657 player : mc.field_1687.method_18456()) {
            if (player != mc.field_1724
               && mc.field_1724.method_5858(player) <= radiusSq
               && (player.method_6047().method_31574(class_1802.field_8301) || player.method_6079().method_31574(class_1802.field_8301))) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean shouldTakeTotem(boolean isCrystalDanger) {
      float currentHp = mc.field_1724.method_6032() + mc.field_1724.method_6067();
      boolean isGliding = mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) && mc.field_1724.method_6128();
      float hpThreshold = isGliding ? this.hpOnElytra.getValue().floatValue() : this.hp.getValue().floatValue();
      if (currentHp <= hpThreshold) {
         return true;
      }

      if (isCrystalDanger) {
         return true;
      }

      float radius = this.crystalRadius.getValue().floatValue();
      double radiusSq = radius * radius;
      if (this.triggers.is("Obsidian In Hand")) {
         for (class_1657 player : mc.field_1687.method_18456()) {
            if (player != mc.field_1724
               && mc.field_1724.method_5858(player) <= radiusSq
               && (player.method_6047().method_31574(class_1802.field_8281) || player.method_6079().method_31574(class_1802.field_8281))) {
               return true;
            }
         }
      }

      return this.triggers.is("Falls") && mc.field_1724.field_6017 >= this.fallHeight.getValue().floatValue() && !isGliding;
   }

   private boolean hasTotemInOffhand() {
      return mc.field_1724.method_6079().method_31574(class_1802.field_8288);
   }

   private int findTotemSlot() {
      int normalTotem = -1;
      int enchantedTotem = -1;

      for (int i = 9; i < 45; i++) {
         class_1799 stack = mc.field_1724.field_7498.method_7611(i).method_7677();
         if (stack.method_31574(class_1802.field_8288)) {
            boolean isEnchanted = stack.method_7942();
            if (isEnchanted) {
               if (enchantedTotem == -1) {
                  enchantedTotem = i;
               }
            } else if (normalTotem == -1) {
               normalTotem = i;
            }
         }
      }

      if (this.saveEnchanted.isState()) {
         return normalTotem != -1 ? normalTotem : enchantedTotem;
      } else {
         return enchantedTotem != -1 ? enchantedTotem : normalTotem;
      }
   }

   private void performSwap() {
      int totemSlot = this.findTotemSlot();
      if (totemSlot != -1) {
         this.savedTotemSlot = totemSlot;
         this.doSwap(totemSlot);
         this.totemTakenByUs = true;
         mc.field_1724.field_3944.method_52787(new class_2815(0));
      }
   }

   private void performReturn() {
      if (!this.hasTotemInOffhand()) {
         this.totemTakenByUs = false;
      } else {
         if (!this.originalOffhandItem.method_7960()) {
            int slotToReturn = this.findSlotForItem(this.originalOffhandItem);
            if (slotToReturn != -1) {
               this.doSwap(slotToReturn);
            } else {
               if (this.savedTotemSlot == -1) {
                  this.savedTotemSlot = 9;
               }

               this.doSwap(this.savedTotemSlot);
            }
         } else {
            if (this.savedTotemSlot == -1) {
               this.savedTotemSlot = 9;
            }

            this.doSwap(this.savedTotemSlot);
         }

         this.totemTakenByUs = false;
         this.savedTotemSlot = -1;
         this.originalOffhandItem = class_1799.field_8037;
         mc.field_1724.field_3944.method_52787(new class_2815(0));
      }
   }

   private int resolveReturnSlot() {
      if (!this.originalOffhandItem.method_7960()) {
         int slot = this.findSlotForItem(this.originalOffhandItem);
         if (slot != -1) {
            return slot;
         }
      }

      return this.savedTotemSlot == -1 ? 9 : this.savedTotemSlot;
   }

   private void startRwSwap(AutoTotem.RwAction action, int slot) {
      if (this.rwPhase == AutoTotem.RwPhase.IDLE && slot >= 0) {
         this.rwAction = action;
         this.rwSrcSlot = slot;
         this.rwTick = 0;
         this.disableSprint();
         this.rwPhase = AutoTotem.RwPhase.STOP_MOVE;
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
               this.rwPhase = AutoTotem.RwPhase.PICKUP_SRC;
            }
            break;
         case PICKUP_SRC:
            mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            this.rwPhase = AutoTotem.RwPhase.PUT_OFFHAND;
            break;
         case PUT_OFFHAND:
            mc.field_1761.method_2906(0, 45, 0, class_1713.field_7790, mc.field_1724);
            if (!mc.field_1724.field_7498.method_34255().method_7960()) {
               mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            }

            this.rwPhase = AutoTotem.RwPhase.CLOSE_INV;
            break;
         case CLOSE_INV:
            mc.field_1724.field_3944.method_52787(new class_2815(0));
            this.swapCooldown = 3;
            this.rwPhase = AutoTotem.RwPhase.DONE;
            this.legitArmClose();
            break;
         case DONE:
            if (this.rwAction == AutoTotem.RwAction.TAKE) {
               this.totemTakenByUs = true;
            } else {
               this.totemTakenByUs = false;
               this.savedTotemSlot = -1;
               this.originalOffhandItem = class_1799.field_8037;
            }

            this.rwAction = null;
            this.rwSrcSlot = -1;
            this.rwTick = 0;
            this.rwPhase = AutoTotem.RwPhase.IDLE;
            this.restoreSprint();
      }
   }

   private int findSlotForItem(class_1799 item) {
      if (item.method_7960()) {
         return -1;
      }

      for (int i = 9; i < 45; i++) {
         class_1799 stack = mc.field_1724.field_7498.method_7611(i).method_7677();
         if (class_1799.method_7984(stack, item) && class_1799.method_7973(stack, item)) {
            return i;
         }
      }

      return -1;
   }

   private void doSwap(int slot) {
      if (this.swapVersion.is("1.16.5")) {
         this.doSwap1165(slot);
      } else {
         this.doSwap1214(slot);
      }

      this.legitArmClose();
   }

   private void doSwap1214(int slot) {
      if (slot >= 36 && slot <= 44) {
         int hotbarSlot = slot - 36;
         mc.field_1761.method_2906(0, 45, hotbarSlot, class_1713.field_7791, mc.field_1724);
      } else {
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, 45, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
      }
   }

   private void doSwap1165(int slot) {
      mc.field_1761.method_2906(0, slot, 40, class_1713.field_7791, mc.field_1724);
   }

   private void disableSprint() {
      if (!this.sprintPaused) {
         Sprint.pushPause(1000L);
         this.sprintPaused = true;
      }
   }

   private void restoreSprint() {
      if (this.sprintPaused) {
         this.sprintPaused = false;
         Sprint.popPause();
      }
   }

   private boolean isCrystalRadiusVisible() {
      return this.triggers.is("Crystal Nearby") || this.triggers.is("Crystal In Hand") || this.triggers.is("Obsidian In Hand");
   }

   @Override
   public void onDisable() {
      this.bypassTicks = 0;
      this.swapCooldown = 0;
      this.savedTotemSlot = -1;
      this.originalOffhandItem = class_1799.field_8037;
      this.totemTakenByUs = false;
      this.returnMode = false;
      this.needFastSwap = false;
      this.safeTicks = 0;
      this.rwPhase = AutoTotem.RwPhase.IDLE;
      this.rwAction = null;
      this.rwSrcSlot = -1;
      this.rwTick = 0;
      if (this.legitCloseTicks > 0 || this.legitPendingClose) {
         this.legitCloseTicks = 0;
         this.legitPendingClose = false;
         this.legitOpenTicks = 0;
         this.legitCloseScreen();
      }

      this.restoreSprint();
      super.onDisable();
   }

   private enum RwAction {
      TAKE,
      RETURN;
   }

   private enum RwPhase {
      IDLE,
      STOP_MOVE,
      PICKUP_SRC,
      PUT_OFFHAND,
      CLOSE_INV,
      DONE;
   }
}
