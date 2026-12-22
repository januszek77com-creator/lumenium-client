package polar.ru.mixin;

import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1657;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.Chams;

@Mixin(class_989.class)
public class HeldItemFeatureRendererMixin implements QClient {
   @Inject(method = "method_4199(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_10017;FF)V", at = @At("HEAD"), cancellable = true)
   private void polar$hideHeldItems(
      class_4587 matrices, class_4597 vertexConsumers, int light, class_10017 state, float limbAngle, float limbDistance, CallbackInfo ci
   ) {
      if (state instanceof class_10055 playerState && ModuleClass.INSTANCE != null && mc.field_1687 != null) {
         Chams chams = ModuleClass.chams;
         if (chams != null
            && chams.isEnable()
            && mc.field_1687.method_8469(playerState.field_53528) instanceof class_1657 player
            && chams.shouldHideItemsAndCape(player)) {
            ci.cancel();
         }
      }
   }
}
