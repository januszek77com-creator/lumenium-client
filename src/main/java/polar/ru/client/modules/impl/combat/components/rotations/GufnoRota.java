package polar.ru.client.modules.impl.combat.components.rotations;

import java.util.Random;
import net.minecraft.class_1309;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.MultipointUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;
import polar.ru.client.modules.impl.combat.components.gcd.GCDUtil;

public class GufnoRota extends RotationsSystem implements QClient {
   private static final float FLICK_THRESHOLD = 25.0F;
   private static final float MIN_YAW_STEP = 28.0F;
   private static final float MAX_YAW_STEP = 46.0F;
   private static final float MIN_PITCH_STEP = 16.0F;
   private static final float MAX_PITCH_STEP = 28.0F;
   private static final float MAX_DRIFT_YAW = 1.2F;
   private static final float MAX_DRIFT_PITCH = 0.7F;
   private final Aura aura;
   private final Random random = new Random();
   private class_1309 lastTarget;
   private float driftYaw;
   private float driftPitch;
   private int driftRefreshTick;

   public GufnoRota(Aura aura) {
      this.aura = aura;
   }

   public void reset() {
      this.lastTarget = null;
      this.driftYaw = 0.0F;
      this.driftPitch = 0.0F;
      this.driftRefreshTick = 0;
      this.rotate = class_241.field_1340;
      if (RotationStorage.instance != null) {
         RotationStorage.instance.stopRotation();
      }
   }

   public class_1309 getLastTarget() {
      return this.lastTarget;
   }

   private void refreshDrift() {
      if (this.driftRefreshTick <= 0) {
         this.driftRefreshTick = 8 + this.random.nextInt(7);
         this.driftYaw = (this.random.nextFloat() - 0.5F) * 2.0F * 1.2F;
         this.driftPitch = (this.random.nextFloat() - 0.5F) * 2.0F * 0.7F;
      }

      this.driftRefreshTick--;
   }

   @Override
   public void updateRotations(class_1309 target) {
      if (mc.field_1724 != null && target != null) {
         this.lastTarget = target;
         this.refreshDrift();
         class_243 point = MultipointUtils.getClosestPoint(target);
         if (point == null) {
            point = target.method_5829().method_1005();
         }

         point = this.getPredictedPoint(target, point);
         class_241 exact = RotationUtils.getRotations(point);
         float curYaw = mc.field_1724.method_36454();
         float curPitch = mc.field_1724.method_36455();
         float deltaYaw = class_3532.method_15393(exact.field_1343 + this.driftYaw - curYaw);
         float deltaPitch = class_3532.method_15363(exact.field_1342 + this.driftPitch, -89.0F, 89.0F) - curPitch;
         float gcd = GCDUtil.getGCDValue();
         if (gcd > 0.0F) {
            deltaYaw = Math.round(deltaYaw / gcd) * gcd;
            deltaPitch = Math.round(deltaPitch / gcd) * gcd;
         }

         float remaining = Math.abs(deltaYaw) + Math.abs(deltaPitch);
         float stepYaw;
         float stepPitch;
         if (remaining > 25.0F) {
            stepYaw = deltaYaw;
            stepPitch = deltaPitch;
         } else {
            float maxYaw = 28.0F + this.random.nextFloat() * 18.0F;
            float maxPitch = 16.0F + this.random.nextFloat() * 12.0F;
            stepYaw = class_3532.method_15363(deltaYaw, -maxYaw, maxYaw);
            stepPitch = class_3532.method_15363(deltaPitch, -maxPitch, maxPitch);
         }

         if (gcd > 0.0F) {
            stepYaw = Math.round(stepYaw / gcd) * gcd;
            stepPitch = Math.round(stepPitch / gcd) * gcd;
         }

         float finalYaw = curYaw + stepYaw;
         float finalPitch = class_3532.method_15363(curPitch + stepPitch, -89.0F, 89.0F);
         RotationStorage.update(new Rotation(finalYaw, finalPitch), 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
         this.rotate = new class_241(finalYaw, finalPitch);
      }
   }
}
