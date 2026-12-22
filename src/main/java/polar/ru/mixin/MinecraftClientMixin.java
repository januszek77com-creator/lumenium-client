package polar.ru.mixin;

import java.lang.reflect.InvocationTargetException;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.implement.EventGameUpdate;
import polar.ru.api.events.implement.EventTickPost;
import polar.ru.api.events.implement.EventTickPre;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.player.Counter;
import polar.ru.client.modules.impl.render.Chams;
import polar.ru.client.modules.impl.render.CustomRain;
import polar.ru.client.modules.impl.render.ShaderEsp;

@Mixin(class_310.class)
public abstract class MinecraftClientMixin {
   @Unique
   private long lastHookTime = class_156.method_648();
   @Unique
   private int accumulatedCalls = 0;

   @Inject(method = "method_1574", at = @At("HEAD"))
   public void tick(CallbackInfo ci) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      if (EventInvoker.hasListeners(EventTickPre.class)) {
         EventTickPre event = new EventTickPre();
         EventInvoker.invoke(event);
      }

      Counter.updateFPS();
   }

   @Inject(method = "method_1508", at = @At("RETURN"), order = 2000)
   private void polar$afterFiguraInput(CallbackInfo ci) {
   }

   @Inject(method = "method_1574", at = @At("RETURN"))
   public void tickEnd(CallbackInfo ci) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      if (EventInvoker.hasListeners(EventTickPost.class)) {
         EventTickPost event = new EventTickPost();
         EventInvoker.invoke(event);
      }

      CustomRain.clientTick(class_310.method_1551());
   }

   @Inject(method = "method_1523", at = @At("HEAD"))
   private void render(boolean tick, CallbackInfo ci) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      if (!EventInvoker.hasListeners(EventGameUpdate.class)) {
         this.lastHookTime = class_156.method_648();
         this.accumulatedCalls = 0;
      } else {
         long now = class_156.method_648();
         int calls = (int)((now - this.lastHookTime) / 4166666L);
         if (calls > 16) {
            calls = 16;
            this.lastHookTime = now;
         } else {
            this.lastHookTime += calls * 4166666L;
         }

         for (this.accumulatedCalls = 0; calls > 0; calls--) {
            EventInvoker.invoke(new EventGameUpdate());
         }
      }
   }

   @Inject(method = "method_27022", at = @At("HEAD"), cancellable = true)
   private void polar$hasOutline(class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
      if (ModuleClass.INSTANCE != null) {
         ShaderEsp shaderEsp = ModuleClass.shaderEsp;
         if (shaderEsp != null && shaderEsp.shouldOutline(entity)) {
            cir.setReturnValue(true);
         } else {
            Chams chams = ModuleClass.chams;
            if (chams != null && entity instanceof class_1657 player && chams.shouldUseOutlineAssist(player)) {
               cir.setReturnValue(true);
            }
         }
      }
   }
}
