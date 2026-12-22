package polar.ru.client.modules.impl.render;

import polar.ru.client.modules.impl.combat.Aura;

public final class SpinFix {
   private SpinFix() {
   }

   public static boolean auraBusy() {
      try {
         Aura var0 = Aura.INSTANCE;
         return var0 != null && var0.isEnable() && var0.getTarget() != null;
      } catch (Throwable var1) {
         return false;
      }
   }
}
