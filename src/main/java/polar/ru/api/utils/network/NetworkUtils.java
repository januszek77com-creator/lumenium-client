package polar.ru.api.utils.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2535;
import net.minecraft.class_2596;
import polar.ru.api.QClient;

public final class NetworkUtils implements QClient {
   private static final List<class_2596<?>> silentPackets = new ArrayList<>();
   private static volatile class_2535 currentConnection;

   public static void sendSilentPacket(class_2596<?> packet) {
      silentPackets.add(packet);
      mc.method_1562().method_52787(packet);
   }

   public static void sendPacket(class_2596<?> packet) {
      mc.method_1562().method_52787(packet);
   }

   private NetworkUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static List<class_2596<?>> getSilentPackets() {
      return silentPackets;
   }

   public static void clearSilentPackets() {
      silentPackets.clear();
   }

   public static class_2535 getCurrentConnection() {
      return currentConnection;
   }

   public static void setCurrentConnection(class_2535 connection) {
      currentConnection = connection;
   }

   public static void clearCurrentConnection(class_2535 connection) {
      if (currentConnection == connection) {
         currentConnection = null;
      }
   }
}
