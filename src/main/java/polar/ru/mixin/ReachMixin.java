package polar.ru.mixin;

import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.client.modules.impl.combat.Reach;

@Mixin(class_1657.class)
public class ReachMixin {
   @Inject(method = "method_55755", at = @At("RETURN"), cancellable = true)
   private void polar$reachEntity(CallbackInfoReturnable<Double> cir) {
      cir.setReturnValue(cir.getReturnValueD() + Reach.INSTANCE.getBonus(false));
   }

   @Inject(method = "method_55754", at = @At("RETURN"), cancellable = true)
   private void polar$reachBlock(CallbackInfoReturnable<Double> cir) {
      cir.setReturnValue(cir.getReturnValueD() + Reach.INSTANCE.getBonus(true));
   }
}
