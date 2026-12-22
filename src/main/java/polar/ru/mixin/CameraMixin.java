package polar.ru.mixin;

import java.lang.reflect.InvocationTargetException;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.implement.EventCameraPosition;
import polar.ru.api.events.implement.EventRotation;

@Mixin(class_4184.class)
public abstract class CameraMixin {
   @Redirect(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19325(FF)V"))
   private void redirectSetRotation(
      class_4184 instance, float yaw, float pitch, class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta
   ) throws InvocationTargetException, IllegalAccessException, InstantiationException {
      EventRotation event = new EventRotation(yaw, pitch, tickDelta);
      EventInvoker.invoke(event);
      float newYaw = event.getYaw();
      float newPitch = event.getPitch();
      if (thirdPerson && inverseView) {
         newYaw += 180.0F;
         newPitch = -newPitch;
      }

      ((ICameraMixin)instance).setCustomRotation(newYaw, newPitch);
   }

   @Redirect(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19318(F)F"))
   private float redirectClipToSpace(
      class_4184 instance, float distance, class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta
   ) {
      return ((ICameraMixin)instance).setClipToSpace(distance);
   }

   @Redirect(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19324(FFF)V"))
   private void redirectMoveBy(
      class_4184 instance, float x, float y, float z, class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta
   ) {
      ((ICameraMixin)instance).setCustomMoveBy(x, y, z);
   }

   @Redirect(method = "method_19321", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4184;method_19327(DDD)V"))
   private void redirectSetPos(
      class_4184 instance, double x, double y, double z, class_1922 area, class_1297 focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta
   ) {
      EventCameraPosition event = new EventCameraPosition(x, y, z, tickDelta);
      EventInvoker.invoke(event);
      ((ICameraMixin)instance).setCustomPos(event.getX(), event.getY(), event.getZ());
   }
}
