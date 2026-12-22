package polar.ru.client.modules.impl.hud;

public final class ArrayListModule extends HudElementModule {
   public static ArrayListModule INSTANCE = new ArrayListModule();
   private final String dragName = "ArrayList";
   private final float dragX = 220.0F;
   private final float dragY = 6.0F;

   private ArrayListModule() {
      super("Array List", "Shows the list of enabled modules", "Array List", true);
   }

   public String getDragName() {
      return "ArrayList";
   }

   public float getDragX() {
      return 220.0F;
   }

   public float getDragY() {
      return 6.0F;
   }
}
