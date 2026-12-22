package polar.ru.mixin;

import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_465;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.client.modules.impl.misc.AhHelper;
import polar.ru.client.modules.impl.player.ItemScroller;
import polar.ru.client.modules.impl.render.ShulkerPreview;
import polar.ru.client.modules.impl.render.SmoothSwapping;

@Mixin(class_465.class)
public abstract class HandledScreenMixin {
   @Shadow
   protected class_1703 field_2797;
   private boolean polar$smoothSwapPushed;

   @Shadow
   @Nullable
   protected abstract class_1735 method_64240(double var1, double var3);

   @Shadow
   protected abstract void method_2383(@Nullable class_1735 var1, int var2, int var3, class_1713 var4);

   @Inject(method = "method_25394", at = @At("HEAD"))
   private void onRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      class_310 mc = class_310.method_1551();
      ItemScroller itemScroller = ItemScroller.INSTANCE;
      if (itemScroller.isEnable() && mc.field_1724 != null && mc.field_1761 != null) {
         long window = mc.method_22683().method_4490();
         boolean leftMousePressed = GLFW.glfwGetMouseButton(window, 0) == 1;
         boolean shiftPressed = GLFW.glfwGetKey(window, 340) == 1 || GLFW.glfwGetKey(window, 344) == 1;
         if (leftMousePressed && shiftPressed) {
            class_1735 slot = this.method_64240(mouseX, mouseY);
            if (slot != null && slot.method_7681() && itemScroller.canQuickMove()) {
               this.method_2383(slot, slot.field_7874, 0, class_1713.field_7794);
            }
         } else {
            itemScroller.resetTimer();
         }
      }
   }

   @Inject(method = "method_64508", at = @At("HEAD"))
   private void polar$drawSlotsHead(class_332 context, CallbackInfo ci) {
      SmoothSwapping.INSTANCE.beginFrame(this.field_2797);
   }

   @Inject(method = "method_25394", at = @At("RETURN"))
   private void polar$afterRender(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      AhHelper.INSTANCE.renderFromMixin(context, mouseX, mouseY);
      ShulkerPreview shulkerPreview = ShulkerPreview.getInstance();
      if (shulkerPreview != null) {
         shulkerPreview.renderFromMixin(context, mouseX, mouseY);
      }
   }

   @Inject(method = "method_2385", at = @At("HEAD"))
   private void polar$drawSlotHead(class_332 context, class_1735 slot, CallbackInfo ci) {
      this.polar$smoothSwapPushed = SmoothSwapping.INSTANCE.applyTransform(context.method_51448(), this.field_2797, slot, slot.method_7677());
   }

   @Inject(method = "method_2385", at = @At("RETURN"))
   private void polar$drawSlotReturn(class_332 context, class_1735 slot, CallbackInfo ci) {
      SmoothSwapping.INSTANCE.popTransform(context.method_51448(), this.polar$smoothSwapPushed);
      this.polar$smoothSwapPushed = false;
   }
}
