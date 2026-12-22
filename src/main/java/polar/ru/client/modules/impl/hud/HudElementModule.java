package polar.ru.client.modules.impl.hud;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.render.Interface;

public abstract class HudElementModule extends Module {
   private final String hudElementKey;
   private final boolean defaultOn;

   protected HudElementModule(String name, String description, String hudElementKey, boolean defaultOn) {
      super(name, description, Module.ModuleCategory.HUD);
      this.hudElementKey = hudElementKey;
      this.defaultOn = defaultOn;
   }

   public String getHudElementKey() {
      return this.hudElementKey;
   }

   public boolean isDefaultOn() {
      return this.defaultOn;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      Interface.INSTANCE.setHudElement(this.hudElementKey, true);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      Interface.INSTANCE.setHudElement(this.hudElementKey, false);
   }
}
