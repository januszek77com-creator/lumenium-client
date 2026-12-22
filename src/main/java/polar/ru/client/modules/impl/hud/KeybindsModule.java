package polar.ru.client.modules.impl.hud;

import polar.ru.client.modules.settings.implement.BooleanSetting;

public final class KeybindsModule extends HudElementModule {
   public static KeybindsModule INSTANCE = new KeybindsModule();
   private final String dragName = "KeyBinds";
   private final float dragX = 30.0F;
   private final float dragY = 30.0F;
   private final BooleanSetting showNotActiveBinds = new BooleanSetting("Show Not Active Binds", false);

   private KeybindsModule() {
      super("Keybinds", "Shows bound module keybinds", "Keybinds", true);
      this.addSettings(this.showNotActiveBinds);
   }

   public boolean isShowNotActiveBinds() {
      return this.showNotActiveBinds.isState();
   }

   public String getDragName() {
      return "KeyBinds";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 30.0F;
   }
}
