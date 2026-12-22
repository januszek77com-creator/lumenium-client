package polar.ru.api.utils.player;

import net.minecraft.class_1309;
import polar.ru.api.QClient;
import polar.ru.client.modules.impl.combat.ElytraMotion;
import polar.ru.client.modules.impl.combat.ElytraTarget;

public class ElytraTargetUtils implements QClient {
   public static void updateNumber() {
   }

   public static float getJitterYaw(class_1309 entity) {
      return 0.0F;
   }

   public static float getJitterPitch(class_1309 entity) {
      return 0.0F;
   }

   public static boolean canTarget(class_1309 target) {
      if (target == null) {
         return false;
      } else {
         return mc.field_1724.method_7261(1.5F) < 0.94F ? true : mc.field_1724.method_6115();
      }
   }

   public static boolean fullCheck() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
         ElytraMotion elytraMotion = ElytraMotion.INSTANCE;
         return elytraTarget != null && elytraTarget.isEnable() && mc.field_1724.method_6128() && (elytraMotion == null || !elytraMotion.isEnable());
      } else {
         return false;
      }
   }
}
