package polar.ru.client.modules.impl.extra;

import net.minecraft.class_243;
import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMove;
import polar.ru.client.modules.Module;

public class SafeWalk extends Module {
   public SafeWalk() {
      super("Safe Walk", "You can't walk off block edges", Module.ModuleCategory.MOVEMENT);
   }

   @EventLink
   public void onMove(EventMove var1) {
      if (X.ready()) {
         class_746 var2 = mc.field_1724;
         if (var2.method_24828()) {
            class_243 var3 = var1.getMovePos();
            if (var3 != null) {
               double var4 = var3.field_1352;
               double var6 = var3.field_1350;
               double var8 = var2.method_23317();
               double var10 = var2.method_23318();
               double var12 = var2.method_23321();

               while (var4 != 0.0 && !X.supported(var8 + var4, var10, var12, 0.3)) {
                  var4 = Math.abs(var4) <= 0.05 ? 0.0 : var4 - Math.copySign(0.05, var4);
               }

               while (var6 != 0.0 && !X.supported(var8, var10, var12 + var6, 0.3)) {
                  var6 = Math.abs(var6) <= 0.05 ? 0.0 : var6 - Math.copySign(0.05, var6);
               }

               while (var4 != 0.0 && var6 != 0.0 && !X.supported(var8 + var4, var10, var12 + var6, 0.3)) {
                  var4 = Math.abs(var4) <= 0.05 ? 0.0 : var4 - Math.copySign(0.05, var4);
                  var6 = Math.abs(var6) <= 0.05 ? 0.0 : var6 - Math.copySign(0.05, var6);
               }

               var1.setMovePos(new class_243(var4, var3.field_1351, var6));
            }
         }
      }
   }
}
