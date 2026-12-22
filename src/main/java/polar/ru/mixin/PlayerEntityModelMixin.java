package polar.ru.mixin;

import net.minecraft.class_10055;
import net.minecraft.class_591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.QClient;
import polar.ru.client.modules.impl.misc.Emotions;

@Mixin(class_591.class)
public abstract class PlayerEntityModelMixin implements QClient {
   @Inject(method = "method_62110(Lnet/minecraft/class_10055;)V", at = @At("TAIL"))
   private void polar$applyEmoteAngles(class_10055 state, CallbackInfo ci) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1687.method_8469(state.field_53528) == mc.field_1724) {
         Emotions.applyEmoteAngles((class_591)(Object)this);
      }
   }
}
