package polar.ru.mods.particular;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.class_2378;
import net.minecraft.class_2400;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class ParticularParticleTypes {
   public static final class_2400 WATER_SPLASH_EMITTER = FabricParticleTypes.simple(true);
   public static final class_2400 WATER_SPLASH = FabricParticleTypes.simple(true);
   public static final class_2400 WATER_SPLASH_FOAM = FabricParticleTypes.simple(true);
   public static final class_2400 WATER_SPLASH_RING = FabricParticleTypes.simple(true);

   private ParticularParticleTypes() {
   }

   public static void register() {
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "water_splash_emitter"), WATER_SPLASH_EMITTER);
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "water_splash"), WATER_SPLASH);
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "water_splash_foam"), WATER_SPLASH_FOAM);
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "water_splash_ring"), WATER_SPLASH_RING);
   }
}
