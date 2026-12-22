package polar.ru.client.modules.impl.render.base.implement;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.HashMap;
import java.util.Map;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.input.KeyBoardUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.hud.KeybindsModule;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class KeyBinds extends InterfaceProcessing {
   private static final float BASE_MIN_WIDTH = 64.0F;
   private static final float EXTRA_WIDTH = 0.0F;
   private static final float ROW_RIGHT_MARGIN = 25.0F;
   private static final float ROW_HEIGHT = 11.0F;
   private static final float HEADER_HEIGHT = 15.0F;
   private static final float HEADER_GAP = 0.2F;
   private static final float CONTENT_PAD_TOP = 2.5F;
   private static final float CONTENT_PAD_BOTTOM = 0.8F;
   private final Map<Module, AnimationUtils> animations = new HashMap<>();
   private final AnimationUtils widthAnimation = new AnimationUtils(60.0F, 10.5F, Easings.QUAD_OUT);
   private final AnimationUtils heightAnimation = new AnimationUtils(16.0F, 10.5F, Easings.QUAD_OUT);
   private static final Map<Character, Character> RU_TO_EN = new HashMap<>();
   private final HashMap<String, String> toEnglishCache = new HashMap<>();

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   private Font icons(int size) {
      return Fonts.getFont("clickgui", size);
   }

   private MCFontRenderer divine(int size) {
      return FontBridge.ttf("divine.ttf", size);
   }

   public KeyBinds(Draggable draggable) {
      super(draggable);
   }

   private AnimationUtils getAnimation(Module module) {
      return this.animations.computeIfAbsent(module, m -> new AnimationUtils(0.0F, 10.5F, Easings.QUAD_OUT));
   }

   private String toEnglish(String text) {
      StringBuilder result = new StringBuilder();

      for (char c : text.toCharArray()) {
         result.append(RU_TO_EN.getOrDefault(c, c));
      }

      return result.toString();
   }

   private String toEnglishCached(String text) {
      String cached = this.toEnglishCache.get(text);
      if (cached == null) {
         cached = this.toEnglish(text);
         this.toEnglishCache.put(text, cached);
      }

      return cached;
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   public void DefaultStyle(EventRender.Default eventRender) {
      float baseX = this.draggable.getX();
      float y = this.draggable.getY();
      int colorTheme = this.getStableThemeColor();
      float targetWidth = 64.0F;
      int enabledCount = 0;
      boolean showInactive = KeybindsModule.INSTANCE.isShowNotActiveBinds();
      ObjectListIterator hasVisibleModules = ModuleClass.INSTANCE.getObject().iterator();

      while (hasVisibleModules.hasNext()) {
         Module module = (Module)hasVisibleModules.next();
         if (module.getKey() != -1) {
            this.getAnimation(module).update(!showInactive && !module.isEnable() ? 0.0F : 1.0F);
         }
      }

      boolean hasVisibleModulesx = false;
      ObjectListIterator var30 = ModuleClass.INSTANCE.getObject().iterator();

      while (var30.hasNext()) {
         Module module = (Module)var30.next();
         if (module.getKey() != -1 && this.getAnimation(module).getValue() > 0.01F) {
            hasVisibleModulesx = true;
            break;
         }
      }

      if (!hasVisibleModulesx) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         var30 = ModuleClass.INSTANCE.getObject().iterator();

         while (var30.hasNext()) {
            Module module = (Module)var30.next();
            if (module.getKey() != -1 && (showInactive || module.isEnable())) {
               enabledCount++;
               String keyName = this.toEnglishCached(KeyBoardUtils.getKeyName(module.getKey()));
               Font iconFont = this.icons(11);
               float iconWidth = iconFont != null ? iconFont.getWidth(module.getCategory().getIcons()) : 0.0F;
               float moduleWidth = iconWidth + 4.0F + this.issue(12).getWidth(module.getDisplayName()) + this.issue(10).getWidth(keyName) + 25.0F;
               if (moduleWidth > targetWidth) {
                  targetWidth = moduleWidth;
               }
            }
         }

         float targetHeight = 17.7F + enabledCount * 11.0F + 0.8F;
         this.widthAnimation.update(targetWidth);
         this.heightAnimation.update(targetHeight);
         float width = this.widthAnimation.getValue() + 0.0F;
         float height = this.heightAnimation.getValue();
         float rightEdge = baseX + width;
         float x = baseX;
         RenderUtils.drawDefaultHudElementRects(eventRender.getContext().method_51448(), baseX, y, width, height, colorTheme, this.isUnusualRectType());
         this.issue(14).draw(eventRender.getContext().method_51448(), "Keybinds", baseX + 5.2F, y + 6.0F, -1);
         MCFontRenderer divineIcon = this.divine(14);
         if (divineIcon != null) {
            divineIcon.drawString("l", rightEdge - 12.0F, y + 6.0F, colorTheme);
         } else {
            this.icons(14).draw(eventRender.getContext().method_51448(), "l", rightEdge - 12.0F, y + 3.6F, colorTheme);
         }

         float offsetY = 17.7F;
         ObjectListIterator var15 = ModuleClass.INSTANCE.getObject().iterator();

         while (var15.hasNext()) {
            Module module = (Module)var15.next();
            if (module.getKey() != -1) {
               AnimationUtils anim = this.getAnimation(module);
               float animValue = anim.getValue();
               if (!(animValue <= 0.01F)) {
                  ScissorUtils.push();
                  ScissorUtils.setFromComponentCoordinates(x, y, width, height);
                  String keyName = this.toEnglishCached(KeyBoardUtils.getBindName(module.getKey()));
                  float keyBoxWidth = Math.max(this.issue(10).getStringWidth(keyName) + 4.0F, 9.0F);
                  boolean active = module.isEnable();
                  int alpha = (int)((active ? 255.0F : 125.0F) * animValue);
                  int textColor = active ? ColorUtils.rgba(255, 255, 255, alpha) : ColorUtils.rgba(150, 150, 150, alpha);
                  int keyColor = active ? colorTheme : ColorUtils.rgba(120, 120, 125, alpha);
                  Font iconFont = this.icons(13);
                  this.issue(13).draw(eventRender.getContext().method_51448(), module.getDisplayName(), x + 5.2F, y + offsetY + 1.0F, textColor);
                  float keyBoxX = rightEdge - keyBoxWidth - 5.0F;
                  if (iconFont != null) {
                     String categoryIcon = module.getCategory().getIcons();
                     float iconX = keyBoxX - iconFont.getWidth(categoryIcon) - 2.0F;
                     float boxX = iconX - 1.0F;
                     float boxW = keyBoxX + keyBoxWidth - boxX + 1.0F;
                     RenderUtils.drawBlur(
                        eventRender.getContext().method_51448(),
                        boxX - 0.25F,
                        y + offsetY - 2.4F,
                        boxW + 0.5F,
                        9.5F,
                        1.5F,
                        5.0F,
                        ColorUtils.rgba(255, 255, 255, 255)
                     );
                     RenderUtils.drawBlur(
                        eventRender.getContext().method_51448(), boxX - 0.25F, y + offsetY - 2.4F, boxW + 0.5F, 9.5F, 1.5F, 5.0F, ColorUtils.rgba(0, 0, 0, 180)
                     );
                     iconFont.draw(eventRender.getContext().method_51448(), categoryIcon, iconX, y + offsetY + 0.8F, keyColor);
                  }

                  this.issue(12)
                     .drawCenteredString(eventRender.getContext().method_51448(), keyName, keyBoxX + keyBoxWidth / 2.0F, y + offsetY + 1.5F, keyColor);
                  offsetY += 11.0F * animValue;
                  ScissorUtils.pop();
                  ScissorUtils.unset();
               }
            }
         }

         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }

   private int getStableThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   static {
      String ru = "йцукенгшщзхъфывапролджэячсмитьбюЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ";
      String en = "qwertyuiop[]asdfghjkl;'zxcvbnm,.QWERTYUIOP[]ASDFGHJKL;'ZXCVBNM,.";

      for (int i = 0; i < ru.length(); i++) {
         RU_TO_EN.put(ru.charAt(i), en.charAt(i));
      }
   }
}
