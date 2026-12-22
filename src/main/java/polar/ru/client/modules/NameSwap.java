package polar.ru.client.modules;

import java.util.Map;

public final class NameSwap {
   private static final Map<String, String> SWAP = Map.of("Backtrack", "BackTrack", "ServDelayer", "ServDelayer");

   private NameSwap() {
   }

   public static String of(String var0) {
      String var1 = var0 == null ? null : SWAP.get(var0);
      return var1 == null ? var0 : var1;
   }
}
