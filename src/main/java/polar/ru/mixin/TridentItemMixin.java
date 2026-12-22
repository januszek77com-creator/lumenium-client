package polar.ru.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_1835;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import polar.ru.client.modules.impl.movement.TridentBoost;

@Mixin(class_1835.class)
public class TridentItemMixin {
   @ModifyExpressionValue(method = {"method_7836", "method_7840"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1657;method_5721()Z"), expect = 0)
   private boolean lumenium$tridentBoostWaterBypass(boolean original) {
      return TridentBoost.INSTANCE != null && TridentBoost.INSTANCE.shouldBypassWater() || original;
   }
}
