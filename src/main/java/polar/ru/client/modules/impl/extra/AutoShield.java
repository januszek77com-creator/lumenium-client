package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class AutoShield extends Module {
   private static final double RANGE_SQ = 56.25;
   private static final int THREAT_GRACE_TICKS = 8;
   private final BooleanSetting checkRaycast = new BooleanSetting("Check Raycast", false);
   private int restoreSlot = -1;
   private boolean blocking;
   private boolean forcedUseKey;
   private boolean previousUseKey;
   private class_1657 lastThreat;
   private int lastThreatTick = Integer.MIN_VALUE;

   public AutoShield() {
      super("Auto Shield", "Blocks nearby mace players with a shield", Module.ModuleCategory.COMBAT);
      this.addSettings(this.checkRaycast);
   }

   @Override
   public void onDisable() {
      try {
         this.stopBlocking();
      } catch (Throwable var2) {
      }

      this.lastThreat = null;
      this.lastThreatTick = Integer.MIN_VALUE;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (X.ready()) {
         class_746 var2 = mc.field_1724;
         class_1657 var3 = this.findThreat(var2);
         if (var3 != null) {
            this.lastThreat = var3;
            this.lastThreatTick = var2.field_6012;
         } else if (this.lastThreat != null
            && this.lastThreat.method_5805()
            && var2.field_6012 - this.lastThreatTick <= 8
            && var2.method_5858(this.lastThreat) <= 56.25) {
            var3 = this.lastThreat;
         }

         if (var3 == null) {
            this.stopBlocking();
            this.lastThreat = null;
         } else {
            this.rotateTo(var2, var3);
            if (!isShield(var2.method_6047())) {
               int var4 = this.findShield(var2);
               if (var4 < 0) {
                  this.stopBlocking();
                  return;
               }

               if (this.restoreSlot == -1) {
                  this.restoreSlot = var2.method_31548().field_7545;
               }

               X.select(var4);
               this.beginBlocking(var2);
            }

            if (!this.forcedUseKey) {
               this.previousUseKey = mc.field_1690.field_1904.method_1434();
            }

            mc.field_1690.field_1904.method_23481(true);
            this.forcedUseKey = true;
            if (!var2.method_6115() || !isShield(var2.method_6030())) {
               this.beginBlocking(var2);
            }

            this.blocking = true;
         }
      }
   }

   private class_1657 findThreat(class_746 var1) {
      class_1657 var2 = null;
      double var3 = 56.25;

      for (class_1657 var6 : mc.field_1687.method_18456()) {
         if (var6 != var1 && var6.method_5805() && !var6.method_7325() && (isMace(var6.method_6047()) || isMace(var6.method_6079()))) {
            double var7 = var1.method_5858(var6);
            if ((!this.checkRaycast.isState() || this.isAimingAt(var6, var1)) && var7 <= var3) {
               var3 = var7;
               var2 = var6;
            }
         }
      }

      return var2;
   }

   private boolean isAimingAt(class_1657 var1, class_746 var2) {
      class_243 var3 = var1.method_33571();
      class_243 var4 = var3.method_1019(var1.method_5828(1.0F).method_1021(8.5));
      class_238 var5 = var2.method_5829().method_1014(0.65);
      return var5.method_992(var3, var4).isPresent();
   }

   private int findShield(class_746 var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (isShield(var1.method_31548().method_5438(var2))) {
            return var2;
         }
      }

      return -1;
   }

   private static boolean isShield(class_1799 var0) {
      return X.key(var0).endsWith(".shield");
   }

   private static boolean isMace(class_1799 var0) {
      return X.key(var0).endsWith(".mace");
   }

   private void beginBlocking(class_746 var1) {
      mc.field_1761.method_2919(var1, class_1268.field_5808);
   }

   private void rotateTo(class_746 var1, class_1657 var2) {
      class_243 var3 = var2.method_5829().method_1005().method_1020(var1.method_33571());
      float var4 = (float)Math.toDegrees(Math.atan2(var3.field_1350, var3.field_1352)) - 90.0F;
      float var5 = (float)(-Math.toDegrees(Math.atan2(var3.field_1351, Math.hypot(var3.field_1352, var3.field_1350))));
      var4 %= 360.0F;
      if (var4 >= 180.0F) {
         var4 -= 360.0F;
      }

      if (var4 < -180.0F) {
         var4 += 360.0F;
      }

      var5 = Math.max(-90.0F, Math.min(90.0F, var5));
      RotationStorage.update(new Rotation(var4, var5), 360.0F, 360.0F, 45.0F, 45.0F, 3, 2, false);
   }

   private void stopBlocking() {
      if (this.blocking || this.forcedUseKey) {
         this.blocking = false;
         class_746 var1 = mc.field_1724;
         if (var1 != null) {
            if (var1.method_6115() && isShield(var1.method_6030()) && mc.field_1761 != null) {
               mc.field_1761.method_2897(var1);
            }

            if (this.restoreSlot >= 0) {
               X.select(this.restoreSlot);
            }
         }

         if (this.forcedUseKey) {
            mc.field_1690.field_1904.method_23481(this.previousUseKey);
         }

         this.forcedUseKey = false;
         this.restoreSlot = -1;
      }
   }
}
