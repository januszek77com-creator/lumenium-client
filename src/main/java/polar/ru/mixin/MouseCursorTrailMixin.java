package polar.ru.mixin;

import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.render.CursorTrails;

@Mixin(class_312.class)
public abstract class MouseCursorTrailMixin {
   @Shadow
   @Final
   private class_310 field_1779;

   @Inject(method = "method_1600", at = @At("HEAD"), cancellable = false)
   private void polar$cursorTrailMove(long window, double x, double y, CallbackInfo ci) {
      try {
         if (this.field_1779.field_1755 != null) {
            CursorTrails.onCursorMove(x, y);
         }
      } catch (Throwable var9) {
      }
   }
}
