package polar.ru.mixin;

import net.minecraft.class_10055;
import net.minecraft.class_10192;
import net.minecraft.class_10201;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5321;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_9334;
import net.minecraft.class_972;
import net.minecraft.class_10186.class_10190;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.Chams;
import polar.ru.client.modules.impl.render.CustomCape;

@Mixin(class_972.class)
public abstract class CapeFeatureRendererMixin extends class_3887<class_10055, class_591> implements QClient {
   @Shadow
   private class_572<class_10055> field_53206;
   @Shadow
   private class_10201 field_54177;
   private static boolean polar$capeRenderFailed = false;

   public CapeFeatureRendererMixin(class_3883<class_10055, class_591> context) {
      super(context);
   }

   private boolean polar$hasCustomChestModel(class_10055 state, class_10190 layerType) {
      class_1799 stack = state.field_53418;
      class_10192 equippableComponent = (class_10192)stack.method_57824(class_9334.field_54196);
      return equippableComponent != null && !equippableComponent.comp_3176().isEmpty()
         ? !this.field_54177.method_64087((class_5321)equippableComponent.comp_3176().get()).method_63996(layerType).isEmpty()
         : false;
   }

   @Inject(method = "method_4177(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_10055;FF)V", at = @At("HEAD"), cancellable = true)
   private void polar$onRenderCape(
      class_4587 matrices, class_4597 vertexConsumers, int light, class_10055 playerState, float limbAngle, float limbDistance, CallbackInfo ci
   ) {
      if (ModuleClass.INSTANCE != null && mc.field_1687 != null) {
         Chams chams = ModuleClass.chams;
         if (chams != null
            && chams.isEnable()
            && mc.field_1687.method_8469(playerState.field_53528) instanceof class_1657 player
            && chams.shouldHideItemsAndCape(player)) {
            ci.cancel();
            return;
         }
      }

      if (ModuleClass.INSTANCE != null && mc.field_1687 != null && mc.field_1724 != null) {
         CustomCape customCape = ModuleClass.customCape;
         if (customCape != null && customCape.isEnable() && mc.field_1687.method_8469(playerState.field_53528) == mc.field_1724) {
            if (!playerState.field_53333 && !this.polar$hasCustomChestModel(playerState, class_10190.field_54127) && !polar$capeRenderFailed) {
               try {
                  matrices.method_22903();
                  if (this.polar$hasCustomChestModel(playerState, class_10190.field_54125)) {
                     matrices.method_46416(0.0F, -0.053125F, 0.06875F);
                  }

                  class_4588 vertexConsumer = vertexConsumers.getBuffer(class_1921.method_23572(CustomCape.CAPE_TEXTURE));
                  ((class_591)(Object)this.method_17165()).method_64254(this.field_53206);
                  this.field_53206.method_17087(playerState);
                  this.field_53206.method_60879(matrices, vertexConsumer, light, class_4608.field_21444);
                  matrices.method_22909();
               } catch (Throwable var10) {
                  polar$capeRenderFailed = true;

                  try {
                     customCape.setEnabled(false);
                  } catch (Throwable var11) {
                  }

                  var10.printStackTrace();
               }
            }

            ci.cancel();
         }
      }
   }
}
