package polar.ru.client.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2199;
import net.minecraft.class_2231;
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
import net.minecraft.class_2387;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2480;
import net.minecraft.class_2515;
import net.minecraft.class_2530;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_2868;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_3865;
import net.minecraft.class_3965;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.render.BlockHighlightRender;
import polar.ru.api.utils.render.BlockRenderSettings;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class AutoWeb extends Module {
   public static final AutoWeb INSTANCE = new AutoWeb();
   private final FloatSetting range = new FloatSetting("Range", 4.0F, 2.0F, 8.0F, 0.1F);
   private final FloatSetting blocksPerTick = new FloatSetting("Blocks Per Tick", 3.0F, 1.0F, 8.0F, 1.0F);
   private final BooleanSetting instantMode = new BooleanSetting("Instant", false);
   private final BooleanSetting predictPlace = new BooleanSetting("Predict Place", true);
   private final ListSetting placements = new ListSetting(
      "Placements",
      new BooleanSetting("Legs", true),
      new BooleanSetting("Head", true),
      new BooleanSetting("Surround", true),
      new BooleanSetting("UpperSurround", true)
   );
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private final BlockRenderSettings blockRender = new BlockRenderSettings();
   private class_3965 pendingHit = null;
   private Integer scheduledSlot = null;
   private boolean slotSwitched = false;
   private int sentSlot = -1;
   private int rotationWaitTicks = 0;
   private int savedPrevSlot = -1;
   private class_2338 pendingPlacePos = null;
   private int lastPlaceTick = -1000;
   private class_2338 targetBase = null;
   private final List<BlockHighlightRender.Highlight> placedBlocks = new ArrayList<>();
   private static final long RENDER_FADE_MS = 1200L;
   private static final int MAX_HIGHLIGHTS = 128;
   private final ModeSetting switchMode = new ModeSetting("Switch Mode", "Silent", "Normal", "Silent");

   private AutoWeb() {
      super("AutoWeb", "Places cobwebs around target", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.range,
         this.blocksPerTick,
         this.instantMode,
         this.predictPlace,
         this.placements,
         this.swing,
         this.blockRender.enabled,
         this.blockRender.mode,
         this.blockRender.outlineFade,
         this.switchMode
      );
   }

   @Override
   public void onEnable() {
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.slotSwitched = false;
      this.sentSlot = -1;
      this.rotationWaitTicks = 0;
      this.savedPrevSlot = -1;
      this.pendingPlacePos = null;
      this.lastPlaceTick = mc.field_1724 != null ? mc.field_1724.field_6012 : -1000;
      this.targetBase = null;
      this.placedBlocks.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.restoreSlotReal();
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.rotationWaitTicks = 0;
      this.savedPrevSlot = -1;
      this.pendingPlacePos = null;
      this.targetBase = null;
      this.lastPlaceTick = -1000;
      this.placedBlocks.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      this.tickHook();
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.rotationWaitTicks > 0) {
            this.rotationWaitTicks--;
         }

         if (!this.instantMode.isState() && this.pendingHit != null && this.rotationWaitTicks <= 0) {
            this.executePendingPlacement();
         } else {
            class_1309 target = this.getClosestPlayer(this.range.get());
            if (target != null) {
               class_2338 idealBase = this.getTargetBase(target);
               if (this.targetBase == null || !this.targetBase.equals(idealBase)) {
                  this.targetBase = idealBase;
               }

               Integer blockSlot = this.findCobwebHotbarSlot();
               if (blockSlot != null) {
                  int prevSlot = mc.field_1724.method_31548().field_7545;
                  if (this.instantMode.isState()) {
                     this.handleInstantMode(target, blockSlot, prevSlot);
                  } else {
                     for (class_2338 blockPos : this.getBlockPositionsToPlace(target)) {
                        class_243 checkVec = class_243.method_24954(blockPos);
                        if (!(mc.field_1724.method_5707(checkVec) > this.range.get() * this.range.get()) && mc.field_1687.method_8320(blockPos).method_26215()) {
                           class_3965 bhr = this.tryBuildPlacementHit(blockPos);
                           if (bhr != null) {
                              class_243 faceAim = this.faceCenter(bhr.method_17777(), bhr.method_17780());
                              Rotation angle = RotationUtils.fromVec3d(faceAim.method_1020(mc.field_1724.method_33571()));
                              RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
                              this.setSaved(prevSlot);
                              this.resetSwitchState();
                              if (blockSlot != prevSlot) {
                                 this.switchSlot(blockSlot);
                              }

                              this.pendingHit = bhr;
                              this.pendingPlacePos = blockPos;
                              this.scheduledSlot = blockSlot;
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
   }

   private void executePendingPlacement() {
      if (this.pendingHit != null) {
         class_2338 checkPos = this.pendingPlacePos != null ? this.pendingPlacePos : this.pendingHit.method_17777();
         if (mc.field_1687.method_8320(checkPos).method_26215()) {
            if (this.scheduledSlot != null) {
               if (mc.field_1724.method_31548().method_5438(this.scheduledSlot).method_7909() != class_1802.field_8786) {
                  Integer newSlot = this.findCobwebHotbarSlot();
                  if (newSlot == null) {
                     this.restoreSlot();
                     this.resetPending();
                     return;
                  }

                  this.scheduledSlot = newSlot;
               }

               if (this.sentSlot != this.scheduledSlot && (this.sentSlot != -1 || this.scheduledSlot != this.savedPrevSlot)) {
                  this.switchSlot(this.scheduledSlot);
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

            this.restoreSlot();
         }

         this.resetPending();
      }
   }

   private void switchSlot(int slot) {
      if (slot >= 0 && mc.method_1562() != null) {
         if (mc.field_1724 != null) {
            mc.field_1724.method_31548().field_7545 = slot;
         }

         mc.method_1562().method_52787(new class_2868(slot));
         this.sentSlot = slot;
         this.slotSwitched = true;
      }
   }

   private void restoreSlotReal() {
      if (this.slotSwitched && this.savedPrevSlot >= 0) {
         if (mc.field_1724 != null && mc.field_1724.method_31548().field_7545 != this.savedPrevSlot) {
            mc.field_1724.method_31548().field_7545 = this.savedPrevSlot;
         }

         if (mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2868(this.savedPrevSlot));
         }
      }

      this.slotSwitched = false;
      this.sentSlot = -1;
      this.savedPrevSlot = -1;
   }

   private void resetPending() {
      this.pendingHit = null;
      this.scheduledSlot = null;
      this.setSaved(-1);
      this.pendingPlacePos = null;
   }

   private void handleInstantMode(class_1309 target, int blockSlot, int prevSlot) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         int cap = Math.max(1, Math.round(this.blocksPerTick.get()));
         int placedCount = 0;
         double maxRangeSq = this.range.get() * this.range.get();
         if (mc.field_1724.method_31548().method_5438(blockSlot).method_7909() != class_1802.field_8786) {
            Integer newSlot = this.findCobwebHotbarSlot();
            if (newSlot == null) {
               return;
            }

            blockSlot = newSlot;
         }

         for (class_2338 blockPos : this.getBlockPositionsToPlace(target)) {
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
                  this.beginSwitch(blockSlot, prevSlot);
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

         this.restoreSlot();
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
      class_2350[] order = new class_2350[]{
         class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036, class_2350.field_11033
      };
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

   private List<class_2338> getBlockPositionsToPlace(class_1309 entity) {
      List posList = new ArrayList();
      class_2338 base = this.targetBase != null ? this.targetBase : entity.method_24515();
      if (this.placements.is("Legs")) {
         posList.add(base);
      }

      if (this.placements.is("Head")) {
         posList.add(base.method_10084());
      }

      if (this.placements.is("Surround")) {
         posList.add(base.method_10095());
         posList.add(base.method_10072());
         posList.add(base.method_10067());
         posList.add(base.method_10078());
      }

      if (this.placements.is("UpperSurround")) {
         posList.add(base.method_10095().method_10084());
         posList.add(base.method_10072().method_10084());
         posList.add(base.method_10067().method_10084());
         posList.add(base.method_10078().method_10084());
      }

      return posList;
   }

   private class_2338 getTargetBase(class_1309 target) {
      if (this.predictPlace.isState()) {
         double dx = target.method_23317() - target.field_6014;
         double dz = target.method_23321() - target.field_5969;
         double speedSq = dx * dx + dz * dz;
         if (speedSq > 0.005) {
            class_243 motion = new class_243(dx, 0.0, dz).method_1029();
            return class_2338.method_49637(
               target.method_23317() + motion.field_1352 * 1.5, target.method_23318(), target.method_23321() + motion.field_1350 * 1.5
            );
         }
      }

      return target.method_24515();
   }

   private class_1309 getClosestPlayer(float maxRange) {
      class_1657 closest = null;
      double minSq = maxRange * maxRange;

      for (class_1657 p : mc.field_1687.method_18456()) {
         if (p != mc.field_1724
            && !p.method_7325()
            && !GhostRenderUtils.isGhostEntity(p)
            && !polar.INSTANCE.friendStorage.isFriend(p.method_5477().getString())) {
            double d = p.method_5858(mc.field_1724);
            if (d < minSq) {
               minSq = d;
               closest = p;
            }
         }
      }

      return closest;
   }

   private Integer findCobwebHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7909() == class_1802.field_8786) {
            return i;
         }
      }

      return null;
   }

   private void restoreSlot() {
      if (!this.switchMode.is("Normal")) {
         this.restoreSlotReal();
      }
   }

   private void setSaved(int var1) {
      if (!this.switchMode.is("Normal") || !this.slotSwitched || this.savedPrevSlot < 0) {
         this.savedPrevSlot = var1;
      }
   }

   private void tickHook() {
      if (this.switchMode.is("Normal") && this.slotSwitched && this.pendingHit == null) {
         if (QClient.mc.field_1724 == null) {
            this.restoreSlotReal();
            return;
         }

         if (QClient.mc.field_1724.field_6012 - this.lastPlaceTick >= 2) {
            this.restoreSlotReal();
         }
      }
   }

   private void resetSwitchState() {
      if (!this.switchMode.is("Normal") || !this.slotSwitched || this.savedPrevSlot < 0) {
         this.sentSlot = -1;
         this.slotSwitched = false;
      }
   }

   private void beginSwitch(int var1, int var2) {
      if (!this.slotSwitched || this.sentSlot != var1 || mc.field_1724 == null || mc.field_1724.method_31548().field_7545 != var1) {
         this.setSaved(var2);
         this.resetSwitchState();
         if (var1 != var2) {
            this.switchSlot(var1);
         }
      }
   }
}
