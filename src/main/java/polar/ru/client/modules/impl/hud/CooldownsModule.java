package polar.ru.client.modules.impl.hud;

public final class CooldownsModule extends HudElementModule {
   public static CooldownsModule INSTANCE = new CooldownsModule();
   private final String dragName = "Cooldowns";
   private final float dragX = 30.0F;
   private final float dragY = 90.0F;

   private CooldownsModule() {
      super("Cooldowns", "Shows your item cooldowns", "Cooldowns", true);
   }

   public String getDragName() {
      return "Cooldowns";
   }

   public float getDragX() {
      return 30.0F;
   }

   public float getDragY() {
      return 90.0F;
   }
}
