package polar.ru.client.modules.impl.player;

import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.mixin.ILivingEntity;

public class NoJumpDelay extends Module {
   public static NoJumpDelay INSTANCE = new NoJumpDelay();

   public NoJumpDelay() {
      super("NoJumpDelay", "Removes the jump delay", Module.ModuleCategory.PLAYER);
   }

   @EventLink
   public void onEvent(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         ((ILivingEntity)mc.field_1724).setJumpingCooldown(0);
      }
   }
}
