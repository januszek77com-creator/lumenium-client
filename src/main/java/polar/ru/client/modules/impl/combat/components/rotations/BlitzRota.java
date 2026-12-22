package polar.ru.client.modules.impl.combat.components.rotations;

import java.util.List;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_638;
import net.minecraft.class_746;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;

public class BlitzRota extends RotationsSystem implements QClient {
   private static BlitzRota instance;
   private final Aura aura;

   public BlitzRota(Aura var1) {
      this.aura = var1;
   }

   public static RotationsSystem apply(Aura var0) {
      if (instance == null || instance.aura != var0) {
         instance = new BlitzRota(var0);
      }

      try {
         class_746 var1 = mc.field_1724;
         class_638 var2 = mc.field_1687;
         if (var1 != null && var2 != null) {
            class_243 var3 = var1.method_33571();
            double var4 = var0.getMaxAimRange();
            List var6 = var2.method_8390(class_1309.class, var1.method_5829().method_1014(var4), var2x -> var2x != var1 && var0.isValidTarget(var2x));
            class_1309 var7 = null;
            double var8 = Double.MAX_VALUE;
            class_1309 var10 = var0.target;
            double var11 = Double.MAX_VALUE;
            if (var6 != null) {
               for (class_1309 var14 : (Iterable<class_1309>)var6) {
                  double var15 = var3.method_1022(closest(var14.method_5829(), var3));
                  if (var14 == var10) {
                     var11 = var15;
                  }

                  if (var15 < var8) {
                     var8 = var15;
                     var7 = var14;
                  }
               }
            }

            if (var10 != null && var11 != Double.MAX_VALUE && var11 <= var8 + 0.35) {
               var7 = var10;
            }

            if (var7 != null) {
               var0.target = var7;
            }
         }
      } catch (Throwable var17) {
      }

      return instance;
   }

   private static class_243 closest(class_238 var0, class_243 var1) {
      double var2 = Math.max(var0.field_1323, Math.min(var1.field_1352, var0.field_1320));
      double var4 = Math.max(var0.field_1322, Math.min(var1.field_1351, var0.field_1325));
      double var6 = Math.max(var0.field_1321, Math.min(var1.field_1350, var0.field_1324));
      return new class_243(var2, var4, var6);
   }

   public void reset() {
      this.rotate = mc.field_1724 != null ? new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455()) : class_241.field_1340;
   }

   @Override
   public void updateRotations(class_1309 var1) {
      if (mc.field_1724 != null && var1 != null) {
         class_243 var2 = mc.field_1724.method_33571();
         class_238 var3 = var1.method_5829();
         class_243 var4 = closest(var3, var2);
         class_243 var5 = var3.method_1005();
         class_243 var6 = new class_243(
            var4.field_1352 + (var5.field_1352 - var4.field_1352) * 0.2,
            var4.field_1351 + (var5.field_1351 - var4.field_1351) * 0.2,
            var4.field_1350 + (var5.field_1350 - var4.field_1350) * 0.2
         );
         var6 = this.aura.getPredictedRotationPoint(var1, var6);
         class_241 var7 = RotationUtils.getRotations(var6);
         this.aura.targetRotations = var7;
         this.aura.currentRotations = new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455());
         this.rotate = var7;
         RotationStorage.update(new Rotation(var7.field_1343, var7.field_1342), 360.0F, 360.0F, 360.0F, 360.0F, 1, 1, Aura.visualRotation());
      }
   }
}
