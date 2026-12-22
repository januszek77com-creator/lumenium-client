package polar.ru.client.modules.impl.hud;

public final class InformationModule extends HudElementModule {
   public static InformationModule INSTANCE = new InformationModule();
   private final String dragName = "Information";
   private final float dragX = 50.0F;
   private final float dragY = 100.0F;

   private InformationModule() {
      super("Information", "Shows your session information", "Information", true);
   }

   public String getDragName() {
      return "Information";
   }

   public float getDragX() {
      return 50.0F;
   }

   public float getDragY() {
      return 100.0F;
   }
}
