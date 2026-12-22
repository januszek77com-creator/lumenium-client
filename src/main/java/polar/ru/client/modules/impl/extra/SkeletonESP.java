package polar.ru.client.modules.impl.extra;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.AntiBot;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class SkeletonESP extends Module {
   private final FloatSetting width = new FloatSetting("Line Width", 2.0F, 0.5F, 5.0F, 0.5F);
   private final BooleanSetting walls = new BooleanSetting("Through Walls", true);

   public SkeletonESP() {
      super("SkeletonESP", "Draws player skeletons, visible through walls", Module.ModuleCategory.RENDER);
      this.addSettings(this.width, this.walls);
   }

   @EventLink
   public void onRender3D(Event3DRender var1) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_243 var2 = var1.getCamera().method_19326();
         float var3 = var1.getTickDelta();
         int var4 = ColorUtils.getThemeColor();
         int var5 = var4 >> 16 & 0xFF;
         int var6 = var4 >> 8 & 0xFF;
         int var7 = var4 & 0xFF;
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         if (this.walls.isState()) {
            RenderSystem.disableDepthTest();
         } else {
            RenderSystem.enableDepthTest();
         }

         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         RenderSystem.lineWidth(this.width.get());
         class_4587 var8 = var1.getMatrices();
         var8.method_22903();
         var8.method_22904(-var2.field_1352, -var2.field_1351, -var2.field_1350);
         Matrix4f var9 = var8.method_23760().method_23761();
         class_287 var10 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
         boolean var11 = false;

         for (Object var13 : mc.field_1687.method_18112()) {
            if (var13 instanceof class_1657 var14 && var14 != mc.field_1724 && var14.method_5805() && !var14.method_7325() && !AntiBot.checkBot(var14)) {
               class_243 var15 = MathUtils.interpolate(var14, var3);
               drawSkeleton(var10, var9, var15, var14.method_36454(), var14.method_17682() / 1.8F, var5, var6, var7);
               var11 = true;
            }
         }

         if (var11) {
            class_286.method_43433(var10.method_60800());
         }

         var8.method_22909();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(1.0F);
      }
   }

   private static void drawSkeleton(class_287 var0, Matrix4f var1, class_243 var2, float var3, float var4, int var5, int var6, int var7) {
      double var8 = Math.toRadians(var3);
      double var10 = Math.cos(var8);
      double var12 = Math.sin(var8);
      double var14 = -Math.sin(var8);
      double var16 = Math.cos(var8);
      double[] var18 = new double[3];
      double[][] var19 = new double[][]{
         {0.0, 1.4, 0.0},
         {0.0, 0.75, 0.0},
         {-0.3, 1.38, 0.0},
         {0.3, 1.38, 0.0},
         {-0.32, 0.72, 0.05},
         {0.32, 0.72, 0.05},
         {-0.12, 0.75, 0.0},
         {0.12, 0.75, 0.0},
         {-0.12, 0.0, 0.0},
         {0.12, 0.0, 0.0}
      };
      int[][] var20 = new int[][]{{0, 1}, {2, 3}, {2, 4}, {3, 5}, {6, 7}, {6, 8}, {7, 9}};

      for (int[] var24 : var20) {
         line(var0, var1, var2, var10, var12, var14, var16, var4, var19[var24[0]], var19[var24[1]], var5, var6, var7);
      }

      line(var0, var1, var2, var10, var12, var14, var16, var4, new double[]{0.0, 1.4, 0.0}, new double[]{0.0, 1.8, 0.0}, var5, var6, var7);
   }

   private static void line(
      class_287 var0,
      Matrix4f var1,
      class_243 var2,
      double var3,
      double var5,
      double var7,
      double var9,
      float var11,
      double[] var12,
      double[] var13,
      int var14,
      int var15,
      int var16
   ) {
      vert(var0, var1, var2, var3, var5, var7, var9, var11, var12, var14, var15, var16);
      vert(var0, var1, var2, var3, var5, var7, var9, var11, var13, var14, var15, var16);
   }

   private static void vert(
      class_287 var0,
      Matrix4f var1,
      class_243 var2,
      double var3,
      double var5,
      double var7,
      double var9,
      float var11,
      double[] var12,
      int var13,
      int var14,
      int var15
   ) {
      float var16 = (float)(var2.field_1352 + var3 * var12[0] + var7 * var12[2]);
      float var17 = (float)(var2.field_1351 + var12[1] * var11);
      float var18 = (float)(var2.field_1350 + var5 * var12[0] + var9 * var12[2]);
      var0.method_22918(var1, var16, var17, var18).method_1336(var13, var14, var15, 255);
   }
}
