package polar.ru.client.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import org.lwjgl.glfw.GLFW;
import polar.ru.api.QClient;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtil;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;

public class BlockPickerScreen extends class_437 implements QClient {
   private static final int CELL = 28;
   private static final int CELL_GAP = 4;
   private static final int CELL_PITCH = 32;
   private static final String[] TABS = new String[]{"All", "Selected", "Storage", "Ores"};
   private int tab = 0;
   private final float[] tabX = new float[4];
   private final float[] tabW = new float[4];
   private int tabY;
   private final Map<class_2248, Float> hoverAnim = new HashMap<>();
   private final class_437 parent;
   private final BlockSelectSetting setting;
   private final List<class_2248> allBlocks = new ArrayList<>();
   private final List<class_2248> filtered = new ArrayList<>();
   private final Map<class_2248, class_1799> iconCache = new HashMap<>();
   private final Map<class_2248, String> labelCache = new HashMap<>();
   private final StringBuilder searchText = new StringBuilder();
   private boolean typing = false;
   private float scrollOffset = 0.0F;
   private float targetScrollOffset = 0.0F;
   private int lastMouseX;
   private int lastMouseY;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int searchY;
   private int btnY;
   private int listY;
   private int listHeight;
   private int cols = 8;
   private int hoveredIndex = -1;
   private volatile boolean renderFailed;

   public BlockPickerScreen(class_437 parent, BlockSelectSetting setting) {
      super(class_2561.method_30163("Blocks"));
      this.parent = parent;
      this.setting = setting;
   }

   public boolean method_25421() {
      return false;
   }

   protected void method_25426() {
      this.allBlocks.clear();

      for (class_2248 block : class_7923.field_41175) {
         if (block != class_2246.field_10124) {
            this.allBlocks.add(block);
         }
      }

      this.allBlocks.sort(Comparator.comparing(BlockPickerScreen::blockId));
      this.refilter();
   }

   private static String blockId(class_2248 block) {
      return class_7923.field_41175.method_10221(block).method_12832();
   }

   private String blockLabel(class_2248 block) {
      return this.labelCache.computeIfAbsent(block, block2 -> {
         try {
            String name = block2.method_9518().getString();
            return name != null && !name.isEmpty() ? name : blockId(block2);
         } catch (Throwable var2) {
            return blockId(block2);
         }
      });
   }

   private void refilter() {
      this.filtered.clear();
      String query = this.searchText.toString().toLowerCase().trim();

      for (class_2248 block : this.allBlocks) {
         if (this.inTab(block) && (query.isEmpty() || blockId(block).contains(query) || this.blockLabel(block).toLowerCase().contains(query))) {
            this.filtered.add(block);
         }
      }

      this.targetScrollOffset = 0.0F;
   }

   private boolean inTab(class_2248 block) {
      String id = blockId(block);
      if (this.tab == 1) {
         return this.setting.isSelected(block);
      } else if (this.tab == 2) {
         return id.contains("chest")
            || id.contains("shulker_box")
            || id.equals("barrel")
            || id.contains("hopper")
            || id.equals("dispenser")
            || id.equals("dropper")
            || id.contains("furnace")
            || id.equals("smoker");
      } else if (this.tab == 3) {
         return id.endsWith("_ore") || id.equals("ancient_debris");
      } else {
         return true;
      }
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (!this.renderFailed) {
         try {
            this.renderInner(context, mouseX, mouseY, delta);
         } catch (Throwable var6) {
            this.renderFailed = true;
            var6.printStackTrace();
            if (mc != null) {
               mc.method_1507(null);
            }
         }
      }
   }

   private void renderInner(class_332 context, int mouseX, int mouseY, float delta) {
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
      class_4587 matrices = context.method_51448();
      long time = System.currentTimeMillis();
      this.drawFill(context, 0, 0, this.field_22789, this.field_22790, ColorUtils.rgba(8, 8, 12, 235));
      RenderUtils.drawGradientRect(
         matrices, 0.0F, 0.0F, this.field_22789, this.field_22790, 0.0F, ColorUtils.rgba(16, 14, 26, 220), ColorUtils.rgba(8, 8, 12, 235)
      );
      int theme = ColorUtils.getThemeColor();
      this.panelWidth = Math.min(this.field_22789 - 40, 472);
      this.panelX = this.field_22789 / 2 - this.panelWidth / 2;
      this.panelY = Math.max(14, this.field_22790 / 10);
      RenderUtils.drawRoundedRect(
         matrices, this.panelX - 8, this.panelY - 8, this.panelWidth + 16, this.field_22790 - this.panelY - 8, 8.0F, ColorUtils.rgba(17, 17, 22, 220)
      );
      RenderUtils.drawRoundedRectOutline(
         matrices,
         this.panelX - 8,
         this.panelY - 8,
         this.panelWidth + 16,
         this.field_22790 - this.panelY - 8,
         8.0F,
         8.0F,
         8.0F,
         8.0F,
         1.0F,
         ColorUtils.rgba(48, 48, 60, 180)
      );
      Font titleFont = Fonts.getFont("semibold", 24);
      titleFont.drawString(matrices, "Blocks", this.panelX, this.panelY - 2.0F, theme);
      Font subFont = Fonts.getFont("sf_regular", 13);
      subFont.drawString(
         matrices, this.setting.name(), this.panelX + 10 + titleFont.getWidth("Blocks") + 6.0F, this.panelY + 4.0F, ColorUtils.rgba(150, 150, 165, 255)
      );
      String counter = this.setting.isEmpty() ? (this.setting.isEmptyMeaningNone() ? "NONE SELECTED" : "ALL ALLOWED") : this.setting.size() + " SELECTED";
      Font badgeFont = Fonts.getFont("sf_regular", 12);
      int badgeW = (int)badgeFont.getWidth(counter) + 14;
      RenderUtils.drawRoundedRect(
         matrices,
         this.panelX + this.panelWidth - badgeW,
         this.panelY - 1.0F,
         badgeW,
         13.0F,
         6.5F,
         this.setting.isEmpty() ? ColorUtils.rgba(40, 40, 50, 220) : ColorUtils.setAlphaColor(ColorUtils.darken(theme, 0.25F), 220)
      );
      badgeFont.drawString(
         matrices,
         counter,
         this.panelX + this.panelWidth - badgeW + 7,
         this.panelY - 1.0F + (13.0F - badgeFont.getHeight()) / 2.0F,
         this.setting.isEmpty() ? ColorUtils.rgba(190, 190, 200, 255) : ColorUtils.setAlphaColor(-1, 255)
      );
      this.searchY = this.panelY + 22;
      RenderUtils.drawRoundedRect(matrices, this.panelX, this.searchY, this.panelWidth, 16.0F, 5.0F, ColorUtils.rgba(24, 24, 30, 210));
      RenderUtils.drawRoundedRectOutline(
         matrices, this.panelX, this.searchY, this.panelWidth, 16.0F, 5.0F, 5.0F, 5.0F, 5.0F, 1.0F, this.typing ? theme : ColorUtils.rgba(55, 55, 68, 220)
      );
      Font inputFont = Fonts.getFont("sf_regular", 14);
      String inputDraw;
      if (!this.typing && this.searchText.isEmpty()) {
         StringBuilder placeholder = new StringBuilder("  Search blocks...");
         int dots = (int)(time / 500L % 4L);

         for (int i = 0; i < dots; i++) {
            placeholder.append(".");
         }

         inputDraw = placeholder.toString();
      } else {
         inputDraw = "  " + this.searchText + (this.typing && time / 500L % 2L == 0L ? "_" : "");
      }

      inputFont.drawString(matrices, inputDraw, this.panelX + 6, this.searchY + (16.0F - inputFont.getHeight()) / 2.0F, ColorUtils.rgba(205, 205, 215, 255));
      this.btnY = this.searchY + 21;
      int allW = (int)inputFont.getWidth("Select all") + 14;
      int clearW = (int)inputFont.getWidth("Clear") + 14;
      int doneW = (int)inputFont.getWidth("Done") + 14;
      this.pillButton(matrices, this.panelX, this.btnY, allW, "Select all", inputFont, false);
      this.pillButton(matrices, this.panelX + allW + 6, this.btnY, clearW, "Clear", inputFont, false);
      this.pillButton(matrices, this.panelX + this.panelWidth - doneW, this.btnY, doneW, "Done", inputFont, true);
      this.tabY = this.btnY + 21;
      float nextX = this.panelX;

      for (int i = 0; i < TABS.length; i++) {
         float width = (this.panelWidth - 12) / 4.0F;
         boolean active = this.tab == i;
         boolean over = MathUtil.isHovered(mouseX, mouseY, nextX, this.tabY, width, 15.0);
         this.tabX[i] = nextX;
         this.tabW[i] = width;
         RenderUtils.drawRoundedRect(
            matrices,
            nextX,
            this.tabY,
            width,
            15.0F,
            5.0F,
            active ? ColorUtils.setAlphaColor(ColorUtils.darken(theme, 0.25F), 200) : ColorUtils.rgba(28, 28, 36, over ? 240 : 190)
         );
         if (active) {
            RenderUtils.drawRoundedRect(matrices, nextX + 8.0F, this.tabY + 13.0F, width - 16.0F, 1.5F, 0.75F, theme);
         }

         inputFont.drawString(
            matrices,
            TABS[i],
            nextX + (width - inputFont.getWidth(TABS[i])) / 2.0F,
            this.tabY + (15.0F - inputFont.getHeight()) / 2.0F,
            active ? ColorUtils.rgba(255, 255, 255, 255) : ColorUtils.rgba(165, 165, 180, 255)
         );
         nextX += width + 4.0F;
      }

      this.listY = this.tabY + 21;
      this.listHeight = this.field_22790 - this.listY - 24;
      this.cols = Math.max(4, (this.panelWidth - 12) / 32);
      int rows = (this.filtered.size() + this.cols - 1) / this.cols;
      float contentHeight = rows * 32;
      float maxScroll = Math.max(0.0F, contentHeight - this.listHeight);
      this.targetScrollOffset = class_3532.method_15363(this.targetScrollOffset, 0.0F, maxScroll);
      this.scrollOffset = this.scrollOffset + (this.targetScrollOffset - this.scrollOffset) * 0.35F;
      RenderUtils.drawRoundedRect(matrices, this.panelX, this.listY, this.panelWidth, this.listHeight, 5.0F, ColorUtils.rgba(20, 20, 26, 190));
      this.hoveredIndex = -1;
      ScissorUtils.push();

      try {
         ScissorUtils.setFromComponentCoordinates(this.panelX, this.listY, this.panelWidth, this.listHeight);
         float gridX = this.panelX + 6;
         float rowY = this.listY + 4 - this.scrollOffset;

         for (int i = 0; i < this.filtered.size(); i++) {
            int col = i % this.cols;
            int row = i / this.cols;
            float cellX = gridX + col * 32;
            float cellY = rowY + row * 32;
            if (!(cellY > this.listY + this.listHeight) && !(cellY + 28.0F < this.listY)) {
               class_2248 block = this.filtered.get(i);
               boolean selected = this.setting.isSelected(block);
               boolean hovered = mouseX >= (int)cellX && mouseX < (int)cellX + 28 && mouseY >= (int)cellY && mouseY < (int)cellY + 28;
               if (hovered) {
                  this.hoveredIndex = i;
               }

               int bg = selected
                  ? ColorUtils.setAlphaColor(ColorUtils.darken(theme, 0.3F), 120)
                  : (hovered ? ColorUtils.rgba(44, 44, 54, 220) : ColorUtils.rgba(30, 30, 38, 170));
               float anim = this.hoverAnim.getOrDefault(block, 0.0F);
               anim += ((hovered ? 1.0F : 0.0F) - anim) * 0.25F;
               this.hoverAnim.put(block, anim);
               float grow = anim * 1.5F;
               if (selected) {
                  RenderUtils.drawRoundedRect(matrices, cellX - 1.5F, cellY - 1.5F, 31.0F, 31.0F, 8.0F, ColorUtils.setAlphaColor(theme, 55));
               }

               RenderUtils.drawRoundedRect(matrices, cellX - grow, cellY - grow, 28.0F + grow * 2.0F, 28.0F + grow * 2.0F, 7.0F, bg);
               if (selected) {
                  RenderUtils.drawRoundedRectOutline(matrices, cellX, cellY, 28.0F, 28.0F, 7.0F, 7.0F, 7.0F, 7.0F, 1.2F, theme);
                  RenderUtils.drawRoundedRect(matrices, cellX + 21.0F, cellY + 2.0F, 5.0F, 5.0F, 2.5F, theme);
               }

               try {
                  class_1799 icon = this.iconCache
                     .computeIfAbsent(block, block2 -> block2.method_8389() == class_1802.field_8162 ? null : new class_1799(block2.method_8389()));
                  if (icon != null) {
                     context.method_51427(icon, (int)cellX + 6, (int)cellY + 6);
                  } else {
                     int tint = 0xFF000000 | blockId(block).hashCode() & 8355711 | 3158064;
                     RenderUtils.drawRoundedRect(
                        matrices, cellX + 8.0F, cellY + 8.0F, 12.0F, 12.0F, 3.0F, ColorUtils.setAlphaColor(ColorUtils.darken(tint, 0.35F), 255)
                     );
                     RenderUtils.drawRoundedRectOutline(
                        matrices, cellX + 8.0F, cellY + 8.0F, 12.0F, 12.0F, 3.0F, 3.0F, 3.0F, 3.0F, 1.0F, ColorUtils.setAlphaColor(tint, 255)
                     );
                  }
               } catch (Throwable var38) {
               }
            } else if (cellY > this.listY + this.listHeight) {
               break;
            }
         }
      } finally {
         ScissorUtils.pop();
      }

      if (maxScroll > 0.0F) {
         float barX = this.panelX + this.panelWidth - 4;
         float thumbH = Math.max(18.0F, this.listHeight * (this.listHeight / contentHeight));
         float thumbY = this.listY + this.listHeight * (this.scrollOffset / maxScroll) * (1.0F - thumbH / this.listHeight);
         RenderUtils.drawRoundedRect(matrices, barX - 1.0F, this.listY + 2.0F, 2.0F, this.listHeight - 4.0F, 1.0F, ColorUtils.rgba(255, 255, 255, 24));
         RenderUtils.drawRoundedRect(matrices, barX - 2.0F, thumbY, 4.0F, thumbH, 2.0F, ColorUtils.rgba(120, 120, 140, 170));
      }

      if (this.filtered.isEmpty()) {
         String empty = "No blocks match \"" + this.searchText + "\"";
         Font emptyFont = Fonts.getFont("sf_regular", 15);
         emptyFont.drawString(
            matrices,
            empty,
            this.panelX + (this.panelWidth - emptyFont.getWidth(empty)) / 2.0F,
            this.listY + this.listHeight / 2 - 6,
            ColorUtils.rgba(140, 140, 155, 255)
         );
      }

      Font hintFont = Fonts.getFont("sf_regular", 12);
      String hint = this.setting.isEmptyMeaningNone() ? "Click = toggle  |  ESC = back" : "Click = toggle  |  empty = all allowed  |  ESC = back";
      hintFont.drawString(
         matrices,
         hint,
         this.panelX + (this.panelWidth - hintFont.getWidth(hint)) / 2.0F,
         this.listY + this.listHeight + 8,
         ColorUtils.rgba(120, 120, 135, 220)
      );
      if (this.hoveredIndex >= 0 && this.hoveredIndex < this.filtered.size()) {
         this.drawTooltip(matrices, this.filtered.get(this.hoveredIndex));
      }

      super.method_25394(context, mouseX, mouseY, delta);
   }

   private void drawTooltip(class_4587 matrices, class_2248 block) {
      try {
         String name = this.blockLabel(block);
         String id = class_7923.field_41175.method_10221(block).toString();
         Font nameFont = Fonts.getFont("sf_regular", 14);
         Font idFont = Fonts.getFont("sf_regular", 12);
         float w = Math.max(nameFont.getWidth(name), idFont.getWidth(id)) + 14.0F;
         float h = nameFont.getHeight() + idFont.getHeight() + 13.0F;
         float tx = this.lastMouseX + 12.0F;
         float ty = this.lastMouseY + 12.0F;
         tx = Math.min(tx, this.field_22789 - w - 4.0F);
         ty = Math.min(ty, this.field_22790 - h - 4.0F);
         RenderUtils.drawRoundedRect(matrices, tx, ty, w, h, 5.0F, ColorUtils.rgba(14, 14, 18, 245));
         RenderUtils.drawRoundedRectOutline(matrices, tx, ty, w, h, 5.0F, 5.0F, 5.0F, 5.0F, 1.0F, ColorUtils.getThemeColor());
         nameFont.drawString(matrices, name, tx + 7.0F, ty + 6.0F, ColorUtils.rgba(235, 235, 242, 255));
         idFont.drawString(matrices, id, tx + 7.0F, ty + 6.0F + nameFont.getHeight() + 3.0F, ColorUtils.rgba(140, 140, 155, 255));
      } catch (Throwable var11) {
      }
   }

   private void pillButton(class_4587 matrices, int x, int y, int w, String label, Font font, boolean accent) {
      boolean hovered = MathUtil.isHovered(this.lastMouseX, this.lastMouseY, x, y, w, 15.0);
      int theme = ColorUtils.getThemeColor();
      int bg = accent && hovered
         ? ColorUtils.setAlphaColor(ColorUtils.darken(theme, 0.15F), 235)
         : (hovered ? ColorUtils.rgba(52, 52, 64, 235) : ColorUtils.rgba(32, 32, 40, 210));
      RenderUtils.drawRoundedRect(matrices, x, y, w, 15.0F, 7.5F, bg);
      if (!accent && hovered) {
         RenderUtils.drawRoundedRectOutline(matrices, x, y, w, 15.0F, 7.5F, 7.5F, 7.5F, 7.5F, 1.0F, ColorUtils.setAlphaColor(theme, 140));
      }

      font.drawString(matrices, label, x + (w - font.getWidth(label)) / 2.0F, y + (15.0F - font.getHeight()) / 2.0F, ColorUtils.rgba(228, 228, 236, 255));
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (button == 0) {
         if (mouseX >= this.panelX && mouseX <= this.panelX + this.panelWidth && mouseY >= this.searchY && mouseY < this.searchY + 16) {
            this.typing = true;
            return true;
         }

         this.typing = false;

         for (int i = 0; i < TABS.length; i++) {
            if (MathUtil.isHovered(mouseX, mouseY, this.tabX[i], this.tabY, this.tabW[i], 15.0)) {
               this.tab = i;
               this.scrollOffset = 0.0F;
               this.refilter();
               return true;
            }
         }

         int allW = (int)Fonts.getFont("sf_regular", 14).getWidth("Select all") + 14;
         int clearW = (int)Fonts.getFont("sf_regular", 14).getWidth("Clear") + 14;
         int doneW = (int)Fonts.getFont("sf_regular", 14).getWidth("Done") + 14;
         if (MathUtil.isHovered(mouseX, mouseY, this.panelX, this.btnY, allW, 15.0)) {
            this.setting.selectAll();
            this.refilter();
            return true;
         }

         if (MathUtil.isHovered(mouseX, mouseY, this.panelX + allW + 6, this.btnY, clearW, 15.0)) {
            this.setting.clear();
            this.refilter();
            return true;
         }

         if (MathUtil.isHovered(mouseX, mouseY, this.panelX + this.panelWidth - doneW, this.btnY, doneW, 15.0)) {
            mc.method_1507(this.parent);
            return true;
         }

         if (mouseX >= this.panelX && mouseX <= this.panelX + this.panelWidth && mouseY >= this.listY && mouseY < this.listY + this.listHeight) {
            float gridX = this.panelX + 6;
            float rowY = this.listY + 4 - this.scrollOffset;
            int col = (int)((float)mouseX - gridX) / 32;
            int row = (int)(((float)mouseY - rowY) / 32.0F);
            if (col >= 0 && col < this.cols && row >= 0) {
               int index = row * this.cols + col;
               if (index >= 0 && index < this.filtered.size()) {
                  class_2248 block = this.filtered.get(index);
                  float cellX = gridX + col * 32;
                  float cellY = rowY + row * 32;
                  if (mouseX >= cellX && mouseX < cellX + 28.0F && mouseY >= cellY && mouseY < cellY + 28.0F) {
                     this.setting.toggle(block);
                     return true;
                  }
               }
            }
         }
      }

      return super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      return super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.targetScrollOffset = (float)(this.targetScrollOffset - verticalAmount * 32.0 * 1.4);
      return true;
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         if (this.typing) {
            this.typing = false;
            return true;
         } else {
            mc.method_1507(this.parent);
            return true;
         }
      } else if (this.typing && keyCode == 259) {
         if (this.searchText.length() > 0) {
            this.searchText.setLength(this.searchText.length() - 1);
            this.refilter();
         }

         return true;
      } else if (this.typing && (keyCode == 86 || keyCode == 118) && (modifiers & 2) != 0) {
         try {
            String clipboard = GLFW.glfwGetClipboardString(mc.method_22683().method_4490());
            if (clipboard != null) {
               this.searchText.append(clipboard.trim().toLowerCase());
               this.refilter();
            }
         } catch (Exception var5) {
         }

         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public boolean method_25400(char chr, int modifiers) {
      if (this.typing && Character.isDefined(chr)) {
         this.searchText.append(Character.toLowerCase(chr));
         this.refilter();
         return true;
      } else {
         return super.method_25400(chr, modifiers);
      }
   }

   private void drawFill(class_332 context, int x, int y, int w, int h, int color) {
      context.method_25294(x, y, x + w, y + h, color);
   }
}
