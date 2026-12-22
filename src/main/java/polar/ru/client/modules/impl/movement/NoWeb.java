package polar.ru.client.modules.impl.movement;

import net.minecraft.class_2246;
import net.minecraft.class_2338;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.player.MoveUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public class NoWeb extends Module {
   public static NoWeb INSTANCE = new NoWeb();
   private final ModeSetting mode = new ModeSetting("Mode", "CakeWorld", "CakeWorld", "ReallyWorld");

   public NoWeb() {
      super("NoWeb", "Removes cobweb slowdown", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode);
   }

   @EventLink
   @Convert(Convert.ConvertType.ULTRA)
   public void onUpdate(EventUpdate eventUpdate) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.mode.is("CakeWorld") && (!mc.field_1724.method_5715() || !mc.field_1724.method_24828())) {
         boolean headInWeb = false;
         boolean feetInWeb = false;

         label86:
         for (double x = -0.295; x <= 0.295; x += 0.05) {
            for (double z = -0.295; z <= 0.295; z += 0.05) {
               for (double y = mc.field_1724.method_5751(); y >= 0.0; y -= 0.1) {
                  class_2338 headPos = class_2338.method_49637(
                     mc.field_1724.method_23317() + x, mc.field_1724.method_23318() + y, mc.field_1724.method_23321() + z
                  );
                  if (mc.field_1687.method_8320(headPos).method_26204() == class_2246.field_10343) {
                     headInWeb = true;
                     continue label86;
                  }
               }
            }
         }

         if (!headInWeb) {
            label66:
            for (double x = -0.295; x <= 0.295; x += 0.05) {
               for (double z = -0.295; z <= 0.295; z += 0.05) {
                  class_2338 pos = class_2338.method_49637(mc.field_1724.method_23317() + x, mc.field_1724.method_23318(), mc.field_1724.method_23321() + z);
                  if (mc.field_1687.method_8320(pos).method_26204() == class_2246.field_10343) {
                     feetInWeb = true;
                     break label66;
                  }
               }
            }
         }

         class_2338 aboveHeadPos = class_2338.method_49637(
            mc.field_1724.method_23317(), mc.field_1724.method_23318() + mc.field_1724.method_5751() + 0.3F, mc.field_1724.method_23321()
         );
         if (!headInWeb && !feetInWeb && mc.field_1687.method_8320(aboveHeadPos).method_26204() == class_2246.field_10343) {
            headInWeb = true;
         }

         if (headInWeb || feetInWeb) {
            if (mc.field_1690.field_1903.method_1434()) {
               mc.field_1724.method_18800(0.0, 1.4, 0.0);
            } else if (mc.field_1690.field_1832.method_1434()) {
               mc.field_1724.method_18800(0.0, -3.5, 0.0);
            } else {
               mc.field_1724.method_18800(0.0, 0.0, 0.0);
            }

            MoveUtils.setMotion(0.6);
         }
      }
   }
}
