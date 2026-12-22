package polar.ru.mixin;

import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.render.CursorTrails;

@Mixin(class_437.class)
public abstract class ScreenCursorTrailMixin {
   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), cancellable = false)
   private void polar$cursorTrailRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      try {
         class_310 client = class_310.method_1551();
         if (!(client.field_1755 instanceof class_465)) {
            CursorTrails.renderScreenParticles(context);
         }
      } catch (Throwable var7) {
      }
   }
}
