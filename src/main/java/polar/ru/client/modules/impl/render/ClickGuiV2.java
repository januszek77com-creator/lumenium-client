package polar.ru.client.modules.impl.render;

import polar.ru.client.modules.Module;

public class ClickGuiV2 extends Module {
   public static final ClickGuiV2 INSTANCE = new ClickGuiV2();

   public ClickGuiV2() {
      super("ClickGuiV2", "Switches the ClickGUI to the new V2 interface", Module.ModuleCategory.RENDER);
   }

   public static boolean isActive() {
      ClickGuiV2 var0 = INSTANCE;
      return var0 != null && var0.isEnable();
   }
}
