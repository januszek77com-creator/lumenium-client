package polar.ru.api.events.implement;

import net.minecraft.class_1657;
import polar.ru.api.events.Event;

public class EventPopTotem extends Event {
   private final class_1657 player;

   public EventPopTotem(class_1657 player) {
      this.player = player;
   }

   public class_1657 getPlayer() {
      return this.player;
   }
}
