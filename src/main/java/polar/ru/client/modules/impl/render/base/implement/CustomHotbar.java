package polar.ru.client.modules.impl.render.base.implement;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class CustomHotbar extends InterfaceProcessing {
   private static final int SLOTS = 9;
   private static final float SLOT_W = 20.0F;
   private static final float SLOT_H = 18.0F;
   private static final float PAD_X = 6.0F;
   private static final float PAD_Y = 5.0F;
   private static final float SLOT_GAP = 2.0F;
   private static final float LIFT_PX = 3.0F;
   private static final float ITEM_NORM = 14.0F;
   private static final float ITEM_ACT = 16.0F;
   private static final float DOT_W = 4.0F;
   private static final float DOT_H = 4.0F;
   private static final float HAND_SLOT_W = 20.0F;
   private static final float HAND_SLOT_H = 18.0F;
   private static final float HAND_SEP_W = 1.0F;
   private static final float HAND_ITEM_SIZE = 16.0F;
   private static final float ICON_W = 9.0F;
   private static final float ICON_H = 9.0F;
   private static final float ICON_GAP = 1.0F;
   private static final int ICON_MAX = 10;
   private static final float STAT_GAP_Y = 4.0F;
   private static final float STAT_PAD_X = 4.0F;
   private static final float STAT_PAD_Y = 4.0F;
   private static final float STAT_ROW_W = 99.0F;
   private static final float DUR_BAR_H = 2.0F;
   private static final float DUR_BAR_BG_ALPHA = 85.0F;
   private static final float DUR_BAR_FG_ALPHA = 220.0F;
   private static final long BURST_MS = 350L;
   private static final float GLASS_ALPHA = 130.0F;
   private static final int DOT_COLOR = ColorUtils.rgba(255, 255, 255, 255);
   private static final int HEART_FULL = ColorUtils.rgba(235, 55, 55, 255);
   private static final int HEART_HALF = ColorUtils.rgba(235, 55, 55, 160);
   private static final int HEART_EMPTY = ColorUtils.rgba(255, 255, 255, 40);
   private static final int FOOD_FULL = ColorUtils.rgba(205, 125, 40, 255);
   private static final int FOOD_HALF = ColorUtils.rgba(235, 165, 70, 190);
   private static final int FOOD_EMPTY = ColorUtils.rgba(95, 55, 20, 120);
   private static final int AIR_FULL = ColorUtils.rgba(80, 160, 255, 255);
   private static final int AIR_HALF = ColorUtils.rgba(80, 160, 255, 160);
   private static final int AIR_EMPTY = ColorUtils.rgba(255, 255, 255, 40);
   private final AnimationUtils showAnim = new AnimationUtils(0.0F, 9.0F, Easings.CUBIC_OUT);
   private float handSlotAnim = 0.0F;
   private float visHp = -1.0F;
   private float visFood = -1.0F;
   private float visAir = -1.0F;
   private float lastRealHp = -1.0F;
   private float lastRealFood = -1.0F;
   private float lastAir = -1.0F;
   private boolean wasCreative = false;
   private float smoothSelectedSlot = -1.0F;
   private final List<CustomHotbar.IconBurst> heartBursts = new ArrayList<>();
   private final List<CustomHotbar.IconBurst> foodBursts = new ArrayList<>();
   private final List<CustomHotbar.IconBurst> airBursts = new ArrayList<>();

   public CustomHotbar(Draggable draggable) {
      super(draggable);
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      class_1657 player = mc.field_1724;
      if (player != null && mc.field_1687 != null) {
         boolean creative = player.method_31549().field_7477;
         if (creative) {
            this.wasCreative = true;
            this.visHp = -1.0F;
            this.visFood = -1.0F;
            this.visAir = -1.0F;
            this.lastRealHp = -1.0F;
            this.lastRealFood = -1.0F;
            this.lastAir = -1.0F;
            this.heartBursts.clear();
            this.foodBursts.clear();
            this.airBursts.clear();
         } else if (this.wasCreative) {
            this.visHp = player.method_6032();
            this.visFood = player.method_7344().method_7586();
            this.visAir = player.method_5669();
            this.lastRealHp = this.visHp;
            this.lastRealFood = this.visFood;
            this.lastAir = this.visAir;
            this.wasCreative = false;
         }

         this.showAnim.update(1.0F);
         float show = class_3532.method_15363(this.showAnim.getValue(), 0.0F, 1.0F);
         this.draggable.setWidth(208.0F);
         this.draggable.setHeight(80.0F);
         if (!this.draggable.hasCustomPosition()) {
            float defaultX = mc.method_22683().method_4486() / 2.0F - this.draggable.getWidth() / 2.0F;
            float defaultY = mc.method_22683().method_4502() - this.draggable.getHeight();
            this.draggable.setX(defaultX);
            this.draggable.setY(defaultY);
         }

         class_1799 offHandStack = player.method_6079();
         boolean hasOffHandItem = !offHandStack.method_7960();
         float handTarget = hasOffHandItem ? 1.0F : 0.0F;
         this.handSlotAnim = this.handSlotAnim + (handTarget - this.handSlotAnim) * 0.18F;
         if (Math.abs(this.handSlotAnim - handTarget) < 0.001F) {
            this.handSlotAnim = handTarget;
         }

         class_4587 matrices = eventRender.getContext().method_51448();
         float x = this.draggable.getX();
         float y = this.draggable.getY();
         float width = 208.0F;
         float hotbarY = y + 8.0F + 27.0F + 12.0F;
         float healthY = hotbarY - 9.0F - 6.0F;
         float foodY = healthY;
         float airY = healthY - 12.0F;
         float hpStartX = x + 4.0F - 5.0F;
         float foodStartX = x + width - 4.0F - 99.0F + 5.0F;
         float airStartX = foodStartX;
         if (!creative) {
            float realHp = player.method_6032();
            float realFood = player.method_7344().method_7586();
            if (this.visHp < 0.0F) {
               this.visHp = realHp;
            }

            if (this.visFood < 0.0F) {
               this.visFood = realFood;
            }

            this.visHp = this.visHp + (realHp - this.visHp) * 0.12F;
            this.visFood = this.visFood + (realFood - this.visFood) * 0.12F;
            if (Math.abs(this.visHp - realHp) < 0.01F) {
               this.visHp = realHp;
            }

            if (Math.abs(this.visFood - realFood) < 0.01F) {
               this.visFood = realFood;
            }

            float hpIcons = realHp / 2.0F;
            float foodIcons = realFood / 2.0F;
            if (this.lastRealHp >= 0.0F && realHp < this.lastRealHp) {
               this.spawnDisappearBursts(this.lastRealHp / 2.0F, hpIcons, hpStartX, healthY, this.heartBursts, HEART_FULL);
            }

            if (this.lastRealFood >= 0.0F && realFood < this.lastRealFood) {
               this.spawnDisappearBursts(this.lastRealFood / 2.0F, foodIcons, foodStartX, foodY, this.foodBursts, FOOD_FULL);
            }

            this.lastRealHp = realHp;
            this.lastRealFood = realFood;
            this.drawStatRow(matrices, hpStartX, healthY, hpIcons, HEART_FULL, HEART_HALF, HEART_EMPTY);
            this.drawStatRow(matrices, foodStartX, foodY, foodIcons, FOOD_FULL, FOOD_HALF, FOOD_EMPTY);
            this.renderBursts(matrices, this.heartBursts, show);
            this.renderBursts(matrices, this.foodBursts, show);
            this.updateBursts(this.heartBursts);
            this.updateBursts(this.foodBursts);
            boolean inWater = player.method_5869() || player.method_5799();
            int currentAir = player.method_5669();
            if (inWater) {
               if (this.visAir < 0.0F) {
                  this.visAir = currentAir;
               }

               this.visAir = this.visAir + (currentAir - this.visAir) * 0.08F;
               if (Math.abs(this.visAir - currentAir) < 0.01F) {
                  this.visAir = currentAir;
               }

               float airIcons = this.visAir / 30.0F;
               if (this.lastAir < 0.0F) {
                  this.lastAir = currentAir;
               }

               if (currentAir < this.lastAir) {
                  this.spawnDisappearBursts(this.lastAir / 30.0F, currentAir / 30.0F, airStartX, airY, this.airBursts, AIR_FULL);
               }

               this.lastAir = currentAir;
               this.drawStatRow(matrices, airStartX, airY, airIcons, AIR_FULL, AIR_HALF, AIR_EMPTY);
               this.renderBursts(matrices, this.airBursts, show);
               this.updateBursts(this.airBursts);
            } else {
               this.lastAir = -1.0F;
               this.visAir = -1.0F;
               this.airBursts.clear();
            }
         }

         float baseHotbarW = 208.0F;
         float hotbarH = 33.0F;
         float handCellW = 20.0F * this.handSlotAnim;
         float hotbarX = x;
         float hotbarBgX = hotbarX - handCellW;
         float hotbarBgW = baseHotbarW + handCellW;
         if (130.0F * show >= 1.0F) {
            RenderUtils.drawLiquidGlass(matrices, hotbarBgX, hotbarY, hotbarBgW, hotbarH, 6.0F, 6.0F, ColorUtils.rgba(255, 255, 255, (int)(130.0F * show)));
         }

         float slotsStartX = hotbarX + 6.0F;
         if (this.handSlotAnim > 0.01F && hasOffHandItem) {
            float slotY = hotbarY + 5.0F;
            float handCellX = hotbarX - handCellW + 0.5F + 4.0F;
            float sepX = hotbarX - 0.5F + 4.0F;
            float sepY = slotY + 4.0F;
            float sepH = 12.0F;
            RenderUtils.drawRoundedRect(matrices, sepX, sepY, 1.0F, sepH, 0.5F, ColorUtils.rgba(255, 255, 255, (int)(95.0F * this.handSlotAnim * show)));
            float itemScale = 0.9F + 0.1F * this.handSlotAnim;
            float itemSize = 16.0F * itemScale;
            float itemX = handCellX + (handCellW - itemSize) / 2.0F;
            float itemY = slotY + (18.0F - itemSize) / 2.0F - 0.5F * this.handSlotAnim + 2.0F;
            this.drawItem(eventRender, matrices, offHandStack, itemX, itemY, itemSize);
            this.drawDurabilityBar(matrices, offHandStack, itemX, itemY, itemSize, show, this.handSlotAnim);
            if (offHandStack.method_7947() > 1) {
               Font smallFont = Fonts.getFont("suisse", 8);
               String cnt = String.valueOf(offHandStack.method_7947());
               float cntX = handCellX + handCellW - smallFont.getWidth(cnt) - 1.0F;
               float cntY = itemY + itemSize - smallFont.getHeight() - 1.0F;
               smallFont.draw(matrices, cnt, cntX, cntY, ColorUtils.rgba(255, 255, 255, (int)((145.0F + 110.0F * this.handSlotAnim) * show)));
            }
         }

         Font font = Fonts.getFont("suisse", 9);
         int selectedSlot = player.method_31548().field_7545;
         if (this.smoothSelectedSlot < 0.0F) {
            this.smoothSelectedSlot = selectedSlot;
         } else {
            this.smoothSelectedSlot = this.smoothSelectedSlot + (selectedSlot - this.smoothSelectedSlot) * 0.22F;
         }

         if (Math.abs(this.smoothSelectedSlot - selectedSlot) < 0.001F) {
            this.smoothSelectedSlot = selectedSlot;
         }

         float dotCenterX = slotsStartX + this.smoothSelectedSlot * 22.0F + 10.0F;
         float dotFocus = this.getSlotFocus(selectedSlot, this.smoothSelectedSlot);
         float dotScale = 0.8F + 0.2F * dotFocus;
         float dotW = 4.0F * dotScale;
         float dotH = 4.0F * dotScale;
         float dotY = hotbarY + 5.0F + 18.0F - 0.5F + 2.0F;

         for (int i = 0; i < 9; i++) {
            float focus = this.getSlotFocus(i, this.smoothSelectedSlot);
            float slotCenterX = slotsStartX + i * 22.0F + 10.0F;
            float slotTopY = hotbarY + 5.0F;
            class_1799 stack = player.method_31548().method_5438(i);
            if (!stack.method_7960()) {
               float itemSize = 14.0F + 2.0F * focus;
               float itemX = slotCenterX - itemSize / 2.0F;
               float itemY = slotTopY + (18.0F - itemSize) / 2.0F - 3.0F * focus + 2.0F;
               this.drawItem(eventRender, matrices, stack, itemX, itemY, itemSize);
               this.drawDurabilityBar(matrices, stack, itemX, itemY, itemSize, show, 1.0F);
               if (stack.method_7947() > 1) {
                  Font smallFont = Fonts.getFont("suisse", 8);
                  String cnt = String.valueOf(stack.method_7947());
                  float cntX = slotCenterX + itemSize / 2.0F - smallFont.getWidth(cnt);
                  float cntY = itemY + itemSize - smallFont.getHeight();
                  smallFont.draw(matrices, cnt, cntX, cntY, ColorUtils.rgba(255, 255, 255, (int)((145.0F + 110.0F * focus) * show)));
               }
            } else {
               String num = String.valueOf(i + 1);
               float numW = font.getWidth(num);
               float numH = font.getHeight();
               float numX = slotCenterX - numW / 2.0F;
               float numY = slotTopY + (18.0F - numH) / 2.0F - 3.0F * focus + 2.0F;
               float alpha = (110.0F + 150.0F * focus) * show;
               font.draw(matrices, num, numX, numY, ColorUtils.rgba(255, 255, 255, (int)alpha));
            }
         }

         RenderUtils.drawRoundedRect(matrices, dotCenterX - dotW / 2.0F, dotY, dotW, dotH, dotH / 2.0F, ColorUtils.applyAlpha(DOT_COLOR, show));
      } else {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      }
   }

   private void drawItem(EventRender.Default eventRender, class_4587 matrices, class_1799 stack, float x, float y, float size) {
      if (!stack.method_7960() && !(size < 0.5F)) {
         float scale = size / 16.0F;
         matrices.method_22903();
         matrices.method_46416(x, y, 0.0F);
         matrices.method_22905(scale, scale, 1.0F);
         eventRender.getContext().method_51427(stack, 0, 0);
         matrices.method_22909();
      }
   }

   private void drawDurabilityBar(class_4587 matrices, class_1799 stack, float itemX, float itemY, float itemSize, float show, float anim) {
      if (stack.method_7963() && stack.method_7936() > 0) {
         int maxDamage = stack.method_7936();
         int damage = stack.method_7919();
         float durability = class_3532.method_15363((float)(maxDamage - damage) / maxDamage, 0.0F, 1.0F);
         float barW = Math.max(8.0F, itemSize);
         float barX = itemX;
         float barY = itemY + itemSize + 1.0F;
         RenderUtils.drawRoundedRect(matrices, barX, barY, barW, 2.0F, 1.0F, ColorUtils.rgba(0, 0, 0, (int)(85.0F * show * anim)));
         float fillW = barW * durability;
         if (fillW > 0.0F) {
            RenderUtils.drawRoundedRect(
               matrices, barX, barY, fillW, 2.0F, 1.0F, ColorUtils.setAlphaColor(this.getDurabilityColor(durability), (int)(220.0F * show * anim))
            );
         }
      }
   }

   private int getDurabilityColor(float durability) {
      durability = class_3532.method_15363(durability, 0.0F, 1.0F);
      int r = (int)(255.0F * (1.0F - durability));
      int g = (int)(255.0F * durability);
      int b = 40;
      return ColorUtils.rgba(r, g, b, 255);
   }

   private float getSlotFocus(int slotIndex, float selectedSlot) {
      float distance = Math.abs(slotIndex - selectedSlot);
      float focus = 1.0F / (1.0F + distance * distance * 0.85F);
      return class_3532.method_15363(focus, 0.0F, 1.0F);
   }

   private void drawStatRow(class_4587 matrices, float startX, float startY, float value, int fullColor, int halfColor, int emptyColor) {
      for (int i = 0; i < 10; i++) {
         int state = this.getIconState(value, i);
         float iconX = startX + i * 10.0F;
         if (state == 2) {
            RenderUtils.drawRoundedRect(matrices, iconX, startY, 9.0F, 9.0F, 2.0F, fullColor);
         } else if (state == 1) {
            RenderUtils.drawRoundedRect(matrices, iconX, startY, 9.0F, 9.0F, 2.0F, emptyColor);
            RenderUtils.drawRoundedRect(matrices, iconX, startY, 4.5F, 9.0F, 2.0F, halfColor);
         } else {
            RenderUtils.drawRoundedRect(matrices, iconX, startY, 9.0F, 9.0F, 2.0F, emptyColor);
         }
      }
   }

   private void spawnDisappearBursts(float prevValue, float currValue, float startX, float startY, List<CustomHotbar.IconBurst> target, int color) {
      for (int i = 0; i < 10; i++) {
         int prevState = this.getIconState(prevValue, i);
         int currState = this.getIconState(currValue, i);
         if (currState < prevState) {
            float iconX = startX + i * 10.0F;
            target.add(new CustomHotbar.IconBurst(iconX + 4.5F, startY + 4.5F, color));
         }
      }
   }

   private int getIconState(float value, int index) {
      float remaining = value - index;
      if (remaining >= 1.0F) {
         return 2;
      } else {
         return remaining >= 0.5F ? 1 : 0;
      }
   }

   private void updateBursts(List<CustomHotbar.IconBurst> bursts) {
      Iterator<CustomHotbar.IconBurst> it = bursts.iterator();

      while (it.hasNext()) {
         if (it.next().isFinished()) {
            it.remove();
         }
      }
   }

   private void renderBursts(class_4587 matrices, List<CustomHotbar.IconBurst> bursts, float show) {
      for (CustomHotbar.IconBurst burst : bursts) {
         float t = burst.getProgress();
         float ease = this.easeOutCubic(t);
         float scale = 1.0F + 0.55F * ease;
         float alpha = 1.0F - ease;
         float rise = 9.0F * ease;
         float size = 9.0F * scale;
         float bx = burst.centerX - size / 2.0F;
         float by = burst.centerY - size / 2.0F - rise;
         RenderUtils.drawRoundedRect(matrices, bx, by, size, size, 2.0F, ColorUtils.setAlphaColor(burst.color, (int)(220.0F * alpha * show)));
      }
   }

   private float easeOutCubic(float t) {
      float inv = 1.0F - class_3532.method_15363(t, 0.0F, 1.0F);
      return 1.0F - inv * inv * inv;
   }

   private static final class IconBurst {
      final float centerX;
      final float centerY;
      final int color;
      final long startTime;

      IconBurst(float centerX, float centerY, int color) {
         this.centerX = centerX;
         this.centerY = centerY;
         this.color = color;
         this.startTime = System.currentTimeMillis();
      }

      float getProgress() {
         return (float)(System.currentTimeMillis() - this.startTime) / 350.0F;
      }

      boolean isFinished() {
         return System.currentTimeMillis() - this.startTime >= 350L;
      }
   }
}
