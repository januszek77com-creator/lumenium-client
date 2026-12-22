package polar.ru.api.utils.combat;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1675;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.joml.Vector3f;
import polar.ru.api.QClient;
import polar.ru.client.modules.impl.combat.ElytraTarget;

public final class RayTraceUtil implements QClient {
   public static class_239 rayTrace(double rayTraceDistance, float yaw, float pitch, class_1297 entity) {
      class_243 startVec = mc.field_1724.method_33571();
      class_243 directionVec = getVectorForRotation(pitch, yaw);
      class_243 endVec = startVec.method_1031(
         directionVec.field_1352 * rayTraceDistance, directionVec.field_1351 * rayTraceDistance, directionVec.field_1350 * rayTraceDistance
      );
      return mc.field_1687.method_17742(new class_3959(startVec, endVec, class_3960.field_17559, class_242.field_1348, entity));
   }

   public static class_3965 raycast(class_243 start, class_243 end, class_3960 shapeType) {
      return raycast(start, end, shapeType, mc.field_1724);
   }

   public static class_3965 raycast(class_243 start, class_243 end, class_3960 shapeType, class_1297 entity) {
      return mc.field_1687.method_17742(new class_3959(start, end, shapeType, class_242.field_1348, entity));
   }

   public static boolean rayTrace(class_243 clientVec, double range, class_238 box) {
      class_243 cameraVec = Objects.requireNonNull(mc.field_1724).method_33571();
      return box.method_1006(cameraVec) || box.method_992(cameraVec, cameraVec.method_1019(clientVec.method_1021(range))).isPresent();
   }

   public static boolean isViewEntity(class_1309 target, float yaw, float pitch, float distance, boolean ignoreWalls) {
      if (target == null) {
         return false;
      }

      if (mc.field_1724 == null || !mc.field_1724.method_6128() && !target.method_6128()) {
         class_1297 entity = mc.method_1560();
         if (entity != null && mc.field_1687 != null) {
            double reachDistanceSquared = distance * distance;
            class_243 startVec = entity.method_33571();
            Vector3f directionVec = calculateViewVector(yaw, pitch);
            directionVec.mul(distance, distance, distance);
            class_243 endVec = startVec.method_1031(directionVec.x, directionVec.y, directionVec.z);
            class_238 aabb = target.method_5829();
            class_3966 result = class_1675.method_18075(
               entity, startVec, endVec, aabb, entityIn -> !entityIn.method_7325() && entityIn.method_5805() && entityIn == target, reachDistanceSquared
            );
            return result != null;
         } else {
            return false;
         }
      } else {
         return rayTraceEntity(yaw, pitch, distance, target, ignoreWalls);
      }
   }

   public static boolean rayTraceEntity(float yaw, float pitch, double distance, class_1297 entity, boolean raytraceBlock) {
      if (mc.field_1724 != null && mc.field_1687 != null && entity != null) {
         class_243 eyeVec = mc.field_1724.method_33571();
         class_243 lookVec = getVectorForRotation(pitch, yaw).method_1029();
         class_243 endVec = eyeVec.method_1019(lookVec.method_1021(distance));
         RayTraceUtil.RayHit hit = traceBox(getStrictBox(entity), eyeVec, endVec);
         if (!hit.hit && shouldUseElytraTrace(entity)) {
            hit = traceElytraBox(entity, eyeVec, endVec);
         }

         return !hit.hit ? false : !raytraceBlock || canSeeHitPoint(eyeVec, hit.point);
      } else {
         return false;
      }
   }

   public static Vector3f calculateViewVector(float yaw, float pitch) {
      float pitchRad = pitch * (float) (Math.PI / 180.0);
      float yawRad = -yaw * (float) (Math.PI / 180.0);
      float cosYaw = class_3532.method_15362(yawRad);
      float sinYaw = class_3532.method_15374(yawRad);
      float cosPitch = class_3532.method_15362(pitchRad);
      float sinPitch = class_3532.method_15374(pitchRad);
      return new Vector3f(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
   }

   public static class_243 getVectorForRotation(float pitch, float yaw) {
      float yawRadians = -yaw * (float) (Math.PI / 180.0) - (float) Math.PI;
      float pitchRadians = -pitch * (float) (Math.PI / 180.0);
      float cosYaw = class_3532.method_15362(yawRadians);
      float sinYaw = class_3532.method_15374(yawRadians);
      float cosPitch = -class_3532.method_15362(pitchRadians);
      float sinPitch = class_3532.method_15374(pitchRadians);
      return new class_243(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
   }

   public static boolean rayTraceSingleEntity(float yaw, float pitch, double distance, class_1297 entity) {
      class_243 eyeVec = mc.field_1724.method_33571();
      class_243 lookVec = mc.field_1724.method_5631(pitch, yaw);
      class_243 extendedVec = eyeVec.method_1019(lookVec.method_1021(distance));
      class_238 aabb = entity.method_5829();
      return aabb.method_1006(eyeVec) || aabb.method_992(eyeVec, extendedVec).isPresent();
   }

   private static class_238 getStrictBox(class_1297 entity) {
      return entity.method_5829();
   }

   private static boolean shouldUseElytraTrace(class_1297 entity) {
      return mc.field_1724.method_6128() || entity instanceof class_1309 livingEntity && livingEntity.method_6128();
   }

   private static RayTraceUtil.RayHit traceElytraBox(class_1297 entity, class_243 eyeVec, class_243 endVec) {
      class_238 baseBox = getStrictBox(entity);
      class_238 sweptBox = buildElytraSweptBox(entity, baseBox);
      RayTraceUtil.RayHit boxHit = traceBox(sweptBox, eyeVec, endVec);
      return boxHit.hit ? boxHit : traceElytraCorridor(entity, baseBox, eyeVec, endVec);
   }

   private static class_238 buildElytraSweptBox(class_1297 entity, class_238 baseBox) {
      class_243 playerMotion = mc.field_1724.method_18798();
      class_243 entityMotion = entity.method_18798();
      class_243 relativeMotion = entityMotion.method_1020(playerMotion);
      double entityHorizontalSpeed = Math.hypot(entityMotion.field_1352, entityMotion.field_1350);
      double playerHorizontalSpeed = Math.hypot(playerMotion.field_1352, playerMotion.field_1350);
      double relativeHorizontalSpeed = Math.hypot(relativeMotion.field_1352, relativeMotion.field_1350);
      double predictTicks = class_3532.method_15350(1.25 + entityHorizontalSpeed * 1.15 + playerHorizontalSpeed * 0.35, 1.25, 4.25);
      class_238 sweptBox = union(
         baseBox,
         baseBox.method_989(entity.field_6014 - entity.method_23317(), entity.field_6036 - entity.method_23318(), entity.field_5969 - entity.method_23321())
      );

      for (int i = 1; i <= 4; i++) {
         double scale = predictTicks * i / 4.0;
         sweptBox = union(sweptBox, baseBox.method_989(entityMotion.field_1352 * scale, entityMotion.field_1351 * scale, entityMotion.field_1350 * scale));
      }

      class_243 forward = getEntityForward(entity);
      if (forward.method_1027() > 1.0E-4) {
         double forwardPredict = getElytraForwardTraceDistance(entity, 1.2 + entityHorizontalSpeed * 2.4 + playerHorizontalSpeed * 0.45);
         sweptBox = union(sweptBox, baseBox.method_997(forward.method_1029().method_1021(forwardPredict)));
      }

      double growXZ = class_3532.method_15350(0.12 + relativeHorizontalSpeed * 0.85 + (mc.field_1724.method_6128() ? 0.22 : 0.0), 0.18, 1.35);
      double growY = class_3532.method_15350(
         0.1 + Math.abs(relativeMotion.field_1351) * 1.15 + (entity instanceof class_1309 livingEntity && livingEntity.method_6128() ? 0.18 : 0.0), 0.14, 0.9
      );
      return sweptBox.method_1009(growXZ, growY, growXZ);
   }

   private static RayTraceUtil.RayHit traceElytraCorridor(class_1297 entity, class_238 baseBox, class_243 eyeVec, class_243 endVec) {
      class_243 forward = getEntityForward(entity);
      if (forward.method_1027() <= 1.0E-4) {
         return RayTraceUtil.RayHit.MISS;
      }

      class_243 anchor = entity instanceof class_1309 livingEntity ? livingEntity.method_33571() : baseBox.method_1005();
      class_243 corridorEnd = anchor.method_1019(forward.method_1029().method_1021(getElytraForwardTraceDistance(entity, 6.0)));
      RayTraceUtil.SegmentHit segmentHit = closestSegmentHit(eyeVec, endVec, anchor, corridorEnd);
      double boxLengthX = baseBox.field_1320 - baseBox.field_1323;
      double boxLengthY = baseBox.field_1325 - baseBox.field_1322;
      double boxLengthZ = baseBox.field_1324 - baseBox.field_1321;
      double radius = class_3532.method_15350(Math.max(boxLengthX, boxLengthZ) * 0.5 + 0.75, 0.95, 1.65);
      double verticalRadius = class_3532.method_15350(boxLengthY * 0.5 + 0.35, 0.95, 1.45);
      return segmentHit.distance <= radius && Math.abs(segmentHit.targetPoint.field_1351 - segmentHit.rayPoint.field_1351) <= verticalRadius
         ? new RayTraceUtil.RayHit(true, segmentHit.rayPoint)
         : RayTraceUtil.RayHit.MISS;
   }

   private static double getElytraForwardTraceDistance(class_1297 entity, double fallback) {
      double maxDistance = 14.0;
      double distance = class_3532.method_15350(fallback, 1.2, maxDistance);
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      if (elytraTarget != null && elytraTarget.isAuraActive() && entity instanceof class_1309) {
         distance = Math.max(distance, class_3532.method_15350(elytraTarget.forwardValue.getValue().doubleValue() + 3.0, 3.0, maxDistance));
      }

      return distance;
   }

   private static class_243 getEntityForward(class_1297 entity) {
      if (entity instanceof class_1309 livingEntity) {
         PredictUtils.PositionData data = PredictUtils.getData(livingEntity);
         if (data != null) {
            class_243 resolvedForward = data.getResolvedForward();
            if (resolvedForward.method_1027() > 1.0E-4) {
               return resolvedForward;
            }
         }
      }

      class_243 motion = entity.method_18798();
      class_243 horizontalMotion = new class_243(motion.field_1352, 0.0, motion.field_1350);
      return horizontalMotion.method_1027() > 1.0E-4 ? horizontalMotion : entity.method_5720();
   }

   private static RayTraceUtil.RayHit traceBox(class_238 box, class_243 eyeVec, class_243 endVec) {
      if (box.method_1006(eyeVec)) {
         return new RayTraceUtil.RayHit(true, eyeVec);
      }

      Optional<class_243> hit = box.method_992(eyeVec, endVec);
      return hit.<RayTraceUtil.RayHit>map(vec3d -> new RayTraceUtil.RayHit(true, vec3d)).orElse(RayTraceUtil.RayHit.MISS);
   }

   private static boolean canSeeHitPoint(class_243 eyeVec, class_243 hitPoint) {
      class_3959 context = new class_3959(eyeVec, hitPoint, class_3960.field_17559, class_242.field_1348, mc.field_1724);
      return mc.field_1687.method_17742(context).method_17783() == class_240.field_1333;
   }

   private static RayTraceUtil.SegmentHit closestSegmentHit(class_243 a0, class_243 a1, class_243 b0, class_243 b1) {
      class_243 u = a1.method_1020(a0);
      class_243 v = b1.method_1020(b0);
      class_243 w = a0.method_1020(b0);
      double a = u.method_1026(u);
      double b = u.method_1026(v);
      double c = v.method_1026(v);
      double d = u.method_1026(w);
      double e = v.method_1026(w);
      double denominator = a * c - b * b;
      double sc;
      double tc;
      if (denominator < 1.0E-7) {
         sc = 0.0;
         tc = c > 1.0E-7 ? class_3532.method_15350(e / c, 0.0, 1.0) : 0.0;
      } else {
         sc = class_3532.method_15350((b * e - c * d) / denominator, 0.0, 1.0);
         tc = c > 1.0E-7 ? class_3532.method_15350((a * e - b * d) / denominator, 0.0, 1.0) : 0.0;
      }

      class_243 rayPoint = a0.method_1019(u.method_1021(sc));
      class_243 targetPoint = b0.method_1019(v.method_1021(tc));
      return new RayTraceUtil.SegmentHit(rayPoint.method_1022(targetPoint), rayPoint, targetPoint);
   }

   private static class_238 union(class_238 first, class_238 second) {
      return new class_238(
         Math.min(first.field_1323, second.field_1323),
         Math.min(first.field_1322, second.field_1322),
         Math.min(first.field_1321, second.field_1321),
         Math.max(first.field_1320, second.field_1320),
         Math.max(first.field_1325, second.field_1325),
         Math.max(first.field_1324, second.field_1324)
      );
   }

   private RayTraceUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   private static class RayHit {
      private static final RayTraceUtil.RayHit MISS = new RayTraceUtil.RayHit(false, class_243.field_1353);
      private final boolean hit;
      private final class_243 point;

      private RayHit(boolean hit, class_243 point) {
         this.hit = hit;
         this.point = point;
      }
   }

   private static class SegmentHit {
      private final double distance;
      private final class_243 rayPoint;
      private final class_243 targetPoint;

      private SegmentHit(double distance, class_243 rayPoint, class_243 targetPoint) {
         this.distance = distance;
         this.rayPoint = rayPoint;
         this.targetPoint = targetPoint;
      }
   }
}
