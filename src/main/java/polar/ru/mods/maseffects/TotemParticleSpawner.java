package polar.ru.mods.maseffects;

import net.minecraft.class_1309;
import net.minecraft.class_1937;

public final class TotemParticleSpawner {
   private TotemParticleSpawner() {
   }

   public static void spawn(class_1309 entity) {
      if (entity != null) {
         class_1937 world = entity.method_37908();
         if (world != null && world.field_9236) {
            double x = entity.method_23317();
            double y = entity.method_23318() + entity.method_17682() * 0.5;
            double z = entity.method_23321();
            float scale = Math.max(0.4F, entity.method_17681());
            int entityId = entity.method_5628();

            for (int i = 0; i < 17; i++) {
               double offsetX = (Math.random() - 0.5) * entity.method_17681();
               double offsetY = Math.random() * entity.method_17682();
               double offsetZ = (Math.random() - 0.5) * entity.method_17681();
               world.method_8406(MaseffectsParticleTypes.REVIVE, x + offsetX, y + offsetY, z + offsetZ, scale, entityId, 0.0);
            }

            for (int i = 0; i < 99; i++) {
               double spread = 0.32;
               double vx = (Math.random() - 0.5) * spread;
               double vy = Math.random() * 0.22;
               double vz = (Math.random() - 0.5) * spread;
               world.method_8406(MaseffectsParticleTypes.REVIVE_SPARK, x, y, z, entityId, vx, vy);
            }
         }
      }
   }
}
