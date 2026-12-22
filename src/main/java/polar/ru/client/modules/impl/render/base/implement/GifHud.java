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

public class GifHud extends InterfaceProcessing implements QClient {
   private static final class_2960 ATLAS_ID = class_2960.method_60655("lumenium", "textures/hud/tungtungsahur.png");
   private static final int FRAMES = 127;
   private static final int COLS = 16;
   private static final int CELL_W = 160;
   private static final int CELL_H = 284;
   private static final float FRAME_MS = 100.0F;
   private static final float CELL_ASPECT = 1.775F;
   private static final int SLICES_PER_TICK = 24;
   private static final int STATE_PENDING = 0;
   private static final int STATE_SLICING = 1;
   private static final int STATE_READY = 2;
   private static final int STATE_FAILED = 3;
   private static final class_2960[] FRAME_IDS = buildFrameIds();
   private final Supplier<Float> widthSupplier;
   private int loadState = 0;
   private class_1011 atlasImage;
   private int slicedFrames = 0;

   public GifHud(Draggable draggable, Supplier<Float> widthSupplier) {
      super(draggable);
      this.widthSupplier = widthSupplier;
   }

   private static class_2960[] buildFrameIds() {
      class_2960[] ids = new class_2960[127];

      for (int i = 0; i < 127; i++) {
         ids[i] = class_2960.method_60655("lumenium", "hud_tung_frame_" + i);
      }

      return ids;
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (this.loadState == 0) {
         this.loadAtlas();
      }

      if (this.loadState == 1) {
         this.sliceMoreFrames();
      }

      if (this.loadState != 2) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         float width = Math.max(12.0F, this.widthSupplier.get());
         float height = width * 1.775F;
         int frame = currentFrame();
         RenderUtils.drawImage(eventRender.getContext().method_51448(), FRAME_IDS[frame], this.draggable.getX(), this.draggable.getY(), width, height, -1);
         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }

   private static int currentFrame() {
      long loopLength = 12700L;
      long inLoop = System.currentTimeMillis() % loopLength;
      return (int)(inLoop / 100L);
   }

   private void loadAtlas() {
      if (mc != null && mc.method_1478() != null) {
         try {
            Optional<class_3298> resource = mc.method_1478().method_14486(ATLAS_ID);
            if (resource.isEmpty()) {
               this.loadState = 3;
            } else {
               try (InputStream input = resource.get().method_14482()) {
                  class_1011 image = class_1011.method_4309(input);
                  if (image != null) {
                     this.atlasImage = image;
                     this.slicedFrames = 0;
                     this.loadState = 1;
                     return;
                  }

                  this.loadState = 3;
               }
            }
         } catch (Exception var7) {
            this.releaseAtlas();
            this.loadState = 3;
         }
      }
   }

   private void sliceMoreFrames() {
      if (this.atlasImage == null) {
         this.loadState = 3;
      } else {
         for (int target = Math.min(127, this.slicedFrames + 24); this.slicedFrames < target; this.slicedFrames++) {
            int frame = this.slicedFrames;
            int col = frame % 16;
            int row = frame / 16;

            try {
               class_1011 cell = new class_1011(160, 284, false);
               this.atlasImage.method_47594(cell, col * 160, row * 284, 0, 0, 160, 284, false, false);
               mc.method_1531().method_4616(FRAME_IDS[frame], new class_1043(cell));
            } catch (Throwable var7) {
               this.releaseAtlas();
               this.loadState = 3;
               return;
            }
         }

         if (this.slicedFrames >= 127) {
            this.releaseAtlas();
            this.loadState = 2;
         }
      }
   }

   private void releaseAtlas() {
      if (this.atlasImage != null) {
         this.atlasImage.close();
         this.atlasImage = null;
      }
   }
}
