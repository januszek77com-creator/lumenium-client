package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Random;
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
import org.joml.Quaternionf;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class PenisESP extends Module {
   public static final PenisESP INSTANCE = new PenisESP();
   private final ModeSetting colorMode = new ModeSetting("Color", "Client", "Client", "RGB", "Astolfo", "Random", "Custom");
   private final FloatSetting customRed = new FloatSetting("Red", 100.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));
   private final FloatSetting customGreen = new FloatSetting("Green", 200.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));
   private final FloatSetting customBlue = new FloatSetting("Blue", 255.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));
   private final FloatSetting lineWidth = new FloatSetting("Thickness", 1.5F, 0.5F, 4.0F, 0.1F);
   private final FloatSetting range = new FloatSetting("Range", 12.0F, 3.0F, 32.0F, 1.0F);
   private final Random RANDOM = new Random();

   public PenisESP() {
      super("PenisESP", "Renders a penis on players", Module.ModuleCategory.RENDER);
      this.addSettings(this.colorMode, this.customRed, this.customGreen, this.customBlue, this.lineWidth, this.range);
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         float tickDelta = event.getTickDelta();
         class_4587 matrices = event.getMatrices();
         class_243 cameraPos = event.getCamera().method_19326();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         RenderSystem.lineWidth(this.lineWidth.get());
         matrices.method_22903();
         matrices.method_22904(-cameraPos.field_1352, -cameraPos.field_1351, -cameraPos.field_1350);
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
         boolean hasLines = false;

         for (class_1657 entity : mc.field_1687.method_18456()) {
            if (entity != null && entity.method_5805() && !entity.method_7325() && !(entity.method_5739(mc.field_1724) > this.range.get())) {
               int color = this.getColor();
               class_243 pos = MathUtils.interpolate(entity, tickDelta).method_1031(0.0, entity.method_17682() * 0.32, 0.0);
               float length = entity == mc.field_1724 ? 0.35F : 0.2F;
               matrices.method_22903();
               matrices.method_22904(pos.field_1352, pos.field_1351, pos.field_1350);
               matrices.method_22907(new Quaternionf().rotateY((float)Math.toRadians(-entity.method_36454())));
               this.renderPenis(buffer, matrices, length, color);
               matrices.method_22909();
               hasLines = true;
            }
         }

         if (hasLines) {
            class_286.method_43433(buffer.method_60800());
         }

         matrices.method_22909();
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(1.0F);
      }
   }

   private int getColor() {
      if (this.colorMode.is("RGB")) {
         return ColorUtils.rainbow(10, 0, 1.0F, 1.0F, 1.0F);
      } else if (this.colorMode.is("Astolfo")) {
         return this.astolfo(0);
      } else if (this.colorMode.is("Random")) {
         return Color.getHSBColor(this.RANDOM.nextFloat(), 1.0F, 1.0F).getRGB();
      } else {
         return this.colorMode.is("Custom")
            ? ColorUtils.rgba((int)this.customRed.get(), (int)this.customGreen.get(), (int)this.customBlue.get(), 255)
            : ColorUtils.getThemeColor();
      }
   }

   private int astolfo(int offset) {
      float phase = (float)((System.currentTimeMillis() / 10L + offset * 25) % 1000L) / 1000.0F;
      float hue = 0.55F + 0.45F * (float)Math.sin(phase * (float) Math.PI * 2.0F);
      return Color.getHSBColor(hue, 0.65F, 1.0F).getRGB();
   }

   private void renderPenis(class_287 buffer, class_4587 matrices, float length, int color) {
      float shaftRadius = 0.11F;
      float ballRadius = 0.16F;
      matrices.method_22903();
      matrices.method_22904(0.0, 0.15, 0.2);
      matrices.method_22907(new Quaternionf().rotateX((float)Math.toRadians(90.0)));
      this.renderWireCylinder(buffer, matrices.method_23760().method_23761(), shaftRadius, length, 20, color);
      matrices.method_22909();
      matrices.method_22903();
      matrices.method_22904(-0.14, 0.15, 0.2);
      matrices.method_22907(new Quaternionf().rotateX((float)Math.toRadians(90.0)));
      this.renderWireSphere(buffer, matrices.method_23760().method_23761(), ballRadius, 10, 16, color);
      matrices.method_22909();
      matrices.method_22903();
      matrices.method_22904(0.14, 0.15, 0.2);
      matrices.method_22907(new Quaternionf().rotateX((float)Math.toRadians(90.0)));
      this.renderWireSphere(buffer, matrices.method_23760().method_23761(), ballRadius, 10, 16, color);
      matrices.method_22909();
      matrices.method_22903();
      matrices.method_22904(0.0, 0.15, length + 0.03F + 0.2);
      matrices.method_22907(new Quaternionf().rotateX((float)Math.toRadians(90.0)));
      this.renderWireSphere(buffer, matrices.method_23760().method_23761(), 0.12F, 10, 16, color);
      matrices.method_22909();
   }

   private void renderWireCylinder(class_287 buffer, Matrix4f matrix, float radius, float height, int segments, int color) {
      int rr = ColorUtils.red(color);
      int gg = ColorUtils.green(color);
      int bb = ColorUtils.blue(color);
      int aa = Math.max(ColorUtils.alpha(color), 60);

      for (int i = 0; i < segments; i++) {
         double theta1 = (Math.PI * 2) * i / segments;
         double theta2 = (Math.PI * 2) * (i + 1) / segments;
         float x1 = (float)(radius * Math.cos(theta1));
         float z1 = (float)(radius * Math.sin(theta1));
         float x2 = (float)(radius * Math.cos(theta2));
         float z2 = (float)(radius * Math.sin(theta2));
         buffer.method_22918(matrix, x1, 0.0F, z1).method_1336(rr, gg, bb, aa);
         buffer.method_22918(matrix, x2, 0.0F, z2).method_1336(rr, gg, bb, aa);
         buffer.method_22918(matrix, x1, height, z1).method_1336(rr, gg, bb, aa);
         buffer.method_22918(matrix, x2, height, z2).method_1336(rr, gg, bb, aa);
         buffer.method_22918(matrix, x1, 0.0F, z1).method_1336(rr, gg, bb, aa);
         buffer.method_22918(matrix, x1, height, z1).method_1336(rr, gg, bb, aa);
      }
   }

   private void renderWireSphere(class_287 buffer, Matrix4f matrix, float radius, int latitudeSegments, int longitudeSegments, int color) {
      int rr = ColorUtils.red(color);
      int gg = ColorUtils.green(color);
      int bb = ColorUtils.blue(color);
      int aa = Math.max(ColorUtils.alpha(color), 60);

      for (int i = 0; i <= latitudeSegments; i++) {
         double phi = Math.PI * i / latitudeSegments;
         float y = (float)(radius * Math.cos(phi));
         float rCircle = (float)(radius * Math.sin(phi));

         for (int j = 0; j < longitudeSegments; j++) {
            double theta1 = (Math.PI * 2) * j / longitudeSegments;
            double theta2 = (Math.PI * 2) * (j + 1) / longitudeSegments;
            float x1 = (float)(rCircle * Math.cos(theta1));
            float z1 = (float)(rCircle * Math.sin(theta1));
            float x2 = (float)(rCircle * Math.cos(theta2));
            float z2 = (float)(rCircle * Math.sin(theta2));
            buffer.method_22918(matrix, x1, y, z1).method_1336(rr, gg, bb, aa);
            buffer.method_22918(matrix, x2, y, z2).method_1336(rr, gg, bb, aa);
         }
      }

      for (int j = 0; j < longitudeSegments; j++) {
         double theta = (Math.PI * 2) * j / longitudeSegments;

         for (int i = 0; i < latitudeSegments; i++) {
            double phi1 = Math.PI * i / latitudeSegments;
            double phi2 = Math.PI * (i + 1) / latitudeSegments;
            float x1 = (float)(radius * Math.sin(phi1) * Math.cos(theta));
            float y1 = (float)(radius * Math.cos(phi1));
            float z1 = (float)(radius * Math.sin(phi1) * Math.sin(theta));
            float x2 = (float)(radius * Math.sin(phi2) * Math.cos(theta));
            float y2 = (float)(radius * Math.cos(phi2));
            float z2 = (float)(radius * Math.sin(phi2) * Math.sin(theta));
            buffer.method_22918(matrix, x1, y1, z1).method_1336(rr, gg, bb, aa);
            buffer.method_22918(matrix, x2, y2, z2).method_1336(rr, gg, bb, aa);
         }
      }
   }
}
