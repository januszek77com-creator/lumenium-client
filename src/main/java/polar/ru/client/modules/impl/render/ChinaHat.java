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
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import polar.ru.polar;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;

public class ChinaHat extends Module {
   public static ChinaHat INSTANCE = new ChinaHat();
   private static final float PI_STEP = 0.06981317F;

   public ChinaHat() {
      super("China Hat", "Theme-colored conical hat on your head", Module.ModuleCategory.RENDER);
   }

   public void renderChinaHat(class_4587 arg, class_4597 arg2, class_1657 arg3, class_3882 arg4) {
      if (this.isEnable()
         && mc.field_1724 != null
         && mc.field_1687 != null
         && this.shouldRenderCosmeticForPlayer(arg3)
         && (arg3 != mc.field_1724 || !mc.field_1690.method_31044().method_31034())) {
         double var5 = arg3.method_5829().field_1320 - arg3.method_5829().field_1323;
         float var7 = arg3.method_6118(class_1304.field_6169).method_7960() ? 0.415F : 0.48F;
         arg.method_22903();
         arg4.method_2838().method_22703(arg);
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_10142.field_53876);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.lineWidth(2.0F);
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         arg.method_46416(0.0F, -var7, 0.0F);
         arg.method_22907(class_7833.field_40717.rotationDegrees(180.0F));
         arg.method_22907(class_7833.field_40716.rotationDegrees(90.0F));
         Matrix4f var8 = arg.method_23760().method_23761();
         class_289 var9 = class_289.method_1348();
         class_287 var10 = var9.method_60827(class_5596.field_27380, class_290.field_1576);
         float var11 = 0.0F;
         int var12 = this.resolveCosmeticThemeColor();
         int var13 = ColorUtils.setAlphaColor(var12, 125);
         int var14 = ColorUtils.setAlphaColor(ColorUtils.darken(var12, 0.5F), 180);

         for (int var15 = 0; var15 <= 180; var15++) {
            float var16 = var15 * 0.06981317F;
            float var17 = (float)(class_3532.method_15374(var16) * var5);
            float var18 = (float)(class_3532.method_15362(var16) * var5);
            var10.method_22918(var8, var17, var11, var18).method_39415(var13);
            var10.method_22918(var8, 0.0F, 0.3F, 0.0F).method_39415(var12);
         }

         class_286.method_43433(var10.method_60800());
         RenderSystem.depthMask(false);
         var10 = var9.method_60827(class_5596.field_27378, class_290.field_1576);
         float var23 = 0.0F;
         float var24 = 0.0F;
         boolean var25 = false;

         for (int var26 = 0; var26 <= 180; var26++) {
            float var19 = var26 * 0.06981317F;
            float var20 = (float)(class_3532.method_15374(var19) * var5);
            float var21 = (float)(class_3532.method_15362(var19) * var5);
            var10.method_22918(var8, var20, var11, var21).method_39415(var14);
            if (!var25) {
               var23 = var20;
               var24 = var21;
               var25 = true;
            }
         }

         if (var25) {
            var10.method_22918(var8, var23, var11, var24).method_39415(var14);
         }

         class_286.method_43433(var10.method_60800());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2848);
         arg.method_22909();
      }
   }

   private boolean shouldRenderCosmeticForPlayer(class_1657 arg) {
      if (mc.field_1724 == null) {
         return false;
      } else {
         return arg == mc.field_1724
            ? true
            : polar.INSTANCE != null && polar.INSTANCE.friendStorage != null && polar.INSTANCE.friendStorage.isFriend(arg.method_5477().getString());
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
}
