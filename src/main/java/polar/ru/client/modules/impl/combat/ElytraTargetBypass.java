package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_746;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.mixin.ILivingEntity;

public final class ElytraTargetBypass {
   private static int lastUseTick = -1000;

   private ElytraTargetBypass() {
   }

   public static boolean canUse(class_1792 var0) {
      if (!InventoryUtils.hasItem(var0)) {
         return false;
      }

      ElytraTarget var1 = ElytraTarget.INSTANCE;
      if (var1 != null && var1.isGrimBypassActive()) {
         class_746 var2 = QClient.mc.field_1724;
         if (var2 == null) {
            return false;
         }

         boolean var3 = var1.isAggressiveBypass();
         int var4 = var2.field_6012;
         if (var4 < lastUseTick) {
            lastUseTick = -1000;
         }

         if (var4 - lastUseTick < (var3 ? 4 : 3)) {
            return false;
         }

         if (QClient.mc.field_1755 == null && !var2.method_6115()) {
            int var5 = ((ILivingEntity)var2).getLastAttackedTicks();
            if (var5 < (var3 ? 5 : 3)) {
               return false;
            }

            Aura var6 = ModuleClass.aura;
            if (var6 != null && var6.isEnable()) {
               class_1309 var7 = var6.getTarget();
               if (var7 != null) {
                  double var8 = var2.method_33571().method_1022(var7.method_5829().method_1005());
                  if (var8 < (var3 ? 6.0 : 4.5) && var2.method_7261(0.5F) >= 0.85F) {
                     return false;
                  }
               }
            }

            lastUseTick = var4;
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }
}
