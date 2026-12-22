package polar.ru.client.ui.clickgui;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_332;
import polar.ru.polar;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.scissor.ScissorUtils;

public class ClickGuiConfigPanel {
   public static final float TITLE_H = 24.0F;
   public static final float ITEM_H = 38.0F;
   public static final float OVERLAY_W = 230.0F;
   public static final float OVERLAY_H = 66.0F;
   public static final int NAME_MAX_CHARS = 24;
   private static final float TAB_X = 62.0F;
   private static final float TAB_Y = 3.0F;
   private static final float TAB_H = 18.0F;
   private static final float TAB_YOUR_W = 84.0F;
   private static final float TAB_GAP = 6.0F;
   private ClickGuiConfigPanel.Tab tab = ClickGuiConfigPanel.Tab.YOUR;
   private boolean visible;
   private float scrollTarget;
   private float scroll;
   private boolean naming;
   private String namingBuffer = "";

   public boolean isVisible() {
      return this.visible;
   }

   public boolean isNaming() {
      return this.naming;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
      if (!visible) {
         this.scrollTarget = 0.0F;
         this.scroll = 0.0F;
         this.naming = false;
         this.namingBuffer = "";
      }
   }

   public void toggle() {
      this.setVisible(!this.visible);
   }

   public void render(class_332 context, float x, float y, double mouseX, double mouseY, float alphaMul, int colorTheme) {
      if (this.visible && context != null) {
         float contentW = ClickGuiLayout.getContentW();
         float contentH = ClickGuiLayout.getContentH();
         Font titleFont = this.issue(15);
         titleFont.draw(context.method_51448(), "Configs", x + 2.0F, ClickGuiLayout.getCenteredTextY(y, 24.0F, 15.0F), ColorUtils.applyAlpha(-1, alphaMul));
         this.renderTabs(context, x, y, mouseX, mouseY, alphaMul, colorTheme);
         List<String> configs = this.getConfigNames();
         int itemCount = this.getItemCount();
         float cardW = ClickGuiLayout.getCardW();
         float totalHeight = this.getTotalHeight(itemCount, cardW);
         float maxScroll = Math.min(0.0F, contentH - 24.0F - totalHeight);
         this.scrollTarget = this.MathHelper_clamp(this.scrollTarget, maxScroll, 0.0F);
         this.scroll = this.scroll + (this.scrollTarget - this.scroll) * 0.35F;
         float gridY = y + 24.0F;
         ScissorUtils.push();
         ScissorUtils.setFromComponentCoordinates(x, gridY, contentW + 2.0F, contentH - 24.0F + 1.0F);
         float[] columnY = new float[]{gridY + this.scroll, gridY + this.scroll};

         for (int i = 0; i < itemCount; i++) {
            int col = i % 2;
            float cardX = ClickGuiLayout.getColX(x, col);
            float cardY = columnY[col];
            float cardH = 30.0F;
            if (cardY + cardH >= gridY && cardY <= gridY + contentH) {
               if (i == 0) {
                  this.renderActionButton(context, cardX, cardY, cardW, cardH, "Add Config", mouseX, mouseY, alphaMul, colorTheme);
               } else if (i == 1) {
                  this.renderActionButton(context, cardX, cardY, cardW, cardH, "Save", mouseX, mouseY, alphaMul, colorTheme);
               } else {
                  String name = configs.get(i - 2);
                  this.renderConfigCard(context, cardX, cardY, cardW, cardH, name, mouseX, mouseY, alphaMul, colorTheme);
               }
            }

            columnY[col] = cardY + cardH + 8.0F;
         }

         ScissorUtils.pop();
         if (this.naming) {
            this.renderNamingOverlay(context, x, y, contentW, contentH, mouseX, mouseY, alphaMul, colorTheme);
         }
      }
   }

   private void renderTabs(class_332 context, float x, float y, double mouseX, double mouseY, float alphaMul, int colorTheme) {
      this.renderTab(context, x + 62.0F, y + 3.0F, 84.0F, "Your Configs", this.tab == ClickGuiConfigPanel.Tab.YOUR, mouseX, mouseY, alphaMul, colorTheme);
   }

   private void renderTab(
      class_332 context, float x, float y, float w, String label, boolean active, double mouseX, double mouseY, float alphaMul, int colorTheme
   ) {
      boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, x, y, w, 18.0);
      if (active) {
         RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, 18.0F, 6.0F, ColorUtils.applyAlpha(colorTheme, 0.22F * alphaMul));
         int outline = ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 0.7F), alphaMul);
         RenderUtils.drawRoundedRectOutline(context.method_51448(), x + 0.5F, y + 0.5F, w - 1.0F, 17.0F, 6.0F, 1.0F, outline, outline, outline, outline);
      } else {
         RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, 18.0F, 6.0F, ColorUtils.rgba(255, 255, 255, (int)((hovered ? 22.0F : 10.0F) * alphaMul)));
      }

      Font font = this.issue(13);
      int textColor = active ? -1 : ColorUtils.rgba(255, 255, 255, 170);
      font.draw(
         context.method_51448(),
         label,
         x + w / 2.0F - font.getWidth(label) / 2.0F,
         ClickGuiLayout.getCenteredTextY(y, 18.0F, 13.0F),
         ColorUtils.applyAlpha(textColor, alphaMul)
      );
   }

   private void renderActionButton(
      class_332 context, float x, float y, float w, float h, String label, double mouseX, double mouseY, float alphaMul, int colorTheme
   ) {
      boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, x, y, w, h);
      this.drawBlurPanel(context, x, y, w, h, 7.0F);
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, 7.0F, ColorUtils.applyAlpha(colorTheme, 0.11F * alphaMul));
      int actionOutline = ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 0.55F), alphaMul);
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(), x + 0.5F, y + 0.5F, w - 1.0F, h - 1.0F, 7.0F, 1.0F, actionOutline, actionOutline, actionOutline, actionOutline
      );
      if (hovered) {
         RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, 7.0F, ColorUtils.rgba(255, 255, 255, (int)(18.0F * alphaMul)));
      }

      Font font = this.issue(14);
      float textY = ClickGuiLayout.getCenteredTextY(y, h, 14.0F);
      font.draw(context.method_51448(), label, x + 12.0F, textY, ColorUtils.applyAlpha(-1, alphaMul));
   }

   private void renderConfigCard(
      class_332 context, float x, float y, float w, float h, String name, double mouseX, double mouseY, float alphaMul, int colorTheme
   ) {
      boolean current = polar.INSTANCE.configStorage != null && name.equals(polar.INSTANCE.configStorage.currentConfig);
      boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, x, y, w, h);
      this.drawBlurPanel(context, x, y, w, h, 7.0F);
      int outlineAlpha = current ? 205 : 26;
      int outlineColor = current ? ColorUtils.applyAlpha(colorTheme, 205.0F) : ColorUtils.rgba(255, 255, 255, 26);
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(), x + 0.5F, y + 0.5F, w - 1.0F, h - 1.0F, 7.0F, 1.0F, outlineColor, outlineColor, outlineColor, outlineColor
      );
      if (hovered) {
         RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, 7.0F, ColorUtils.rgba(255, 255, 255, (int)(14.0F * alphaMul)));
      }

      Font font = this.issue(14);
      float textY = ClickGuiLayout.getCenteredTextY(y, h, 14.0F);
      int textColor = current ? colorTheme : ColorUtils.rgba(255, 255, 255, 200);
      font.draw(context.method_51448(), name, x + 12.0F, textY, ColorUtils.applyAlpha(textColor, alphaMul));
   }

   private void renderNamingOverlay(
      class_332 context, float x, float y, float contentW, float contentH, double mouseX, double mouseY, float alphaMul, int colorTheme
   ) {
      float overlayX = x + (contentW - 230.0F) / 2.0F;
      float overlayY = y + (contentH - 66.0F) / 2.0F;
      this.drawBlurPanel(context, overlayX, overlayY, 230.0F, 66.0F, 6.0F);
      int overlayOutline = ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 0.7F), alphaMul);
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(), overlayX + 0.5F, overlayY + 0.5F, 229.0F, 65.0F, 6.0F, 1.0F, overlayOutline, overlayOutline, overlayOutline, overlayOutline
      );
      Font titleFont = this.issue(13);
      titleFont.draw(context.method_51448(), "Name the config", overlayX + 9.0F, overlayY + 7.0F, ColorUtils.applyAlpha(-1, alphaMul));
      float inputX = overlayX + 9.0F;
      float inputY = overlayY + 22.0F;
      float inputW = 212.0F;
      float inputH = 17.0F;
      RenderUtils.drawRoundedRect(context.method_51448(), inputX, inputY, inputW, inputH, 4.0F, ColorUtils.rgba(255, 255, 255, (int)(16.0F * alphaMul)));
      int inputOutline = ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 0.78F), alphaMul);
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(), inputX + 0.5F, inputY + 0.5F, inputW - 1.0F, inputH - 1.0F, 4.0F, 1.0F, inputOutline, inputOutline, inputOutline, inputOutline
      );
      Font inputFont = this.issue(12);
      String display = this.namingBuffer;
      int textColor = display.isEmpty()
         ? ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 100), alphaMul)
         : ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 235), alphaMul);
      inputFont.draw(
         context.method_51448(), display.isEmpty() ? "config name" : display, inputX + 5.0F, ClickGuiLayout.getCenteredTextY(inputY, inputH, 12.0F), textColor
      );
      if (System.currentTimeMillis() / 500L % 2L == 0L) {
         float cursorX = inputX + 5.0F + inputFont.getWidth(display) + 1.0F;
         RenderUtils.drawRoundedRect(
            context.method_51448(),
            cursorX,
            inputY + 4.0F,
            0.8F,
            inputH - 8.0F,
            0.0F,
            ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 0.86F), alphaMul)
         );
      }

      float buttonW = 103.0F;
      float buttonY = overlayY + 45.0F;
      this.renderOverlayButton(context, inputX, buttonY, buttonW, 14.0F, "Add", mouseX, mouseY, alphaMul, colorTheme);
      this.renderOverlayButton(context, inputX + buttonW + 6.0F, buttonY, buttonW, 14.0F, "Cancel", mouseX, mouseY, alphaMul, colorTheme);
   }

   private void renderOverlayButton(
      class_332 context, float x, float y, float w, float h, String label, double mouseX, double mouseY, float alphaMul, int colorTheme
   ) {
      boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, x, y, w, h);
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, 3.5F, ColorUtils.rgba(255, 255, 255, (int)((hovered ? 34.0F : 22.0F) * alphaMul)));
      Font font = this.issue(12);
      font.draw(
         context.method_51448(),
         label,
         x + w / 2.0F - font.getWidth(label) / 2.0F,
         ClickGuiLayout.getCenteredTextY(y, h, 12.0F),
         ColorUtils.applyAlpha(-1, alphaMul)
      );
   }

   public boolean handleClick(class_1041 window, double mouseX, double mouseY, int button, float x, float y) {
      if (this.visible && window != null && button == 0) {
         float contentW = ClickGuiLayout.getContentW();
         float contentH = ClickGuiLayout.getContentH();
         if (this.naming) {
            float overlayX = x + (contentW - 230.0F) / 2.0F;
            float overlayY = y + (contentH - 66.0F) / 2.0F;
            if (HoveringUtils.isHovered(mouseX, mouseY, overlayX, overlayY, 230.0, 66.0)) {
               float inputX = overlayX + 9.0F;
               float buttonW = 103.0F;
               float buttonY = overlayY + 45.0F;
               if (HoveringUtils.isHovered(mouseX, mouseY, inputX, buttonY, buttonW, 14.0)) {
                  this.confirmNaming();
                  return true;
               } else if (HoveringUtils.isHovered(mouseX, mouseY, inputX + buttonW + 6.0F, buttonY, buttonW, 14.0)) {
                  this.cancelNaming();
                  return true;
               } else {
                  return true;
               }
            } else {
               this.cancelNaming();
               return true;
            }
         } else {
            if (!HoveringUtils.isHovered(mouseX, mouseY, x, y, contentW, contentH)) {
               return false;
            }

            if (HoveringUtils.isHovered(mouseX, mouseY, x + 62.0F, y + 3.0F, 84.0, 18.0)) {
               this.setTab(ClickGuiConfigPanel.Tab.YOUR);
               return true;
            }

            List<String> configs = this.getConfigNames();
            int itemCount = this.getItemCount();
            float cardW = ClickGuiLayout.getCardW();
            float gridY = y + 24.0F;
            float[] columnY = new float[]{gridY + this.scroll, gridY + this.scroll};

            for (int i = 0; i < itemCount; i++) {
               int col = i % 2;
               float cardX = ClickGuiLayout.getColX(x, col);
               float cardY = columnY[col];
               float cardH = 30.0F;
               if (HoveringUtils.isHovered(mouseX, mouseY, cardX, cardY, cardW, cardH)) {
                  if (i == 0) {
                     this.startNaming();
                     return true;
                  }

                  if (i == 1) {
                     this.saveCurrentConfig();
                     return true;
                  }

                  this.loadConfig(configs.get(i - 2));
                  return true;
               }

               columnY[col] = cardY + cardH + 8.0F;
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public boolean handleScroll(double mouseX, double mouseY, double verticalAmount, float x, float y) {
      if (this.visible && !this.naming) {
         float contentW = ClickGuiLayout.getContentW();
         float contentH = ClickGuiLayout.getContentH();
         if (!HoveringUtils.isHovered(mouseX, mouseY, x, y, contentW, contentH)) {
            return false;
         }

         int itemCount = this.getItemCount();
         float totalHeight = this.getTotalHeight(itemCount, ClickGuiLayout.getCardW());
         float maxScroll = Math.min(0.0F, contentH - 24.0F - totalHeight);
         this.scrollTarget = this.MathHelper_clamp(this.scrollTarget - (float)(verticalAmount * 14.0), maxScroll, 0.0F);
         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(int keyCode) {
      if (!this.naming) {
         return false;
      }

      if (keyCode == 257 || keyCode == 335) {
         this.confirmNaming();
      } else if (keyCode == 256) {
         this.cancelNaming();
      } else if (keyCode == 259) {
         if (!this.namingBuffer.isEmpty()) {
            this.namingBuffer = this.namingBuffer.substring(0, this.namingBuffer.length() - 1);
         }
      } else if (keyCode == 261) {
         this.namingBuffer = "";
      }

      return true;
   }

   public boolean charTyped(char chr) {
      if (!this.naming) {
         return false;
      }

      if (!Character.isISOControl(chr) && this.namingBuffer.length() < 24 && this.isAllowedNameChar(chr)) {
         this.namingBuffer = this.namingBuffer + chr;
      }

      return true;
   }

   private boolean isAllowedNameChar(char chr) {
      return Character.isLetterOrDigit(chr) || chr == ' ' || chr == '_' || chr == '-' || chr == '(' || chr == ')' || chr == '.';
   }

   private void startNaming() {
      this.naming = true;
      this.namingBuffer = "";
   }

   private void cancelNaming() {
      this.naming = false;
      this.namingBuffer = "";
   }

   private void confirmNaming() {
      String name = this.sanitizeName(this.namingBuffer);
      if (name.isEmpty()) {
         ChatUtils.sendMessage("Config name cannot be empty!");
      } else if (this.getConfigNames().stream().anyMatch(existing -> existing.equalsIgnoreCase(name))) {
         ChatUtils.sendMessage("Config " + name + " already exists!");
      } else {
         try {
            polar.INSTANCE.configStorage.saveConfig(name);
            ChatUtils.sendMessage("Config " + name + " was saved successfully!");
            this.cancelNaming();
         } catch (Exception var3) {
            ChatUtils.sendMessage("Error creating config!");
            var3.printStackTrace();
         }
      }
   }

   private String sanitizeName(String raw) {
      if (raw == null) {
         return "";
      }

      StringBuilder builder = new StringBuilder();

      for (char chr : raw.trim().toCharArray()) {
         if (this.isAllowedNameChar(chr)) {
            builder.append(chr);
         }
      }

      String name = builder.toString();

      while (name.endsWith(".")) {
         name = name.substring(0, name.length() - 1);
      }

      if (name.length() > 24) {
         name = name.substring(0, 24);
      }

      return name.trim();
   }

   private void loadConfig(String name) {
      try {
         polar.INSTANCE.configStorage.loadConfig(name);
         ChatUtils.sendMessage("Config " + name + " was loaded successfully!");
      } catch (Exception var3) {
         ChatUtils.sendMessage("Error loading config " + name + "!");
         var3.printStackTrace();
      }
   }

   private void saveCurrentConfig() {
      try {
         polar.INSTANCE.configStorage.saveConfig(polar.INSTANCE.configStorage.currentConfig);
         ChatUtils.sendMessage("Config " + polar.INSTANCE.configStorage.currentConfig + " was saved successfully!");
      } catch (Exception var2) {
         ChatUtils.sendMessage("Error saving config!");
         var2.printStackTrace();
      }
   }

   private int getItemCount() {
      return 2 + this.getConfigNames().size();
   }

   private void setTab(ClickGuiConfigPanel.Tab newTab) {
      if (this.tab != newTab) {
         this.tab = newTab;
         this.scrollTarget = 0.0F;
         this.scroll = 0.0F;
         this.cancelNaming();
      }
   }

   private float getTotalHeight(int itemCount, float cardW) {
      float[] columns = new float[]{0.0F, 0.0F};

      for (int i = 0; i < itemCount; i++) {
         columns[i % 2] = columns[i % 2] + 38.0F;
      }

      return Math.max(columns[0] - 8.0F, columns[1] - 8.0F);
   }

   private List<String> getConfigNames() {
      List<String> names = new ArrayList<>();
      if (polar.INSTANCE != null && polar.INSTANCE.configStorage != null) {
         File[] files = polar.INSTANCE.configStorage.listConfigFiles();
         if (files != null) {
            for (File file : files) {
               String name = file.getName();
               int dot = name.lastIndexOf(46);
               if (dot > 0) {
                  name = name.substring(0, dot);
               }

               names.add(name);
            }
         }
      }

      return names;
   }

   private float MathHelper_clamp(float value, float min, float max) {
      return value < min ? min : (value > max ? max : value);
   }

   private void drawBlurPanel(class_332 context, float x, float y, float width, float height, float radius) {
      RenderUtils.drawGuiPanel(context.method_51448(), x, y, width, height, radius);
   }

   private Font issue(int size) {
      return ClickGuiFonts.regular(size);
   }

   private enum Tab {
      YOUR;
   }
}
