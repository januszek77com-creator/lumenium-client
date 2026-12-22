package polar.ru.client.modules.impl.misc;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class ClientSounds extends Module {
   public static ClientSounds INSTANCE = new ClientSounds();
   public final ModeSetting stateSounds = new ModeSetting("Mode", "No", "First", "Second", "Third", "Fourth", "Fifth", "Sixth");
   public final FloatSetting volume = new FloatSetting("Volume", 50.0F, 1.0F, 100.0F, 0.5F);

   public ClientSounds() {
      super("ClientSounds", "Adds client sounds", Module.ModuleCategory.MISC);
      this.addSettings(this.stateSounds, this.volume);
   }
}
