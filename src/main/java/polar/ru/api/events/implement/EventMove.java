package polar.ru.api.events.implement;

import net.minecraft.class_243;
import polar.ru.api.events.Event;

public class EventMove extends Event {
   private class_243 movePos;

   public class_243 getMovePos() {
      return this.movePos;
   }

   public void setMovePos(class_243 movePos) {
      this.movePos = movePos;
   }

   public EventMove() {
   }

   public EventMove(class_243 movePos) {
      this.movePos = movePos;
   }
}
