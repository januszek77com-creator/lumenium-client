package polar.ru.client.modules.impl.hud;

public final class ServerBindsModule extends HudElementModule {
   public static ServerBindsModule INSTANCE = new ServerBindsModule();
   private final String dragName = "HelperBinds";
   private final float dragX = 90.0F;
   private final float dragY = 30.0F;

   private ServerBindsModule() {
      super("Server Binds", "Shows server side binds helper", "Server Binds", true);
   }

   public String getDragName() {
      return "HelperBinds";
   }

   public float getDragX() {
      return 90.0F;
   }

   public float getDragY() {
      return 30.0F;
   }
}
