package polar.ru.api.events.implement;

import net.minecraft.class_243;
import polar.ru.api.events.Event;

public class EventOnTravelPost extends Event {
   private class_243 oldVelocity;

   public class_243 getOldVelocity() {
      return this.oldVelocity;
   }

   public void setOldVelocity(class_243 oldVelocity) {
      this.oldVelocity = oldVelocity;
   }

   public EventOnTravelPost(class_243 oldVelocity) {
      this.oldVelocity = oldVelocity;
   }
}
