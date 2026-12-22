package polar.ru.client.modules.impl.hud;

public final class CustomHotbarModule extends HudElementModule {
   public static CustomHotbarModule INSTANCE = new CustomHotbarModule();
   private final String dragName = "Custom Hotbar";
   private final float dragX = 216.0F;
   private final float dragY = 280.0F;

   private CustomHotbarModule() {
      super("Custom Hotbar", "Replaces the vanilla hotbar with a custom glass hotbar with health, food and air rows", "Custom Hotbar", false);
   }

   public static boolean isSuppressingVanilla() {
      return INSTANCE != null && INSTANCE.isEnable();
   }

   public String getDragName() {
      return "Custom Hotbar";
   }

   public float getDragX() {
      return 216.0F;
   }

   public float getDragY() {
      return 280.0F;
   }
}
