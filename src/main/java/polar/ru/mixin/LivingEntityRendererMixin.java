package polar.ru.mixin;

import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_583;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.impl.misc.Emotions;
import polar.ru.client.modules.impl.render.Chams;
import polar.ru.client.modules.impl.render.SeeInvisibles;
import polar.ru.client.modules.impl.render.SeeInvisiblesRenderState;
import polar.ru.client.modules.impl.render.VisualSpinBot;

@Mixin(class_922.class)
public abstract class LivingEntityRendererMixin<T extends class_1309, S extends class_10042, M extends class_583<? super S>> implements QClient {
   @Inject(method = "method_62355(Lnet/minecraft/class_1309;Lnet/minecraft/class_10042;F)V", at = @At("TAIL"))
   private void polar$updateSeeInvisiblesState(T var1, S var2, float var3, CallbackInfo var4) {
      boolean var5 = this.polar$shouldRenderInvisible((T)var1);
      ((SeeInvisiblesRenderState)var2).polar$setSeeInvisiblesTarget(var5);
      if (var5) {
         var2.field_53333 = true;
         var2.field_53461 = false;
      }
   }

   @ModifyConstant(
      method = "method_4054(Lnet/minecraft/class_10042;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V",
      constant = @Constant(intValue = 654311423)
   )
   private int polar$changeInvisibleAlpha(int var1, S var2, class_4587 var3, class_4597 var4, int var5) {
      return ((SeeInvisiblesRenderState)var2).polar$isSeeInvisiblesTarget() ? SeeInvisibles.INVISIBLE_COLOR : var1;
   }

   @Inject(method = "method_24302(Lnet/minecraft/class_10042;ZZZ)Lnet/minecraft/class_1921;", at = @At("HEAD"), cancellable = true)
   private void polar$hideOriginalModel(S var1, boolean var2, boolean var3, boolean var4, CallbackInfoReturnable<class_1921> var5) {
      Chams var6 = ModuleClass.INSTANCE != null ? ModuleClass.chams : null;
      if (var6 != null && var6.isEnable()) {
         class_1657 var7 = this.polar$resolvePlayer((S)var1);
         if (var7 != null && var6.shouldHideBaseModel(var7)) {
            var5.setReturnValue(null);
         }
      }
   }

   @Unique
   private boolean polar$shouldRenderInvisible(T var1) {
      if (var1 instanceof class_1657 var2 && ModuleClass.INSTANCE != null) {
         SeeInvisibles var3 = ModuleClass.seeInvisibles;
         return var3 != null && var3.shouldRenderInvisible(var2);
      } else {
         return false;
      }
   }

   @Unique
   private class_1657 polar$resolvePlayer(S var1) {
      if (var1 instanceof class_10055 var2 && mc.field_1687 != null) {
         return mc.field_1687.method_8469(var2.field_53528) instanceof class_1657 var3 ? var3 : null;
      } else {
         return null;
      }
   }

   @Inject(method = "method_62355(Lnet/minecraft/class_1309;Lnet/minecraft/class_10042;F)V", at = @At("TAIL"))
   private void polar$applyVisualSpin(T var1, S var2, float var3, CallbackInfo var4) {
      if (var1 == mc.field_1724 && VisualSpinBot.isSpinning()) {
         float var5 = VisualSpinBot.getSpinAngle();
         var2.field_53446 = var5;
         if (VisualSpinBot.shouldSpinHead()) {
            var2.field_53447 = var5;
         }
      }

      if (var1 == mc.field_1724 && VisualSpinBot.isPitchSpinning()) {
         var2.field_53448 = VisualSpinBot.getSpinPitch();
      }
   }

   @Inject(method = "method_62355(Lnet/minecraft/class_1309;Lnet/minecraft/class_10042;F)V", at = @At("TAIL"))
   private void polar$applyEmoteSpin(T var1, S var2, float var3, CallbackInfo var4) {
      if (var1 == mc.field_1724 && Emotions.hasActiveEmote() && Emotions.getActiveEmote() == Emotions.Emote.SPIN) {
         float var5 = Emotions.getSpinBodyAngle();
         var2.field_53446 = var5;
         var2.field_53447 = var5;
      }
   }

   @Inject(method = "method_4055(Lnet/minecraft/class_1309;D)Z", at = @At("HEAD"), cancellable = true)
   private void polar$hideGhostNametag(T var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      if (var1 != null && GhostRenderUtils.isGhostEntity(var1)) {
         var4.setReturnValue(Boolean.FALSE);
      }
   }
}
