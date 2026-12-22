package polar.ru.api.events.implement;

import net.minecraft.class_2596;
import polar.ru.api.events.Event;

public class EventPacket extends Event {
   private final class_2596<?> packet;
   private final EventPacket.Type type;

   public EventPacket(class_2596<?> packet, EventPacket.Type type) {
      this.packet = packet;
      this.type = type;
   }

   public class_2596<?> getPacket() {
      return this.packet;
   }

   public EventPacket.Type getType() {
      return this.type;
   }

   public enum Type {
      SEND,
      RECEIVE;
   }
}
