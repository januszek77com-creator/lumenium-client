package polar.ru.client.modules.impl.hud;

import polar.ru.client.modules.settings.implement.FloatSetting;

public final class TungTungSahurModule extends HudElementModule {
   public static TungTungSahurModule INSTANCE = new TungTungSahurModule();
   public final FloatSetting imageSize = new FloatSetting("Image Size", 60.0F, 16.0F, 200.0F, 2.0F);
   private final String dragName = "Tung Tung Sahur";
   private final float dragX = 120.0F;
   private final float dragY = 150.0F;

   private TungTungSahurModule() {
      super("Tung Tung Sahur", "Shows the dancing Tung Tung Sahur GIF on your HUD", "Tung Tung Sahur", false);
      this.imageSize.visible(this::isEnable);
      this.addSettings(this.imageSize);
   }

   public String getDragName() {
      return "Tung Tung Sahur";
   }

   public float getDragX() {
      return 120.0F;
   }

   public float getDragY() {
      return 150.0F;
   }

   public float getImageSize() {
      return this.imageSize.get();
   }
}
