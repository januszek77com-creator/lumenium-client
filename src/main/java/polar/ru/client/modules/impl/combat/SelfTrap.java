package polar.ru.client.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1309;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_2199;
import net.minecraft.class_2231;
import net.minecraft.class_2237;
import net.minecraft.class_2244;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2269;
import net.minecraft.class_2272;
import net.minecraft.class_2281;
import net.minecraft.class_2286;
import net.minecraft.class_2288;
import net.minecraft.class_2309;
import net.minecraft.class_2315;
import net.minecraft.class_2323;
import net.minecraft.class_2325;
import net.minecraft.class_2328;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2377;
import net.minecraft.class_238;
import net.minecraft.class_2387;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2480;
import net.minecraft.class_2515;
import net.minecraft.class_2530;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_3865;
import net.minecraft.class_3965;
import polar.ru.api.QClient;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.render.BlockHighlightRender;
import polar.ru.api.utils.render.BlockRenderSettings;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class SelfTrap extends Module {
   public static final SelfTrap INSTANCE = new SelfTrap();
   private final FloatSetting range = new FloatSetting("Range", 5.5F, 2.0F, 8.0F, 0.1F);
   private final FloatSetting blocksPerTick = new FloatSetting("Blocks Per Tick", 8.0F, 1.0F, 8.0F, 1.0F);
   private final BooleanSetting instantMode = new BooleanSetting("Instant", false);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private final BlockRenderSettings blockRender = new BlockRenderSettings();
   private final BlockSelectSetting blocks = new BlockSelectSetting("Block Filter", "minecraft:obsidian");
   private class_3965 pendingHit = null;
   private Integer scheduledSlot = null;
   private int rotationWaitTicks = 0;
   private int savedPrevSlot = -1;
   private class_2338 pendingPlacePos = null;
   private int lastPlaceTick = -1000;
   private class_2338 targetBase = null;
   private class_2350 roofPreferredFace = class_2350.field_11033;
   private boolean hasJumpedForRoof = false;
   private int ticksSinceRoofStart = 0;
   private static final long RENDER_FADE_MS = 1200L;
   private static final int MAX_HIGHLIGHTS = 128;
   private final List<BlockHighlightRender.Highlight> placedBlocks = new ArrayList<>();
   private final ModeSetting switchMode = new ModeSetting("Switch Mode", "Silent", "Normal", "Silent");

   private SelfTrap() {
      super("SelfTrap", "Wraps yourself in blocks", Module.ModuleCategory.COMBAT);
      SlotGate.reg(1, this.switchMode);
      this.addSettings(
         this.range,
         this.blocksPerTick,
         this.instantMode,
         this.blocks,
         this.swing,
         this.blockRender.enabled,
         this.blockRender.mode,
         this.blockRender.outlineFade,
         this.switchMode
      );
   }

   private boolean isAllowedBlockItem(class_1792 item) {
      if (item instanceof class_1747 blockItem) {
         class_2248 block = blockItem.method_7711();
         if (!this.blocks.allows(block)) {
            return false;
         } else {
            return this.blocks.isEmpty() ? isAllowedAnyBlock(block) : true;
         }
      } else {
         return false;
      }
   }

   private static boolean isAllowedAnyBlock(class_2248 block) {
      return !(block instanceof class_2237) && !(block instanceof class_2530);
   }

   @Override
   public void onEnable() {
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.rotationWaitTicks = 0;
      this.savedPrevSlot = -1;
      this.pendingPlacePos = null;
      this.lastPlaceTick = mc.field_1724 != null ? mc.field_1724.field_6012 : -1000;
      this.targetBase = null;
      this.roofPreferredFace = class_2350.field_11033;
      this.hasJumpedForRoof = false;
      this.ticksSinceRoofStart = 0;
      this.placedBlocks.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      SlotGate.release(QClient.mc, 1);
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.rotationWaitTicks = 0;
      this.savedPrevSlot = -1;
      this.pendingPlacePos = null;
      this.targetBase = null;
      this.hasJumpedForRoof = false;
      this.ticksSinceRoofStart = 0;
      this.lastPlaceTick = -1000;
      this.placedBlocks.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      SlotGate.tick(QClient.mc, 1);
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.rotationWaitTicks > 0) {
            this.rotationWaitTicks--;
         }

         if (!this.instantMode.isState() && this.pendingHit != null && this.rotationWaitTicks <= 0) {
            this.executePendingPlacement();
         } else {
            class_1309 self = mc.field_1724;
            if (this.targetBase == null) {
               this.targetBase = self.method_24515();
               this.hasJumpedForRoof = false;
               this.ticksSinceRoofStart = 0;
               this.updateRoofPreferredFace();
            } else {
               class_243 baseCenter = class_243.method_24953(this.targetBase);
               class_243 pos = self.method_19538();
               double dx = pos.field_1352 - baseCenter.field_1352;
               double dz = pos.field_1350 - baseCenter.field_1350;
               if (dx * dx + dz * dz > 1.0) {
                  class_2338 nb = self.method_24515();
                  this.targetBase = new class_2338(nb.method_10263(), this.targetBase.method_10264(), nb.method_10260());
                  this.hasJumpedForRoof = false;
                  this.ticksSinceRoofStart = 0;
                  this.updateRoofPreferredFace();
               }
            }

            if (this.hasJumpedForRoof) {
               this.ticksSinceRoofStart++;
            }

            Integer blockSlot = this.findBlockHotbarSlot();
            if (blockSlot != null) {
               int prevSlot = mc.field_1724.method_31548().field_7545;
               if (this.instantMode.isState()) {
                  this.handleInstantMode(self, blockSlot, prevSlot);
               } else {
                  for (class_2338 blockPos : this.getBlockPositionsToPlace(self)) {
                     class_243 checkVec = class_243.method_24954(blockPos);
                     if (!(mc.field_1724.method_5707(checkVec) > this.range.get() * this.range.get()) && mc.field_1687.method_8320(blockPos).method_26215()) {
                        class_3965 bhr = this.tryBuildPlacementHit(blockPos);
                        if (bhr != null) {
                           class_243 faceAim = this.faceCenter(bhr.method_17777(), bhr.method_17780());
                           Rotation angle = RotationUtils.fromVec3d(faceAim.method_1020(mc.field_1724.method_33571()));
                           RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
                           SlotGate.write(mc.field_1724.method_31548(), blockSlot, 1);
                           this.pendingHit = bhr;
                           this.pendingPlacePos = blockPos;
                           this.scheduledSlot = blockSlot;
                           this.savedPrevSlot = prevSlot;
                           this.rotationWaitTicks = 0;
                           this.executePendingPlacement();
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void executePendingPlacement() {
      if (this.pendingHit != null) {
         class_2338 checkPos = this.pendingPlacePos != null ? this.pendingPlacePos : this.pendingHit.method_17777();
         if (mc.field_1687.method_8320(checkPos).method_26215()) {
            if (this.scheduledSlot != null) {
               boolean validSlot = this.isAllowedBlockItem(mc.field_1724.method_31548().method_5438(this.scheduledSlot).method_7909());
               if (!validSlot) {
                  Integer newSlot = this.findBlockHotbarSlot();
                  if (newSlot == null) {
                     this.resetPending();
                     return;
                  }

                  this.scheduledSlot = newSlot;
               }

               if (mc.field_1724.method_31548().field_7545 != this.scheduledSlot) {
                  SlotGate.write(mc.field_1724.method_31548(), this.scheduledSlot, 1);
               }
            }

            class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, this.pendingHit);
            if (this.swing.isState() && result.method_23665()) {
               mc.field_1724.method_6104(class_1268.field_5808);
            }

            if (result.method_23665()) {
               this.lastPlaceTick = mc.field_1724 != null ? mc.field_1724.field_6012 : this.lastPlaceTick;
               if (this.blockRender.isEnabled() && this.pendingPlacePos != null) {
                  this.addPlacedBlock(this.pendingPlacePos);
               }
            }

            if (this.savedPrevSlot != -1 && this.savedPrevSlot != mc.field_1724.method_31548().field_7545) {
               SlotGate.write(mc.field_1724.method_31548(), this.savedPrevSlot, 1);
            }
         }

         this.resetPending();
      }
   }

   private void resetPending() {
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.savedPrevSlot = -1;
      this.pendingPlacePos = null;
   }

   private void handleInstantMode(class_1309 self, int blockSlot, int prevSlot) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         int cap = Math.max(1, Math.round(this.blocksPerTick.get()));
         int placedCount = 0;
         double maxRangeSq = this.range.get() * this.range.get();
         boolean validSlot = this.isAllowedBlockItem(mc.field_1724.method_31548().method_5438(blockSlot).method_7909());
         if (!validSlot) {
            Integer newSlot = this.findBlockHotbarSlot();
            if (newSlot == null) {
               return;
            }

            blockSlot = newSlot;
         }

         SlotGate.write(mc.field_1724.method_31548(), blockSlot, 1);

         for (class_2338 blockPos : this.getBlockPositionsToPlace(self)) {
            if (placedCount >= cap) {
               break;
            }

            class_243 checkVec = class_243.method_24954(blockPos);
            if (!(mc.field_1724.method_5707(checkVec) > maxRangeSq) && mc.field_1687.method_8320(blockPos).method_26215()) {
               class_3965 bhr = this.tryBuildPlacementHit(blockPos);
               if (bhr != null) {
                  class_243 faceAim = this.faceCenter(bhr.method_17777(), bhr.method_17780());
                  Rotation angle = RotationUtils.fromVec3d(faceAim.method_1020(mc.field_1724.method_33571()));
                  RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 2, false);
                  class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, bhr);
                  if (this.swing.isState() && result.method_23665()) {
                     mc.field_1724.method_6104(class_1268.field_5808);
                  }

                  if (result.method_23665()) {
                     placedCount++;
                     if (this.blockRender.isEnabled()) {
                        this.addPlacedBlock(blockPos);
                     }
                  }
               }
            }
         }

         if (placedCount > 0) {
            this.lastPlaceTick = mc.field_1724 != null ? mc.field_1724.field_6012 : this.lastPlaceTick;
         }

         if (prevSlot != mc.field_1724.method_31548().field_7545) {
            SlotGate.write(mc.field_1724.method_31548(), prevSlot, 1);
         }
      }
   }

   private void addPlacedBlock(class_2338 pos) {
      BlockHighlightRender.add(this.placedBlocks, pos, 128);
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.blockRender.isEnabled() && !this.placedBlocks.isEmpty()) {
         long now = System.currentTimeMillis();
         BlockHighlightRender.prune(this.placedBlocks, now, this.blockRender.durationMs());
         if (!this.placedBlocks.isEmpty()) {
            BlockHighlightRender.draw(
               event.getMatrices(),
               this.placedBlocks,
               BlockHighlightRender.themeColor(),
               now,
               this.blockRender.mode.getCurrent(),
               this.blockRender.durationMs()
            );
         }
      }
   }

   private class_243 faceCenter(class_2338 neighbor, class_2350 face) {
      class_243 center = class_243.method_24953(neighbor);
      class_243 offset = new class_243(face.method_10148(), face.method_10164(), face.method_10165()).method_1021(0.499);
      return center.method_1019(offset);
   }

   private static boolean isUnsafeSupportBlock(class_2680 state) {
      class_2248 block = state.method_26204();
      return block instanceof class_2269
         || block instanceof class_2231
         || block instanceof class_2323
         || block instanceof class_2533
         || block instanceof class_2349
         || block instanceof class_2530
         || block instanceof class_2428
         || block instanceof class_2462
         || block instanceof class_2286
         || block instanceof class_2309
         || block instanceof class_2328
         || block instanceof class_2387
         || block instanceof class_2244
         || block instanceof class_3709
         || block instanceof class_2272
         || block instanceof class_2288
         || block instanceof class_2515
         || block instanceof class_2281
         || block instanceof class_3708
         || block instanceof class_2377
         || block instanceof class_2315
         || block instanceof class_2325
         || block instanceof class_3865
         || block instanceof class_2260
         || block instanceof class_2480
         || block instanceof class_2199;
   }

   private class_3965 tryBuildPlacementHit(class_2338 target) {
      boolean isRoof = this.targetBase != null && target.method_10264() - this.targetBase.method_10264() >= 2;
      class_2350[] order;
      if (isRoof) {
         if (this.hasJumpedForRoof) {
            order = new class_2350[]{
               class_2350.field_11036, this.roofPreferredFace, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034
            };
         } else {
            order = new class_2350[]{
               this.roofPreferredFace, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036
            };
         }
      } else {
         order = new class_2350[]{
            class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036, class_2350.field_11033
         };
      }

      class_243 eye = mc.field_1724.method_33571();

      for (class_2350 face : order) {
         class_2338 neighbor = target.method_10093(face.method_10153());
         if (!mc.field_1687.method_8320(neighbor).method_26215()
            && !isUnsafeSupportBlock(mc.field_1687.method_8320(neighbor))
            && this.isPositionPlaceVisible(neighbor, face, eye)) {
            class_243 hit = this.faceCenter(neighbor, face);
            return new class_3965(hit, face, neighbor, false);
         }
      }

      return null;
   }

   private boolean isPositionPlaceVisible(class_2338 neighbor, class_2350 face, class_243 eye) {
      double eps = 0.0311;

      return switch (face) {
         case field_11043 -> eye.field_1350 <= neighbor.method_10260() + eps;
         case field_11035 -> eye.field_1350 >= neighbor.method_10260() + 1.0 - eps;
         case field_11034 -> eye.field_1352 >= neighbor.method_10263() + 1.0 - eps;
         case field_11039 -> eye.field_1352 <= neighbor.method_10263() + eps;
         case field_11036 -> eye.field_1351 >= neighbor.method_10264() + 1.0 - eps;
         case field_11033 -> eye.field_1351 <= neighbor.method_10264() + eps;
         default -> throw new MatchException(null, null);
      };
   }

   private void updateRoofPreferredFace() {
      if (mc.field_1724 != null && this.targetBase != null) {
         class_243 eye = mc.field_1724.method_33571();
         class_243 baseCenter = class_243.method_24953(this.targetBase);
         double dx = eye.field_1352 - baseCenter.field_1352;
         double dz = eye.field_1350 - baseCenter.field_1350;
         this.roofPreferredFace = Math.abs(dx) > Math.abs(dz)
            ? (dx > 0.0 ? class_2350.field_11034 : class_2350.field_11039)
            : (dz > 0.0 ? class_2350.field_11035 : class_2350.field_11043);
      }
   }

   private List<class_2338> getBlockPositionsToPlace(class_1309 entity) {
      List<class_2338> surroundBlocks = new ArrayList<>();
      List<class_2338> playerBlocks = this.getPlayerBlocks(entity);

      for (class_2338 pos : playerBlocks) {
         for (class_2350 dir : class_2350.values()) {
            if (dir.method_10166().method_10179()) {
               class_2338 pos1 = pos.method_10093(dir);
               if (!surroundBlocks.contains(pos1) && !playerBlocks.contains(pos1)) {
                  surroundBlocks.add(pos1);
                  surroundBlocks.add(pos1.method_10084());
               }
            }
         }
      }

      int minX = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxZ = Integer.MIN_VALUE;
      int baseY = Integer.MAX_VALUE;

      for (class_2338 pos : playerBlocks) {
         minX = Math.min(minX, pos.method_10263());
         maxX = Math.max(maxX, pos.method_10263());
         minZ = Math.min(minZ, pos.method_10260());
         maxZ = Math.max(maxZ, pos.method_10260());
         baseY = Math.min(baseY, pos.method_10264());
      }

      int centerX = (minX + maxX) / 2;
      int centerZ = (minZ + maxZ) / 2;
      int helperX = centerX;
      int helperZ = centerZ;
      if (mc.field_1724 != null) {
         double dx = centerX + 0.5 - mc.field_1724.method_23317();
         double dz = centerZ + 0.5 - mc.field_1724.method_23321();
         if (Math.abs(dx) > Math.abs(dz)) {
            helperX = dx > 0.0 ? maxX + 1 : minX - 1;
         } else {
            helperZ = dz > 0.0 ? maxZ + 1 : minZ - 1;
         }
      } else {
         helperZ = minZ - 1;
      }

      class_2338 helper = new class_2338(helperX, baseY + 2, helperZ);
      class_2338 topAboveHead = new class_2338(centerX, baseY + 2, centerZ);
      surroundBlocks.add(helper);
      surroundBlocks.add(topAboveHead);

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            if (x != centerX || z != centerZ) {
               surroundBlocks.add(new class_2338(x, baseY + 2, z));
            }
         }
      }

      return surroundBlocks;
   }

   private List<class_2338> getPlayerBlocks(class_1309 entity) {
      List<class_2338> playerBlocks = new ArrayList<>();
      class_238 box = entity.method_5829();
      class_2338.method_29715(box).forEach(pos -> {
         class_2338 immutable = pos.method_10062();
         if (!playerBlocks.contains(immutable)) {
            playerBlocks.add(immutable);
         }
      });
      return playerBlocks;
   }

   private Integer findBlockHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         if (this.isAllowedBlockItem(mc.field_1724.method_31548().method_5438(i).method_7909())) {
            return i;
         }
      }

      return null;
   }
}
