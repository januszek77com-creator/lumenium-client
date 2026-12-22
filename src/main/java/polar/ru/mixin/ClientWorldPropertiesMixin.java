package polar.ru.mixin;

import net.minecraft.class_638.class_5271;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.WorldTweaks;

@Mixin(class_5271.class)
public class ClientWorldPropertiesMixin {
   @Shadow
   private long field_24439;

   @Inject(method = "method_217", at = @At("HEAD"), cancellable = true)
   private void polar$getTimeOfDay(CallbackInfoReturnable<Long> cir) {
      WorldTweaks tweaks = getTweaks();
      if (tweaks != null && tweaks.isTimeEnabled()) {
         cir.setReturnValue(tweaks.getForcedTime());
      }
   }

   @Inject(method = "method_165", at = @At("HEAD"), cancellable = true)
   private void polar$setTimeOfDay(long timeOfDay, CallbackInfo ci) {
      WorldTweaks tweaks = getTweaks();
      if (tweaks != null && tweaks.isTimeEnabled()) {
         this.field_24439 = tweaks.getForcedTime();
         ci.cancel();
      }
   }

   private static WorldTweaks getTweaks() {
      return ModuleClass.INSTANCE != null ? ModuleClass.worldTweaks : null;
   }
}
