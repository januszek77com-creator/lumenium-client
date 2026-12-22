package polar.ru.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.class_10264;
import net.minecraft.class_124;
import net.minecraft.class_2664;
import net.minecraft.class_2743;
import net.minecraft.class_2761;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_7439;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.polar;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.impl.render.WorldTweaks;
import polar.ru.client.modules.impl.render.base.implement.Cooldowns;

@Mixin(class_634.class)
public abstract class ClientPlayNetworkHandlerMixin {
   @Shadow
   private class_638 field_3699;

   @Inject(method = "method_45729", at = @At("HEAD"), cancellable = true)
   public void sendChatMessage(@NotNull String message, CallbackInfo ci) {
      if (!polar.INSTANCE.commandStorage.isDestroyed() && message.startsWith(polar.INSTANCE.commandStorage.getPrefix())) {
         try {
            polar.INSTANCE
               .commandStorage
               .getDispatcher()
               .execute(message.substring(polar.INSTANCE.commandStorage.getPrefix().length()), polar.INSTANCE.commandStorage.getSource());
         } catch (CommandSyntaxException var4) {
            ChatUtils.sendMessage(class_124.field_1061 + "Usage error!");
         }

         ci.cancel();
      }
   }

   @Inject(method = "method_11132", at = @At("HEAD"), cancellable = true)
   private void onVelocityUpdate(class_2743 packet, CallbackInfo ci) {
      EventPacket event = new EventPacket(packet, EventPacket.Type.RECEIVE);
      event.call();
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_11124", at = @At("HEAD"), cancellable = true)
   private void onExplosion(class_2664 packet, CallbackInfo ci) {
      EventPacket event = new EventPacket(packet, EventPacket.Type.RECEIVE);
      event.call();
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_64553", at = @At("HEAD"), cancellable = true)
   private void onEntityPositionSync(class_10264 packet, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      if (this.field_3699 == null || mc.field_1724 == null || mc.field_1687 == null) {
         ci.cancel();
      }
   }

   @Inject(method = "method_43596", at = @At("HEAD"))
   private void onGameMessage(class_7439 packet, CallbackInfo ci) {
      Cooldowns.onGameMessage(packet.comp_763().getString());
   }

   @Inject(method = "method_11079", at = @At("TAIL"))
   private void polar$onWorldTimeUpdate(class_2761 packet, CallbackInfo ci) {
      if (this.field_3699 != null && ModuleClass.INSTANCE != null) {
         WorldTweaks tweaks = ModuleClass.worldTweaks;
         if (tweaks != null && tweaks.isTimeEnabled()) {
            this.field_3699.method_28104().method_165(tweaks.getForcedTime());
         }
      }
   }
}
