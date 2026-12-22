package polar.ru.api.events.implement;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import polar.ru.api.events.Event;

public class EventAttackEntityPost extends Event {
   private final class_1657 player;
   private final class_1297 target;

   public EventAttackEntityPost(class_1657 player, class_1297 target) {
      this.player = player;
      this.target = target;
   }

   public class_1657 getPlayer() {
      return this.player;
   }

   public class_1297 getTarget() {
      return this.target;
   }
}
