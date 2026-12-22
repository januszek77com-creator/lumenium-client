package polar.ru.client.modules.impl.player;

import net.minecraft.class_2338;
import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class AntiVoid extends Module {
   public static final AntiVoid INSTANCE = new AntiVoid();
   private class_243 safePos;

   public AntiVoid() {
      super("AntiVoid", "Pulls you back when falling into the void", Module.ModuleCategory.PLAYER);
   }

   @Override
   public void onEnable() {
      this.safePos = null;
      super.onEnable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.safePos = null;
         return;
      }

      if (mc.field_1724.method_24828()) {
         this.safePos = mc.field_1724.method_19538();
      } else if (this.safePos != null && !mc.field_1724.method_6128() && mc.field_1724.field_6017 > 5.0F && this.isOverVoid()) {
         mc.field_1724.method_5814(this.safePos.field_1352, this.safePos.field_1351, this.safePos.field_1350);
         mc.field_1724.method_18800(0.0, 0.0, 0.0);
         mc.field_1724.field_6017 = 0.0F;
      }
   }

   private boolean isOverVoid() {
      class_2338 pos = mc.field_1724.method_24515();

      for (int y = pos.method_10264(); y >= mc.field_1687.method_31607(); y--) {
         if (!mc.field_1687.method_8320(new class_2338(pos.method_10263(), y, pos.method_10260())).method_26215()) {
            return false;
         }
      }

      return true;
   }
}
