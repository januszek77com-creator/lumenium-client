package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_2663;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class TotemEffect extends Module {
   public static TotemEffect INSTANCE = new TotemEffect();
   private final ModeSetting mode = new ModeSetting("Mode", "Particles", "Particles", "Cubes", "Sonar");
   private final FloatSetting duration = new FloatSetting("Duration", 3.0F, 0.2F, 6.0F, 0.1F);
   private static final class_2960 SPARKLE_TEXTURE = class_2960.method_60655("lumenium", "textures/particle/sparkle.png");
   private static final byte[][] CUBE_EDGES = new byte[][]{
      {-1, -1, -1, 1, -1, -1},
      {1, -1, -1, 1, -1, 1},
      {1, -1, 1, -1, -1, 1},
      {-1, -1, 1, -1, -1, -1},
      {-1, 1, -1, 1, 1, -1},
      {1, 1, -1, 1, 1, 1},
      {1, 1, 1, -1, 1, 1},
      {-1, 1, 1, -1, 1, -1},
      {-1, -1, -1, -1, 1, -1},
      {1, -1, -1, 1, 1, -1},
      {1, -1, 1, 1, 1, 1},
      {-1, -1, 1, -1, 1, 1}
   };
   private final List<TotemEffect.TotemSphereEffect> sphereEffects = new CopyOnWriteArrayList<>();
   private final List<TotemEffect.TotemCubeParticle> cubeEffects = new CopyOnWriteArrayList<>();
   private final Map<Integer, Long> recentSphereSpawns = new ConcurrentHashMap<>();

   public TotemEffect() {
      super("TotemEffect", "Particles on totem pop", Module.ModuleCategory.RENDER);
      this.addSettings(this.mode, this.duration);
   }

   @Override
   public void onDisable() {
      this.sphereEffects.clear();
      this.cubeEffects.clear();
      this.recentSphereSpawns.clear();
      super.onDisable();
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (mc.field_1687 != null
         && mc.field_1724 != null
         && event.getType() == EventPacket.Type.RECEIVE
         && event.getPacket() instanceof class_2663 packet
         && packet.method_11470() == 35) {
         mc.execute(() -> {
            if (packet.method_11469(mc.field_1687) instanceof class_742 player) {
               if (this.mode.is("Sonar")) {
                  Sonar sonar = ModuleClass.INSTANCE != null ? ModuleClass.sonar : null;
                  if (sonar != null) {
                     sonar.manualPing(player.method_19538().method_1031(0.0, player.method_17682() * 0.5, 0.0));
                  }
               } else if (this.mode.is("Cubes")) {
                  this.spawnCubeEffect(player);
               } else {
                  this.TotemEffect(player);
               }
            }
         });
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_243 cameraPos = mc.field_1773.method_19418().method_19326();
         if (!this.sphereEffects.isEmpty()) {
            this.renderSphereEffects(event.getMatrices(), cameraPos);
         }

         if (!this.cubeEffects.isEmpty()) {
            this.renderCubeEffects(event.getMatrices(), cameraPos, event.getTickDelta());
         }
      }
   }

   private void TotemEffect(class_742 player) {
      if (player != null && player != mc.field_1724) {
         long now = System.currentTimeMillis();
         this.recentSphereSpawns.entrySet().removeIf(entry -> now - entry.getValue() > 1000L);
         Long lastSpawn = this.recentSphereSpawns.get(player.method_5628());
         if (lastSpawn == null || now - lastSpawn >= 120L) {
            this.recentSphereSpawns.put(player.method_5628(), now);
            double centerY = player.method_23318() + player.method_17682() * 0.62;
            List particles = new ArrayList(96);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            int themeColor = this.withFullAlpha(ColorUtils.getThemeColor());

            for (int i = 0; i < 96; i++) {
               double yaw = random.nextDouble(0.0, Math.PI * 2);
               double pitch = random.nextDouble(-0.8, 0.8);
               class_243 direction = new class_243(
                     Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch) * 0.62 + random.nextDouble(-0.12, 0.24), Math.sin(yaw) * Math.cos(pitch)
                  )
                  .method_1029();
               particles.add(
                  new TotemEffect.SphereParticle(
                     direction,
                     random.nextFloat(0.36F, 1.28F),
                     random.nextFloat(1.05F, 1.85F),
                     random.nextFloat(1.25F, 2.15F),
                     random.nextFloat(1.02F, 1.58F),
                     random.nextFloat(0.0F, 1.0F),
                     themeColor
                  )
               );
            }

            this.sphereEffects
               .add(
                  new TotemEffect.TotemSphereEffect(
                     new class_243(player.method_23317(), centerY, player.method_23321()),
                     now,
                     random.nextFloat(0.0F, 360.0F),
                     particles,
                     this.createSphereOrbitLines(themeColor)
                  )
               );
         }
      }
   }

   private void spawnCubeEffect(class_742 player) {
      if (player != null && player != mc.field_1724) {
         ThreadLocalRandom random = ThreadLocalRandom.current();
         class_243 origin = new class_243(player.method_23317(), player.method_23318() + player.method_17682() * 0.55, player.method_23321());
         int color = this.withFullAlpha(ColorUtils.getThemeColor());
         long now = System.currentTimeMillis();

         for (int i = 0; i < 54; i++) {
            double yaw = random.nextDouble(0.0, Math.PI * 2);
            double lift = random.nextDouble(0.24, 0.92);
            double speed = random.nextDouble(1.45, 3.85);
            class_243 velocity = new class_243(Math.cos(yaw) * speed, lift * speed, Math.sin(yaw) * speed);
            class_243 offset = new class_243(random.nextDouble(-0.22, 0.22), random.nextDouble(-0.1, 0.22), random.nextDouble(-0.22, 0.22));
            this.cubeEffects
               .add(
                  new TotemEffect.TotemCubeParticle(
                     origin.method_1019(offset),
                     velocity,
                     player.method_23318() + 0.02,
                     random.nextFloat(0.085F, 0.16F),
                     now,
                     color,
                     random.nextFloat(0.0F, 360.0F),
                     random.nextFloat(0.0F, 360.0F),
                     random.nextFloat(0.0F, 360.0F),
                     random.nextFloat(-250.0F, 250.0F),
                     random.nextFloat(-250.0F, 250.0F),
                     random.nextFloat(-250.0F, 250.0F)
                  )
               );
         }
      }
   }

   private void renderSphereEffects(class_4587 matrices, class_243 cameraPos) {
      long now = System.currentTimeMillis();
      float durationMs = this.duration.get() * 1000.0F;
      this.sphereEffects.removeIf(effect -> (float)(now - effect.startTime) >= durationMs);
      if (!this.sphereEffects.isEmpty()) {
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         this.renderSphereParticles(matrices, cameraPos, now, durationMs);
         this.renderSphereArcs(matrices, cameraPos, now, durationMs);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private void renderSphereParticles(class_4587 matrices, class_243 cameraPos, long now, float durationMs) {
      RenderSystem.blendFunc(770, 1);
      RenderSystem.setShaderTexture(0, SPARKLE_TEXTURE);
      RenderSystem.setShader(class_10142.field_53880);
      float cameraYaw = mc.field_1773.method_19418().method_19330();
      float cameraPitch = mc.field_1773.method_19418().method_19329();

      for (TotemEffect.TotemSphereEffect effect : this.sphereEffects) {
         float age = (float)(now - effect.startTime) / durationMs;
         float appear = class_3532.method_15363(1.0F - age, 0.0F, 1.0F);
         float burstProgress = this.easeOutQuad(Math.min(1.0F, age * 1.12F));

         for (TotemEffect.SphereParticle particle : effect.particles) {
            float localProgress = class_3532.method_15363(age * particle.timeScale + particle.progressOffset * 0.1F, 0.0F, 1.0F);
            float launchProgress = this.easeOutQuad(localProgress);
            float radial = (0.34F + launchProgress * (1.2F + particle.spread * 1.05F) + burstProgress * 0.32F) * 1.34F;
            float orbit = (float)now * 0.0012F * particle.rotationScale + particle.progressOffset * 5.4F;
            double swirlScale = (1.0F - localProgress) * 0.18F;
            class_243 worldPos = effect.origin
               .method_1019(particle.direction.method_1021(radial))
               .method_1031(
                  Math.cos(orbit) * swirlScale * particle.swirlAmount,
                  Math.sin(orbit * 1.3F) * swirlScale * 0.75 * particle.swirlAmount + localProgress * 0.08F - localProgress * localProgress * 0.14F,
                  Math.sin(orbit) * swirlScale * particle.swirlAmount
               );
            int color = this.setAlpha(particle.color, (int)(255.0F * appear * (0.66F + 0.54F * (1.0F - localProgress))));
            float drawSize = 0.34F * (0.76F + particle.spread * 0.42F) * (0.82F + appear * 0.62F);
            matrices.method_22903();
            matrices.method_22904(
               worldPos.field_1352 - cameraPos.field_1352, worldPos.field_1351 - cameraPos.field_1351, worldPos.field_1350 - cameraPos.field_1350
            );
            matrices.method_22907(class_7833.field_40716.rotationDegrees(-cameraYaw));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(cameraPitch));
            this.drawBillboard(matrices.method_23760().method_23761(), drawSize, color);
            matrices.method_22909();
         }
      }
   }

   private void renderSphereArcs(class_4587 matrices, class_243 cameraPos, long now, float durationMs) {
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(class_10142.field_53876);
      RenderSystem.lineWidth(1.65F);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);

      for (TotemEffect.TotemSphereEffect effect : this.sphereEffects) {
         float age = (float)(now - effect.startTime) / durationMs;
         float appear = class_3532.method_15363(1.0F - age, 0.0F, 1.0F);
         float grow = this.easeOutQuad(Math.min(1.0F, age * 1.25F));
         float elapsedSec = (float)(now - effect.startTime) / 1000.0F;
         float scale = 1.32F * (0.82F + grow * 0.16F);

         for (TotemEffect.OrbitLine line : effect.orbitLines) {
            matrices.method_22903();
            matrices.method_22904(
               effect.origin.field_1352 - cameraPos.field_1352,
               effect.origin.field_1351 - cameraPos.field_1351,
               effect.origin.field_1350 - cameraPos.field_1350
            );
            matrices.method_22907(class_7833.field_40716.rotationDegrees(effect.baseRotation + line.baseYaw + elapsedSec * line.speedDeg));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(line.tiltX));
            matrices.method_22907(class_7833.field_40718.rotationDegrees(line.tiltZ));
            this.drawOrbitArc(
               matrices,
               line.radiusX * scale,
               line.radiusZ * scale,
               line.yOffset,
               line.startDeg,
               line.arcDeg,
               appear * line.alphaMul,
               line.startColor,
               line.endColor
            );
            matrices.method_22909();
         }
      }

      GL11.glDisable(2848);
   }

   private void renderCubeEffects(class_4587 matrices, class_243 cameraPos, float tickDelta) {
      long now = System.currentTimeMillis();
      float durationMs = this.duration.get() * 1000.0F;
      float dt = Math.min(0.05F, Math.max(0.001F, tickDelta / 20.0F));
      this.cubeEffects.removeIf(particlex -> {
         particlex.update(dt);
         return (float)(now - particlex.startTime) >= durationMs || particlex.alpha(now, durationMs) <= 0.01F;
      });
      if (!this.cubeEffects.isEmpty()) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         class_287 faces = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);

         for (TotemEffect.TotemCubeParticle particle : this.cubeEffects) {
            particle.appendFaces(faces, matrices, cameraPos, now, durationMs);
         }

         class_286.method_43433(faces.method_60800());
         class_287 lines = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);

         for (TotemEffect.TotemCubeParticle particle : this.cubeEffects) {
            particle.appendLines(lines, matrices, cameraPos, now, durationMs);
         }

         class_286.method_43433(lines.method_60800());
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private void drawOrbitArc(
      class_4587 matrices, float radiusX, float radiusZ, float y, float startDeg, float arcDeg, float alphaMul, int startColor, int endColor
   ) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_29345, class_290.field_1576);
      int segments = 28;
      float from = (float)Math.toRadians(startDeg);
      float to = (float)Math.toRadians(startDeg + arcDeg);

      for (int i = 0; i <= segments; i++) {
         float progress = (float)i / segments;
         float angle = class_3532.method_16439(progress, from, to);
         float edgeFade = class_3532.method_15363(1.0F - Math.abs(progress - 0.5F) * 2.0F, 0.0F, 1.0F);
         buffer.method_22918(
               matrix, class_3532.method_15362(angle) * radiusX, y + class_3532.method_15374(angle * 1.35F) * 0.01F, class_3532.method_15374(angle) * radiusZ
            )
            .method_39415(this.fadeLerp(startColor, endColor, progress, alphaMul * (0.22F + 0.78F * edgeFade)));
      }

      class_286.method_43433(buffer.method_60800());
   }

   private List<TotemEffect.OrbitLine> createSphereOrbitLines(int themeColor) {
      List lines = new ArrayList(5);
      lines.add(new TotemEffect.OrbitLine(1.02F, 0.66F, 0.2F, 196.0F, 156.0F, 14.0F, -12.0F, 54.0F, 0.46F, themeColor, themeColor));
      lines.add(new TotemEffect.OrbitLine(0.92F, 0.6F, 0.16F, 188.0F, 148.0F, 14.0F, -12.0F, 54.0F, 0.22F, themeColor, themeColor));
      lines.add(new TotemEffect.OrbitLine(0.86F, 0.54F, -0.12F, 122.0F, 112.0F, 78.0F, 4.0F, -68.0F, 0.65F, themeColor, themeColor));
      lines.add(new TotemEffect.OrbitLine(0.74F, 0.46F, -0.02F, 314.0F, 88.0F, 62.0F, -18.0F, 76.0F, 0.58F, themeColor, themeColor));
      lines.add(new TotemEffect.OrbitLine(0.68F, 0.34F, 0.0F, 202.0F, 44.0F, 8.0F, 52.0F, -44.0F, 0.18F, themeColor, themeColor));
      return lines;
   }

   private void drawBillboard(Matrix4f matrix, float size, int color) {
      float half = size * 0.5F;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      int a = color >> 24 & 0xFF;
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_1336(r, g, b, a);
      buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_1336(r, g, b, a);
      buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_1336(r, g, b, a);
      buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_1336(r, g, b, a);
      class_286.method_43433(buffer.method_60800());
   }

   private int fadeLerp(int start, int end, float progress, float alphaMul) {
      int r = class_3532.method_48781(progress, start >> 16 & 0xFF, end >> 16 & 0xFF);
      int g = class_3532.method_48781(progress, start >> 8 & 0xFF, end >> 8 & 0xFF);
      int b = class_3532.method_48781(progress, start & 0xFF, end & 0xFF);
      int a = class_3532.method_15340((int)(255.0F * alphaMul), 0, 255);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private int setAlpha(int color, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24 | color & 16777215;
   }

   private int withFullAlpha(int color) {
      return 0xFF000000 | color & 16777215;
   }

   private float easeOutQuad(float value) {
      float inv = 1.0F - value;
      return 1.0F - inv * inv;
   }

   private static class OrbitLine {
      private final float radiusX;
      private final float radiusZ;
      private final float yOffset;
      private final float startDeg;
      private final float arcDeg;
      private final float tiltX;
      private final float tiltZ;
      private final float speedDeg;
      private final float alphaMul;
      private final int startColor;
      private final int endColor;
      private final float baseYaw;

      private OrbitLine(
         float radiusX,
         float radiusZ,
         float yOffset,
         float startDeg,
         float arcDeg,
         float tiltX,
         float tiltZ,
         float speedDeg,
         float alphaMul,
         int startColor,
         int endColor
      ) {
         this.radiusX = radiusX;
         this.radiusZ = radiusZ;
         this.yOffset = yOffset;
         this.startDeg = startDeg;
         this.arcDeg = arcDeg;
         this.tiltX = tiltX;
         this.tiltZ = tiltZ;
         this.speedDeg = speedDeg;
         this.alphaMul = alphaMul;
         this.startColor = startColor;
         this.endColor = endColor;
         this.baseYaw = startDeg * 0.35F;
      }
   }

   private static class SphereParticle {
      private final class_243 direction;
      private final float spread;
      private final float swirlAmount;
      private final float rotationScale;
      private final float timeScale;
      private final float progressOffset;
      private final int color;

      private SphereParticle(class_243 direction, float spread, float swirlAmount, float rotationScale, float timeScale, float progressOffset, int color) {
         this.direction = direction;
         this.spread = spread;
         this.swirlAmount = swirlAmount;
         this.rotationScale = rotationScale;
         this.timeScale = timeScale;
         this.progressOffset = progressOffset;
         this.color = color;
      }
   }

   private static class TotemCubeParticle {
      private class_243 position;
      private class_243 prevPosition;
      private class_243 velocity;
      private final double floorY;
      private final float size;
      private final long startTime;
      private final int color;
      private float rotX;
      private float rotY;
      private float rotZ;
      private final float rotSpeedX;
      private final float rotSpeedY;
      private final float rotSpeedZ;

      private TotemCubeParticle(
         class_243 position,
         class_243 velocity,
         double floorY,
         float size,
         long startTime,
         int color,
         float rotX,
         float rotY,
         float rotZ,
         float rotSpeedX,
         float rotSpeedY,
         float rotSpeedZ
      ) {
         this.position = position;
         this.prevPosition = position;
         this.velocity = velocity;
         this.floorY = floorY;
         this.size = size;
         this.startTime = startTime;
         this.color = color;
         this.rotX = rotX;
         this.rotY = rotY;
         this.rotZ = rotZ;
         this.rotSpeedX = rotSpeedX;
         this.rotSpeedY = rotSpeedY;
         this.rotSpeedZ = rotSpeedZ;
      }

      private void update(float dt) {
         this.prevPosition = this.position;
         this.velocity = this.velocity.method_1031(0.0, -5.8 * dt, 0.0);
         this.position = this.position.method_1019(this.velocity.method_1021(dt));
         if (this.position.field_1351 - this.size < this.floorY) {
            this.position = new class_243(this.position.field_1352, this.floorY + this.size, this.position.field_1350);
            if (this.velocity.field_1351 < 0.0) {
               this.velocity = new class_243(this.velocity.field_1352 * 0.72, -this.velocity.field_1351 * 0.46, this.velocity.field_1350 * 0.72);
            }
         } else {
            this.velocity = new class_243(this.velocity.field_1352 * 0.985, this.velocity.field_1351, this.velocity.field_1350 * 0.985);
         }

         this.rotX = this.rotX + this.rotSpeedX * dt;
         this.rotY = this.rotY + this.rotSpeedY * dt;
         this.rotZ = this.rotZ + this.rotSpeedZ * dt;
      }

      private float alpha(long now, float durationMs) {
         float age = class_3532.method_15363((float)(now - this.startTime) / durationMs, 0.0F, 1.0F);
         float fadeIn = class_3532.method_15363((float)(now - this.startTime) / 120.0F, 0.0F, 1.0F);
         return fadeIn * (1.0F - age * age);
      }

      private int renderColor(long now, float durationMs, float alphaMul) {
         int alpha = class_3532.method_15340((int)(255.0F * this.alpha(now, durationMs) * alphaMul), 0, 255);
         return alpha << 24 | this.color & 16777215;
      }

      private void transform(class_4587 matrices, class_243 cameraPos) {
         matrices.method_22904(
            this.position.field_1352 - cameraPos.field_1352, this.position.field_1351 - cameraPos.field_1351, this.position.field_1350 - cameraPos.field_1350
         );
         matrices.method_22907(class_7833.field_40714.rotationDegrees(this.rotX));
         matrices.method_22907(class_7833.field_40716.rotationDegrees(this.rotY));
         matrices.method_22907(class_7833.field_40718.rotationDegrees(this.rotZ));
         matrices.method_22905(this.size, this.size, this.size);
      }

      private void appendFaces(class_287 buffer, class_4587 matrices, class_243 cameraPos, long now, float durationMs) {
         int c = this.renderColor(now, durationMs, 0.34F);
         matrices.method_22903();
         this.transform(matrices, cameraPos);
         Matrix4f m = matrices.method_23760().method_23761();
         this.addFace(buffer, m, c, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F);
         this.addFace(buffer, m, c, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F, 0.5F);
         this.addFace(buffer, m, c, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F);
         this.addFace(buffer, m, c, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F);
         this.addFace(buffer, m, c, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F);
         this.addFace(buffer, m, c, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F);
         matrices.method_22909();
      }

      private void appendLines(class_287 buffer, class_4587 matrices, class_243 cameraPos, long now, float durationMs) {
         int c = this.renderColor(now, durationMs, 1.0F);
         matrices.method_22903();
         this.transform(matrices, cameraPos);
         Matrix4f m = matrices.method_23760().method_23761();

         for (byte[] edge : TotemEffect.CUBE_EDGES) {
            buffer.method_22918(m, edge[0] * 0.5F, edge[1] * 0.5F, edge[2] * 0.5F).method_39415(c);
            buffer.method_22918(m, edge[3] * 0.5F, edge[4] * 0.5F, edge[5] * 0.5F).method_39415(c);
         }

         matrices.method_22909();
      }

      private void addFace(
         class_287 buffer,
         Matrix4f m,
         int color,
         float x1,
         float y1,
         float z1,
         float x2,
         float y2,
         float z2,
         float x3,
         float y3,
         float z3,
         float x4,
         float y4,
         float z4
      ) {
         buffer.method_22918(m, x1, y1, z1).method_39415(color);
         buffer.method_22918(m, x2, y2, z2).method_39415(color);
         buffer.method_22918(m, x3, y3, z3).method_39415(color);
         buffer.method_22918(m, x4, y4, z4).method_39415(color);
      }
   }

   private static class TotemSphereEffect {
      private final class_243 origin;
      private final long startTime;
      private final float baseRotation;
      private final List<TotemEffect.SphereParticle> particles;
      private final List<TotemEffect.OrbitLine> orbitLines;

      private TotemSphereEffect(
         class_243 origin, long startTime, float baseRotation, List<TotemEffect.SphereParticle> particles, List<TotemEffect.OrbitLine> orbitLines
      ) {
         this.origin = origin;
         this.startTime = startTime;
         this.baseRotation = baseRotation;
         this.particles = particles;
         this.orbitLines = orbitLines;
      }
   }
}
