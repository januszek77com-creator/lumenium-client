package polar.ru.client.modules.impl.hud;

public final class InventoryModule extends HudElementModule {
   public static InventoryModule INSTANCE = new InventoryModule();
   private final String dragName = "InventoryHud";
   private final float dragX = 30.0F;
   private final float dragY = 160.0F;

   private InventoryModule() {
      super("Inventory", "Shows your inventory items (without the hotbar) on the HUD", "Inventory", false);
   }

   public String getDragName() {
      return "InventoryHud";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 160.0F;
   }
}
