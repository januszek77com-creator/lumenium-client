package polar.ru.client.modules.impl.render.base;

import polar.ru.api.QClient;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.draggable.Draggable;

public class InterfaceProcessing implements QClient {
   public final Draggable draggable;
   private boolean unusualRectType = true;

   public boolean isUnusualRectType() {
      return this.unusualRectType;
   }

   public void setUnusualRectType(boolean unusualRectType) {
      this.unusualRectType = unusualRectType;
   }

   public void onUpdate(EventUpdate eventUpdate) {
   }

   public void onRender(EventRender.Default eventRender) {
   }

   public InterfaceProcessing(Draggable draggable) {
      this.draggable = draggable;
   }
}
