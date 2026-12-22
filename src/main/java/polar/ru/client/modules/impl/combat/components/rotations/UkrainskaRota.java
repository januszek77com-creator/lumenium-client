package polar.ru.client.modules.impl.combat.components.rotations;

import net.minecraft.class_1309;
import net.minecraft.class_238;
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

public class UkrainskaRota extends RotationsSystem implements QClient {
   private static volatile boolean failureReported = false;
   private final Aura aura;
   private class_1309 lastTarget;

   public UkrainskaRota(Aura aura) {
      this.aura = aura;
   }

   public void reset() {
      try {
         this.lastTarget = null;
         this.rotate = class_241.field_1340;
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

   public void tickTracking() {
      try {
         this.tickTrackingInner();
      } catch (Throwable var2) {
         reportFailure(var2);
      }
   }

   private void tickTrackingInner() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1309 target = this.aura != null ? this.aura.getTarget() : null;
         if (target != null) {
            this.updateRotations(target);
         } else {
            class_1309 last = this.lastTarget;
            if (last != null && this.isStillTrackable(last)) {
               this.updateRotations(last);
            } else {
               this.reset();
            }
         }
      }
   }

   private boolean isStillTrackable(class_1309 entity) {
      try {
         if (entity != mc.field_1724 && entity.method_5805() && !(entity.method_6032() <= 0.0F) && !entity.method_31481()) {
            double range = this.aura != null ? this.aura.getTrackingRange() : 10.0;
            return mc.field_1724.method_33571().method_1025(entity.method_5829().method_1005()) <= range * range;
         } else {
            return false;
         }
      } catch (Throwable var4) {
         return false;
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
         this.lastTarget = target;
         class_238 box = target.method_5829();
         class_243 eye = mc.field_1724.method_33571();
         if (isFinite(eye) && isFinite(box.method_1005())) {
            if (box.method_1014(0.05).method_1006(eye)) {
               float yaw = mc.field_1724.method_36454();
               float pitch = class_3532.method_15363(mc.field_1724.method_36455(), -89.0F, 89.0F);
               RotationStorage.update(new Rotation(yaw, pitch), 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
               this.rotate = new class_241(yaw, pitch);
            } else {
               class_243 point = MultipointUtils.getClosestPoint(target);
               if (point == null || !isFinite(point)) {
                  point = box.method_1005();
               }

               if (!isFinite(point)) {
                  this.holdCurrentView();
               } else {
                  point = this.getPredictedPoint(target, point);
                  if (!isFinite(point)) {
                     this.holdCurrentView();
                  } else {
                     class_241 angle = RotationUtils.getRotations(point);
                     if (Float.isFinite(angle.field_1343) && Float.isFinite(angle.field_1342)) {
                        float deltaYaw = class_3532.method_15393(angle.field_1343 - mc.field_1724.method_36454());
                        float deltaPitch = class_3532.method_15363(angle.field_1342, -89.0F, 89.0F) - mc.field_1724.method_36455();
                        float gcd = GCDUtil.getGCDValue();
                        if (gcd > 0.0F && Float.isFinite(gcd)) {
                           deltaYaw = Math.round(deltaYaw / gcd) * gcd;
                           deltaPitch = Math.round(deltaPitch / gcd) * gcd;
                        }

                        float finalYaw = mc.field_1724.method_36454() + deltaYaw;
                        float finalPitch = class_3532.method_15363(mc.field_1724.method_36455() + deltaPitch, -89.0F, 89.0F);
                        if (Float.isFinite(finalYaw) && Float.isFinite(finalPitch)) {
                           if (Float.isFinite(finalYaw)) {
                              finalYaw = class_3532.method_15393(finalYaw);
                           }

                           RotationStorage.update(new Rotation(finalYaw, finalPitch), 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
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
         } else {
            this.holdCurrentView();
         }
      }
   }

   private void holdCurrentView() {
      try {
         if (mc.field_1724 != null) {
            float yaw = mc.field_1724.method_36454();
            float pitch = class_3532.method_15363(mc.field_1724.method_36455(), -89.0F, 89.0F);
            if (Float.isFinite(yaw) && Float.isFinite(pitch)) {
               RotationStorage.update(new Rotation(yaw, pitch), 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, Aura.visualRotation());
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
         System.err.println("[Lumenium] UkrainskaRota kept the game alive after an error (logged once): " + t);
         t.printStackTrace();
      }
   }
}
