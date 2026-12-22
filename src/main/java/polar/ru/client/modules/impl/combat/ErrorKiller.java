package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2338;
import net.minecraft.class_2401;
import net.minecraft.class_2560;
import net.minecraft.class_3965;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class ErrorKiller extends Module {
   public static ErrorKiller INSTANCE = new ErrorKiller();
   private final FloatSetting webDelay = new FloatSetting("Web Delay", 150.0F, 1.0F, 500.0F, 5.0F);
   private final FloatSetting blockDelay = new FloatSetting("Block Delay", 100.0F, 1.0F, 500.0F, 5.0F);
   private final BooleanSetting moveFix = new BooleanSetting("Move Fix", true);
   private final BlockSelectSetting blockFilter = new BlockSelectSetting("Block Filter");
   private int step = -1;
   private long lastStepTime = 0L;
   private boolean lastUsePressed = false;
   private boolean moveFixSprint = false;
   private int originalSlot = -1;
   private class_3965 target = null;
   private ErrorKiller.Mode currentMode = ErrorKiller.Mode.COBWEB;
   private boolean useOriginalSlotForPlace = false;

   private ErrorKiller() {
      super("ErrorKiller", "Anti error-killer lever macro", Module.ModuleCategory.MISC);
      this.addSettings(this.webDelay, this.blockDelay, this.moveFix, this.blockFilter);
   }

   @Override
   public void onDisable() {
      this.reset();
      this.lastUsePressed = false;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null) {
         this.reset();
         this.lastUsePressed = false;
      } else if (mc.field_1755 != null) {
         this.lastUsePressed = false;
      } else if (this.isHeadInCobweb()) {
         this.lastUsePressed = false;
         this.reset();
      } else if (this.step == -1) {
         this.detectAutoTrigger();
      } else {
         this.applyMoveFix();
         this.runMacro();
      }
   }

   private void reset() {
      if (mc.field_1724 != null && this.originalSlot != -1) {
         mc.field_1724.method_31548().field_7545 = this.originalSlot;
      }

      this.step = -1;
      this.target = null;
      this.originalSlot = -1;
      this.currentMode = ErrorKiller.Mode.COBWEB;
      this.currentMode = ErrorKiller.Mode.COBWEB;
      this.useOriginalSlotForPlace = false;
      this.moveFixSprint = false;
   }

   private void detectAutoTrigger() {
      boolean usePressed = mc.field_1690.field_1904.method_1434();
      if (usePressed && !this.lastUsePressed && this.step == -1) {
         this.lastUsePressed = true;
         class_1799 handStack = mc.field_1724.method_6047();
         if (this.isValidTriggerItem(handStack) && mc.field_1765 instanceof class_3965 bhr && this.isTargetingPlacementOnTrigger(bhr)) {
            this.originalSlot = mc.field_1724.method_31548().field_7545;
            this.target = this.normalizeLeverTarget(bhr);
            if (handStack.method_31574(class_1802.field_8786)) {
               this.currentMode = ErrorKiller.Mode.COBWEB;
               this.useOriginalSlotForPlace = false;
            } else {
               this.currentMode = ErrorKiller.Mode.OBSIDIAN;
               this.useOriginalSlotForPlace = true;
            }

            this.moveFixSprint = this.moveFix.isState() && (mc.field_1724.method_5624() || mc.field_1690.field_1867.method_1434());
            this.step = 0;
         }
      } else {
         this.lastUsePressed = usePressed;
      }
   }

   private boolean isValidTriggerItem(class_1799 stack) {
      if (stack == null || stack.method_7960()) {
         return false;
      }

      if (stack.method_31574(class_1802.field_8786)) {
         return true;
      }

      class_1792 item = stack.method_7909();
      if (!(item instanceof class_1747)) {
         return false;
      }

      class_2248 block = ((class_1747)item).method_7711();
      return mc.field_1687 != null && block.method_9564().method_26234(mc.field_1687, class_2338.field_10980);
   }

   private boolean isTargetingPlacementOnTrigger(class_3965 bhr) {
      if (mc.field_1687 == null) {
         return false;
      } else {
         class_2338 pos = bhr.method_17777();
         if (!(mc.field_1687.method_8320(pos).method_26204() instanceof class_2401) && !(mc.field_1687.method_8320(pos).method_26204() instanceof class_2269)) {
            class_2338 offsetPos = pos.method_10093(bhr.method_17780());
            return mc.field_1687.method_8320(offsetPos).method_26204() instanceof class_2401
               || mc.field_1687.method_8320(offsetPos).method_26204() instanceof class_2269;
         } else {
            return true;
         }
      }
   }

   private class_3965 normalizeLeverTarget(class_3965 bhr) {
      if (mc.field_1687 != null && bhr != null) {
         class_2338 pos = bhr.method_17777();
         return (mc.field_1687.method_8320(pos).method_26204() instanceof class_2401 || mc.field_1687.method_8320(pos).method_26204() instanceof class_2269)
               && !mc.field_1687.method_8320(pos.method_10093(bhr.method_17780().method_10153())).method_26215()
            ? new class_3965(bhr.method_17784(), bhr.method_17780(), pos.method_10093(bhr.method_17780().method_10153()), bhr.method_17781())
            : bhr;
      } else {
         return bhr;
      }
   }

   private boolean isHeadInCobweb() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_2338 headPos = mc.field_1724.method_24515().method_10084();
         return mc.field_1687.method_8320(headPos).method_26204() instanceof class_2560;
      } else {
         return false;
      }
   }

   private void runMacro() {
      long now = System.currentTimeMillis();
      int fluidBucket = -1;
      int emptyBucket = -1;
      int placeSlot = -1;
      boolean placeCobweb = this.currentMode == ErrorKiller.Mode.COBWEB;
      class_1792 placeItem = placeCobweb ? class_1802.field_8786 : class_1802.field_8281;
      if (mc.field_1724 != null && mc.field_1761 != null) {
         for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_31574(class_1802.field_8705) || stack.method_31574(class_1802.field_8187)) {
               fluidBucket = i;
            }

            if (stack.method_31574(class_1802.field_8550)) {
               emptyBucket = i;
            }

            if (stack.method_31574(placeItem)) {
               placeSlot = i;
            }
         }

         boolean filtered = !this.blockFilter.isEmpty();
         if (filtered) {
            placeSlot = this.findFilteredSlot();
         }

         if (!placeCobweb
            && this.useOriginalSlotForPlace
            && this.originalSlot >= 0
            && this.originalSlot <= 8
            && (!filtered || this.slotAllowed(this.originalSlot))) {
            placeSlot = this.originalSlot;
         }

         int delayMs = (int)(this.currentMode == ErrorKiller.Mode.OBSIDIAN ? this.blockDelay.get() : this.webDelay.get());
         if (delayMs < 1) {
            delayMs = 1;
         }

         class_3965 bhr = this.target;
         if (bhr == null && mc.field_1765 instanceof class_3965) {
            bhr = this.normalizeLeverTarget((class_3965)mc.field_1765);
         }

         if (delayMs <= 1) {
            if (fluidBucket != -1 && placeSlot != -1 && bhr != null) {
               mc.field_1724.method_31548().field_7545 = fluidBucket;
               mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
               this.applyMoveFix();
               int toPickUp = fluidBucket != -1 ? fluidBucket : emptyBucket;
               if (toPickUp != -1) {
                  mc.field_1724.method_31548().field_7545 = toPickUp;
                  mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                  this.applyMoveFix();
               }

               mc.field_1724.method_31548().field_7545 = placeSlot;
               mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, bhr);
               this.applyMoveFix();
            }

            this.reset();
         } else {
            switch (this.step) {
               case 0:
                  if (fluidBucket != -1) {
                     mc.field_1724.method_31548().field_7545 = fluidBucket;
                     mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                     this.applyMoveFix();
                     this.lastStepTime = now;
                     this.step = 1;
                  } else {
                     this.reset();
                  }
                  break;
               case 1:
                  if (now - this.lastStepTime >= delayMs) {
                     this.step = 2;
                  }
                  break;
               case 2:
                  int toPick = fluidBucket != -1 ? fluidBucket : emptyBucket;
                  if (toPick != -1) {
                     mc.field_1724.method_31548().field_7545 = toPick;
                     mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                     this.applyMoveFix();
                  }

                  this.step = 3;
                  break;
               case 3:
                  if (placeSlot != -1 && bhr != null) {
                     mc.field_1724.method_31548().field_7545 = placeSlot;
                     mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, bhr);
                     this.applyMoveFix();
                  }

                  this.reset();
                  break;
               default:
                  this.reset();
            }
         }
      } else {
         this.reset();
      }
   }

   private int findFilteredSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (stack != null && !stack.method_7960() && stack.method_7909() instanceof class_1747 bi && this.blockFilter.allows(bi.method_7711())) {
            return i;
         }
      }

      return -1;
   }

   private boolean slotAllowed(int slot) {
      if (slot >= 0 && slot <= 8) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         return stack != null && !stack.method_7960() && stack.method_7909() instanceof class_1747 bi && this.blockFilter.allows(bi.method_7711());
      } else {
         return false;
      }
   }

   private void applyMoveFix() {
      if (this.moveFixSprint
         && mc.field_1724 != null
         && mc.field_1690 != null
         && !mc.field_1690.field_1832.method_1434()
         && mc.field_1690.field_1894.method_1434()) {
         mc.field_1724.method_5728(true);
      }
   }

   private enum Mode {
      COBWEB,
      OBSIDIAN;
   }
}
