package polar.ru.client.ui;

import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.client.modules.impl.misc.Emotions;

public class EmoteWheelScreen extends class_437 implements QClient {
   private static final float OPTION_DIAMETER = 44.0F;
   private static final float WHEEL_RADIUS = 80.0F;

   public EmoteWheelScreen() {
      super(class_2561.method_30163("EmoteWheel"));
   }

   public boolean method_25421() {
      return false;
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

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      class_4587 matrices = context.method_51448();
      float cx = this.field_22789 / 2.0F;
      float cy = this.field_22790 / 2.0F;
      Emotions.Emote[] emotes = Emotions.Emote.values();
      int theme = this.getThemeColor();
      RenderUtils.drawRoundedRect(matrices, 0.0F, 0.0F, this.field_22789, this.field_22790, 0.0F, ColorUtils.rgba(0, 0, 0, 110));
      RenderUtils.drawRoundedRect(matrices, cx - 42.0F, cy - 42.0F, 84.0F, 84.0F, 42.0F, ColorUtils.rgba(20, 20, 20, 170));
      RenderUtils.drawRoundedRect(matrices, cx - 38.0F, cy - 38.0F, 76.0F, 76.0F, 38.0F, ColorUtils.rgba(28, 28, 28, 200));
      Font hubFont = FontBridge.msdf("moe3", 12);
      Font hintFont = FontBridge.msdf("moe3", 11);
      if (hubFont != null) {
         hubFont.drawCenteredString(matrices, "Emotes", cx, cy - 6.0F, ColorUtils.rgba(255, 255, 255, 220));
         float left = Emotions.INSTANCE.isEnable() ? Emotions.INSTANCE.getEmoteSecondsLeft() : 0.0F;
         String sub = left > 0.0F ? String.format("%.0fs", left) : "idle";
         hubFont.drawCenteredString(matrices, sub, cx, cy + 6.0F, ColorUtils.rgba(255, 255, 255, 130));
      }

      Font labelFont = FontBridge.msdf("moe3", 11);

      for (int i = 0; i < emotes.length; i++) {
         Emotions.Emote emote = emotes[i];
         double angle = Math.toRadians(-90.0 + i * (360.0 / emotes.length));
         float ox = cx + (float)Math.cos(angle) * 80.0F;
         float oy = cy + (float)Math.sin(angle) * 80.0F;
         boolean hovered = HoveringUtils.isHovered(mouseX, mouseY, ox - 22.0F, oy - 22.0F, 44.0, 44.0);
         float diameter = hovered ? 50.0F : 44.0F;
         if (hovered) {
            RenderUtils.drawRoundedRect(
               matrices,
               ox - diameter / 2.0F - 1.5F,
               oy - diameter / 2.0F - 1.5F,
               diameter + 3.0F,
               diameter + 3.0F,
               (diameter + 3.0F) / 2.0F,
               ColorUtils.applyAlpha(theme, 230.0F)
            );
         }

         RenderUtils.drawRoundedRect(
            matrices,
            ox - diameter / 2.0F,
            oy - diameter / 2.0F,
            diameter,
            diameter,
            diameter / 2.0F,
            hovered ? ColorUtils.rgba(45, 45, 45, 235) : ColorUtils.rgba(30, 30, 30, 205)
         );
         if (labelFont != null) {
            int textColor = hovered ? ColorUtils.rgba(255, 255, 255, 255) : ColorUtils.rgba(255, 255, 255, 190);
            labelFont.drawCenteredString(matrices, emote.getLabel(), ox, oy - labelFont.getHeight() / 2.0F, textColor);
         }
      }

      if (hintFont != null) {
         hintFont.drawCenteredString(matrices, "Click to select - ESC to close", cx, this.field_22790 - 24.0F, ColorUtils.rgba(255, 255, 255, 110));
      }

      super.method_25394(context, mouseX, mouseY, delta);
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (button == 0) {
         float cx = this.field_22789 / 2.0F;
         float cy = this.field_22790 / 2.0F;
         Emotions.Emote[] emotes = Emotions.Emote.values();

         for (int i = 0; i < emotes.length; i++) {
            Emotions.Emote emote = emotes[i];
            double angle = Math.toRadians(-90.0 + i * (360.0 / emotes.length));
            float ox = cx + (float)Math.cos(angle) * 80.0F;
            float oy = cy + (float)Math.sin(angle) * 80.0F;
            if (HoveringUtils.isHovered(mouseX, mouseY, ox - 22.0F, oy - 22.0F, 44.0, 44.0)) {
               Emotions.startEmote(emote);
               this.method_25419();
               return true;
            }
         }

         this.method_25419();
         return true;
      } else {
         return super.method_25402(mouseX, mouseY, button);
      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }
}
