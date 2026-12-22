package polar.ru.client.modules.impl.movement;

import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1890;
import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class TridentBoost extends Module {
   public static TridentBoost INSTANCE = new TridentBoost();
   private final BooleanSetting glide = new BooleanSetting("Glide", true);
   private final BooleanSetting glideUp = new BooleanSetting("Glide Up", true).visible(() -> this.glide.isState());

   public TridentBoost() {
      super("Trident Boost", "Riptide flight without water", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.glide, this.glideUp);
   }

   public boolean shouldBypassWater() {
      return this.isEnable() && mc.field_1724 != null
         ? this.hasRiptide(mc.field_1724.method_6118(class_1304.field_6173)) || this.hasRiptide(mc.field_1724.method_6118(class_1304.field_6171))
         : false;
   }

   public boolean hasRiptide(class_1799 stack) {
      return stack != null && stack.method_31574(class_1802.field_8547) ? class_1890.method_60123(stack, mc.field_1724) > 0.0F : false;
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.isEnable() && this.glide.isState() && mc.field_1724 != null && mc.field_1687 != null) {
         if (this.hasRiptide(mc.field_1724.method_6118(class_1304.field_6173)) || this.hasRiptide(mc.field_1724.method_6118(class_1304.field_6171))) {
            if (!mc.field_1724.method_5799() && !mc.field_1724.method_6128() && !mc.field_1724.method_24828()) {
               class_243 velocity = mc.field_1724.method_18798();
               boolean jumpHeld = this.glideUp.isState() && mc.field_1690.field_1903.method_1434();
               if (jumpHeld) {
                  if (velocity.field_1351 < 0.3) {
                     mc.field_1724.method_18799(new class_243(velocity.field_1352, 0.3, velocity.field_1350));
                  }
               } else if (velocity.field_1351 < -0.28) {
                  mc.field_1724.method_18799(new class_243(velocity.field_1352 * 0.985, -0.075, velocity.field_1350 * 0.985));
               }
            }
         }
      }
   }
}
