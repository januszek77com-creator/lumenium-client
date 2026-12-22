package polar.ru.client.modules.impl.combat.components;

import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import polar.ru.api.QClient;
import polar.ru.client.modules.impl.combat.ElytraTarget;
import polar.ru.client.modules.impl.combat.components.gcd.GCDUtil;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public abstract class RotationsSystem implements QClient {
   public class_241 rotate = class_241.field_1340;

   public abstract void updateRotations(class_1309 var1);

   public static class_241 correctRotation(float yaw, float pitch) {
      if ((yaw != -90.0F || pitch != 90.0F) && yaw != -180.0F) {
         float gcd = GCDUtil.getGCD();
         yaw -= yaw % gcd;
         pitch -= pitch % gcd;
         return new class_241(yaw, pitch);
      } else {
         return new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
      }
   }

   protected boolean shouldUseElytraPredict(class_1309 target) {
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      return mc.field_1724 != null
         && target != null
         && mc.field_1724.method_6128()
         && target.method_6128()
         && elytraTarget != null
         && elytraTarget.isPredictionActive()
         && !elytraTarget.isCakeWorldMode();
   }

   protected int getElytraPredictTicks() {
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      return elytraTarget != null && elytraTarget.isPredictionActive() ? Math.max(0, elytraTarget.getForwardTicks()) : 0;
   }

   protected class_243 getPredictedPoint(class_1309 target, class_243 point) {
      if (!this.shouldUseElytraPredict(target)) {
         return point;
      }

      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      return elytraTarget != null ? elytraTarget.getPredictedPoint(target, point) : point;
   }

   protected class_238 getPredictedBox(class_1309 target) {
      class_238 box = target.method_5829();
      if (!this.shouldUseElytraPredict(target)) {
         return box;
      }

      class_243 currentCenter = box.method_1005();
      class_243 predictedCenter = this.getPredictedPoint(target, currentCenter);
      return box.method_997(predictedCenter.method_1020(currentCenter));
   }
}
