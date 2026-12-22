package polar.ru.mods.particular.particles;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.minecraft.class_2400;
import net.minecraft.class_3532;
import net.minecraft.class_3999;
import net.minecraft.class_4002;
import net.minecraft.class_4003;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_707;

public class WaterSplashRingParticle extends class_4003 {
   private final class_4002 sprites;
   private final float startScale;

   public WaterSplashRingParticle(class_638 world, double x, double y, double z, class_4002 sprites, double velocityX, double velocityY, double velocityZ) {
      super(world, x, y, z, velocityX, velocityY, velocityZ);
      this.sprites = sprites;
      this.startScale = 0.14F + this.field_3840.method_43057() * 0.06F;
      this.field_3847 = 16 + this.field_3840.method_43048(6);
      this.field_3862 = false;
      this.field_3869 = 0.01;
      this.method_3084(0.82F, 0.92F, 1.0F);
      this.field_17867 = this.startScale;
      this.method_3083(0.9F);
      this.method_18142(sprites);
   }

   public void method_3070() {
      if (this.field_3866++ >= this.field_3847) {
         this.method_3085();
      } else {
         this.field_3852 *= 0.92;
         this.field_3869 *= 0.9;
         this.field_3850 *= 0.92;
         this.method_3069(this.field_3852, this.field_3869, this.field_3850);
         float life = (float)this.field_3866 / this.field_3847;
         this.field_17867 = this.startScale * (1.0F + life * 2.2F);
         this.method_3083(class_3532.method_15363(1.0F - life * 1.15F, 0.0F, 1.0F));
         this.method_18142(this.sprites);
      }
   }

   public class_3999 method_18122() {
      return class_3999.field_17829;
   }

   public static final class Factory implements class_707<class_2400> {
      private final FabricSpriteProvider sprites;

      public Factory(FabricSpriteProvider sprites) {
         this.sprites = sprites;
      }

      public class_703 createParticle(
         class_2400 parameters, class_638 world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
      ) {
         return new WaterSplashRingParticle(world, x, y, z, this.sprites, velocityX, velocityY, velocityZ);
      }
   }
}
