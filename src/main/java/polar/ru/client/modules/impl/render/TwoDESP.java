package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1511;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.AntiBot;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class TwoDESP extends Module {
   public static TwoDESP INSTANCE = new TwoDESP();
   private static final int MAX_RECTS = 256;
   private static final float MARGIN = 0.5F;
   private final ListSetting targets = new ListSetting(
      "Targets",
      new BooleanSetting("Players", true),
      new BooleanSetting("Mobs", false),
      new BooleanSetting("Animals", false),
      new BooleanSetting("Crystals", true),
      new BooleanSetting("Items", false)
   );
   private final FloatSetting range = new FloatSetting("Range", 64.0F, 8.0F, 256.0F, 4.0F);
   private final ModeSetting style = new ModeSetting("Style", "Corners", "Corners", "Full", "Both", "Brackets", "Double");
   private final ModeSetting colorMode = new ModeSetting("Color", "Theme", "Theme", "Rainbow", "Health");
   private final BooleanSetting fill = new BooleanSetting("Fill", false);
   private final FloatSetting fillOpacity = new FloatSetting("Fill Opacity", 0.18F, 0.02F, 0.6F, 0.02F);
   private final FloatSetting cornerLength = new FloatSetting("Corner Size", 0.28F, 0.05F, 0.5F, 0.01F);
   private final FloatSetting thickness = new FloatSetting("Thickness", 2.0F, 1.0F, 5.0F, 0.5F);
   private final BooleanSetting glow = new BooleanSetting("Glow", true);
   private final BooleanSetting health = new BooleanSetting("Health Bar", true);
   private final ModeSetting barSide = new ModeSetting("Bar Side", "Left", "Left", "Right");
   private final BooleanSetting name = new BooleanSetting("Name", false);
   private final BooleanSetting distanceText = new BooleanSetting("Distance", false);
   private final float[] rects = new float[1024];
   private final float[] rectHp = new float[256];
   private final class_1297[] rectEnt = new class_1297[256];
   private final float[] scratchRect = new float[4];
   private int rectCount = 0;

   public TwoDESP() {
      super("2D ESP", "2D boxes around entities", Module.ModuleCategory.RENDER);
      this.addSettings(
         this.targets,
         this.range,
         this.style,
         this.colorMode,
         this.fill,
         this.fillOpacity,
         this.cornerLength,
         this.thickness,
         this.glow,
         this.health,
         this.barSide,
         this.name,
         this.distanceText
      );
   }

   @EventLink
   public void onRender2D(EventRender.Default var1) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_4587 var2 = var1.getContext().method_51448();
         Matrix4f var3 = var2.method_23760().method_23761();
         float var4 = mc.method_22683().method_4486();
         float var5 = mc.method_22683().method_4502();
         this.collectRects(var4, var5, var1.getPartialTicks());
         if (this.rectCount != 0) {
            boolean var6 = this.colorMode.is("Rainbow");
            int var7 = ColorUtils.getThemeColor();
            float var8 = (var7 >> 16 & 0xFF) / 255.0F;
            float var9 = (var7 >> 8 & 0xFF) / 255.0F;
            float var10 = (var7 & 0xFF) / 255.0F;
            float var11 = 1.0F;
            float var12 = 1.0F;
            float var13 = 1.0F;
            if (var6) {
               int var14 = ColorUtils.rainbow(15, 0, 0.65F, 1.0F, 1.0F);
               var11 = (var14 >> 16 & 0xFF) / 255.0F;
               var12 = (var14 >> 8 & 0xFF) / 255.0F;
               var13 = (var14 & 0xFF) / 255.0F;
            }

            float var27 = Math.max(1.0F, this.thickness.get());
            boolean var15 = this.fill.isState();
            class_289 var16 = class_289.method_1348();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.setShader(class_10142.field_53876);
            class_287 var17 = var16.method_60827(class_5596.field_27382, class_290.field_1576);

            for (int var18 = 0; var18 < this.rectCount; var18++) {
               float var19 = this.rects[var18 * 4];
               float var20 = this.rects[var18 * 4 + 1];
               float var21 = this.rects[var18 * 4 + 2];
               float var22 = this.rects[var18 * 4 + 3];
               if (var19 == var19
                  && var20 == var20
                  && var21 == var21
                  && var22 == var22
                  && !(Math.min(var21 - var19 - var4 * 0.9F, var22 - var20 - var5 * 0.9F) > 0.0F)
                  && !(var21 - var19 < 1.0F)
                  && !(var22 - var20 < 1.0F)) {
                  float var23;
                  float var24;
                  float var25;
                  if (var6) {
                     var23 = var11;
                     var24 = var12;
                     var25 = var13;
                  } else if (this.colorMode.is("Health") && this.rectEnt[var18] instanceof class_1309) {
                     float var26 = this.rectHp[var18];
                     var23 = 1.0F - var26;
                     var24 = var26;
                     var25 = 0.12F;
                  } else {
                     var23 = var8;
                     var24 = var9;
                     var25 = var10;
                  }

                  if (var15) {
                     this.quad(var17, var3, var19, var20, var21, var22, var23, var24, var25, this.fillOpacity.get());
                  }

                  if (this.glow.isState()) {
                     this.emitStyle(var17, var3, var19, var20, var21, var22, var27 * 2.75F, 0.08F, var23, var24, var25);
                     this.emitStyle(var17, var3, var19, var20, var21, var22, var27 * 1.75F, 0.16F, var23, var24, var25);
                  }

                  this.emitStyle(var17, var3, var19, var20, var21, var22, var27 * 0.5F, 1.0F, var23, var24, var25);
                  if (this.health.isState() && this.rectEnt[var18] instanceof class_1309) {
                     this.drawBar(var17, var3, var18, var19, var20, var21, var22);
                  }
               }
            }

            class_286.method_43433(var17.method_60800());
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexts(var2, var4, var5);
         }
      }
   }

   private void collectRects(float var1, float var2, float var3) {
      this.rectCount = 0;
      double var4 = this.range.get() * this.range.get();
      class_4184 var6 = mc.field_1773.method_19418();
      class_243 var7 = var6.method_19326();

      for (class_1297 var9 : mc.field_1687.method_18112()) {
         if (this.rectCount >= 256) {
            break;
         }

         if (var9 != null
            && var9 != mc.field_1724
            && !var9.method_31481()
            && var9.method_5805()
            && !(var9.method_5858(mc.field_1724) > var4)
            && !(var9 instanceof class_1309 var10 && AntiBot.checkBot(var10))
            && (
               !(polar.INSTANCE != null && var9 instanceof class_1657 var11)
                  || polar.INSTANCE.friendStorage == null
                  || !polar.INSTANCE.friendStorage.isFriend(var11.method_7334().getName())
            )
            && this.matchesTarget(var9)) {
            float[] var12 = this.projectBox(lerpedBox(var9, var3), var7, var1, var2, var3);
            if (var12 != null) {
               int var13 = this.rectCount * 4;
               this.rects[var13] = var12[0];
               this.rects[var13 + 1] = var12[1];
               this.rects[var13 + 2] = var12[2];
               this.rects[var13 + 3] = var12[3];
               if (var9 instanceof class_1309 var14) {
                  float var15 = Math.max(1.0F, var14.method_6063());
                  this.rectHp[this.rectCount] = class_3532.method_15363(var14.method_6032() / var15, 0.0F, 1.0F);
               } else {
                  this.rectHp[this.rectCount] = 0.0F;
               }

               this.rectEnt[this.rectCount] = var9;
               this.rectCount++;
            }
         }
      }
   }

   private boolean matchesTarget(class_1297 var1) {
      if (var1 instanceof class_1657) {
         return this.targets.is("Players");
      } else if (var1 instanceof class_1511) {
         return this.targets.is("Crystals");
      } else if (var1 instanceof class_1542) {
         return this.targets.is("Items");
      } else {
         return var1 instanceof class_1569 ? this.targets.is("Mobs") : var1 instanceof class_1429 && this.targets.is("Animals");
      }
   }

   private float[] projectBox(class_238 var1, class_243 var2, float var3, float var4, float var5) {
      class_4184 var6 = mc.field_1773.method_19418();
      float var7 = (float)Math.toRadians(var6.method_19330());
      float var8 = (float)Math.toRadians(var6.method_19329());
      float var9 = class_3532.method_15362(var7);
      float var10 = class_3532.method_15374(var7);
      float var11 = class_3532.method_15362(var8);
      float var12 = class_3532.method_15374(var8);
      float var13 = -var10 * var11;
      float var14 = -var12;
      float var15 = var9 * var11;
      float var16 = -var9;
      float var17 = -var10;
      float var18 = -var10 * var12;
      float var19 = var11;
      float var20 = var9 * var12;
      double var21 = ((Integer)mc.field_1690.method_41808().method_41753()).intValue();
      double var23 = Math.tan(Math.toRadians(var21) / 2.0);
      float var25 = (float)(var4 / 2.0 / Math.max(0.001, var23));
      float var26 = Float.MAX_VALUE;
      float var27 = Float.MAX_VALUE;
      float var28 = -Float.MAX_VALUE;
      float var29 = -Float.MAX_VALUE;

      for (int var30 = 0; var30 < 8; var30++) {
         double var31 = (var30 & 1) == 0 ? var1.field_1323 : var1.field_1320;
         double var33 = (var30 & 2) == 0 ? var1.field_1322 : var1.field_1325;
         double var35 = (var30 & 4) == 0 ? var1.field_1321 : var1.field_1324;
         double var37 = var31 - var2.field_1352;
         double var39 = var33 - var2.field_1351;
         double var41 = var35 - var2.field_1350;
         float var43 = (float)(var37 * var13 + var39 * var14 + var41 * var15);
         float var44 = (float)(var37 * var16 + var41 * var17);
         float var45 = (float)(var37 * var18 + var39 * var19 + var41 * var20);
         if (var43 < 0.1F) {
            var43 = 0.1F;
            var44 = -var44;
            var45 = -var45;
         }

         float var46 = var3 / 2.0F + var44 / var43 * var25;
         float var47 = var4 / 2.0F - var45 / var43 * var25;
         var26 = Math.min(var26, var46);
         var28 = Math.max(var28, var46);
         var27 = Math.min(var27, var47);
         var29 = Math.max(var29, var47);
      }

      this.scratchRect[0] = var26 - 0.5F;
      this.scratchRect[1] = var27 - 0.5F;
      this.scratchRect[2] = var28 + 0.5F;
      this.scratchRect[3] = var29 + 0.5F;
      return this.scratchRect;
   }

   private void emitStyle(
      class_287 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      boolean var12 = var8 >= 1.0F;
      if (!var12) {
         this.emitFullOutline(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, var8 * 0.9F);
      } else if (this.style.is("Full")) {
         this.emitFullOutline(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, 1.0F);
      } else if (this.style.is("Both")) {
         this.emitFullOutline(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11, 0.55F);
         this.emitCorners(var1, var2, var3, var4, var5, var6, 0.0F, var7, var9, var10, var11, 1.0F);
      } else if (this.style.is("Brackets")) {
         this.emitCorners(var1, var2, var3, var4, var5, var6, 2.5F, var7, var9, var10, var11, 1.0F);
      } else if (this.style.is("Double")) {
         this.emitCorners(var1, var2, var3, var4, var5, var6, 0.0F, var7, var9, var10, var11, 1.0F);
         float var13 = 3.0F;
         if (var5 - var3 > var13 * 4.0F && var6 - var4 > var13 * 4.0F) {
            this.emitCorners(var1, var2, var3 + var13, var4 + var13, var5 - var13, var6 - var13, 0.0F, var7 * 0.75F, var9, var10, var11, 0.6F);
         }
      } else {
         this.emitCorners(var1, var2, var3, var4, var5, var6, 0.0F, var7, var9, var10, var11, 1.0F);
      }
   }

   private void emitFullOutline(
      class_287 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      quadLine(var1, var2, var3, var4, var5, var4, var7, var8, var9, var10, var11);
      quadLine(var1, var2, var5, var4, var5, var6, var7, var8, var9, var10, var11);
      quadLine(var1, var2, var5, var6, var3, var6, var7, var8, var9, var10, var11);
      quadLine(var1, var2, var3, var6, var3, var4, var7, var8, var9, var10, var11);
   }

   private void emitCorners(
      class_287 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11, float var12
   ) {
      float var13 = var3 - var7;
      float var14 = var4 - var7;
      float var15 = var5 + var7;
      float var16 = var6 + var7;
      float var17 = var15 - var13;
      float var18 = var16 - var14;
      float var19 = Math.max(3.0F, Math.min(var17, var18) * this.cornerLength.get());
      quadLine(var1, var2, var13, var14, var13 + var19, var14, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var13, var14, var13, var14 + var19, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var15, var14, var15 - var19, var14, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var15, var14, var15, var14 + var19, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var13, var16, var13 + var19, var16, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var13, var16, var13, var16 - var19, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var15, var16, var15 - var19, var16, var8, var9, var10, var11, var12);
      quadLine(var1, var2, var15, var16, var15, var16 - var19, var8, var9, var10, var11, var12);
   }

   private void drawBar(class_287 var1, Matrix4f var2, int var3, float var4, float var5, float var6, float var7) {
      float var8 = 2.5F;
      float var9 = 3.0F;
      boolean var10 = this.barSide.is("Left");
      float var11;
      if (var10) {
         var11 = var4 - var9 - var8;
      } else {
         var11 = var6 + var9;
      }

      float var12 = this.rectHp[var3];
      this.quad(var1, var2, var11, var7, var11 + var8, var5, 0.0F, 0.0F, 0.0F, 0.65F);
      float var13 = var7 + (var5 - var7) * var12;
      float var14 = 1.0F - var12;
      this.quad(var1, var2, var11, var7, var11 + var8, var13, var14, var12, 0.15F, 1.0F);
   }

   private void drawTexts(class_4587 var1, float var2, float var3) {
      if (this.name.isState() || this.distanceText.isState()) {
         Font var4 = Fonts.getFont("suisse", 14);
         if (var4 != null) {
            for (int var5 = 0; var5 < this.rectCount; var5++) {
               float var6 = this.rects[var5 * 4];
               float var7 = this.rects[var5 * 4 + 1];
               float var8 = this.rects[var5 * 4 + 2];
               float var9 = this.rects[var5 * 4 + 3];
               if (!(var8 - var6 < 1.0F) && !(var9 - var7 < 1.0F)) {
                  class_1297 var10 = this.rectEnt[var5];
                  if (var10 != null) {
                     float var11 = (var6 + var8) * 0.5F;
                     if (this.name.isState()) {
                        String var12 = var10.method_5477().getString();
                        if (var12 != null && !var12.isEmpty()) {
                           float var13 = var4.getWidth(var12);
                           float var14 = class_3532.method_15363(var11 - var13 * 0.5F, 1.0F, Math.max(1.0F, var2 - var13 - 1.0F));
                           float var15 = Math.max(1.0F, var7 - var4.getFontHeight() - 2.0F);
                           var4.draw(var1, var12, var14 + 1.0F, var15 + 1.0F, -16777216);
                           var4.draw(var1, var12, var14, var15, -1513240);
                        }
                     }

                     if (this.distanceText.isState()) {
                        float var17 = (float)Math.sqrt(var10.method_5858(mc.field_1724));
                        String var18 = (int)var17 + "m";
                        float var19 = var4.getWidth(var18);
                        float var20 = class_3532.method_15363(var11 - var19 * 0.5F, 1.0F, Math.max(1.0F, var2 - var19 - 1.0F));
                        float var16 = Math.min(var3 - var4.getFontHeight() - 1.0F, var9 + 2.0F);
                        var4.draw(var1, var18, var20 + 1.0F, var16 + 1.0F, -16777216);
                        var4.draw(var1, var18, var20, var16, -1513240);
                     }
                  }
               }
            }
         }
      }
   }

   private static void quadLine(
      class_287 var0, Matrix4f var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
   ) {
      if (!(var10 <= 0.004F)) {
         float var11 = var4 - var2;
         float var12 = var5 - var3;
         float var13 = class_3532.method_15355(var11 * var11 + var12 * var12);
         if (!(var13 < 1.0E-4F)) {
            float var14 = -var12 / var13 * var6;
            float var15 = var11 / var13 * var6;
            var0.method_22918(var1, var2 - var14, var3 - var15, 0.0F).method_22915(var7, var8, var9, var10);
            var0.method_22918(var1, var4 - var14, var5 - var15, 0.0F).method_22915(var7, var8, var9, var10);
            var0.method_22918(var1, var4 + var14, var5 + var15, 0.0F).method_22915(var7, var8, var9, var10);
            var0.method_22918(var1, var2 + var14, var3 + var15, 0.0F).method_22915(var7, var8, var9, var10);
         }
      }
   }

   private void quad(class_287 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10) {
      if (!(var10 <= 0.004F)) {
         var1.method_22918(var2, var3, var4, 0.0F).method_22915(var7, var8, var9, var10);
         var1.method_22918(var2, var3, var6, 0.0F).method_22915(var7, var8, var9, var10);
         var1.method_22918(var2, var5, var6, 0.0F).method_22915(var7, var8, var9, var10);
         var1.method_22918(var2, var5, var4, 0.0F).method_22915(var7, var8, var9, var10);
      }
   }

   private static class_238 lerpedBox(class_1297 var0, float var1) {
      class_238 var2 = var0.method_5829();
      class_243 var3 = var0.method_30950(var1);
      class_243 var4 = var0.method_19538();
      return var2.method_989(var3.field_1352 - var4.field_1352, var3.field_1351 - var4.field_1351, var3.field_1350 - var4.field_1350);
   }
}
