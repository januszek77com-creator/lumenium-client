package polar.ru.client.modules.impl.player;

import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_7923;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AutoArmor extends Module {
   public static final AutoArmor INSTANCE = new AutoArmor();
   private static final String[] TIERS = new String[]{"leather", "golden", "chainmail", "iron", "diamond", "netherite"};
   private static final String[] PIECES = new String[]{"_boots", "_leggings", "_chestplate", "_helmet"};
   private final FloatSetting delay = new FloatSetting("Delay", 150.0F, 50.0F, 1000.0F, 50.0F);
   private long lastClick;

   public AutoArmor() {
      super("AutoArmor", "Equips the best armor from your inventory", Module.ModuleCategory.PLAYER);
      this.addSettings(this.delay);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1761 == null || mc.field_1755 != null || System.currentTimeMillis() - this.lastClick < this.delay.get()) {
         return;
      }

      // trzymany kursorem przedmiot - nie ruszamy ekwipunku
      if (!mc.field_1724.field_7498.method_34255().method_7960()) {
         return;
      }

      for (int armor = 0; armor < 4; armor++) {
         class_1799 worn = mc.field_1724.method_31548().method_7372(armor);
         // elytry nie zdejmujemy
         if (!worn.method_7960() && idOf(worn).equals("elytra")) {
            continue;
         }

         int bestTier = tier(worn, armor);
         int bestSlot = -1;

         for (int slot = 0; slot < 36; slot++) {
            int tier = tier(mc.field_1724.method_31548().method_5438(slot), armor);
            if (tier > bestTier) {
               bestTier = tier;
               bestSlot = slot;
            }
         }

         if (bestSlot >= 0) {
            int from = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            int to = 8 - armor;
            if (worn.method_7960()) {
               this.click(from, class_1713.field_7794);
            } else {
               this.click(from, class_1713.field_7790);
               this.click(to, class_1713.field_7790);
               this.click(from, class_1713.field_7790);
            }

            this.lastClick = System.currentTimeMillis();
            return;
         }
      }
   }

   private void click(int slot, class_1713 action) {
      mc.field_1761.method_2906(mc.field_1724.field_7498.field_7763, slot, 0, action, mc.field_1724);
   }

   private static String idOf(class_1799 stack) {
      return class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
   }

   // -1 = to nie jest ta czesc zbroi; im wyzej, tym lepsza
   private static int tier(class_1799 stack, int armor) {
      if (stack.method_7960()) {
         return -1;
      }

      String id = idOf(stack);
      if (armor == 3 && id.equals("turtle_helmet")) {
         return 3;
      }

      for (int i = 0; i < TIERS.length; i++) {
         if (id.equals(TIERS[i] + PIECES[armor])) {
            return i;
         }
      }

      return -1;
   }
}
