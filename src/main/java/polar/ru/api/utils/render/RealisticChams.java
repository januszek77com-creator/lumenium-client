package polar.ru.api.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_761;
import net.minecraft.class_9958;
import net.minecraft.class_4597.class_4598;
import org.lwjgl.opengl.GL11;
import polar.ru.api.events.implement.Event3DRender;

public final class RealisticChams {
   private RealisticChams() {
   }

   public static void begin(boolean var0) {
      if (var0) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         GL11.glClear(256);
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
      }
   }

   public static void render(Event3DRender var0, class_1657 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1687 != null && var1 != null) {
         if (var1 instanceof class_742 && (Object)var2.method_1561().method_3953(var1) instanceof class_1007 var4) {
            float var5 = var0.getTickDelta();
            class_4587 var6 = var0.getMatrices();
            class_4184 var7 = var0.getCamera();
            class_243 var8 = var7.method_19326();
            class_243 var9 = var1.method_30950(var5);
            class_9958 var10 = RenderSystem.getShaderFog();

            try {
               RenderSystem.setShaderFog(class_9958.field_53065);
               class_308.method_1452();
               int var11 = class_761.method_23794(var2.field_1687, class_2338.method_49637(var9.field_1352, var9.field_1351 + 1.0, var9.field_1350));
               class_4598 var12 = var2.method_22940().method_23000();
               class_10055 var13 = var4.method_62608();
               var4.method_62604((class_742)var1, var13, var5);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(true);
               var6.method_22903();
               var6.method_22904(var9.field_1352 - var8.field_1352, var9.field_1351 - var8.field_1351, var9.field_1350 - var8.field_1350);
               var4.method_4054(var13, var6, var12, var11);
               var6.method_22909();
               var12.method_22993();
            } finally {
               RenderSystem.setShaderFog(var10);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableCull();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
            }
         }
      }
   }
}
