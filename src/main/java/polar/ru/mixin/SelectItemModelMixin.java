package polar.ru.mixin;

import net.minecraft.class_10451;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import polar.ru.client.modules.impl.render.ItemReplacer;

@Mixin(class_10451.class)
public abstract class SelectItemModelMixin {
   @ModifyVariable(
      method = "method_65584(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_10442;Lnet/minecraft/class_811;Lnet/minecraft/class_638;Lnet/minecraft/class_1309;I)V",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private class_1799 polar$replaceSelectedItemModel(class_1799 stack) {
      return ItemReplacer.INSTANCE.getRenderStack(stack);
   }
}
