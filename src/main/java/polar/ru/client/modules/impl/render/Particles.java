package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.class_10142;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class Particles extends Module {
   public static final Particles INSTANCE = new Particles();
   private static final class_2960 GLOW = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private static final Map<String, class_2960> TEXTURES = new HashMap<>();
   private final BooleanSetting hitParticles = new BooleanSetting("Hit particles", true);
   private final BooleanSetting worldParticles = new BooleanSetting("World particles", false);
   private final ModeSetting texture = new ModeSetting(
      "Texture", "Star", "Crown", "Dollar", "Firefly", "Heart", "Lightning", "Line", "Point", "Rhombus", "Snowflake", "Spark", "Star"
   );
   private final FloatSetting amount = new FloatSetting("Amount", 16.0F, 1.0F, 50.0F, 1.0F);
   private final FloatSetting lifetime = new FloatSetting("Lifetime", 1.2F, 0.2F, 5.0F, 0.1F);
   private final FloatSetting size = new FloatSetting("Size", 0.22F, 0.05F, 1.0F, 0.01F);
   private final FloatSetting spread = new FloatSetting("Spread", 0.18F, 0.02F, 0.6F, 0.01F);
   private final List<Particles.Particle> particles = new ArrayList<>();
   private final Random random = new Random();
   private long nextWorldSpawn;

   private Particles() {
      super("Particles", "Particles on hit and around the player", Module.ModuleCategory.RENDER);
      this.addSettings(this.hitParticles, this.worldParticles, this.texture, this.amount, this.lifetime, this.size, this.spread);
   }

   @Override
   public void onDisable() {
      this.particles.clear();
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      if (this.hitParticles.isState() && mc.field_1687 != null) {
         class_1297 target = event.getTarget();
         if (target != null) {
            this.spawn(target.method_19538().method_1031(0.0, target.method_17682() * 0.55, 0.0), Math.round(this.amount.get()));
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         Iterator<Particles.Particle> iterator = this.particles.iterator();

         while (iterator.hasNext()) {
            if (iterator.next().tick()) {
               iterator.remove();
            }
         }

         long now = System.currentTimeMillis();
         if (this.worldParticles.isState() && now >= this.nextWorldSpawn) {
            this.nextWorldSpawn = now + 90L;
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = 3.0 + this.random.nextDouble() * 9.0;
            this.spawn(
               mc.field_1724.method_19538().method_1031(Math.cos(angle) * distance, 1.0 + this.random.nextDouble() * 5.0, Math.sin(angle) * distance), 1
            );
         }
      }
   }

   @EventLink
   public void onRender(Event3DRender event) {
      if (!this.particles.isEmpty()) {
         class_243 camera = event.getCamera().method_19326();
         class_4587 matrices = event.getMatrices();
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.setShader(class_10142.field_53880);

         for (Particles.Particle particle : this.particles) {
            particle.render(matrices, camera, event.getCamera(), event.getTickDelta());
         }

         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private void spawn(class_243 center, int count) {
      long maxAge = (long)(this.lifetime.get() * 1000.0F);

      for (int i = 0; i < count; i++) {
         class_243 velocity = new class_243(
            (this.random.nextDouble() - 0.5) * this.spread.get() * 2.0,
            this.random.nextDouble() * this.spread.get(),
            (this.random.nextDouble() - 0.5) * this.spread.get() * 2.0
         );
         this.particles.add(new Particles.Particle(center, velocity, maxAge, this.random.nextFloat() * 360.0F));
      }
   }

   private class_2960 getTexture() {
      return TEXTURES.getOrDefault(this.texture.getCurrent(), TEXTURES.get("Star"));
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
         this.velocity = this.velocity.method_1021(0.92).method_1031(0.0, -0.0025, 0.0);
         return System.currentTimeMillis() - this.born >= this.maxAge;
      }

      private void render(class_4587 matrices, class_243 cameraPos, class_4184 camera, float tickDelta) {
         float age = class_3532.method_15363((float)(System.currentTimeMillis() - this.born) / (float)this.maxAge, 0.0F, 1.0F);
         int color = ColorUtils.setAlphaColor(ColorUtils.getThemeColor((int)(this.roll + age * 180.0F)), (int)(255.0F * (1.0F - age)));
         class_243 point = this.previous.method_35590(this.position, tickDelta).method_1020(cameraPos);
         matrices.method_22903();
         matrices.method_22904(point.field_1352, point.field_1351, point.field_1350);
         matrices.method_22907(class_7833.field_40716.rotationDegrees(-camera.method_19330()));
         matrices.method_22907(class_7833.field_40714.rotationDegrees(camera.method_19329()));
         matrices.method_22907(class_7833.field_40718.rotationDegrees(this.roll + age * 180.0F));
         Matrix4f matrix = matrices.method_23760().method_23761();
         float half = Particles.this.size.get() * (1.0F - age * 0.25F);
         int glow = ColorUtils.setAlphaColor(ColorUtils.getThemeColor((int)(this.roll + age * 180.0F)), (int)(90.0F * (1.0F - age)));
         RenderSystem.setShaderTexture(0, Particles.GLOW);
         drawQuad(matrix, half * 2.15F, glow);
         RenderSystem.setShaderTexture(0, Particles.this.getTexture());
         drawQuad(matrix, half, color);
         matrices.method_22909();
      }

      private static void drawQuad(Matrix4f matrix, float half, int color) {
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_39415(color);
         buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_39415(color);
         buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_39415(color);
         buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_39415(color);
         class_286.method_43433(buffer.method_60800());
      }
   }
}
