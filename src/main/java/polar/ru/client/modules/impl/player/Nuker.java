package polar.ru.client.modules.impl.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventMoveInput;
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

public final class Nuker extends Module {
   public static final Nuker INSTANCE = new Nuker();
   private final ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "Fast");
   private final FloatSetting range = new FloatSetting("Range", 4.5F, 1.0F, 6.0F, 0.1F);
   private final FloatSetting blocksPerTick = new FloatSetting("Blocks Per Tick", 1.0F, 1.0F, 4.0F, 1.0F).visible(() -> "Fast".equals(this.mode.getCurrent()));
   private final BooleanSetting flat = new BooleanSetting("Flat", false);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private final BlockRenderSettings blockRender = new BlockRenderSettings();
   private final BlockSelectSetting blocks = new BlockSelectSetting("Block Filter");
   private final List<Nuker.Candidate> candidates = new ArrayList<>();
   private final List<BlockHighlightRender.Highlight> brokenBlocks = new ArrayList<>();
   private class_2338 breakingPos = null;
   private float rangeSq = 0.0F;
   private static final long RENDER_FADE_MS = 1200L;
   private static final int MAX_HIGHLIGHTS = 128;
   private static final int MAX_CANDIDATES = 48;
   private static final Comparator<Nuker.Candidate> CANDIDATE_ORDER = Comparator.comparingDouble(Nuker.Candidate::distSq);

   private Nuker() {
      super("Nuker", "Breaks blocks around you", Module.ModuleCategory.PLAYER);
      this.addSettings(
         this.mode,
         this.range,
         this.blocksPerTick,
         this.flat,
         this.swing,
         this.blockRender.enabled,
         this.blockRender.mode,
         this.blockRender.outlineFade,
         this.blocks
      );
   }

   @EventLink
   public void onMoveInput(EventMoveInput var1) {
      if (RotationStorage.instance != null && RotationStorage.instance.isRotating()) {
         float var2 = var1.getForward();
         float var3 = var1.getStrafe();
         if (var2 != 0.0F || var3 != 0.0F) {
            float var4 = class_3532.method_15393(mc.field_1773.method_19418().method_19330());
            double var5 = class_3532.method_15338(Math.toDegrees(RotationStorage.direction(var4, var2, var3)));
            float var7 = 0.0F;
            float var8 = 0.0F;
            float var9 = Float.MAX_VALUE;

            for (float var10 = -1.0F; var10 <= 1.0F; var10++) {
               for (float var11 = -1.0F; var11 <= 1.0F; var11++) {
                  if (var10 != 0.0F || var11 != 0.0F) {
                     double var12 = class_3532.method_15338(Math.toDegrees(RotationStorage.direction(var4, var10, var11)));
                     float var14 = Math.abs(class_3532.method_15393((float)(var5 - var12)));
                     if (var14 < var9) {
                        var9 = var14;
                        var7 = var10;
                        var8 = var11;
                     }
                  }
               }
            }

            var1.setForward(var7);
            var1.setStrafe(var8);
         }
      }
   }

   @Override
   public void onEnable() {
      this.candidates.clear();
      this.brokenBlocks.clear();
      this.breakingPos = null;
      this.rangeSq = 0.0F;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      if (mc.field_1724 != null && mc.field_1761 != null && this.breakingPos != null) {
         mc.field_1761.method_2925();
      }

      this.breakingPos = null;
      this.candidates.clear();
      this.brokenBlocks.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && !mc.field_1724.method_7325()) {
         this.collectCandidates();
         if (this.candidates.isEmpty()) {
            if (this.breakingPos != null) {
               mc.field_1761.method_2925();
               this.breakingPos = null;
            }
         } else {
            class_243 var2 = mc.field_1724.method_33571();
            if ("Fast".equals(this.mode.getCurrent())) {
               this.breakFastMode(var2);
            } else {
               this.breakNormalMode(var2);
            }
         }
      }
   }

   private void breakFastMode(class_243 var1) {
      this.breakingPos = null;
      int var2 = Math.max(1, Math.round(this.blocksPerTick.get()));
      int var3 = 0;

      for (Nuker.Candidate var5 : this.candidates) {
         if (var3 >= var2) {
            break;
         }

         class_2338 var6 = var5.pos();
         class_243 var7 = class_243.method_24953(var6);
         Rotation var8 = RotationUtils.fromVec3d(var7.method_1020(var1));
         RotationStorage.update(var8, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
         mc.field_1761.method_2910(var6, this.getBreakSide(var6, var1));
         if (this.swing.isState()) {
            mc.field_1724.method_6104(class_1268.field_5808);
         }

         if (this.blockRender.isEnabled()) {
            this.addBrokenBlock(var6);
         }

         var3++;
      }
   }

   private void breakNormalMode(class_243 var1) {
      class_2338 var2 = this.candidates.get(0).pos();
      class_243 var3 = class_243.method_24953(var2);
      Rotation var4 = RotationUtils.fromVec3d(var3.method_1020(var1));
      RotationStorage.update(var4, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
      class_2350 var5 = this.getBreakSide(var2, var1);
      if (this.breakingPos == null || !this.breakingPos.equals(var2)) {
         mc.field_1761.method_2910(var2, var5);
         this.breakingPos = var2;
      }

      mc.field_1761.method_2902(var2, var5);
      if (this.swing.isState()) {
         mc.field_1724.method_6104(class_1268.field_5808);
      }

      if (this.blockRender.isEnabled()) {
         this.addBrokenBlock(var2);
      }

      if (mc.field_1687.method_8320(var2).method_26215()) {
         this.breakingPos = null;
      }
   }

   private void collectCandidates() {
      this.candidates.clear();
      this.rangeSq = this.range.get() * this.range.get();
      class_243 var1 = mc.field_1724.method_33571();
      class_2338 var2 = mc.field_1724.method_24515();
      int var3 = (int)Math.ceil(this.range.get());
      int var4 = this.flat.isState() ? mc.field_1724.method_24515().method_10264() : Integer.MIN_VALUE;

      for (class_2338 var6 : class_2338.method_10097(var2.method_10069(-var3, -var3, -var3), var2.method_10069(var3, var3, var3))) {
         if (var6.method_10264() >= var4) {
            class_2680 var7 = mc.field_1687.method_8320(var6);
            if (!var7.method_26215() && !var7.method_51176() && !(var7.method_26214(mc.field_1687, var6) < 0.0F) && !this.blocks.denies(var7.method_26204())) {
               double var8 = var1.method_1025(class_243.method_24953(var6));
               if (!(var8 > this.rangeSq)) {
                  this.candidates.add(new Nuker.Candidate(var6.method_10062(), (float)var8));
               }
            }
         }
      }

      if (this.candidates.size() > 1) {
         this.candidates.sort(CANDIDATE_ORDER);
      }

      if (this.candidates.size() > 48) {
         this.candidates.subList(48, this.candidates.size()).clear();
      }
   }

   private void addBrokenBlock(class_2338 var1) {
      BlockHighlightRender.add(this.brokenBlocks, var1, 128);
   }

   @EventLink
   public void onRender3D(Event3DRender var1) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.blockRender.isEnabled() && !this.brokenBlocks.isEmpty()) {
         long var2 = System.currentTimeMillis();
         BlockHighlightRender.prune(this.brokenBlocks, var2, this.blockRender.durationMs());
         if (!this.brokenBlocks.isEmpty()) {
            BlockHighlightRender.draw(
               var1.getMatrices(),
               this.brokenBlocks,
               BlockHighlightRender.themeColor(),
               var2,
               this.blockRender.mode.getCurrent(),
               this.blockRender.durationMs()
            );
         }
      }
   }

   private class_2350 getBreakSide(class_2338 var1, class_243 var2) {
      double var3 = var2.field_1352 - (var1.method_10263() + 0.5);
      double var5 = var2.field_1351 - (var1.method_10264() + 0.5);
      double var7 = var2.field_1350 - (var1.method_10260() + 0.5);
      double var9 = Math.abs(var3);
      double var11 = Math.abs(var5);
      double var13 = Math.abs(var7);
      if (var9 >= var11 && var9 >= var13) {
         return var3 > 0.0 ? class_2350.field_11034 : class_2350.field_11039;
      } else if (var11 >= var9 && var11 >= var13) {
         return var5 > 0.0 ? class_2350.field_11036 : class_2350.field_11033;
      } else {
         return var7 > 0.0 ? class_2350.field_11035 : class_2350.field_11043;
      }
   }

   private record Candidate(class_2338 pos, float distSq) {
   }
}
