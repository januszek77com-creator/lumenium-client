package polar.ru.api.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import net.minecraft.class_10142;
import net.minecraft.class_10149;
import net.minecraft.class_10151;
import net.minecraft.class_10156;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_5944;
import net.minecraft.class_6367;
import net.minecraft.class_293.class_5596;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class FakeLagShader {
   private static final float STRENGTH = 1.25F;
   private static final float RADIUS = 7.0F;
   private static final float HALO_EXPONENT = 1.64F;
   private static final float DEFAULT_BOX_ALPHA = 0.35F;
   private static final float DEFAULT_FILL = 0.08F;
   private static final float MAX_FILL = 0.35F;
   private static class_276 mask;
   private static class_276 half;
   private static class_276 glow;
   private static int bufW;
   private static int bufH;
   private static boolean failed;
   private static class_10156 keyDown;
   private static class_10156 keyUp;
   private static class_10156 keyGlow;

   private FakeLagShader() {
   }

   private static class_10156 key(String var0) {
      return new class_10156(class_2960.method_60655("lumenium", "core/fakelag/" + var0), class_290.field_1575, class_10149.field_53930);
   }

   private static boolean isTarget(Object var0) {
      if (var0 == null) {
         return false;
      }

      Map var1 = GhostRenderUtils.ghosts;
      return var1.get("fakelag") == var0 || var1.get("backtrack") == var0;
   }

   public static boolean draw(class_4587 var0, class_591 var1, float var2, float var3, float var4, float var5, Object var6) {
      if (!failed && isTarget(var6)) {
         class_310 var7 = class_310.method_1551();
         class_1041 var8 = var7.method_22683();
         int var9 = var8.method_4489();
         int var10 = var8.method_4506();
         if (var9 >= 2 && var10 >= 2) {
            try {
               if (keyDown == null) {
                  keyDown = key("blur_down");
                  keyUp = key("blur_up");
                  keyGlow = key("glow");
               }

               class_10151 var11 = var7.method_62887();
               if (var11.method_62947(keyDown) == null || var11.method_62947(keyUp) == null || var11.method_62947(keyGlow) == null) {
                  failed = true;
                  return false;
               }
            } catch (Throwable var22) {
               failed = true;
               return false;
            }

            int var23 = GL11.glGetInteger(36006);
            boolean var12 = false;

            try {
               ensureBuffers(var9, var10);
               mask.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
               mask.method_1230();
               mask.method_1235(true);
               RenderSystem.disableBlend();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.setShader(class_10142.field_53876);
               class_287 var13 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
               GhostRenderUtils.ghostFillPart(var0, var13, var1, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F);
               class_286.method_43433(var13.method_60800());
               blurPass(half, keyDown, mask.method_30277(), var9, var10, Math.max(1.0F, 1.96F));
               blurPass(glow, keyUp, half.method_30277(), half.field_1482, half.field_1481, Math.max(1.0F, 1.12F));
               var12 = true;
            } catch (Throwable var20) {
               failed = true;
            } finally {
               GL30.glBindFramebuffer(36160, var23);
               GL11.glViewport(0, 0, var9, var10);
            }

            if (!var12) {
               return false;
            }

            try {
               float var24 = Math.min(0.35F, Math.max(0.0F, var5 * 0.22857143F));
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(1, 771);
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               class_5944 var14 = RenderSystem.setShader(keyGlow);
               RenderSystem.setShaderTexture(0, mask.method_30277());
               RenderSystem.setShaderTexture(1, glow.method_30277());
               set4(var14, "GlowColor", var2, var3, var4, 1.0F);
               set4(var14, "Params", 1.25F, 1.64F, 1.0F / var9, 1.0F / var10);
               set4(var14, "Neon", 0.0F, 0.0F, 0.0F, var24);
               drawQuad();
               return true;
            } catch (Throwable var19) {
               failed = true;
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void blurPass(class_276 var0, class_10156 var1, int var2, int var3, int var4, float var5) {
      var0.method_1236(0.0F, 0.0F, 0.0F, 0.0F);
      var0.method_1230();
      var0.method_1235(true);
      RenderSystem.disableBlend();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      class_5944 var6 = RenderSystem.setShader(var1);
      RenderSystem.setShaderTexture(0, var2);
      class_284 var7 = var6.method_34582("HalfPixel");
      if (var7 != null) {
         var7.method_1255(0.5F / Math.max(1, var3), 0.5F / Math.max(1, var4));
      }

      class_284 var8 = var6.method_34582("Offset");
      if (var8 != null) {
         var8.method_1251(var5);
      }

      drawQuad();
   }

   private static void set4(class_5944 var0, String var1, float var2, float var3, float var4, float var5) {
      class_284 var6 = var0.method_34582(var1);
      if (var6 != null) {
         var6.method_35657(var2, var3, var4, var5);
      }
   }

   private static void drawQuad() {
      class_287 var0 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      var0.method_22912(0.0F, 0.0F, 0.0F).method_22913(0.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      var0.method_22912(1.0F, 0.0F, 0.0F).method_22913(1.0F, 0.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      var0.method_22912(1.0F, 1.0F, 0.0F).method_22913(1.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      var0.method_22912(0.0F, 1.0F, 0.0F).method_22913(0.0F, 1.0F).method_22915(1.0F, 1.0F, 1.0F, 1.0F);
      class_286.method_43433(var0.method_60800());
   }

   private static void ensureBuffers(int var0, int var1) {
      if (mask == null || bufW != var0 || bufH != var1) {
         release();
         mask = linear(new class_6367(var0, var1, false));
         half = linear(new class_6367(Math.max(1, var0 / 2), Math.max(1, var1 / 2), false));
         glow = linear(new class_6367(var0, var1, false));
         bufW = var0;
         bufH = var1;
      }
   }

   private static class_276 linear(class_276 var0) {
      RenderSystem.bindTexture(var0.method_30277());
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      RenderSystem.bindTexture(0);
      return var0;
   }

   private static void release() {
      if (mask != null) {
         mask.method_1238();
         mask = null;
      }

      if (half != null) {
         half.method_1238();
         half = null;
      }

      if (glow != null) {
         glow.method_1238();
         glow = null;
      }
   }
}
