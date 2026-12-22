package polar.ru.client.modules.impl.player;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.mixin.IMinecraftClientAccessor;

public class FastExp extends Module {
   public static FastExp INSTANCE = new FastExp();

   public FastExp() {
      super("FastExp", "Allows throwing XP bottles without delay", Module.ModuleCategory.PLAYER);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null) {
         class_1799 stack = mc.field_1724.method_6047();
         if (stack.method_31574(class_1802.field_8287)) {
            ((IMinecraftClientAccessor)mc).setItemUseCooldown(0);
         }
      }
   }
}
