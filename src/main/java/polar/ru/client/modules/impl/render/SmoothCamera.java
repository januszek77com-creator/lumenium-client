package polar.ru.client.modules.impl.render;

import net.minecraft.class_243;
import net.minecraft.class_5498;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventCameraPosition;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class SmoothCamera extends Module {
   public static final SmoothCamera INSTANCE = new SmoothCamera();
   private final FloatSetting factorSetting = new FloatSetting("Factor", 0.9F, 0.0F, 0.9F, 0.01F);
   private class_243 smoothPos = class_243.field_1353;
   private class_5498 lastPerspective;

   public SmoothCamera() {
      super("Smooth Camera", "Makes your camera move smoother.", Module.ModuleCategory.RENDER);
      this.addSettings(this.factorSetting);
   }

   @Override
   public void onDisable() {
      this.smoothPos = class_243.field_1353;
      super.onDisable();
   }

   @EventLink
   public void onCameraPosition(EventCameraPosition event) {
      if (mc.field_1690 != null && this.isEnable()) {
         class_5498 perspective = mc.field_1690.method_31044();
         if (this.lastPerspective == null) {
            this.lastPerspective = perspective;
         }

         class_243 pos = event.getPos();
         if (this.lastPerspective != perspective) {
            this.smoothPos = pos;
            this.lastPerspective = perspective;
         } else {
            this.lastPerspective = perspective;
            if (perspective.method_31034()) {
               this.smoothPos = pos;
            } else {
               if (this.smoothPos.equals(class_243.field_1353)) {
                  this.smoothPos = pos;
               }

               float factor = this.factorSetting.get();
               this.smoothPos = new class_243(
                  this.smoothPos.field_1352 * factor + pos.field_1352 * (1.0F - factor),
                  this.smoothPos.field_1351 * factor + pos.field_1351 * (1.0F - factor),
                  this.smoothPos.field_1350 * factor + pos.field_1350 * (1.0F - factor)
               );
               event.setPos(this.smoothPos);
            }
         }
      }
   }
}
