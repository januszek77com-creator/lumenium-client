package polar.ru.client.ui.clickgui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.class_1041;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public final class ClickGuiLayout {
   public static final float GUI_W = 560.0F;
   public static final float GUI_H = 340.0F;
   public static final float SIDEBAR_W = 146.0F;
   public static final float PADDING = 10.0F;
   public static final float GUI_RADIUS = 12.0F;
   public static final float CARD_GAP = 8.0F;
   public static final int COLUMNS = 2;
   public static final float CARD_H = 30.0F;
   public static final float CARD_RADIUS = 8.0F;
   public static final float CARD_TOGGLE_R = 6.5F;
   public static final float CARD_TOGGLE_INSET = 20.0F;
   public static final float CARD_NAME_X = 12.0F;
   public static final float CARD_SETTINGS_TOP = 34.0F;
   public static final float CARD_INNER_PAD = 12.0F;
   public static final float SWITCH_W = 24.0F;
   public static final float SWITCH_H = 12.0F;
   public static final float SWITCH_RIGHT_PAD = 12.0F;
   public static final float STAR_R = 5.4F;
   public static final float LOGO_X = 12.0F;
   public static final float LOGO_Y = 10.0F;
   public static final float LOGO_H = 26.0F;
   public static final float HEADING_Y = 11.0F;
   public static final float CONTENT_TOP = 30.0F;
   public static final float SCROLLBAR_RIGHT = 12.0F;
   public static final float SEARCH_X = 10.0F;
   public static final float SEARCH_Y = 46.0F;
   public static final float SEARCH_W = 126.0F;
   public static final float SEARCH_H = 22.0F;
   public static final float SEARCH_TEXT_X = 12.0F;
   public static final float SEARCH_RADIUS = 8.0F;
   public static final float CATEGORIES_Y = 76.0F;
   public static final float ROW_H = 21.0F;
   public static final float ROW_STRIDE = 23.0F;
   public static final float ROW_X = 8.0F;
   public static final float ROW_W = 130.0F;
   public static final float ROW_RADIUS = 9.0F;
   public static final float ROW_ICON_X = 12.0F;
   public static final float ROW_LABEL_X = 32.0F;
   public static final float SEPARATOR_INSET = 12.0F;
   public static final float PROFILE_H = 34.0F;
   public static final float PROFILE_HEAD = 22.0F;
   public static final float PROFILE_X = 10.0F;
   public static final float PROFILE_W = 126.0F;
   public static final int SEARCH_MAX_CHARS = 24;
   public static final float SETTINGS_TEXT_BOX_W = 60.0F;
   public static final float SETTINGS_TOGGLE_W = 16.0F;
   public static final float SETTINGS_TOGGLE_H = 9.0F;
   public static final float SETTINGS_RIGHT_PAD = 4.0F;
   public static final List<Module.ModuleCategory> SIDEBAR_ORDER = Arrays.asList(
      Module.ModuleCategory.COMBAT,
      Module.ModuleCategory.MOVEMENT,
      Module.ModuleCategory.PLAYER,
      Module.ModuleCategory.RENDER,
      Module.ModuleCategory.MISC,
      Module.ModuleCategory.HUD,
      Module.ModuleCategory.AI_ASSISTANT
   );
   public static final float MENU_W = 126.0F;
   public static final float MENU_ROW_H = 18.0F;
   public static final float MENU_H = 3.0F * MENU_ROW_H + 8.0F;

   // Menu z kolkiem: pod oknem jak na nagraniu, a gdy brak miejsca - nad paskiem profilu
   public static float getMenuY(float y, int screenH) {
      return y + GUI_H + 4.0F + MENU_H <= screenH ? y + GUI_H + 4.0F : getProfileY(y) - MENU_H - 4.0F;
   }

   public static boolean isGearHovered(double mouseX, double mouseY, float x, float y) {
      float left = x + PROFILE_X + PROFILE_W - 22.0F;
      float top = getProfileY(y) + 6.0F;
      return mouseX >= left && mouseX <= left + 22.0F && mouseY >= top && mouseY <= top + 22.0F;
   }

   private ClickGuiLayout() {
   }

   public static float getCenteredTextY(float boxTop, float boxHeight, float fontSize) {
      float glyphCenterOffset = -2.0F + 0.30029297F * fontSize;
      return boxTop + boxHeight / 2.0F - glyphCenterOffset;
   }

   public static float getGuiX(class_1041 window) {
      return window.method_4486() / 2.0F - 280.0F;
   }

   public static float getGuiY(class_1041 window) {
      return window.method_4502() / 2.0F - 170.0F;
   }

   public static float getContentX(float x) {
      return x + 146.0F + 14.0F;
   }

   public static float getContentY(float y) {
      return y + 30.0F;
   }

   public static float getContentW() {
      return 376.0F;
   }

   public static float getContentH() {
      return 298.0F;
   }

   public static float getCardW() {
      return (getContentW() - 8.0F) / 2.0F;
   }

   public static float getColX(float contentX, int col) {
      return contentX + col * (getCardW() + 8.0F);
   }

   public static float getSwitchX(float cardX, float cardW) {
      return cardX + cardW - 12.0F - 24.0F;
   }

   public static float getSwitchY(float cardY) {
      return cardY + 9.0F;
   }

   public static float getStarX(float cardX, float cardW) {
      return getSwitchX(cardX, cardW) - 16.0F;
   }

   public static float getStarY(float cardY) {
      return cardY + 15.0F;
   }

   public static float getSearchBoxX(float x) {
      return x + 10.0F;
   }

   public static float getSearchBoxY(float y) {
      return y + 46.0F;
   }

   public static float getSearchTextX(float x) {
      return getSearchBoxX(x) + 12.0F;
   }

   public static float getCategoriesY(float y) {
      return y + 76.0F;
   }

   public static int getCategoryIndex(Module.ModuleCategory category) {
      int index = SIDEBAR_ORDER.indexOf(category);
      return index >= 0 ? index : 0;
   }

   public static float getRowY(float y, int index) {
      return getCategoriesY(y) + index * 23.0F;
   }

   public static float getSeparatorY(float y) {
      return getCategoriesY(y) + SIDEBAR_ORDER.size() * 23.0F + 3.0F;
   }

   public static float getThemesRowY(float y) {
      return getSeparatorY(y) + 6.0F;
   }

   public static float getConfigRowY(float y) {
      return getThemesRowY(y) + 23.0F;
   }

   public static float getProfileY(float y) {
      return y + 340.0F - 34.0F - 6.0F;
   }

   public static float getSettingsSpan(float cardW) {
      return cardW - 24.0F;
   }

   public static float getSettingsLeft(float cardX) {
      return cardX + 12.0F;
   }

   public static float getSettingsRight(float cardX, float cardW) {
      return cardX + cardW - 12.0F;
   }

   public static boolean hasVisibleSettings(List<Setting> settings) {
      for (Setting setting : settings) {
         if (setting != null && setting.visible()) {
            return true;
         }
      }

      return false;
   }

   public static float calculateModeSettingHeight(ModeSetting modeSetting, float span) {
      return calculateWrappedChipHeight(modeSetting.getMods(), span) + 12.0F;
   }

   public static float calculateListSettingHeight(ListSetting listSetting, float span) {
      List labels = new ArrayList();

      for (BooleanSetting entry : listSetting.getSettings()) {
         if (entry.visible()) {
            labels.add(entry.name());
         }
      }

      return calculateWrappedChipHeight(labels, span) + 12.0F;
   }

   public static float getTagHeight() {
      Font font = ClickGuiFonts.regular(12);
      return (font != null ? font.getHeight() : 6.0F) + 6.0F;
   }

   public static float getTagChipHeight() {
      return getTagHeight() - 7.0F;
   }

   public static float calculateTagWidth(String text) {
      Font font = ClickGuiFonts.regular(12);
      float textWidth = font != null ? font.getWidth(text) : (text != null ? text.length() * 6.0F : 0.0F);
      return textWidth + 5.0F;
   }

   public static float calculateTagChipWidth(String text) {
      return Math.max(24.0F, calculateTagWidth(text) + 2.0F);
   }

   private static float calculateWrappedChipHeight(List<String> entries, float availableWidth) {
      if (entries != null && !entries.isEmpty()) {
         Font font = ClickGuiFonts.regular(12);
         float chipHeight = getTagChipHeight();
         float offsetX = 0.0F;
         float totalHeight = chipHeight;

         for (String entry : entries) {
            float chipWidth = (font != null ? font.getWidth(entry) : entry.length() * 6.0F) + 8.0F;
            if (offsetX > 0.0F && offsetX + chipWidth > availableWidth) {
               offsetX = 0.0F;
               totalHeight += 13.0F;
            }

            offsetX += chipWidth + 2.0F;
         }

         return totalHeight;
      } else {
         return getTagChipHeight();
      }
   }

   public static float calculateSettingsHeight(Module module, float cardW) {
      float span = getSettingsSpan(cardW);
      float height = 0.0F;
      List<Setting> settings = module.getSettings();
      if (settings != null && !settings.isEmpty()) {
         boolean hasVisibleSetting = false;

         for (Setting setting : settings) {
            if (setting != null && setting.visible()) {
               hasVisibleSetting = true;
               if (setting instanceof BooleanSetting || setting instanceof BindSetting || setting instanceof BlockSelectSetting) {
                  height += 12.0F;
               } else if (setting instanceof TextSetting) {
                  height += 22.0F;
               } else if (setting instanceof FloatSetting) {
                  height += 22.0F;
               } else if (setting instanceof ModeSetting modeSetting) {
                  height += calculateModeSettingHeight(modeSetting, span);
               } else if (setting instanceof ListSetting listSetting) {
                  height += calculateListSettingHeight(listSetting, span);
               }
            }
         }

         if (hasVisibleSetting) {
            height += 3.0F;
         }

         return height;
      } else {
         return 0.0F;
      }
   }

   public static float getModuleHeight(Module module, float openProgress, float cardW) {
      return 30.0F + (calculateSettingsHeight(module, cardW) + 4.0F) * openProgress;
   }

   public static float getCardHeaderHitW(float cardW) {
      return cardW - 20.0F - 6.0F;
   }
}
