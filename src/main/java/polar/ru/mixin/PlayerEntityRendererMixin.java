package polar.ru.mixin;

import net.minecraft.class_1007;
import net.minecraft.class_3883;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.render.SatelliteFeatureRenderer;

@Mixin(class_1007.class)
public abstract class PlayerEntityRendererMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void polar$addShoulderPetFeature(class_5618 context, boolean slim, CallbackInfo ci) {
      class_3883 rendererContext = (class_3883)(Object)this;
      ((LivingEntityRendererAccessor)this).polar$addFeature(new SatelliteFeatureRenderer(rendererContext, context));
   }
}
