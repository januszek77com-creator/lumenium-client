package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;

public class PlemnikHat extends Module {
   public static PlemnikHat INSTANCE = new PlemnikHat();
   private static final int NIMBUS_ARMS = 2;
   private static final int NIMBUS_SEGMENTS = 17;
   private static final float NIMBUS_RADIUS = 0.45F;
   private static final float NIMBUS_BASE_SIZE = 0.23F;
   private static final double NIMBUS_STEP_RADIANS = 0.11;
   private static final int NIMBUS_MAX_ALPHA = 255;
   private static final int NIMBUS_ALPHA_FALLOFF = 9;
   private static final float NIMBUS_SPEED = 170.0F;

   public PlemnikHat() {
      super("Plemnik Hat", "Glowing nimbus ring above your head", Module.ModuleCategory.RENDER);
   }

   @EventLink
   public void onRender3D(Event3DRender event3DRender) {
      if (mc.field_1724 != null && mc.field_1687 != null && !mc.field_1690.method_31044().method_31034()) {
         this.renderNimbus(event3DRender);
      }
   }

   private void renderNimbus(Event3DRender event3DRender) {
      if (mc.field_1724 != null && mc.field_1687 != null && !mc.field_1690.method_31044().method_31034()) {
         float var2 = event3DRender.getTickDelta();
         class_243 var3 = event3DRender.getCamera().method_19326();
         double var4 = class_3532.method_16436(var2, mc.field_1724.field_6014, mc.field_1724.method_23317());
         double var6 = class_3532.method_16436(var2, mc.field_1724.field_6036, mc.field_1724.method_23318()) + mc.field_1724.method_17682() + 0.1;
         double var8 = class_3532.method_16436(var2, mc.field_1724.field_5969, mc.field_1724.method_23321());
         int var10 = this.resolveCosmeticThemeColor();
         long var11 = System.currentTimeMillis();
         double var13 = 0.0029670597283903604;
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getNimbusTexture());
         class_4587 var15 = event3DRender.getMatrices();

         for (int var16 = 0; var16 < 2; var16++) {
            double var17 = var13 * var11 + var16 * Math.PI;

            for (int var19 = 0; var19 < 17; var19++) {
               double var20 = var17 - var19 * 0.11;
               double var22 = Math.cos(var20) * 0.45F;
               double var24 = Math.sin(var20) * 0.45F;
               float var26 = (float)var19 / Math.max(1, 16);
               float var27 = 0.23F * (1.0F - var26 * 0.7F);
               int var28 = class_3532.method_15340(255 - var19 * 9, 0, 255);
               int var29 = ColorUtils.setAlphaColor(var10, var28);
               this.renderNimbusBillboard(
                  var15,
                  event3DRender.getCamera().method_19330(),
                  event3DRender.getCamera().method_19329(),
                  var4 - var3.field_1352 + var22,
                  var6 - var3.field_1351,
                  var8 - var3.field_1350 + var24,
                  var27,
                  var29
               );
            }
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private int getStableThemeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null && polar.INSTANCE.themeStorage.getThemes() != null) {
         Theme var1 = polar.INSTANCE.themeStorage.getThemes().getTheme();
         return var1 != null && var1.color != null && var1.color.length != 0 ? var1.color[0] : ColorUtils.getThemeColor(0);
      } else {
         return ColorUtils.getThemeColor(0);
      }
   }

   private int resolveCosmeticThemeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null && polar.INSTANCE.themeStorage.getThemes() != null) {
         Theme var1 = polar.INSTANCE.themeStorage.getThemes().getTheme();
         if (var1 == null) {
            return ColorUtils.getThemeColor();
         } else {
            return "Rainbow".equals(var1.getName()) ? ColorUtils.getThemeColor() : this.getStableThemeColor();
         }
      } else {
         return ColorUtils.getThemeColor();
      }
   }

   private class_2960 getNimbusTexture() {
      return class_2960.method_60655("lumenium", "textures/targetesp/bloom.png");
   }

   private void renderNimbusBillboard(class_4587 arg, float f, float g, double d, double e, double h, float i, int j) {
      int var12 = j >> 24 & 0xFF;
      if (var12 > 0) {
         int var13 = j >> 16 & 0xFF;
         int var14 = j >> 8 & 0xFF;
         int var15 = j & 0xFF;
         float var16 = i * 0.5F;
         arg.method_22903();
         arg.method_22904(d, e, h);
         arg.method_22907(class_7833.field_40716.rotationDegrees(-f));
         arg.method_22907(class_7833.field_40714.rotationDegrees(g));
         Matrix4f var17 = arg.method_23760().method_23761();
         class_287 var18 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         var18.method_22918(var17, -var16, -var16, 0.0F).method_22913(0.0F, 1.0F).method_1336(var13, var14, var15, var12);
         var18.method_22918(var17, -var16, var16, 0.0F).method_22913(0.0F, 0.0F).method_1336(var13, var14, var15, var12);
         var18.method_22918(var17, var16, var16, 0.0F).method_22913(1.0F, 0.0F).method_1336(var13, var14, var15, var12);
         var18.method_22918(var17, var16, -var16, 0.0F).method_22913(1.0F, 1.0F).method_1336(var13, var14, var15, var12);
         class_286.method_43433(var18.method_60800());
         arg.method_22909();
      }
   }
}
