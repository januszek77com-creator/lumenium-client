package polar.ru.mixin;

import net.minecraft.class_1058;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.Removals;

@Mixin(class_4603.class)
public class InGameOverlayRendererMixin {
   @Inject(method = "method_23070", at = @At("HEAD"), cancellable = true)
   private static void polar$renderFireOverlay(class_4587 matrices, class_4597 vertexConsumers, CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Fire")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_23068", at = @At("HEAD"), cancellable = true)
   private static void polar$renderInWallOverlay(class_1058 sprite, class_4587 matrices, class_4597 vertexConsumers, CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Overlay In Block")) {
            ci.cancel();
         }
      }
   }
}
