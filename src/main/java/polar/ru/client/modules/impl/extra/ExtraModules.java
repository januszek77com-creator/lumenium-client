package polar.ru.client.modules.impl.extra;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;

public class ExtraModules implements ClientModInitializer {
   private static boolean done = false;

   public void onInitializeClient() {
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> tryRegister());
   }

   private static void tryRegister() {
      if (!done && ModuleClass.INSTANCE != null) {
         try {
            List var0 = (List)ModuleClass.class.getMethod("getObject").invoke(ModuleClass.INSTANCE);
            if (var0 == null || var0.isEmpty()) {
               return;
            }

            var0.add(new AutoGapple());
            var0.add(new AutoWindCharge());
            var0.add(new WTap());
            var0.add(new SafeWalk());
            var0.add(new Eagle());
            var0.add(new AutoEat());
            var0.add(new ChestStealer());
            var0.add(new InventoryManager());
            var0.add(new AutoShield());
            var0.add(new SkeletonESP());
            var0.add(CrystalAura.INSTANCE);
            done = true;
         } catch (Throwable var1) {
            done = true;
            var1.printStackTrace();
         }
      }
   }
}
