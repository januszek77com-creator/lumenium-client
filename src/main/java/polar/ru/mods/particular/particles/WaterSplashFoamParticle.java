package polar.ru.mods.particular.particles;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.minecraft.class_2400;
import net.minecraft.class_4002;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_707;

public class WaterSplashFoamParticle extends WaterSplashParticle {
   public WaterSplashFoamParticle(class_638 world, double x, double y, double z, class_4002 sprites, double velocityX, double velocityY, double velocityZ) {
      super(world, x, y, z, sprites, velocityX, velocityY, velocityZ);
      this.method_3084(1.0F, 1.0F, 1.0F);
      this.method_3083(0.85F);
   }

   public static final class Factory implements class_707<class_2400> {
      private final FabricSpriteProvider sprites;

      public Factory(FabricSpriteProvider sprites) {
         this.sprites = sprites;
      }

      public class_703 createParticle(
         class_2400 parameters, class_638 world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
      ) {
         return new WaterSplashFoamParticle(world, x, y, z, this.sprites, velocityX, velocityY, velocityZ);
      }
   }
}
