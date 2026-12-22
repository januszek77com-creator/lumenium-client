package polar.ru.client.modules.impl.render.base.implement;

import java.awt.Color;
import net.minecraft.class_4587;
import net.minecraft.class_640;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.ttf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.api.utils.rpc.DiscordProfileCache;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;
import polar.ru.client.ui.LogoTexture;

public class WaterMark extends InterfaceProcessing {
   private static final String LOGO_GLYPH = "A";
   private static final int BG_COLOR = new Color(20, 20, 20, 100).getRGB();
   private static final int WHITE_COLOR = new Color(255, 255, 255, 255).getRGB();
   private static final float BAR_H = 17.0F;
   private static final float BAR_RADIUS = 5.0F;
   private static final float H_PAD = 4.0F;
   private static final float H_PAD_RIGHT = 3.0F;
   private static final float ELEMENT_GAP = 1.0F;
   private static final float PILL_GAP = 1.0F;
   private boolean showFps = true;
   private boolean showMs = true;
   private boolean showServer = true;

   public static String getUsername() {
      return "???";
   }

   public static String getUID() {
      return "1";
   }

   public WaterMark(Draggable draggable) {
      super(draggable);
   }

   public boolean isShowFps() {
      return this.showFps;
   }

   public void setShowFps(boolean v) {
      this.showFps = v;
   }

   public boolean isShowMs() {
      return this.showMs;
   }

   public void setShowMs(boolean v) {
      this.showMs = v;
   }

   public boolean isShowServer() {
      return this.showServer;
   }

   public void setShowServer(boolean v) {
      this.showServer = v;
   }

   private MCFontRenderer myfont(int size) {
      return Fonts.getFont("myfont.ttf", size);
   }

   private MCFontRenderer logoFont(int size) {
      return Fonts.getFont("logo.ttf", size);
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.renderStyle(eventRender);
      super.onRender(eventRender);
   }

   private void renderStyle(EventRender.Default event) {
      class_4587 matrices = event.getContext().method_51448();
      float x = this.draggable.getX();
      float y = this.draggable.getY();
      Font textFont = FontBridge.msdf("suisse", 13);
      Font iconNew14 = FontBridge.msdf("iconnew", 14);
      MCFontRenderer myFont14 = this.myfont(14);
      MCFontRenderer logoFont = this.logoFont(21);
      String brandText = "Lumenium";
      String username = DiscordProfileCache.getUsername();
      if (username == null || username.isEmpty()) {
         username = this.getDisplayUsername();
      }

      int fps = mc != null ? mc.method_47599() : 0;
      String fpsText = fps + "fps";
      int ping = 0;
      if (mc != null && mc.field_1724 != null && mc.method_1562() != null) {
         class_640 entry = mc.method_1562().method_2871(mc.field_1724.method_5667());
         if (entry != null) {
            ping = entry.method_2959();
         }
      }

      String pingText = ping + "ms";
      float logoSize = 10.0F;
      boolean logoReady = LogoTexture.ensureLoaded();
      float logoImgW = logoSize * 0.84782606F;
      float logoWidth = logoReady ? logoImgW : logoFont.getStringWidth("A");
      float brandPillW = 8.0F + logoWidth + 4.0F + textFont.getStringWidth(brandText);
      float mainPillW = 7.0F;
      boolean firstMain = true;
      boolean showDiscordAvatar = DiscordProfileCache.hasAvatar();
      float avatarSize = 10.0F;
      if (this.showServer && !username.isEmpty()) {
         float iconW = showDiscordAvatar ? avatarSize + 2.0F : iconNew14.getStringWidth("e") + 2.0F;
         mainPillW += (firstMain ? 0.0F : 1.0F) + iconW + textFont.getStringWidth(username);
         firstMain = false;
      }

      if (this.showFps) {
         float iw = myFont14.getStringWidth("f") + 2.0F;
         mainPillW += (firstMain ? 0.0F : 1.0F) + iw + textFont.getStringWidth(fpsText);
         firstMain = false;
      }

      if (this.showMs) {
         float iw = iconNew14.getStringWidth("m") + 2.0F;
         mainPillW += (firstMain ? 0.0F : 1.0F) + iw + textFont.getStringWidth(pingText);
         firstMain = false;
      }

      float totalW = brandPillW + 1.0F + mainPillW;
      float totalH = 17.0F;
      float textY1 = y + 8.5F - 2.0F;
      float textY2 = textY1 + 0.5F;
      int iconColor = this.getThemeColor();
      this.drawBar(matrices, x, y, brandPillW);
      float brandCx = x + 4.0F;
      if (logoReady) {
         RenderUtils.drawImage(matrices, LogoTexture.TEXTURE_ID, brandCx, y + (17.0F - logoSize) / 2.0F, logoImgW, logoSize, -1);
      } else {
         logoFont.drawGradientStringHorizontal("A", brandCx, y + (17.0F - logoSize) / 1.0F - 1.0F, WHITE_COLOR, WHITE_COLOR);
      }

      brandCx += logoWidth + 4.0F;
      textFont.drawString(matrices, brandText, brandCx, textY2, WHITE_COLOR);
      float x1b = x + brandPillW + 1.0F;
      this.drawBar(matrices, x1b, y, mainPillW);
      float cx = x1b + 4.0F;
      boolean drawnMain = false;
      if (this.showServer && !username.isEmpty()) {
         if (drawnMain) {
            cx++;
         }

         if (showDiscordAvatar) {
            RenderUtils.drawRoundedImage(
               matrices, DiscordProfileCache.getAvatarTexture(), cx, y + (17.0F - avatarSize) / 2.2F - 0.0F + 0.2F, avatarSize, avatarSize * 0.5F, 1.0F
            );
            cx += avatarSize + 2.0F;
         } else {
            float iw = iconNew14.getStringWidth("e");
            iconNew14.drawGradientStringHorizontal(matrices, "e", cx, textY2 + 0.5F, iconColor, iconColor);
            cx += iw + 2.0F;
         }

         textFont.drawString(matrices, username, cx, textY2, WHITE_COLOR);
         cx += textFont.getStringWidth(username);
         drawnMain = true;
      }

      if (this.showFps) {
         if (drawnMain) {
            cx++;
         }

         float iw = myFont14.getStringWidth("f");
         myFont14.drawGradientStringHorizontal("f", cx, textY2 + 0.5F, iconColor, iconColor);
         cx += iw + 2.0F;
         textFont.drawString(matrices, fpsText, cx, textY2, WHITE_COLOR);
         cx += textFont.getStringWidth(fpsText);
         drawnMain = true;
      }

      if (this.showMs) {
         if (drawnMain) {
            cx++;
         }

         float iw = iconNew14.getStringWidth("m");
         iconNew14.drawGradientStringHorizontal(matrices, "m", cx, textY2 + 0.5F, iconColor, iconColor);
         cx += iw + 2.0F;
         textFont.drawString(matrices, pingText, cx, textY2, WHITE_COLOR);
         cx += textFont.getStringWidth(pingText);
         drawnMain = true;
      }

      this.draggable.setWidth(totalW);
      this.draggable.setHeight(totalH);
   }

   private void drawBar(class_4587 matrices, float x, float y, float w) {
      RenderUtils.drawRoundedRect(matrices, x, y, w, 17.0F, 5.0F, BG_COLOR);
   }

   private int getThemeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null) {
         Theme theme = polar.INSTANCE.themeStorage.getThemes().getTheme();
         if (!theme.getName().equals("Rainbow")) {
            return theme.color[0];
         }
      }

      return ColorUtils.getThemeColor();
   }

   private String getDisplayUsername() {
      return mc != null && mc.field_1724 != null ? mc.field_1724.method_5477().getString() : getUsername();
   }
}
