package polar.ru.client.modules.impl.render;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ListSetting;

public class Removals extends Module {
   public static Removals INSTANCE = new Removals();
   private final ListSetting elements = new ListSetting(
      "Elements",
      new BooleanSetting("Fire", false),
      new BooleanSetting("Bad Effects", false),
      new BooleanSetting("Overlay In Block", false),
      new BooleanSetting("Particles", false),
      new BooleanSetting("Weather", false),
      new BooleanSetting("Clouds", false),
      new BooleanSetting("Block Entities", false),
      new BooleanSetting("Shadows", false),
      new BooleanSetting("Totem animation", false)
   );

   public Removals() {
      super("Removals", "Removes selected render elements", Module.ModuleCategory.RENDER);
      this.addSettings(this.elements);
   }

   public boolean isEnabled(String element) {
      return this.isEnable() && this.elements.is(element);
   }

   public boolean isTotemAnimationDisabled() {
      return this.isEnabled("Totem animation");
   }
}
