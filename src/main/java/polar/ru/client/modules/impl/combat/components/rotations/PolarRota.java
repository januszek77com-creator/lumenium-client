package polar.ru.client.modules.impl.combat.components.rotations;

import java.util.concurrent.ThreadLocalRandom;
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

public class PolarRota extends RotationsSystem implements QClient {
   private static final float MIN_YAW_OFFSET = 3.0F;
   private static final float MAX_YAW_OFFSET = 10.0F;
   private static final float MIN_PITCH_OFFSET = 2.0F;
   private static final float MAX_PITCH_OFFSET = 7.0F;
   private static final float GLANCE_YAW_SPEED = 26.0F;
   private static final float GLANCE_PITCH_SPEED = 20.0F;
   private static final int MIN_REFRESH_TICKS = 4;
   private static final int MAX_REFRESH_TICKS_EXTRA = 7;
   private static final int DIRECTION_LEFT = 0;
   private static final int DIRECTION_RIGHT = 1;
   private static final int DIRECTION_UP = 2;
   private static final int DIRECTION_CENTER = 3;
   private static volatile boolean failureReported = false;
   private final Aura aura;
   private class_1309 lastTarget;
   private float offsetYaw;
   private float offsetPitch;
   private int refreshTicks;
   private int direction = 3;

   public PolarRota(Aura aura) {
      this.aura = aura;
   }

   public void reset() {
      try {
         this.lastTarget = null;
         this.rotate = class_241.field_1340;
         this.offsetYaw = 0.0F;
         this.offsetPitch = 0.0F;
         this.refreshTicks = 0;
         this.direction = 3;
         if (RotationStorage.instance != null) {
            RotationStorage.instance.stopRotation();
         }
      } catch (Throwable var2) {
         reportFailure(var2);
      }
   }

   public class_1309 getLastTarget() {
      return this.lastTarget;
   }

   private void nextGlance() {
      ThreadLocalRandom random = ThreadLocalRandom.current();
      this.direction = random.nextInt(4);
      switch (this.direction) {
         case 0:
            this.offsetYaw = -3.0F - random.nextFloat() * 7.0F;
            this.offsetPitch = random.nextFloat() * 2.0F;
            break;
         case 1:
            this.offsetYaw = 3.0F + random.nextFloat() * 7.0F;
            this.offsetPitch = random.nextFloat() * 2.0F;
            break;
         case 2:
            this.offsetYaw = (random.nextFloat() - 0.5F) * 4.0F;
            this.offsetPitch = -2.0F - random.nextFloat() * 5.0F;
            break;
         default:
            this.offsetYaw = 0.0F;
            this.offsetPitch = 0.0F;
      }

      this.refreshTicks = 4 + random.nextInt(7);
      if (!Float.isFinite(this.offsetYaw)) {
         this.offsetYaw = 0.0F;
      }

      if (!Float.isFinite(this.offsetPitch)) {
         this.offsetPitch = 0.0F;
      }
   }

   @Override
   public void updateRotations(class_1309 target) {
      try {
         this.updateRotationsInner(target);
      } catch (Throwable var3) {
         reportFailure(var3);
         this.holdCurrentView();
      }
   }

   private void updateRotationsInner(class_1309 target) {
      if (mc.field_1724 != null && target != null && !target.method_31481() && target.method_5805()) {
         boolean switched = this.lastTarget != target;
         this.lastTarget = target;
         if (switched) {
            this.nextGlance();
         } else if (--this.refreshTicks <= 0) {
            this.nextGlance();
         }

         class_243 point = MultipointUtils.getClosestPoint(target);
         if (point == null || !isFinite(point)) {
            point = target.method_5829().method_1005();
         }

         if (!isFinite(point)) {
            this.holdCurrentView();
         } else {
            point = this.getPredictedPoint(target, point);
            if (!isFinite(point)) {
               this.holdCurrentView();
            } else {
               class_241 base = RotationUtils.getRotations(point);
               if (Float.isFinite(base.field_1343) && Float.isFinite(base.field_1342)) {
                  float targetYaw = base.field_1343 + this.offsetYaw;
                  float targetPitch = class_3532.method_15363(base.field_1342 + this.offsetPitch, -89.0F, 89.0F);
                  float deltaYaw = class_3532.method_15393(targetYaw - mc.field_1724.method_36454());
                  float deltaPitch = targetPitch - mc.field_1724.method_36455();
                  float gcd = GCDUtil.getGCDValue();
                  if (gcd > 0.0F && Float.isFinite(gcd)) {
                     deltaYaw = Math.round(deltaYaw / gcd) * gcd;
                     deltaPitch = Math.round(deltaPitch / gcd) * gcd;
                  }

                  float finalYaw = mc.field_1724.method_36454() + class_3532.method_15363(deltaYaw, -26.0F, 26.0F);
                  float finalPitch = class_3532.method_15363(mc.field_1724.method_36455() + class_3532.method_15363(deltaPitch, -20.0F, 20.0F), -89.0F, 89.0F);
                  if (Float.isFinite(finalYaw) && Float.isFinite(finalPitch)) {
                     if (Float.isFinite(finalYaw)) {
                        finalYaw = class_3532.method_15393(finalYaw);
                     }

                     RotationStorage.update(new Rotation(finalYaw, finalPitch), 26.0F, 20.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
                     this.rotate = new class_241(finalYaw, finalPitch);
                  } else {
                     this.holdCurrentView();
                  }
               } else {
                  this.holdCurrentView();
               }
            }
         }
      }
   }

   private void holdCurrentView() {
      try {
         if (mc.field_1724 != null) {
            float yaw = mc.field_1724.method_36454();
            float pitch = class_3532.method_15363(mc.field_1724.method_36455(), -89.0F, 89.0F);
            if (Float.isFinite(yaw) && Float.isFinite(pitch)) {
               RotationStorage.update(new Rotation(yaw, pitch), 26.0F, 20.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
               this.rotate = new class_241(yaw, pitch);
            }
         }
      } catch (Throwable var3) {
         reportFailure(var3);
      }
   }

   private static boolean isFinite(class_243 v) {
      return v != null && Double.isFinite(v.field_1352) && Double.isFinite(v.field_1351) && Double.isFinite(v.field_1350);
   }

   private static void reportFailure(Throwable t) {
      if (!failureReported) {
         failureReported = true;
         System.err.println("[Lumenium] PolarRota kept the game alive after an error (logged once): " + t);
         t.printStackTrace();
      }
   }
}
