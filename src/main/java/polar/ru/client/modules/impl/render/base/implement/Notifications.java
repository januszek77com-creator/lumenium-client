package polar.ru.client.modules.impl.render.base.implement;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.notification.NotificationManager;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class Notifications extends InterfaceProcessing {
   private static final float DEFAULT_PAD_X = 7.0F;
   private static final float DEFAULT_ICON_TEXT_GAP = 1.0F;
   private static final float PREVIEW_ICON_TEXT_GAP = 2.0F;
   private static final float STATE_RING_SIZE = 6.0F;
   private static final float STATE_RING_GAP = 2.0F;
   private final Map<NotificationManager.Entry, AnimationUtils> appearAnimations = new HashMap<>();
   private final Map<NotificationManager.Entry, Float> currentYPositions = new HashMap<>();
   private final Set<NotificationManager.Entry> activeEntriesScratch = new HashSet<>();
   private long lastRenderTime = System.currentTimeMillis();
   private float previewAlpha = 0.0F;

   public Notifications(Draggable draggable) {
      super(draggable);
   }

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   private Font icons(int size) {
      return Fonts.getFont("clickgui", size);
   }

   private String getEntryText(NotificationManager.Entry entry) {
      if (entry.isCustom()) {
         return entry.customText;
      }

      String state = entry.enabled ? "Enabled!" : "Disabled!";
      return entry.moduleName + " " + state;
   }

   private float getDefaultEntryWidth(NotificationManager.Entry entry, float padX) {
      String text = this.getEntryText(entry);
      String iconGlyph = entry.categoryIcon != null && !entry.categoryIcon.isEmpty() ? entry.categoryIcon : "?";
      float stateRingWidth = entry.isCustom() ? 0.0F : 9.0F;
      return this.issue(13).getWidth(text) + this.icons(14).getWidth(iconGlyph) + padX * 2.0F + 1.0F + stateRingWidth;
   }

   private float getPreviewWidth(String previewText, String previewIconGlyph, float padX) {
      return this.issue(13).getWidth(previewText) + this.icons(16).getWidth(previewIconGlyph) + padX * 2.0F + 2.0F;
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   private void DefaultStyle(EventRender.Default eventRender) {
      if (mc != null) {
         long currentTime = System.currentTimeMillis();
         float deltaTime = (float)(currentTime - this.lastRenderTime) / 1000.0F;
         this.lastRenderTime = currentTime;
         List<NotificationManager.Entry> entries = NotificationManager.getActive();
         boolean isChatOpen = mc.field_1755 instanceof class_408;
         boolean shouldRender = !entries.isEmpty() || isChatOpen;
         float targetPreviewAlpha = isChatOpen ? 0.7F : 0.0F;
         float alphaSpeed = 8.0F;
         this.previewAlpha = this.previewAlpha + (targetPreviewAlpha - this.previewAlpha) * Math.min(1.0F, alphaSpeed * deltaTime);
         if (!shouldRender && this.previewAlpha < 0.01F) {
            this.appearAnimations.clear();
            this.currentYPositions.clear();
            this.previewAlpha = 0.0F;
         } else {
            float baseX = this.draggable.getX();
            float baseY = this.draggable.getY();
            int colorTheme;
            if (!polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")) {
               colorTheme = polar.INSTANCE.themeStorage.getThemes().getTheme().color[0];
            } else {
               colorTheme = ColorUtils.getThemeColor();
            }

            boolean drawSquares = this.isUnusualRectType();
            long now = System.currentTimeMillis();
            float height = 16.0F;
            float spacing = 3.0F;
            float lerpSpeed = 12.0F;
            float padX = 7.0F;
            String previewText = "Click me to open settings!";
            String previewIconGlyph = "A";
            float previewIconW = this.icons(16).getWidth(previewIconGlyph);
            float previewWidth = this.getPreviewWidth(previewText, previewIconGlyph, padX);
            float maxWidth = previewWidth;

            for (NotificationManager.Entry entry : entries) {
               float width = this.getDefaultEntryWidth(entry, padX);
               if (width > maxWidth) {
                  maxWidth = width;
               }
            }

            float targetY = baseY;
            if (this.previewAlpha > 0.01F) {
               float x = baseX + (maxWidth - previewWidth) * 0.5F;
               float alpha = this.previewAlpha;
               float scale = 0.86F + 0.14F * alpha;
               int base = ColorUtils.setAlphaColor(ColorUtils.rgba(50, 50, 50, 255), (int)(255.0F * alpha));
               int top = ColorUtils.setAlphaColor(ColorUtils.darken(colorTheme, 0.15F), (int)(255.0F * alpha));
               int bottom = ColorUtils.setAlphaColor(ColorUtils.darken(colorTheme, 0.05F), (int)(255.0F * alpha));
               float cx = x + previewWidth * 0.5F;
               float cy = baseY + height * 0.5F;
               class_4587 ms = eventRender.getContext().method_51448();
               ms.method_22903();
               ms.method_46416(cx, cy, 0.0F);
               ms.method_22905(scale, scale, 1.0F);
               ms.method_46416(-cx, -cy, 0.0F);
               RenderUtils.drawDefaultHudPanel(ms, x, baseY, previewWidth, height, 4.0F, 4.0F, base, top, bottom);
               float squareAlpha = alpha * alpha * (3.0F - 2.0F * alpha);
               if (drawSquares && squareAlpha > 0.08F) {
                  RenderUtils.drawHudSquarePattern(ms, x, baseY, previewWidth, height, ColorUtils.setAlphaColor(colorTheme, (int)(255.0F * squareAlpha)));
               }

               int textColor = ColorUtils.setAlphaColor(-1, (int)(255.0F * alpha));
               int iconColor = ColorUtils.setAlphaColor(colorTheme, (int)(255.0F * alpha));
               this.icons(16).draw(ms, previewIconGlyph, x + padX - 3.5F, baseY + 5.2F, iconColor);
               this.issue(13).draw(ms, previewText, x + padX + previewIconW + 5.5F, baseY + 6.8F, textColor);
               ms.method_22909();
               targetY = baseY + (height + spacing);
            }

            for (NotificationManager.Entry entryx : entries) {
               AnimationUtils anim = this.appearAnimations.computeIfAbsent(entryx, e -> new AnimationUtils(0.0F, 12.0F, Easings.QUAD_OUT));
               long age = now - entryx.startTime;
               anim.update(1.0F);
               float appear = anim.getValue();
               float alpha = appear;
               if (age > 1500L) {
                  alpha = (1.0F - (float)(age - 1500L) / 200.0F) * appear;
               }

               if (alpha <= 0.0F) {
                  targetY += height + spacing;
               } else {
                  Float currentY = this.currentYPositions.get(entryx);
                  if (currentY == null) {
                     currentY = targetY;
                  }

                  float diff = targetY - currentY;
                  if (Math.abs(diff) > 0.01F) {
                     currentY = currentY + diff * Math.min(1.0F, lerpSpeed * deltaTime);
                  } else {
                     currentY = targetY;
                  }

                  this.currentYPositions.put(entryx, currentY);
                  String text = this.getEntryText(entryx);
                  String iconGlyph = entryx.categoryIcon != null && !entryx.categoryIcon.isEmpty() ? entryx.categoryIcon : "?";
                  float iconW = this.icons(14).getWidth(iconGlyph);
                  float width = this.getDefaultEntryWidth(entryx, padX);
                  float x = baseX + (maxWidth - width) * 0.5F;
                  float slide = 6.0F * (1.0F - appear);
                  float renderY = currentY + slide;
                  float scale = 0.86F + 0.14F * alpha;
                  boolean disabled = !entryx.isCustom() && !entryx.enabled;
                  int enabledGreen = ColorUtils.rgba(70, 220, 95, 255);
                  int disabledRed = ColorUtils.rgba(225, 70, 70, 255);
                  int base = ColorUtils.setAlphaColor(ColorUtils.rgba(50, 50, 50, 255), (int)(255.0F * alpha));
                  int top = ColorUtils.setAlphaColor(ColorUtils.darken(colorTheme, 0.15F), (int)(255.0F * alpha));
                  int bottom = ColorUtils.setAlphaColor(ColorUtils.darken(colorTheme, 0.05F), (int)(255.0F * alpha));
                  float cx = x + width * 0.5F;
                  float cy = renderY + height * 0.5F;
                  class_4587 ms = eventRender.getContext().method_51448();
                  ms.method_22903();
                  ms.method_46416(cx, cy, 0.0F);
                  ms.method_22905(scale, scale, 1.0F);
                  ms.method_46416(-cx, -cy, 0.0F);
                  RenderUtils.drawDefaultHudPanel(ms, x, renderY, width, height, 4.0F, 4.0F, base, top, bottom);
                  float squareAlpha = alpha * alpha * (3.0F - 2.0F * alpha);
                  if (drawSquares && squareAlpha > 0.08F) {
                     RenderUtils.drawHudSquarePattern(ms, x, renderY, width, height, ColorUtils.setAlphaColor(colorTheme, (int)(255.0F * squareAlpha)));
                  }

                  int textColor = ColorUtils.setAlphaColor(-1, (int)(255.0F * alpha));
                  int iconColor = ColorUtils.setAlphaColor(colorTheme, (int)(255.0F * alpha));
                  this.icons(14).draw(ms, iconGlyph, x + padX - 1.5F, renderY + 5.8F, iconColor);
                  float textX = x + padX + iconW + 1.0F;
                  if (!entryx.isCustom()) {
                     String modulePart = entryx.moduleName + " ";
                     String statePart = text.length() > modulePart.length() ? text.substring(modulePart.length()) : "";
                     int stateColor = disabled ? disabledRed : enabledGreen;
                     this.issue(13).draw(ms, modulePart, textX + 2.0F, renderY + 6.8F, textColor);
                     float stateX = textX + this.issue(13).getWidth(modulePart) - 0.5F + 2.0F;
                     this.issue(13).draw(ms, statePart, stateX, renderY + 7.0F, ColorUtils.setAlphaColor(stateColor, (int)(255.0F * alpha)));
                     float ringX = stateX + this.issue(13).getWidth(statePart) + 2.0F;
                     float ringY = renderY + 5.2F;
                     float progress = class_3532.method_15363(1.0F - (float)age / 1700.0F, 0.0F, 1.0F);
                     int ringBg = ColorUtils.rgba(55, 55, 55, (int)(170.0F * alpha));
                     int ringColor = ColorUtils.setAlphaColor(stateColor, (int)(255.0F * alpha));
                     RenderUtils.drawRingArc(ms, ringX, ringY, 6.0F, 1.7F, -90.0F, 270.0F, ringBg);
                     if (progress > 0.0F) {
                        RenderUtils.drawRingArc(ms, ringX, ringY, 6.0F, 1.7F, -90.0F, -90.0F + 360.0F * progress, ringColor);
                     }
                  } else {
                     this.issue(13).draw(ms, text, textX, renderY + 6.8F, textColor);
                  }

                  ms.method_22909();
                  targetY += height + spacing;
               }
            }

            this.activeEntriesScratch.clear();
            this.activeEntriesScratch.addAll(entries);
            this.appearAnimations.keySet().removeIf(entryxx -> !this.activeEntriesScratch.contains(entryxx));
            this.currentYPositions.keySet().removeIf(entryxx -> !this.activeEntriesScratch.contains(entryxx));
            this.draggable.setWidth(maxWidth);
            this.draggable.setHeight(Math.max(1.0F, targetY - baseY));
         }
      }
   }
}
