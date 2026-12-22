package polar.ru.client.ui.clickgui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_332;
import polar.ru.api.utils.ai.AiAssistantService;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.Module;

public class ClickGuiAiPanel {
   private static final float HEADER_H = 18.0F;
   private static final float INPUT_H = 20.0F;
   private static final float INPUT_PAD = 6.0F;
   private final AnimationUtils scrollAnimation = new AnimationUtils(0.0F, 4.5F, Easings.SINE_IN_OUT);
   private float scrollTarget;
   private int lastMessageCount;
   private boolean inputActive;
   private String inputText = "";
   private boolean apiVisible;
   private int apiField = -1;
   private String apiUrlBuffer = "";
   private String apiKeyBuffer = "";

   public boolean isActive(ClickGuiState state) {
      return state != null && state.getSelectedCategory() == Module.ModuleCategory.AI_ASSISTANT && state.getSearchText().isBlank();
   }

   public void render(class_332 context, float x, float y, double mouseX, double mouseY, float alphaMul, int colorTheme) {
      float w = ClickGuiLayout.getContentW();
      float h = ClickGuiLayout.getContentH();
      Font titleFont = this.moe(13);
      Font textFont = this.suisse(12);
      this.renderHeader(context, x, y, w, mouseX, mouseY, alphaMul, colorTheme, titleFont, textFont);
      float listY = y + 18.0F + 2.0F;
      float listH = h - 18.0F - 2.0F - 20.0F - 10.0F;
      if (this.apiVisible) {
         this.renderApiOverlay(context, x, listY, w, listH, mouseX, mouseY, alphaMul, colorTheme, titleFont, textFont);
      } else {
         this.renderMessages(context, x, listY, w, listH, mouseX, mouseY, alphaMul, colorTheme, textFont);
      }

      this.renderInputRow(context, x, y + h - 20.0F - 4.0F, w, mouseX, mouseY, alphaMul, colorTheme, titleFont);
   }

   private void renderHeader(
      class_332 context, float x, float y, float w, double mouseX, double mouseY, float alphaMul, int colorTheme, Font titleFont, Font textFont
   ) {
      String title = "Ai Asystent";
      titleFont.draw(context.method_51448(), title, x + 2.0F, y + 2.0F, ColorUtils.applyAlpha(-1, alphaMul));
      String modelLabel = "model: " + AiAssistantService.getModel();
      float modelW = textFont.getWidth(modelLabel) + 12.0F;
      float apiW = textFont.getWidth("Api") + 12.0F;
      float clearW = textFont.getWidth("Clear") + 12.0F;
      float chipY = y + 1.0F;
      float clearX = x + w - clearW;
      float apiX = clearX - apiW - 4.0F;
      float modelX = apiX - modelW - 4.0F;
      this.chip(context, modelX, chipY, modelW, 14.0F, modelLabel, colorTheme, alphaMul, textFont);
      this.chip(context, apiX, chipY, apiW, 14.0F, "Api", colorTheme, alphaMul, textFont);
      this.chip(context, clearX, chipY, clearW, 14.0F, "Clear", colorTheme, alphaMul, textFont);
      if (HoveringUtils.isHovered(mouseX, mouseY, modelX, chipY, modelW, 14.0)) {
         RenderUtils.drawRoundedRect(
            context.method_51448(), modelX, chipY, modelW, 14.0F, 4.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 26), alphaMul)
         );
      }

      if (HoveringUtils.isHovered(mouseX, mouseY, apiX, chipY, apiW, 14.0)) {
         RenderUtils.drawRoundedRect(
            context.method_51448(), apiX, chipY, apiW, 14.0F, 4.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 26), alphaMul)
         );
      }

      if (HoveringUtils.isHovered(mouseX, mouseY, clearX, chipY, clearW, 14.0)) {
         RenderUtils.drawRoundedRect(
            context.method_51448(), clearX, chipY, clearW, 14.0F, 4.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 26), alphaMul)
         );
      }
   }

   private void renderMessages(
      class_332 context, float x, float y, float w, float h, double mouseX, double mouseY, float alphaMul, int colorTheme, Font textFont
   ) {
      List<AiAssistantService.Message> messages = AiAssistantService.getMessages();
      float areaH = h;
      float contentHeight = this.totalHeight(messages, w, textFont);
      this.updateScroll(messages.size(), contentHeight, areaH);
      this.scrollAnimation.update(this.scrollTarget);
      float scroll = this.scrollAnimation.getValue();
      ScissorUtils.push();
      ScissorUtils.setFromComponentCoordinates(x, y, w, areaH);
      float bubbleW = w - 14.0F;
      float cursor = y + scroll;

      for (AiAssistantService.Message message : messages) {
         List<String> lines = this.wrap(message.text, bubbleW - 12.0F, textFont);
         float bubbleH = 13.0F + lines.size() * (textFont.getHeight() + 1.0F) + 6.0F;
         if (cursor + bubbleH >= y - 30.0F && cursor <= y + areaH + 10.0F) {
            boolean user = "user".equals(message.role);
            float bubbleX = x + (user ? 12.0F : 2.0F);
            int bg = message.error ? ColorUtils.rgba(150, 40, 40, 60) : (user ? ColorUtils.applyAlpha(colorTheme, 50.0F) : ColorUtils.rgba(255, 255, 255, 15));
            RenderUtils.drawRoundedRect(context.method_51448(), bubbleX, cursor, bubbleW, bubbleH, 5.0F, ColorUtils.applyAlpha(bg, alphaMul));
            int authorColor = user ? ColorUtils.applyAlpha(colorTheme, alphaMul) : ColorUtils.applyAlpha(ColorUtils.rgba(200, 200, 210, 190), alphaMul);
            textFont.drawStringWithShadow(
               context.method_51448(), user ? "You" : (message.error ? "AI (error)" : "AI"), bubbleX + 6.0F, cursor + 3.0F, authorColor
            );
            int textColor = message.error
               ? ColorUtils.applyAlpha(ColorUtils.rgba(255, 130, 130, 235), alphaMul)
               : ColorUtils.applyAlpha(ColorUtils.rgba(235, 235, 240, 225), alphaMul);
            float lineY = cursor + 13.0F;

            for (String line : lines) {
               textFont.drawString(context.method_51448(), line, bubbleX + 6.0F, lineY, textColor);
               lineY += textFont.getHeight() + 1.0F;
            }
         }

         cursor += bubbleH + 5.0F;
      }

      if (AiAssistantService.isWaiting()) {
         textFont.drawString(
            context.method_51448(),
            "...",
            x + 8.0F,
            Math.min(cursor + 3.0F, y + areaH - 12.0F),
            ColorUtils.applyAlpha(ColorUtils.rgba(200, 200, 210, 160), alphaMul)
         );
      }

      ScissorUtils.pop();
   }

   private void renderApiOverlay(
      class_332 context, float x, float y, float w, float h, double mouseX, double mouseY, float alphaMul, int colorTheme, Font titleFont, Font textFont
   ) {
      float panelW = Math.min(300.0F, w - 10.0F);
      float panelH = 84.0F;
      float panelX = x + (w - panelW) / 2.0F;
      float panelY = y + Math.max(4.0F, (h - panelH) / 2.0F);
      RenderUtils.drawRoundedRect(
         context.method_51448(), panelX, panelY, panelW, panelH, 6.0F, ColorUtils.applyAlpha(ColorUtils.rgba(24, 24, 30, 235), alphaMul)
      );
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(),
         panelX + 0.5F,
         panelY + 0.5F,
         panelW - 1.0F,
         panelH - 1.0F,
         6.0F,
         1.0F,
         ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 120.0F), alphaMul),
         ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 120.0F), alphaMul),
         ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 120.0F), alphaMul),
         ColorUtils.applyAlpha(ColorUtils.applyAlpha(colorTheme, 120.0F), alphaMul)
      );
      titleFont.draw(context.method_51448(), "Api Ustawienia", panelX + 8.0F, panelY + 5.0F, ColorUtils.applyAlpha(-1, alphaMul));
      float fieldW = panelW - 76.0F;
      this.apiFieldRow(context, panelX + 8.0F, panelY + 24.0F, "Url", fieldW, this.apiUrlBuffer, 0, mouseX, mouseY, alphaMul, colorTheme, textFont);
      this.apiFieldRow(context, panelX + 8.0F, panelY + 48.0F, "Key", fieldW, this.apiKeyBuffer, 1, mouseX, mouseY, alphaMul, colorTheme, textFont);
      float saveX = panelX + panelW - 64.0F;
      float cancelX = saveX - 56.0F;
      this.chip(context, cancelX, panelY + panelH - 20.0F, 52.0F, 15.0F, "Cancel", colorTheme, alphaMul, textFont);
      this.chip(context, saveX, panelY + panelH - 20.0F, 60.0F, 15.0F, "Save", colorTheme, alphaMul, textFont);
   }

   private void apiFieldRow(
      class_332 context,
      float x,
      float y,
      String label,
      float fieldW,
      String value,
      int index,
      double mouseX,
      double mouseY,
      float alphaMul,
      int colorTheme,
      Font textFont
   ) {
      textFont.draw(context.method_51448(), label, x, y + 3.0F, ColorUtils.applyAlpha(ColorUtils.rgba(210, 210, 220, 200), alphaMul));
      float boxX = x + 30.0F;
      boolean active = this.apiField == index;
      RenderUtils.drawRoundedRect(
         context.method_51448(),
         boxX,
         y,
         fieldW,
         14.0F,
         4.0F,
         ColorUtils.applyAlpha(active ? ColorUtils.rgba(40, 40, 50, 235) : ColorUtils.rgba(255, 255, 255, 16), alphaMul)
      );
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(),
         boxX + 0.5F,
         y + 0.5F,
         fieldW - 1.0F,
         13.0F,
         4.0F,
         1.0F,
         ColorUtils.applyAlpha(active ? colorTheme : ColorUtils.rgba(255, 255, 255, 45), alphaMul),
         ColorUtils.applyAlpha(active ? colorTheme : ColorUtils.rgba(255, 255, 255, 45), alphaMul),
         ColorUtils.applyAlpha(active ? colorTheme : ColorUtils.rgba(255, 255, 255, 45), alphaMul),
         ColorUtils.applyAlpha(active ? colorTheme : ColorUtils.rgba(255, 255, 255, 45), alphaMul)
      );
      String shown = active ? this.maskIfNeeded(index, value) : this.maskIfNeeded(index, value);
      String display = this.ellipsizeLeft(shown, fieldW - 10.0F, textFont);
      textFont.draw(context.method_51448(), display, boxX + 5.0F, y + 3.0F, ColorUtils.applyAlpha(-1, alphaMul));
      if (active && System.currentTimeMillis() / 500L % 2L == 0L) {
         float cursorX = boxX + 5.0F + textFont.getWidth(display);
         RenderUtils.drawRoundedRect(context.method_51448(), cursorX + 1.0F, y + 2.5F, 0.8F, 9.0F, 0.0F, ColorUtils.applyAlpha(colorTheme, alphaMul));
      }
   }

   private String maskIfNeeded(int index, String value) {
      return index == 1 && value.length() > 0 ? "•".repeat(Math.min(value.length(), 18)) : value;
   }

   private String ellipsizeLeft(String text, float maxW, Font font) {
      if (font.getWidth(text) <= maxW) {
         return text;
      }

      String out = text;

      while (out.length() > 1 && font.getWidth("..." + out) > maxW) {
         out = out.substring(1);
      }

      return "..." + out;
   }

   private void renderInputRow(class_332 context, float x, float y, float w, double mouseX, double mouseY, float alphaMul, int colorTheme, Font font) {
      float inputW = w - 46.0F;
      RenderUtils.drawRoundedRect(
         context.method_51448(),
         x,
         y,
         inputW,
         20.0F,
         5.0F,
         ColorUtils.applyAlpha(this.inputActive ? ColorUtils.rgba(40, 40, 50, 220) : ColorUtils.rgba(255, 255, 255, 14), alphaMul)
      );
      RenderUtils.drawRoundedRectOutline(
         context.method_51448(),
         x + 0.5F,
         y + 0.5F,
         inputW - 1.0F,
         19.0F,
         5.0F,
         1.0F,
         ColorUtils.applyAlpha(this.inputActive ? colorTheme : ColorUtils.rgba(255, 255, 255, 40), alphaMul),
         ColorUtils.applyAlpha(this.inputActive ? colorTheme : ColorUtils.rgba(255, 255, 255, 40), alphaMul),
         ColorUtils.applyAlpha(this.inputActive ? colorTheme : ColorUtils.rgba(255, 255, 255, 40), alphaMul),
         ColorUtils.applyAlpha(this.inputActive ? colorTheme : ColorUtils.rgba(255, 255, 255, 40), alphaMul)
      );
      String placeholder = "np. Zrob mi Killaure na anarchia.gg";
      if (!this.inputText.isEmpty()) {
         ;
      }

      int textColor = this.inputText.isEmpty() ? ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 95), alphaMul) : ColorUtils.applyAlpha(-1, alphaMul);
      String display = this.inputText.isEmpty() ? placeholder : this.tailFit(this.inputText, inputW - 12.0F, font);
      font.draw(context.method_51448(), display, x + 6.0F, y + (20.0F - font.getHeight()) / 2.0F + 1.5F, textColor);
      if (this.inputActive && !this.inputText.isEmpty() && System.currentTimeMillis() / 500L % 2L == 0L) {
         float cursorX = x + 6.0F + font.getWidth(this.inputText);
         if (cursorX < x + inputW - 4.0F) {
            RenderUtils.drawRoundedRect(context.method_51448(), cursorX + 1.0F, y + 4.5F, 0.8F, 11.0F, 0.0F, ColorUtils.applyAlpha(colorTheme, alphaMul));
         }
      }

      float sendX = x + inputW + 4.0F;
      boolean sendReady = !this.inputText.isBlank() && !AiAssistantService.isWaiting();
      this.chip(context, sendX, y, 42.0F, 20.0F, "Send", sendReady ? colorTheme : ColorUtils.rgba(120, 120, 130, 255), alphaMul, font);
   }

   private String tailFit(String text, float maxW, Font font) {
      if (font.getWidth(text) <= maxW) {
         return text;
      }

      String out = text;

      while (out.length() > 1 && font.getWidth(out) > maxW) {
         out = out.substring(1);
      }

      return out;
   }

   private void chip(class_332 context, float x, float y, float w, float h, String label, int colorTheme, float alphaMul, Font font) {
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, w, h, 4.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 18), alphaMul));
      font.drawString(
         context.method_51448(),
         label,
         x + w / 2.0F - font.getWidth(label) / 2.0F,
         y + (h - font.getHeight()) / 2.0F + 1.0F,
         ColorUtils.applyAlpha(-1, alphaMul)
      );
   }

   public boolean handleClick(class_1041 window, double mouseX, double mouseY, int button, float x, float y) {
      if (button != 0) {
         return false;
      } else {
         float w = ClickGuiLayout.getContentW();
         float h = ClickGuiLayout.getContentH();
         Font textFont = this.suisse(12);
         Font titleFont = this.moe(13);
         float headerY = y + 1.0F;
         float clearW = textFont.getWidth("Clear") + 12.0F;
         float apiW = textFont.getWidth("Api") + 12.0F;
         float modelW = textFont.getWidth("model: " + AiAssistantService.getModel()) + 12.0F;
         float clearX = x + w - clearW;
         float apiX = clearX - apiW - 4.0F;
         float modelX = apiX - modelW - 4.0F;
         if (HoveringUtils.isHovered(mouseX, mouseY, modelX, headerY, modelW, 14.0)) {
            AiAssistantService.cycleModel();
            return true;
         } else if (HoveringUtils.isHovered(mouseX, mouseY, apiX, headerY, apiW, 14.0)) {
            this.openApiOverlay();
            return true;
         } else if (HoveringUtils.isHovered(mouseX, mouseY, clearX, headerY, clearW, 14.0)) {
            AiAssistantService.clear();
            this.scrollTarget = 0.0F;
            return true;
         } else if (this.apiVisible) {
            return this.handleApiClick(mouseX, mouseY, x, y, w, h, textFont);
         } else {
            float inputY = y + h - 20.0F - 4.0F;
            float inputW = w - 46.0F;
            if (HoveringUtils.isHovered(mouseX, mouseY, x, inputY, inputW, 20.0)) {
               this.inputActive = true;
               return true;
            } else if (HoveringUtils.isHovered(mouseX, mouseY, x + inputW + 4.0F, inputY, 42.0, 20.0)) {
               this.submit();
               return true;
            } else {
               this.inputActive = false;
               return false;
            }
         }
      }
   }

   private boolean handleApiClick(double mouseX, double mouseY, float x, float y, float w, float h, Font textFont) {
      float panelW = Math.min(300.0F, w - 10.0F);
      float panelH = 84.0F;
      float panelX = x + (w - panelW) / 2.0F;
      float panelY = y + 18.0F + 2.0F + Math.max(4.0F, (h - 18.0F - 2.0F - 20.0F - 10.0F - panelH) / 2.0F);
      float fieldW = panelW - 76.0F;
      if (HoveringUtils.isHovered(mouseX, mouseY, panelX + 38.0F, panelY + 24.0F, fieldW, 14.0)) {
         this.apiField = 0;
         return true;
      } else if (HoveringUtils.isHovered(mouseX, mouseY, panelX + 38.0F, panelY + 48.0F, fieldW, 14.0)) {
         this.apiField = 1;
         return true;
      } else {
         float saveX = panelX + panelW - 64.0F;
         float cancelX = saveX - 56.0F;
         if (HoveringUtils.isHovered(mouseX, mouseY, saveX, panelY + panelH - 20.0F, 60.0, 15.0)) {
            AiAssistantService.setApiUrl(this.apiUrlBuffer);
            AiAssistantService.setApiKey(this.apiKeyBuffer);
            this.closeApiOverlay();
            return true;
         } else if (HoveringUtils.isHovered(mouseX, mouseY, cancelX, panelY + panelH - 20.0F, 52.0, 15.0)) {
            this.closeApiOverlay();
            return true;
         } else {
            this.apiField = -1;
            return true;
         }
      }
   }

   private void openApiOverlay() {
      this.apiUrlBuffer = AiAssistantService.getApiUrl();
      this.apiKeyBuffer = AiAssistantService.getApiKey();
      this.apiField = -1;
      this.apiVisible = true;
      this.inputActive = false;
   }

   private void closeApiOverlay() {
      this.apiVisible = false;
      this.apiField = -1;
   }

   public boolean handleScroll(double mouseX, double mouseY, double verticalAmount, float x, float y) {
      float w = ClickGuiLayout.getContentW();
      float h = ClickGuiLayout.getContentH();
      float listY = y + 18.0F + 2.0F;
      float listH = h - 18.0F - 2.0F - 20.0F - 10.0F;
      if (!this.apiVisible && HoveringUtils.isHovered(mouseX, mouseY, x, listY, w, listH)) {
         float contentHeight = this.totalHeight(AiAssistantService.getMessages(), w, this.suisse(12));
         float maxScroll = Math.min(0.0F, listH - contentHeight);
         this.scrollTarget = Math.max(maxScroll, Math.min(0.0F, this.scrollTarget + (float)verticalAmount * 14.0F));
         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(int keyCode) {
      if (this.apiVisible) {
         if (keyCode == 256 || keyCode == 257 || keyCode == 335) {
            this.closeApiOverlay();
            return true;
         }

         if (keyCode == 259 && this.apiField >= 0) {
            String current = this.apiField == 0 ? this.apiUrlBuffer : this.apiKeyBuffer;
            if (!current.isEmpty()) {
               current = current.substring(0, current.length() - 1);
            }

            if (this.apiField == 0) {
               this.apiUrlBuffer = current;
            } else {
               this.apiKeyBuffer = current;
            }

            return true;
         } else {
            return this.apiField >= 0;
         }
      } else if (this.inputActive) {
         if (keyCode == 257 || keyCode == 335) {
            this.submit();
            return true;
         }

         if (keyCode == 259) {
            if (!this.inputText.isEmpty()) {
               this.inputText = this.inputText.substring(0, this.inputText.length() - 1);
            }

            return true;
         } else if (keyCode == 256) {
            this.inputActive = false;
            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean charTyped(char chr) {
      if (this.apiVisible) {
         if (this.apiField >= 0 && !Character.isISOControl(chr)) {
            if (this.apiField == 0) {
               this.apiUrlBuffer = this.apiUrlBuffer + chr;
            } else {
               this.apiKeyBuffer = this.apiKeyBuffer + chr;
            }
         }

         return this.apiField >= 0;
      } else if (this.inputActive && !Character.isISOControl(chr)) {
         this.inputText = this.inputText + chr;
         return true;
      } else {
         return false;
      }
   }

   private void submit() {
      String text = this.inputText;
      this.inputText = "";
      AiAssistantService.send(text);
   }

   private void updateScroll(int messageCount, float contentHeight, float areaH) {
      float maxScroll = Math.min(0.0F, areaH - contentHeight);
      if (messageCount != this.lastMessageCount) {
         this.lastMessageCount = messageCount;
         this.scrollTarget = maxScroll;
      }

      this.scrollTarget = Math.max(maxScroll, Math.min(0.0F, this.scrollTarget));
   }

   private float totalHeight(List<AiAssistantService.Message> messages, float w, Font font) {
      float bubbleW = w - 14.0F;
      float total = 0.0F;
      if (AiAssistantService.isWaiting()) {
         total += 16.0F;
      }

      for (AiAssistantService.Message message : messages) {
         int lines = this.wrap(message.text, bubbleW - 12.0F, font).size();
         total += 13.0F + lines * (font.getHeight() + 1.0F) + 6.0F + 5.0F;
      }

      return total;
   }

   private List<String> wrap(String text, float maxW, Font font) {
      List<String> lines = new ArrayList<>();
      if (text != null && !text.isEmpty()) {
         String[] paragraphs = text.replace("\r", "").split("\n", -1);

         for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
               lines.add("");
            } else {
               StringBuilder line = new StringBuilder();

               for (String word : paragraph.split(" ")) {
                  while (font.getWidth(word) > maxW && word.length() > 1) {
                     String cut = word;

                     while (cut.length() > 1 && font.getWidth(cut) > maxW) {
                        cut = cut.substring(0, cut.length() - 1);
                     }

                     if (line.length() > 0) {
                        lines.add(line.toString());
                        line = new StringBuilder();
                     }

                     lines.add(cut);
                     word = word.substring(cut.length());
                  }

                  String candidate = line.length() == 0 ? word : line + " " + word;
                  if (font.getWidth(candidate) > maxW && line.length() > 0) {
                     lines.add(line.toString());
                     line = new StringBuilder(word);
                  } else {
                     line.setLength(0);
                     line.append(candidate);
                  }
               }

               lines.add(line.toString());
            }
         }

         return lines;
      } else {
         return lines;
      }
   }

   private Font moe(int size) {
      return ClickGuiFonts.regular(size);
   }

   private Font suisse(int size) {
      return ClickGuiFonts.regular(size);
   }
}
