package polar.ru.client.modules.impl.player;

import net.minecraft.class_2828.class_5911;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class NoFall extends Module {
   public static final NoFall INSTANCE = new NoFall();

   public NoFall() {
      super("NoFall", "Prevents fall damage", Module.ModuleCategory.PLAYER);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.method_1562() != null && !mc.field_1724.method_6128() && mc.field_1724.field_6017 > 2.5F) {
         mc.method_1562().method_52787(new class_5911(true, mc.field_1724.field_5976));
         mc.field_1724.field_6017 = 0.0F;
      }
   }
}
