package polar.ru.client.modules.impl.render.base.implement;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class ArmorHud extends InterfaceProcessing {
   private final class_1799[] armorScratch = new class_1799[4];

   public ArmorHud(Draggable draggable) {
      super(draggable);
   }

   private void drawBlurPanel(class_4587 matrices, float x, float y, float width, float height, float radius) {
      RenderUtils.drawHudPanel(matrices, x, y, width, height, radius);
   }

   private void drawItem(EventRender.Default eventRender, class_4587 matrices, class_1799 stack, float slotX, float slotY, float slotSize, float itemScale) {
      if (!stack.method_7960() && !(itemScale < 0.05F)) {
         float itemScreenSize = 16.0F * itemScale;
         float offsetX = slotX + (slotSize - itemScreenSize) / 2.0F;
         float offsetY = slotY + (slotSize - itemScreenSize) / 2.0F;
         matrices.method_22903();
         matrices.method_46416(offsetX, offsetY, 0.0F);
         matrices.method_22905(itemScale, itemScale, 1.0F);
         eventRender.getContext().method_51427(stack, 0, 0);
         matrices.method_22909();
      }
   }

   private float getItemDurabilityProgress(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7963()) {
         int max = stack.method_7936();
         return max <= 0 ? -1.0F : class_3532.method_15363((float)(max - stack.method_7919()) / max, 0.0F, 1.0F);
      } else {
         return -1.0F;
      }
   }

   private int getDurabilityColor(float progress) {
      if (progress > 0.6F) {
         return ColorUtils.rgba(80, 220, 120, 255);
      } else {
         return progress > 0.3F ? ColorUtils.rgba(230, 190, 50, 255) : ColorUtils.rgba(220, 70, 70, 255);
      }
   }

   private void drawDurabilityBar(class_4587 matrices, float x, float y, float width, float height, float progress, float alpha) {
      int bg = ColorUtils.rgba(30, 32, 42, (int)(160.0F * alpha));
      RenderUtils.drawRoundedRect(matrices, x, y, width, height, 1.0F, bg);
      if (!(progress <= 0.01F)) {
         float fillW = Math.max(2.0F, width * progress);
         int color = this.getDurabilityColor(progress);
         int fillLeft = ColorUtils.applyAlpha(ColorUtils.darken(color, 0.45F), alpha);
         int fillRight = ColorUtils.applyAlpha(color, alpha);
         int glowColor = ColorUtils.applyAlpha(color, alpha * 0.28F);
         RenderUtils.drawRoundedRect(matrices, x, y - 0.35F, fillW, height + 0.7F, 1.0F, glowColor);
         RenderUtils.drawGradientRect(matrices, x, y, fillW, height, 1.0F, fillLeft, fillRight, true);
      }
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (mc.field_1724 == null) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         List<class_1799> armorItems = new ObjectArrayList();

         for (class_1799 stack : mc.field_1724.method_5661()) {
            if (!stack.method_7960()) {
               armorItems.add(stack);
            }
         }

         int armorCount = Math.min(armorItems.size(), this.armorScratch.length);
         boolean hasArmor = armorCount > 0;
         if (!hasArmor) {
            this.draggable.setWidth(0.0F);
            this.draggable.setHeight(0.0F);
         } else {
            float slotSize = 10.0F;
            float slotGap = 1.5F;
            float slotPad = 1.5F;
            float durGap = 1.0F;
            float durBarH = 2.0F;
            float blurRadius = 4.0F;
            float slotBlockH = slotSize + durGap + durBarH;
            float armorContW = slotPad * 2.0F + armorCount * slotSize + (armorCount - 1) * slotGap;
            float armorContH = slotPad * 2.0F + slotBlockH;
            float itemScale = 0.52F;
            float x = this.draggable.getX();
            float y = this.draggable.getY();
            class_4587 matrices = eventRender.getContext().method_51448();
            matrices.method_22903();
            this.drawBlurPanel(matrices, x, y, armorContW, armorContH, blurRadius);

            for (int i = 0; i < armorCount; i++) {
               class_1799 stackx = armorItems.get(i);
               this.armorScratch[i] = stackx;
               float sx = x + slotPad + i * (slotSize + slotGap);
               float sy = y + slotPad;
               this.drawItem(eventRender, matrices, stackx, sx, sy, slotSize, itemScale);
               float durProgress = this.getItemDurabilityProgress(stackx);
               if (durProgress >= 0.0F) {
                  this.drawDurabilityBar(matrices, sx, sy + slotSize + durGap, slotSize, durBarH, durProgress, 1.0F);
               }

               this.armorScratch[i] = class_1799.field_8037;
            }

            matrices.method_22909();
            this.draggable.setWidth(armorContW);
            this.draggable.setHeight(armorContH);
         }
      }
   }
}
