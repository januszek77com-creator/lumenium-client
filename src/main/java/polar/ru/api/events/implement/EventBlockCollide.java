package polar.ru.api.events.implement;

import net.minecraft.class_2338;
import polar.ru.api.events.Event;

public class EventBlockCollide extends Event {
   private final class_2338 pos;

   public EventBlockCollide(class_2338 pos) {
      this.pos = pos;
   }

   public class_2338 getPos() {
      return this.pos;
   }
}
