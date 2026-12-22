package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class Surround extends Module {
   public static final Surround INSTANCE = new Surround();
   private static final class_2350[] SIDES = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039};

   public Surround() {
      super("Surround", "Places obsidian around your feet", Module.ModuleCategory.COMBAT);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null || !mc.field_1724.method_24828()) {
         return;
      }

      int slot = PlaceUtil.findHotbar(class_1802.field_8281);
      if (slot < 0) {
         return;
      }

      class_2338 feet = mc.field_1724.method_24515();
      int previous = mc.field_1724.method_31548().field_7545;
      int placed = 0;

      for (class_2350 side : SIDES) {
         class_2338 target = feet.method_10093(side);
         if (placed < 2 && mc.field_1687.method_8320(target).method_45474()) {
            if (placed == 0) {
               PlaceUtil.select(slot);
            }

            if (!PlaceUtil.place(target)) {
               PlaceUtil.place(target.method_10074());
            }

            placed++;
         }
      }

      if (placed > 0) {
         PlaceUtil.select(previous);
      }
   }
}
