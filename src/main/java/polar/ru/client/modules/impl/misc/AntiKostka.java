package polar.ru.client.modules.impl.misc;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_490;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.notification.NotificationManager;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AntiKostka extends Module {
   public static AntiKostka INSTANCE = new AntiKostka();
   private final FloatSetting speed = new FloatSetting("Speed", 0.5F, 0.0F, 1.0F, 0.05F);
   private final BindSetting restoreBind = new BindSetting("Restore Bind", -1);
   private final LinkedList<List<class_1799>> tickHistory = new LinkedList<>();
   private List<class_1799> savedCleanState = null;
   private final List<Runnable> actionQueue = new ArrayList<>();
   private boolean restoring = false;
   private int reactionWindowTimer = 0;
   private int cooldownTimer = 0;
   private float actionBudget = 0.0F;

   private AntiKostka() {
      super("AntiKostka", "Restores your hotbar after a hotbar-swap scam", Module.ModuleCategory.MISC);
      this.addSettings(this.speed, this.restoreBind);
   }

   @Override
   public void onDisable() {
      this.reset();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null) {
         this.reset();
      } else {
         if (this.cooldownTimer > 0) {
            this.cooldownTimer--;
            this.tickHistory.clear();
         }

         if (!this.restoring && this.cooldownTimer <= 0 && mc.field_1755 == null) {
            ArrayList<class_1799> currentHotbar = new ArrayList<>();

            for (int i = 0; i < 9; i++) {
               currentHotbar.add(((class_1799)mc.field_1724.method_31548().field_7547.get(i)).method_7972());
            }

            this.tickHistory.addFirst(currentHotbar);
            if (this.tickHistory.size() > 7) {
               this.tickHistory.removeLast();
            }

            if (this.tickHistory.size() == 7 && this.reactionWindowTimer <= 0) {
               List<class_1799> old = this.tickHistory.getLast();
               int diff = 0;

               for (int i = 0; i < 9; i++) {
                  if (!stacksMatch(currentHotbar.get(i), old.get(i))) {
                     diff++;
                  }
               }

               if (diff >= 3) {
                  this.savedCleanState = new ArrayList<>(old);
                  this.reactionWindowTimer = 100;
               }
            }
         }

         if (this.reactionWindowTimer > 0) {
            this.reactionWindowTimer--;
         }

         if (!this.actionQueue.isEmpty() && mc.field_1755 instanceof class_490) {
            float spd = this.getSpeedMultiplier();
            int limit = Math.max(1, (int)Math.floor(this.actionBudget += spd));

            for (int ix = 0; ix < limit && !this.actionQueue.isEmpty(); ix++) {
               this.actionQueue.remove(0).run();
               this.actionBudget--;
            }

            if (this.actionQueue.isEmpty()) {
               this.actionBudget = 0.0F;
               this.restoring = false;
               this.cooldownTimer = 25;
               if (mc.field_1724 != null) {
                  mc.field_1724.method_7346();
               }

               NotificationManager.pushCustom("Your Hotbar Has Been Fixed", this.getCategory().getIcons());
            }
         } else if (this.actionQueue.isEmpty()) {
            this.actionBudget = 0.0F;
         }
      }
   }

   @EventLink
   public void onBinding(EventBinding event) {
      if (mc.field_1755 == null && mc.field_1724 != null) {
         int key = event.getKey();
         if (key == this.restoreBind.getKey() && this.restoreBind.getKey() != -1) {
            this.triggerManual();
         }
      }
   }

   private void triggerManual() {
      if (mc.field_1724 != null && !this.restoring && this.reactionWindowTimer > 0 && this.savedCleanState != null && mc.field_1755 == null) {
         this.stopAllMovement();
         this.executeRestore(this.savedCleanState);
         this.reactionWindowTimer = 0;
      }
   }

   private void stopAllMovement() {
      if (mc.field_1690 != null) {
         mc.field_1690.field_1894.method_23481(false);
         mc.field_1690.field_1881.method_23481(false);
         mc.field_1690.field_1913.method_23481(false);
         mc.field_1690.field_1849.method_23481(false);
      }
   }

   private void executeRestore(List<class_1799> target) {
      if (target != null && mc.field_1761 != null) {
         this.restoring = true;
         this.actionBudget = 0.0F;
         this.actionQueue.clear();
         mc.method_1507(new class_490(mc.field_1724));

         for (int i = 0; i < 9; i++) {
            int tSlot = i;
            class_1799 goal = target.get(i);
            if (!goal.method_7960()) {
               this.actionQueue.add(() -> {
                  if (mc.field_1724 != null && mc.field_1761 != null) {
                     int found = -1;

                     for (int j = 0; j < mc.field_1724.method_31548().method_5439(); j++) {
                        if (stacksMatch(mc.field_1724.method_31548().method_5438(j), goal)) {
                           found = j;
                           break;
                        }
                     }

                     if (found != -1 && found != tSlot) {
                        int winSlot = found < 9 ? found + 36 : found;
                        mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, winSlot, tSlot, class_1713.field_7791, mc.field_1724);
                     }
                  }
               });
            }
         }
      }
   }

   private void reset() {
      this.restoring = false;
      this.reactionWindowTimer = 0;
      this.cooldownTimer = 0;
      this.actionBudget = 0.0F;
      this.tickHistory.clear();
      this.actionQueue.clear();
      this.savedCleanState = null;
   }

   private float getSpeedMultiplier() {
      float v = this.speed.get();
      if (Float.isNaN(v) || Float.isInfinite(v)) {
         v = 0.0F;
      }

      if (v < 0.0F) {
         v = 0.0F;
      }

      if (v > 1.0F) {
         v = 1.0F;
      }

      return 1.0F + v;
   }

   private static boolean stacksMatch(class_1799 a, class_1799 b) {
      if (a == b) {
         return true;
      } else if (a != null && b != null) {
         return a.method_7947() != b.method_7947() ? false : class_1799.method_31577(a, b);
      } else {
         return false;
      }
   }
}
