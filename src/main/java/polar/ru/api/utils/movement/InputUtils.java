package polar.ru.api.utils.movement;

import net.minecraft.class_304;
import net.minecraft.class_3675;
import polar.ru.api.QClient;

public final class InputUtils implements QClient {
   private static boolean movementLocked;

   public static void lockMovement() {
      movementLocked = true;
      unpressMovementKeys();
   }

   public static void unlockMovement() {
      movementLocked = false;
   }

   public static boolean isMovementLocked() {
      return movementLocked;
   }

   private static void unpressMovementKeys() {
      if (mc != null && mc.field_1690 != null) {
         mc.field_1690.field_1894.method_23481(false);
         mc.field_1690.field_1881.method_23481(false);
         mc.field_1690.field_1913.method_23481(false);
         mc.field_1690.field_1849.method_23481(false);
         mc.field_1690.field_1903.method_23481(false);
         mc.field_1690.field_1832.method_23481(false);
         mc.field_1690.field_1867.method_23481(false);
      }
   }

   public static void syncMovementKeys(class_304[] bindings) {
      if (mc != null && mc.method_22683() != null && mc.field_1690 != null && !movementLocked) {
         for (class_304 binding : bindings) {
            binding.method_23481(class_3675.method_15987(mc.method_22683().method_4490(), binding.method_1429().method_1444()));
         }
      }
   }

   private InputUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
