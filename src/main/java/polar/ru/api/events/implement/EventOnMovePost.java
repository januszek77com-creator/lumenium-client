package polar.ru.api.events.implement;

import net.minecraft.class_243;
import polar.ru.api.events.Event;

public class EventOnMovePost extends Event {
   private float speed;
   private class_243 movementInput;

   public float getSpeed() {
      return this.speed;
   }

   public class_243 getMovementInput() {
      return this.movementInput;
   }

   public void setSpeed(float speed) {
      this.speed = speed;
   }

   public void setMovementInput(class_243 movementInput) {
      this.movementInput = movementInput;
   }

   public EventOnMovePost(float speed, class_243 movementInput) {
      this.speed = speed;
      this.movementInput = movementInput;
   }
}
