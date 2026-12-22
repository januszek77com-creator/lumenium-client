package polar.ru.mixin;

import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.misc.NameProtect;

@Mixin(class_332.class)
public class DrawContextNameProtectMixin {
   @ModifyVariable(method = "method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private String polar$patchStringShadow(String text) {
      return this.patch(text);
   }

   @ModifyVariable(method = "method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private String polar$patchString(String text) {
      return this.patch(text);
   }

   private String patch(String text) {
      if (ModuleClass.INSTANCE == null) {
         return text;
      }

      NameProtect nameProtect = ModuleClass.nameProtect;
      return nameProtect != null && nameProtect.isEnable() ? nameProtect.patchIncomingText(text) : text;
   }
}
