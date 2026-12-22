package polar.ru.client.modules.impl.hud;

import polar.ru.client.modules.settings.implement.FloatSetting;

public final class SwettieFoxModule extends HudElementModule {
   public static SwettieFoxModule INSTANCE = new SwettieFoxModule();
   public final FloatSetting imageSize = new FloatSetting("Image Size", 60.0F, 16.0F, 200.0F, 2.0F);
   private final String dragName = "Swettie Fox";
   private final float dragX = 30.0F;
   private final float dragY = 150.0F;

   private SwettieFoxModule() {
      super("Swettie Fox", "Shows the Swettie Fox image on your HUD", "Swettie Fox", false);
      this.imageSize.visible(this::isEnable);
      this.addSettings(this.imageSize);
   }

   public String getDragName() {
      return "Swettie Fox";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 150.0F;
   }

   public float getImageSize() {
      return this.imageSize.get();
   }
}
