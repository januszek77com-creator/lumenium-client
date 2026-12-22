package polar.ru.api.utils.render.world;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_10156;
import net.minecraft.class_284;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_5944;
import net.minecraft.class_9958;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.ShaderUtils;
import polar.ru.client.modules.impl.render.WorldTweaks;

public class WorldShaderRenderer implements QClient {
   private static final float SKY_RADIUS = 100.0F;
   private static final int STACKS = 28;
   private static final int SLICES = 56;
   private static WorldShaderRenderer instance;
   private static float[] sphereVertices;
   private final Matrix4f skyMatrix = new Matrix4f();
   private static final float[] FOG_ELEVATION = new float[]{-0.6F, 0.0F, 0.3F, 0.8F};
   private static final float[] FOG_ALPHA = new float[]{1.0F, 0.95F, 0.6F, 0.0F};
   private static final float[] FOG_COS = new float[57];
   private static final float[] FOG_SIN = new float[57];

   public static WorldShaderRenderer getInstance() {
      if (instance == null) {
         instance = new WorldShaderRenderer();
      }

      return instance;
   }

   public boolean shouldRender() {
      WorldTweaks tweaks = ModuleClass.worldTweaks;
      return tweaks != null && tweaks.shouldUseCustomSky() && mc.field_1687 != null;
   }

   public boolean shouldRenderFogOnly() {
      WorldTweaks tweaks = ModuleClass.worldTweaks;
      return mc.field_1687 != null && FogHelper.isActive() && (tweaks == null || !tweaks.shouldUseCustomSky());
   }

   public void renderFogOnly(class_4184 camera) {
      if (mc.field_1687 != null && FogHelper.isActive() && FogHelper.canApply(camera)) {
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 771);
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         this.drawSkyFog(camera, FogHelper.getColor(), FogHelper.getSkyStrength());
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   public void render(class_4184 camera, float tickDelta, class_9958 fog) {
      WorldTweaks tweaks = ModuleClass.worldTweaks;
      if (tweaks != null && tweaks.shouldUseCustomSky() && mc.field_1687 != null) {
         class_10156 shaderKey = this.getShaderKey(tweaks);
         class_5944 shader = mc.method_62887().method_62947(shaderKey);
         this.setUniforms(shader, tweaks, camera, tickDelta, fog);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 771);
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.setShader(shaderKey);
         this.drawSkySphere(camera);
         if (FogHelper.isActive() && FogHelper.canApply(camera)) {
            this.drawSkyFog(camera, FogHelper.getColor(), FogHelper.getSkyStrength());
         }

         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      }
   }

   private class_10156 getShaderKey(WorldTweaks tweaks) {
      if (tweaks.getSkyMode().equals("Super Taffne")) {
         return ShaderUtils.skyTaffne;
      } else if (tweaks.getSkyMode().equals("Summer")) {
         return ShaderUtils.skySummer;
      } else {
         return tweaks.getSkyMode().equals("Plasma") ? ShaderUtils.skyPlasma : ShaderUtils.skyShader;
      }
   }

   private void setUniforms(class_5944 shader, WorldTweaks tweaks, class_4184 camera, float tickDelta, class_9958 fog) {
      float time = ((float)(mc.field_1687.method_8510() % 120000L) + tickDelta) * tweaks.getSkySpeed() * 0.08F;
      int primary = this.getThemeColor(0);
      int secondary = this.getThemeColor(140);
      int accent = this.getAccentColor(tweaks, fog);
      this.setFloat(shader, "time", time);
      this.setFloat(shader, "scale", tweaks.getSkyScale());
      this.setFloat(shader, "mode", tweaks.getSkyModeIndex());
      this.setFloat(shader, "alpha", 1.0F);
      this.setColor(shader, "primaryColor", primary);
      this.setColor(shader, "secondaryColor", secondary);
      this.setColor(shader, "accentColor", accent);
      this.setColor(shader, "u_Color", primary);
      this.setColor(shader, "u_Color2", secondary);
      this.setFloat(shader, "u_Scale", tweaks.getSkyScale());
      this.setFloat(shader, "u_Time", time);
      this.setFloat(shader, "u_Night", !tweaks.isSummerNightSky() && !tweaks.getSkyMode().equals("Blizzard") ? 0.0F : 1.0F);
      this.setVec2(shader, "u_CameraDir", (float)Math.toRadians(camera.method_19330()), (float)Math.toRadians(camera.method_19329()));
      this.setFloat(shader, "u_Fov", ((Integer)mc.field_1690.method_41808().method_41753()).floatValue());
      this.setVec2(shader, "u_Resolution", mc.method_22683().method_4489(), mc.method_22683().method_4506());
      this.setFloat(shader, "uTime", time);
      this.setFloat(shader, "uAlpha", 1.0F);
      this.setFloat(shader, "uSpeed", Math.max(0.001F, tweaks.getSkySpeed()));
      this.setFloat(shader, "uScale", 4.5F * tweaks.getSkyScale());
      this.setFloat(shader, "uIntensity", tweaks.isSummerNightSky() ? 0.55F : 0.8F);
      this.setVec2(shader, "uCameraDir", (float)Math.toRadians(camera.method_19330()), (float)Math.toRadians(camera.method_19329()));
      this.setFloat(shader, "uFov", ((Integer)mc.field_1690.method_41808().method_41753()).floatValue());
      this.setVec2(shader, "uResolution", mc.method_22683().method_4489(), mc.method_22683().method_4506());
      this.setVec3(shader, "uColor", primary);
   }

   private int getAccentColor(WorldTweaks tweaks, class_9958 fog) {
      if (tweaks.getSkyMode().equals("Sakura")) {
         return ColorUtils.rgba(255, 150, 210, 255);
      } else if (tweaks.getSkyMode().equals("Blizzard")) {
         return ColorUtils.rgba(195, 225, 255, 255);
      } else if (tweaks.getSkyMode().equals("Ether")) {
         return ColorUtils.rgba(165, 235, 255, 255);
      } else {
         return fog != null
            ? ColorUtils.rgba((int)(fog.comp_3012() * 255.0F), (int)(fog.comp_3013() * 255.0F), (int)(fog.comp_3014() * 255.0F), 255)
            : this.getThemeColor(260);
      }
   }

   private int getThemeColor(int offset) {
      try {
         return ColorUtils.getThemeColor(offset);
      } catch (Exception var3) {
         return ColorUtils.getColor(255, 255, 255, 255);
      }
   }

   private static float[] getSphereVertices() {
      float[] cached = sphereVertices;
      if (cached != null) {
         return cached;
      }

      float[] out = new float[18816];
      int n = 0;

      for (int i = 0; i < 28; i++) {
         float phi0 = (float)(Math.PI * i / 28.0);
         float phi1 = (float)(Math.PI * (i + 1) / 28.0);

         for (int j = 0; j < 56; j++) {
            float theta0 = (float)((Math.PI * 2) * j / 56.0);
            float theta1 = (float)((Math.PI * 2) * (j + 1) / 56.0);
            n = putSphereVertex(out, n, theta0, phi0);
            n = putSphereVertex(out, n, theta1, phi0);
            n = putSphereVertex(out, n, theta1, phi1);
            n = putSphereVertex(out, n, theta0, phi1);
         }
      }

      sphereVertices = out;
      return out;
   }

   private static int putSphereVertex(float[] out, int n, float theta, float phi) {
      float sinPhi = class_3532.method_15374(phi);
      out[n++] = 100.0F * class_3532.method_15362(theta) * sinPhi;
      out[n++] = 100.0F * class_3532.method_15362(phi);
      out[n++] = 100.0F * class_3532.method_15374(theta) * sinPhi;
      return n;
   }

   private void drawSkySphere(class_4184 camera) {
      Matrix4f matrix = this.skyMatrix.identity().rotation(camera.method_23767());
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1592);
      float[] v = getSphereVertices();

      for (int i = 0; i < v.length; i += 3) {
         buffer.method_22918(matrix, v[i], v[i + 1], v[i + 2]);
      }

      class_286.method_43433(buffer.method_60800());
   }

   private void drawSkyFog(class_4184 camera, int themeColor, float strength) {
      float r = ColorUtils.redf(themeColor);
      float g = ColorUtils.greenf(themeColor);
      float b = ColorUtils.bluef(themeColor);
      Matrix4f matrix = this.skyMatrix.identity().rotation(camera.method_23767());
      RenderSystem.setShader(class_10142.field_53876);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);

      for (int row = 0; row < FOG_ELEVATION.length - 1; row++) {
         float yLow = FOG_ELEVATION[row];
         float yHigh = FOG_ELEVATION[row + 1];
         float aLow = FOG_ALPHA[row] * strength;
         float aHigh = FOG_ALPHA[row + 1] * strength;
         float cosLow = (float)Math.sqrt(1.0F - yLow * yLow);
         float cosHigh = (float)Math.sqrt(1.0F - yHigh * yHigh);

         for (int j = 0; j < 56; j++) {
            float c0 = FOG_COS[j];
            float s0 = FOG_SIN[j];
            float c1 = FOG_COS[j + 1];
            float s1 = FOG_SIN[j + 1];
            buffer.method_22918(matrix, 100.0F * c0 * cosLow, 100.0F * yLow, 100.0F * s0 * cosLow).method_22915(r, g, b, aLow);
            buffer.method_22918(matrix, 100.0F * c1 * cosLow, 100.0F * yLow, 100.0F * s1 * cosLow).method_22915(r, g, b, aLow);
            buffer.method_22918(matrix, 100.0F * c1 * cosHigh, 100.0F * yHigh, 100.0F * s1 * cosHigh).method_22915(r, g, b, aHigh);
            buffer.method_22918(matrix, 100.0F * c0 * cosHigh, 100.0F * yHigh, 100.0F * s0 * cosHigh).method_22915(r, g, b, aHigh);
         }
      }

      class_286.method_43433(buffer.method_60800());
   }

   private void setColor(class_5944 shader, String name, int color) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         int alpha = ColorUtils.alpha(color);
         if (alpha == 0) {
            alpha = 255;
         }

         uniform.method_35657(ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color), alpha / 255.0F);
      }
   }

   private void setFloat(class_5944 shader, String name, float value) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1251(value);
      }
   }

   private void setVec2(class_5944 shader, String name, float x, float y) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1255(x, y);
      }
   }

   private void setVec3(class_5944 shader, String name, int color) {
      class_284 uniform = shader.method_34582(name);
      if (uniform != null) {
         uniform.method_1249(ColorUtils.redf(color), ColorUtils.greenf(color), ColorUtils.bluef(color));
      }
   }

   static {
      for (int j = 0; j <= 56; j++) {
         float theta = (float)((Math.PI * 2) * j / 56.0);
         FOG_COS[j] = class_3532.method_15362(theta);
         FOG_SIN[j] = class_3532.method_15374(theta);
      }
   }
}
