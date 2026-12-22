package polar.ru.mixin;

import io.netty.channel.ChannelHandlerContext;
import java.lang.reflect.InvocationTargetException;
import net.minecraft.class_2535;
import net.minecraft.class_2596;
import net.minecraft.class_2761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.polar;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.utils.network.NetworkUtils;

@Mixin(class_2535.class)
public abstract class ClientConnectionMixin {
   @Inject(method = "channelActive(Lio/netty/channel/ChannelHandlerContext;)V", remap = false, at = @At("TAIL"))
   public void polar$onChannelActive(ChannelHandlerContext channelHandlerContext, CallbackInfo ci) throws Exception {
      NetworkUtils.setCurrentConnection((class_2535)(Object)this);
   }

   @Inject(method = "channelInactive(Lio/netty/channel/ChannelHandlerContext;)V", remap = false, at = @At("TAIL"))
   public void polar$onChannelInactive(ChannelHandlerContext channelHandlerContext, CallbackInfo ci) {
      NetworkUtils.clearCurrentConnection((class_2535)(Object)this);

      try {
         NetworkUtils.clearSilentPackets();
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "method_10770(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/class_2596;)V", at = @At("HEAD"), cancellable = true)
   public void channelRead0(ChannelHandlerContext channelHandlerContext, class_2596<?> packet, CallbackInfo ci) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      if (!EventInvoker.hasListeners(EventPacket.class)) {
         if (packet instanceof class_2761 && polar.INSTANCE != null && polar.INSTANCE.tpsCalc != null) {
            polar.INSTANCE.tpsCalc.updateTPS();
         }
      } else {
         EventPacket eventReceive = new EventPacket(packet, EventPacket.Type.RECEIVE);
         EventInvoker.invoke(eventReceive);
         if (eventReceive.isCancelled()) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_10743(Lnet/minecraft/class_2596;)V", at = @At("HEAD"), cancellable = true)
   public void send(class_2596<?> packet, CallbackInfo ci) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      if (NetworkUtils.getSilentPackets().contains(packet)) {
         NetworkUtils.getSilentPackets().remove(packet);
      } else {
         if (!EventInvoker.hasListeners(EventPacket.class)) {
            return;
         }

         EventPacket eventSend = new EventPacket(packet, EventPacket.Type.SEND);
         EventInvoker.invoke(eventSend);
         if (eventSend.isCancelled()) {
            ci.cancel();
         }
      }
   }
}
