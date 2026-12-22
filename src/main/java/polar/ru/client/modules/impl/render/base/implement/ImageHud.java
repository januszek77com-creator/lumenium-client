package polar.ru.client.modules.impl.render.base.implement;

import java.io.InputStream;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_3298;
import polar.ru.api.QClient;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class ImageHud extends InterfaceProcessing implements QClient {
   public static final class_2960 TEXTURE_ID = class_2960.method_60655("lumenium", "textures/hud/swettiefox.png");
   private static final float ASPECT_RATIO = 1.254902F;
   private static final int STATE_PENDING = 0;
   private static final int STATE_READY = 1;
   private static final int STATE_FAILED = 2;
   private final Supplier<Float> widthSupplier;
   private int loadState = 0;

   public ImageHud(Draggable draggable, Supplier<Float> widthSupplier) {
      super(draggable);
      this.widthSupplier = widthSupplier;
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (this.loadState == 0) {
         this.loadTexture();
      }

      if (this.loadState != 1) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         float width = Math.max(12.0F, this.widthSupplier.get());
         float height = width * 1.254902F;
         RenderUtils.drawImage(eventRender.getContext().method_51448(), TEXTURE_ID, this.draggable.getX(), this.draggable.getY(), width, height, -1);
         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }

   private void loadTexture() {
      this.loadState = 2;
      if (mc != null && mc.method_1478() != null) {
         try {
            Optional<class_3298> resource = mc.method_1478().method_14486(TEXTURE_ID);
            if (!resource.isEmpty()) {
               try (InputStream input = resource.get().method_14482()) {
                  class_1011 image = class_1011.method_4309(input);
                  if (image != null) {
                     try {
                        mc.method_1531().method_4616(TEXTURE_ID, new class_1043(image));
                        this.loadState = 1;
                     } catch (Throwable var6) {
                        image.close();
                     }

                     return;
                  }
               }
            }
         } catch (Exception var8) {
         }
      } else {
         this.loadState = 0;
      }
   }
}
