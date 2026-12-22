package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.class_10142;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_761;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.render.pets.DeguModel;
import polar.ru.client.modules.impl.render.pets.DogBrain;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class Pets extends Module {
   public static Pets INSTANCE = new Pets();
   private static final class_2960 SMOKE_TEXTURE = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private final FloatSetting scale = new FloatSetting("Size", 0.55F, 0.25F, 1.25F, 0.05F);
   private final ModeSetting texture = new ModeSetting("Texture", "Agouti", "Agouti", "Sand", "Blue", "Agouti Pied", "White", "Black");
   private final ModeSetting clickAnimation = new ModeSetting("Animation on press", "Dance", "Dance", "Burnout", "Burnout 2");
   private final DogBrain brain = new DogBrain();
   private final DeguModel model = new DeguModel(DeguModel.getTexturedModelData().method_32109());
   private final List<Pets.SmokeParticle> smokeParticles = new ArrayList<>();
   private final Random smokeRandom = new Random();
   private boolean lastUsePressed;
   private long lastSmokeSpawnMs;

   public Pets() {
      super("Pet", "Pet near the player", Module.ModuleCategory.RENDER);
      this.addSettings(this.scale, this.texture, this.clickAnimation);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.brain.reset();
   }

   @Override
   public void onDisable() {
      this.brain.reset();
      this.smokeParticles.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.brain.setEntity(mc.field_1724);
         this.brain.tick();
         this.handlePetInteraction();
         this.updateBurnoutSmoke();
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         float tickDelta = event.getTickDelta();
         class_243 pos = this.brain.getRenderPos(tickDelta);
         class_243 camera = event.getCamera().method_19326();
         class_4587 matrices = event.getMatrices();
         float renderScale = this.scale.get();
         int light = class_761.method_23794(mc.field_1687, class_2338.method_49638(pos));
         float hypeProgress = this.brain.getHypeAnimationProgress(tickDelta);
         float hypeAmount = class_3532.method_15374(hypeProgress * (float) Math.PI);
         float hypeTicks = this.brain.getHypeAnimationTicks(tickDelta);
         int activeAnimation = this.brain.getClickAnimationMode();
         boolean burnout = activeAnimation == 1;
         boolean burnout2 = activeAnimation == 2;
         float burnout2Warmup = this.brain.getBurnout2WarmupProgress(tickDelta);
         float burnout2Flip = this.brain.getBurnout2FlipProgress(tickDelta);
         float burnout2FlipAmount = class_3532.method_15374(burnout2Flip * (float) Math.PI);
         float hypeBounce = this.getClickBounce(hypeAmount, hypeTicks, burnout, burnout2, burnout2Warmup, burnout2FlipAmount);
         float hypeScale = 1.0F + (burnout2 ? burnout2FlipAmount : hypeAmount) * (!burnout && !burnout2 ? 0.08F : 0.04F);
         float flipAngle = burnout ? this.getBurnoutFlipAngle(hypeProgress) : (burnout2 ? this.getBurnoutFlipAngle(burnout2Flip) : 0.0F);
         matrices.method_22903();
         matrices.method_22904(pos.field_1352 - camera.field_1352, pos.field_1351 - camera.field_1351 + hypeBounce, pos.field_1350 - camera.field_1350);
         matrices.method_22907(class_7833.field_40716.rotationDegrees(180.0F - this.brain.getRenderBody(tickDelta)));
         if (burnout || burnout2) {
            matrices.method_22907(class_7833.field_40714.rotationDegrees(flipAngle));
         }

         matrices.method_22905(-renderScale * hypeScale, -renderScale * hypeScale, renderScale * hypeScale);
         matrices.method_46416(0.0F, -1.501F, 0.0F);
         this.model.setAngles(mc.field_1724.field_6012 + tickDelta, tickDelta, this.brain, activeAnimation);
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.defaultBlendFunc();
         class_4598 vertices = mc.method_22940().method_23000();
         class_4588 consumer = vertices.getBuffer(this.model.method_23500(this.getTexture()));
         this.model.method_62100(matrices, consumer, light, class_4608.field_21444, -1);
         vertices.method_22993();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         matrices.method_22909();
         this.renderSmoke(event);
      }
   }

   private class_2960 getTexture() {
      String var1 = this.texture.getCurrent();

      return switch (var1) {
         case "Sand" -> class_2960.method_60655("lumenium", "textures/pets/degu/sand.png");
         case "Blue" -> class_2960.method_60655("lumenium", "textures/pets/degu/blue.png");
         case "Agouti Pied" -> class_2960.method_60655("lumenium", "textures/pets/degu/agoutipied.png");
         case "White" -> class_2960.method_60655("lumenium", "textures/pets/degu/white.png");
         case "Black" -> class_2960.method_60655("lumenium", "textures/pets/degu/black.png");
         default -> class_2960.method_60655("lumenium", "textures/pets/degu/agouti.png");
      };
   }

   private void handlePetInteraction() {
      boolean usePressed = mc.field_1690.field_1904.method_1434();
      if (usePressed && !this.lastUsePressed && this.isLookingAtPet()) {
         this.brain.playHypeAnimation(this.getSelectedClickAnimationMode());
      }

      this.lastUsePressed = usePressed;
   }

   private int getSelectedClickAnimationMode() {
      if (this.clickAnimation.is("Burnout")) {
         return 1;
      } else {
         return this.clickAnimation.is("Burnout 2") ? 2 : 0;
      }
   }

   private boolean isLookingAtPet() {
      if (mc.field_1724 == null) {
         return false;
      }

      class_243 start = mc.field_1724.method_5836(1.0F);
      class_243 end = start.method_1019(mc.field_1724.method_5828(1.0F).method_1021(4.5));
      class_238 box = this.brain.getInteractionBox();
      return box.method_992(start, end).isPresent();
   }

   private float getBurnoutFlipAngle(float progress) {
      if (progress <= 0.12F) {
         return 0.0F;
      }

      if (progress >= 0.88F) {
         return 360.0F;
      }

      float flipProgress = (progress - 0.12F) / 0.76F;
      flipProgress = flipProgress * flipProgress * (3.0F - 2.0F * flipProgress);
      return flipProgress * 360.0F;
   }

   private float getClickBounce(float hypeAmount, float hypeTicks, boolean burnout, boolean burnout2, float burnout2Warmup, float burnout2FlipAmount) {
      if (burnout) {
         return hypeAmount * 0.82F;
      } else if (burnout2) {
         float warmupBob = class_3532.method_15374(burnout2Warmup * (float) Math.PI * 10.0F) * 0.035F * (1.0F - burnout2FlipAmount);
         return warmupBob + burnout2FlipAmount * 3.28F;
      } else {
         return hypeAmount * class_3532.method_15374(hypeTicks * 0.55F) * 0.12F;
      }
   }

   private void updateBurnoutSmoke() {
      long now = System.currentTimeMillis();
      Iterator<Pets.SmokeParticle> iterator = this.smokeParticles.iterator();

      while (iterator.hasNext()) {
         Pets.SmokeParticle particle = iterator.next();
         if (now - particle.spawnTime > 720L) {
            iterator.remove();
         } else {
            particle.position = particle.position.method_1019(particle.velocity);
            particle.velocity = particle.velocity.method_18805(0.96, 0.92, 0.96).method_1031(0.0, 0.0025, 0.0);
         }
      }

      boolean burnout2Warmup = this.brain.getClickAnimationMode() == 2
         && this.brain.getBurnout2WarmupProgress(1.0F) > 0.0F
         && this.brain.getBurnout2FlipProgress(1.0F) <= 0.0F;
      if (burnout2Warmup && now - this.lastSmokeSpawnMs >= 35L) {
         this.spawnBurnoutSmoke(now);
         this.lastSmokeSpawnMs = now;
      }
   }

   private void spawnBurnoutSmoke(long now) {
      class_243 pos = this.brain.getRenderPos(1.0F);
      float yaw = this.brain.getRenderBody(1.0F) * (float) (Math.PI / 180.0);
      class_243 forward = new class_243(-class_3532.method_15374(yaw), 0.0, class_3532.method_15362(yaw));
      class_243 right = new class_243(forward.field_1350, 0.0, -forward.field_1352);
      class_243 back = forward.method_1021(-0.34);
      class_243 backDirection = back.method_1029();

      for (int side = -1; side <= 1; side += 2) {
         class_243 foot = pos.method_1019(back).method_1019(right.method_1021(side * 0.18)).method_1031(0.0, 0.08, 0.0);

         for (int i2 = 0; i2 < 2; i2++) {
            double jitterSide = (this.smokeRandom.nextDouble() - 0.5) * 0.08;
            double jitterBack = this.smokeRandom.nextDouble() * 0.1;
            class_243 spawn = foot.method_1019(right.method_1021(jitterSide)).method_1019(backDirection.method_1021(jitterBack));
            class_243 velocity = backDirection.method_1021(0.018 + this.smokeRandom.nextDouble() * 0.018)
               .method_1019(right.method_1021((this.smokeRandom.nextDouble() - 0.5) * 0.018))
               .method_1031(0.0, 0.012 + this.smokeRandom.nextDouble() * 0.014, 0.0);
            this.smokeParticles.add(new Pets.SmokeParticle(spawn, velocity, 0.11F + this.smokeRandom.nextFloat() * 0.06F, now));
         }
      }

      while (this.smokeParticles.size() > 80) {
         this.smokeParticles.remove(0);
      }
   }

   private void renderSmoke(Event3DRender event) {
      if (!this.smokeParticles.isEmpty()) {
         long now = System.currentTimeMillis();
         class_243 cameraPos = event.getCamera().method_19326();
         class_4587 matrices = event.getMatrices();
         RenderSystem.enableBlend();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, SMOKE_TEXTURE);
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);

         for (Pets.SmokeParticle particle : this.smokeParticles) {
            float age = class_3532.method_15363((float)(now - particle.spawnTime) / 720.0F, 0.0F, 1.0F);
            float alpha = (1.0F - age) * 0.46F;
            float size = particle.size * (0.85F + age * 1.9F);
            int color = 128 + (int)(age * 34.0F);
            int alphaInt = class_3532.method_15340((int)(alpha * 255.0F), 0, 255);
            matrices.method_22903();
            matrices.method_22904(
               particle.position.field_1352 - cameraPos.field_1352,
               particle.position.field_1351 - cameraPos.field_1351,
               particle.position.field_1350 - cameraPos.field_1350
            );
            matrices.method_22907(class_7833.field_40716.rotationDegrees(-event.getCamera().method_19330()));
            matrices.method_22907(class_7833.field_40714.rotationDegrees(event.getCamera().method_19329()));
            Matrix4f matrix = matrices.method_23760().method_23761();
            float half = size * 0.5F;
            buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_1336(color, color, color, alphaInt);
            buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_1336(color, color, color, alphaInt);
            buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_1336(color, color, color, alphaInt);
            buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_1336(color, color, color, alphaInt);
            matrices.method_22909();
         }

         class_286.method_43433(buffer.method_60800());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private static final class SmokeParticle {
      private class_243 position;
      private class_243 velocity;
      private final float size;
      private final long spawnTime;

      private SmokeParticle(class_243 position, class_243 velocity, float size, long spawnTime) {
         this.position = position;
         this.velocity = velocity;
         this.size = size;
         this.spawnTime = spawnTime;
      }
   }
}
