package polar.ru.client.ui.clickgui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1041;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public class ClickGuiState {
   public boolean menuOpen;
   private static final Map<Character, Character> RU_TO_EN = new HashMap<>();
   private final Map<Module, Float> dotsRotation = new HashMap<>();
   private final Map<Module, AnimationUtils> moduleOpenAnimation = new HashMap<>();
   private final Map<BooleanSetting, AnimationUtils> booleanBackgroundAnimation = new HashMap<>();
   private final Map<BooleanSetting, AnimationUtils> booleanCircleAnimation = new HashMap<>();
   private final Map<FloatSetting, AnimationUtils> sliderAnimation = new HashMap<>();
   private final Map<FloatSetting, Double> sliderDragMouseX = new HashMap<>();
   private final Map<FloatSetting, Double> sliderDragRemainder = new HashMap<>();
   private final Map<String, AnimationUtils> modeAnimation = new HashMap<>();
   private final Map<String, AnimationUtils> listAnimation = new HashMap<>();
   private final Map<String, AnimationUtils> bindAnimation = new HashMap<>();
   private final Map<String, AnimationUtils> textHoverAnimation = new HashMap<>();
   private final Map<String, Float> textScrollPhase = new HashMap<>();
   private final Map<String, Boolean> textScrollFinishing = new HashMap<>();
   private final Map<String, Boolean> textScrollHovered = new HashMap<>();
   private final Map<Module.ModuleCategory, Float> categoryScrollTarget = new EnumMap<>(Module.ModuleCategory.class);
   private final Map<Module.ModuleCategory, AnimationUtils> categoryScrollAnimation = new EnumMap<>(Module.ModuleCategory.class);
   private final Map<Module.ModuleCategory, List<Module>> modulesByCategory = new EnumMap<>(Module.ModuleCategory.class);
   private final List<Module> allModules = new ArrayList<>();
   private Module.ModuleCategory selectedCategory = Module.ModuleCategory.COMBAT;
   private float searchScrollTarget;
   private AnimationUtils searchScrollAnimation = new AnimationUtils(0.0F, 4.5F, Easings.SINE_IN_OUT);
   private float x;
   private float y;
   private BindSetting bindingSetting;
   private TextSetting editingTextSetting;
   private Module bindingModule;
   private float renderOffsetY;
   private boolean searchActive;
   private String searchText = "";
   private String undoSearchText = "";
   private int searchCursor = 0;
   private int searchSelectionAnchor = 0;
   private int searchSelectionCursor = 0;
   private boolean searchDragging;
   private final Set<String> favorites = new LinkedHashSet<>();
   private boolean favoritesLoaded;

   public ClickGuiState() {
      this.refreshModules();
   }

   public void refreshModules() {
      this.allModules.clear();
      this.allModules.addAll(ModuleClass.INSTANCE.getObject().stream().filter(module -> !"AutoForest".equals(module.getName())).toList());

      for (Module.ModuleCategory category : Module.ModuleCategory.values()) {
         this.modulesByCategory.put(category, this.allModules.stream().filter(module -> module.getCategory() == category).toList());
         this.categoryScrollTarget.putIfAbsent(category, 0.0F);
         this.categoryScrollAnimation.putIfAbsent(category, new AnimationUtils(0.0F, 4.5F, Easings.SINE_IN_OUT));
      }
   }

   public void updatePosition(class_1041 window) {
      this.x = ClickGuiLayout.getGuiX(window);
      this.y = ClickGuiLayout.getGuiY(window);
   }

   public Module.ModuleCategory getSelectedCategory() {
      return this.selectedCategory;
   }

   public void setSelectedCategory(Module.ModuleCategory category) {
      if (category != null) {
         this.selectedCategory = category;
      }
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public float getRenderOffsetY() {
      return this.renderOffsetY;
   }

   public void setRenderOffsetY(float renderOffsetY) {
      this.renderOffsetY = renderOffsetY;
   }

   public List<Module> getModules(Module.ModuleCategory category) {
      List<Module> modules = this.modulesByCategory.getOrDefault(category, List.of());
      if (this.searchText.isBlank()) {
         return modules;
      }

      String query = this.searchText.toLowerCase(Locale.ROOT);
      return modules.stream().filter(module -> ClickGuiNames.matches(module, query)).toList();
   }

   public List<Module> getAllModules() {
      return this.allModules;
   }

   public List<Module> getGridModules(Module.ModuleCategory category) {
      List<Module> modules = this.getModules(category);
      List<Module> sorted = new ArrayList<>(modules);
      sorted.sort((a, b) -> {
         boolean fa = this.isFavorite(a);
         boolean fb = this.isFavorite(b);
         if (fa != fb) {
            return fa ? -1 : 1;
         } else {
            return ClickGuiNames.displayName(a).compareToIgnoreCase(ClickGuiNames.displayName(b));
         }
      });
      return sorted;
   }

   private Path favoritesPath() {
      try {
         return FabricLoader.getInstance().getGameDir().resolve("Lumenium").resolve("clickgui_favorites.txt");
      } catch (Throwable ignored) {
         return null;
      }
   }

   private void ensureFavoritesLoaded() {
      if (!this.favoritesLoaded) {
         this.favoritesLoaded = true;

         try {
            Path path = this.favoritesPath();
            if (path != null && Files.isRegularFile(path)) {
               for (String line : Files.readAllLines(path)) {
                  String name = line.trim();
                  if (!name.isEmpty()) {
                     this.favorites.add(name);
                  }
               }
            }
         } catch (Throwable var5) {
         }
      }
   }

   public boolean isFavorite(Module module) {
      this.ensureFavoritesLoaded();
      return module != null && this.favorites.contains(module.getName());
   }

   public void toggleFavorite(Module module) {
      this.ensureFavoritesLoaded();
      if (module != null) {
         if (!this.favorites.remove(module.getName())) {
            this.favorites.add(module.getName());
         }

         try {
            Path path = this.favoritesPath();
            if (path != null) {
               Files.createDirectories(path.getParent());
               Files.write(path, this.favorites);
            }
         } catch (Throwable var3) {
         }
      }
   }

   public List<Module> getSearchResults() {
      if (this.searchText.isBlank()) {
         return List.of();
      }

      String query = this.searchText.toLowerCase(Locale.ROOT);
      List<Module> results = this.allModules.stream().filter(module -> ClickGuiNames.matches(module, query)).collect(Collectors.toList());
      results.sort((a, b) -> ClickGuiNames.displayName(a).compareToIgnoreCase(ClickGuiNames.displayName(b)));
      return results;
   }

   public String toEnglish(String text) {
      StringBuilder result = new StringBuilder();

      for (char c : text.toCharArray()) {
         result.append(RU_TO_EN.getOrDefault(c, c));
      }

      return result.toString();
   }

   public float getSliderPos(FloatSetting setting) {
      float delta = setting.getMax() - setting.getMin();
      return (setting.get() - setting.getMin()) / delta;
   }

   public float getSliderValue(FloatSetting setting, float posX, double mouseX, float sliderW) {
      float delta = setting.getMax() - setting.getMin();
      float clickedX = (float)mouseX - posX;
      float value = Math.max(0.0F, Math.min(1.0F, clickedX / sliderW));
      float outValue = setting.getMin() + delta * value;
      float increment = setting.getIncrement();
      outValue = Math.round(outValue / increment) * increment;
      return Math.max(setting.getMin(), Math.min(setting.getMax(), outValue));
   }

   public void beginSliderDrag(FloatSetting setting, double mouseX) {
      this.sliderDragMouseX.put(setting, mouseX);
      this.sliderDragRemainder.put(setting, 0.0);
   }

   public void endSliderDrag(FloatSetting setting) {
      this.sliderDragMouseX.remove(setting);
      this.sliderDragRemainder.remove(setting);
   }

   public float updateActiveSliderValue(FloatSetting setting, double mouseX, float sliderW) {
      double lastMouseX = this.sliderDragMouseX.getOrDefault(setting, mouseX);
      this.sliderDragMouseX.put(setting, mouseX);
      double deltaX = mouseX - lastMouseX;
      if (Math.abs(deltaX) < 1.0E-4) {
         return setting.get();
      }

      float range = setting.getMax() - setting.getMin();
      float increment = setting.getIncrement();
      if (!(range <= 0.0F) && !(increment <= 0.0F)) {
         double steps = range / increment;
         if (steps <= 0.0) {
            return setting.get();
         } else {
            double pixelsPerStep = sliderW / steps;
            if (pixelsPerStep <= 0.0) {
               return setting.get();
            } else {
               double accumulated = this.sliderDragRemainder.getOrDefault(setting, 0.0) + deltaX;
               int wholeSteps = (int)(accumulated / pixelsPerStep);
               if (wholeSteps == 0) {
                  this.sliderDragRemainder.put(setting, accumulated);
                  return setting.get();
               } else {
                  this.sliderDragRemainder.put(setting, accumulated - wholeSteps * pixelsPerStep);
                  float value = setting.get() + wholeSteps * increment;
                  value = Math.round(value / increment) * increment;
                  return Math.max(setting.getMin(), Math.min(setting.getMax(), value));
               }
            }
         }
      } else {
         return setting.get();
      }
   }

   public float getScroll(Module.ModuleCategory category) {
      AnimationUtils animation = this.categoryScrollAnimation.computeIfAbsent(category, key -> new AnimationUtils(0.0F, 4.5F, Easings.SINE_IN_OUT));
      animation.update(this.categoryScrollTarget.getOrDefault(category, 0.0F));
      return animation.getValue();
   }

   public void clampScroll(Module.ModuleCategory category, float contentHeight) {
      float totalHeight = this.getTotalModulesHeight(category);
      float maxScroll = Math.min(0.0F, contentHeight - totalHeight);
      float currentTarget = this.categoryScrollTarget.getOrDefault(category, 0.0F);
      if (currentTarget < maxScroll || currentTarget > 0.0F) {
         this.categoryScrollTarget.put(category, Math.max(maxScroll, Math.min(0.0F, currentTarget)));
      }
   }

   public void addScroll(Module.ModuleCategory category, double verticalAmount, float contentHeight) {
      float totalHeight = this.getTotalModulesHeight(category);
      float maxScroll = Math.min(0.0F, contentHeight - totalHeight);
      float currentTarget = this.categoryScrollTarget.getOrDefault(category, 0.0F);
      float newTarget = currentTarget + (float)(verticalAmount * 20.0);
      this.categoryScrollTarget.put(category, Math.max(maxScroll, Math.min(0.0F, newTarget)));
   }

   public float getTotalGridHeight(List<Module> modules) {
      float[] columns = new float[]{0.0F, 0.0F};
      float cardW = ClickGuiLayout.getCardW();

      for (int i = 0; i < modules.size(); i++) {
         Module module = modules.get(i);
         float height = ClickGuiLayout.getModuleHeight(module, this.getOpenProgress(module), cardW);
         columns[i % 2] = columns[i % 2] + (height + 8.0F);
      }

      return Math.max(columns[0], columns[1]);
   }

   public float getTotalModulesHeight(Module.ModuleCategory category) {
      return this.getTotalGridHeight(this.getGridModules(category));
   }

   public float getSearchScroll() {
      this.searchScrollAnimation.update(this.searchScrollTarget);
      return this.searchScrollAnimation.getValue();
   }

   public void clampSearchScroll(float contentHeight) {
      float totalHeight = this.getTotalGridHeight(this.getSearchResults());
      float maxScroll = Math.min(0.0F, contentHeight - totalHeight);
      if (this.searchScrollTarget < maxScroll || this.searchScrollTarget > 0.0F) {
         this.searchScrollTarget = Math.max(maxScroll, Math.min(0.0F, this.searchScrollTarget));
      }
   }

   public void addSearchScroll(double verticalAmount, float contentHeight) {
      float totalHeight = this.getTotalGridHeight(this.getSearchResults());
      float maxScroll = Math.min(0.0F, contentHeight - totalHeight);
      float newTarget = this.searchScrollTarget + (float)(verticalAmount * 20.0);
      this.searchScrollTarget = Math.max(maxScroll, Math.min(0.0F, newTarget));
   }

   public boolean isSliderDragActive() {
      return !this.sliderDragMouseX.isEmpty();
   }

   public float getOpenProgress(Module module) {
      AnimationUtils animation = this.moduleOpenAnimation
         .computeIfAbsent(module, key -> new AnimationUtils(module.isOpen() ? 1.0F : 0.0F, 6.0F, Easings.SINE_IN_OUT));
      animation.update(module.isOpen() ? 1.0F : 0.0F);
      return animation.getValue();
   }

   public float updateDotsRotation(Module module, float targetAngle) {
      float currentAngle = this.dotsRotation.getOrDefault(module, targetAngle);
      currentAngle += (targetAngle - currentAngle) * 0.06F;
      if (Math.abs(targetAngle - currentAngle) < 0.001F) {
         currentAngle = targetAngle;
      }

      this.dotsRotation.put(module, currentAngle);
      return currentAngle;
   }

   public AnimationUtils getBooleanBackgroundAnimation(BooleanSetting setting) {
      return this.booleanBackgroundAnimation.computeIfAbsent(setting, key -> new AnimationUtils(setting.isState() ? 1.0F : 0.0F, 6.5F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getBooleanCircleAnimation(BooleanSetting setting) {
      return this.booleanCircleAnimation.computeIfAbsent(setting, key -> new AnimationUtils(setting.isState() ? 1.0F : 0.0F, 5.0F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getSliderAnimation(FloatSetting setting) {
      return this.sliderAnimation.computeIfAbsent(setting, key -> new AnimationUtils(this.getSliderPos(setting), 6.8F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getModeAnimation(String key, boolean selected) {
      return this.modeAnimation.computeIfAbsent(key, unused -> new AnimationUtils(selected ? 1.0F : 0.0F, 5.5F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getListAnimation(String key, boolean selected) {
      return this.listAnimation.computeIfAbsent(key, unused -> new AnimationUtils(selected ? 1.0F : 0.0F, 5.5F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getBindAnimation(String key, boolean binding) {
      return this.bindAnimation.computeIfAbsent(key, unused -> new AnimationUtils(binding ? 1.0F : 0.0F, 5.5F, Easings.SINE_IN_OUT));
   }

   public AnimationUtils getTextHoverAnimation(String key, boolean hovered) {
      return this.textHoverAnimation.computeIfAbsent(key, unused -> new AnimationUtils(hovered ? 1.0F : 0.0F, 5.0F, Easings.SINE_IN_OUT));
   }

   public float advanceTextScrollPhase(String key, boolean hovered) {
      float phase = this.textScrollPhase.getOrDefault(key, 0.0F);
      boolean wasHovered = this.textScrollHovered.getOrDefault(key, false);
      boolean finishing = this.textScrollFinishing.getOrDefault(key, false);
      if (hovered) {
         phase += 0.0025F;
         if (phase > 1.0F) {
            phase--;
         }

         finishing = false;
      } else {
         if (wasHovered && phase > 0.0F) {
            finishing = true;
         }

         if (finishing) {
            phase += 0.0025F;
            if (phase >= 1.0F) {
               phase = 0.0F;
               finishing = false;
            }
         }
      }

      this.textScrollHovered.put(key, hovered);
      this.textScrollFinishing.put(key, finishing);
      this.textScrollPhase.put(key, phase);
      return phase;
   }

   public boolean isTextScrollActive(String key, boolean hovered) {
      return hovered || this.textScrollFinishing.getOrDefault(key, false);
   }

   public BindSetting getBindingSetting() {
      return this.bindingSetting;
   }

   public void setBindingSetting(BindSetting bindingSetting) {
      this.bindingSetting = bindingSetting;
   }

   public Module getBindingModule() {
      return this.bindingModule;
   }

   public void setBindingModule(Module bindingModule) {
      this.bindingModule = bindingModule;
   }

   public TextSetting getEditingTextSetting() {
      return this.editingTextSetting;
   }

   public void setEditingTextSetting(TextSetting editingTextSetting) {
      this.editingTextSetting = editingTextSetting;
   }

   public boolean isSearchActive() {
      return this.searchActive;
   }

   public void setSearchActive(boolean searchActive) {
      this.searchActive = searchActive;
   }

   public String getSearchText() {
      return this.searchText;
   }

   public void appendSearchChar(char chr) {
      if (!Character.isISOControl(chr) && (this.searchText.length() < 24 || this.hasSearchSelection())) {
         this.replaceSearchSelection(String.valueOf(chr));
      }
   }

   public void removeLastSearchChar() {
      if (this.hasSearchSelection()) {
         this.replaceSearchSelection("");
      } else if (this.searchCursor > 0) {
         this.rememberSearchUndo();
         this.searchText = this.searchText.substring(0, this.searchCursor - 1) + this.searchText.substring(this.searchCursor);
         this.searchCursor--;
         this.clearSearchSelection();
      }
   }

   public void clearSearchText() {
      this.rememberSearchUndo();
      this.searchText = "";
      this.searchCursor = 0;
      this.clearSearchSelection();
   }

   public void setSearchText(String searchText) {
      this.rememberSearchUndo();
      this.searchText = this.sanitizeSearchText(searchText);
      this.searchCursor = this.searchText.length();
      this.clearSearchSelection();
   }

   public void restoreSearchUndo() {
      String current = this.searchText;
      this.searchText = this.undoSearchText == null ? "" : this.undoSearchText;
      this.undoSearchText = current;
      this.searchCursor = this.searchText.length();
      this.clearSearchSelection();
   }

   public int getSearchCursor() {
      return this.searchCursor;
   }

   public int getSearchSelectionStart() {
      return Math.min(this.searchSelectionAnchor, this.searchSelectionCursor);
   }

   public int getSearchSelectionEnd() {
      return Math.max(this.searchSelectionAnchor, this.searchSelectionCursor);
   }

   public boolean hasSearchSelection() {
      return this.getSearchSelectionStart() != this.getSearchSelectionEnd();
   }

   public String getSelectedSearchText() {
      return !this.hasSearchSelection() ? "" : this.searchText.substring(this.getSearchSelectionStart(), this.getSearchSelectionEnd());
   }

   public void selectAllSearchText() {
      this.searchSelectionAnchor = 0;
      this.searchSelectionCursor = this.searchText.length();
      this.searchCursor = this.searchText.length();
   }

   public void setSearchCursor(int cursor, boolean keepSelection) {
      this.searchCursor = this.clampSearchIndex(cursor);
      if (keepSelection) {
         this.searchSelectionCursor = this.searchCursor;
      } else {
         this.searchSelectionAnchor = this.searchCursor;
         this.searchSelectionCursor = this.searchCursor;
      }
   }

   public void startSearchSelection(int index) {
      this.searchCursor = this.clampSearchIndex(index);
      this.searchSelectionAnchor = this.searchCursor;
      this.searchSelectionCursor = this.searchCursor;
      this.searchDragging = true;
   }

   public void updateSearchSelection(int index) {
      if (this.searchDragging) {
         this.searchCursor = this.clampSearchIndex(index);
         this.searchSelectionCursor = this.searchCursor;
      }
   }

   public void stopSearchSelection() {
      this.searchDragging = false;
   }

   public boolean isSearchDragging() {
      return this.searchDragging;
   }

   public void replaceSearchSelection(String text) {
      this.rememberSearchUndo();
      String insert = this.sanitizeSearchText(text);
      int selectionStart = this.getSearchSelectionStart();
      int selectionEnd = this.getSearchSelectionEnd();
      if (!this.hasSearchSelection()) {
         selectionStart = this.searchCursor;
         selectionEnd = this.searchCursor;
      }

      int available = Math.max(0, 24 - (this.searchText.length() - (selectionEnd - selectionStart)));
      if (insert.length() > available) {
         insert = insert.substring(0, available);
      }

      this.searchText = this.searchText.substring(0, selectionStart) + insert + this.searchText.substring(selectionEnd);
      this.searchCursor = selectionStart + insert.length();
      this.clearSearchSelection();
   }

   private void clearSearchSelection() {
      this.searchSelectionAnchor = this.searchCursor;
      this.searchSelectionCursor = this.searchCursor;
      this.searchDragging = false;
   }

   private int clampSearchIndex(int index) {
      return Math.max(0, Math.min(this.searchText.length(), index));
   }

   private void rememberSearchUndo() {
      this.undoSearchText = this.searchText;
   }

   private String sanitizeSearchText(String text) {
      if (text != null && !text.isEmpty()) {
         StringBuilder builder = new StringBuilder();

         for (int i = 0; i < text.length() && builder.length() < 24; i++) {
            char chr = text.charAt(i);
            if (!Character.isISOControl(chr)) {
               builder.append(chr);
            }
         }

         return builder.toString();
      } else {
         return "";
      }
   }

   static {
      String ru = "йцукенгшщзхъфывапролджэячсмитьбюЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ";
      String en = "qwertyuiop[]asdfghjkl;'zxcvbnm,.QWERTYUIOP[]ASDFGHJKL;'ZXCVBNM,.";
      int length = Math.min(ru.length(), en.length());

      for (int i = 0; i < length; i++) {
         RU_TO_EN.put(ru.charAt(i), en.charAt(i));
      }
   }
}
