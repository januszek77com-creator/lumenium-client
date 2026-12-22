package polar.ru.client.modules.impl.extra;

import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1802;
import net.minecraft.class_2199;
import net.minecraft.class_2231;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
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
import net.minecraft.class_2868;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_3865;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class CrystalAura extends Module {
   public static final CrystalAura INSTANCE = new CrystalAura();
   private final BooleanSetting place = new BooleanSetting("Place", true);
   private final BooleanSetting attack = new BooleanSetting("Break", true);
   private final BooleanSetting placeObsidian = new BooleanSetting("Place Obsidian", true);
   private final FloatSetting placeRange = new FloatSetting("Place Range", 5.0F, 2.0F, 8.0F, 0.1F);
   private final FloatSetting breakRange = new FloatSetting("Break Range", 5.0F, 2.0F, 8.0F, 0.1F);
   private final FloatSetting minSelfDist = new FloatSetting("Min Self Dist", 3.0F, 0.0F, 6.0F, 0.5F);
   private final FloatSetting placeDelay = new FloatSetting("Place Delay", 5.0F, 0.0F, 40.0F, 1.0F);
   private final FloatSetting breakDelay = new FloatSetting("Break Delay", 5.0F, 0.0F, 40.0F, 1.0F);
   private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true);
   private final BooleanSetting silentRotation = new BooleanSetting("Silent Rotation", true);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private int placeTickCounter = 0;
   private int breakTickCounter = 0;
   private int savedSlot = -1;
   private class_2338 lastObsidianPos = null;
   private int lastObsidianTick = -100;
   private int tickCounter = 0;
   private class_243 crystalAim = null;
   private class_243 obsidianAim = null;

   public CrystalAura() {
      super(
         "CrystalAura",
         "When the enemy stands one block higher than you: places obsidian under him, then spams end crystals - places and detonates them to kill him",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(
         this.place,
         this.attack,
         this.placeObsidian,
         this.placeRange,
         this.breakRange,
         this.minSelfDist,
         this.placeDelay,
         this.breakDelay,
         this.autoSwitch,
         this.silentRotation,
         this.swing
      );
   }

   @Override
   public void onEnable() {
      this.placeTickCounter = 0;
      this.breakTickCounter = 0;
      this.lastObsidianPos = null;
      this.lastObsidianTick = -100;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.restoreSlot();
      super.onDisable();
   }

   private void restoreSlot() {
      if (this.savedSlot != -1 && mc.field_1724 != null) {
         mc.field_1724.method_31548().field_7545 = this.savedSlot;
      }

      this.savedSlot = -1;
   }

   private int findCrystalSlot() {
      for (int var1 = 0; var1 < 9; var1++) {
         if (mc.field_1724.method_31548().method_5438(var1).method_7909() == class_1802.field_8301) {
            return var1;
         }
      }

      return -1;
   }

   private int findObsidianSlot() {
      for (int var1 = 0; var1 < 9; var1++) {
         if (mc.field_1724.method_31548().method_5438(var1).method_7909() instanceof class_1747 var3 && var3.method_7711() == class_2246.field_10540) {
            return var1;
         }
      }

      return -1;
   }

   private class_1309 findTarget(float var1) {
      class_1657 var2 = null;
      double var3 = var1 * var1;

      for (Object var6 : mc.field_1687.method_18456()) {
         class_1657 var7 = (class_1657)var6;
         if (var7 != mc.field_1724
            && !var7.method_7325()
            && var7.method_5805()
            && !polar.INSTANCE.friendStorage.isFriend(var7.method_5477().getString())
            && !GhostRenderUtils.isGhostEntity(var7)) {
            double var8 = var7.method_5858(mc.field_1724);
            if (var8 < var3) {
               var3 = var8;
               var2 = var7;
            }
         }
      }

      return var2;
   }

   private void rotateTo(class_243 var1) {
      Rotation var2 = RotationUtils.fromVec3d(var1.method_1020(mc.field_1724.method_33571()));
      if (this.silentRotation.isState()) {
         RotationStorage.update(var2, 360.0F, 360.0F, 360.0F, 360.0F, 0, 2, false);
      } else {
         mc.field_1724.method_36456(var2.getYaw());
         mc.field_1724.method_36457(var2.getPitch());
      }
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      class_1309 var2 = this.findTarget(this.placeRange.get());
      if (var2 != null) {
         double var3 = var2.method_23318() - mc.field_1724.method_23318();
         if (!(var3 < 0.5) && !(var3 > 1.6)) {
            if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && !mc.field_1724.method_29504() && !mc.field_1724.method_7325()) {
               this.tickCounter++;
               if (this.attack.isState()) {
                  if (this.breakTickCounter >= Math.max(0, Math.round(this.breakDelay.get()))) {
                     this.handleBreak();
                  } else {
                     this.breakTickCounter++;
                  }
               }

               if (this.place.isState()) {
                  if (this.placeTickCounter >= Math.max(0, Math.round(this.placeDelay.get()))) {
                     this.handlePlace();
                  } else {
                     this.placeTickCounter++;
                  }
               }
            }

            return;
         }
      }
   }

   private static double distSqToBox(class_243 var0, class_238 var1) {
      double var2 = Math.max(var1.field_1323, Math.min(var0.field_1352, var1.field_1320));
      double var4 = Math.max(var1.field_1322, Math.min(var0.field_1351, var1.field_1325));
      double var6 = Math.max(var1.field_1321, Math.min(var0.field_1350, var1.field_1324));
      double var8 = var0.field_1352 - var2;
      double var10 = var0.field_1351 - var4;
      double var12 = var0.field_1350 - var6;
      return var8 * var8 + var10 * var10 + var12 * var12;
   }

   private void handleBreak() {
      float var1 = this.breakRange.get();
      class_238 var2 = mc.field_1724.method_5829().method_1014(var1);
      class_1309 var3 = this.findTarget(var1 + 2.0F);
      class_1511 var4 = null;
      double var5 = Double.MAX_VALUE;
      double var7 = this.minSelfDist.get() * this.minSelfDist.get();
      class_243 var9 = mc.field_1724.method_33571();
      double var10 = (double)var1 * var1;

      for (Object var13 : mc.field_1687.method_8390(class_1511.class, var2, var0 -> ((class_1297)var0).method_5805())) {
         class_1511 var14 = (class_1511)var13;
         double var15 = var14.method_5858(mc.field_1724);
         if (var15 > var7 && distSqToBox(var9, var14.method_5829()) <= var10) {
            double var17 = var3 != null ? var14.method_5858(var3) : var15;
            if (var17 < var5) {
               var5 = var17;
               var4 = var14;
            }
         }
      }

      if (var4 != null) {
         this.rotateTo(var4.method_19538().method_1031(0.0, var4.method_17682() * 0.5, 0.0));
         mc.field_1761.method_2918(mc.field_1724, var4);
         if (this.swing.isState()) {
            mc.field_1724.method_6104(class_1268.field_5808);
         }

         this.breakTickCounter = 0;
      }
   }

   private static boolean isUnsafeSupportBlock(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      return var1 instanceof class_2231
         || var1 instanceof class_2199
         || var1 instanceof class_3708
         || var1 instanceof class_2244
         || var1 instanceof class_3709
         || var1 instanceof class_2260
         || var1 instanceof class_2269
         || var1 instanceof class_2272
         || var1 instanceof class_2281
         || var1 instanceof class_2288
         || var1 instanceof class_2286
         || var1 instanceof class_2309
         || var1 instanceof class_2315
         || var1 instanceof class_2323
         || var1 instanceof class_2328
         || var1 instanceof class_2325
         || var1 instanceof class_2349
         || var1 instanceof class_3865
         || var1 instanceof class_2377
         || var1 instanceof class_2387
         || var1 instanceof class_2428
         || var1 instanceof class_2462
         || var1 instanceof class_2480
         || var1 instanceof class_2515
         || var1 instanceof class_2530
         || var1 instanceof class_2533;
   }

   private class_2338 feetPos(class_1309 var1) {
      return class_2338.method_49637(var1.method_23317(), var1.method_23318() + 0.001, var1.method_23321());
   }

   private boolean isBase(class_2680 var1) {
      return var1.method_26204() == class_2246.field_10540 || var1.method_26204() == class_2246.field_9987;
   }

   private boolean anyEntityIn(class_2338 var1, int var2, boolean var3) {
      class_238 var4 = new class_238(
         var1.method_10263(), var1.method_10264(), var1.method_10260(), var1.method_10263() + 1, var1.method_10264() + var2, var1.method_10260() + 1
      );

      for (Object var6 : mc.field_1687.method_8335(null, var4)) {
         class_1297 var7 = (class_1297)var6;
         if (var7.method_5805() && (!var3 || var7 instanceof class_1309)) {
            return true;
         }
      }

      return false;
   }

   private class_243[] aimPoints(class_2338 var1) {
      class_243 var2 = class_243.method_24953(var1);
      return new class_243[]{
         var2.method_1031(0.0, 0.499, 0.0),
         var2.method_1031(0.3, 0.499, 0.3),
         var2.method_1031(-0.3, 0.499, 0.3),
         var2.method_1031(0.3, 0.499, -0.3),
         var2.method_1031(-0.3, 0.499, -0.3),
         var2.method_1031(0.499, 0.0, 0.0),
         var2.method_1031(-0.499, 0.0, 0.0),
         var2.method_1031(0.0, 0.0, 0.499),
         var2.method_1031(0.0, 0.0, -0.499),
         var2.method_1031(0.0, -0.499, 0.0)
      };
   }

   private class_3965 rayTo(class_243 var1, class_2338 var2, double var3) {
      class_243 var5 = mc.field_1724.method_33571();
      class_3965 var6 = mc.field_1687.method_17742(new class_3959(var5, var1, class_3960.field_17559, class_242.field_1348, mc.field_1724));
      return var6 != null && var6.method_17783() == class_240.field_1332 && var6.method_17777().equals(var2) && var5.method_1025(var6.method_17784()) <= var3
         ? var6
         : null;
   }

   private class_3965 crystalHit(class_2338 var1, double var2) {
      for (class_243 var7 : this.aimPoints(var1)) {
         class_3965 var8 = this.rayTo(var7, var1, var2);
         if (var8 != null) {
            this.crystalAim = var7;
            return var8;
         }
      }

      return null;
   }

   private class_3965 obsidianHit(class_2338 var1, double var2) {
      class_2350[] var4 = new class_2350[]{
         class_2350.field_11036, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11033
      };

      for (class_2350 var8 : var4) {
         class_2338 var9 = var1.method_10093(var8.method_10153());
         class_2680 var10 = mc.field_1687.method_8320(var9);
         if (!var10.method_26215() && !var10.method_45474() && !isUnsafeSupportBlock(var10) && !var10.method_26220(mc.field_1687, var9).method_1110()) {
            class_243 var11 = class_243.method_24953(var9);
            class_243 var12 = var11.method_1019(new class_243(var8.method_10148(), var8.method_10164(), var8.method_10165()).method_1021(0.499));
            class_3965 var13 = this.rayTo(var12, var9, var2);
            if (var13 != null && var13.method_17780() == var8) {
               this.obsidianAim = var12;
               return var13;
            }
         }
      }

      return null;
   }

   private void handlePlace() {
      class_1309 var1 = this.findTarget(this.placeRange.get() + 2.0F);
      if (var1 != null) {
         int var2 = this.findCrystalSlot();
         int var3 = this.placeObsidian.isState() ? this.findObsidianSlot() : -1;
         if (var2 != -1 || var3 != -1) {
            float var4 = Math.min(this.placeRange.get(), 4.4F);
            double var5 = (double)var4 * var4;
            double var7 = (double)this.minSelfDist.get() * this.minSelfDist.get();
            class_2338 var9 = this.feetPos(var1);
            class_243 var10 = mc.field_1724.method_33571();
            ArrayList var11 = new ArrayList();
            ArrayList var12 = new ArrayList();

            for (int var13 = -2; var13 <= 0; var13++) {
               for (int var14 = -4; var14 <= 4; var14++) {
                  for (int var15 = -4; var15 <= 4; var15++) {
                     class_2338 var16 = var9.method_10069(var14, var13, var15);
                     class_2338 var17 = var16.method_10084();
                     if (mc.field_1687.method_8320(var17).method_26215()
                        && mc.field_1687.method_8320(var17.method_10084()).method_26215()
                        && !(mc.field_1724.method_19538().method_1025(class_243.method_24953(var17)) < var7)
                        && !(var10.method_1025(class_243.method_24953(var16)) > var5 + 2.0)
                        && !this.anyEntityIn(var17, 2, true)) {
                        class_2680 var18 = mc.field_1687.method_8320(var16);
                        if (this.isBase(var18)) {
                           var11.add(var16);
                        } else if (var18.method_45474() && !this.anyEntityIn(var16, 1, false)) {
                           var12.add(var16);
                        }
                     }
                  }
               }
            }

            Comparator<class_2338> var20 = Comparator.<class_2338>comparingDouble(var1x -> var1.method_5707(class_243.method_24953(var1x.method_10084())));
            var11.sort(var20);
            var12.sort(var20);
            if (var2 != -1) {
               for (class_2338 var23 : (Iterable<class_2338>)var11) {
                  class_3965 var25 = this.crystalHit(var23, var5);
                  if (var25 != null) {
                     this.rotateTo(this.crystalAim);
                     this.useSlot(var2);
                     class_3965 var27 = new class_3965(var25.method_17784(), var25.method_17780(), var23, false);
                     class_1269 var29 = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, var27);
                     if (this.swing.isState() && var29.method_23665()) {
                        mc.field_1724.method_6104(class_1268.field_5808);
                     }

                     this.restoreSlot();
                     this.placeTickCounter = 0;
                     return;
                  }
               }
            }

            if (var3 != -1 && !var12.isEmpty()) {
               int var22 = 0;

               for (class_2338 var26 : (Iterable<class_2338>)var12) {
                  if (++var22 > 12) {
                     break;
                  }

                  if (!var26.equals(this.lastObsidianPos) || this.tickCounter - this.lastObsidianTick >= 4) {
                     class_3965 var28 = this.obsidianHit(var26, var5);
                     if (var28 != null) {
                        this.rotateTo(this.obsidianAim);
                        this.useSlot(var3);
                        class_3965 var30 = new class_3965(var28.method_17784(), var28.method_17780(), var28.method_17777(), false);
                        class_1269 var19 = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, var30);
                        if (this.swing.isState() && var19.method_23665()) {
                           mc.field_1724.method_6104(class_1268.field_5808);
                        }

                        this.restoreSlot();
                        this.lastObsidianPos = var26;
                        this.lastObsidianTick = this.tickCounter;
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private void useSlot(int var1) {
      int var2 = mc.field_1724.method_31548().field_7545;
      if (this.autoSwitch.isState() && var2 != var1) {
         mc.field_1724.method_31548().field_7545 = var1;
         mc.field_1724.field_3944.method_52787(new class_2868(var1));
         this.savedSlot = var2;
      } else {
         this.savedSlot = -1;
      }
   }
}
