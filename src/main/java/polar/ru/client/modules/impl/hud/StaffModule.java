package polar.ru.client.modules.impl.hud;

public final class StaffModule extends HudElementModule {
   public static StaffModule INSTANCE = new StaffModule();
   private final String dragName = "StaffList";
   private final float dragX = 60.0F;
   private final float dragY = 100.0F;

   private StaffModule() {
      super("Staff", "Shows staff members on the server", "Staff", true);
   }

   public String getDragName() {
      return "StaffList";
   }

   public float getDragX() {
      return 60.0F;
   }

   public float getDragY() {
      return 100.0F;
   }
}
