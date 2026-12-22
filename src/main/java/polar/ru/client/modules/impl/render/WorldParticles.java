package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_10142;
import net.minecraft.class_2338;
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
import net.minecraft.class_9958;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class WorldParticles extends Module {
   public static WorldParticles INSTANCE = new WorldParticles();
   private static final class_2960 GLOW_TEX = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private static final float SPAWN_RADIUS = 24.0F;
   private static final double RECYCLE_DISTANCE_SQ = 900.0;
   private static final double MAX_RENDER_DISTANCE_SQ = 784.0;
   private static final float BASE_SIZE = 0.16F;
   private static final float[] LAYER_SCALE = new float[]{5.5F, 2.6F, 1.0F};
   private static final float[] LAYER_ALPHA = new float[]{0.1F, 0.3F, 0.95F};
   private final FloatSetting count = new FloatSetting("Count", 120.0F, 10.0F, 500.0F, 5.0F);
   private final FloatSetting size = new FloatSetting("Size", 1.0F, 0.2F, 4.0F, 0.1F);
   private final FloatSetting speed = new FloatSetting("Speed", 1.0F, 0.1F, 4.0F, 0.1F);
   private final FloatSetting minHeight = new FloatSetting("Min Height", 1.0F, 1.0F, 20.0F, 1.0F);
   private final FloatSetting maxHeight = new FloatSetting("Max Height", 12.0F, 1.0F, 20.0F, 1.0F);
   private final FloatSetting brightness = new FloatSetting("Brightness", 1.0F, 0.2F, 2.0F, 0.1F);
   private final List<WorldParticles.Orb> orbs = new ArrayList<>();
   private final Random random = new Random();
   private long lastNanos = 0L;
   private int frame = 0;

   public WorldParticles() {
      super("World Particles", "Glowing orbs floating in the world (Theme color)", Module.ModuleCategory.RENDER);
      this.addSettings(this.count, this.size, this.speed, this.minHeight, this.maxHeight, this.brightness);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.orbs.clear();
      this.lastNanos = 0L;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.orbs.clear();
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         long now = System.nanoTime();
         float dt = this.lastNanos == 0L ? 0.0F : (float)((now - this.lastNanos) / 1.0E9);
         this.lastNanos = now;
         dt = class_3532.method_15363(dt, 0.0F, 0.05F);
         this.update(dt);
         this.render(event);
      }
   }

   private boolean isSolid(int x, int y, int z) {
      class_2338 pos = new class_2338(x, y, z);
      return !mc.field_1687.method_8320(pos).method_26220(mc.field_1687, pos).method_1110();
   }

   private double findGround(int x, int startY, int z) {
      int y = startY;
      if (!this.isSolid(x, y, z)) {
         for (int limit = Math.max(mc.field_1687.method_31607(), y - 64); y > limit; y--) {
            if (this.isSolid(x, y - 1, z)) {
               return y;
            }
         }

         return Double.NaN;
      } else {
         int limit = y + 24;

         while (y < limit && this.isSolid(x, y, z)) {
            y++;
         }

         return this.isSolid(x, y, z) ? Double.NaN : y;
      }
   }

   private float heightLo() {
      return Math.min(this.minHeight.get(), this.maxHeight.get());
   }

   private float heightHi() {
      return Math.max(this.minHeight.get(), this.maxHeight.get());
   }

   private void update(float dt) {
      this.frame++;
      int target = (int)this.count.get();
      int current = this.orbs.size();
      if (current < target) {
         int budget = 60;

         while (this.orbs.size() < target && budget-- > 0) {
            WorldParticles.Orb o = this.spawn(true);
            if (o != null) {
               this.orbs.add(o);
            }
         }
      } else if (current > target) {
         this.orbs.subList(target, current).clear();
      }

      float spd = this.speed.get();
      class_243 playerPos = mc.field_1724.method_19538();
      float step = dt * 60.0F;
      float lo = this.heightLo();
      float hi = this.heightHi();

      for (int i = this.orbs.size() - 1; i >= 0; i--) {
         WorldParticles.Orb o = this.orbs.get(i);
         o.age += step;
         o.phase += 0.02F * step * spd;
         o.x = o.x + (o.vx + Math.sin(o.phase + o.offset) * 0.0035F) * spd * step;
         o.y = o.y + (o.vy + Math.sin(o.phase * 0.7F + o.offset * 1.3F) * 0.003F) * spd * step;
         o.z = o.z + (o.vz + Math.cos(o.phase * 0.9F + o.offset) * 0.0035F) * spd * step;
         double dx = o.x - playerPos.field_1352;
         double dy = o.y - playerPos.field_1351;
         double dz = o.z - playerPos.field_1350;
         boolean recycle = o.age >= o.life || dx * dx + dy * dy + dz * dz > 900.0;
         if (!recycle && !this.isClear(o.x, o.y, o.z)) {
            recycle = true;
         }

         if (!recycle && (this.frame + i) % 20 == 0) {
            double ground = this.findGround(class_3532.method_15357(o.x), class_3532.method_15357(o.y), class_3532.method_15357(o.z));
            if (Double.isNaN(ground)) {
               recycle = true;
            } else {
               double above = o.y - ground;
               if (above < lo) {
                  o.y += (lo - above) * 0.35;
               } else if (above > hi) {
                  o.y -= (above - hi) * 0.35;
               }
            }
         }

         if (recycle) {
            WorldParticles.Orb replacement = this.spawn(false);
            if (replacement != null) {
               this.orbs.set(i, replacement);
            } else {
               this.orbs.remove(i);
            }
         }
      }
   }

   private WorldParticles.Orb spawn(boolean randomAge) {
      float lo = this.heightLo();
      float hi = this.heightHi();

      for (int attempt = 0; attempt < 6; attempt++) {
         double ox;
         double oz;
         do {
            ox = this.random.nextDouble() * 2.0 - 1.0;
            oz = this.random.nextDouble() * 2.0 - 1.0;
         } while (ox * ox + oz * oz > 1.0);

         double x = mc.field_1724.method_23317() + ox * 24.0;
         double z = mc.field_1724.method_23321() + oz * 24.0;
         double ground = this.findGround(class_3532.method_15357(x), class_3532.method_15357(mc.field_1724.method_23318()) + 3, class_3532.method_15357(z));
         if (!Double.isNaN(ground)) {
            double y = ground + lo + this.random.nextDouble() * (hi - lo);
            if (this.isClear(x, y, z)) {
               WorldParticles.Orb o = new WorldParticles.Orb();
               o.x = x;
               o.y = y;
               o.z = z;
               o.vx = (this.random.nextFloat() - 0.5F) * 0.016F;
               o.vy = (this.random.nextFloat() - 0.5F) * 0.008F;
               o.vz = (this.random.nextFloat() - 0.5F) * 0.016F;
               o.life = 400.0F + this.random.nextInt(500);
               o.age = randomAge ? this.random.nextFloat() * o.life * 0.9F : 0.0F;
               o.phase = this.random.nextFloat() * (float) (Math.PI * 2);
               o.offset = this.random.nextFloat() * 10.0F;
               o.scale = 0.6F + this.random.nextFloat() * 0.8F;
               o.colorIndex = this.random.nextInt(360);
               return o;
            }
         }
      }

      return null;
   }

   private void render(Event3DRender e) {
      class_4587 ms = e.getMatrices();
      class_4184 camera = e.getCamera();
      class_243 cam = camera.method_19326();
      float yaw = (float)Math.toRadians(camera.method_19330());
      float pitch = (float)Math.toRadians(camera.method_19329());
      double lookX = -class_3532.method_15374(yaw) * class_3532.method_15362(pitch);
      double lookY = -class_3532.method_15374(pitch);
      double lookZ = class_3532.method_15362(yaw) * class_3532.method_15362(pitch);
      float bright = this.brightness.get();
      float baseSize = 0.16F * this.size.get();
      class_287 builder = null;
      int i = 0;

      for (int sz = this.orbs.size(); i < sz; i++) {
         WorldParticles.Orb o = this.orbs.get(i);
         double dx = o.x - cam.field_1352;
         double dy = o.y - cam.field_1351;
         double dz = o.z - cam.field_1350;
         double distSq = dx * dx + dy * dy + dz * dz;
         if (!(distSq > 784.0) && !(dx * lookX + dy * lookY + dz * lookZ < -1.0)) {
            float lifeFade = Math.min(class_3532.method_15363(o.age / 40.0F, 0.0F, 1.0F), class_3532.method_15363((o.life - o.age) / 60.0F, 0.0F, 1.0F));
            float distFade = class_3532.method_15363((float)((784.0 - distSq) / 274.4), 0.0F, 1.0F);
            float twinkle = 0.8F + 0.2F * (float)Math.sin(o.phase * 3.0F + o.offset);
            float alpha = lifeFade * distFade * twinkle * bright;
            if (!(alpha < 0.01F)) {
               if (builder == null) {
                  builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
               }

               int rgb = ColorUtils.getThemeColor(o.colorIndex);
               float r = (rgb >> 16 & 0xFF) / 255.0F;
               float g = (rgb >> 8 & 0xFF) / 255.0F;
               float b = (rgb & 0xFF) / 255.0F;
               ms.method_22903();
               ms.method_22904(dx, dy, dz);
               ms.method_22907(class_7833.field_40716.rotationDegrees(-camera.method_19330()));
               ms.method_22907(class_7833.field_40714.rotationDegrees(camera.method_19329()));
               Matrix4f m = ms.method_23760().method_23761();

               for (int layer = 0; layer < LAYER_SCALE.length; layer++) {
                  float hs = baseSize * o.scale * LAYER_SCALE[layer] * 0.5F;
                  float a = Math.min(1.0F, alpha * LAYER_ALPHA[layer]);
                  float k = layer == LAYER_SCALE.length - 1 ? 0.45F : 0.0F;
                  float cr = r + (1.0F - r) * k;
                  float cg = g + (1.0F - g) * k;
                  float cb = b + (1.0F - b) * k;
                  builder.method_22918(m, -hs, hs, 0.0F).method_22913(0.0F, 1.0F).method_22915(cr, cg, cb, a);
                  builder.method_22918(m, hs, hs, 0.0F).method_22913(1.0F, 1.0F).method_22915(cr, cg, cb, a);
                  builder.method_22918(m, hs, -hs, 0.0F).method_22913(1.0F, 0.0F).method_22915(cr, cg, cb, a);
                  builder.method_22918(m, -hs, -hs, 0.0F).method_22913(0.0F, 0.0F).method_22915(cr, cg, cb, a);
               }

               ms.method_22909();
            }
         }
      }

      if (builder != null) {
         class_9958 previousFog = RenderSystem.getShaderFog();
         RenderSystem.setShaderFog(class_9958.field_53065);

         try {
            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
            RenderSystem.setShader(class_10142.field_53880);
            RenderSystem.setShaderTexture(0, GLOW_TEX);
            class_286.method_43433(builder.method_60800());
         } finally {
            RenderSystem.setShaderFog(previousFog);
         }

         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private boolean isClear(double var1, double var3, double var5) {
      return !this.isSolid(class_3532.method_15357(var1 + 0.0), class_3532.method_15357(var3 + 0.0), class_3532.method_15357(var5 + 0.0))
         && !this.isSolid(class_3532.method_15357(var1 + 0.45), class_3532.method_15357(var3 + 0.0), class_3532.method_15357(var5 + 0.0))
         && !this.isSolid(class_3532.method_15357(var1 + -0.45), class_3532.method_15357(var3 + 0.0), class_3532.method_15357(var5 + 0.0))
         && !this.isSolid(class_3532.method_15357(var1 + 0.0), class_3532.method_15357(var3 + 0.45), class_3532.method_15357(var5 + 0.0))
         && !this.isSolid(class_3532.method_15357(var1 + 0.0), class_3532.method_15357(var3 + -0.45), class_3532.method_15357(var5 + 0.0))
         && !this.isSolid(class_3532.method_15357(var1 + 0.0), class_3532.method_15357(var3 + 0.0), class_3532.method_15357(var5 + 0.45))
         && !this.isSolid(class_3532.method_15357(var1 + 0.0), class_3532.method_15357(var3 + 0.0), class_3532.method_15357(var5 + -0.45));
   }

   private static class Orb {
      double x;
      double y;
      double z;
      float vx;
      float vy;
      float vz;
      float age;
      float life;
      float phase;
      float offset;
      float scale;
      int colorIndex;
   }
}
