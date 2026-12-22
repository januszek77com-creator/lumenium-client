package polar.ru.client.modules.impl.render;

import net.minecraft.class_310;
import net.minecraft.class_4184;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.utils.render.customrain.CustomRainPuddles;
import polar.ru.api.utils.render.customrain.RainSplashHandler;
import polar.ru.api.utils.render.customrain.WetnessUniforms;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class CustomRain extends Module {
   public static CustomRain INSTANCE = new CustomRain();
   private final BooleanSetting forceRain = new BooleanSetting("Force Rain", true);
   private final FloatSetting radius = new FloatSetting("Radius", 24.0F, 8.0F, 64.0F, 1.0F);
   private final FloatSetting splashesPerTick = new FloatSetting("Splashes Per Tick", 45.0F, 5.0F, 150.0F, 1.0F);
   private final FloatSetting splashParticleChance = new FloatSetting("Splash Particles", 0.35F, 0.0F, 1.0F, 0.01F);
   private final FloatSetting soundChance = new FloatSetting("Sound Chance", 0.22F, 0.0F, 1.0F, 0.01F);
   private final FloatSetting maxSoundsPerTick = new FloatSetting("Max Sounds", 6.0F, 0.0F, 20.0F, 1.0F);
   private final FloatSetting puddleAmount = new FloatSetting("Puddles", 0.65F, 0.0F, 1.0F, 0.01F);
   private final FloatSetting puddleScale = new FloatSetting("Puddle Scale", 0.3F, 0.05F, 1.0F, 0.01F);
   private float wetness;

   public CustomRain() {
      super("Custom Rain", "Wet ground with puddles, forced rain and splashes on every block", Module.ModuleCategory.RENDER);
      this.addSettings(
         this.forceRain,
         this.radius,
         this.splashesPerTick,
         this.splashParticleChance,
         this.soundChance,
         this.maxSoundsPerTick,
         this.puddleAmount,
         this.puddleScale
      );
      INSTANCE = this;
   }

   public boolean isForceRain() {
      return this.forceRain.isState();
   }

   public int getRadius() {
      return Math.max(1, (int)this.radius.get());
   }

   public int getSplashesPerTick() {
      return Math.max(0, (int)this.splashesPerTick.get());
   }

   public float getSplashParticleChance() {
      return this.splashParticleChance.get();
   }

   public float getSoundChance() {
      return this.soundChance.get();
   }

   public int getMaxSoundsPerTick() {
      return Math.max(0, (int)this.maxSoundsPerTick.get());
   }

   public float getPuddleAmount() {
      return this.puddleAmount.get();
   }

   public float getPuddleScale() {
      return this.puddleScale.get();
   }

   public float getWetness() {
      return this.wetness;
   }

   public void tickWetness() {
      float target = this.isEnable() ? 1.0F : 0.0F;
      this.wetness = this.wetness + (target - this.wetness) * 0.04F;
      if (Math.abs(target - this.wetness) < 0.002F) {
         this.wetness = target;
      }
   }

   public static void clientTick(class_310 mc) {
      CustomRain m = INSTANCE;
      if (m != null) {
         m.tickWetness();
         if (m.isEnable()) {
            RainSplashHandler.tick(mc, m);
         }
      }
   }

   public static void renderHook(class_4184 camera) {
      CustomRain m = INSTANCE;
      if (m != null && m.wetness > 0.002F) {
         WetnessUniforms.update(camera, m);
      }
   }

   @EventLink
   public void onRender3D(Event3DRender var1) {
      CustomRainPuddles.render(var1.getMatrices(), this);
   }
}
