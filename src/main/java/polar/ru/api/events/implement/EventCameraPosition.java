package polar.ru.api.events.implement;

import net.minecraft.class_243;
import polar.ru.api.events.Event;

public class EventCameraPosition extends Event {
   private double x;
   private double y;
   private double z;
   private float partialTicks;

   public EventCameraPosition(double x, double y, double z, float partialTicks) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.partialTicks = partialTicks;
   }

   public class_243 getPos() {
      return new class_243(this.x, this.y, this.z);
   }

   public void setPos(class_243 pos) {
      this.x = pos.field_1352;
      this.y = pos.field_1351;
      this.z = pos.field_1350;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }
}
