package polar.ru.client.modules.impl.movement;

import net.minecraft.class_243;
import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Spider extends Module {
   public static final Spider INSTANCE = new Spider();
   private final FloatSetting speed = new FloatSetting("Speed", 0.2F, 0.05F, 0.6F, 0.01F);

   public Spider() {
      super("Spider", "Hold space next to a wall to climb it", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.speed);
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      class_746 var2 = mc.field_1724;
      if (var2 != null && mc.field_1687 != null && mc.field_1690 != null) {
         if (mc.field_1690.field_1903.method_1434()) {
            if (!var2.method_6128() && !var2.method_5799()) {
               if (var2.field_5976) {
                  class_243 var3 = var2.method_18798();
                  var2.method_18800(var3.field_1352, this.speed.get(), var3.field_1350);
               }
            }
         }
      }
   }
}
