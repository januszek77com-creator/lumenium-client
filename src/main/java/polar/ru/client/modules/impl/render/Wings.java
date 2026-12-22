package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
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
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Wings extends Module {
   public static Wings INSTANCE = new Wings();
   private final BooleanSetting wingAnimation = new BooleanSetting("Wing animation", true);
   private final FloatSetting wingSize = new FloatSetting("Size", 1.0F, 0.65F, 1.8F, 0.05F);

   public Wings() {
      super("Wings", "Animated butterfly wings on your back", Module.ModuleCategory.RENDER);
      this.addSettings(this.wingAnimation, this.wingSize);
   }

   @EventLink
   public void onRender3D(Event3DRender event3DRender) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         float var4 = event3DRender.getTickDelta();
         class_4587 var5 = event3DRender.getMatrices();
         class_243 var6 = event3DRender.getCamera().method_19326();

         for (class_1657 var8 : mc.field_1687.method_18456()) {
            if (this.shouldRenderCosmeticForPlayer(var8) && (var8 != mc.field_1724 || !mc.field_1690.method_31044().method_31034())) {
               this.renderButterflyWings(var8, var4, var5, var6);
            }
         }
      }
   }

   private void renderButterflyWings(class_1657 arg, float f, class_4587 arg2, class_243 arg3) {
      if (!arg.method_6128() && arg.method_18376() != class_4050.field_18079 && !arg.method_20232()) {
         class_243 var5 = arg.method_18798();
         float var6 = class_3532.method_16439(f, arg.field_6220, arg.field_6283);
         float var7 = var6 * (float) (Math.PI / 180.0);
         class_243 var8 = new class_243(-class_3532.method_15374(var7), 0.0, class_3532.method_15362(var7));
         class_243 var9 = new class_243(var8.field_1350, 0.0, -var8.field_1352);
         float var10 = (float)(var5.field_1352 * var8.field_1352 + var5.field_1350 * var8.field_1350);
         float var11 = (float)(var5.field_1352 * var9.field_1352 + var5.field_1350 * var9.field_1350);
         float var12 = (float)var5.field_1351;
         boolean var13 = this.wingAnimation.isState();
         float var14 = var13 ? class_3532.method_15363(-var10 * 140.0F - var12 * 48.0F, -24.0F, 26.0F) : 0.0F;
         float var15 = var13 ? class_3532.method_15363(var11 * 90.0F, -10.0F, 10.0F) : 0.0F;
         float var16 = var13 ? class_3532.method_15363(Math.abs(var10) * 0.95F + Math.abs(var11) * 0.65F + Math.abs(var12) * 0.75F, 0.0F, 1.7F) : 0.0F;
         float var17 = (arg.field_6012 + f) * 0.22F * 1.6F + var16 * 0.4F;
         float var18 = var13 ? class_3532.method_15374(var17) : 0.0F;
         float var19 = var13 ? class_3532.method_15362(var17) : 0.0F;
         float var20 = 18.0F + var16 * 5.0F;
         float var21 = 13.0F + var14 * 0.3F + var19 * 4.0F;
         float var22 = var18 * 25.0F + var15 * 0.75F;
         class_4050 var23 = arg.method_18376();
         boolean var24 = arg.method_6128();
         boolean var25 = var23 == class_4050.field_18079 || var24;
         if (var25) {
            var20 -= 4.0F;
            var21 -= 6.0F;
            var22 *= 0.72F;
         }

         if (arg.method_5715()) {
            var20 -= 3.0F;
            var21 += 8.0F;
         }

         double var26 = class_3532.method_16436(f, arg.field_6014, arg.method_23317()) - arg3.field_1352;
         double var28 = class_3532.method_16436(f, arg.field_6036, arg.method_23318()) - arg3.field_1351;
         double var30 = class_3532.method_16436(f, arg.field_5969, arg.method_23321()) - arg3.field_1350;
         arg2.method_22903();
         arg2.method_22904(var26, var28, var30);
         arg2.method_22907(class_7833.field_40716.rotationDegrees(-var6));
         this.applyBackPoseTransform(arg2, arg, f, var23, var24);
         int var32 = this.resolveCosmeticThemeColor();
         int var33 = ColorUtils.setAlphaColor(var32, 132);
         int var34 = ColorUtils.setAlphaColor(ColorUtils.darken(var32, 0.85F), 102);
         int var35 = ColorUtils.setAlphaColor(ColorUtils.darken(var32, 0.58F), 214);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.blendFunc(770, 771);
         RenderSystem.setShader(class_10142.field_53876);
         float var36 = 1.0F * this.wingSize.get();
         class_287 var37 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         this.renderButterflyWing(var37, arg2, 1.0F, var20, var21, var22, var36, var33, var34);
         this.renderButterflyWing(var37, arg2, -1.0F, var20, var21, var22, var36, var33, var34);
         class_286.method_43433(var37.method_60800());
         RenderSystem.lineWidth(1.9F);
         class_287 var38 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
         this.renderButterflyWingOutline(var38, arg2, 1.0F, var20, var21, var22, var36, var35);
         this.renderButterflyWingOutline(var38, arg2, -1.0F, var20, var21, var22, var36, var35);
         class_286.method_43433(var38.method_60800());
         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         arg2.method_22909();
      }
   }

   private void applyBackPoseTransform(class_4587 arg, class_1657 arg2, float f, class_4050 arg3, boolean bl) {
      if (bl) {
         float var6 = arg2.method_5695(f);
         float var7 = class_3532.method_15363(var6, -65.0F, 65.0F);
         arg.method_46416(0.0F, 0.3F, 0.0F);
         arg.method_22907(class_7833.field_40714.rotationDegrees(-(90.0F + var7)));
         arg.method_46416(0.0F, -0.15F, 0.12F);
      } else if (arg3 == class_4050.field_18079) {
         float var8 = arg2.method_5695(f);
         float var9 = class_3532.method_15363(var8, -65.0F, 65.0F);
         arg.method_46416(0.0F, 0.3F, 0.0F);
         arg.method_22907(class_7833.field_40714.rotationDegrees(-(90.0F + var9)));
         arg.method_46416(0.0F, -0.15F, 0.12F);
      } else if (arg2.method_5715()) {
         arg.method_46416(0.0F, 1.15F, 0.0F);
         arg.method_22907(class_7833.field_40714.rotationDegrees(24.0F));
         arg.method_46416(0.0F, 0.0F, 0.08F);
      } else {
         arg.method_46416(0.0F, 1.3F, 0.08F);
      }
   }

   private void renderButterflyWing(class_287 arg, class_4587 arg2, float f, float g, float h, float i, float j, int k, int l) {
      float var10 = 0.12F * j;
      float var11 = 1.52F * j;
      float var12 = 0.64F * j;
      float var13 = 1.14F * j;
      float var14 = 0.39F * j;
      arg2.method_22903();
      arg2.method_46416(0.15F * f, 0.0F, -0.17F);
      arg2.method_22907(class_7833.field_40716.rotationDegrees(f * g));
      arg2.method_22907(class_7833.field_40714.rotationDegrees(h));
      arg2.method_22907(class_7833.field_40718.rotationDegrees(f * i));
      Matrix4f var15 = arg2.method_23760().method_23761();
      this.addDoubleSidedGradientTriangle(
         arg, var15, f * var10, 0.02F, -0.01F, f * (var10 + var11 * 0.22F), var12 * 0.98F, -0.06F, f * (var10 + var11 * 0.88F), var12 * 0.6F, -0.13F, k, l
      );
      this.addDoubleSidedGradientTriangle(
         arg, var15, f * var10, 0.02F, -0.01F, f * (var10 + var11 * 0.88F), var12 * 0.6F, -0.13F, f * (var10 + var11), var12 * 0.12F, -0.17F, k, l
      );
      this.addDoubleSidedGradientTriangle(
         arg, var15, f * var10, -0.03F, -0.03F, f * (var10 + var13 * 0.26F), -var14 * 0.96F, -0.11F, f * (var10 + var13 * 0.84F), -var14 * 0.54F, -0.18F, l, k
      );
      this.addDoubleSidedGradientTriangle(
         arg, var15, f * var10, -0.03F, -0.03F, f * (var10 + var13 * 0.84F), -var14 * 0.54F, -0.18F, f * (var10 + var13), -var14 * 0.12F, -0.21F, l, k
      );
      arg2.method_22909();
   }

   private void renderButterflyWingOutline(class_287 arg, class_4587 arg2, float f, float g, float h, float i, float j, int k) {
      float var9 = 0.12F * j;
      float var10 = 1.52F * j;
      float var11 = 0.64F * j;
      float var12 = 1.14F * j;
      float var13 = 0.39F * j;
      arg2.method_22903();
      arg2.method_46416(0.15F * f, 0.0F, -0.17F);
      arg2.method_22907(class_7833.field_40716.rotationDegrees(f * g));
      arg2.method_22907(class_7833.field_40714.rotationDegrees(h));
      arg2.method_22907(class_7833.field_40718.rotationDegrees(f * i));
      Matrix4f var14 = arg2.method_23760().method_23761();
      this.addLine(arg, var14, f * var9, 0.02F, -0.01F, f * (var9 + var10 * 0.22F), var11 * 0.98F, -0.06F, k);
      this.addLine(arg, var14, f * (var9 + var10 * 0.22F), var11 * 0.98F, -0.06F, f * (var9 + var10 * 0.88F), var11 * 0.6F, -0.13F, k);
      this.addLine(arg, var14, f * (var9 + var10 * 0.88F), var11 * 0.6F, -0.13F, f * (var9 + var10), var11 * 0.12F, -0.17F, k);
      this.addLine(arg, var14, f * var9, -0.03F, -0.03F, f * (var9 + var12 * 0.26F), -var13 * 0.96F, -0.11F, k);
      this.addLine(arg, var14, f * (var9 + var12 * 0.26F), -var13 * 0.96F, -0.11F, f * (var9 + var12 * 0.84F), -var13 * 0.54F, -0.18F, k);
      this.addLine(arg, var14, f * (var9 + var12 * 0.84F), -var13 * 0.54F, -0.18F, f * (var9 + var12), -var13 * 0.12F, -0.21F, k);
      this.addLine(arg, var14, f * var9, -0.01F, -0.02F, f * (var9 + var10 * 0.6F), 0.08F, -0.08F, k);
      arg2.method_22909();
   }

   private void addDoubleSidedGradientTriangle(
      class_287 arg, Matrix4f matrix4f, float f, float g, float h, float i, float j, float k, float l, float m, float n, int o, int p
   ) {
      int var14 = o >> 16 & 0xFF;
      int var15 = o >> 8 & 0xFF;
      int var16 = o & 0xFF;
      int var17 = o >> 24 & 0xFF;
      int var18 = p >> 16 & 0xFF;
      int var19 = p >> 8 & 0xFF;
      int var20 = p & 0xFF;
      int var21 = p >> 24 & 0xFF;
      arg.method_22918(matrix4f, f, g, h).method_1336(var14, var15, var16, var17);
      arg.method_22918(matrix4f, i, j, k).method_1336(var18, var19, var20, var21);
      arg.method_22918(matrix4f, l, m, n).method_1336(var18, var19, var20, var21);
      arg.method_22918(matrix4f, l, m, n).method_1336(var18, var19, var20, var21);
      arg.method_22918(matrix4f, i, j, k).method_1336(var18, var19, var20, var21);
      arg.method_22918(matrix4f, f, g, h).method_1336(var14, var15, var16, var17);
   }

   private void addLine(class_287 arg, Matrix4f matrix4f, float f, float g, float h, float i, float j, float k, int l) {
      int var10 = l >> 16 & 0xFF;
      int var11 = l >> 8 & 0xFF;
      int var12 = l & 0xFF;
      int var13 = l >> 24 & 0xFF;
      arg.method_22918(matrix4f, f, g, h).method_1336(var10, var11, var12, var13);
      arg.method_22918(matrix4f, i, j, k).method_1336(var10, var11, var12, var13);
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
