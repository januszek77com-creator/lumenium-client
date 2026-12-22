package polar.ru.api.events.implement;

import polar.ru.api.events.Event;

public class EventBinding extends Event {
   private final int key;
   private final EventBinding.BindType bindType;

   public boolean isKeyDown(int button) {
      return this.key == button;
   }

   public EventBinding(int key, EventBinding.BindType bindType) {
      this.key = key;
      this.bindType = bindType;
   }

   public int getKey() {
      return this.key;
   }

   public EventBinding.BindType getBindType() {
      return this.bindType;
   }

   public enum BindType {
      KEYBOARD,
      MOUSE;
   }
}
