package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2868;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoMaceSwap extends Module {
   public static final AutoMaceSwap INSTANCE = new AutoMaceSwap();
   private final FloatSetting returnDelay = new FloatSetting("Return Delay", 1.0F, 1.0F, 10.0F, 1.0F);
   private int returnSlot = -1;
   private int returnInvSlot = -1;
   private int delayTicks = 0;
   private boolean armorLogged = false;

   private void armor(String where, Throwable t) {
      if (!this.armorLogged) {
         this.armorLogged = true;
         System.out.println("[Lumenium] AutoMaceSwap disabled handler " + where + " after error: " + t);
      }
   }

   private AutoMaceSwap() {
      super(
         "AutoMaceSwap",
         "Whenever you hit a player the hit registers with a mace: swaps in 1 tick, then swaps back to your item after the set ticks",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.returnDelay);
   }

   @Override
   public void onDisable() {
      if (this.returnSlot != -1) {
         this.restore();
      }

      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      try {
         if (mc.field_1724 != null
            && mc.field_1687 != null
            && mc.method_1562() != null
            && mc.field_1755 == null
            && event.getPlayer() == mc.field_1724
            && event.getTarget() instanceof class_1657
            && this.delayTicks <= 0) {
            if (this.returnSlot != -1) {
               this.restore();
            }

            class_1799 held = mc.field_1724.method_6047();
            if (!held.method_7960() && !held.method_31574(class_1802.field_49814)) {
               int current = mc.field_1724.method_31548().field_7545;
               int maceSlot = this.findMaceHotbarSlot();
               if (maceSlot != -1) {
                  if (maceSlot != current) {
                     mc.field_1724.method_31548().field_7545 = maceSlot;
                     mc.method_1562().method_52787(new class_2868(maceSlot));
                     this.returnSlot = current;
                     this.returnInvSlot = -1;
                     this.delayTicks = Math.max(1, Math.round(this.returnDelay.get()));
                  }
               } else {
                  int maceInv = this.findMaceInventorySlot();
                  if (maceInv != -1) {
                     mc.field_1761.method_2906(0, maceInv, current, class_1713.field_7791, mc.field_1724);
                     this.returnSlot = current;
                     this.returnInvSlot = maceInv;
                     this.delayTicks = Math.max(1, Math.round(this.returnDelay.get()));
                  }
               }
            }
         }
      } catch (Throwable var6) {
         this.armor("onAttack", var6);
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      try {
         if (this.delayTicks > 0) {
            this.delayTicks--;
            if (this.delayTicks == 0) {
               try {
                  this.restore();
               } catch (Throwable var3) {
                  this.returnSlot = -1;
                  this.returnInvSlot = -1;
                  this.delayTicks = 0;
                  this.armor("restore", var3);
               }
            }
         }
      } catch (Throwable var4) {
         this.armor("onUpdate", var4);
      }
   }

   private void restore() {
      if (mc.field_1724 != null && mc.method_1562() != null && mc.field_1761 != null) {
         if (this.returnInvSlot != -1) {
            mc.field_1761.method_2906(0, this.returnInvSlot, this.returnSlot, class_1713.field_7791, mc.field_1724);
         } else if (this.returnSlot != -1) {
            mc.field_1724.method_31548().field_7545 = this.returnSlot;
            mc.method_1562().method_52787(new class_2868(this.returnSlot));
         }
      }

      this.returnSlot = -1;
      this.returnInvSlot = -1;
      this.delayTicks = 0;
   }

   private int findMaceHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_31574(class_1802.field_49814)) {
            return i;
         }
      }

      return -1;
   }

   private int findMaceInventorySlot() {
      for (int i = 9; i < 36; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_31574(class_1802.field_49814)) {
            return i;
         }
      }

      return -1;
   }
}
