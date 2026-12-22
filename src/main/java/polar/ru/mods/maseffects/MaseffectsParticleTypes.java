package polar.ru.mods.maseffects;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.class_2378;
import net.minecraft.class_2400;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class MaseffectsParticleTypes {
   public static final class_2400 REVIVE = FabricParticleTypes.simple(true);
   public static final class_2400 REVIVE_SPARK = FabricParticleTypes.simple(true);

   private MaseffectsParticleTypes() {
   }

   public static void register() {
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "revive"), REVIVE);
      class_2378.method_10230(class_7923.field_41180, class_2960.method_60655("lumenium", "revive_spark"), REVIVE_SPARK);
   }
}
