package polar.ru.mixin;

import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_338;
import net.minecraft.class_303.class_7590;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.hud.CustomChat;

@Mixin(class_338.class)
public class ChatHudMixin {
   @Shadow
   @Final
   private class_310 field_2062;
   @Shadow
   @Final
   private List<class_7590> field_2064;
   @Shadow
   private int field_2066;
   @Shadow
   private boolean field_2067;

   @Inject(method = "method_1805(Lnet/minecraft/class_332;IIIZ)V", at = @At("HEAD"), cancellable = true)
   private void polar$customChat(class_332 context, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
      if (CustomChat.INSTANCE != null
         && CustomChat.INSTANCE.isEnable()
         && CustomChat.INSTANCE.renderCustom(this.field_2062, this.field_2064, this.field_2066, this.field_2067, context, currentTick, mouseX, mouseY, focused)
         )
       {
         ci.cancel();
      }
   }
}
