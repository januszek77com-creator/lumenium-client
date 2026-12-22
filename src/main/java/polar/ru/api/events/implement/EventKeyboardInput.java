package polar.ru.api.events.implement;

import net.minecraft.class_3532;
import polar.ru.api.events.Event;

public class EventKeyboardInput extends Event {
   private float movementForward;
   private float movementSideways;

   public void setYaw(float yaw, float yaw2) {
      float forward = this.getMovementForward();
      float sideways = this.getMovementSideways();
      double angle = class_3532.method_15338(Math.toDegrees(this.direction(yaw2, forward, sideways)));
      if (forward != 0.0F || sideways != 0.0F) {
         float closestForward = 0.0F;
         float closestSideways = 0.0F;
         float closestDifference = Float.MAX_VALUE;

         for (float predictedForward = -1.0F; predictedForward <= 1.0F; predictedForward++) {
            for (float predictedSideways = -1.0F; predictedSideways <= 1.0F; predictedSideways++) {
               if (predictedSideways != 0.0F || predictedForward != 0.0F) {
                  double predictedAngle = class_3532.method_15338(Math.toDegrees(this.direction(yaw, predictedForward, predictedSideways)));
                  double difference = Math.abs(angle - predictedAngle);
                  if (difference < closestDifference) {
                     closestDifference = (float)difference;
                     closestForward = predictedForward;
                     closestSideways = predictedSideways;
                  }
               }
            }
         }

         this.setMovementForward(closestForward);
         this.setMovementSideways(closestSideways);
      }
   }

   private double direction(float yaw, double movementForward, double movementSideways) {
      if (movementForward < 0.0) {
         yaw += 180.0F;
      }

      float forward = 1.0F;
      if (movementForward < 0.0) {
         forward = -0.5F;
      } else if (movementForward > 0.0) {
         forward = 0.5F;
      }

      if (movementSideways > 0.0) {
         yaw -= 90.0F * forward;
      }

      if (movementSideways < 0.0) {
         yaw += 90.0F * forward;
      }

      return Math.toRadians(yaw);
   }

   public EventKeyboardInput(float movementForward, float movementSideways) {
      this.movementForward = movementForward;
      this.movementSideways = movementSideways;
   }

   public float getMovementForward() {
      return this.movementForward;
   }

   public float getMovementSideways() {
      return this.movementSideways;
   }

   public void setMovementForward(float movementForward) {
      this.movementForward = movementForward;
   }

   public void setMovementSideways(float movementSideways) {
      this.movementSideways = movementSideways;
   }
}
