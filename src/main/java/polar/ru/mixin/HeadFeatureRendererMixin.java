package polar.ru.mixin;

import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_3882;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_583;
import net.minecraft.class_976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.render.Chams;
import polar.ru.client.modules.impl.render.ChinaHat;
import polar.ru.client.modules.impl.render.Crown;

@Mixin(class_976.class)
public abstract class HeadFeatureRendererMixin<S extends class_10042, M extends class_583<S> & class_3882> extends class_3887<S, M> {
   public HeadFeatureRendererMixin(class_3883<S, M> arg) {
      super(arg);
   }

   @Inject(method = "method_17159(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_10042;FF)V", at = @At("HEAD"), cancellable = true)
   private void onRenderHead(class_4587 arg, class_4597 arg2, int i, S arg3, float f, float g, CallbackInfo callbackInfo) {
      if (Chams.INSTANCE != null && Chams.INSTANCE.isEnable()
         || ChinaHat.INSTANCE != null && ChinaHat.INSTANCE.isEnable()
         || Crown.INSTANCE != null && Crown.INSTANCE.isEnable()) {
         if (arg3 instanceof class_10055 var8) {
            class_310 var9 = class_310.method_1551();
            if (var9 != null && var9.field_1687 != null && var9.field_1687.method_8469(var8.field_53528) instanceof class_1657 var10) {
               if (Chams.INSTANCE != null && Chams.INSTANCE.shouldHideItemsAndCape(var10)) {
                  callbackInfo.cancel();
               } else {
                  if (ChinaHat.INSTANCE != null) {
                     ChinaHat.INSTANCE.renderChinaHat(arg, arg2, var10, (class_3882)(Object)this.method_17165());
                  }

                  if (Crown.INSTANCE != null) {
                     Crown.INSTANCE.renderCrown(arg, arg2, var10, (class_3882)(Object)this.method_17165());
                  }
               }
            }
         }
      }
   }
}
