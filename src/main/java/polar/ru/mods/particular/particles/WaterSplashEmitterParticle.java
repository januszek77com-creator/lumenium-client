package polar.ru.mods.particular.particles;

import net.minecraft.class_2398;
import net.minecraft.class_2400;
import net.minecraft.class_3532;
import net.minecraft.class_3999;
import net.minecraft.class_4003;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_707;
import polar.ru.mods.particular.ParticularParticleTypes;

public class WaterSplashEmitterParticle extends class_4003 {
   private final float width;
   private final float speed;
   private boolean spawned;

   public WaterSplashEmitterParticle(class_638 world, double x, double y, double z, double width, double speed, double ignored) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.width = Math.max(0.2F, (float)width);
      this.speed = Math.max(0.0F, (float)speed);
      this.field_3847 = 4;
      this.field_3862 = false;
      this.method_3083(0.0F);
      this.field_17867 = 0.0F;
   }

   public void method_3070() {
      if (this.field_3866++ >= this.field_3847) {
         this.method_3085();
      } else if (!this.spawned) {
         this.spawned = true;
         this.spawnChildren();
      }
   }

   public class_3999 method_18122() {
      return class_3999.field_17832;
   }

   private void spawnChildren() {
      int ringCount = Math.max(8, class_3532.method_15386(this.width * 10.0F));
      double radius = Math.max(0.18, this.width * 0.25);
      double splashUp = 0.06 + this.speed * 0.05;

      for (int i = 0; i < ringCount; i++) {
         double angle = (Math.PI * 2) * i / ringCount;
         double px = this.field_3874 + Math.cos(angle) * radius;
         double pz = this.field_3871 + Math.sin(angle) * radius;
         double vx = Math.cos(angle) * (0.02 + this.speed * 0.02);
         double vz = Math.sin(angle) * (0.02 + this.speed * 0.02);
         this.field_3851.method_8406(ParticularParticleTypes.WATER_SPLASH, px, this.field_3854, pz, vx, splashUp, vz);
         this.field_3851.method_8406(ParticularParticleTypes.WATER_SPLASH_FOAM, px, this.field_3854 + 0.03, pz, vx * 0.55, splashUp * 0.35, vz * 0.55);
      }

      this.field_3851
         .method_8406(ParticularParticleTypes.WATER_SPLASH_RING, this.field_3874, this.field_3854, this.field_3871, 0.0, 0.02 + this.speed * 0.01, 0.0);
      int droplets = Math.max(3, class_3532.method_15386(this.width * 2.0F));

      for (int i = 0; i < droplets; i++) {
         double vx = (this.field_3840.method_43058() - 0.5) * 0.04;
         double vy = 0.05 + this.field_3840.method_43058() * 0.05 + this.speed * 0.03;
         double vz = (this.field_3840.method_43058() - 0.5) * 0.04;
         this.field_3851.method_8406(class_2398.field_18306, this.field_3874, this.field_3854 + 0.02, this.field_3871, vx, vy, vz);
      }
   }

   public static final class Factory implements class_707<class_2400> {
      public class_703 createParticle(
         class_2400 parameters, class_638 world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
      ) {
         return new WaterSplashEmitterParticle(world, x, y, z, velocityX, velocityY, velocityZ);
      }
   }
}
