package polar.ru.client.modules.impl.hud;

public final class ArmorModule extends HudElementModule {
   public static ArmorModule INSTANCE = new ArmorModule();
   private final String dragName = "ArmorHud";
   private final float dragX = 30.0F;
   private final float dragY = 120.0F;

   private ArmorModule() {
      super("Armor", "Shows your current armor items", "Armor", true);
   }

   public String getDragName() {
      return "ArmorHud";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 120.0F;
   }
}
