package polar.ru.mixin;

import net.minecraft.class_276;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.utils.render.hands.ShaderHandsRenderer;

@Mixin(class_276.class)
public abstract class FramebufferMixin {
   @Inject(method = "method_1235", at = @At("HEAD"), cancellable = true)
   private void polar$redirectHandsMainTarget(boolean setViewport, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if ((Object)this == client.method_1522() && ShaderHandsRenderer.getInstance().redirectMainWrite(setViewport)) {
         ci.cancel();
      }
   }
}
