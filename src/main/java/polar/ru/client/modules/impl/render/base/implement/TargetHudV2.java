package polar.ru.client.modules.impl.render.base.implement;

import java.util.Locale;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.misc.NameProtect;
import polar.ru.client.modules.impl.misc.ScoreboardHP;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class TargetHudV2 extends InterfaceProcessing {
   private final AnimationUtils alphaAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils hpAnimation = new AnimationUtils(1.0F, 9.2F, Easings.QUAD_OUT);
   private final AnimationUtils hpTrailAnimation = new AnimationUtils(1.0F, 6.5F, Easings.QUAD_OUT);
   private final AnimationUtils hpValueAnimation = new AnimationUtils(20.0F, 7.0F, Easings.QUAD_OUT);
   private final AnimationUtils abValueAnimation = new AnimationUtils(0.0F, 7.0F, Easings.QUAD_OUT);
   private final AnimationUtils abAlphaAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils hurtAnimation = new AnimationUtils(0.0F, 11.0F, Easings.QUAD_OUT);
   private class_1309 lastTarget;
   private float maxAbsorption = 20.0F;
   private int cachedBarThemeColor = ColorUtils.rgba(124, 91, 242, 255);

   public TargetHudV2(Draggable draggable) {
      super(draggable);
   }

   private Font font(int size) {
      return Fonts.getFont("suisse", size);
   }

   private int getThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private String getDisplayName(class_1309 target) {
      String raw = target.method_5477().getString();
      if (raw == null || raw.isEmpty()) {
         raw = "Unknown";
      }

      NameProtect np = NameProtect.INSTANCE;
      if (np != null && np.isEnable()) {
         String patched = np.patch(raw);
         if (patched != null) {
            return patched;
         }
      }

      return raw;
   }

   private void drawGlassPanel(class_4587 matrices, float x, float y, float width, float height, float radius, float alpha, int themeColor) {
      RenderUtils.drawBlur(matrices, x, y, width, height, radius, 5.0F, ColorUtils.rgba(255, 255, 255, 255));
      RenderUtils.drawBlur(matrices, x, y, width, height, radius, 5.0F, ColorUtils.rgba(0, 0, 0, 180));
      RenderUtils.drawRoundedRect(matrices, x, y, width, height, radius, ColorUtils.rgba(16, 17, 22, (int)(115.0F * alpha)));
      RenderUtils.drawRoundedRectOutline(
         matrices,
         x,
         y,
         width,
         height,
         radius,
         1.0F,
         ColorUtils.applyAlpha(ColorUtils.darken(themeColor, 0.35F), alpha),
         ColorUtils.applyAlpha(themeColor, alpha),
         ColorUtils.applyAlpha(themeColor, alpha),
         ColorUtils.applyAlpha(ColorUtils.darken(themeColor, 0.35F), alpha)
      );
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (mc.field_1724 == null) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         Aura aura = ModuleClass.aura;
         boolean chatOpen = mc.field_1755 instanceof class_408;
         class_1309 auraTarget = aura != null ? aura.getTarget() : null;
         boolean show = chatOpen || auraTarget != null;
         this.alphaAnimation.setSpeed(show ? 9.0F : 5.0F);
         this.alphaAnimation.update(show ? 1.0F : 0.0F);
         float alpha = class_3532.method_15363(this.alphaAnimation.getValue(), 0.0F, 1.0F);
         if (show) {
            this.lastTarget = (class_1309)(chatOpen ? mc.field_1724 : auraTarget);
         }

         class_1309 target = (class_1309)(show ? (chatOpen ? mc.field_1724 : auraTarget) : this.lastTarget);
         if (target != null && !(alpha <= 0.01F)) {
            float maxHealth = Math.max(1.0F, target.method_6063());
            float healthNow = show ? ScoreboardHP.getHealth(target) : 0.0F;
            this.hpValueAnimation.update(healthNow);
            float animatedHealthValue = class_3532.method_15363(this.hpValueAnimation.getValue(), 0.0F, maxHealth);
            float healthProgress = class_3532.method_15363(healthNow / maxHealth, 0.0F, 1.0F);
            this.hpAnimation.update(healthProgress);
            float hpProgress = class_3532.method_15363(this.hpAnimation.getValue(), 0.0F, 1.0F);
            if (hpProgress > this.hpTrailAnimation.getValue()) {
               this.hpTrailAnimation.setValue(class_3532.method_16439(0.78F, this.hpTrailAnimation.getValue(), hpProgress));
            } else {
               this.hpTrailAnimation.update(hpProgress);
            }

            float hpTrailProgress = class_3532.method_15363(this.hpTrailAnimation.getValue(), 0.0F, 1.0F);
            if (!show) {
               hpTrailProgress = hpProgress;
            }

            float currentAbsorption = target.method_6067();
            if (currentAbsorption > this.maxAbsorption) {
               this.maxAbsorption = currentAbsorption;
            }

            this.abAlphaAnimation.setSpeed(currentAbsorption > 0.0F ? 9.0F : 5.0F);
            this.abAlphaAnimation.update(currentAbsorption > 0.0F ? 1.0F : 0.0F);
            float abAlpha = class_3532.method_15363(this.abAlphaAnimation.getValue(), 0.0F, 1.0F);
            this.hurtAnimation.update(target.field_6235 > 0 ? 1.0F : 0.0F);
            float hurtFlash = class_3532.method_15363(this.hurtAnimation.getValue(), 0.0F, 1.0F);
            int themeColor = this.getThemeColor();
            if (show) {
               this.cachedBarThemeColor = themeColor;
            }

            int barColor = show ? themeColor : this.cachedBarThemeColor;
            String name = this.getDisplayName(target);
            float distance = (float)mc.field_1724.method_33571().method_1022(target.method_19538().method_1031(0.0, target.method_17682() * 0.5F, 0.0));
            String distanceText = String.format(Locale.ROOT, "%.1fm", distance);
            String hpText = (int)animatedHealthValue + " HP";
            float x = this.draggable.getX();
            float y = this.draggable.getY();
            float headSize = 22.0F;
            float padding = 5.0F;
            float gap = 7.5F;
            float rightPad = 7.5F;
            float barH = 4.5F;
            Font nameFont = this.font(14);
            Font smallFont = this.font(11);
            String badgeText = "V2";
            float badgeW = smallFont.getWidth(badgeText) + 5.0F;
            float badgeH = 8.0F;
            float nameW = nameFont.getWidth(name);
            float hpW = smallFont.getWidth(hpText);
            float distW = smallFont.getWidth(distanceText);
            float abTextW = smallFont.getWidth("+" + (int)currentAbsorption + " AB");
            float topRowW = nameW + 4.0F + badgeW + 6.0F + Math.max(hpW + 4.0F + distW, abTextW);
            float contentW = headSize + gap + Math.max(topRowW, 76.0F);
            float width = Math.max(96.0F, padding + contentW + rightPad);
            float height = headSize + padding * 2.0F;
            float headX = x + padding + 1.0F;
            float headY = y + padding;
            float textX = headX + headSize + gap;
            float nameY = headY + 1.0F;
            float badgeX = textX + nameW + 4.0F;
            float badgeY = nameY + 0.5F;
            float barY = headY + headSize - barH - 1.0F;
            float barW = width - (textX - x) - rightPad;
            int drawAlphaInt = (int)(255.0F * alpha);
            class_4587 matrices = eventRender.getContext().method_51448();
            matrices.method_22903();
            this.drawGlassPanel(matrices, x, y, width, height, 7.0F, alpha, barColor);
            float ringPad = 1.6F;
            RenderUtils.drawRoundedRect(
               matrices,
               headX - ringPad,
               headY - ringPad,
               headSize + ringPad * 2.0F,
               headSize + ringPad * 2.0F,
               5.0F,
               ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.25F), alpha * 0.9F)
            );
            if (target instanceof class_1657 playerEntity) {
               RenderUtils.drawPlayerHead(matrices, playerEntity.method_5667(), headX, headY, headSize, 4.0F, alpha, 0.0F);
            } else {
               RenderUtils.drawTargetHudDefaultPlaceholder(matrices, headX, headY, alpha);
            }

            nameFont.drawString(matrices, name, textX, nameY, ColorUtils.rgba(255, 255, 255, drawAlphaInt));
            RenderUtils.drawRoundedRect(matrices, badgeX, badgeY, badgeW, badgeH, 2.0F, ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.45F), alpha));
            smallFont.draw(matrices, badgeText, badgeX + 2.5F, badgeY + 1.5F, ColorUtils.applyAlpha(16777215, alpha));
            float metaY = barY - 7.5F;
            smallFont.draw(matrices, hpText, textX, metaY, ColorUtils.applyAlpha(10988728, drawAlphaInt));
            smallFont.draw(matrices, distanceText, textX + hpW + 6.0F, metaY, ColorUtils.applyAlpha(9080992, drawAlphaInt));
            if (abAlpha > 0.01F && currentAbsorption > 0.0F) {
               String abText = "+" + (int)currentAbsorption + " AB";
               smallFont.drawGradientStringHorizontal(
                  matrices,
                  abText,
                  textX + barW - smallFont.getWidth(abText),
                  metaY,
                  ColorUtils.rgba(236, 183, 39, (int)(255.0F * abAlpha * alpha)),
                  ColorUtils.rgba(200, 140, 20, (int)(255.0F * abAlpha * alpha))
               );
            }

            RenderUtils.drawRoundedRect(matrices, textX, barY, barW, barH, 1.75F, ColorUtils.rgba(38, 40, 52, (int)(185.0F * alpha)));
            this.abValueAnimation.update(show && currentAbsorption > 0.0F ? currentAbsorption : 0.0F);
            float abFill = class_3532.method_15363(this.abValueAnimation.getValue() / Math.max(1.0F, this.maxAbsorption), 0.0F, 1.0F);
            float goldenReservedW = barW * abFill * abAlpha;
            if (goldenReservedW > 1.0F) {
               float goldenX = textX + barW - goldenReservedW;
               RenderUtils.drawGradientRect(
                  matrices,
                  goldenX,
                  barY,
                  goldenReservedW,
                  barH,
                  1.75F,
                  ColorUtils.applyAlpha(ColorUtils.rgba(147, 108, 16, 255), abAlpha * alpha),
                  ColorUtils.applyAlpha(ColorUtils.rgba(236, 183, 39, 255), abAlpha * alpha),
                  true
               );
            }

            float hpZoneW = barW - goldenReservedW;
            float trailW = hpZoneW * hpTrailProgress;
            if (show && trailW > 1.0F) {
               RenderUtils.drawGradientRect(
                  matrices,
                  textX,
                  barY,
                  trailW,
                  barH,
                  1.75F,
                  ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.85F), alpha * 0.5F),
                  ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.55F), alpha * 0.5F),
                  true
               );
            }

            float fillW = hpZoneW * hpProgress;
            if (fillW > 1.0F) {
               int fillColorL = ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.5F), alpha);
               int fillColorR = ColorUtils.applyAlpha(ColorUtils.interpolateColor(barColor, 16777215, 0.18F), alpha);
               if (hurtFlash > 0.05F) {
                  fillColorL = ColorUtils.applyAlpha(
                     ColorUtils.interpolateColor(ColorUtils.darken(barColor, 0.5F), ColorUtils.rgba(235, 70, 70, 255), hurtFlash * 0.75F), alpha
                  );
                  fillColorR = ColorUtils.applyAlpha(ColorUtils.interpolateColor(barColor, ColorUtils.rgba(255, 90, 90, 255), hurtFlash * 0.75F), alpha);
               }

               RenderUtils.drawGradientRect(matrices, textX, barY, fillW, barH, 1.75F, fillColorL, fillColorR, true);
            }

            matrices.method_22909();
            this.draggable.setWidth(width);
            this.draggable.setHeight(height);
            super.onRender(eventRender);
         } else {
            this.draggable.setWidth(0.0F);
            this.draggable.setHeight(0.0F);
            this.abAlphaAnimation.setValue(0.0F);
         }
      }
   }
}
