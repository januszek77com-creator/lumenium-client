package polar.ru.client.modules.impl.render.base.implement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.class_1058;
import net.minecraft.class_1074;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_3532;
import net.minecraft.class_6880;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class Potions extends InterfaceProcessing {
   private static final float BASE_MIN_WIDTH = 64.0F;
   private static final float EXTRA_WIDTH = 0.0F;
   private static final float ROW_HEIGHT = 10.5F;
   private static final float HEADER_HEIGHT = 16.0F;
   private static final float HEADER_GAP = 0.1F;
   private static final float CONTENT_PAD_TOP = 2.5F;
   private static final float CONTENT_PAD_BOTTOM = 0.8F;
   private static final int EXPIRING_TICKS = 100;
   private static final float PULSE_SPEED_EXPIRING = 3.8F;
   private static final float PULSE_SPEED_BAD = 1.6F;
   private final Map<class_1291, AnimationUtils> animations = new LinkedHashMap<>();
   private final Map<class_1291, Potions.PotionSnapshot> snapshots = new HashMap<>();
   private final Map<class_1291, Integer> maxDurations = new HashMap<>();
   private final Set<class_1291> renderOrderSeen = new HashSet<>();
   private final AnimationUtils widthAnimation = new AnimationUtils(60.0F, 10.5F, Easings.QUAD_OUT);
   private final AnimationUtils heightAnimation = new AnimationUtils(16.0F, 10.5F, Easings.QUAD_OUT);

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   public Potions(Draggable draggable) {
      super(draggable);
   }

   private MCFontRenderer myfont(int size) {
      return FontBridge.ttf("myfont.ttf", size);
   }

   private AnimationUtils getAnimation(class_1291 effect) {
      return this.animations.computeIfAbsent(effect, e -> new AnimationUtils(0.0F, 10.5F, Easings.QUAD_OUT));
   }

   private static String getLevelSuffix(int level) {
      int n = Math.max(1, level);

      return switch (n) {
         case 1 -> "I";
         case 2 -> "II";
         case 3 -> "III";
         case 4 -> "IV";
         case 5 -> "V";
         case 6 -> "VI";
         case 7 -> "VII";
         case 8 -> "VIII";
         case 9 -> "IX";
         case 10 -> "X";
         default -> "X".repeat(n / 10) + getLevelSuffix(n % 10 == 0 ? 10 : n % 10);
      };
   }

   private static String formatDuration(int duration, boolean infinite) {
      if (infinite) {
         return "inf";
      }

      int seconds = Math.max(0, duration / 20);
      int secs = seconds % 60;
      return seconds / 60 + ":" + (secs < 10 ? "0" + secs : String.valueOf(secs));
   }

   private void updateSnapshot(class_1293 effect) {
      class_1291 type = (class_1291)effect.method_5579().comp_349();
      Potions.PotionSnapshot s = this.snapshots.computeIfAbsent(type, e -> new Potions.PotionSnapshot());
      s.entry = effect.method_5579();
      s.baseName = class_1074.method_4662(effect.method_5586(), new Object[0]);
      s.amplifier = effect.method_5578() + 1;
      s.duration = effect.method_5584();
      s.infinite = effect.method_48559();
   }

   private List<class_1291> buildRenderOrder(Collection<class_1293> effects, Set<class_1291> active) {
      List order = new ArrayList();
      this.renderOrderSeen.clear();

      for (class_1293 effect : effects) {
         class_1291 type = (class_1291)effect.method_5579().comp_349();
         if (this.renderOrderSeen.add(type)) {
            order.add(type);
         }
      }

      for (class_1291 type : this.animations.keySet()) {
         if (!active.contains(type)) {
            order.add(type);
         }
      }

      return order;
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   public void DefaultStyle(EventRender.Default eventRender) {
      float baseX = this.draggable.getX();
      float y = this.draggable.getY();
      int colorTheme = this.getStableThemeColor();
      float targetWidth = 64.0F;
      int visibleCount = 0;
      Collection<class_1293> effects = mc != null && mc.field_1724 != null ? mc.field_1724.method_6026() : List.of();
      Set<class_1291> active = new HashSet<>();

      for (class_1293 effect : effects) {
         class_1291 type = (class_1291)effect.method_5579().comp_349();
         active.add(type);
         this.getAnimation(type).update(1.0F);
         this.updateSnapshot(effect);
         int duration = effect.method_5584();
         Integer prevMax = this.maxDurations.get(type);
         if (prevMax == null || duration > prevMax) {
            this.maxDurations.put(type, duration);
         }
      }

      for (Entry<class_1291, AnimationUtils> e : this.animations.entrySet()) {
         if (!active.contains(e.getKey())) {
            e.getValue().update(0.0F);
         }
      }

      List<class_1291> renderOrder = this.buildRenderOrder(effects, active);
      boolean hasVisibleEffects = false;

      for (class_1291 type : renderOrder) {
         float animValue = this.getAnimation(type).getValue();
         Potions.PotionSnapshot snapshot = this.snapshots.get(type);
         if (animValue > 0.01F && snapshot != null) {
            hasVisibleEffects = true;
            break;
         }
      }

      if (!hasVisibleEffects) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         for (class_1291 typex : renderOrder) {
            float animValue = this.getAnimation(typex).getValue();
            Potions.PotionSnapshot snapshot = this.snapshots.get(typex);
            if (animValue > 0.01F && snapshot != null) {
               visibleCount++;
               String baseName = snapshot.baseName;
               String levelSuffix = getLevelSuffix(snapshot.amplifier);
               String time = formatDuration(snapshot.duration, snapshot.infinite);
               float textWidth = this.issue(12).getWidth(baseName);
               if (!levelSuffix.isEmpty()) {
                  textWidth += this.issue(12).getWidth(" " + levelSuffix);
               }

               float timeBoxWidth = Math.max(this.issue(10).getStringWidth(time) + 4.0F, 9.0F);
               float rowWidth = textWidth + timeBoxWidth + 32.0F;
               if (rowWidth > targetWidth) {
                  targetWidth = rowWidth;
               }
            }
         }

         float targetHeight = 18.6F + visibleCount * 10.5F + 0.8F;
         this.widthAnimation.update(targetWidth);
         this.heightAnimation.update(targetHeight);
         float width = this.widthAnimation.getValue() + 0.0F;
         float height = this.heightAnimation.getValue();
         float rightEdge = baseX + width;
         float x = baseX;
         RenderUtils.drawDefaultHudElementRects(eventRender.getContext().method_51448(), baseX, y, width, height, colorTheme, this.isUnusualRectType());
         this.issue(14).draw(eventRender.getContext().method_51448(), "Potions", baseX + 5.2F, y + 6.0F, -1);
         this.myfont(15).drawString("e", rightEdge - 12.0F, y + 7.0F, colorTheme);
         float offsetY = 18.6F;
         int effectIndex = 0;

         for (class_1291 typexx : renderOrder) {
            float animValue = this.getAnimation(typexx).getValue();
            Potions.PotionSnapshot snapshot = this.snapshots.get(typexx);
            if (!(animValue <= 0.01F) && snapshot != null) {
               ScissorUtils.push();
               ScissorUtils.setFromComponentCoordinates(x, y, width, height);
               int alpha = (int)(255.0F * animValue);
               float iconSize = 8.0F;
               float iconX = x + 4.0F;
               float iconY = y + offsetY - 2.0F;
               if (snapshot.entry != null) {
                  class_1058 sprite = mc.method_18505().method_18663(snapshot.entry);
                  RenderUtils.drawSprite(eventRender.getContext().method_51448(), sprite, iconX, iconY, (int)iconSize, ColorUtils.rgba(255, 255, 255, alpha));
               }

               String baseNamex = snapshot.baseName;
               String levelSuffixx = getLevelSuffix(snapshot.amplifier);
               float textX = iconX + iconSize + 3.0F;
               float textY = y + 1.0F + offsetY;
               this.issue(12).draw(eventRender.getContext().method_51448(), baseNamex, textX, textY, ColorUtils.rgba(255, 255, 255, alpha));
               if (!levelSuffixx.isEmpty()) {
                  float baseWidth = this.issue(12).getWidth(baseNamex);
                  this.issue(12)
                     .draw(eventRender.getContext().method_51448(), " " + levelSuffixx, textX + baseWidth, textY + 0.2F, ColorUtils.rgba(255, 255, 255, alpha));
               }

               String timex = formatDuration(snapshot.duration, snapshot.infinite);
               float timeBoxWidth = Math.max(this.issue(10).getStringWidth(timex) + 4.0F, 9.0F);
               float ringSize = 6.0F;
               float ringGap = 3.0F;
               float timeBoxX = rightEdge - timeBoxWidth - 4.0F;
               float ringX = timeBoxX - ringGap - ringSize;
               float boxY = y + offsetY - 2.0F;
               float blurStartX = ringX - 3.0F;
               float blurWidth = timeBoxX + timeBoxWidth - blurStartX + 1.0F;
               RenderUtils.drawBlur(eventRender.getContext().method_51448(), blurStartX, boxY, blurWidth, 9.0F, 1.5F, 5.0F, ColorUtils.rgba(255, 255, 255, 255));
               RenderUtils.drawBlur(eventRender.getContext().method_51448(), blurStartX, boxY, blurWidth, 9.0F, 1.5F, 5.0F, ColorUtils.rgba(0, 0, 0, 180));
               this.issue(12)
                  .drawCenteredString(
                     eventRender.getContext().method_51448(), timex, timeBoxX + timeBoxWidth / 2.0F, y + offsetY + 1.3F, ColorUtils.rgba(255, 255, 255, alpha)
                  );
               float progress = 1.0F;
               if (!snapshot.infinite) {
                  int currentDuration = snapshot.duration;
                  int maxDuration = this.maxDurations.getOrDefault(typexx, currentDuration);
                  if (maxDuration > 0) {
                     progress = class_3532.method_15363((float)currentDuration / maxDuration, 0.0F, 1.0F);
                  } else {
                     progress = 0.0F;
                  }
               }

               int grayColor = ColorUtils.rgba(55, 55, 55, alpha);
               int ringColor = ColorUtils.setAlphaColor(colorTheme, alpha);
               float thickness = 1.75F;
               float ringY = y + offsetY - 0.7F;
               RenderUtils.drawRingArc(eventRender.getContext().method_51448(), ringX, ringY, ringSize, thickness, -90.0F, 270.0F, grayColor);
               if (progress > 0.0F) {
                  float endAngle = -90.0F + 360.0F * progress;
                  RenderUtils.drawRingArc(eventRender.getContext().method_51448(), ringX, ringY, ringSize, thickness, -90.0F, endAngle, ringColor);
               }

               offsetY += 10.5F * animValue;
               effectIndex++;
               ScissorUtils.pop();
               ScissorUtils.unset();
            } else {
               effectIndex++;
            }
         }

         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }

   private int getStableThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private static final class PotionSnapshot {
      class_6880<class_1291> entry;
      String baseName;
      int amplifier;
      int duration;
      boolean infinite;
   }
}
