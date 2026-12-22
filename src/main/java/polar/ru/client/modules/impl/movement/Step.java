package polar.ru.client.modules.impl.movement;

import net.minecraft.class_1324;
import net.minecraft.class_5134;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Step extends Module {
   public static final Step INSTANCE = new Step();
   private final FloatSetting height = new FloatSetting("Height", 1.0F, 1.0F, 2.5F, 0.5F);

   public Step() {
      super("Step", "Step up full blocks without jumping", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.height);
   }

   @Override
   public void onDisable() {
      this.apply(0.6);
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      this.apply(this.height.get());
   }

   private void apply(double value) {
      if (mc.field_1724 != null) {
         class_1324 attribute = mc.field_1724.method_5996(class_5134.field_47761);
         if (attribute != null) {
            attribute.method_6192(value);
         }
      }
   }
}
