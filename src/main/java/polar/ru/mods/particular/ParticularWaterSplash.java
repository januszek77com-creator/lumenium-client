package polar.ru.mods.particular;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_746;

public final class ParticularWaterSplash {
   private final Deque<Float> velocities = new ArrayDeque<>(4);

   public void trackVelocity(class_746 player) {
      if (player != null) {
         this.velocities.addLast((float)Math.abs(player.method_18798().field_1351));
         if (this.velocities.size() > 4) {
            this.velocities.removeFirst();
         }
      }
   }

   public void trySpawnOnWaterEntry(class_746 player) {
      if (player != null) {
         class_1937 world = player.method_37908();
         if (world != null && world.field_9236) {
            double surfaceY = this.findWaterSurfaceY(player);
            float speed = this.velocities.isEmpty() ? 0.0F : Collections.max(this.velocities);
            spawnEmitter(world, player.method_23317(), surfaceY, player.method_23321(), player.method_17681() * 2.0F, speed);
         }
      }
   }

   private double findWaterSurfaceY(class_746 player) {
      class_1937 world = player.method_37908();
      class_2338 basePos = class_2338.method_49637(player.method_23317(), player.method_23318(), player.method_23321());

      for (int i = 0; i < 5; i++) {
         class_2338 pos = basePos.method_10086(i);
         class_3610 fluidState = world.method_8316(pos);
         if (fluidState.method_15767(class_3486.field_15517)) {
            return pos.method_10264() + fluidState.method_15763(world, pos) - 0.01;
         }
      }

      return player.method_23318();
   }

   public static void spawnEmitter(class_1937 world, double x, double y, double z, float width, float speed) {
      if (world != null && world.field_9236) {
         world.method_8406(ParticularParticleTypes.WATER_SPLASH_EMITTER, x, y, z, width, speed, 0.0);
      }
   }
}
