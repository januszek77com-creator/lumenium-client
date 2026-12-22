package polar.ru.mixin;

import net.minecraft.class_10017;
import net.minecraft.class_4538;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.render.RenderFlags;
import polar.ru.client.modules.impl.render.Removals;

@Mixin(class_898.class)
public class EntityRenderDispatcherMixin {
   @Inject(method = "method_23166", at = @At("HEAD"), cancellable = true)
   private static void polar$renderShadow(
      class_4587 matrices, class_4597 vertexConsumers, class_10017 renderState, float opacity, float tickDelta, class_4538 world, float radius, CallbackInfo ci
   ) {
      if (RenderFlags.suppressEntityShadow) {
         ci.cancel();
      } else if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Shadows")) {
            ci.cancel();
         }
      }
   }
}
