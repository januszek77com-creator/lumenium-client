package polar.ru.client.modules.impl.render.base.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class InventoryHud extends InterfaceProcessing {
   private static final int COLUMNS = 9;
   private static final int ROWS = 3;
   private static final float CELL = 18.0F;
   private static final float BORDER = 1.0F;
   private static final float CORNER = 2.0F;
   private static final int FIRST_SLOT = 9;

   public InventoryHud(Draggable draggable) {
      super(draggable);
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (mc.field_1724 == null) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         class_332 context = eventRender.getContext();
         class_4587 matrices = context.method_51448();
         float x = this.draggable.getX();
         float y = this.draggable.getY();
         float width = 162.0F;
         float height = 54.0F;
         int cellFill = ColorUtils.rgba(8, 8, 10, 205);
         int cellEdge = ColorUtils.rgba(52, 52, 58, 255);
         matrices.method_22903();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderUtils.drawRoundedRect(matrices, x - 1.0F, y - 1.0F, width + 2.0F, height + 2.0F, 3.0F, cellEdge);

         for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
               float cx = x + col * 18.0F;
               float cy = y + row * 18.0F;
               float radius = (row != 0 || col != 0) && (row != 0 || col != 8) && (row != 2 || col != 0) && (row != 2 || col != 8) ? 0.5F : 2.0F;
               RenderUtils.drawRoundedRect(matrices, cx + 0.5F, cy + 0.5F, 17.0F, 17.0F, radius, cellFill);
            }
         }

         for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
               class_1799 stack = mc.field_1724.method_31548().method_5438(9 + row * 9 + col);
               if (!stack.method_7960()) {
                  float ix = x + col * 18.0F + 1.0F;
                  float iy = y + row * 18.0F + 1.0F;
                  matrices.method_22903();
                  matrices.method_46416(ix, iy, 0.0F);
                  context.method_51427(stack, 0, 0);
                  context.method_51431(mc.field_1772, stack, 0, 0);
                  matrices.method_22909();
               }
            }
         }

         RenderSystem.disableDepthTest();
         RenderSystem.disableBlend();
         matrices.method_22909();
         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }
}
