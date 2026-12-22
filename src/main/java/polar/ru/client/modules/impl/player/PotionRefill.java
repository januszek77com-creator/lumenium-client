package polar.ru.client.modules.impl.player;

import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_490;
import net.minecraft.class_9334;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventTickPre;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class PotionRefill extends Module {
   public static PotionRefill INSTANCE = new PotionRefill();
   private final BooleanSetting splashOnly = new BooleanSetting("Splash Only", true);
   private final BooleanSetting silentScreen = new BooleanSetting("Silent Screen", false);
   private final FloatSetting delay = new FloatSetting("Delay", 2.0F, 0.0F, 20.0F, 1.0F);
   private int clickDelayTicks = 0;

   public PotionRefill() {
      super("Potion Refill", "Moves instant-health potions to the hotbar (Silent Screen works without opening your inventory)", Module.ModuleCategory.PLAYER);
      this.addSettings(this.splashOnly, this.silentScreen, this.delay);
   }

   @Override
   public void onEnable() {
      this.clickDelayTicks = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.clickDelayTicks = 0;
      super.onDisable();
   }

   private static boolean isHealingPotion(class_1799 stack, boolean splashOnly) {
      if (!stack.method_7960()) {
         class_1792 item = stack.method_7909();
         if (splashOnly) {
            if (item != class_1802.field_8436) {
               return false;
            }
         } else if (item != class_1802.field_8436 && item != class_1802.field_8574) {
            return false;
         }

         class_1844 contents = (class_1844)stack.method_57824(class_9334.field_49651);
         if (contents == null) {
            return false;
         }

         for (class_1293 effect : contents.method_57397()) {
            if (effect.method_5579() == class_1294.field_5915) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean hasHotbarDestination(class_1703 handler, class_1799 source) {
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

   @EventLink
   public void onTickPre(EventTickPre event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && !mc.field_1724.method_7325()) {
         boolean silent = this.silentScreen.isState();
         if (silent) {
            if (mc.field_1724.field_7512 != mc.field_1724.field_7498) {
               return;
            }
         } else if (!(mc.field_1755 instanceof class_490)) {
            return;
         }

         class_1703 handler = (class_1703)(silent ? mc.field_1724.field_7498 : mc.field_1724.field_7512);
         if (handler == null || handler.field_7761.size() <= 45) {
            return;
         }

         if (this.clickDelayTicks > 0) {
            this.clickDelayTicks--;
         } else {
            boolean splashOnly = this.splashOnly.isState();

            for (int slot = 9; slot < 36; slot++) {
               class_1735 invSlot = (class_1735)handler.field_7761.get(slot);
               if (invSlot.method_7681() && isHealingPotion(invSlot.method_7677(), splashOnly) && this.hasHotbarDestination(handler, invSlot.method_7677())) {
                  mc.field_1761.method_2906(handler.field_7763, slot, 0, class_1713.field_7794, mc.field_1724);
                  this.clickDelayTicks = Math.round(this.delay.get());
                  return;
               }
            }
         }
      }
   }
}
