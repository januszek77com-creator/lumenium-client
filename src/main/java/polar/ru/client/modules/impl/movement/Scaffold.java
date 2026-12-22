package polar.ru.client.modules.impl.movement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1713;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.FreeLookStorage;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.input.MovingUtil;
import polar.ru.api.utils.math.Timer;
import polar.ru.api.utils.render.BlockHighlightRender;
import polar.ru.api.utils.render.BlockRenderSettings;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class Scaffold extends Module {
   public static final Scaffold INSTANCE = new Scaffold();
   private static final List<class_2248> BLACKLIST = Arrays.asList(
      class_2246.field_10034,
      class_2246.field_10443,
      class_2246.field_10380,
      class_2246.field_10102,
      class_2246.field_9980,
      class_2246.field_10181,
      class_2246.field_10158,
      class_2246.field_10484,
      class_2246.field_10592,
      class_2246.field_10332,
      class_2246.field_10026,
      class_2246.field_10397,
      class_2246.field_10470,
      class_2246.field_22130,
      class_2246.field_22131
   );
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private final ModeSetting moveFix = new ModeSetting("Move Fix", "Free", "Free", "Strict", "None");
   private final BooleanSetting pullInventory = new BooleanSetting("Pull From Inventory", true);
   private final Timer placeTimer = new Timer();
   private final BlockRenderSettings blockRender = new BlockRenderSettings();
   private final List<BlockHighlightRender.Highlight> placedBlocks = new ArrayList<>();
   private int originalSlot = -1;
   private int tickDelay = 0;

   private Scaffold() {
      super("Scaffold", "Automatically places blocks under your feet while you move", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.rotate, this.moveFix, this.pullInventory, this.blockRender.enabled, this.blockRender.mode, this.blockRender.outlineFade);
   }

   @Override
   public void onEnable() {
      this.originalSlot = mc.field_1724 != null ? mc.field_1724.method_31548().field_7545 : -1;
      this.tickDelay = 0;
      this.placedBlocks.clear();
      this.placeTimer.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      if (mc.field_1724 != null && this.originalSlot != -1) {
         mc.field_1724.method_31548().field_7545 = this.originalSlot;
      }

      this.originalSlot = -1;
      this.tickDelay = 0;
      this.placedBlocks.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && mc.field_1755 == null && !mc.field_1724.method_7325()) {
         if (this.tickDelay > 0) {
            this.tickDelay--;
            return;
         }

         class_2338 below = this.getPredictedPos();
         if (mc.field_1687.method_8320(below).method_26215()) {
            int slot = this.findBlockSlot();
            if (slot == -1 && this.pullInventory.isState()) {
               int invSlot = this.findInventoryBlock();
               if (invSlot != -1) {
                  this.moveFromInventoryToHotbar(invSlot);
                  slot = this.findBlockSlot();
               }
            }

            if (slot == -1) {
               return;
            }

            if (mc.field_1724.method_31548().field_7545 != slot) {
               mc.field_1724.method_31548().field_7545 = slot;
            }

            if (this.placeTimer.finished(50L)) {
               class_3965 hit = this.findHit(below);
               if (hit == null) {
                  return;
               }

               if (this.rotate.isState()) {
                  Rotation angle = RotationUtils.fromVec3d(hit.method_17784().method_1020(mc.field_1724.method_33571()));
                  RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 2, false);
               }

               class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
               if (result.method_23665()) {
                  mc.field_1724.method_6104(class_1268.field_5808);
                  if (this.blockRender.isEnabled()) {
                     BlockHighlightRender.add(this.placedBlocks, below, 128);
                  }

                  this.placeTimer.reset();
                  this.tickDelay = 1;
               }
            }
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.blockRender.render(event.getMatrices(), this.placedBlocks);
      }
   }

   @EventLink
   public void onMoveInput(EventMoveInput event) {
      if (mc.field_1724 != null && !this.moveFix.is("None")) {
         RotationStorage storage = RotationStorage.instance;
         if (storage != null && storage.isRotating() && FreeLookStorage.isActive()) {
            Aura aura = Aura.INSTANCE;
            if (aura == null || !aura.isEnable() || aura.getTarget() == null || aura.correctionType.is("Disabled")) {
               if (this.moveFix.is("Strict")) {
                  MovingUtil.fixMovementFocus(event, mc.field_1724.method_36454());
               } else {
                  MovingUtil.fixMovementFree(event);
               }
            }
         }
      }
   }

   private class_2338 getPredictedPos() {
      class_243 vel = mc.field_1724.method_18798();
      int dx = (int)Math.round(vel.field_1352);
      int dz = (int)Math.round(vel.field_1350);
      class_2338 pos = mc.field_1724.method_24515().method_10069(dx, 0, dz);
      return pos.method_10074();
   }

   private int findBlockSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_7909() instanceof class_1747 blockItem && !BLACKLIST.contains(blockItem.method_7711())) {
            return i;
         }
      }

      return -1;
   }

   private int findInventoryBlock() {
      for (int i = 9; i < 36; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_7909() instanceof class_1747 blockItem && !BLACKLIST.contains(blockItem.method_7711())) {
            return i;
         }
      }

      return -1;
   }

   private void moveFromInventoryToHotbar(int invSlot) {
      int target = this.findSwapTargetSlot();
      if (target != -1) {
         mc.field_1761.method_2906(0, invSlot, target, class_1713.field_7791, mc.field_1724);
      }
   }

   private int findSwapTargetSlot() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7960()) {
            return i;
         }
      }

      for (int ix = 0; ix < 9; ix++) {
         if (!(mc.field_1724.method_31548().method_5438(ix).method_7909() instanceof class_1747)) {
            return ix;
         }
      }

      return -1;
   }

   private class_3965 findHit(class_2338 target) {
      class_2350[] faces = new class_2350[]{
         class_2350.field_11033, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034
      };

      for (class_2350 face : faces) {
         class_2338 neighbour = target.method_10093(face);
         if (!mc.field_1687.method_8320(neighbour).method_26215()) {
            class_243 hitVec = class_243.method_24953(neighbour)
               .method_1019(new class_243(face.method_10148(), face.method_10164(), face.method_10165()).method_1021(0.499));
            return new class_3965(hitVec, face.method_10153(), neighbour, false);
         }
      }

      return null;
   }
}
