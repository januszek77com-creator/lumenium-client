package polar.ru.mixin;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.polar;

@Mixin(Main.class)
public class MainMixin {
   @Inject(method = "main([Ljava/lang/String;)V", remap = false, at = @At("HEAD"))
   private static void onMain(String[] args, CallbackInfo ci) {
      if (polar.INSTANCE.isServer) {
         try {
            polar.INSTANCE.closeMinecraft();
         } catch (Exception var3) {
            var3.printStackTrace();
         }

         polar.INSTANCE.isServer = false;
      }
   }
}
