package polar.ru.client.modules.impl.combat.components.interpolation;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_3960;
import polar.ru.api.QClient;
import polar.ru.api.utils.combat.RayTraceUtil;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;

public final class BestPoint implements QClient {
   private static class_243 rotationPoint = class_243.field_1353;
   private static class_243 rotationMotion = class_243.field_1353;

   public static class_243 getRotationPoint() {
      return rotationPoint;
   }

   public static class_243 getNearestPoint(class_1297 entity) {
      class_238 box = entity.method_5829();
      double step = 0.085;
      class_243 bestVec = null;
      double closestDistance = Double.MAX_VALUE;

      for (double x = box.field_1323; x <= box.field_1320; x += step) {
         for (double y = box.field_1322; y <= box.field_1325; y += step) {
            for (double z = box.field_1321; z <= box.field_1324; z += step) {
               class_243 sample = new class_243(x, y, z);
               double dist = mc.field_1724.method_33571().method_1022(sample);
               if (dist < closestDistance) {
                  closestDistance = dist;
                  bestVec = sample;
               }
            }
         }
      }

      return bestVec;
   }

   public static class_243 getPoint(class_1297 target) {
      class_238 box = target.method_5829();
      double width = box.field_1320 - box.field_1323;
      double height = box.field_1325 - box.field_1322;
      double depth = box.field_1324 - box.field_1321;
      double baseX = box.field_1323 + width / 2.0;
      double baseY = box.field_1322 + height * 0.72;
      double baseZ = box.field_1321 + depth / 2.0;
      double time = System.currentTimeMillis() / 42.15;
      int id = target.method_5628();
      double noise = ThreadLocalRandom.current().nextDouble(-0.015, 0.015);
      double offsetX = Math.sin(time * 0.9 + id) * (width * 0.42) + noise;
      double offsetY = Math.cos(time * 0.75 + id) * (height * 0.12);
      double offsetZ = Math.cos(time * 1.15 + id) * (depth * 0.42) + noise;
      return new class_243(baseX + offsetX, baseY + offsetY, baseZ + offsetZ);
   }

   public static class_243 getPoint2(class_1297 target) {
      class_238 box = target.method_5829();
      double width = box.field_1320 - box.field_1323;
      double height = box.field_1325 - box.field_1322;
      double depth = box.field_1324 - box.field_1321;
      double baseX = box.field_1323 + width / 2.0;
      double baseY = box.field_1322 + height * 0.62;
      double baseZ = box.field_1321 + depth / 2.0;
      double time = System.currentTimeMillis() / 58.4;
      int id = target.method_5628();
      double offsetX = Math.sin(time * 1.1 + id) * (width * 0.65);
      double offsetY = Math.cos(time * 0.95 + id) * (height * 0.35);
      double offsetZ = Math.cos(time * 1.35 + id) * (depth * 0.65);
      return new class_243(baseX + offsetX, baseY + offsetY, baseZ + offsetZ);
   }

   public static class_243 getNearestVisiblePoint(class_1297 target, class_243 preferredPoint, double range) {
      if (preferredPoint != null && mc.field_1724 != null && mc.field_1687 != null) {
         if (isPointVisible(target, preferredPoint, range)) {
            return preferredPoint;
         }

         class_238 box = target.method_5829();
         double step = 0.11;
         class_243 bestPoint = null;
         double bestDistance = Double.MAX_VALUE;

         for (double x = box.field_1323; x <= box.field_1320; x += step) {
            for (double y = box.field_1322; y <= box.field_1325; y += step) {
               for (double z = box.field_1321; z <= box.field_1324; z += step) {
                  class_243 sample = new class_243(x, y, z);
                  if (isPointVisible(target, sample, range)) {
                     double distanceToCurrent = sample.method_1025(preferredPoint);
                     if (distanceToCurrent < bestDistance) {
                        bestDistance = distanceToCurrent;
                        bestPoint = sample;
                     }
                  }
               }
            }
         }

         return bestPoint != null ? bestPoint : preferredPoint;
      } else {
         return preferredPoint;
      }
   }

   private static boolean isPointVisible(class_1297 target, class_243 point, double range) {
      class_243 eyePos = mc.field_1724.method_33571();
      double distance = eyePos.method_1022(point);
      if (distance > range) {
         return false;
      }

      class_243 direction = point.method_1020(eyePos).method_1029();
      if (!RayTraceUtil.rayTrace(direction, distance + 0.15, target.method_5829())) {
         return false;
      }

      class_3965 blockHit = RayTraceUtil.raycast(eyePos, point, class_3960.field_17558, mc.field_1724);
      return blockHit.method_17783() == class_240.field_1333 || eyePos.method_1025(blockHit.method_17784()) >= eyePos.method_1025(point) - 1.0E-4;
   }

   public static class_243 getMultipoint(class_1297 target, double distance) {
      float minMotionXZ = 0.0062F;
      float maxMotionXZ = 0.0185F;
      float minMotionY = 0.0022F;
      float maxMotionY = 0.0185F;
      double lengthX = target.method_5829().method_17939();
      double lengthY = target.method_5829().method_17940();
      double lengthZ = target.method_5829().method_17941();
      if (rotationMotion.equals(class_243.field_1353)) {
         rotationMotion = new class_243(MathUtils.randomBest(-0.025F, 0.025F), MathUtils.randomBest(-0.025F, 0.025F), MathUtils.randomBest(-0.025F, 0.025F));
      }

      if (rotationPoint.equals(class_243.field_1353)) {
         rotationPoint = new class_243(0.0, lengthY * 0.52, 0.0);
      }

      rotationPoint = rotationPoint.method_1019(rotationMotion);
      double safeX = (lengthX - 0.08) / 2.0;
      double safeZ = (lengthZ - 0.08) / 2.0;
      if (Math.abs(rotationPoint.field_1352) >= safeX) {
         rotationMotion = new class_243(
            (rotationPoint.field_1352 > 0.0 ? -1 : 1) * MathUtils.randomBest(minMotionXZ, maxMotionXZ),
            rotationMotion.method_10214(),
            rotationMotion.method_10215()
         );
      }

      if (rotationPoint.field_1351 >= lengthY * 0.82) {
         rotationMotion = new class_243(rotationMotion.method_10216(), -MathUtils.randomBest(minMotionY, maxMotionY), rotationMotion.method_10215());
      } else if (rotationPoint.field_1351 <= lengthY * 0.22) {
         rotationMotion = new class_243(rotationMotion.method_10216(), MathUtils.randomBest(minMotionY, maxMotionY), rotationMotion.method_10215());
      }

      if (Math.abs(rotationPoint.field_1350) >= safeZ) {
         rotationMotion = new class_243(
            rotationMotion.method_10216(),
            rotationMotion.method_10214(),
            (rotationPoint.field_1350 > 0.0 ? -1 : 1) * MathUtils.randomBest(minMotionXZ, maxMotionXZ)
         );
      }

      rotationPoint = rotationPoint.method_1031(MathUtils.randomBest(-0.035F, 0.035F), 0.0, MathUtils.randomBest(-0.035F, 0.035F));
      if (!RayTraceUtil.rayTrace(mc.field_1724.method_5720(), distance, target.method_5829())) {
         float halfBox = (float)(lengthX / 2.0) * 0.85F;

         for (float x1 = -halfBox; x1 <= halfBox; x1 += 0.09F) {
            for (float z1 = -halfBox; z1 <= halfBox; z1 += 0.09F) {
               for (float y1 = (float)(lengthY * 0.88); y1 >= lengthY * 0.25; y1 -= 0.09F) {
                  class_243 v1 = new class_243(target.method_23317() + x1, target.method_23318() + y1, target.method_23321() + z1);
                  Rotation rotation = RotationUtils.fromVec3d(v1);
                  if (RayTraceUtil.rayTrace(rotation.toVector(), distance, target.method_5829())) {
                     rotationPoint = new class_243(x1, y1, z1);
                     return target.method_19538().method_1019(rotationPoint);
                  }
               }
            }
         }
      }

      return target.method_19538().method_1019(rotationPoint);
   }

   private BestPoint() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
