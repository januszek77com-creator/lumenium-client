package polar.ru.client.modules.impl.combat;

import net.minecraft.class_2246;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBlockCollide;
import polar.ru.client.modules.Module;

public class NoControllerWeb extends Module {
   public static NoControllerWeb INSTANCE = new NoControllerWeb();

   public NoControllerWeb() {
      super("NoControllerWeb", "Allows breaking and hitting through cobwebs", Module.ModuleCategory.COMBAT);
   }

   @EventLink
   public void onBlockCollide(EventBlockCollide e) {
      if (mc.field_1687 != null && e.getPos() != null && mc.field_1687.method_8320(e.getPos()).method_26204() == class_2246.field_10343) {
         e.setCancelled(true);
      }
   }
}
