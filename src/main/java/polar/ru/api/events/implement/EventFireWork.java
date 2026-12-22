package polar.ru.api.events.implement;

import net.minecraft.class_1671;
import polar.ru.api.events.Event;

public class EventFireWork extends Event {
   private final class_1671 firework;

   public class_1671 getFirework() {
      return this.firework;
   }

   public EventFireWork(class_1671 firework) {
      this.firework = firework;
   }
}
