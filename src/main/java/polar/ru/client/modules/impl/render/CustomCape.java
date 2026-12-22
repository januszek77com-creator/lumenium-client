package polar.ru.client.modules.impl.render;

import net.minecraft.class_2960;
import polar.ru.client.modules.Module;

public final class CustomCape extends Module {
   public static final CustomCape INSTANCE = new CustomCape();
   public static final class_2960 CAPE_TEXTURE = class_2960.method_60655("lumenium", "textures/cape/l_cape.png");

   private CustomCape() {
      super("Cape", "Renders a black client cape with a white Lumenium 'L' on your back", Module.ModuleCategory.RENDER);
      this.addSettings();
   }
}
