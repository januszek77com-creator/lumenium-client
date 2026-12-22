package polar.ru.client.ui.clickgui;

import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_332;
import polar.ru.polar;
import polar.ru.api.storages.implement.ThemeStorage;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;

public class ClickGuiThemeSelector {
   public static final int COLS = 4;
   public static final float TILE_GAP = 8.0F;
   public static final float TILE_RADIUS = 6.0F;
   private boolean visible;

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public void toggle() {
      this.visible = !this.visible;
   }

   public float getTileSize() {
      return (ClickGuiLayout.getContentW() - 24.0F) / 4.0F;
   }

   public int getRows(int themeCount) {
      return (themeCount + 4 - 1) / 4;
   }

   public float getGridHeight(int themeCount) {
      return this.getRows(themeCount) * this.getTileSize() + (this.getRows(themeCount) - 1) * 8.0F;
   }

   public float getGridStartY(float y, int themeCount) {
      float freeSpace = ClickGuiLayout.getContentH() - this.getGridHeight(themeCount);
      return y + Math.max(0.0F, freeSpace / 2.0F);
   }

   public float getGridStartX(float x) {
      return x;
   }

   public void render(class_332 context, float x, float y, double mouseX, double mouseY, float alphaMul, int colorTheme) {
      if (this.visible && context != null) {
         List<ThemeStorage.Themes> themes = polar.INSTANCE.themeStorage.getThemeList();
         if (themes != null && !themes.isEmpty()) {
            float tile = this.getTileSize();
            float startX = this.getGridStartX(x);
            float startY = this.getGridStartY(y, themes.size());
            ThemeStorage.Themes selected = polar.INSTANCE.themeStorage.getThemes();
            Font font = this.issue(12);

            for (int i = 0; i < themes.size(); i++) {
               ThemeStorage.Themes theme = themes.get(i);
               int col = i % 4;
               int row = i / 4;
               float tileX = startX + col * (tile + 8.0F);
               float tileY = startY + row * (tile + 8.0F);
               boolean isSelected = theme == selected;
               boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, tileX, tileY, tile, tile);
               int displayColor = this.getThemeDisplayColor(theme);
               if (theme == ThemeStorage.Themes.Custom) {
                  RenderUtils.drawGradientRect(
                     context.method_51448(), tileX, tileY, tile, tile, 6.0F, ColorUtils.rgba(255, 95, 95, 255), ColorUtils.rgba(90, 150, 255, 255), true
                  );
               } else {
                  RenderUtils.drawRoundedRect(context.method_51448(), tileX, tileY, tile, tile, 6.0F, ColorUtils.applyAlpha(displayColor, alphaMul));
               }

               if (hovered && !isSelected) {
                  RenderUtils.drawRoundedRect(context.method_51448(), tileX, tileY, tile, tile, 6.0F, ColorUtils.rgba(255, 255, 255, (int)(22.0F * alphaMul)));
               }

               int outlineAlpha = (int)((isSelected ? 230.0F : 34.0F) * alphaMul);
               RenderUtils.drawRoundedRectOutline(
                  context.method_51448(),
                  tileX + 0.5F,
                  tileY + 0.5F,
                  tile - 1.0F,
                  tile - 1.0F,
                  6.0F,
                  1.0F,
                  ColorUtils.rgba(255, 255, 255, outlineAlpha),
                  ColorUtils.rgba(255, 255, 255, outlineAlpha),
                  ColorUtils.rgba(255, 255, 255, outlineAlpha),
                  ColorUtils.rgba(255, 255, 255, outlineAlpha)
               );
               String name = theme.getTheme().getName();
               float nameW = font.getWidth(name);
               float nameX = tileX + tile / 2.0F - nameW / 2.0F;
               float nameY = tileY + tile - 15.0F;
               int textColor = this.isLightColor(displayColor)
                  ? ColorUtils.rgba(15, 15, 18, (int)(235.0F * alphaMul))
                  : ColorUtils.rgba(255, 255, 255, (int)(240.0F * alphaMul));
               font.drawStringWithShadow(context.method_51448(), name, nameX, nameY, textColor);
            }
         }
      }
   }

   public boolean handleClick(class_1041 window, double mouseX, double mouseY, int button, float x, float y) {
      if (this.visible && window != null && button == 0) {
         List<ThemeStorage.Themes> themes = polar.INSTANCE.themeStorage.getThemeList();
         if (themes != null && !themes.isEmpty()) {
            float tile = this.getTileSize();
            float startX = this.getGridStartX(x);
            float startY = this.getGridStartY(y, themes.size());

            for (int i = 0; i < themes.size(); i++) {
               int col = i % 4;
               int row = i / 4;
               float tileX = startX + col * (tile + 8.0F);
               float tileY = startY + row * (tile + 8.0F);
               if (HoveringUtils.isHovered(mouseX, mouseY, tileX, tileY, tile, tile)) {
                  polar.INSTANCE.themeStorage.setThemes(themes.get(i));
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int getThemeDisplayColor(ThemeStorage.Themes theme) {
      int color = theme.getTheme().getColor(0);
      return ColorUtils.alpha(color) == 0 ? ColorUtils.rgba(220, 220, 220, 180) : color;
   }

   private boolean isLightColor(int color) {
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      return (r * 299 + g * 587 + b * 114) / 1000.0F > 140.0F;
   }

   private Font issue(int size) {
      return ClickGuiFonts.regular(size);
   }
}
