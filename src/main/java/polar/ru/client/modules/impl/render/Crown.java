package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_3882;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_7833;
import net.minecraft.class_9958;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Crown extends Module {
   public static Crown INSTANCE = new Crown();
   private static final int POINTS = 5;
   private static final int SEGMENTS_PER_POINT = 16;
   private static final int SEGMENTS = 80;
   private static final float BAND_HEIGHT = 0.085F;
   private static final float SPIKE_HEIGHT = 0.125F;
   private final FloatSetting size = new FloatSetting("Size", 1.0F, 0.5F, 3.0F, 0.05F);

   public Crown() {
      super("Crown", "Theme-colored crown on your head", Module.ModuleCategory.RENDER);
      this.addSettings(this.size);
   }

   public void renderCrown(class_4587 matrices, class_4597 provider, class_1657 player, class_3882 model) {
      if (this.isEnable() && mc.field_1724 != null && mc.field_1687 != null) {
         if (this.shouldRenderForPlayer(player) && (player != mc.field_1724 || !mc.field_1690.method_31044().method_31034())) {
            boolean withHelmet = !player.method_6118(class_1304.field_6169).method_7960();
            float radius = withHelmet ? 0.32F : 0.26F;
            float baseY = withHelmet ? 0.565F : 0.495F;
            int themeColor = this.resolveThemeColor();
            matrices.method_22903();
            model.method_2838().method_22703(matrices);
            matrices.method_46416(0.0F, -baseY, 0.0F);
            float scale = class_3532.method_15363(this.size.get(), 0.5F, 3.0F);
            matrices.method_22905(scale, scale, scale);
            matrices.method_22907(class_7833.field_40717.rotationDegrees(180.0F));
            Matrix4f matrix = matrices.method_23760().method_23761();
            class_9958 previousFog = RenderSystem.getShaderFog();
            RenderSystem.setShaderFog(class_9958.field_53065);

            try {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.enableDepthTest();
               RenderSystem.disableCull();
               RenderSystem.setShader(class_10142.field_53876);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               this.drawSolidCrown(matrix, radius, themeColor);
               this.drawGems(matrix, radius, themeColor);
            } finally {
               RenderSystem.setShaderFog(previousFog);
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableBlend();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            matrices.method_22909();
         }
      }
   }

   private float topHeight(int segment, float bandHeight, float spikeHeight) {
      float u = segment % 16 / 16.0F;
      float tri = 1.0F - Math.abs(2.0F * u - 1.0F);
      return bandHeight + spikeHeight * tri;
   }

   private void drawSolidCrown(Matrix4f matrix, float radius, int themeColor) {
      class_289 tessellator = class_289.method_1348();
      RenderSystem.depthMask(true);
      int bottomColor = shade(themeColor, 0.55F, 245);
      int topColor = shade(themeColor, 1.0F, 245);
      class_287 body = tessellator.method_60827(class_5596.field_27380, class_290.field_1576);

      for (int i = 0; i <= 80; i++) {
         float angle = (float)(i * 2.0 * Math.PI / 80.0);
         float x = (float)Math.cos(angle) * radius;
         float z = (float)Math.sin(angle) * radius;
         float lighting = 0.78F + 0.22F * (float)Math.cos(angle - 0.9F);
         float top = this.topHeight(i, 0.085F, 0.125F);
         body.method_22918(matrix, x, 0.0F, z).method_39415(shade(bottomColor, lighting, 245));
         body.method_22918(matrix, x, top, z).method_39415(shade(topColor, lighting, 245));
      }

      class_286.method_43433(body.method_60800());
      RenderSystem.lineWidth(1.6F);
      int rimColor = mix(themeColor, -1, 0.55F, 255);
      class_287 rim = tessellator.method_60827(class_5596.field_27378, class_290.field_1576);

      for (int i = 0; i <= 80; i++) {
         float angle = (float)(i * 2.0 * Math.PI / 80.0);
         float x = (float)Math.cos(angle) * radius;
         float z = (float)Math.sin(angle) * radius;
         rim.method_22918(matrix, x, this.topHeight(i, 0.085F, 0.125F), z).method_39415(rimColor);
      }

      class_286.method_43433(rim.method_60800());
      int baseLine = shade(themeColor, 0.4F, 255);
      class_287 base = tessellator.method_60827(class_5596.field_27378, class_290.field_1576);

      for (int i = 0; i <= 80; i++) {
         float angle = (float)(i * 2.0 * Math.PI / 80.0);
         base.method_22918(matrix, (float)Math.cos(angle) * radius, 0.0F, (float)Math.sin(angle) * radius).method_39415(baseLine);
      }

      class_286.method_43433(base.method_60800());
   }

   private void drawGems(Matrix4f matrix, float radius, int themeColor) {
      class_289 tessellator = class_289.method_1348();
      int upper = mix(themeColor, -1, 0.75F, 255);
      int lower = mix(themeColor, -1, 0.25F, 255);
      float size = 0.022F;
      class_287 gems = tessellator.method_60827(class_5596.field_27379, class_290.field_1576);

      for (int k = 0; k < 5; k++) {
         int segment = k * 16 + 8;
         float angle = (float)(segment * 2.0 * Math.PI / 80.0);
         float cx = (float)Math.cos(angle) * radius;
         float cz = (float)Math.sin(angle) * radius;
         float cy = 0.21000001F + size * 0.6F;
         float[][] ring = new float[][]{{cx + size, cy, cz}, {cx, cy, cz + size}, {cx - size, cy, cz}, {cx, cy, cz - size}};
         float topY = cy + size * 1.3F;
         float botY = cy - size * 1.3F;

         for (int s = 0; s < 4; s++) {
            float[] a = ring[s];
            float[] b = ring[(s + 1) % 4];
            gems.method_22918(matrix, a[0], a[1], a[2]).method_39415(upper);
            gems.method_22918(matrix, b[0], b[1], b[2]).method_39415(upper);
            gems.method_22918(matrix, cx, topY, cz).method_39415(upper);
            gems.method_22918(matrix, b[0], b[1], b[2]).method_39415(lower);
            gems.method_22918(matrix, a[0], a[1], a[2]).method_39415(lower);
            gems.method_22918(matrix, cx, botY, cz).method_39415(lower);
         }
      }

      class_286.method_43433(gems.method_60800());
   }

   private static int shade(int color, float factor, int alpha) {
      int r = class_3532.method_15340((int)((color >> 16 & 0xFF) * factor), 0, 255);
      int g = class_3532.method_15340((int)((color >> 8 & 0xFF) * factor), 0, 255);
      int b = class_3532.method_15340((int)((color & 0xFF) * factor), 0, 255);
      return alpha << 24 | r << 16 | g << 8 | b;
   }

   private static int mix(int from, int to, float amount, int alpha) {
      int r = (int)((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * amount);
      int g = (int)((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * amount);
      int b = (int)((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * amount);
      return alpha << 24 | class_3532.method_15340(r, 0, 255) << 16 | class_3532.method_15340(g, 0, 255) << 8 | class_3532.method_15340(b, 0, 255);
   }

   private boolean shouldRenderForPlayer(class_1657 player) {
      return mc.field_1724 == null
         ? false
         : player == mc.field_1724
            || polar.INSTANCE != null && polar.INSTANCE.friendStorage != null && polar.INSTANCE.friendStorage.isFriend(player.method_5477().getString());
   }

   private int getStableThemeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null && polar.INSTANCE.themeStorage.getThemes() != null) {
         Theme theme = polar.INSTANCE.themeStorage.getThemes().getTheme();
         return theme != null && theme.color != null && theme.color.length != 0 ? theme.color[0] : ColorUtils.getThemeColor(0);
      } else {
         return ColorUtils.getThemeColor(0);
      }
   }

   private int resolveThemeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null && polar.INSTANCE.themeStorage.getThemes() != null) {
         Theme theme = polar.INSTANCE.themeStorage.getThemes().getTheme();
         if (theme == null) {
            return ColorUtils.getThemeColor();
         } else {
            return "Rainbow".equals(theme.getName()) ? ColorUtils.getThemeColor() : this.getStableThemeColor();
         }
      } else {
         return ColorUtils.getThemeColor();
      }
   }
}
