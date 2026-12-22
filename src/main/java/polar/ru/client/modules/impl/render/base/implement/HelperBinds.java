package polar.ru.client.modules.impl.render.base.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.input.KeyBoardUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.impl.misc.ServerHelper;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class HelperBinds extends InterfaceProcessing {
   private final AnimationUtils widthAnimation = new AnimationUtils(80.0F, 10.5F, Easings.QUAD_OUT);

   public HelperBinds(Draggable draggable) {
      super(draggable);
   }

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      List binds = this.getVisibleBinds();
      if (binds.isEmpty()) {
         this.widthAnimation.update(0.0F);
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         this.DefaultStyle(eventRender, binds);
         super.onRender(eventRender);
      }
   }

   private List<ServerHelper.HelperBind> getVisibleBinds() {
      ServerHelper serverHelper = ServerHelper.INSTANCE;
      List binds = new ArrayList();
      if (serverHelper != null && serverHelper.isEnable()) {
         for (ServerHelper.HelperBind bind : serverHelper.getActiveHelperBinds()) {
            if (bind.bind().getKey() != -1) {
               binds.add(bind);
            }
         }

         return binds;
      } else {
         return binds;
      }
   }

   private void DefaultStyle(EventRender.Default eventRender, List<ServerHelper.HelperBind> binds) {
      class_4587 matrices = eventRender.getContext().method_51448();
      float x = this.draggable.getX();
      float y = this.draggable.getY();
      int colorTheme = this.getThemeColor();
      int fontSize = 13;
      Font keyFont = this.issue(fontSize);
      float height = 19.0F;
      float itemSize = 9.8F;
      float itemScale = 0.61F;
      float fontGap = 2.8F;
      float cellGap = 5.0F;
      float sidePadding = 6.0F;
      float width = this.getCompactWidth(binds, keyFont, itemSize, fontGap, cellGap, sidePadding, 60.0F);
      this.widthAnimation.update(width);
      float animatedWidth = this.widthAnimation.getValue();
      this.drawDefaultPanel(matrices, x, y, animatedWidth, height, colorTheme);
      if (binds.isEmpty()) {
         this.issue(12).draw(matrices, "Helper", x + 5.0F, y + 6.0F, ColorUtils.rgba(255, 255, 255, 230));
         this.draggable.setWidth(animatedWidth);
         this.draggable.setHeight(height);
      } else {
         this.drawCompactBinds(eventRender.getContext(), binds, keyFont, x, y, height, itemSize, itemScale, fontGap, cellGap, sidePadding, 8.2F);
         this.draggable.setWidth(animatedWidth);
         this.draggable.setHeight(height);
      }
   }

   private float getCompactWidth(
      List<ServerHelper.HelperBind> binds, Font keyFont, float itemSize, float fontGap, float cellGap, float sidePadding, float emptyWidth
   ) {
      if (binds.isEmpty()) {
         return emptyWidth;
      }

      float width = sidePadding * 2.0F;

      for (int i = 0; i < binds.size(); i++) {
         String keyName = KeyBoardUtils.getBindName(binds.get(i).bind().getKey());
         width += itemSize + fontGap + keyFont.getWidth(keyName);
         if (i < binds.size() - 1) {
            width += cellGap;
         }
      }

      return width;
   }

   private void drawCompactBinds(
      class_332 context,
      List<ServerHelper.HelperBind> binds,
      Font keyFont,
      float x,
      float y,
      float height,
      float itemSize,
      float itemScale,
      float fontGap,
      float cellGap,
      float sidePadding,
      float textOffsetY
   ) {
      class_4587 matrices = context.method_51448();
      float offsetX = x + sidePadding;
      float itemY = y + (height - itemSize) * 0.5F;
      float textY = y + textOffsetY;

      for (int i = 0; i < binds.size(); i++) {
         ServerHelper.HelperBind bind = binds.get(i);
         String keyName = KeyBoardUtils.getBindName(bind.bind().getKey());
         this.drawItemIcon(context, new class_1799(bind.item()), offsetX, itemY, itemScale);
         keyFont.draw(matrices, keyName, offsetX + itemSize + fontGap, textY, ColorUtils.rgba(255, 255, 255, 240));
         offsetX += itemSize + fontGap + keyFont.getWidth(keyName);
         if (i < binds.size() - 1) {
            offsetX += cellGap;
         }
      }
   }

   private void drawItemIcon(class_332 context, class_1799 stack, float x, float y, float scale) {
      class_4587 matrices = context.method_51448();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      matrices.method_22903();
      matrices.method_46416(x, y, 0.0F);
      matrices.method_22905(scale, scale, 1.0F);
      context.method_51427(stack, 0, 0);
      matrices.method_22909();
      RenderSystem.depthMask(false);
      RenderSystem.disableDepthTest();
   }

   private void drawDefaultPanel(class_4587 matrices, float x, float y, float width, float height, int colorTheme) {
      RenderUtils.drawDefaultHudThemedPanel(matrices, x, y, width, height, 4.0F, 4.0F, colorTheme);
      if (this.isUnusualRectType()) {
         RenderUtils.drawHudSquarePattern(matrices, x, y, width, height, colorTheme);
      }
   }

   private int getThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }
}
