package polar.ru.mods.maseffects.particles;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteProvider;
import net.minecraft.class_1297;
import net.minecraft.class_2400;
import net.minecraft.class_3532;
import net.minecraft.class_3999;
import net.minecraft.class_4002;
import net.minecraft.class_4003;
import net.minecraft.class_638;
import net.minecraft.class_703;
import net.minecraft.class_707;

public class ReviveSparkParticle extends class_4003 {
   private final class_4002 sprites;
   private final int targetEntityId;
   private final float startScale;

   public ReviveSparkParticle(class_638 world, double x, double y, double z, class_4002 sprites, double targetEntityId, double velocityX, double velocityY) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.sprites = sprites;
      this.targetEntityId = class_3532.method_15357(targetEntityId);
      this.startScale = 0.16F + this.field_3840.method_43057() * 0.08F;
      this.field_3847 = 18 + this.field_3840.method_43048(8);
      this.field_3862 = false;
      this.method_3084(1.0F, 1.0F, 1.0F);
      this.method_3083(0.0F);
      this.field_17867 = this.startScale;
      this.field_3852 = velocityX * 0.08 + (this.field_3840.method_43058() - 0.5) * 0.02;
      this.field_3869 = velocityY * 0.08 + (this.field_3840.method_43058() - 0.5) * 0.02 + 0.02;
      this.field_3850 = (this.field_3840.method_43058() - 0.5) * 0.02;
      this.method_18142(sprites);
   }

   public void method_3070() {
      if (this.field_3866++ >= this.field_3847) {
         this.method_3085();
      } else {
         class_1297 entity = this.field_3851.method_8469(this.targetEntityId);
         if (entity != null) {
            double tx = entity.method_23317();
            double ty = entity.method_23318() + entity.method_17682() * 0.5;
            double tz = entity.method_23321();
            double dx = tx - this.field_3874;
            double dy = ty - this.field_3854;
            double dz = tz - this.field_3871;
            double distance = Math.max(0.001, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double pull = this.field_3866 > 6 ? 0.075 : 0.025;
            this.field_3852 += dx / distance * pull;
            this.field_3869 += dy / distance * pull;
            this.field_3850 += dz / distance * pull;
         }

         this.field_3852 *= 0.94;
         this.field_3869 *= 0.94;
         this.field_3850 *= 0.94;
         this.method_3069(this.field_3852, this.field_3869, this.field_3850);
         this.method_18142(this.sprites);
         float life = (float)this.field_3866 / this.field_3847;
         this.method_3083(class_3532.method_15363(1.0F - life * 1.25F, 0.0F, 1.0F));
         this.field_17867 = this.startScale * (1.0F - life * 0.45F);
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
         return new ReviveSparkParticle(world, x, y, z, this.sprites, velocityX, velocityY, velocityZ);
      }
   }
}
