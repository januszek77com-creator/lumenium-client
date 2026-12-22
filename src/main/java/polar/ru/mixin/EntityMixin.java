package polar.ru.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.QClient;
import polar.ru.api.events.implement.EventOnMovePost;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.combat.Hitbox;
import polar.ru.client.modules.impl.player.NoPush;
import polar.ru.client.modules.impl.render.GlowEsp;
import polar.ru.client.modules.impl.render.SeeInvisibles;
import polar.ru.client.modules.impl.render.ShaderEsp;

@Mixin(class_1297.class)
public abstract class EntityMixin implements QClient {
   @ModifyExpressionValue(method = "method_5784", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1297;method_65038()Z"))
   private boolean fixFallDistanceCalculation(boolean original) {
      return (Object)(Object)this == mc.field_1724 ? false : original;
   }

   @Inject(method = "method_5697", at = @At("HEAD"), cancellable = true)
   public void pushAwayFrom(CallbackInfo ci) {
      if ((Object)(Object)this == mc.field_1724 && ModuleClass.INSTANCE != null) {
         NoPush noPush = ModuleClass.noPush;
         if (noPush != null && noPush.isEnable() && noPush.getCollisionList().is("Players")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_5675", at = @At("RETURN"), cancellable = true)
   public void isPushedByFluids(CallbackInfoReturnable<Boolean> ci) {
      if ((Object)(Object)this == mc.field_1724 && ModuleClass.INSTANCE != null) {
         NoPush noPush = ModuleClass.noPush;
         if (noPush != null && noPush.isEnable() && noPush.getCollisionList().is("Water")) {
            ci.setReturnValue(false);
         }
      }
   }

   @Inject(method = "method_5724", at = @At("TAIL"), require = 0)
   private void onVelocity(float speed, class_243 movementInput, CallbackInfo ci) {
      class_1297 me = (class_1297)(Object)this;
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && me.method_5628() == client.field_1724.method_5628()) {
         new EventOnMovePost(speed, movementInput).call();
      }
   }

   @Inject(method = "method_22861", at = @At("HEAD"), cancellable = true)
   private void polar$getTeamColorValue(CallbackInfoReturnable<Integer> cir) {
      if (ModuleClass.INSTANCE != null) {
         GlowEsp glowEsp = ModuleClass.glowEsp;
         if (glowEsp != null && glowEsp.isEnable() && glowEsp.shouldGlow((class_1297)(Object)this)) {
            cir.setReturnValue(glowEsp.getGlowColor() & 16777215);
            return;
         }

         ShaderEsp shaderEsp = ModuleClass.shaderEsp;
         if (shaderEsp != null && shaderEsp.shouldOutline((class_1297)(Object)this)) {
            cir.setReturnValue(shaderEsp.getOutlineColor());
         }
      }
   }

   @Inject(method = "method_5851", at = @At("HEAD"), cancellable = true)
   private void polar$glowEsp(CallbackInfoReturnable<Boolean> cir) {
      if (ModuleClass.INSTANCE != null) {
         GlowEsp glowEsp = ModuleClass.glowEsp;
         if (glowEsp != null && glowEsp.isEnable() && glowEsp.shouldGlow((class_1297)(Object)this)) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(method = "method_5756", at = @At("HEAD"), cancellable = true)
   private void polar$allowSeeInvisibles(class_1657 player, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof class_1657 target && ModuleClass.INSTANCE != null) {
         SeeInvisibles seeInvisibles = ModuleClass.seeInvisibles;
         if (seeInvisibles != null && seeInvisibles.shouldRenderInvisible(target)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Inject(method = "method_5871", at = @At("RETURN"), cancellable = true)
   private void polar$hitboxMargin(CallbackInfoReturnable<Float> cir) {
      if ((Object)this != mc.field_1724 && ModuleClass.INSTANCE != null) {
         Hitbox hitbox = ModuleClass.hitbox;
         if (hitbox != null && hitbox.isEnable()) {
            class_1297 self = (class_1297)(Object)this;
            if (self.method_5805()) {
               float extra = hitbox.getExtraMargin(self);
               if (extra > 0.0F) {
                  cir.setReturnValue(cir.getReturnValueF() + extra);
               }
            }
         }
      }
   }
}
