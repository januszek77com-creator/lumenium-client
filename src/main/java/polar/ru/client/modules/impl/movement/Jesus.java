package polar.ru.client.modules.impl.movement;

import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class Jesus extends Module {
   public static final Jesus INSTANCE = new Jesus();

   public Jesus() {
      super("Jesus", "Walk on water and lava", Module.ModuleCategory.MOVEMENT);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1724.method_5715() || mc.field_1724.method_6128()) {
         return;
      }

      class_243 v = mc.field_1724.method_18798();
      if (mc.field_1724.method_5799() || mc.field_1724.method_5771()) {
         mc.field_1724.method_18800(v.field_1352, 0.11, v.field_1350);
      } else if (v.field_1351 <= 0.0 && !mc.field_1687.method_8320(mc.field_1724.method_24515().method_10074()).method_26227().method_15769()) {
         double height = mc.field_1724.method_23318() - Math.floor(mc.field_1724.method_23318());
         if (height < 0.1) {
            mc.field_1724.method_18800(v.field_1352, 0.0, v.field_1350);
            mc.field_1724.method_24830(true);
         }
      }
   }
}
