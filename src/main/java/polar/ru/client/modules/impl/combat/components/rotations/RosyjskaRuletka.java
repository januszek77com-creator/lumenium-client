package polar.ru.client.modules.impl.combat.components.rotations;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.class_1309;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_746;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.MultipointUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.combat.components.RotationsSystem;

public class RosyjskaRuletka extends RotationsSystem implements QClient {
   private static Method validTarget;
   private static Method predicted;
   private static Method maxRange;
   private static Field targetField;
   private static boolean reflectionTried;
   private final Aura aura;
   private static class_1309 lastTarget;

   public RosyjskaRuletka(Aura var1) {
      this.aura = var1;
   }

   private static synchronized void initReflection() {
      if (!reflectionTried) {
         reflectionTried = true;

         try {
            validTarget = Aura.class.getDeclaredMethod("isValidTarget", class_1309.class);
            validTarget.setAccessible(true);
         } catch (Throwable var4) {
         }

         try {
            predicted = Aura.class.getDeclaredMethod("getPredictedRotationPoint", class_1309.class, class_243.class);
            predicted.setAccessible(true);
         } catch (Throwable var3) {
         }

         try {
            maxRange = Aura.class.getDeclaredMethod("getMaxAimRange");
            maxRange.setAccessible(true);
         } catch (Throwable var2) {
         }

         try {
            targetField = Aura.class.getDeclaredField("target");
            targetField.setAccessible(true);
         } catch (Throwable var1) {
         }
      }
   }

   private boolean isValid(class_1309 var1) {
      if (validTarget == null) {
         return true;
      }

      try {
         return (Boolean)validTarget.invoke(this.aura, var1);
      } catch (Throwable var3) {
         return false;
      }
   }

   private float range() {
      if (maxRange != null) {
         try {
            return (Float)maxRange.invoke(this.aura);
         } catch (Throwable var2) {
         }
      }

      return 6.0F;
   }

   private class_1309 findNearest(class_1309 var1) {
      if (lastTarget != null && this.isValid(lastTarget) && lastTarget.method_5805() && QClient.mc.field_1724.method_5739(lastTarget) <= this.range()) {
         return lastTarget;
      }

      class_746 var2 = mc.field_1724;
      class_243 var3 = var2.method_33571();
      class_1309 var4 = null;
      double var5 = Double.MAX_VALUE;

      try {
         for (class_1309 var9 : mc.field_1687
            .method_8390(class_1309.class, var2.method_5829().method_1014(this.range()), var2x -> var2x != var2 && this.isValid(var2x))) {
            class_243 var10 = MultipointUtils.getClosestPoint(var9);
            if (var10 == null) {
               var10 = var9.method_5829().method_1005();
            }

            double var11 = var3.method_1022(var10);
            if (var11 < var5) {
               var5 = var11;
               var4 = var9;
            }
         }
      } catch (Throwable var13) {
      }

      return var4 != null ? var4 : var1;
   }

   @Override
   public void updateRotations(class_1309 var1) {
      if (mc.field_1724 != null && mc.field_1687 != null && var1 != null) {
         initReflection();
         class_1309 var2 = this.findNearest(var1);
         lastTarget = var2;
         if (var2 != var1 && targetField != null) {
            try {
               targetField.set(this.aura, var2);
            } catch (Throwable var6) {
            }
         }

         class_243 var3 = MultipointUtils.getClosestPoint(var2);
         if (var3 == null) {
            var3 = var2.method_5829().method_1005();
         }

         if (predicted != null) {
            try {
               class_243 var4 = (class_243)predicted.invoke(this.aura, var2, var3);
               if (var4 != null) {
                  var3 = var4;
               }
            } catch (Throwable var5) {
            }
         }

         class_241 var7 = RotationUtils.getRotations(var3);
         this.aura.setTargetRotations(var7);
         this.aura.setCurrentRotations(new class_241(mc.field_1724.method_36454(), mc.field_1724.method_36455()));
         RotationStorage.update(new Rotation(var7.field_1343, var7.field_1342), 180.0F, 180.0F, 180.0F, 90.0F, 0, 2, Aura.visualRotation());
      }
   }
}
