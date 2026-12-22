package polar.ru.mixin;

import net.minecraft.class_10442;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import polar.ru.client.modules.impl.render.ItemReplacer;

@Mixin(class_10442.class)
public abstract class ItemModelManagerMixin {
   @ModifyVariable(
      method = {
            "method_65596(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_1937;Lnet/minecraft/class_1309;I)V",
            "method_65598(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;ZLnet/minecraft/class_1937;Lnet/minecraft/class_1309;I)V",
            "method_65597(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;ZLnet/minecraft/class_1309;)V",
            "method_65595(Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_1297;)V"
      },
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private class_1799 polar$replaceItemModel(class_1799 stack) {
      return ItemReplacer.INSTANCE.getRenderStack(stack);
   }
}
