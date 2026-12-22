package polar.ru.mixin;

import net.minecraft.class_4184;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.render.CustomRain;

@Mixin(class_761.class)
public class CustomRainWorldRendererMixin {
   @Inject(method = "method_62209", at = @At("HEAD"), cancellable = true, require = 0)
   private void customrain$replaceVanillaSplash(class_4184 camera, CallbackInfo ci) {
      CustomRain m = CustomRain.INSTANCE;
      if (m != null && m.isEnable()) {
         ci.cancel();
      }
   }
}
