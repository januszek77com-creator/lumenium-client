package polar.ru.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_4184;
import net.minecraft.class_6854;
import net.minecraft.class_758;
import net.minecraft.class_9958;
import net.minecraft.class_758.class_4596;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.world.FogHelper;
import polar.ru.client.modules.impl.render.Removals;

@Mixin(class_758.class)
public class BackgroundRendererMixin {
   @Inject(method = "method_42588(Lnet/minecraft/class_1297;F)Lnet/minecraft/class_758$class_7286;", at = @At("HEAD"), cancellable = true)
   private static void polar$getFogModifier(class_1297 var0, float var1, CallbackInfoReturnable<Object> var2) {
      if (ModuleClass.INSTANCE != null) {
         Removals var3 = ModuleClass.removals;
         if (var3 != null && var3.isEnabled("Bad Effects")) {
            var2.setReturnValue(null);
         }
      }
   }

   @Inject(method = "method_3211", at = @At("HEAD"))
   private static void polar$tintFogColor(
      class_4184 camera, class_4596 fogType, Vector4f color, float viewDistance, boolean thickFog, float tickProgress, CallbackInfoReturnable<class_9958> cir
   ) {
      try {
         if (color == null || !FogHelper.isActive() || !FogHelper.canApply(camera)) {
            return;
         }

         int themeColor = FogHelper.getColor();
         color.set(ColorUtils.redf(themeColor), ColorUtils.greenf(themeColor), ColorUtils.bluef(themeColor), color.w);
      } catch (Throwable var8) {
      }
   }

   @Inject(method = "method_3211", at = @At("RETURN"), cancellable = true)
   private static void polar$applyFog(
      class_4184 camera, class_4596 fogType, Vector4f color, float viewDistance, boolean thickFog, float tickProgress, CallbackInfoReturnable<class_9958> cir
   ) {
      try {
         class_9958 vanilla = (class_9958)cir.getReturnValue();
         if (vanilla == null || !FogHelper.isActive() || !FogHelper.canApply(camera)) {
            return;
         }

         int themeColor = FogHelper.getColor();
         float r = ColorUtils.redf(themeColor);
         float g = ColorUtils.greenf(themeColor);
         float b = ColorUtils.bluef(themeColor);
         if (fogType.name().contains("SKY")) {
            cir.setReturnValue(new class_9958(vanilla.comp_3009(), vanilla.comp_3010(), vanilla.comp_3011(), r, g, b, 1.0F));
            return;
         }

         float end = FogHelper.getEnd(viewDistance);
         float start = FogHelper.getStart(end);
         cir.setReturnValue(new class_9958(start, end, class_6854.field_36350, r, g, b, 1.0F));
      } catch (Throwable var14) {
      }
   }
}
