package polar.ru.client.modules.impl.player;

import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventTickPre;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.mixin.IMinecraftClientAccessor;

public class FastPlace extends Module {
   public static FastPlace INSTANCE = new FastPlace();
   private final FloatSetting delay = new FloatSetting("Delay", 0.0F, 0.0F, 4.0F, 1.0F);

   public FastPlace() {
      super("Fast Place", "Removes the vanilla 4-tick block placement cooldown", Module.ModuleCategory.PLAYER);
      this.addSettings(this.delay);
   }

   @EventLink
   public void onTickPre(EventTickPre event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         IMinecraftClientAccessor client = (IMinecraftClientAccessor)mc;
         int minDelay = Math.round(this.delay.get());
         if (client.getItemUseCooldown() > minDelay) {
            client.setItemUseCooldown(minDelay);
         }
      }
   }
}
