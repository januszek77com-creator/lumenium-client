package polar.ru.client.modules.impl.combat;

import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1738;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2815;
import net.minecraft.class_9334;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.movement.Sprint;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AutoSwap extends Module {
   public static AutoSwap INSTANCE = new AutoSwap();
   private static final String MODE_GRIM = "Grim";
   private static final String MODE_RW = "RW";
   private static final String MODE_HEAD = "Head";
   private static final String ITEM_HELMET = "Helmet";
   private final ModeSetting swapType = new ModeSetting("Swap Type", "Grim", "Grim", "RW", "Head");
   private final ModeSetting firstItem = new ModeSetting("First Item", "Rune", "Rune", "Totem", "Sphere", "Gapple", "Shield")
      .visible(() -> !this.swapType.is("Head"));
   private final ModeSetting secondItem = new ModeSetting("Second Item", "Totem", "Rune", "Totem", "Sphere", "Gapple", "Shield")
      .visible(() -> !this.swapType.is("Head"));
   private final ModeSetting headFirstItem = new ModeSetting("First Item", "Sphere", "Sphere", "Helmet").visible(() -> this.swapType.is("Head"));
   private final ModeSetting headSecondItem = new ModeSetting("Second Item", "Sphere", "Sphere", "Helmet").visible(() -> this.swapType.is("Head"));
   private final BindSetting swapKey = new BindSetting("Swap Button", -1);
   private final BooleanSetting bypassgrim = new BooleanSetting("Bypass Grim", true);
   private int bypassTicks;
   private boolean sprintPaused;
   private int swapCooldown;
   private int targetSlot = -1;
   private boolean needSwap = false;
   private AutoSwap.RwPhase rwPhase = AutoSwap.RwPhase.IDLE;
   private int rwTick = 0;
   private int rwSrcSlot = -1;
   private static final int RW_STOP_TICKS = 2;

   public AutoSwap() {
      super("AutoSwap", "Quick offhand item switch", Module.ModuleCategory.COMBAT);
      this.addSettings(this.swapType, this.firstItem, this.secondItem, this.headFirstItem, this.headSecondItem, this.swapKey, this.bypassgrim);
   }

   @Override
   public void onEnable() {
      this.needSwap = false;
      this.targetSlot = -1;
      this.bypassTicks = 0;
      this.swapCooldown = 0;
      this.rwPhase = AutoSwap.RwPhase.IDLE;
      this.rwPhase = AutoSwap.RwPhase.IDLE;
      this.rwTick = 0;
      this.rwSrcSlot = -1;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.bypassTicks = 0;
      this.swapCooldown = 0;
      this.needSwap = false;
      this.targetSlot = -1;
      this.rwPhase = AutoSwap.RwPhase.IDLE;
      this.rwSrcSlot = -1;
      this.rwTick = 0;
      this.restoreSprint();
      super.onDisable();
   }

   @EventLink
   public void onBinding(EventBinding event) {
      if (mc.field_1755 == null
         && mc.field_1724 != null
         && mc.field_1687 != null
         && event.getKey() == this.swapKey.getKey()
         && this.swapCooldown == 0
         && this.rwPhase == AutoSwap.RwPhase.IDLE) {
         this.needSwap = true;
      }
   }

   @EventLink
   public void onInput(EventMoveInput e) {
      if (mc.field_1724 != null) {
         boolean block = false;
         if (this.swapType.getCurrent().equals("Grim") && this.bypassgrim.isState() && this.bypassTicks > 0) {
            block = true;
         }

         if (this.swapType.getCurrent().equals("RW") && this.rwPhase != AutoSwap.RwPhase.IDLE && this.rwPhase != AutoSwap.RwPhase.DONE) {
            block = true;
         }

         if (block) {
            mc.field_1724.method_5728(false);
            e.setForward(0.0F);
            e.setStrafe(0.0F);
            e.setJump(false);
            e.setSneak(false);
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.swapCooldown > 0) {
            this.swapCooldown--;
         }

         String var2 = this.swapType.getCurrent();
         switch (var2) {
            case "Grim":
               this.tickGrimMode();
               break;
            case "Head":
               this.tickHeadMode();
               break;
            default:
               this.tickRwMode();
         }
      }
   }

   private void tickGrimMode() {
      if (this.bypassgrim.isState() && this.bypassTicks > 0) {
         mc.field_1724.method_5728(false);
         this.bypassTicks--;
         if (this.bypassTicks <= 0) {
            this.performSwapGrim();
            this.restoreSprint();
         }
      } else if (this.needSwap && this.targetSlot == -1) {
         this.needSwap = false;
         int slot = this.resolveTargetSlot();
         if (slot == -1) {
            return;
         }

         this.targetSlot = slot;
         if (this.bypassgrim.isState()) {
            this.disableSprint();
            this.bypassTicks = 2;
            this.swapCooldown = 2;
         } else {
            this.performSwapGrim();
            this.swapCooldown = 2;
         }
      }
   }

   private void performSwapGrim() {
      if (this.targetSlot != -1) {
         this.doSwapOffhand(this.targetSlot);
         mc.field_1724.field_3944.method_52787(new class_2815(0));
         this.targetSlot = -1;
      }
   }

   private void tickHeadMode() {
      if (this.needSwap && this.swapCooldown == 0) {
         this.needSwap = false;
         int slot = this.resolveHeadTargetSlot();
         if (slot != -1) {
            this.moveToHeadSlot(slot);
            mc.field_1724.field_3944.method_52787(new class_2815(0));
            this.swapCooldown = 2;
         }
      }
   }

   private int resolveHeadTargetSlot() {
      String first = this.headFirstItem.getCurrent();
      String second = this.headSecondItem.getCurrent();
      int firstSlot = this.findTargetSlot(first);
      int secondSlot = this.findTargetSlot(second);
      if (firstSlot == -1 && secondSlot == -1) {
         return -1;
      } else {
         class_1799 headStack = mc.field_1724.method_6118(class_1304.field_6169);
         if (this.matchesConfiguredItem(headStack, first) && secondSlot != -1) {
            return secondSlot;
         } else {
            return firstSlot != -1 ? firstSlot : secondSlot;
         }
      }
   }

   private void doSwapOffhand(int slot) {
      if (slot >= 36 && slot <= 44) {
         int hotbarSlot = slot - 36;
         mc.field_1761.method_2906(0, 45, hotbarSlot, class_1713.field_7791, mc.field_1724);
      } else {
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, 45, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
      }
   }

   private void moveToHeadSlot(int slot) {
      if (slot >= 36 && slot <= 44) {
         int hotbarSlot = slot - 36;
         mc.field_1761.method_2906(0, 5, hotbarSlot, class_1713.field_7791, mc.field_1724);
      } else {
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, 5, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
      }
   }

   private void tickRwMode() {
      switch (this.rwPhase) {
         case IDLE:
            if (this.needSwap && this.swapCooldown == 0) {
               this.needSwap = false;
               this.rwSrcSlot = this.resolveTargetSlot();
               if (this.rwSrcSlot == -1) {
                  return;
               }

               this.disableSprint();
               this.rwPhase = AutoSwap.RwPhase.STOP_MOVE;
               this.rwTick = 0;
            }
            break;
         case STOP_MOVE:
            mc.field_1724.method_5728(false);
            this.rwTick++;
            if (this.rwTick >= 2) {
               this.rwPhase = AutoSwap.RwPhase.PICKUP_SRC;
               this.rwTick = 0;
            }
            break;
         case PICKUP_SRC:
            mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            this.rwPhase = AutoSwap.RwPhase.PUT_OFFHAND;
            this.rwTick = 0;
            break;
         case PUT_OFFHAND:
            mc.field_1761.method_2906(0, 45, 0, class_1713.field_7790, mc.field_1724);
            class_1799 cursor = mc.field_1724.field_7498.method_34255();
            if (!cursor.method_7960()) {
               mc.field_1761.method_2906(0, this.rwSrcSlot, 0, class_1713.field_7790, mc.field_1724);
            }

            this.rwPhase = AutoSwap.RwPhase.CLOSE_INV;
            this.rwTick = 0;
            break;
         case CLOSE_INV:
            mc.field_1724.field_3944.method_52787(new class_2815(0));
            this.swapCooldown = 3;
            this.rwPhase = AutoSwap.RwPhase.DONE;
            this.rwTick = 0;
            break;
         case DONE:
            this.restoreSprint();
            this.rwPhase = AutoSwap.RwPhase.IDLE;
            this.rwSrcSlot = -1;
            this.rwTick = 0;
      }
   }

   private int resolveTargetSlot() {
      String first = this.firstItem.getCurrent();
      String second = this.secondItem.getCurrent();
      int firstSlot = this.findTargetSlot(first);
      int secondSlot = this.findTargetSlot(second);
      if (firstSlot == -1 && secondSlot == -1) {
         return -1;
      } else if (this.matchesConfiguredItem(mc.field_1724.method_6079(), first) && secondSlot != -1) {
         return secondSlot;
      } else {
         return firstSlot != -1 ? firstSlot : secondSlot;
      }
   }

   private boolean matchesConfiguredItem(class_1799 stack, String itemName) {
      return "Helmet".equals(itemName) ? this.isHelmet(stack) : stack.method_7909() == this.getItem(itemName);
   }

   private int findItemSlot(class_1792 item) {
      for (int i = 9; i < 45; i++) {
         class_1799 stack = mc.field_1724.field_7498.method_7611(i).method_7677();
         if (stack.method_7909() == item) {
            return i;
         }
      }

      return -1;
   }

   private int findTargetSlot(String itemName) {
      return "Helmet".equals(itemName) ? this.findHelmetSlot() : this.findItemSlot(this.getItem(itemName));
   }

   private int findHelmetSlot() {
      for (int i = 9; i < 45; i++) {
         class_1799 stack = mc.field_1724.field_7498.method_7611(i).method_7677();
         if (this.isHelmet(stack)) {
            return i;
         }
      }

      return -1;
   }

   private boolean isHelmet(class_1799 stack) {
      if (stack.method_7960()) {
         return false;
      }

      if (!(stack.method_7909() instanceof class_1738)) {
         return false;
      }

      class_10192 equippable = (class_10192)stack.method_57824(class_9334.field_54196);
      return equippable != null ? equippable.comp_3174() == class_1304.field_6169 : stack.method_7909().toString().toLowerCase().contains("helmet");
   }

   private class_1792 getItem(String name) {
      return switch (name) {
         case "Sphere" -> class_1802.field_8575;
         case "Rune" -> class_1802.field_8450;
         case "Totem" -> class_1802.field_8288;
         case "Gapple" -> class_1802.field_8463;
         case "Shield" -> class_1802.field_8255;
         default -> class_1802.field_8162;
      };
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

   private enum RwPhase {
      IDLE,
      STOP_MOVE,
      PICKUP_SRC,
      PUT_OFFHAND,
      CLOSE_INV,
      DONE;
   }
}
