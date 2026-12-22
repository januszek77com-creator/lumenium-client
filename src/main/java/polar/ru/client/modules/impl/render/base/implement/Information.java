package polar.ru.client.modules.impl.render.base.implement;

import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.ttf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class Information extends InterfaceProcessing {
   private final AnimationUtils pressAnimation = new AnimationUtils(0.0F, 14.0F, Easings.CUBIC_OUT);
   private boolean pressing = false;
   private long pressTime = -1L;

   public Information(Draggable draggable) {
      super(draggable);
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   private MCFontRenderer myfont(int size) {
      return Fonts.getFont("myfont.ttf", size);
   }

   public void DefaultStyle(EventRender.Default eventRender) {
      float x = this.draggable.getX();
      float y = this.draggable.getY();
      Font font = FontBridge.msdf("suisse", 13);
      Font iconFont = FontBridge.msdf("icon", 16);
      Font smallIconFont = FontBridge.msdf("icon", 15);
      int colorTheme;
      if (!polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")) {
         colorTheme = polar.INSTANCE.themeStorage.getThemes().getTheme().color[0];
      } else {
         colorTheme = ColorUtils.getThemeColor();
      }

      boolean drawSquares = this.isUnusualRectType();
      int px = (int)Math.floor(mc.field_1724.method_23317());
      int py = (int)Math.floor(mc.field_1724.method_23318());
      int pz = (int)Math.floor(mc.field_1724.method_23321());
      float height = 16.0F;
      double bps = MathUtils.calculateBPS();
      String xValue = String.valueOf(px);
      String yValue = String.valueOf(py);
      String zValue = String.valueOf(pz);
      String coordsText = xValue + "x " + yValue + "y " + zValue + "z";
      String bpsValue = this.formatTwoDecimals(bps);
      String bpsSuffix = " b/s";
      float widthbps = font.getWidth(bpsValue + bpsSuffix);
      float xbps = x + 17.0F + widthbps;
      float widthCords = font.getWidth(coordsText);
      float totalWidth = 13.0F + widthCords + widthbps + 2.0F + 13.8F;
      if (this.pressing && System.currentTimeMillis() - this.pressTime > 150L) {
         this.pressing = false;
      }

      this.pressAnimation.update(this.pressing ? 1.0F : 0.0F);
      RenderUtils.drawDefaultHudThemedPanel(eventRender.getContext().method_51448(), x, y, totalWidth, height, 5.0F, 5.0F, colorTheme);
      if (drawSquares) {
         RenderUtils.drawHudSquarePattern(eventRender.getContext().method_51448(), x, y, totalWidth, height, colorTheme);
      }

      float speedTextX = x + 13.5F;
      float bpsValueWidth = font.getWidth(bpsValue);
      font.draw(eventRender.getContext().method_51448(), bpsValue, speedTextX, y + 6.6, -1);
      font.draw(eventRender.getContext().method_51448(), bpsSuffix, speedTextX + bpsValueWidth - 2.0F, y + 6.6, colorTheme);
      float coordsX = xbps + 9.0F;
      font.draw(eventRender.getContext().method_51448(), xValue, coordsX, y + 6.6, -1);
      coordsX += font.getWidth(xValue);
      font.draw(eventRender.getContext().method_51448(), "x", coordsX - 1.0F, y + 6.6, colorTheme);
      coordsX += font.getWidth("x ");
      font.draw(eventRender.getContext().method_51448(), yValue, coordsX, y + 6.6, -1);
      coordsX += font.getWidth(yValue);
      font.draw(eventRender.getContext().method_51448(), "y", coordsX - 1.0F, y + 6.6, colorTheme);
      coordsX += font.getWidth("y ");
      font.draw(eventRender.getContext().method_51448(), zValue, coordsX, y + 6.6, -1);
      coordsX += font.getWidth(zValue);
      font.draw(eventRender.getContext().method_51448(), "z", coordsX - 1.0F, y + 6.6, colorTheme);
      this.myfont(16).drawString("i", x + 3.25F, y + 6.6F, colorTheme);
      this.myfont(15).drawString("j", xbps - 1.0F, y + 6.85F, colorTheme);
      this.draggable.setHeight(height);
      this.draggable.setWidth(totalWidth);
   }

   public boolean handleClick(double mouseX, double mouseY) {
      return false;
   }

   public void handleCopyClick() {
      int px = (int)Math.floor(mc.field_1724.method_23317());
      int py = (int)Math.floor(mc.field_1724.method_23318());
      int pz = (int)Math.floor(mc.field_1724.method_23321());
      mc.field_1774.method_1455(px + " " + py + " " + pz);
      this.pressing = true;
      this.pressTime = System.currentTimeMillis();
   }

   private String formatTwoDecimals(double value) {
      int scaled = (int)Math.round(value * 100.0);
      int fraction = Math.abs(scaled % 100);
      return scaled / 100 + "." + (fraction < 10 ? "0" : "") + fraction;
   }
}
