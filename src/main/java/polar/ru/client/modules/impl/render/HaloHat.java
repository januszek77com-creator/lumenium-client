package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_9958;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class HaloHat extends Module {
   public static HaloHat INSTANCE = new HaloHat();
   private static final int RING_SEGMENTS = 48;
   private static final int TUBE_SEGMENTS = 14;
   private static final float RING_RADIUS = 0.48F;
   private static final float HEAD_OFFSET = 0.42F;
   private final FloatSetting thickness = new FloatSetting("Thickness", 0.5F, 0.1F, 1.0F, 0.05F);
   private final FloatSetting height = new FloatSetting("Height", 0.0F, -1.0F, 2.0F, 0.05F);
   private final BooleanSetting showInFirstPerson = new BooleanSetting("Show in First Person", true);
   private float angle = 0.0F;

   public HaloHat() {
      super("Halo Hat", "Rotating halo above your head", Module.ModuleCategory.RENDER);
      this.addSettings(this.thickness, this.height, this.showInFirstPerson);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.angle = 0.0F;
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.showInFirstPerson.isState() || !mc.field_1690.method_31044().method_31034()) {
            this.angle += 1.8F;
            if (this.angle >= 360.0F) {
               this.angle -= 360.0F;
            }

            float tubeRadius = class_3532.method_15363(this.thickness.get(), 0.1F, 1.0F) * 0.5F;
            float heightOffset = class_3532.method_15363(this.height.get(), -1.0F, 2.0F);
            class_4587 matrices = event.getMatrices();
            class_243 camera = event.getCamera().method_19326();
            float tickDelta = event.getTickDelta();
            class_243 head = mc.field_1724.method_30950(tickDelta).method_1031(0.0, mc.field_1724.method_17682() + 0.42F + heightOffset, 0.0);
            matrices.method_22903();
            matrices.method_22904(head.field_1352 - camera.field_1352, head.field_1351 - camera.field_1351, head.field_1350 - camera.field_1350);
            matrices.method_22907(class_7833.field_40716.rotationDegrees(this.angle));
            class_9958 previousFog = RenderSystem.getShaderFog();
            RenderSystem.setShaderFog(class_9958.field_53065);

            try {
               this.renderTorus(matrices, 0.48F, tubeRadius);
            } finally {
               RenderSystem.setShaderFog(previousFog);
            }

            matrices.method_22909();
         }
      }
   }

   private void renderTorus(class_4587 matrices, float majorRadius, float tubeRadius) {
      int theme = -1;
      float r = (theme >> 16 & 0xFF) / 255.0F;
      float g = (theme >> 8 & 0xFF) / 255.0F;
      float b = (theme & 0xFF) / 255.0F;
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_289 tessellator = class_289.method_1348();
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(class_4535.SRC_ALPHA, class_4534.ONE);
      RenderSystem.enableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_287 tube = tessellator.method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i = 0; i < 48; i++) {
         float a1 = (float)(i * 2.0 * Math.PI / 48.0);
         float a2 = (float)((i + 1) * 2.0 * Math.PI / 48.0);
         float cos1 = (float)Math.cos(a1);
         float sin1 = (float)Math.sin(a1);
         float cos2 = (float)Math.cos(a2);
         float sin2 = (float)Math.sin(a2);

         for (int j = 0; j < 14; j++) {
            float t1 = (float)(j * 2.0 * Math.PI / 14.0);
            float t2 = (float)((j + 1) * 2.0 * Math.PI / 14.0);
            float x11 = (majorRadius + tubeRadius * (float)Math.cos(t1)) * cos1;
            float y11 = tubeRadius * (float)Math.sin(t1);
            float z11 = (majorRadius + tubeRadius * (float)Math.cos(t1)) * sin1;
            float x21 = (majorRadius + tubeRadius * (float)Math.cos(t1)) * cos2;
            float y21 = y11;
            float z21 = (majorRadius + tubeRadius * (float)Math.cos(t1)) * sin2;
            float x12 = (majorRadius + tubeRadius * (float)Math.cos(t2)) * cos1;
            float y12 = tubeRadius * (float)Math.sin(t2);
            float z12 = (majorRadius + tubeRadius * (float)Math.cos(t2)) * sin1;
            float x22 = (majorRadius + tubeRadius * (float)Math.cos(t2)) * cos2;
            float y22 = y12;
            float z22 = (majorRadius + tubeRadius * (float)Math.cos(t2)) * sin2;
            float s11 = this.tubeShade(t1, a1);
            float s21 = this.tubeShade(t1, a2);
            float s12 = this.tubeShade(t2, a1);
            float s22 = this.tubeShade(t2, a2);
            tube.method_22918(matrix, x11, y11, z11).method_22915(r * s11, g * s11, b * s11, 0.9F);
            tube.method_22918(matrix, x21, y21, z21).method_22915(r * s21, g * s21, b * s21, 0.9F);
            tube.method_22918(matrix, x22, y22, z22).method_22915(r * s22, g * s22, b * s22, 0.9F);
            tube.method_22918(matrix, x11, y11, z11).method_22915(r * s11, g * s11, b * s11, 0.9F);
            tube.method_22918(matrix, x22, y22, z22).method_22915(r * s22, g * s22, b * s22, 0.9F);
            tube.method_22918(matrix, x12, y12, z12).method_22915(r * s12, g * s12, b * s12, 0.9F);
         }
      }

      class_286.method_43433(tube.method_60800());
      class_287 glow = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

      for (int i = 0; i < 48; i++) {
         float a1 = (float)(i * 2.0 * Math.PI / 48.0);
         float a2 = (float)((i + 1) * 2.0 * Math.PI / 48.0);
         float x1 = (float)Math.cos(a1) * majorRadius;
         float z1 = (float)Math.sin(a1) * majorRadius;
         float x2 = (float)Math.cos(a2) * majorRadius;
         float z2 = (float)Math.sin(a2) * majorRadius;
         glow.method_22918(matrix, x1, 0.0F, z1).method_22915(r, g, b, 0.16F);
         glow.method_22918(matrix, x2, 0.0F, z2).method_22915(r, g, b, 0.16F);
         glow.method_22918(matrix, x2 * 1.3F, 0.0F, z2 * 1.3F).method_22915(r, g, b, 0.0F);
         glow.method_22918(matrix, x1 * 1.3F, 0.0F, z1 * 1.3F).method_22915(r, g, b, 0.0F);
      }

      class_286.method_43433(glow.method_60800());
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   private float tubeShade(float tubeAngle, float ringAngle) {
      float up = (float)Math.sin(tubeAngle) * 0.5F + 0.5F;
      float out = (float)Math.cos(tubeAngle) * 0.5F + 0.5F;
      float selfShadow = 0.82F + 0.18F * ((float)Math.cos(ringAngle) * 0.5F + 0.5F);
      return (0.34F + 0.52F * up + 0.14F * out) * selfShadow;
   }
}
