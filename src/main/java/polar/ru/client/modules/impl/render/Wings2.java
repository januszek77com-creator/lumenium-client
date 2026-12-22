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
import org.lwjgl.opengl.GL11;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Wings2 extends Module {
   public static Wings2 INSTANCE = new Wings2();
   private static final float CLASSIC_WING_DEFAULT_SPREAD = 8.0F;
   private static final int CLASSIC_WING_DEFAULT_ALPHA = 220;
   private static final Wings2.ClassicWingPoint[] CLASSIC_WING_SHAPE = new Wings2.ClassicWingPoint[]{
      new Wings2.ClassicWingPoint(0.08F, 0.1F, 0.88F),
      new Wings2.ClassicWingPoint(0.28F, 0.34F, 0.78F),
      new Wings2.ClassicWingPoint(0.56F, 0.82F, 0.62F),
      new Wings2.ClassicWingPoint(0.86F, 0.3F, 0.52F),
      new Wings2.ClassicWingPoint(1.14F, 0.46F, 0.4F),
      new Wings2.ClassicWingPoint(1.24F, 0.04F, 0.3F),
      new Wings2.ClassicWingPoint(1.02F, -0.18F, 0.28F),
      new Wings2.ClassicWingPoint(1.18F, -0.64F, 0.22F),
      new Wings2.ClassicWingPoint(0.86F, -0.46F, 0.2F),
      new Wings2.ClassicWingPoint(0.8F, -0.98F, 0.14F),
      new Wings2.ClassicWingPoint(0.54F, -0.74F, 0.16F),
      new Wings2.ClassicWingPoint(0.3F, -1.16F, 0.12F),
      new Wings2.ClassicWingPoint(0.1F, -0.54F, 0.18F)
   };
   private final BooleanSetting classicWingAnimation = new BooleanSetting("Wing animation", true);
   private final FloatSetting classicWingSize = new FloatSetting("Size", 1.0F, 0.65F, 1.8F, 0.05F);
   private float selfClassicBodyYaw;
   private boolean selfClassicBodyYawInitialized;

   public Wings2() {
      super("Wings 2", "Classic layered wings on your back", Module.ModuleCategory.RENDER);
      this.addSettings(this.classicWingAnimation, this.classicWingSize);
   }

   @Override
   public void onDisable() {
      this.selfClassicBodyYawInitialized = false;
      super.onDisable();
   }

   @EventLink
   public void onRender3D(Event3DRender event3DRender) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         float var4 = event3DRender.getTickDelta();
         class_4587 var5 = event3DRender.getMatrices();
         class_243 var6 = event3DRender.getCamera().method_19326();

         for (class_1657 var8 : mc.field_1687.method_18456()) {
            if (this.shouldRenderCosmeticForPlayer(var8) && (var8 != mc.field_1724 || !mc.field_1690.method_31044().method_31034())) {
               this.renderClassicWings(var8, var4, var5, var6);
            }
         }
      }
   }

   private void renderClassicWings(class_1657 arg, float f, class_4587 arg2, class_243 arg3) {
      if (arg.method_5805() && !arg.method_5767() && !arg.method_6128() && arg.method_18376() != class_4050.field_18079 && !arg.method_20232()) {
         double var5 = class_3532.method_16436(f, arg.field_6014, arg.method_23317()) - arg3.field_1352;
         double var7 = class_3532.method_16436(f, arg.field_6036, arg.method_23318()) - arg3.field_1351;
         double var9 = class_3532.method_16436(f, arg.field_5969, arg.method_23321()) - arg3.field_1350;
         float var11 = this.resolveClassicBodyYaw(arg, f);
         class_243 var12 = arg.method_18798();
         float var13 = var11 * (float) (Math.PI / 180.0);
         class_243 var14 = new class_243(-class_3532.method_15374(var13), 0.0, class_3532.method_15362(var13));
         class_243 var15 = new class_243(var14.field_1350, 0.0, -var14.field_1352);
         float var16 = (float)(var12.field_1352 * var14.field_1352 + var12.field_1350 * var14.field_1350);
         float var17 = (float)(var12.field_1352 * var15.field_1352 + var12.field_1350 * var15.field_1350);
         float var18 = (float)var12.field_1351;
         boolean var19 = this.classicWingAnimation.isState();
         float var20 = var19 ? class_3532.method_15363(-var16 * 140.0F - var18 * 48.0F, -24.0F, 26.0F) : 0.0F;
         float var21 = var19 ? class_3532.method_15363(var17 * 90.0F, -10.0F, 10.0F) : 0.0F;
         float var22 = var19 ? class_3532.method_15363(Math.abs(var16) * 0.95F + Math.abs(var17) * 0.65F + Math.abs(var18) * 0.75F, 0.0F, 1.7F) : 0.0F;
         float var23 = (arg.field_6012 + f) * 0.22F * 1.6F + var22 * 0.4F;
         float var24 = var19 ? class_3532.method_15374(var23) : 0.0F;
         float var25 = var19 ? class_3532.method_15362(var23) : 0.0F;
         float var26 = 18.0F + var22 * 5.0F;
         float var27 = 13.0F + var20 * 0.3F + var25 * 4.0F;
         float var28 = var24 * 25.0F + var21 * 0.75F;
         class_4050 var29 = arg.method_18376();
         boolean var30 = arg.method_6128();
         boolean var31 = var29 == class_4050.field_18079 || var30;
         if (var31) {
            var26 -= 4.0F;
            var27 -= 6.0F;
            var28 *= 0.72F;
         }

         if (arg.method_5715()) {
            var26 -= 3.0F;
            var27 += 8.0F;
         }

         Wings2.ClassicWingPose var32 = this.resolveClassicWingPose(arg, f, var29);
         float var33 = var26 * var32.openMultiplier;
         float var34 = var32.scaleMultiplier * this.classicWingSize.get();
         float var35 = var32.sidePitch + var27 * 0.18F;
         float var36 = var32.sideRoll + var28 * 0.2F;
         int var37 = this.resolveCosmeticThemeColor();
         int var38 = ColorUtils.setAlphaColor(var37, 220);
         int var39 = ColorUtils.setAlphaColor(ColorUtils.interpolate(var37, -1, 0.28F), Math.round(48.4F));
         int var40 = ColorUtils.setAlphaColor(ColorUtils.interpolate(var37, -1, 0.55F), Math.round(57.199997F));
         int var41 = ColorUtils.setAlphaColor(ColorUtils.darken(var37, 0.62F), Math.round(136.4F));
         int var42 = ColorUtils.setAlphaColor(ColorUtils.interpolate(var37, -1, 0.28F), Math.round(44.0F));
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.blendFunc(770, 771);
         RenderSystem.setShader(class_10142.field_53876);
         arg2.method_22903();
         arg2.method_22904(var5, var7, var9);
         arg2.method_22907(class_7833.field_40716.rotationDegrees(180.0F - var11));
         if (var32.preTranslateY != 0.0F || var32.preTranslateZ != 0.0F) {
            arg2.method_46416(0.0F, var32.preTranslateY, var32.preTranslateZ);
         }

         if (var32.pitchRotation != 0.0F) {
            arg2.method_22907(class_7833.field_40714.rotationDegrees(var32.pitchRotation));
         }

         if (var32.rollRotation != 0.0F) {
            arg2.method_22907(class_7833.field_40718.rotationDegrees(var32.rollRotation));
         }

         arg2.method_46416(0.0F, var32.anchorY, var32.anchorZ);
         arg2.method_22905(var34, var34, var34);
         this.renderClassicWingSide(arg2, -1.0F, var33, var35, var36, var38, var39, var40, var41, var42, var32);
         this.renderClassicWingSide(arg2, 1.0F, var33, var35, var36, var38, var39, var40, var41, var42, var32);
         arg2.method_22909();
         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private float resolveClassicBodyYaw(class_1657 arg, float f) {
      float var3 = class_3532.method_17821(f, arg.field_6220, arg.field_6283);
      if (arg != mc.field_1724) {
         return var3;
      } else if (!this.selfClassicBodyYawInitialized) {
         this.selfClassicBodyYaw = var3;
         this.selfClassicBodyYawInitialized = true;
         return this.selfClassicBodyYaw;
      } else {
         float var4 = class_3532.method_15393(var3 - this.selfClassicBodyYaw);
         this.selfClassicBodyYaw = this.selfClassicBodyYaw + class_3532.method_15363(var4, -14.0F, 14.0F);
         return this.selfClassicBodyYaw;
      }
   }

   private Wings2.ClassicWingPose resolveClassicWingPose(class_1657 arg, float f, class_4050 arg2) {
      float var4 = arg.method_5695(f);
      if (arg.method_6128()) {
         float var8 = class_3532.method_15363(var4, -65.0F, 65.0F);
         return new Wings2.ClassicWingPose(1.18F, 0.1F, 0.0F, 0.0F, -(90.0F + var8), 0.0F, 0.76F, 0.92F, 0.1F, 0.58F, 0.05F, 0.0F, 0.06F, -5.0F, -2.0F, 0.13F);
      }

      if (arg2 != class_4050.field_18079 && !arg.method_20232()) {
         return arg.method_5715()
            ? new Wings2.ClassicWingPose(0.0F, 0.0F, 0.96F, 0.1F, 18.0F, 0.0F, 1.0F, 1.0F, 0.18F, 4.5F, 0.06F, 0.0F, 0.02F, -11.0F, -4.0F, 0.12F)
            : new Wings2.ClassicWingPose(0.0F, 0.0F, 1.18F, 0.1F, 0.0F, 0.0F, 1.0F, 1.0F, 0.18F, 4.5F, 0.06F, 0.0F, 0.02F, -11.0F, -4.0F, 0.12F);
      }

      float var5 = class_3532.method_15363(var4, -65.0F, 65.0F);
      float var6 = arg.method_20232() ? 1.1F : 1.18F;
      float var7 = arg.method_20232() ? 0.18F : 0.12F;
      return new Wings2.ClassicWingPose(var6, var7, 0.18F, 0.48F, -(90.0F + var5), 0.0F, 0.84F, 0.96F, 0.12F, 0.7F, 0.03F, 0.0F, 0.01F, -7.0F, -3.0F, 0.16F);
   }

   private void renderClassicWingSide(
      class_4587 arg, float f, float g, float h, float i, int j, int k, int l, int m, int n, Wings2.ClassicWingPose classicWingPose
   ) {
      arg.method_22903();
      arg.method_46416(f * classicWingPose.sideOffset, classicWingPose.sideYOffset, classicWingPose.sideZOffset);
      arg.method_22907(class_7833.field_40716.rotationDegrees(f * g));
      arg.method_22907(class_7833.field_40718.rotationDegrees(f * i));
      arg.method_22907(class_7833.field_40714.rotationDegrees(h));
      RenderSystem.blendFunc(770, 1);
      this.drawClassicWingLayer(arg, f, 1.22F, k, ColorUtils.setAlphaColor(k, 0));
      this.drawClassicWingLayer(arg, f, 0.84F, l, ColorUtils.setAlphaColor(l, 0));
      RenderSystem.blendFunc(770, 771);
      this.drawClassicWingLayer(arg, f, 1.0F, j, ColorUtils.setAlphaColor(j, 10));
      RenderSystem.blendFunc(770, 1);
      this.drawClassicWingOutline(arg, f, 1.0F, m);
      this.drawClassicWingRibs(arg, f, 0.96F, n);
      arg.method_22909();
   }

   private void drawClassicWingLayer(class_4587 arg, float f, float g, int i, int j) {
      Matrix4f var6 = arg.method_23760().method_23761();
      class_287 var7 = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int var8 = 0; var8 < CLASSIC_WING_SHAPE.length; var8++) {
         Wings2.ClassicWingPoint var9 = CLASSIC_WING_SHAPE[var8];
         Wings2.ClassicWingPoint var10 = CLASSIC_WING_SHAPE[(var8 + 1) % CLASSIC_WING_SHAPE.length];
         this.vertex(var7, var6, 0.0F, 0.0F, 0.0F, i);
         this.vertex(var7, var6, f * var9.x * g, var9.y * g, 0.0F, this.applyClassicWingPointAlpha(j, var9.alphaMultiplier));
         this.vertex(var7, var6, f * var10.x * g, var10.y * g, 0.0F, this.applyClassicWingPointAlpha(j, var10.alphaMultiplier));
      }

      class_286.method_43433(var7.method_60800());
   }

   private void drawClassicWingOutline(class_4587 arg, float f, float g, int i) {
      Matrix4f var5 = arg.method_23760().method_23761();
      class_287 var6 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      RenderSystem.lineWidth(1.35F);
      GL11.glEnable(2848);

      for (int var7 = 0; var7 < CLASSIC_WING_SHAPE.length; var7++) {
         Wings2.ClassicWingPoint var8 = CLASSIC_WING_SHAPE[var7];
         Wings2.ClassicWingPoint var9 = CLASSIC_WING_SHAPE[(var7 + 1) % CLASSIC_WING_SHAPE.length];
         this.addLine(var6, var5, f * var8.x * g, var8.y * g, 0.0F, f * var9.x * g, var9.y * g, 0.0F, i);
      }

      class_286.method_43433(var6.method_60800());
      GL11.glDisable(2848);
   }

   private void drawClassicWingRibs(class_4587 arg, float f, float g, int i) {
      Matrix4f var5 = arg.method_23760().method_23761();
      class_287 var6 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      int[] var7 = new int[]{2, 4, 7, 9, 11};
      RenderSystem.lineWidth(0.9F);

      for (int var11 : var7) {
         Wings2.ClassicWingPoint var12 = CLASSIC_WING_SHAPE[var11];
         this.vertex(var6, var5, 0.0F, 0.0F, 0.0F, ColorUtils.setAlphaColor(i, Math.max(8, (int)((i >> 24 & 0xFF) * 0.75F))));
         this.vertex(var6, var5, f * var12.x * g, var12.y * g, 0.0F, this.applyClassicWingPointAlpha(i, var12.alphaMultiplier));
      }

      class_286.method_43433(var6.method_60800());
   }

   private int applyClassicWingPointAlpha(int i, float f) {
      int var3 = i >> 24 & 0xFF;
      return ColorUtils.setAlphaColor(i, Math.max(0, Math.min(255, (int)(var3 * f))));
   }

   private void vertex(class_287 arg, Matrix4f matrix4f, float f, float g, float h, int i) {
      arg.method_22918(matrix4f, f, g, h).method_39415(i);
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

   private static final class ClassicWingPoint {
      private final float x;
      private final float y;
      private final float alphaMultiplier;

      private ClassicWingPoint(float f, float g, float h) {
         this.x = f;
         this.y = g;
         this.alphaMultiplier = h;
      }
   }

   private static final class ClassicWingPose {
      private final float preTranslateY;
      private final float preTranslateZ;
      private final float anchorY;
      private final float anchorZ;
      private final float pitchRotation;
      private final float rollRotation;
      private final float openMultiplier;
      private final float scaleMultiplier;
      private final float motionSpreadBoost;
      private final float flapAmplitude;
      private final float sideOffset;
      private final float sideYOffset;
      private final float sideZOffset;
      private final float sideRoll;
      private final float sidePitch;
      private final float flapSpeed;

      private ClassicWingPose(
         float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, float r, float s, float t, float u
      ) {
         this.preTranslateY = f;
         this.preTranslateZ = g;
         this.anchorY = h;
         this.anchorZ = i;
         this.pitchRotation = j;
         this.rollRotation = k;
         this.openMultiplier = l;
         this.scaleMultiplier = m;
         this.motionSpreadBoost = n;
         this.flapAmplitude = o;
         this.sideOffset = p;
         this.sideYOffset = q;
         this.sideZOffset = r;
         this.sideRoll = s;
         this.sidePitch = t;
         this.flapSpeed = u;
      }
   }
}
