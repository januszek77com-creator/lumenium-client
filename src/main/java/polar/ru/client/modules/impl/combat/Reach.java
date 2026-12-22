package polar.ru.client.modules.impl.combat;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class Reach extends Module {
   public static Reach INSTANCE = new Reach();
   private final FloatSetting distance = new FloatSetting("Distance", 3.0F, 0.0F, 6.0F, 0.5F);
   private final BooleanSetting entities = new BooleanSetting("Entities", true);
   private final BooleanSetting blocks = new BooleanSetting("Blocks", true);

   public Reach() {
      super("Reach", "Extends your interaction range", Module.ModuleCategory.COMBAT);
      this.addSettings(this.distance, this.entities, this.blocks);
   }

   public double getBonus(boolean blockRange) {
      if (!this.isEnable()) {
         return 0.0;
      } else if (blockRange && !this.blocks.isState()) {
         return 0.0;
      } else {
         return !blockRange && !this.entities.isState() ? 0.0 : this.distance.get();
      }
   }
}
