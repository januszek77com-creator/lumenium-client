package polar.ru.mixin;

import net.minecraft.class_1937;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.client.modules.impl.render.CustomRain;

@Mixin(class_1937.class)
public class CustomRainWorldMixin {
   @Inject(method = "method_8430", at = @At("HEAD"), cancellable = true, require = 0)
   private void customrain$forceRain(float delta, CallbackInfoReturnable<Float> cir) {
      class_1937 self = (class_1937)(Object)this;
      CustomRain m = CustomRain.INSTANCE;
      if (self.field_9236 && m != null && m.isEnable() && m.isForceRain()) {
         cir.setReturnValue(1.0F);
      }
   }
}
