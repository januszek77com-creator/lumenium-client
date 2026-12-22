package polar.ru.mixin;

import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.class_1068;
import net.minecraft.class_1071;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1071.class)
public abstract class PlayerSkinProviderMixin {
   @Inject(
      method = "method_52859(Ljava/util/UUID;Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;)Ljava/util/concurrent/CompletableFuture;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void polar$fallbackWhenTextureDownloadFails(
      UUID profileId, MinecraftProfileTextures textures, CallbackInfoReturnable<CompletableFuture<class_8685>> cir
   ) {
      CompletableFuture<class_8685> download = (CompletableFuture<class_8685>)cir.getReturnValue();
      cir.setReturnValue(download.exceptionally(error -> {
         if (polar$isIoFailure(error)) {
            return class_1068.method_4648(profileId);
         } else if (error instanceof CompletionException completionException) {
            throw completionException;
         } else {
            throw new CompletionException(error);
         }
      }));
   }

   private static boolean polar$isIoFailure(Throwable error) {
      for (Throwable current = error; current != null; current = current.getCause()) {
         if (current instanceof IOException) {
            return true;
         }
      }

      return false;
   }
}
