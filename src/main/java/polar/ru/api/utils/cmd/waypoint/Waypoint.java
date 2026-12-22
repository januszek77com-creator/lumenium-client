package polar.ru.api.utils.cmd.waypoint;

public class Waypoint {
   private double x;
   private double z;

   public Waypoint(double x, double z) {
      this.x = x;
      this.z = z;
   }

   public double getX() {
      return this.x;
   }

   public double getZ() {
      return this.z;
   }
}
