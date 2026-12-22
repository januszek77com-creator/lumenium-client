package polar.ru.client.modules.impl.render;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class SmoothSwapping extends Module {
   public static SmoothSwapping INSTANCE = new SmoothSwapping();
   private final FloatSetting speed = new FloatSetting("Speed", 220.0F, 50.0F, 600.0F, 10.0F);
   private final Map<Integer, SmoothSwapping.SlotSnapshot> previousSlots = new HashMap<>();
   private final Map<Integer, SmoothSwapping.SlotAnimation> animations = new HashMap<>();
   private final Map<Integer, SmoothSwapping.SlotSnapshot> previousHotbarSlots = new HashMap<>();
   private final Map<Integer, SmoothSwapping.SlotAnimation> hotbarAnimations = new HashMap<>();
   private final Map<Integer, SmoothSwapping.SlotSnapshot> scratchSlots = new HashMap<>();
   private final Map<Integer, SmoothSwapping.SlotSnapshot> scratchHotbar = new HashMap<>();
   private int containerId = -1;
   private int previousSelectedSlot = -1;
   private int selectedSlot = -1;
   private int selectedSlotOffset;
   private long selectedSlotAnimationStart;

   public SmoothSwapping() {
      super("Smooth Swapping", "Smoothly animates item movement in the inventory", Module.ModuleCategory.RENDER);
      this.addSettings(this.speed);
   }

   public void beginFrame(class_1703 handler) {
      if (this.isEnable() && handler != null) {
         int id = System.identityHashCode(handler);
         if (this.containerId != id) {
            this.containerId = id;
            this.previousSlots.clear();
            this.animations.clear();
         }

         long now = System.currentTimeMillis();
         Map currentSlots = this.scratchSlots;
         currentSlots.clear();

         for (class_1735 slot : handler.field_7761) {
            SmoothSwapping.SlotSnapshot prev = this.previousSlots.get(slot.field_7874);
            class_1799 live = slot.method_7677();
            class_1799 snap = prev != null && class_1799.method_7973(prev.stack, live) ? prev.stack : live.method_7972();
            currentSlots.put(slot.field_7874, new SmoothSwapping.SlotSnapshot(slot.field_7874, slot.field_7873, slot.field_7872, snap));
         }

         this.updateAnimations(this.previousSlots, this.animations, currentSlots, now);
         this.previousSlots.clear();
         this.previousSlots.putAll(currentSlots);
      } else {
         this.clearInventory();
      }
   }

   public void beginHotbarFrame(int screenWidth, int screenHeight, class_1661 inventory) {
      if (this.isEnable() && inventory != null) {
         long now = System.currentTimeMillis();
         Map currentSlots = this.scratchHotbar;
         currentSlots.clear();
         int centerX = screenWidth / 2;

         for (int i = 0; i < 9; i++) {
            int x = centerX - 90 + i * 20 + 2;
            int y = screenHeight - 16 - 3;
            SmoothSwapping.SlotSnapshot prev = this.previousHotbarSlots.get(i);
            class_1799 live = inventory.method_5438(i);
            class_1799 snap = prev != null && class_1799.method_7973(prev.stack, live) ? prev.stack : live.method_7972();
            currentSlots.put(i, new SmoothSwapping.SlotSnapshot(i, x, y, snap));
         }

         this.updateAnimations(this.previousHotbarSlots, this.hotbarAnimations, currentSlots, now);
         this.updateSelectedSlot(inventory.field_7545, now);
         this.previousHotbarSlots.clear();
         this.previousHotbarSlots.putAll(currentSlots);
      } else {
         this.previousHotbarSlots.clear();
         this.hotbarAnimations.clear();
         this.previousSelectedSlot = -1;
         this.selectedSlot = -1;
      }
   }

   public boolean applyTransform(class_4587 matrices, class_1703 handler, class_1735 slot, class_1799 stack) {
      if (this.isEnable() && handler != null && slot != null && !stack.method_7960() && this.containerId == System.identityHashCode(handler)) {
         SmoothSwapping.SlotAnimation animation = this.animations.get(slot.field_7874);
         return this.applyAnimation(matrices, this.animations, animation, slot.field_7874, slot.field_7873, slot.field_7872);
      } else {
         return false;
      }
   }

   public boolean applyHotbarTransform(class_4587 matrices, int slot, class_1799 stack, int x, int y) {
      if (this.isEnable() && !stack.method_7960()) {
         SmoothSwapping.SlotAnimation animation = this.hotbarAnimations.get(slot);
         return this.applyAnimation(matrices, this.hotbarAnimations, animation, slot, x, y);
      } else {
         return false;
      }
   }

   public int getAnimatedSelectedSlotX(int vanillaX) {
      if (this.isEnable() && this.selectedSlotAnimationStart > 0L) {
         float progress = (float)(System.currentTimeMillis() - this.selectedSlotAnimationStart) / Math.max(1.0F, this.speed.get());
         if (progress >= 1.0F) {
            this.selectedSlotAnimationStart = 0L;
            return vanillaX;
         } else {
            float eased = 1.0F - (float)Math.pow(1.0F - class_3532.method_15363(progress, 0.0F, 1.0F), 3.0);
            return Math.round(vanillaX + this.selectedSlotOffset * (1.0F - eased));
         }
      } else {
         return vanillaX;
      }
   }

   public void popTransform(class_4587 matrices, boolean pushed) {
      if (pushed) {
         matrices.method_22909();
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.clearInventory();
      this.previousHotbarSlots.clear();
      this.hotbarAnimations.clear();
      this.previousSelectedSlot = -1;
      this.selectedSlot = -1;
      this.selectedSlotAnimationStart = 0L;
   }

   private void updateAnimations(
      Map<Integer, SmoothSwapping.SlotSnapshot> previous,
      Map<Integer, SmoothSwapping.SlotAnimation> targetAnimations,
      Map<Integer, SmoothSwapping.SlotSnapshot> current,
      long now
   ) {
      for (SmoothSwapping.SlotSnapshot currentSlot : current.values()) {
         SmoothSwapping.SlotSnapshot previousSlot = previous.get(currentSlot.slotNumber);
         if (!currentSlot.stack.method_7960() && !this.sameVisualStack(previousSlot == null ? class_1799.field_8037 : previousSlot.stack, currentSlot.stack)) {
            SmoothSwapping.SlotSnapshot source = this.findSourceSlot(currentSlot, current, previous);
            if (source != null) {
               targetAnimations.put(currentSlot.slotNumber, SmoothSwapping.SlotAnimation.move(source.x - currentSlot.x, source.y - currentSlot.y, now));
            } else if (previousSlot == null || previousSlot.stack.method_7960()) {
               targetAnimations.put(currentSlot.slotNumber, SmoothSwapping.SlotAnimation.appear(now));
            }
         }
      }
   }

   private boolean applyAnimation(
      class_4587 matrices, Map<Integer, SmoothSwapping.SlotAnimation> targetAnimations, SmoothSwapping.SlotAnimation animation, int slotId, int x, int y
   ) {
      if (animation == null) {
         return false;
      }

      float progress = (float)(System.currentTimeMillis() - animation.startTime) / Math.max(1.0F, this.speed.get());
      if (progress >= 1.0F) {
         targetAnimations.remove(slotId);
         return false;
      }

      float eased = 1.0F - (float)Math.pow(1.0F - class_3532.method_15363(progress, 0.0F, 1.0F), 3.0);
      matrices.method_22903();
      if (animation.appear) {
         float scale = 0.72F + eased * 0.28F;
         float centerX = x + 8.0F;
         float centerY = y + 8.0F;
         matrices.method_46416(centerX, centerY - (1.0F - eased) * 5.0F, 0.0F);
         matrices.method_22905(scale, scale, 1.0F);
         matrices.method_46416(-centerX, -centerY, 0.0F);
      } else {
         matrices.method_46416(animation.offsetX * (1.0F - eased), animation.offsetY * (1.0F - eased), 0.0F);
      }

      return true;
   }

   private SmoothSwapping.SlotSnapshot findSourceSlot(
      SmoothSwapping.SlotSnapshot target, Map<Integer, SmoothSwapping.SlotSnapshot> current, Map<Integer, SmoothSwapping.SlotSnapshot> previous
   ) {
      SmoothSwapping.SlotSnapshot fallback = null;
      float fallbackDistance = Float.MAX_VALUE;

      for (SmoothSwapping.SlotSnapshot previousSlot : previous.values()) {
         if (previousSlot.slotNumber != target.slotNumber && this.sameVisualStack(previousSlot.stack, target.stack)) {
            float dx = previousSlot.x - target.x;
            float dy = previousSlot.y - target.y;
            float distance = dx * dx + dy * dy;
            if (distance < fallbackDistance) {
               fallbackDistance = distance;
               fallback = previousSlot;
            }

            SmoothSwapping.SlotSnapshot currentSource = current.get(previousSlot.slotNumber);
            if (currentSource == null || !this.sameVisualStack(currentSource.stack, target.stack)) {
               return previousSlot;
            }
         }
      }

      return fallback;
   }

   private boolean sameVisualStack(class_1799 first, class_1799 second) {
      return !first.method_7960() && !second.method_7960() && class_1799.method_31577(first, second);
   }

   private void updateSelectedSlot(int currentSelectedSlot, long now) {
      if (this.previousSelectedSlot < 0) {
         this.previousSelectedSlot = currentSelectedSlot;
         this.selectedSlot = currentSelectedSlot;
         this.selectedSlotAnimationStart = 0L;
      } else {
         if (currentSelectedSlot != this.selectedSlot) {
            this.selectedSlotOffset = (this.selectedSlot - currentSelectedSlot) * 20;
            this.selectedSlot = currentSelectedSlot;
            this.selectedSlotAnimationStart = now;
         }

         this.previousSelectedSlot = currentSelectedSlot;
      }
   }

   private void clearInventory() {
      this.containerId = -1;
      this.previousSlots.clear();
      this.animations.clear();
   }

   private record SlotAnimation(float offsetX, float offsetY, long startTime, boolean appear) {
      private static SmoothSwapping.SlotAnimation move(float offsetX, float offsetY, long startTime) {
         return new SmoothSwapping.SlotAnimation(offsetX, offsetY, startTime, false);
      }

      private static SmoothSwapping.SlotAnimation appear(long startTime) {
         return new SmoothSwapping.SlotAnimation(0.0F, 0.0F, startTime, true);
      }
   }

   private record SlotSnapshot(int slotNumber, int x, int y, class_1799 stack) {
   }
}
