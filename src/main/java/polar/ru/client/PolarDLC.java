package polar.ru.client;

import java.util.Map;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.loader.api.FabricLoader;
import polar.ru.mods.maseffects.MaseffectsParticleTypes;
import polar.ru.mods.maseffects.particles.ReviveParticle;
import polar.ru.mods.maseffects.particles.ReviveSparkParticle;
import polar.ru.mods.particular.ParticularParticleTypes;
import polar.ru.mods.particular.particles.WaterSplashEmitterParticle;
import polar.ru.mods.particular.particles.WaterSplashFoamParticle;
import polar.ru.mods.particular.particles.WaterSplashParticle;
import polar.ru.mods.particular.particles.WaterSplashRingParticle;

public class PolarDLC implements ClientModInitializer {
   public void onInitializeClient() {
      this.hideFromModMenu();

      try {
         ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
         registry.register(MaseffectsParticleTypes.REVIVE, ReviveParticle.Factory::new);
         registry.register(MaseffectsParticleTypes.REVIVE_SPARK, ReviveSparkParticle.Factory::new);
         registry.register(ParticularParticleTypes.WATER_SPLASH, WaterSplashParticle.Factory::new);
         registry.register(ParticularParticleTypes.WATER_SPLASH_FOAM, WaterSplashFoamParticle.Factory::new);
         registry.register(ParticularParticleTypes.WATER_SPLASH_RING, WaterSplashRingParticle.Factory::new);
         registry.register(
            ParticularParticleTypes.WATER_SPLASH_EMITTER,
            (type, world, x, y, z, velocityX, velocityY, velocityZ) -> new WaterSplashEmitterParticle(world, x, y, z, velocityX, velocityY, velocityZ)
         );
      } catch (Throwable var2) {
         System.err.println("[Lumenium] Init armor: client particle init failed - degraded: " + var2);
         var2.printStackTrace();
      }
   }

   private void hideFromModMenu() {
      try {
         if (!FabricLoader.getInstance().isModLoaded("modmenu")) {
            return;
         }

         ClassLoader loader = this.getClass().getClassLoader();

         try {
            Class modMenuClass = loader.loadClass("com.terraformersmc.modmenu.ModMenu");
            if (modMenuClass.getField("MODS").get(null) instanceof Map modsMap) {
               modsMap.remove("lumenium");
            }

            if (modMenuClass.getField("ROOT_MODS").get(null) instanceof Map rootMap) {
               rootMap.remove("lumenium");
            }
         } catch (Throwable var7) {
         }

         try {
            Class configClass = loader.loadClass("com.terraformersmc.modmenu.config.ModMenuConfig");
            Object option = configClass.getField("HIDDEN_MODS").get(null);
            if (option.getClass().getMethod("getValue").invoke(option) instanceof Set hiddenSet) {
               hiddenSet.add("lumenium");
            }
         } catch (Throwable var6) {
         }

         System.err.println("[Lumenium] hidden from Mod Menu");
      } catch (Throwable var8) {
      }
   }
}
