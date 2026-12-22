package polar.ru.client.modules.impl.hud;

public final class PotionsModule extends HudElementModule {
   public static PotionsModule INSTANCE = new PotionsModule();
   private final String dragName = "Potions";
   private final float dragX = 30.0F;
   private final float dragY = 60.0F;

   private PotionsModule() {
      super("Potions", "Shows your active potion effects", "Potions", true);
   }

   public String getDragName() {
      return "Potions";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 60.0F;
   }
}
