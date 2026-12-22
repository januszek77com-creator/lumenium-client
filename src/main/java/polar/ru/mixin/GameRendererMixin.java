package polar.ru.mixin;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.hands.ShaderHandsRenderer;
import polar.ru.client.modules.impl.render.AspectRatio;
import polar.ru.client.modules.impl.render.Removals;

@Mixin(class_757.class)
public class GameRendererMixin {
   @Inject(method = "method_3189", at = @At("HEAD"), cancellable = true)
   private void polar$hideTotemAnimation(class_1799 var1, CallbackInfo var2) {
      if (ModuleClass.INSTANCE != null && var1 != null && var1.method_31574(class_1802.field_8288)) {
         Removals var3 = ModuleClass.removals;
         if (var3 != null && var3.isTotemAnimationDisabled()) {
            var2.cancel();
         }
      }
   }

   @Inject(
      method = "method_3192",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_329;method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V")
   )
   private void polar$captureBlurBeforeHud(class_9779 var1, boolean var2, CallbackInfo var3) {
      try {
         RenderUtils.beginLiquidBlurFrame();
      } catch (Throwable var5) {
      }
   }

   @Inject(method = "method_22973", at = @At("RETURN"))
   private void polar$aspectRatio(float var1, CallbackInfoReturnable<Matrix4f> var2) {
      float var3 = AspectRatio.getTargetRatio();
      if (var3 > 0.0F) {
         class_310 var4 = class_310.method_1551();
         if (var4 != null && var4.method_22683() != null) {
            float var5 = (float)var4.method_22683().method_4489() / var4.method_22683().method_4506();
            if (var5 > 0.001F && Math.abs(var5 - var3) > 0.001F) {
               Matrix4f var6 = (Matrix4f)var2.getReturnValue();
               if (var5 > var3) {
                  var6.scale(var3 / var5, 1.0F, 1.0F);
               } else {
                  var6.scale(1.0F, var5 / var3, 1.0F);
               }
            }
         }
      }
   }

   @Inject(method = "method_3188", at = @At("TAIL"))
   private void polar$endDanglingHandsCapture(class_9779 var1, CallbackInfo var2) {
      try {
         ShaderHandsRenderer.getInstance().endCaptureIfDangling();
      } catch (Throwable var4) {
      }
   }
}
