package polar.ru.client.modules.impl.extra;

import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class Eagle extends Module {
   private final BooleanSetting onlyDown = new BooleanSetting("Only Looking Down", false);

   public Eagle() {
      super("Eagle", "Auto-sneaks at block edges to help bridging", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.onlyDown);
   }

   @EventLink
   public void onInput(EventMoveInput var1) {
      if (X.ready()) {
         class_746 var2 = mc.field_1724;
         if (var2.method_24828()) {
            if (!this.onlyDown.isState() || !(var2.method_36455() < 60.0F)) {
               if (!X.solidBelow(var2.method_23317(), var2.method_23318(), var2.method_23321())) {
                  var1.setSneak(true);
               }
            }
         }
      }
   }
}
