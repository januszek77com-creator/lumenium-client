package polar.ru.client.modules.impl.hud;

public final class WatermarkModule extends HudElementModule {
   public static WatermarkModule INSTANCE = new WatermarkModule();
   private final String dragName = "WaterMark";
   private final float dragX = 10.0F;
   private final float dragY = 10.0F;

   private WatermarkModule() {
      super("Watermark", "Shows the client watermark with your name, FPS and ping", "Watermark", true);
   }

   public String getDragName() {
      return "WaterMark";
   }

   public float getDragX() {
      return 10.0F;
   }

   public float getDragY() {
      return 10.0F;
   }
}
