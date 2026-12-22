package polar.ru.client.modules.impl.hud;

public final class NotificationsModule extends HudElementModule {
   public static NotificationsModule INSTANCE = new NotificationsModule();
   private final String dragName = "Notifications";
   private final float dragX = 0.0F;
   private final float dragY = 0.0F;

   private NotificationsModule() {
      super("Notifications", "Shows client notifications", "Notifications", true);
   }

   public String getDragName() {
      return "Notifications";
   }

   public float getDragX() {
      return 0.0F;
   }

   public float getDragY() {
      return 0.0F;
   }
}
