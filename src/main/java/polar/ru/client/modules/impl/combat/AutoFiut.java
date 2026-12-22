package polar.ru.client.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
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
import net.minecraft.class_2387;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2480;
import net.minecraft.class_2515;
import net.minecraft.class_2530;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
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

public final class AutoFiut extends Module {
   public static final AutoFiut INSTANCE = new AutoFiut();
   private static final long RENDER_FADE_MS = 1200L;
   private static final int MAX_HIGHLIGHTS = 128;
   private static final float[] FILL_RGBA = new float[4];
   private static final float[] LINE_RGBA = new float[4];
   private final BlockSelectSetting blocks = new BlockSelectSetting("Block Filter", "minecraft:dirt");
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private final BooleanSetting rebuild = new BooleanSetting("Rebuild", true);
   private final BlockRenderSettings blockRender = new BlockRenderSettings();
   private final FloatSetting blocksPerTick = new FloatSetting("Blocks Per Tick", 1.0F, 1.0F, 5.0F, 1.0F);
   private final List<BlockHighlightRender.Highlight> placedBlocks = new ArrayList<>();
   private class_2338[] shape;
   private boolean done;
   private final ModeSetting switchMode = new ModeSetting("Switch Mode", "Silent", "Normal", "Silent");

   private AutoFiut() {
      super("Auto Fiut", "Builds the fiut structure next to you", Module.ModuleCategory.COMBAT);
      SlotGate.reg(2, this.switchMode);
      this.addSettings(
         this.blocks,
         this.swing,
         this.rebuild,
         this.blockRender.enabled,
         this.blockRender.mode,
         this.blockRender.outlineFade,
         this.blocksPerTick,
         this.switchMode
      );
   }

   @Override
   public void onEnable() {
      this.placedBlocks.clear();
      this.shape = null;
      this.done = false;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      SlotGate.release(QClient.mc, 2);
      this.placedBlocks.clear();
      this.shape = null;
      this.done = false;
      super.onDisable();
   }

   private boolean isAllowedAnyBlock(class_2248 arg) {
      return !(arg instanceof class_2237) && !(arg instanceof class_2530);
   }

   private boolean isValidBlockItem(class_1792 arg) {
      return !this.blocks.isEmpty()
         ? arg instanceof class_1747 var3 && this.blocks.allows(var3.method_7711())
         : arg instanceof class_1747 var2 && this.isAllowedAnyBlock(var2.method_7711());
   }

   @EventLink
   public void onUpdate(EventUpdate eventUpdate) {
      SlotGate.tick(QClient.mc, 2);

      try {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            if (this.shape == null) {
               this.shape = this.computeShape();
               this.done = false;
            }

            if (this.shape != null && (!this.done || this.rebuild.isState())) {
               Integer var2 = this.findBlockHotbarSlot();
               if (var2 != null) {
                  int var3 = (int)this.blocksPerTick.get();
                  int var4 = 0;
                  int var5 = mc.field_1724.method_31548().field_7545;

                  for (class_2338 var9 : this.shape) {
                     if (var4 >= var3) {
                        break;
                     }

                     class_243 var10 = class_243.method_24954(var9);
                     if (mc.field_1724.method_5707(var10) <= 25.0 && mc.field_1687.method_8320(var9).method_26215()) {
                        class_3965 var11 = this.tryBuildPlacementHit(var9);
                        if (var11 != null) {
                           class_243 var12 = this.faceCenter(var11.method_17777(), var11.method_17780());
                           Rotation var13 = RotationUtils.fromVec3d(var12.method_1020(mc.field_1724.method_33571()));
                           RotationStorage.update(var13, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
                           SlotGate.write(mc.field_1724.method_31548(), var2, 2);
                           class_1269 var14 = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, var11);
                           if (var14.method_23665()) {
                              if (this.swing.isState()) {
                                 mc.field_1724.method_6104(class_1268.field_5808);
                              }

                              var4++;
                              if (this.blockRender.isEnabled()) {
                                 this.addPlacedBlock(var9);
                              }
                           }

                           SlotGate.write(mc.field_1724.method_31548(), var5, 2);
                        }
                     }
                  }

                  if (!this.rebuild.isState() && this.allFilled()) {
                     this.done = true;
                  }
               }
            }
         }
      } catch (Throwable var15) {
      }
   }

   private class_2338[] computeShape() {
      class_2338 var1 = mc.field_1724.method_24515();
      float var2 = mc.field_1724.field_6241;
      float var3 = var2 * (float) (Math.PI / 180.0);
      float var4 = -class_3532.method_15374(var3);
      float var5 = class_3532.method_15362(var3);
      int var6;
      int var7;
      if (Math.abs(var4) >= Math.abs(var5)) {
         var6 = var4 >= 0.0F ? 1 : -1;
         var7 = 0;
      } else {
         var6 = 0;
         var7 = var5 >= 0.0F ? 1 : -1;
      }

      int var8 = -var7;
      class_2338 var10 = var1.method_10069(var6, 0, var7);
      class_2338 var11 = var10.method_10069(var8, 0, var6);
      class_2338 var12 = var10.method_10069(-var8, 0, -var6);
      class_2338 var13 = var10.method_10069(0, 1, 0);
      class_2338 var14 = var10.method_10069(0, 2, 0);
      return new class_2338[]{var10, var11, var12, var13, var14};
   }

   private boolean allFilled() {
      if (this.shape == null) {
         return true;
      }

      for (class_2338 var4 : this.shape) {
         if (mc.field_1687.method_8320(var4).method_26215()) {
            return false;
         }
      }

      return true;
   }

   private class_3965 tryBuildPlacementHit(class_2338 arg) {
      class_2350[] var2 = new class_2350[]{
         class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036, class_2350.field_11033
      };
      class_243 var3 = mc.field_1724.method_33571();

      for (class_2350 var7 : var2) {
         class_2338 var8 = arg.method_10093(var7.method_10153());
         if (!mc.field_1687.method_8320(var8).method_26215()
            && !isUnsafeSupportBlock(mc.field_1687.method_8320(var8))
            && this.isPositionPlaceVisible(var8, var7, var3)) {
            class_243 var9 = this.faceCenter(var8, var7);
            return new class_3965(var9, var7, var8, false);
         }
      }

      return null;
   }

   private boolean isPositionPlaceVisible(class_2338 arg, class_2350 arg2, class_243 arg3) {
      double var4 = 0.0311;
      if (arg2 == class_2350.field_11043) {
         return arg3.field_1350 <= arg.method_10260() + var4;
      } else if (arg2 == class_2350.field_11035) {
         return arg3.field_1350 >= arg.method_10260() + 1.0 - var4;
      } else if (arg2 == class_2350.field_11034) {
         return arg3.field_1352 >= arg.method_10263() + 1.0 - var4;
      } else if (arg2 == class_2350.field_11039) {
         return arg3.field_1352 <= arg.method_10263() + var4;
      } else if (arg2 == class_2350.field_11036) {
         return arg3.field_1351 >= arg.method_10264() + 1.0 - var4;
      } else {
         return arg2 == class_2350.field_11033 ? arg3.field_1351 <= arg.method_10264() + var4 : false;
      }
   }

   private class_243 faceCenter(class_2338 arg, class_2350 arg2) {
      class_243 var3 = class_243.method_24953(arg);
      class_243 var4 = new class_243(arg2.method_10148(), arg2.method_10164(), arg2.method_10165()).method_1021(0.499);
      return var3.method_1019(var4);
   }

   private static boolean isUnsafeSupportBlock(class_2680 arg) {
      class_2248 var1 = arg.method_26204();
      return var1 instanceof class_2269
         || var1 instanceof class_2231
         || var1 instanceof class_2323
         || var1 instanceof class_2533
         || var1 instanceof class_2349
         || var1 instanceof class_2530
         || var1 instanceof class_2428
         || var1 instanceof class_2462
         || var1 instanceof class_2286
         || var1 instanceof class_2309
         || var1 instanceof class_2328
         || var1 instanceof class_2387
         || var1 instanceof class_2244
         || var1 instanceof class_3709
         || var1 instanceof class_2272
         || var1 instanceof class_2288
         || var1 instanceof class_2515
         || var1 instanceof class_2281
         || var1 instanceof class_3708
         || var1 instanceof class_2377
         || var1 instanceof class_2315
         || var1 instanceof class_2325
         || var1 instanceof class_3865
         || var1 instanceof class_2260
         || var1 instanceof class_2480
         || var1 instanceof class_2199;
   }

   private Integer findBlockHotbarSlot() {
      for (int var1 = 0; var1 < 9; var1++) {
         if (this.isValidBlockItem(mc.field_1724.method_31548().method_5438(var1).method_7909())) {
            return var1;
         }
      }

      return null;
   }

   private void addPlacedBlock(class_2338 arg) {
      BlockHighlightRender.add(this.placedBlocks, arg, 128);
   }

   @EventLink
   public void onRender3D(Event3DRender event3DRender) {
      try {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            this.blockRender.render(event3DRender.getMatrices(), this.placedBlocks);
         }
      } catch (Throwable var3) {
      }
   }
}
