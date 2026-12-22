package polar.ru.mixin;

import net.minecraft.class_5223;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.misc.NameProtect;

@Mixin(class_5223.class)
public class TextVisitFactoryMixin {
   @ModifyArg(
      method = "method_27472(Ljava/lang/String;ILnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_5223;method_27473(Ljava/lang/String;ILnet/minecraft/class_2583;Lnet/minecraft/class_2583;Lnet/minecraft/class_5224;)Z",
         ordinal = 0
      ),
      index = 0
   )
   private static String polar$patchVisitedText(String text) {
      try {
         if (ModuleClass.INSTANCE == null) {
            return text;
         }

         NameProtect nameProtect = ModuleClass.nameProtect;
         return nameProtect != null && nameProtect.isEnable() ? nameProtect.patchIncomingText(text) : text;
      } catch (Throwable var2) {
         return text;
      }
   }
}
