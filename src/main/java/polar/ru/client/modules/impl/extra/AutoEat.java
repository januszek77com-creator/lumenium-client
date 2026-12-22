package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1661;
import net.minecraft.class_1799;
import polar.ru.client.modules.Module;

public class AutoEat extends AutoConsume {
   public AutoEat() {
      super("Auto Eat", "Eats food at selected HP, returns to previous slot", Module.ModuleCategory.MISC, 12.0F);
   }

   @Override
   protected boolean canEat() {
      return mc.field_1724.method_7344().method_7586() < 20;
   }

   @Override
   protected boolean accept(String var1, class_1799 var2) {
      if (!var1.isEmpty()
         && !var1.contains("golden_apple")
         && !var1.contains("rotten_flesh")
         && !var1.contains("spider_eye")
         && !var1.contains("poisonous_potato")
         && !var1.contains("pufferfish")
         && !var1.contains("chorus_fruit")) {
         if (var2 != null) {
            return "EAT".equals(String.valueOf(var2.method_7976()));
         }

         class_1661 var3 = mc.field_1724.method_31548();

         for (int var4 = 0; var4 < 9; var4++) {
            class_1799 var5 = var3.method_5438(var4);
            if (var1.equals(X.key(var5))) {
               return "EAT".equals(String.valueOf(var5.method_7976()));
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
