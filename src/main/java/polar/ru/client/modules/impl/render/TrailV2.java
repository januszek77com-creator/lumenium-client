package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class TrailV2 extends Module {
   public static TrailV2 INSTANCE = new TrailV2();
   private static final class_2960 GLOW = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private static final Map<String, class_2960> TEXTURES = new HashMap<>();
   private static final int MAX_PARTICLES = 500;
   private final ModeSetting texture = new ModeSetting(
      "Texture", "Spark", "Crown", "Dollar", "Firefly", "Heart", "Lightning", "Line", "Point", "Rhombus", "Snowflake", "Spark", "Star"
   );
   private final FloatSetting amount = new FloatSetting("Amount", 2.0F, 1.0F, 8.0F, 1.0F);
   private final FloatSetting size = new FloatSetting("Size", 0.18F, 0.05F, 0.6F, 0.01F);
   private final FloatSetting lifetime = new FloatSetting("Lifetime", 0.9F, 0.3F, 2.5F, 0.1F);
   private final FloatSetting minSpeed = new FloatSetting("Min Speed", 0.12F, 0.0F, 1.0F, 0.01F);
   private final BooleanSetting glow = new BooleanSetting("Glow", true);
   private final List<TrailV2.Particle> particles = new ArrayList<>();
   private final Random random = new Random();
   private static final Matrix4f EMIT_MATRIX = new Matrix4f();

   public TrailV2() {
      super("Particles Trail", "Particle trail behind you", Module.ModuleCategory.RENDER);
      this.addSettings(this.texture, this.amount, this.size, this.lifetime, this.minSpeed, this.glow);
   }

   @Override
   public void onDisable() {
      this.particles.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_243 velocity = mc.field_1724.method_18798();
         double horizontalSpeed = Math.sqrt(velocity.field_1352 * velocity.field_1352 + velocity.field_1350 * velocity.field_1350);
         if (horizontalSpeed >= this.minSpeed.get()) {
            int count = Math.round(this.amount.get());
            long maxAge = (long)(this.lifetime.get() * 1000.0F);
            double height = mc.field_1724.method_17682();
            boolean gliding = mc.field_1724.method_6128();
            class_243 center = new class_243(
               mc.field_1724.method_23317(), mc.field_1724.method_23318() + (gliding ? height * 0.6 : height * 0.25), mc.field_1724.method_23321()
            );
            class_243 back = new class_243(-velocity.field_1352, 0.0, -velocity.field_1350).method_1029().method_1021(0.25);

            for (int i = 0; i < count; i++) {
               class_243 pos = center.method_1019(
                  back.method_1031((this.random.nextDouble() - 0.5) * 0.35, (this.random.nextDouble() - 0.5) * 0.5, (this.random.nextDouble() - 0.5) * 0.35)
               );
               class_243 drift = new class_243(
                  -velocity.field_1352 * (gliding ? 0.08 : 0.12) + (this.random.nextDouble() - 0.5) * 0.02,
                  (gliding ? 0.015 : 0.03) + this.random.nextDouble() * 0.015,
                  -velocity.field_1350 * (gliding ? 0.08 : 0.12) + (this.random.nextDouble() - 0.5) * 0.02
               );
               this.particles.add(new TrailV2.Particle(pos, drift, maxAge, this.random.nextFloat() * 360.0F));
            }

            while (this.particles.size() > 500) {
               this.particles.remove(0);
            }
         }

         Iterator<TrailV2.Particle> iterator = this.particles.iterator();

         while (iterator.hasNext()) {
            if (iterator.next().tick()) {
               iterator.remove();
            }
         }
      }
   }

   @EventLink
   public void onRender(Event3DRender event) {
      if (!this.particles.isEmpty()) {
         class_243 camera = event.getCamera().method_19326();
         class_4184 cam = event.getCamera();
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.setShader(class_10142.field_53880);
         float yawRad = -cam.method_19330() * (float) (Math.PI / 180.0);
         float pitchRad = cam.method_19329() * (float) (Math.PI / 180.0);
         Matrix4f worldMatrix = event.getMatrices().method_23760().method_23761();
         boolean doGlow = this.glow.isState();
         class_289 tessellator = class_289.method_1348();
         class_287 glowBuf = doGlow ? tessellator.method_60827(class_5596.field_27382, class_290.field_1575) : null;
         class_287 mainBuf = tessellator.method_60827(class_5596.field_27382, class_290.field_1575);

         for (TrailV2.Particle particle : this.particles) {
            particle.emit(glowBuf, mainBuf, camera, worldMatrix, yawRad, pitchRad, event.getTickDelta(), this.size.get());
         }

         if (glowBuf != null) {
            RenderSystem.setShaderTexture(0, GLOW);
            class_286.method_43433(glowBuf.method_60800());
         }

         RenderSystem.setShaderTexture(0, this.getTexture());
         class_286.method_43433(mainBuf.method_60800());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private class_2960 getTexture() {
      return TEXTURES.getOrDefault(this.texture.getCurrent(), TEXTURES.get("Spark"));
   }

   static {
      for (String name : new String[]{"Crown", "Dollar", "Firefly", "Heart", "Lightning", "Line", "Point", "Rhombus", "Snowflake", "Spark", "Star"}) {
         TEXTURES.put(name, class_2960.method_60655("lumenium", "textures/particle/" + name.toLowerCase() + ".png"));
      }
   }

   private final class Particle {
      private class_243 previous;
      private class_243 position;
      private class_243 velocity;
      private final long born = System.currentTimeMillis();
      private final long maxAge;
      private final float roll;

      private Particle(class_243 position, class_243 velocity, long maxAge, float roll) {
         this.previous = this.position = position;
         this.velocity = velocity;
         this.maxAge = maxAge;
         this.roll = roll;
      }

      private boolean tick() {
         this.previous = this.position;
         this.position = this.position.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.93).method_1031(0.0, -0.001, 0.0);
         return System.currentTimeMillis() - this.born >= this.maxAge;
      }

      private void emit(
         class_287 glowBuf, class_287 mainBuf, class_243 cameraPos, Matrix4f worldMatrix, float yawRad, float pitchRad, float tickDelta, float baseSize
      ) {
         float age = class_3532.method_15363((float)(System.currentTimeMillis() - this.born) / (float)this.maxAge, 0.0F, 1.0F);
         int color = ColorUtils.setAlphaColor(ColorUtils.getThemeColor((int)(this.roll + age * 180.0F)), (int)(255.0F * (1.0F - age)));
         class_243 point = this.previous.method_35590(this.position, tickDelta).method_1020(cameraPos);
         float half = baseSize * (1.0F - age * 0.35F);
         float theta = (this.roll + age * 180.0F) * (float) (Math.PI / 180.0);
         TrailV2.EMIT_MATRIX.set(worldMatrix);
         TrailV2.EMIT_MATRIX.translate((float)point.field_1352, (float)point.field_1351, (float)point.field_1350);
         TrailV2.EMIT_MATRIX.rotateY(yawRad);
         TrailV2.EMIT_MATRIX.rotateX(pitchRad);
         TrailV2.EMIT_MATRIX.rotateZ(theta);
         if (glowBuf != null) {
            int glowColor = ColorUtils.setAlphaColor(ColorUtils.getThemeColor((int)(this.roll + age * 180.0F)), (int)(95.0F * (1.0F - age)));
            emitQuad(glowBuf, TrailV2.EMIT_MATRIX, half * 2.15F, glowColor);
         }

         emitQuad(mainBuf, TrailV2.EMIT_MATRIX, half, color);
      }

      private static void emitQuad(class_287 buffer, Matrix4f matrix, float half, int color) {
         buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_39415(color);
         buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_39415(color);
         buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_39415(color);
         buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_39415(color);
      }
   }
}
