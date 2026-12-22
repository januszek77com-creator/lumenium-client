package polar.ru.client.modules.impl.render;

import net.minecraft.class_1306;
import net.minecraft.class_4587;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class ViewModel extends Module {
   public static ViewModel INSTANCE = new ViewModel();
   public final FloatSetting mainHandX = new FloatSetting("Right Hand X", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting mainHandY = new FloatSetting("Right Hand Y", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting mainHandZ = new FloatSetting("Right Hand Z", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting offHandX = new FloatSetting("Left Hand X", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting offHandY = new FloatSetting("Left Hand Y", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting offHandZ = new FloatSetting("Left Hand Z", 0.0F, -2.0F, 2.0F, 0.01F);
   public final FloatSetting itemSize = new FloatSetting("Item Size", 1.0F, 0.5F, 2.5F, 0.05F);
   public final BooleanSetting onlyAura = new BooleanSetting("Only With Aura", false);

   public ViewModel() {
      super("ViewModel", "First person hand offsets and item size", Module.ModuleCategory.RENDER);
      this.addSettings(this.mainHandX, this.mainHandY, this.mainHandZ, this.offHandX, this.offHandY, this.offHandZ, this.itemSize, this.onlyAura);
   }

   public void applyHandPosition(class_4587 matrices, class_1306 arm) {
      if (arm == class_1306.field_6183) {
         matrices.method_46416(this.mainHandX.get(), this.mainHandY.get(), this.mainHandZ.get());
      } else {
         matrices.method_46416(this.offHandX.get(), this.offHandY.get(), this.offHandZ.get());
      }

      this.applyItemScale(matrices);
   }

   public void applyItemScale(class_4587 matrices) {
      float size = this.itemSize.get();
      if (size != 1.0F && size > 0.0F) {
         matrices.method_22905(size, size, size);
      }
   }
}
