package polar.ru.client.ui.clickgui;

import java.util.List;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.input.KeyBoardUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public class ClickGuiSettingRenderer {
   private static final float OPTION_H = 11.0F;

   public void render(
      class_332 context,
      Module module,
      float cardX,
      float cardY,
      float cardW,
      float openProgress,
      int colorTheme,
      double mouseX,
      double mouseY,
      ClickGuiState state
   ) {
      List<Setting> settings = module.getSettings();
      if (settings != null && !settings.isEmpty() && !(openProgress <= 0.01F)) {
         float left = ClickGuiLayout.getSettingsLeft(cardX);
         float right = ClickGuiLayout.getSettingsRight(cardX, cardW);
         float span = right - left;
         float maxSettingHeight = ClickGuiLayout.calculateSettingsHeight(module, cardW);
         float settingsClipY = cardY + 34.0F;
         float settingsClipHeight = maxSettingHeight * openProgress;
         ScissorUtils.push();
         ScissorUtils.setFromComponentCoordinates(cardX + 2.0F, settingsClipY - 3.0F, cardW - 4.0F, settingsClipHeight);
         float settingYoffset = 34.0F;

         for (Setting setting : settings) {
            if (setting != null && setting.visible()) {
               float settingY = cardY + settingYoffset + 4.0F;
               int alpha = (int)(255.0F * openProgress);
               if (setting instanceof BooleanSetting booleanSetting) {
                  this.renderBooleanSetting(context, left, right, settingY, alpha, colorTheme, mouseX, mouseY, booleanSetting, state);
                  settingYoffset += 12.0F;
               } else if (setting instanceof TextSetting textSetting) {
                  this.renderTextSetting(context, left, right, settingY, alpha, colorTheme, mouseX, mouseY, textSetting, state);
                  settingYoffset += 22.0F;
               } else if (setting instanceof FloatSetting floatSetting) {
                  this.renderFloatSetting(context, left, right, span, settingY, alpha, colorTheme, mouseX, mouseY, floatSetting, state);
                  settingYoffset += 22.0F;
               } else if (setting instanceof ModeSetting modeSetting) {
                  this.renderModeSetting(context, left, span, settingY, alpha, colorTheme, mouseX, mouseY, modeSetting, state);
                  settingYoffset += ClickGuiLayout.calculateModeSettingHeight(modeSetting, span);
               } else if (setting instanceof ListSetting listSetting) {
                  this.renderListSetting(context, left, span, settingY, alpha, colorTheme, mouseX, mouseY, listSetting, state);
                  settingYoffset += ClickGuiLayout.calculateListSettingHeight(listSetting, span);
               } else if (setting instanceof BlockSelectSetting blockSelectSetting) {
                  this.renderBlockSelectSetting(context, left, right, settingY, alpha, colorTheme, mouseX, mouseY, blockSelectSetting, state);
                  settingYoffset += 12.0F;
               } else if (setting instanceof BindSetting bindSetting) {
                  this.renderBindSetting(context, left, right, settingY, alpha, colorTheme, mouseX, mouseY, bindSetting, state);
                  settingYoffset += 12.0F;
               }
            }
         }

         ScissorUtils.pop();
      }
   }

   private void renderBooleanSetting(
      class_332 context,
      float left,
      float right,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      BooleanSetting booleanSetting,
      ClickGuiState state
   ) {
      AnimationUtils backgroundAnimation = state.getBooleanBackgroundAnimation(booleanSetting);
      AnimationUtils circleAnimation = state.getBooleanCircleAnimation(booleanSetting);
      backgroundAnimation.update(booleanSetting.isState() ? 1.0F : 0.0F);
      circleAnimation.update(booleanSetting.isState() ? 1.0F : 0.0F);
      float backgroundProgress = backgroundAnimation.getValue();
      float circleProgress = circleAnimation.getValue();
      int offColor = ColorUtils.darken(colorTheme, 0.05F);
      int r = (int)((offColor >> 16 & 0xFF) + ((colorTheme >> 16 & 0xFF) - (offColor >> 16 & 0xFF)) * backgroundProgress);
      int g = (int)((offColor >> 8 & 0xFF) + ((colorTheme >> 8 & 0xFF) - (offColor >> 8 & 0xFF)) * backgroundProgress);
      int b = (int)((offColor & 0xFF) + ((colorTheme & 0xFF) - (offColor & 0xFF)) * backgroundProgress);
      int a = (int)((offColor >> 24 & 0xFF) + ((colorTheme >> 24 & 0xFF) - (offColor >> 24 & 0xFF)) * backgroundProgress);
      int interpolatedColor = a << 24 | r << 16 | g << 8 | b;
      String translatedName = this.translate(booleanSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(13),
         context.method_51448(),
         translatedName,
         left,
         settingY - 3.0F,
         right - 4.0F - left,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(booleanSetting)
      );
      RenderUtils.drawRoundedRect(
         context.method_51448(),
         right - 16.0F,
         settingY - 2.0F - 3.0F,
         16.0F,
         9.0F,
         3.0F,
         ColorUtils.rgba(interpolatedColor >> 16 & 0xFF, interpolatedColor >> 8 & 0xFF, interpolatedColor & 0xFF, alpha)
      );
      float circleX = right - 16.0F + 4.5F + circleProgress * 6.2F;
      RenderUtils.drawRoundCircle(context.method_51448(), circleX + 0.5F, settingY + 2.5F - 3.0F, 7.0F, ColorUtils.rgba(255, 255, 255, alpha));
   }

   private void renderFloatSetting(
      class_332 context,
      float left,
      float right,
      float span,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      FloatSetting floatSetting,
      ClickGuiState state
   ) {
      if (floatSetting.isActive()) {
         floatSetting.setValue(state.updateActiveSliderValue(floatSetting, mouseX, span));
      }

      AnimationUtils sliderAnimation = state.getSliderAnimation(floatSetting);
      sliderAnimation.update(state.getSliderPos(floatSetting));
      float animatedPos = sliderAnimation.getValue();
      String valueString = this.formatSliderValue(floatSetting);
      float valueX = right - this.issue(12).getWidth(valueString);
      float nameMaxWidth = valueX - 4.0F - left;
      String translatedName = this.translate(floatSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         translatedName,
         left,
         settingY - 3.0F + 1.0F,
         nameMaxWidth,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(floatSetting)
      );
      this.issue(12).drawString(context.method_51448(), valueString, valueX, settingY - 3.0F + 1.0F, ColorUtils.setAlphaColor(colorTheme, alpha));
      int sliderBackgroundColor = ColorUtils.setAlphaColor(ColorUtils.darken(colorTheme, 0.2F), alpha);
      RenderUtils.drawRoundedRect(context.method_51448(), left, settingY - 3.0F + 9.0F, span, 4.5F, 1.25F, sliderBackgroundColor);
      int sliderFillColor = ColorUtils.setAlphaColor(colorTheme, alpha);
      RenderUtils.drawRoundedRect(context.method_51448(), left, settingY - 3.0F + 9.0F, animatedPos * span, 4.5F, 1.25F, sliderFillColor);
      RenderUtils.drawRoundCircle(context.method_51448(), left + animatedPos * span, settingY - 3.0F + 11.25F, 6.0F, ColorUtils.setAlphaColor(-1, alpha));
   }

   private void renderTextSetting(
      class_332 context,
      float left,
      float right,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      TextSetting textSetting,
      ClickGuiState state
   ) {
      String value = textSetting.get();
      boolean editing = state.getEditingTextSetting() == textSetting;
      String preview = value != null && !value.isEmpty() ? value : "...";
      String boxText = editing ? preview + "_" : preview;
      float boxWidth = 60.0F;
      float boxX = right - boxWidth;
      String translatedName = this.translate(textSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(13),
         context.method_51448(),
         translatedName,
         left,
         settingY - 3.0F,
         boxX - 1.0F - left,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(textSetting)
      );
      int textColor = ColorUtils.setAlphaColor(-1, alpha);
      float boxY = settingY - 2.5F;
      RenderUtils.drawRoundedRect(context.method_51448(), boxX, boxY - 3.0F, boxWidth, 9.0F, 1.5F, ColorUtils.rgba(0, 0, 0, 150));
      ScissorUtils.push();
      ScissorUtils.setFromComponentCoordinates(boxX + 2.0F, boxY + 1.0F - 3.0F, boxWidth - 4.0F, 7.0);
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         boxText,
         boxX + 3.0F,
         settingY + 1.0F - 3.5F,
         boxWidth - 6.0F,
         textColor,
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(textSetting) + "_value"
      );
      ScissorUtils.pop();
   }

   private void renderModeSetting(
      class_332 context,
      float left,
      float span,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      ModeSetting modeSetting,
      ClickGuiState state
   ) {
      String translatedName = this.translate(modeSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         translatedName,
         left,
         settingY + 1.0F - 3.0F,
         span,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(modeSetting)
      );
      Font chipFont = this.issue(12);
      float chipX = left - 1.5F;
      float chipY = settingY + 10.0F - 0.5F;
      float availableWidth = span;
      float offsetX = 0.0F;
      float offsetY = 0.0F;

      for (String mode : modeSetting.getMods()) {
         String translatedMode = this.translate(mode);
         float chipWidth = chipFont.getWidth(translatedMode) + 8.0F;
         if (offsetX > 0.0F && offsetX + chipWidth > availableWidth) {
            offsetX = 0.0F;
            offsetY += 13.0F;
         }

         boolean selected = modeSetting.getCurrent().equals(mode);
         AnimationUtils animation = state.getModeAnimation(this.getModeKey(modeSetting, mode), selected);
         animation.update(selected ? 1.0F : 0.0F);
         float progress = animation.getValue();
         int textColor = ColorUtils.setAlphaColor(
            ColorUtils.interpolateColor(ColorUtils.rgba(140, 139, 145, 255), ColorUtils.rgba(255, 255, 255, 255), progress), alpha
         );
         float currentX = chipX + offsetX;
         float currentY = chipY + offsetY;
         RenderUtils.drawRoundedRect(context.method_51448(), currentX, currentY - 5.0F, chipWidth, 11.0F, 0.5F, ColorUtils.rgba(0, 0, 0, 150));
         chipFont.drawString(
            context.method_51448(),
            translatedMode,
            currentX + chipWidth / 2.0F - chipFont.getWidth(translatedMode) / 2.0F + 0.5F,
            currentY + 5.5F - chipFont.getHeight() / 2.0F + 1.0F + 4.0F - 5.0F,
            textColor
         );
         offsetX += chipWidth + 2.0F;
      }
   }

   private void renderListSetting(
      class_332 context,
      float left,
      float span,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      ListSetting listSetting,
      ClickGuiState state
   ) {
      int enabledCount = 0;

      for (BooleanSetting entry : listSetting.getSettings()) {
         if (entry.isState()) {
            enabledCount++;
         }
      }

      String counter = enabledCount + "/" + listSetting.getSettings().size();
      float counterX = left + span - this.issue(12).getWidth(counter);
      String translatedName = this.translate(listSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         translatedName,
         left,
         settingY + 1.0F - 3.0F,
         counterX - 4.0F - left,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(listSetting)
      );
      this.issue(12).draw(context.method_51448(), counter, counterX, settingY + 1.0F - 3.0F, this.getPrimarySettingColor(alpha));
      Font chipFont = this.issue(12);
      float chipX = left - 1.5F;
      float chipY = settingY + 10.0F - 0.5F;
      float availableWidth = span;
      float offsetX = 0.0F;
      float offsetY = 0.0F;

      for (BooleanSetting entryx : listSetting.getSettings()) {
         if (entryx.visible()) {
            String translatedEntry = this.translate(entryx.name());
            float chipWidth = chipFont.getWidth(translatedEntry) + 8.0F;
            if (offsetX > 0.0F && offsetX + chipWidth > availableWidth) {
               offsetX = 0.0F;
               offsetY += 13.0F;
            }

            boolean selected = entryx.isState();
            AnimationUtils animation = state.getListAnimation(this.getListKey(listSetting, entryx), selected);
            animation.update(selected ? 1.0F : 0.0F);
            float progress = animation.getValue();
            int textColor = ColorUtils.setAlphaColor(
               ColorUtils.interpolateColor(ColorUtils.rgba(140, 139, 145, 255), ColorUtils.rgba(255, 255, 255, 255), progress), alpha
            );
            float currentX = chipX + offsetX;
            float currentY = chipY + offsetY;
            RenderUtils.drawRoundedRect(context.method_51448(), currentX, currentY - 5.0F, chipWidth, 11.0F, 0.5F, ColorUtils.rgba(0, 0, 0, 200));
            chipFont.drawString(
               context.method_51448(),
               translatedEntry,
               currentX + chipWidth / 2.0F - chipFont.getWidth(translatedEntry) / 2.0F + 0.5F,
               currentY - 5.0F + 5.5F - chipFont.getHeight() / 2.0F + 1.0F + 4.0F,
               textColor
            );
            offsetX += chipWidth + 2.0F;
         }
      }
   }

   private void renderBlockSelectSetting(
      class_332 context,
      float left,
      float right,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      BlockSelectSetting blockSelectSetting,
      ClickGuiState state
   ) {
      String counter = blockSelectSetting.isEmpty() ? "All" : String.valueOf(blockSelectSetting.size());
      float btnX = right - 16.0F;
      float btnY = settingY - 2.0F - 3.0F;
      float counterX = btnX - 4.0F - this.issue(12).getWidth(counter);
      String translatedName = this.translate(blockSelectSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         translatedName,
         left,
         settingY + 1.0F - 3.0F,
         counterX - 4.0F - left,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(blockSelectSetting)
      );
      this.issue(12).draw(context.method_51448(), counter, counterX, settingY + 1.0F - 3.0F, ColorUtils.setAlphaColor(colorTheme, alpha));
      boolean hovered = mouseX >= btnX && mouseX <= btnX + 16.0F && mouseY >= btnY && mouseY <= btnY + 9.0F;
      int btnColor = ColorUtils.setAlphaColor(ColorUtils.interpolateColor(ColorUtils.darken(colorTheme, 0.2F), colorTheme, hovered ? 1.0F : 0.0F), alpha);
      RenderUtils.drawRoundedRect(context.method_51448(), btnX, btnY, 16.0F, 9.0F, 3.0F, btnColor);
      String label = "...";
      Font chipFont = this.issue(12);
      chipFont.drawString(
         context.method_51448(),
         label,
         btnX + 8.0F - chipFont.getWidth(label) / 2.0F,
         btnY + 4.5F - chipFont.getHeight() / 2.0F + 1.0F,
         ColorUtils.setAlphaColor(-1, alpha)
      );
   }

   private void renderBindSetting(
      class_332 context,
      float left,
      float right,
      float settingY,
      int alpha,
      int colorTheme,
      double mouseX,
      double mouseY,
      BindSetting bindSetting,
      ClickGuiState state
   ) {
      boolean binding = state.getBindingSetting() == bindSetting;
      AnimationUtils bindAnimation = state.getBindAnimation(this.getBindKey(bindSetting), binding);
      bindAnimation.update(binding ? 1.0F : 0.0F);
      float progress = bindAnimation.getValue();
      String bindString = binding ? "..." : state.toEnglish(KeyBoardUtils.getBindName(bindSetting.getKey()));
      float bindTextWidth = this.issue(12).getWidth(bindString);
      float bindWidth = bindTextWidth + 6.0F;
      float bindX = right - bindWidth;
      int bindBackgroundColor = ColorUtils.setAlphaColor(ColorUtils.interpolateColor(ColorUtils.darken(colorTheme, 0.15F), colorTheme, progress), alpha);
      int bindTextColor = ColorUtils.setAlphaColor(ColorUtils.interpolateColor(ColorUtils.rgb(140, 139, 145), -1, progress), alpha);
      RenderUtils.drawRoundedRect(context.method_51448(), bindX, settingY - 2.5F - 3.0F, bindWidth, 9.0F, 1.5F, ColorUtils.rgba(0, 0, 0, 150));
      this.issue(12).drawString(context.method_51448(), bindString, bindX + 3.0F, settingY + 1.0F - 3.0F, bindTextColor);
      String translatedName = this.translate(bindSetting.name());
      this.drawStringWithHoverScroll(
         this.issue(12),
         context.method_51448(),
         translatedName,
         left,
         settingY + 1.0F - 3.0F,
         bindX - 4.0F - left,
         this.getPrimarySettingColor(alpha),
         mouseX,
         mouseY,
         state,
         this.getSettingTextKey(bindSetting)
      );
   }

   private String translate(String key) {
      return polar.INSTANCE != null && polar.INSTANCE.localizationStorage != null ? polar.INSTANCE.localizationStorage.translate(key) : key;
   }

   private String getModeKey(ModeSetting setting, String mode) {
      return System.identityHashCode(setting) + "_mode_" + mode;
   }

   private String getListKey(ListSetting setting, BooleanSetting entry) {
      return setting.hashCode() + "_list_" + entry.name();
   }

   private String getBindKey(BindSetting setting) {
      return setting.hashCode() + "_bind";
   }

   private String formatSliderValue(FloatSetting setting) {
      float value = setting.get();
      float increment = setting.getIncrement();
      if (increment >= 1.0F) {
         return String.valueOf((int)value);
      } else {
         return increment >= 0.1F ? String.format("%.1f", value) : String.format("%.2f", value);
      }
   }

   private void drawStringWithHoverScroll(
      Font font,
      class_4587 matrix,
      String text,
      float x,
      float y,
      float maxWidth,
      int color,
      double mouseX,
      double mouseY,
      ClickGuiState state,
      String animationKey
   ) {
      if (text != null && !text.isEmpty() && !(maxWidth <= 0.0F)) {
         float totalWidth = font.getWidth(text);
         float overflow = totalWidth - maxWidth;
         if (overflow <= 6.0F) {
            font.draw(matrix, text, x, y, color);
         } else {
            boolean hovered = this.isTextHovered(x, y, maxWidth, font.getHeight(), mouseX, mouseY);
            float scrollPhase = state.advanceTextScrollPhase(animationKey, hovered);
            boolean scrollActive = state.isTextScrollActive(animationKey, hovered);
            AnimationUtils hoverAnimation = state.getTextHoverAnimation(animationKey, scrollActive);
            hoverAnimation.update(scrollActive ? 1.0F : 0.0F);
            float hoverProgress = hoverAnimation.getValue();
            float scrollOffset = this.getHoverScrollOffset(overflow, scrollPhase) * hoverProgress;
            ScissorUtils.push();
            ScissorUtils.setFromComponentCoordinates(x, y - 2.0F, maxWidth, font.getHeight() + 4.0F);
            font.draw(matrix, text, x - scrollOffset, y, color);
            ScissorUtils.pop();
         }
      }
   }

   private int getPrimarySettingColor(int alpha) {
      return ColorUtils.rgba(245, 245, 248, alpha);
   }

   private boolean isTextHovered(float x, float y, float width, float height, double mouseX, double mouseY) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y - 2.0F && mouseY <= y + height + 2.0F;
   }

   private float getHoverScrollOffset(float maxOffset, float phase) {
      if (maxOffset <= 0.0F) {
         return 0.0F;
      }

      float pingPong = phase < 0.5F ? phase * 2.0F : 2.0F - phase * 2.0F;
      float eased = pingPong * pingPong * (3.0F - 2.0F * pingPong);
      return maxOffset * eased;
   }

   private String getSettingTextKey(Setting setting) {
      return "setting_text_" + System.identityHashCode(setting);
   }

   private Font issue(int size) {
      return ClickGuiFonts.regular(size);
   }
}
