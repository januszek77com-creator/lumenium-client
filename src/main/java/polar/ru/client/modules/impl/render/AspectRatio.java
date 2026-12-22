package polar.ru.client.modules.impl.render;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AspectRatio extends Module {
   public static AspectRatio INSTANCE = new AspectRatio();
   private static final String MODE_16_9 = "16:9";
   private static final String MODE_4_3 = "4:3";
   private static final String MODE_21_9 = "21:9";
   private static final String MODE_1_1 = "1:1";
   private static final String MODE_CUSTOM = "Custom";
   private final ModeSetting mode = new ModeSetting("Mode", "16:9", "16:9", "4:3", "21:9", "1:1", "Custom");
   private final FloatSetting customRatio = new FloatSetting("Custom Ratio", 1.78F, 0.5F, 3.0F, 0.01F);

   public AspectRatio() {
      super("Aspect Ratio", "Changes the screen aspect ratio", Module.ModuleCategory.RENDER);
      this.customRatio.visible(() -> this.mode.is("Custom"));
      this.addSettings(this.mode, this.customRatio);
   }

   public static float getTargetRatio() {
      AspectRatio m = INSTANCE;
      if (m != null && m.isEnable()) {
         String var0 = m.mode.getCurrent();
         switch (var0) {
            case "4:3":
               return 1.3333334F;
            case "21:9":
               return 2.3333333F;
            case "1:1":
               return 1.0F;
            case "Custom":
               return Math.max(0.5F, m.customRatio.get());
            default:
               return 1.7777778F;
         }
      } else {
         return 0.0F;
      }
   }
}
