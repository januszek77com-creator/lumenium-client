package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1799;
import polar.ru.client.modules.Module;

public class AutoGapple extends AutoConsume {
   public AutoGapple() {
      super("Auto Gapple", "Eats golden / enchanted golden apple at selected HP", Module.ModuleCategory.COMBAT, 8.0F);
   }

   @Override
   protected boolean accept(String var1, class_1799 var2) {
      return var1.endsWith("golden_apple");
   }
}
