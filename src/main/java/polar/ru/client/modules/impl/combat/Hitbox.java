package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class Hitbox extends Module {
   public static final Hitbox INSTANCE = new Hitbox();
   private final FloatSetting expand = new FloatSetting("Expand", 0.25F, 0.05F, 1.0F, 0.05F);
   private final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);

   private Hitbox() {
      super(
         "Hitbox",
         "Expands the hitbox of players when your crosshair raycasts them, so you can hit near misses - big values may be rejected by the server",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.expand, this.playersOnly);
   }

   public float getExtraMargin(class_1297 entity) {
      return this.playersOnly.isState() && !(entity instanceof class_1657) ? 0.0F : this.expand.get();
   }
}
