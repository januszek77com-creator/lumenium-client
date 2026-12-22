package polar.ru.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net/minecraft/class_1796$class_1797")
public interface ItemCooldownManagerEntryAccessor {
   @Accessor("comp_3083")
   int polar$getStartTick();

   @Accessor("comp_3084")
   int polar$getEndTick();
}
