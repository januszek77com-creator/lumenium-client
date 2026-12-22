package polar.ru.mixin;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.utils.notification.NotificationManager;
import polar.ru.api.utils.render.fonts.ttf.Fonts;

@Mixin(class_310.class)
public class FontInitMixin {
   @Inject(method = "method_53465", at = @At("TAIL"))
   private void onFinishedLoading(CallbackInfo ci) {
      try {
         Fonts.init();
      } catch (Throwable var4) {
         var4.printStackTrace();
      }

      try {
         polar.ru.api.utils.render.fonts.msdf.Fonts.init();
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      NotificationManager.onClientReady();
   }
}
