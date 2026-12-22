package polar.ru.client.ui.clickgui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1041;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.LocalizationExtra;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.ttf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.ui.LogoTexture;

public class ClickGuiRenderer implements QClient {
   private final ClickGuiState state;
   private final ClickGuiSettingRenderer settingRenderer;
   private final ClickGuiThemeSelector themeSelector;
   private final ClickGuiConfigPanel configPanel;
   private final ClickGuiAiPanel aiPanel;
   private final Map<Module, Float> switchAnim = new HashMap<>();
   private String lastWrapText;
   private float lastWrapMaxWidth = -1.0F;
   private Font lastWrapFont;
   private List<String> lastWrapLines;

   public ClickGuiRenderer(
      ClickGuiState state,
      ClickGuiSettingRenderer settingRenderer,
      ClickGuiThemeSelector themeSelector,
      ClickGuiConfigPanel configPanel,
      ClickGuiAiPanel aiPanel
   ) {
      this.state = state;
      this.settingRenderer = settingRenderer;
      this.themeSelector = themeSelector;
      this.configPanel = configPanel;
      this.aiPanel = aiPanel;
   }

   public void render(class_332 context, int mouseX, int mouseY, class_1041 window, float animationProgress) {
      if (window != null) {
         float alphaMul = class_3532.method_15363(animationProgress, 0.0F, 1.0F);
         int colorTheme = this.getThemeColor();
         float x = this.state.getX();
         float y = this.state.getY() + this.state.getRenderOffsetY();
         this.drawPanel(context, x, y, alphaMul);
         this.renderSidebar(context, mouseX, mouseY, x, y, colorTheme, alphaMul);
         if (this.themeSelector.isVisible()) {
            this.themeSelector.render(context, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y), mouseX, mouseY, alphaMul, colorTheme);
         } else if (this.configPanel.isVisible()) {
            this.configPanel.render(context, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y), mouseX, mouseY, alphaMul, colorTheme);
         } else if (this.aiPanel.isActive(this.state)) {
            this.aiPanel.render(context, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y), mouseX, mouseY, alphaMul, colorTheme);
         } else {
            Module hoveredModule = this.renderModuleGrid(context, mouseX, mouseY, x, y, colorTheme, alphaMul);
            this.renderDescription(context, window, hoveredModule, alphaMul, this.state.getRenderOffsetY());
         }

         if (this.state.menuOpen) {
            this.renderMenu(context, window, mouseX, mouseY, x, y, colorTheme, alphaMul);
         }
      }
   }

   private void drawPanel(class_332 context, float x, float y, float alphaMul) {
      float w = 560.0F;
      float h = 340.0F;
      float r = 12.0F;
      RenderUtils.drawRoundedRect(context.method_51448(), x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, r + 1.0F, this.alpha(ColorUtils.rgba(0, 0, 0, 70), alphaMul));
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, r, this.alpha(ColorUtils.rgba(20, 18, 25, 246), alphaMul));
      int edge = this.alpha(ColorUtils.rgba(255, 255, 255, 16), alphaMul);
      RenderUtils.drawRoundedRectOutline(context.method_51448(), x + 0.5F, y + 0.5F, w - 1.0F, h - 1.0F, r, 1.0F, edge, edge, edge, edge);
   }

   private void renderSidebar(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      this.renderBrand(context, x, y, colorTheme, alphaMul);
      this.renderSearch(context, mouseX, mouseY, x, y, colorTheme, alphaMul);
      this.renderCategoryRows(context, mouseX, mouseY, x, y, colorTheme, alphaMul);
      this.renderProfile(context, mouseX, mouseY, x, y, colorTheme, alphaMul);
      RenderUtils.drawRoundedRect(
         context.method_51448(), x + ClickGuiLayout.SIDEBAR_W, y + 1.0F, 1.0F, ClickGuiLayout.GUI_H - 2.0F, 0.0F, this.alpha(ColorUtils.rgba(255, 255, 255, 14), alphaMul)
      );
   }

   private void renderBrand(class_332 context, float x, float y, int colorTheme, float alphaMul) {
      float logoX = x + 12.0F;
      float logoY = y + 10.0F;
      float logoH = 26.0F;
      float logoW = logoH * 0.84782606F;
      if (LogoTexture.ensureLoaded()) {
         RenderUtils.drawImage(context.method_51448(), LogoTexture.TEXTURE_ID, logoX, logoY, logoW, logoH, this.alpha(-1, alphaMul));
      } else {
         this.iconsNew(22)
            .drawGradientStringHorizontal(context.method_51448(), "l", logoX, logoY + 3.0F, this.alpha(colorTheme, alphaMul), this.alpha(colorTheme, alphaMul));
      }

      float textX = logoX + logoW + 8.0F;
      float avail = x + 146.0F - 8.0F - textX;
      String brandA = "Lumenium";
      String brandB = " Client";
      int size = 14;
      Font font = this.issue(size);
      if (font.getWidth(brandA) + font.getWidth(brandB) > avail) {
         size = 12;
         font = this.issue(size);
      }

      float nameY = ClickGuiLayout.getCenteredTextY(logoY, 16.0F, size);
      font.draw(context.method_51448(), brandA, textX, nameY, this.alpha(-1, alphaMul));
      font.draw(context.method_51448(), brandB, textX + font.getWidth(brandA), nameY, this.alpha(-1, alphaMul));
      float versionY = ClickGuiLayout.getCenteredTextY(logoY + 14.0F, 12.0F, 10.0F);
      this.issue(10).draw(context.method_51448(), "1.21.4", textX, versionY, this.alpha(ColorUtils.rgba(255, 255, 255, 90), alphaMul));
   }

   private void renderSearch(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      float searchX = ClickGuiLayout.getSearchBoxX(x);
      float searchY = ClickGuiLayout.getSearchBoxY(y);
      float searchW = 126.0F;
      float searchH = 22.0F;
      float selectionPaddingLeft = 3.0F;
      float selectionPaddingRight = 1.5F;
      boolean focused = this.state.isSearchActive();
      RenderUtils.drawRoundedRect(
         context.method_51448(), searchX, searchY, searchW, searchH, 8.0F, this.alpha(ColorUtils.rgba(255, 255, 255, focused ? 22 : 14), alphaMul)
      );
      RenderUtils.drawRoundedRect(
         context.method_51448(),
         searchX + searchW - 14.0F,
         searchY + (searchH - 6.0F) / 2.0F,
         6.0F,
         6.0F,
         1.5F,
         this.alpha(ColorUtils.rgba(255, 255, 255, 95), alphaMul)
      );
      String query = this.state.getSearchText();
      String searchPlaceholder = polar.INSTANCE.localizationStorage.translate("Search...");
      String text = query.isEmpty() ? searchPlaceholder : query;
      int textColor = query.isEmpty() ? this.alpha(ColorUtils.rgba(255, 255, 255, 95), alphaMul) : this.alpha(ColorUtils.rgba(255, 255, 255, 230), alphaMul);
      float textX = ClickGuiLayout.getSearchTextX(x);
      float textY = ClickGuiLayout.getCenteredTextY(searchY, searchH, 13.0F);
      ScissorUtils.push();
      ScissorUtils.setFromComponentCoordinates(textX - selectionPaddingLeft, searchY, searchW - 12.0F - 16.0F + selectionPaddingLeft, searchH);
      if (!query.isEmpty() && this.state.hasSearchSelection()) {
         int selectionStart = this.state.getSearchSelectionStart();
         int selectionEnd = this.state.getSearchSelectionEnd();
         float selectedX = textX + this.issue(13).getWidth(query.substring(0, selectionStart)) - selectionPaddingLeft;
         float selectedW = this.issue(13).getWidth(query.substring(selectionStart, selectionEnd)) + selectionPaddingLeft + selectionPaddingRight;
         RenderUtils.drawRoundedRect(
            context.method_51448(), selectedX, searchY + 5.8F, selectedW, 10.5F, 1.5F, this.alpha(ColorUtils.rgba(42, 115, 255, 155), alphaMul)
         );
      }

      this.issue(13).draw(context.method_51448(), text, textX, textY, textColor);
      if (this.state.isSearchActive() && System.currentTimeMillis() / 500L % 2L == 0L) {
         float cursorX = textX + this.issue(13).getWidth(query.substring(0, Math.min(this.state.getSearchCursor(), query.length())));
         RenderUtils.drawRoundedRect(
            context.method_51448(), cursorX + 1.0F, searchY + 6.5F, 0.8F, 9.0F, 0.0F, this.alpha(ColorUtils.applyAlpha(colorTheme, 0.9F), alphaMul)
         );
      }

      ScissorUtils.pop();
   }

   private void renderCategoryRows(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      MCFontRenderer icons = this.clickGuiCategoryIcons(13);

      for (int i = 0; i < ClickGuiLayout.SIDEBAR_ORDER.size(); i++) {
         Module.ModuleCategory category = ClickGuiLayout.SIDEBAR_ORDER.get(i);
         float rowX = x + 8.0F;
         float rowY = ClickGuiLayout.getRowY(y, i);
         boolean selected = this.state.getSelectedCategory() == category;
         boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, rowX, rowY, 130.0, 21.0);
         this.drawRowBackground(context, rowX, rowY, selected, hovered, colorTheme, alphaMul);
         String categoryName = polar.INSTANCE.localizationStorage.translateCategory(category);
         MCFontRenderer rowIcons = category == Module.ModuleCategory.AI_ASSISTANT ? Fonts.getFont("icon1.ttf", 13.0F) : icons;
         this.drawRowContent(context, rowX, rowY, categoryName, category.getIcons(), rowIcons, selected, colorTheme, alphaMul);
      }
   }

   private void drawRowBackground(class_332 context, float rowX, float rowY, boolean selected, boolean hovered, int colorTheme, float alphaMul) {
      if (selected) {
         RenderUtils.drawRoundedRect(context.method_51448(), rowX, rowY, 130.0F, 21.0F, 9.0F, this.alpha(this.opaque(colorTheme), alphaMul));
      } else if (hovered) {
         RenderUtils.drawRoundedRect(context.method_51448(), rowX, rowY, 130.0F, 21.0F, 9.0F, this.alpha(ColorUtils.rgba(255, 255, 255, 14), alphaMul));
      }
   }

   private void drawRowContent(
      class_332 context, float rowX, float rowY, String label, String iconGlyph, MCFontRenderer iconFont, boolean selected, int colorTheme, float alphaMul
   ) {
      int onPill = this.contrastText(colorTheme);
      int iconColor = selected ? this.alpha(onPill, alphaMul) : this.alpha(ColorUtils.rgba(255, 255, 255, 130), alphaMul);
      if (iconFont != null) {
         float iconY = rowY + (21.0F - iconFont.getFontHeight()) / 2.0F;
         iconFont.drawString(iconGlyph, rowX + 12.0F, iconY, iconColor);
      }

      int labelColor = selected ? this.alpha(onPill, alphaMul) : this.alpha(ColorUtils.rgba(255, 255, 255, 140), alphaMul);
      this.issue(14).draw(context.method_51448(), label, rowX + 32.0F, rowY + 7.296F, labelColor);
   }

   private void renderBottomRows(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      float sepY = ClickGuiLayout.getSeparatorY(y);
      RenderUtils.drawRoundedRect(context.method_51448(), x + 12.0F, sepY, 122.0F, 1.0F, 0.5F, this.alpha(ColorUtils.rgba(255, 255, 255, 22), alphaMul));
      MCFontRenderer themesIcons = Fonts.getFont("icons.ttf", 13.0F);
      this.renderSidebarButton(
         context, mouseX, mouseY, x, ClickGuiLayout.getThemesRowY(y), "Themes", "T", themesIcons, this.themeSelector.isVisible(), colorTheme, alphaMul
      );
      this.renderSidebarButton(
         context,
         mouseX,
         mouseY,
         x,
         ClickGuiLayout.getConfigRowY(y),
         "Configs",
         "t",
         Fonts.getFont("icon1.ttf", 13.0F),
         this.configPanel.isVisible(),
         colorTheme,
         alphaMul
      );
   }

   private void renderSidebarButton(
      class_332 context,
      int mouseX,
      int mouseY,
      float x,
      float rowY,
      String labelKey,
      String iconGlyph,
      MCFontRenderer iconFont,
      boolean active,
      int colorTheme,
      float alphaMul
   ) {
      float rowX = x + 8.0F;
      boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, rowX, rowY, 130.0, 21.0);
      String label = polar.INSTANCE.localizationStorage.translate(labelKey);
      this.drawRowBackground(context, rowX, rowY, active, hovered, colorTheme, alphaMul);
      this.drawRowContent(context, rowX, rowY, label, iconGlyph, iconFont, active, colorTheme, alphaMul);
   }

   private void renderProfile(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      float profileX = x + ClickGuiLayout.PROFILE_X;
      float profileY = ClickGuiLayout.getProfileY(y);
      RenderUtils.drawRoundedRect(context.method_51448(), profileX, profileY - 6.0F, ClickGuiLayout.PROFILE_W, 1.0F, 0.5F, this.alpha(ColorUtils.rgba(255, 255, 255, 22), alphaMul));
      float head = ClickGuiLayout.PROFILE_HEAD;
      float headY = profileY + (ClickGuiLayout.PROFILE_H - head) / 2.0F;
      String username = mc.method_1548() != null ? mc.method_1548().method_1676() : "Player";
      if (mc.field_1724 != null) {
         RenderUtils.drawPlayerHead(context.method_51448(), mc.field_1724, profileX, headY, head, head / 2.0F, 0.0F);
      } else {
         RenderUtils.drawPlayerHead(context.method_51448(), username, profileX, headY, head, head / 2.0F, 1.0F, 0.0F);
      }

      float nameX = profileX + head + 7.0F;
      float maxName = ClickGuiLayout.PROFILE_W - head - 7.0F - 22.0F;
      String shown = username;
      while (shown.length() > 3 && this.issue(13).getWidth(shown) > maxName) {
         shown = shown.substring(0, shown.length() - 1);
      }

      this.issue(13).draw(context.method_51448(), shown, nameX, profileY + 6.0F, this.alpha(-1, alphaMul));
      String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
      this.issue(11).draw(context.method_51448(), time, nameX, profileY + 19.0F, this.alpha(ColorUtils.rgba(255, 255, 255, 120), alphaMul));
      float gearX = profileX + ClickGuiLayout.PROFILE_W - 11.0F;
      float gearY = profileY + ClickGuiLayout.PROFILE_H / 2.0F;
      boolean active = this.state.menuOpen || ClickGuiLayout.isGearHovered(mouseX, mouseY, x, y);
      RenderUtils.drawRoundCircle(context.method_51448(), gearX, gearY, 5.0F, this.alpha(this.opaque(colorTheme), active ? alphaMul : alphaMul * 0.8F));
      RenderUtils.drawRoundCircle(context.method_51448(), gearX, gearY, 2.5F, this.alpha(ColorUtils.rgba(20, 18, 25, 255), alphaMul));
   }

   private void renderMenu(class_332 context, class_1041 window, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      float menuX = x + ClickGuiLayout.PROFILE_X;
      float menuY = ClickGuiLayout.getMenuY(y, window.method_4502());
      RenderUtils.drawRoundedRect(
         context.method_51448(), menuX, menuY, ClickGuiLayout.MENU_W, ClickGuiLayout.MENU_H, 8.0F, this.alpha(ColorUtils.rgba(20, 18, 25, 252), alphaMul)
      );
      String[] labels = new String[]{
         polar.INSTANCE.localizationStorage.translate("Themes"), polar.INSTANCE.localizationStorage.translate("Configs"), "Language"
      };

      for (int i = 0; i < labels.length; i++) {
         float rowY = menuY + 4.0F + i * ClickGuiLayout.MENU_ROW_H;
         if (HoveringUtils.isHovered(mouseX, mouseY, menuX, rowY, ClickGuiLayout.MENU_W, ClickGuiLayout.MENU_ROW_H)) {
            RenderUtils.drawRoundedRect(
               context.method_51448(), menuX + 3.0F, rowY, ClickGuiLayout.MENU_W - 6.0F, ClickGuiLayout.MENU_ROW_H, 5.0F, this.alpha(ColorUtils.rgba(255, 255, 255, 18), alphaMul)
            );
         }

         this.issue(13)
            .draw(context.method_51448(), labels[i], menuX + 10.0F, ClickGuiLayout.getCenteredTextY(rowY, ClickGuiLayout.MENU_ROW_H, 13.0F), this.alpha(-1, alphaMul));
         this.issue(13)
            .draw(context.method_51448(), ">", menuX + ClickGuiLayout.MENU_W - 14.0F, ClickGuiLayout.getCenteredTextY(rowY, ClickGuiLayout.MENU_ROW_H, 13.0F), this.alpha(this.opaque(colorTheme), alphaMul));
      }
   }

   private Module renderModuleGrid(class_332 context, int mouseX, int mouseY, float x, float y, int colorTheme, float alphaMul) {
      float contentX = ClickGuiLayout.getContentX(x);
      float contentY = ClickGuiLayout.getContentY(y);
      float contentH = ClickGuiLayout.getContentH();
      float cardW = ClickGuiLayout.getCardW();
      boolean searching = !this.state.getSearchText().isBlank();
      List<Module> modules = searching ? this.state.getSearchResults() : this.state.getGridModules(this.state.getSelectedCategory());
      if (searching) {
         this.state.clampSearchScroll(contentH);
      } else {
         this.state.clampScroll(this.state.getSelectedCategory(), contentH);
      }

      String heading = searching
         ? polar.INSTANCE.localizationStorage.translate("Search...").replace("...", "")
         : polar.INSTANCE.localizationStorage.translateCategory(this.state.getSelectedCategory());
      this.issue(11)
         .draw(
            context.method_51448(),
            heading,
            contentX + 2.0F,
            ClickGuiLayout.getCenteredTextY(y + 6.0F, 18.0F, 11.0F),
            this.alpha(ColorUtils.rgba(255, 255, 255, 120), alphaMul)
         );
      float scroll = searching ? this.state.getSearchScroll() : this.state.getScroll(this.state.getSelectedCategory());
      float[] columnY = new float[]{contentY + scroll, contentY + scroll};
      Module hoveredModule = null;
      ScissorUtils.push();
      ScissorUtils.setFromComponentCoordinates(contentX, contentY, ClickGuiLayout.getContentW() + 2.0F, contentH + 1.0F);

      for (int i = 0; i < modules.size(); i++) {
         Module module = modules.get(i);
         int col = i % 2;
         float cardX = ClickGuiLayout.getColX(contentX, col);
         float cardY = columnY[col];
         float openProgress = this.state.getOpenProgress(module);
         float cardHeight = ClickGuiLayout.getModuleHeight(module, openProgress, cardW);
         if (cardY + cardHeight >= contentY && cardY <= contentY + contentH) {
            Module hovered = this.renderModuleCard(context, mouseX, mouseY, cardX, cardY, cardW, cardHeight, module, openProgress, colorTheme, alphaMul);
            if (hovered != null) {
               hoveredModule = hovered;
            }
         }

         columnY[col] = cardY + cardHeight + 8.0F;
      }

      ScissorUtils.pop();
      this.renderScrollbar(context, x, contentY, contentH, this.state.getTotalGridHeight(modules), scroll, alphaMul);
      return hoveredModule;
   }

   private void renderScrollbar(class_332 context, float x, float contentY, float contentH, float totalHeight, float scroll, float alphaMul) {
      if (totalHeight > contentH + 1.0F) {
         float barX = x + 560.0F - 12.0F;
         float thumbH = Math.max(24.0F, contentH * contentH / totalHeight);
         float range = totalHeight - contentH;
         float progress = class_3532.method_15363(-scroll / range, 0.0F, 1.0F);
         float thumbY = contentY + progress * (contentH - thumbH);
         RenderUtils.drawRoundedRect(context.method_51448(), barX, thumbY, 3.0F, thumbH, 1.5F, this.alpha(ColorUtils.rgba(255, 255, 255, 60), alphaMul));
      }
   }

   private Module renderModuleCard(
      class_332 context,
      int mouseX,
      int mouseY,
      float cardX,
      float cardY,
      float cardW,
      float cardHeight,
      Module module,
      float openProgress,
      int colorTheme,
      float alphaMul
   ) {
      List settings = module.getSettings();
      boolean enabled = module.isEnable();
      boolean headerHovered = HoveringUtils.isHovered(mouseX, mouseY, cardX, cardY, cardW, 30.0);
      float radius = 8.0F;
      RenderUtils.drawRoundedRect(
         context.method_51448(),
         cardX,
         cardY,
         cardW,
         cardHeight,
         radius,
         this.alpha(headerHovered ? ColorUtils.rgba(38, 36, 46, 255) : ColorUtils.rgba(31, 29, 38, 255), alphaMul)
      );
      if (enabled) {
         RenderUtils.drawRoundedRect(context.method_51448(), cardX, cardY, cardW, cardHeight, radius, this.alpha(ColorUtils.rgba(255, 255, 255, 10), alphaMul));
      }

      String moduleName = ClickGuiNames.isRenamed(module) ? ClickGuiNames.displayName(module) : polar.INSTANCE.localizationStorage.translate(module.getName());
      String bindText = "";
      if (this.state.getBindingModule() == module) {
         bindText = " [...]";
      }

      int nameColor = enabled ? this.alpha(-1, alphaMul) : this.alpha(ColorUtils.rgba(255, 255, 255, 215), alphaMul);
      int bindColor = this.alpha(ColorUtils.rgba(255, 255, 255, 120), alphaMul);
      float nameX = cardX + 12.0F;
      Font nameFont = this.issue(14);
      float nameY = ClickGuiLayout.getCenteredTextY(cardY, 30.0F, 14.0F);
      nameFont.draw(context.method_51448(), moduleName, nameX, nameY, nameColor);
      if (!bindText.isEmpty()) {
         float nameWidth = nameFont.getWidth(moduleName);
         Font bindFont = this.issue(11);
         float bindY = ClickGuiLayout.getCenteredTextY(cardY, 30.0F, 11.0F);
         bindFont.draw(context.method_51448(), bindText, nameX + nameWidth, bindY, bindColor);
      }

      this.renderFavoriteStar(context, mouseX, mouseY, cardX, cardY, cardW, module, colorTheme, alphaMul);
      this.renderSwitch(context, cardX, cardY, cardW, module, enabled, colorTheme, alphaMul);
      if (settings != null && !settings.isEmpty()) {
         this.settingRenderer.render(context, module, cardX, cardY, cardW, openProgress, colorTheme, mouseX, mouseY, this.state);
      }

      return headerHovered ? module : null;
   }

   private void renderFavoriteStar(
      class_332 context, int mouseX, int mouseY, float cardX, float cardY, float cardW, Module module, int colorTheme, float alphaMul
   ) {
      float starX = ClickGuiLayout.getStarX(cardX, cardW);
      float starY = ClickGuiLayout.getStarY(cardY);
      float dx = mouseX - starX;
      float dy = mouseY - starY;
      boolean hovered = dx * dx + dy * dy <= 64.0F;
      if (this.state.isFavorite(module)) {
         ClickGuiShapes.drawStarFilled(context.method_51448(), starX, starY, 5.4F, this.alpha(this.opaque(colorTheme), alphaMul));
      } else {
         int color = this.alpha(hovered ? ColorUtils.rgba(235, 235, 245, 255) : ColorUtils.rgba(170, 168, 182, 255), alphaMul);
         ClickGuiShapes.drawStarOutline(context.method_51448(), starX, starY, 5.4F, 1.1F, color);
      }
   }

   private void renderSwitch(class_332 context, float cardX, float cardY, float cardW, Module module, boolean enabled, int colorTheme, float alphaMul) {
      float sx = ClickGuiLayout.getSwitchX(cardX, cardW);
      float sy = ClickGuiLayout.getSwitchY(cardY);
      float p = this.switchProgress(module, enabled);
      int track = this.mixColor(ColorUtils.rgba(66, 64, 78, 255), this.opaque(colorTheme), p);
      RenderUtils.drawRoundedRect(context.method_51448(), sx, sy, 24.0F, 12.0F, 6.0F, this.alpha(track, alphaMul));
      float knobR = 4.0F;
      float knobX = sx + 6.0F + p * 12.0F;
      int knob = this.mixColor(ColorUtils.rgba(205, 203, 214, 255), ColorUtils.rgba(255, 255, 255, 255), p);
      RenderUtils.drawRoundCircle(context.method_51448(), knobX, sy + 6.0F, knobR, this.alpha(knob, alphaMul));
   }

   private float switchProgress(Module module, boolean enabled) {
      float target = enabled ? 1.0F : 0.0F;
      float current = this.switchAnim.getOrDefault(module, target);
      current += (target - current) * 0.25F;
      if (Math.abs(target - current) < 0.01F) {
         current = target;
      }

      this.switchAnim.put(module, current);
      return current;
   }

   private int opaque(int color) {
      return color | 0xFF000000;
   }

   private int mixColor(int a, int b, float t) {
      float k = class_3532.method_15363(t, 0.0F, 1.0F);
      int r = (int)((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * k);
      int g = (int)((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * k);
      int bl = (int)((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
      return ColorUtils.rgba(r, g, bl, 255);
   }

   private int contrastText(int color) {
      float lum = ((color >> 16 & 0xFF) * 0.299F + (color >> 8 & 0xFF) * 0.587F + (color & 0xFF) * 0.114F) / 255.0F;
      return lum > 0.68F ? ColorUtils.rgba(22, 20, 28, 255) : -1;
   }

   private void renderDescription(class_332 context, class_1041 window, Module hoveredModule, float alphaMul, float offsetY) {
      if (hoveredModule != null) {
         String description = hoveredModule.getDisplayDescription();
         if (description != null && !description.isBlank()) {
            Font descriptionFont = this.descriptionFont();
            if (descriptionFont != null) {
               float maxWidth = window.method_4486() - 40.0F;
               List<String> lines = this.wrapDescription(descriptionFont, description, maxWidth);
               if (!lines.isEmpty()) {
                  MCFontRenderer descIconFont = Fonts.getFont("desc.ttf", 14.0F);
                  float lineHeight = descriptionFont.getHeight() - 2.0F;
                  float textWidth = 0.0F;

                  for (String line : lines) {
                     textWidth = Math.max(textWidth, descriptionFont.getWidth(line));
                  }

                  float iconSize = 14.0F;
                  float iconAreaWidth = descIconFont != null ? descIconFont.getStringWidth("A") + 12.0F : 18.0F;
                  float boxWidth = textWidth + iconAreaWidth;
                  float boxHeight = Math.max(lines.size() * lineHeight + 4.0F, 12.0F);
                  float centerX = window.method_4486() * 0.5F;
                  float startY = 100.0F + offsetY - boxHeight - 0.0F;
                  float boxX = centerX - boxWidth * 0.5F;
                  float boxY = startY - 1.0F;
                  this.drawBlurPanel(context, boxX, boxY, boxWidth, boxHeight, 4.0F);
                  float iconX = boxX + 7.0F;
                  float iconY = boxY + (boxHeight - iconSize) * 1.1F + 3.5F;
                  if (descIconFont != null) {
                     int iconColor = ColorUtils.applyAlpha(-1, alphaMul);
                     int iconShadow = ColorUtils.rgba(0, 0, 0, (int)(120.0F * alphaMul));
                     descIconFont.drawString("A", iconX + 0.7F, iconY + 0.7F, iconShadow);
                     descIconFont.drawString("A", iconX, iconY, iconColor);
                  }

                  float textStartX = boxX + iconAreaWidth;

                  for (int i = 0; i < lines.size(); i++) {
                     descriptionFont.drawString(
                        context.method_51448(), lines.get(i), textStartX, startY + 5.5F + i * lineHeight, ColorUtils.applyAlpha(-1, alphaMul)
                     );
                  }
               }
            }
         }
      }
   }

   private List<String> wrapDescription(Font font, String text, float maxWidth) {
      if (text != null && text == this.lastWrapText && maxWidth == this.lastWrapMaxWidth && this.lastWrapLines != null && font == this.lastWrapFont) {
         return this.lastWrapLines;
      }

      List<String> lines = new ArrayList<>();
      String[] words = text.trim().split("\\s+");
      if (words.length == 0) {
         return lines;
      }

      StringBuilder currentLine = new StringBuilder();

      for (String word : words) {
         String candidate = currentLine.isEmpty() ? word : currentLine + " " + word;
         if (!(font.getWidth(candidate) <= maxWidth) && !currentLine.isEmpty()) {
            lines.add(currentLine.toString());
            currentLine.setLength(0);
            currentLine.append(word);
         } else {
            currentLine.setLength(0);
            currentLine.append(candidate);
         }
      }

      if (!currentLine.isEmpty()) {
         lines.add(currentLine.toString());
      }

      this.lastWrapText = text;
      this.lastWrapMaxWidth = maxWidth;
      this.lastWrapFont = font;
      this.lastWrapLines = lines;
      return lines;
   }

   private int getThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private void drawBlurPanel(class_332 context, float x, float y, float width, float height, float radius) {
      RenderUtils.drawGuiPanel(context.method_51448(), x, y, width, height, radius);
   }

   private Font issue(int size) {
      return ClickGuiFonts.regular(size);
   }

   private Font descriptionFont() {
      Font font = ClickGuiFonts.regular(16);
      return font != null ? font : ClickGuiFonts.regular(16);
   }

   private Font iconsNew(int size) {
      return FontBridge.msdf("icon1", size);
   }

   private MCFontRenderer clickGuiCategoryIcons(int size) {
      return Fonts.getFont("clickgui.ttf", size);
   }

   private int alpha(int color, float alphaMul) {
      return ColorUtils.applyAlpha(color, alphaMul);
   }
}
