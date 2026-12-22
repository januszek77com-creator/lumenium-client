package polar.ru.api.utils.player;

import net.minecraft.class_3532;
import polar.ru.api.QClient;

public final class Counter implements QClient {
   private static int currentFPS;

   public static void updateFPS() {
      int prevFPS = mc.method_47599();
      currentFPS = class_3532.method_48781(0.5F, prevFPS, currentFPS);
   }

   private Counter() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static int getCurrentFPS() {
      return currentFPS;
   }
}
