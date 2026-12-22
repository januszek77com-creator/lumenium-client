package polar.ru.api.utils.math;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import org.joml.Vector3d;
import polar.ru.api.utils.IMinecraft;

public final class MathUtil implements IMinecraft {
   public static double PI2 = Math.PI * 2;
   private static final int TABLE_SIZE = 65536;
   private static final double TWO_PI = Math.PI * 2;
   private static final double[] TRIG_TABLE = new double[65536];

   public static double sin(double radians) {
      int index = (int)(radians * 10430.378350470453) & 65535;
      return TRIG_TABLE[index];
   }

   public static double cos(double radians) {
      int index = (int)(radians * 10430.378350470453 + 16384.0) & 65535;
      return TRIG_TABLE[index];
   }

   public static float random(double min, double max) {
      return (float)(min + (max - min) * Math.random());
   }

   public static double cubicBezier(double t2, double p0, double p1, double p2, double p3) {
      return Math.pow(1.0 - t2, 3.0) * p0 + 3.0 * t2 * Math.pow(1.0 - t2, 2.0) * p1 + 3.0 * Math.pow(t2, 2.0) * (1.0 - t2) * p2 + Math.pow(t2, 3.0) * p3;
   }

   public static int levenshtein(String a2, String b2) {
      int n2 = a2.length();
      int m2 = b2.length();
      int[] dp = new int[m2 + 1];
      int i2 = 0;

      while (i2 <= m2) {
         dp[i2] = i2++;
      }

      for (int var10 = 1; var10 <= n2; var10++) {
         int prev = dp[0];
         dp[0] = var10;

         for (int j2 = 1; j2 <= m2; j2++) {
            int tmp = dp[j2];
            int cost = a2.charAt(var10 - 1) == b2.charAt(j2 - 1) ? 0 : 1;
            dp[j2] = Math.min(Math.min(dp[j2] + 1, dp[j2 - 1] + 1), prev + cost);
            prev = tmp;
         }
      }

      return dp[m2];
   }

   public static float angleDifference(float angle1, float angle2) {
      float diff = (angle1 - angle2) % 360.0F;
      if (diff < -180.0F) {
         diff += 360.0F;
      } else if (diff > 180.0F) {
         diff -= 360.0F;
      }

      return diff;
   }

   public static boolean isHovered(double mouseX, double mouseY, double x2, double y2, double width, double height) {
      return mouseX >= x2 && mouseX <= x2 + width && mouseY >= y2 && mouseY <= y2 + height;
   }

   public static boolean isHoveredByCords(double mouseX, double mouseY, int x2, int y2, int xEnd, int yEnd) {
      return mouseX >= x2 && mouseX <= xEnd && mouseY >= y2 && mouseY <= yEnd;
   }

   public static float interpolate(double oldValue, double newValue, double interpolationValue) {
      return (float)(oldValue + (newValue - oldValue) * interpolationValue);
   }

   public static float goodSubtract(float value1, float value2) {
      return Math.abs(value1 - value2);
   }

   public static double getRandom(double min, double max) {
      if (min == max) {
         return min;
      }

      if (min > max) {
         double d2 = min;
         min = max;
         max = d2;
      }

      return ThreadLocalRandom.current().nextDouble() * (max - min) + min;
   }

   public static float round(float value) {
      return Math.round(value * 10.0F) / 10.0F;
   }

   public static double round(double num, double increment) {
      double rounded = Math.round(num / increment) * increment;
      return Math.round(rounded * 100.0) / 100.0;
   }

   public static class_243 cosSin(int i2, int size, double width) {
      int index = Math.min(i2, size);
      float cos = (float)(Math.cos(index * PI2 / size) * width);
      float sin = (float)(-Math.sin(index * PI2 / size) * width);
      return new class_243(cos, 0.0, sin);
   }

   public static Vector3d interpolate(Vector3d prevPos, Vector3d pos) {
      return new Vector3d(interpolate(prevPos.x, pos.x), interpolate(prevPos.y, pos.y), interpolate(prevPos.z, pos.z));
   }

   public static class_243 interpolate(class_243 prevPos, class_243 pos) {
      return new class_243(
         interpolate(prevPos.field_1352, pos.field_1352), interpolate(prevPos.field_1351, pos.field_1351), interpolate(prevPos.field_1350, pos.field_1350)
      );
   }

   public static class_243 interpolate(class_1297 entity) {
      return entity == null
         ? class_243.field_1353
         : new class_243(
            interpolate(entity.field_6014, entity.method_23317()),
            interpolate(entity.field_6036, entity.method_23318()),
            interpolate(entity.field_5969, entity.method_23321())
         );
   }

   public static float interpolate(float prev, float orig) {
      return class_3532.method_16439(mc.method_61966().method_60637(false), prev, orig);
   }

   public static double interpolate(double prev, double orig) {
      return class_3532.method_16436(mc.method_61966().method_60637(false), prev, orig);
   }

   public static int interpolateSmooth(double smooth, int prev, int orig) {
      return (int)class_3532.method_16436(mc.method_61966().method_60638() / smooth, prev, orig);
   }

   public static float interpolateSmooth(double smooth, float prev, float orig) {
      return (float)class_3532.method_16436(mc.method_61966().method_60638() / smooth, prev, orig);
   }

   public static double interpolateSmooth(double smooth, double prev, double orig) {
      return class_3532.method_16436(mc.method_61966().method_60638() / smooth, prev, orig);
   }

   public static double getDistance(class_243 pos1, class_243 pos2) {
      double deltaX = pos1.method_10216() - pos2.method_10216();
      double deltaY = pos1.method_10214() - pos2.method_10214();
      double deltaZ = pos1.method_10215() - pos2.method_10215();
      return class_3532.method_15355((float)(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ));
   }

   private MathUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      for (int i2 = 0; i2 < 65536; i2++) {
         TRIG_TABLE[i2] = Math.sin(i2 * (Math.PI * 2) / 65536.0);
      }
   }
}
