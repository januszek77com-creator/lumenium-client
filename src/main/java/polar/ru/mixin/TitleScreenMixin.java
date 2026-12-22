package polar.ru.mixin;

import net.minecraft.class_310;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.ui.MainMenuScreen;

@Mixin(class_442.class)
public abstract class TitleScreenMixin {
   @Inject(method = "method_25426()V", at = @At("HEAD"), cancellable = true)
   private void onInit(CallbackInfo ci) {
      if (!MainMenuScreen.isDisabled()) {
         try {
            class_310 client = class_310.method_1551();
            if (!(client.field_1755 instanceof MainMenuScreen)) {
               client.method_1507(new MainMenuScreen());
               ci.cancel();
            }
         } catch (Throwable var3) {
            var3.printStackTrace();
         }
      }
   }
}
