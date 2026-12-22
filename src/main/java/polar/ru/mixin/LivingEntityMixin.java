package polar.ru.mixin;

import net.minecraft.class_1309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.SwingAnimations;

@Mixin(class_1309.class)
public abstract class LivingEntityMixin {
   @Inject(method = "method_6028", at = @At("HEAD"), cancellable = true)
   private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      if ((Object)(Object)this == class_310.method_1551().field_1724 && ModuleClass.INSTANCE != null) {
         SwingAnimations tweaks = ModuleClass.swingAnimations;
         if (tweaks != null && tweaks.isEnable() && tweaks.hmiEnable.isState()) {
            cir.setReturnValue(Math.max(1, Math.round(6.0F / tweaks.hmiSwingSpeed.get())));
         } else if (tweaks != null && tweaks.isEnable() && tweaks.smoothEnabled.isState()) {
            cir.setReturnValue((int)tweaks.slowAnimationSpeed.get());
         }
      }
   }
}
