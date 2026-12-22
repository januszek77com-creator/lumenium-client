package polar.ru.client.modules.impl.misc;

import polar.ru.api.utils.player.FakePlayerManager;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class FakePlayer extends Module {
   public static final FakePlayer INSTANCE = new FakePlayer();
   private final FloatSetting health = new FloatSetting("Health", 20.0F, 1.0F, 40.0F, 1.0F);
   private final BooleanSetting copyInventory = new BooleanSetting("Copy Inventory", true);

   private FakePlayer() {
      super("Fake Player", "Spawns a client-side fake player", Module.ModuleCategory.MISC);
      this.addSettings(this.health, this.copyInventory);
   }

   @Override
   public void onEnable() {
      FakePlayerManager.add("Veltragossa.pl", this.health.get(), this.copyInventory.isState());
      super.onEnable();
   }

   @Override
   public void onDisable() {
      FakePlayerManager.clear();
      super.onDisable();
   }
}
