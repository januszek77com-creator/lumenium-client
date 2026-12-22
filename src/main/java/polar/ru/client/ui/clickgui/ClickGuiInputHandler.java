package polar.ru.client.ui.clickgui;

import java.util.List;
import net.minecraft.class_1041;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.utils.input.KeyBoardUtils;
import polar.ru.api.utils.math.HoveringUtils;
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
import polar.ru.client.ui.BlockPickerScreen;

public class ClickGuiInputHandler implements QClient {
   private final ClickGuiState state;
   private final ClickGuiThemeSelector themeSelector;
   private final ClickGuiConfigPanel configPanel;
   private final ClickGuiAiPanel aiPanel;
   private boolean dragScrollActive;
   private double dragLastY;
   private double dragAccum;

   public ClickGuiInputHandler(ClickGuiState state, ClickGuiThemeSelector themeSelector, ClickGuiConfigPanel configPanel, ClickGuiAiPanel aiPanel) {
      this.state = state;
      this.themeSelector = themeSelector;
      this.configPanel = configPanel;
      this.aiPanel = aiPanel;
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button, class_1041 window) {
      if (window == null) {
         return false;
      }

      float x = this.state.getX();
      float y = this.state.getY() + this.state.getRenderOffsetY();
      if (this.state.getBindingModule() != null && button >= 2) {
         this.state.getBindingModule().setKey(KeyBoardUtils.createMouseBind(button));
         this.state.setBindingModule(null);
         return true;
      }

      if (this.state.getBindingSetting() != null && button >= 2) {
         this.state.getBindingSetting().setKey(KeyBoardUtils.createMouseBind(button));
         this.state.setBindingSetting(null);
         return true;
      }

      this.state.setEditingTextSetting(null);
      if (this.state.menuOpen && this.handleMenuClick(mouseX, mouseY, button, x, y, window)) {
         return true;
      }

      if (button == 0 && ClickGuiLayout.isGearHovered(mouseX, mouseY, x, y)) {
         this.state.menuOpen = !this.state.menuOpen;
         return true;
      }

      this.state.menuOpen = false;
      if (this.themeSelector.isVisible()
         && this.themeSelector.handleClick(window, mouseX, mouseY, button, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y))) {
         return true;
      }

      if (this.configPanel.isVisible()
         && this.configPanel.handleClick(window, mouseX, mouseY, button, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y))) {
         return true;
      }

      if (this.aiPanel.isActive(this.state)
         && this.aiPanel.handleClick(window, mouseX, mouseY, button, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y))) {
         return true;
      }

      boolean consumed = button == 0 && this.handleSidebarClick(mouseX, mouseY, x, y);
      if (!consumed) {
         consumed = this.handleGridClick(mouseX, mouseY, button, x, y);
      }

      if (button == 0
         && !this.themeSelector.isVisible()
         && !this.configPanel.isVisible()
         && !this.aiPanel.isActive(this.state)
         && !this.state.isSliderDragActive()
         && HoveringUtils.isHovered(
            mouseX, mouseY, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y), ClickGuiLayout.getContentW(), ClickGuiLayout.getContentH()
         )) {
         this.dragScrollActive = true;
         this.dragLastY = mouseY;
         this.dragAccum = 0.0;
      }

      return consumed;
   }

   private boolean handleSidebarClick(double mouseX, double mouseY, float x, float y) {
      float searchX = ClickGuiLayout.getSearchBoxX(x);
      float searchY = ClickGuiLayout.getSearchBoxY(y);
      if (HoveringUtils.isHovered(mouseX, mouseY, searchX, searchY, 126.0, 22.0)) {
         this.state.setEditingTextSetting(null);
         this.state.setSearchActive(true);
         this.state.startSearchSelection(this.getSearchIndexAt(mouseX, searchX));
         this.themeSelector.setVisible(false);
         this.configPanel.setVisible(false);
         return true;
      }

      for (int i = 0; i < ClickGuiLayout.SIDEBAR_ORDER.size(); i++) {
         Module.ModuleCategory category = ClickGuiLayout.SIDEBAR_ORDER.get(i);
         float rowX = x + 8.0F;
         float rowY = ClickGuiLayout.getRowY(y, i);
         if (HoveringUtils.isHovered(mouseX, mouseY, rowX, rowY, 130.0, 21.0)) {
            this.state.setSelectedCategory(category);
            this.state.setSearchActive(false);
            this.state.stopSearchSelection();
            this.themeSelector.setVisible(false);
            this.configPanel.setVisible(false);
            return true;
         }
      }

      return false;
   }

   private boolean handleMenuClick(double mouseX, double mouseY, int button, float x, float y, class_1041 window) {
      float menuX = x + ClickGuiLayout.PROFILE_X;
      float menuY = ClickGuiLayout.getMenuY(y, window.method_4502());
      if (!HoveringUtils.isHovered(mouseX, mouseY, menuX, menuY, ClickGuiLayout.MENU_W, ClickGuiLayout.MENU_H)) {
         return false;
      }

      int row = (int)((mouseY - menuY - 4.0F) / ClickGuiLayout.MENU_ROW_H);
      if (button == 0 && row == 0) {
         this.themeSelector.toggle();
         this.configPanel.setVisible(false);
         this.state.menuOpen = false;
      } else if (button == 0 && row == 1) {
         this.configPanel.toggle();
         this.themeSelector.setVisible(false);
         this.state.menuOpen = false;
      } else if (button == 0 && row == 2) {
         polar.INSTANCE.localizationStorage.cycleLanguage();
      }

      return true;
   }

   private boolean handleGridClick(double mouseX, double mouseY, int button, float x, float y) {
      if (!this.themeSelector.isVisible() && !this.configPanel.isVisible()) {
         float contentX = ClickGuiLayout.getContentX(x);
         float contentY = ClickGuiLayout.getContentY(y);
         float contentH = ClickGuiLayout.getContentH();
         float contentW = ClickGuiLayout.getContentW();
         if (!HoveringUtils.isHovered(mouseX, mouseY, contentX, contentY, contentW, contentH)) {
            return false;
         }

         float cardW = ClickGuiLayout.getCardW();
         boolean searching = !this.state.getSearchText().isBlank();
         List<Module> modules = searching ? this.state.getSearchResults() : this.state.getGridModules(this.state.getSelectedCategory());
         float scroll = searching ? this.state.getSearchScroll() : this.state.getScroll(this.state.getSelectedCategory());
         float[] columnY = new float[]{contentY + scroll, contentY + scroll};

         for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % 2;
            float cardX = ClickGuiLayout.getColX(contentX, col);
            float cardY = columnY[col];
            float openProgress = this.state.getOpenProgress(module);
            float cardHeight = ClickGuiLayout.getModuleHeight(module, openProgress, cardW);
            if (cardY + cardHeight >= contentY && cardY <= contentY + contentH) {
               boolean headerHovered = HoveringUtils.isHovered(mouseX, mouseY, cardX, cardY, cardW, 30.0);
               if (headerHovered) {
                  double starDx = mouseX - ClickGuiLayout.getStarX(cardX, cardW);
                  double starDy = mouseY - ClickGuiLayout.getStarY(cardY);
                  if (button == 0 && starDx * starDx + starDy * starDy <= 64.0) {
                     this.state.toggleFavorite(module);
                     return true;
                  }

                  if (button == 0) {
                     module.toggle();
                     return true;
                  }

                  if (button == 1) {
                     module.setOpen(!module.isOpen());
                     if (!searching) {
                        this.state.clampScroll(this.state.getSelectedCategory(), contentH);
                     } else {
                        this.state.clampSearchScroll(contentH);
                     }

                     return true;
                  }

                  if (button == 2) {
                     this.state.setBindingModule(module);
                     return true;
                  }
               }

               if (module.isOpen() && openProgress > 0.1F) {
                  List<Setting> settings = module.getSettings();
                  if (settings != null && this.handleSettingClick(mouseX, mouseY, button, cardX, cardY, cardW, settings)) {
                     return true;
                  }
               }
            }

            columnY[col] = cardY + cardHeight + 8.0F;
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean mouseReleased(int button) {
      this.dragScrollActive = false;
      this.dragAccum = 0.0;
      this.state.stopSearchSelection();
      if (button == 0) {
         for (Module module : this.state.getAllModules()) {
            List<Setting> settings = module.getSettings();
            if (settings != null) {
               for (Setting setting : settings) {
                  if (setting instanceof FloatSetting floatSetting) {
                     floatSetting.setActive(false);
                     this.state.endSliderDrag(floatSetting);
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button) {
      if (button == 0 && this.state.isSearchActive() && this.state.isSearchDragging()) {
         float searchX = ClickGuiLayout.getSearchBoxX(this.state.getX());
         this.state.updateSearchSelection(this.getSearchIndexAt(mouseX, searchX));
         return true;
      }

      if (button == 0 && this.dragScrollActive && !this.state.isSliderDragActive()) {
         double delta = this.dragLastY - mouseY;
         this.dragLastY = mouseY;
         if (delta != 0.0) {
            this.dragAccum = this.dragAccum + Math.abs(delta);
            if (this.dragAccum >= 6.0) {
               float contentH = ClickGuiLayout.getContentH();
               if (!this.state.getSearchText().isBlank()) {
                  this.state.addSearchScroll(delta / 10.0, contentH);
               } else {
                  this.state.addScroll(this.state.getSelectedCategory(), delta / 10.0, contentH);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
      float x = this.state.getX();
      float y = this.state.getY() + this.state.getRenderOffsetY();
      if (this.configPanel.isVisible()
         && this.configPanel.handleScroll(mouseX, mouseY, verticalAmount, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y))) {
         return true;
      }

      if (this.aiPanel.isActive(this.state)
         && this.aiPanel.handleScroll(mouseX, mouseY, verticalAmount, ClickGuiLayout.getContentX(x), ClickGuiLayout.getContentY(y))) {
         return true;
      }

      float contentX = ClickGuiLayout.getContentX(x);
      float contentY = ClickGuiLayout.getContentY(y);
      float contentH = ClickGuiLayout.getContentH();
      float contentW = ClickGuiLayout.getContentW();
      if (HoveringUtils.isHovered(mouseX, mouseY, contentX, contentY, contentW, contentH)) {
         if (!this.state.getSearchText().isBlank()) {
            this.state.addSearchScroll(verticalAmount, contentH);
         } else {
            this.state.addScroll(this.state.getSelectedCategory(), verticalAmount, contentH);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(int keyCode, int modifiers) {
      if (this.aiPanel.isActive(this.state) && this.aiPanel.keyPressed(keyCode)) {
         return true;
      }

      if (this.configPanel.isNaming()) {
         return this.configPanel.keyPressed(keyCode);
      }

      if (this.state.getEditingTextSetting() != null) {
         TextSetting textSetting = this.state.getEditingTextSetting();
         if (keyCode == 256 || keyCode == 257 || keyCode == 335) {
            this.state.setEditingTextSetting(null);
            return true;
         }

         if (keyCode == 259) {
            String current = textSetting.get();
            if (current != null && !current.isEmpty()) {
               textSetting.setText(current.substring(0, current.length() - 1));
            }

            return true;
         } else {
            return true;
         }
      } else {
         if (this.state.isSearchActive()) {
            if ((modifiers & 2) != 0) {
               if (keyCode == 65) {
                  this.state.selectAllSearchText();
                  return true;
               }

               if (keyCode == 67) {
                  if (this.state.hasSearchSelection() && mc != null && mc.field_1774 != null) {
                     mc.field_1774.method_1455(this.state.getSelectedSearchText());
                  }

                  return true;
               }

               if (keyCode == 86) {
                  if (mc != null && mc.field_1774 != null) {
                     this.state.replaceSearchSelection(mc.field_1774.method_1460());
                  }

                  return true;
               }

               if (keyCode == 90) {
                  this.state.restoreSearchUndo();
                  return true;
               }
            }

            if (keyCode == 256 || keyCode == 257 || keyCode == 335) {
               this.state.setSearchActive(false);
               return true;
            }

            if (keyCode == 259) {
               this.state.removeLastSearchChar();
               return true;
            }

            if (keyCode == 261) {
               this.state.clearSearchText();
               return true;
            }

            if (keyCode == 263) {
               this.state.setSearchCursor(this.state.getSearchCursor() - 1, (modifiers & 1) != 0);
               return true;
            }

            if (keyCode == 262) {
               this.state.setSearchCursor(this.state.getSearchCursor() + 1, (modifiers & 1) != 0);
               return true;
            }
         }

         if (this.state.getBindingModule() != null) {
            if (keyCode == 256) {
               this.state.setBindingModule(null);
            } else if (keyCode != 261 && keyCode != 259) {
               this.state.getBindingModule().setKey(keyCode);
               this.state.setBindingModule(null);
            } else {
               this.state.getBindingModule().setKey(-1);
               this.state.setBindingModule(null);
            }

            return true;
         } else {
            if (this.state.getBindingSetting() == null) {
               return false;
            }

            if (keyCode == 256) {
               this.state.setBindingSetting(null);
            } else if (keyCode != 261 && keyCode != 259) {
               this.state.getBindingSetting().setKey(keyCode);
               this.state.setBindingSetting(null);
            } else {
               this.state.getBindingSetting().setKey(-1);
               this.state.setBindingSetting(null);
            }

            return true;
         }
      }
   }

   public boolean charTyped(char chr) {
      if (this.aiPanel.isActive(this.state) && this.aiPanel.charTyped(chr)) {
         return true;
      }

      if (this.state.getEditingTextSetting() != null) {
         if (!Character.isISOControl(chr)) {
            TextSetting textSetting = this.state.getEditingTextSetting();
            textSetting.setText(textSetting.get() + chr);
         }

         return true;
      } else {
         if (this.configPanel.isNaming()) {
            return this.configPanel.charTyped(chr);
         }

         if (!this.state.isSearchActive()) {
            return false;
         }

         this.state.appendSearchChar(chr);
         return true;
      }
   }

   private int getSearchIndexAt(double mouseX, float searchX) {
      String text = this.state.getSearchText();
      float textX = searchX + 12.0F;
      float localX = (float)mouseX - textX;
      if (!(localX <= 0.0F) && !text.isEmpty()) {
         for (int i = 1; i <= text.length(); i++) {
            float previousWidth = this.issue(13).getWidth(text.substring(0, i - 1));
            float currentWidth = this.issue(13).getWidth(text.substring(0, i));
            float midpoint = previousWidth + (currentWidth - previousWidth) * 0.5F;
            if (localX < midpoint) {
               return i - 1;
            }
         }

         return text.length();
      } else {
         return 0;
      }
   }

   private boolean handleSettingClick(double mouseX, double mouseY, int button, float cardX, float cardY, float cardW, List<Setting> settings) {
      float left = ClickGuiLayout.getSettingsLeft(cardX);
      float right = ClickGuiLayout.getSettingsRight(cardX, cardW);
      float span = right - left;
      float settingYoffset = 34.0F;
      Font chipFont = ClickGuiFonts.regular(12);

      for (Setting setting : settings) {
         if (setting != null && setting.visible()) {
            float settingY = cardY + settingYoffset + 4.0F;
            if (setting instanceof BooleanSetting booleanSetting) {
               float toggleX = left;
               float toggleY = settingY - 5.0F;
               if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, toggleX, toggleY, right - left, 9.0)) {
                  booleanSetting.setState(!booleanSetting.isState());
                  return true;
               }

               settingYoffset += 12.0F;
            } else if (setting instanceof TextSetting textSetting) {
               float boxX = right - 60.0F;
               float boxY = settingY - 5.5F;
               if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, boxX, boxY, 60.0, 9.0)) {
                  this.state.setSearchActive(false);
                  this.state.stopSearchSelection();
                  this.state.setEditingTextSetting(textSetting);
                  return true;
               }

               settingYoffset += 22.0F;
            } else if (setting instanceof BlockSelectSetting blockSelectSetting) {
               float btnX = right - 16.0F;
               float btnY = settingY - 5.0F;
               if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, btnX, btnY, 16.0, 9.0)) {
                  mc.method_1507(new BlockPickerScreen(mc.field_1755, blockSelectSetting));
                  return true;
               }

               settingYoffset += 12.0F;
            } else if (setting instanceof FloatSetting floatSetting) {
               float sliderY = settingY - 3.0F + 9.0F;
               if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, left, sliderY, span, 4.5)) {
                  floatSetting.setActive(true);
                  floatSetting.setValue(this.state.getSliderValue(floatSetting, left, mouseX, span));
                  this.state.beginSliderDrag(floatSetting, mouseX);
                  return true;
               }

               settingYoffset += 22.0F;
            } else if (setting instanceof ModeSetting modeSetting) {
               float chipX = left - 1.5F;
               float chipY = settingY + 10.0F - 0.5F;
               float chipHeight = ClickGuiLayout.getTagChipHeight();
               float availableWidth = span;
               float offsetX = 0.0F;
               float offsetY = 0.0F;

               for (String mode : modeSetting.getMods()) {
                  String translatedMode = this.translate(mode);
                  float chipWidth = (chipFont != null ? chipFont.getWidth(translatedMode) : translatedMode.length() * 6.0F) + 8.0F;
                  if (offsetX > 0.0F && offsetX + chipWidth > availableWidth) {
                     offsetX = 0.0F;
                     offsetY += 13.0F;
                  }

                  if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, chipX + offsetX, chipY + offsetY - 5.0F, chipWidth, 11.0)) {
                     modeSetting.set(mode);
                     return true;
                  }

                  offsetX += chipWidth + 2.0F;
               }

               settingYoffset += ClickGuiLayout.calculateModeSettingHeight(modeSetting, span);
            } else if (!(setting instanceof ListSetting listSetting)) {
               if (setting instanceof BindSetting bindSetting) {
                  String bindString = this.state.getBindingSetting() == bindSetting
                     ? "..."
                     : this.state.toEnglish(KeyBoardUtils.getBindName(bindSetting.getKey()));
                  float bindWidth = this.issue(12).getWidth(bindString) + 6.0F;
                  float bindX = right - bindWidth;
                  float bindY = settingY - 5.5F;
                  if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, bindX, bindY, bindWidth, 9.0)) {
                     this.state.setBindingSetting(bindSetting);
                     return true;
                  }

                  settingYoffset += 12.0F;
               }
            } else {
               float chipX = left - 1.5F;
               float chipY = settingY + 10.0F - 0.5F;
               float chipHeight = ClickGuiLayout.getTagChipHeight();
               float availableWidth = span;
               float offsetX = 0.0F;
               float offsetY = 0.0F;

               for (BooleanSetting entry : listSetting.getSettings()) {
                  if (entry.visible()) {
                     String translatedEntry = this.translate(entry.name());
                     float chipWidthx = (chipFont != null ? chipFont.getWidth(translatedEntry) : translatedEntry.length() * 6.0F) + 8.0F;
                     if (offsetX > 0.0F && offsetX + chipWidthx > availableWidth) {
                        offsetX = 0.0F;
                        offsetY += 13.0F;
                     }

                     if (button == 0 && HoveringUtils.isHovered(mouseX, mouseY, chipX + offsetX, chipY + offsetY - 5.0F, chipWidthx, 11.0)) {
                        entry.setState(!entry.isState());
                        return true;
                     }

                     offsetX += chipWidthx + 2.0F;
                  }
               }

               settingYoffset += ClickGuiLayout.calculateListSettingHeight(listSetting, span);
            }
         }
      }

      return false;
   }

   private String translate(String key) {
      return polar.INSTANCE != null && polar.INSTANCE.localizationStorage != null ? polar.INSTANCE.localizationStorage.translate(key) : key;
   }

   private Font issue(int size) {
      return ClickGuiFonts.regular(size);
   }
}
