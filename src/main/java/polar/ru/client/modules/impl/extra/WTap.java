package polar.ru.client.modules.impl.extra;

import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class WTap extends Module {
   private final FloatSetting delay = new FloatSetting("Delay (ticks)", 1.0F, 1.0F, 4.0F, 1.0F);
   private int ticks = 0;

   public WTap() {
      super("WTap", "Releases W for a moment after a hit to reset sprint (extra knockback)", Module.ModuleCategory.COMBAT);
      this.addSettings(this.delay);
   }

   @EventLink
   public void onAttack(EventAttackEntity var1) {
      if (mc.field_1724 != null && var1.getTarget() != null) {
         this.ticks = (int)this.delay.get();
         mc.field_1724.method_5728(false);
      }
   }

   @EventLink
   public void onInput(EventMoveInput var1) {
      if (this.ticks > 0) {
         var1.setForward(0.0F);
         this.ticks--;
      }
   }
}
