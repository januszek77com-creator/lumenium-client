package polar.ru.api.utils.player;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1304;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_745;
import net.minecraft.class_1297.class_5529;

public final class FakePlayerManager {
   private static final class_310 mc = class_310.method_1551();
   private static class_745 fake;

   private FakePlayerManager() {
   }

   public static void add(String name, float health, boolean copyInventory) {
      if (mc.field_1724 != null && mc.field_1687 instanceof class_638 world) {
         clear();

         try {
            class_745 entity = new class_745(world, mc.field_1724.method_7334());
            entity.method_5826(UUID.randomUUID());
            entity.method_5838(900000000 + ThreadLocalRandom.current().nextInt(1000000));
            entity.method_5719(mc.field_1724);
            entity.field_6283 = mc.field_1724.field_6283;
            entity.field_6241 = mc.field_1724.field_6241;
            entity.method_36457(mc.field_1724.method_36455());
            entity.method_6033(Math.max(1.0F, Math.min(40.0F, health)));
            if (copyInventory) {
               for (class_1304 slot : class_1304.values()) {
                  entity.method_5673(slot, mc.field_1724.method_6118(slot));
               }

               entity.method_31548().field_7545 = mc.field_1724.method_31548().field_7545;

               for (int i = 0; i < 36; i++) {
                  entity.method_31548().method_5447(i, mc.field_1724.method_31548().method_5438(i));
               }
            }

            world.method_53875(entity);
            fake = entity;
         } catch (Exception var10) {
            fake = null;
         }
      }
   }

   public static void clear() {
      if (fake != null) {
         try {
            if (mc.field_1687 != null && fake.method_37908() == mc.field_1687) {
               mc.field_1687.method_2945(fake.method_5628(), class_5529.field_26999);
            }
         } catch (Exception var1) {
         }

         fake = null;
      }
   }

   public static boolean isSpawned() {
      return fake != null && mc.field_1687 != null && fake.method_37908() == mc.field_1687;
   }
}
