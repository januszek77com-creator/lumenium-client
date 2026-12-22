package polar.ru.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1671;
import net.minecraft.class_1676;
import net.minecraft.class_1937;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.events.implement.EventFireWork;
import polar.ru.client.modules.impl.movement.ElytraBoost;

@Mixin(class_1671.class)
public abstract class FireWorkRocketEntityMixin extends class_1676 {
   @Unique
   private class_243 rotation;
   @Shadow
   private class_1309 field_7616;

   public FireWorkRocketEntityMixin(class_1299<? extends class_1676> entityType, class_1937 world) {
      super(entityType, world);
   }

   @Inject(method = "method_5773", at = @At("HEAD"))
   public void tick(CallbackInfo ci) {
      new EventFireWork((class_1671)(Object)this).call();
      class_310 mc = class_310.method_1551();
      ElytraBoost elytraBoost = ElytraBoost.INSTANCE;
      if (mc != null && mc.field_1724 != null && elytraBoost != null && elytraBoost.isEnable()) {
         elytraBoost.saveLastPos(mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321());
      }
   }

   @ModifyExpressionValue(method = "method_5773", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1309;method_5720()Lnet/minecraft/class_243;"))
   public class_243 captureRotation(class_243 original) {
      this.rotation = original;
      return this.rotation;
   }

   @Redirect(method = "method_5773", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_243;method_1031(DDD)Lnet/minecraft/class_243;", ordinal = 0))
   public class_243 modifyBoost(class_243 velocity, double x, double y, double z) {
      class_310 mc = class_310.method_1551();
      ElytraBoost elytraBoost = ElytraBoost.INSTANCE;
      if (mc == null || mc.field_1724 == null || !mc.field_1724.method_6128()) {
         return this.defaultBoost(velocity);
      } else if (elytraBoost != null && elytraBoost.isEnable()) {
         float yaw = mc.field_1724.method_36454();
         float pitch = mc.field_1724.method_36455();
         class_241 boost = elytraBoost.computeBoost(yaw, pitch);
         float xzBoost = boost.field_1343;
         float yBoost = boost.field_1342;
         return velocity.method_1031(
            this.rotation.field_1352 * 0.1 + (this.rotation.field_1352 * xzBoost - velocity.field_1352) * 0.5,
            this.rotation.field_1351 * 0.1 + (this.rotation.field_1351 * yBoost - velocity.field_1351) * 0.5,
            this.rotation.field_1350 * 0.1 + (this.rotation.field_1350 * xzBoost - velocity.field_1350) * 0.5
         );
      } else {
         return this.defaultBoost(velocity);
      }
   }

   @Unique
   private class_243 defaultBoost(class_243 velocity) {
      return velocity.method_1031(
         this.rotation.field_1352 * 0.1 + (this.rotation.field_1352 * 1.5 - velocity.field_1352) * 0.5,
         this.rotation.field_1351 * 0.1 + (this.rotation.field_1351 * 1.5 - velocity.field_1351) * 0.5,
         this.rotation.field_1350 * 0.1 + (this.rotation.field_1350 * 1.5 - velocity.field_1350) * 0.5
      );
   }
}
