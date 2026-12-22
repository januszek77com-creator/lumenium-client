package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_5498;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class DashTrails extends Module {
   public static final DashTrails INSTANCE = new DashTrails();
   private static final class_2960 BLOOM = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private static final class_2960 SPARK = class_2960.method_60655("lumenium", "textures/particle/spark.png");
   private static final long FRAME_DURATION_MS = 45L;
   private static final int DASH_FRAME_COUNT = 21;
   private final FloatSetting lifetime = new FloatSetting("Lifetime", 0.9F, 0.35F, 2.5F, 0.05F);
   private final FloatSetting density = new FloatSetting("Density", 12.0F, 4.0F, 20.0F, 0.5F);
   private final FloatSetting scale = new FloatSetting("Scale", 1.0F, 0.55F, 1.8F, 0.05F);
   private final List<DashTrails.Sprite> sprites = new ArrayList<>();
   private final Random random = new Random();
   private class_243 lastPosition;

   private DashTrails() {
      super("DashTrails", "Leaves a glowing trail while moving", Module.ModuleCategory.RENDER);
      this.addSettings(this.lifetime, this.density, this.scale);
   }

   @Override
   public void onDisable() {
      this.sprites.clear();
      this.lastPosition = null;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_243 current = mc.field_1724.method_19538();
         if (this.lastPosition != null) {
            this.spawnBetween(this.lastPosition, current);
         }

         this.lastPosition = current;
         Iterator<DashTrails.Sprite> it = this.sprites.iterator();

         while (it.hasNext()) {
            if (it.next().tick()) {
               it.remove();
            }
         }
      }
   }

   @EventLink
   public void onRender(Event3DRender event) {
      if (!this.sprites.isEmpty() && mc.field_1690.method_31044() != class_5498.field_26664) {
         class_243 camera = event.getCamera().method_19326();
         class_4587 matrices = event.getMatrices();
         float delta = event.getTickDelta();
         class_243 up = toVec3d(new Vector3f(0.0F, 1.0F, 0.0F).rotate(event.getCamera().method_23767())).method_1029();
         class_243 left = toVec3d(new Vector3f(-1.0F, 0.0F, 0.0F).rotate(event.getCamera().method_23767())).method_1029();
         class_243 forward = toVec3d(new Vector3f(0.0F, 0.0F, 1.0F).rotate(event.getCamera().method_23767())).method_1029();
         Matrix4f matrix = matrices.method_23760().method_23761();
         long frame = System.currentTimeMillis() / 45L;
         int tint = ColorUtils.getThemeColor(360);
         int red = tint >> 16 & 0xFF;
         int green = tint >> 8 & 0xFF;
         int blue = tint & 0xFF;
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.setShader(class_10142.field_53880);

         for (DashTrails.Sprite sprite : this.sprites) {
            float progress = sprite.progress(delta);
            float alpha = sprite.alpha(delta);
            int alphaInt = class_3532.method_15340((int)(255.0F * alpha), 0, 255);
            if (alphaInt > 1) {
               class_243 center = sprite.previous.method_35590(sprite.position, delta).method_1020(camera);
               float rotation = (float)Math.toDegrees(Math.atan2(sprite.facing.method_1026(up), sprite.facing.method_1026(left))) + sprite.roll;
               double radians = Math.toRadians(rotation);
               double cos = Math.cos(radians);
               double sin = Math.sin(radians);
               class_243 axisX = left.method_1021(cos).method_1019(up.method_1021(-sin));
               class_243 axisY = left.method_1021(sin).method_1019(up.method_1021(cos));
               double width = sprite.width * (1.0F - progress * 0.18F);
               double height = sprite.height * (1.08F - progress * 0.15F);
               int frameIndex = (int)(((float)(frame + sprite.frameOffset) + progress * 6.0F) % 21.0F);
               int core = color(255, 255, 255, (int)(alphaInt * 0.95F));
               int glow = color(red, green, blue, (int)(alphaInt * 0.55F));
               int dark = color((int)(red * 0.45F), (int)(green * 0.45F), (int)(blue * 0.45F), (int)(alphaInt * 0.7F));
               int main = color(red, green, blue, alphaInt);
               billboard(
                  matrix, BLOOM, center, axisX, axisY, forward, 0.0, width * (1.85 - progress * 0.2), width * (1.85 - progress * 0.2), glow, glow, glow, glow
               );
               billboard(matrix, SPARK, center, axisX, axisY, forward, 0.002 + frameIndex * 1.0E-6, width, height, dark, main, main, dark);
               billboard(matrix, SPARK, center, axisX, axisY, forward, 0.004 + frameIndex * 1.0E-6, width * 0.78, height * 0.78, core, core, core, core);
            }
         }

         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private static void billboard(
      Matrix4f matrix,
      class_2960 texture,
      class_243 center,
      class_243 axisX,
      class_243 axisY,
      class_243 forward,
      double bias,
      double width,
      double height,
      int c0,
      int c1,
      int c2,
      int c3
   ) {
      double halfW = width * 0.5;
      double halfH = height * 0.5;
      class_243 base = center.method_1019(forward.method_1021(bias));
      quad(
         matrix,
         texture,
         base.method_1019(axisX.method_1021(-halfW)).method_1019(axisY.method_1021(halfH)),
         base.method_1019(axisX.method_1021(halfW)).method_1019(axisY.method_1021(halfH)),
         base.method_1019(axisX.method_1021(halfW)).method_1019(axisY.method_1021(-halfH)),
         base.method_1019(axisX.method_1021(-halfW)).method_1019(axisY.method_1021(-halfH)),
         c0,
         c1,
         c2,
         c3
      );
   }

   private static void quad(Matrix4f matrix, class_2960 texture, class_243 a, class_243 b, class_243 c, class_243 d, int c0, int c1, int c2, int c3) {
      RenderSystem.setShaderTexture(0, texture);
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
      buffer.method_22918(matrix, (float)a.field_1352, (float)a.field_1351, (float)a.field_1350).method_22913(0.0F, 0.0F).method_39415(c0);
      buffer.method_22918(matrix, (float)b.field_1352, (float)b.field_1351, (float)b.field_1350).method_22913(1.0F, 0.0F).method_39415(c1);
      buffer.method_22918(matrix, (float)c.field_1352, (float)c.field_1351, (float)c.field_1350).method_22913(1.0F, 1.0F).method_39415(c2);
      buffer.method_22918(matrix, (float)d.field_1352, (float)d.field_1351, (float)d.field_1350).method_22913(0.0F, 1.0F).method_39415(c3);
      class_286.method_43433(buffer.method_60800());
   }

   private static class_243 toVec3d(Vector3f vector) {
      return new class_243(vector.x(), vector.y(), vector.z());
   }

   private static int color(int red, int green, int blue, int alpha) {
      return class_3532.method_15340(alpha, 0, 255) << 24
         | class_3532.method_15340(red, 0, 255) << 16
         | class_3532.method_15340(green, 0, 255) << 8
         | class_3532.method_15340(blue, 0, 255);
   }

   private void spawnBetween(class_243 from, class_243 to) {
      class_243 delta = to.method_1020(from);
      double distanceMoved = delta.method_1033();
      if (!(distanceMoved < 0.02) && !mc.field_1724.method_3144()) {
         class_243 direction = delta.method_1021(1.0 / distanceMoved);
         class_243 back = direction.method_1021(-1.0);
         class_243 side = new class_243(-direction.field_1350, 0.0, direction.field_1352);
         side = side.method_1027() < 1.0E-4 ? new class_243(1.0, 0.0, 0.0) : side.method_1029();
         float playerHeight = mc.field_1724.method_17682() - (mc.field_1724.method_5715() ? 0.15F : 0.0F);
         int bursts = class_3532.method_15340((int)Math.ceil(distanceMoved * (this.density.get() * 1.35F)), 1, 5);
         int maxAge = Math.max(8, (int)(this.lifetime.get() * 20.0F));
         float distanceFactor = class_3532.method_15363((float)(distanceMoved * 6.0), 0.0F, 1.3F);

         for (int burst = 0; burst < bursts; burst++) {
            double t = bursts == 1 ? 1.0 : (double)burst / (bursts - 1);
            class_243 base = from.method_1019(delta.method_1021(t)).method_1031(0.0, playerHeight * 0.18, 0.0);
            int count = 3 + this.random.nextInt(2) + (distanceFactor > 0.75F ? 1 : 0);

            for (int i = 0; i < count; i++) {
               double vertical = (this.random.nextDouble() - 0.1) * playerHeight * 0.85;
               double sideways = (this.random.nextDouble() - 0.5) * (0.28 + distanceFactor * 0.15);
               double backward = this.random.nextDouble() * (0.2 + distanceFactor * 0.18);
               class_243 position = base.method_1031(0.0, vertical, 0.0).method_1019(side.method_1021(sideways)).method_1019(back.method_1021(backward));
               class_243 facing = back.method_1019(side.method_1021((this.random.nextDouble() - 0.5) * 0.35))
                  .method_1031(0.0, (this.random.nextDouble() - 0.5) * 0.18, 0.0);
               facing = facing.method_1027() < 1.0E-4 ? back : facing.method_1029();
               class_243 velocity = back.method_1021(0.012 + distanceFactor * 0.02 + this.random.nextDouble() * 0.01)
                  .method_1019(side.method_1021((this.random.nextDouble() - 0.5) * 0.008))
                  .method_1031(0.0, (this.random.nextDouble() - 0.5) * 0.008 + 0.002, 0.0);
               float width = this.scale.get() * (0.34F + this.random.nextFloat() * 0.18F + distanceFactor * 0.08F);
               float height = width * (0.24F + this.random.nextFloat() * 0.08F);
               this.sprites
                  .add(
                     new DashTrails.Sprite(
                        position, velocity, facing, width, height, (float)((this.random.nextDouble() - 0.5) * 18.0), this.random.nextInt(21), maxAge
                     )
                  );
            }
         }
      }
   }

   private static final class Sprite {
      private class_243 previous;
      private class_243 position;
      private class_243 velocity;
      private final class_243 facing;
      private final float width;
      private final float height;
      private final float roll;
      private final int frameOffset;
      private final int maxAge;
      private int age;

      private Sprite(class_243 position, class_243 velocity, class_243 facing, float width, float height, float roll, int frameOffset, int maxAge) {
         this.previous = this.position = position;
         this.velocity = velocity;
         this.facing = facing;
         this.width = width;
         this.height = height;
         this.roll = roll;
         this.frameOffset = frameOffset;
         this.maxAge = maxAge;
      }

      private boolean tick() {
         this.previous = this.position;
         this.position = this.position.method_1019(this.velocity);
         this.velocity = this.velocity.method_1021(0.9).method_1031(0.0, 0.0015, 0.0);
         return ++this.age >= this.maxAge;
      }

      private float progress(float delta) {
         return class_3532.method_15363((this.age + delta) / this.maxAge, 0.0F, 1.0F);
      }

      private float alpha(float delta) {
         float fade = 1.0F - this.progress(delta);
         return class_3532.method_15363((float)Math.pow(Math.sin(fade * Math.PI * 0.5), 0.85), 0.0F, 1.0F);
      }
   }
}
