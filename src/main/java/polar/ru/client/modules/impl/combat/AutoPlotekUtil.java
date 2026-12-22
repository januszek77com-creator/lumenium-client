package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2354;
import net.minecraft.class_243;
import net.minecraft.class_2544;
import net.minecraft.class_2560;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import polar.ru.api.utils.rotate.SilentRotationUtil;

public final class AutoPlotekUtil {
   private static final long BREAK_COOLDOWN_MS = 80L;
   private static final double MAX_RANGE_SQ = 16.0;
   private static class_2338 currentTarget = null;
   private static int originalSlot = -1;
   private static long lastActionMs = 0L;

   private AutoPlotekUtil() {
   }

   public static boolean tick(class_310 mc) {
      if (mc == null || mc.field_1724 == null || mc.field_1687 == null) {
         reset(mc);
         return false;
      } else if (!isEnabled()) {
         reset(mc);
         return false;
      } else if (mc.field_1755 != null) {
         reset(mc);
         return false;
      } else {
         class_2338 feetPos = mc.field_1724.method_24515();
         if (!isCobweb(mc.field_1687.method_8320(feetPos).method_26204())) {
            reset(mc);
            return false;
         } else {
            class_2338 underPos = feetPos.method_10074();
            class_2248 underBlock = mc.field_1687.method_8320(underPos).method_26204();
            if (!isFenceOrWall(underBlock)) {
               reset(mc);
               return false;
            } else if (mc.field_1724.method_5707(class_243.method_24953(underPos)) > 16.0) {
               reset(mc);
               return false;
            } else if (mc.field_1761 == null) {
               return true;
            } else {
               equipToolIfPossible(mc);
               float[] rot = calcYawPitch(mc.field_1724.method_33571(), class_243.method_24953(underPos));
               boolean aligned = SilentRotationUtil.update(mc, rot[0], rot[1], readCooldownMs());
               if (!aligned) {
                  currentTarget = null;
                  lastActionMs = 0L;
                  return true;
               } else {
                  breakTarget(mc, underPos);
                  return true;
               }
            }
         }
      }
   }

   private static boolean isEnabled() {
      AntiTrap mod = AntiTrap.INSTANCE;
      return mod != null && mod.isEnable() && mod.isAutoFenceEnabled();
   }

   private static void breakTarget(class_310 mc, class_2338 target) {
      long now = System.currentTimeMillis();
      if (currentTarget != null && currentTarget.equals(target)) {
         if (now - lastActionMs < 80L) {
            return;
         }

         mc.field_1761.method_2902(currentTarget, class_2350.field_11036);
         mc.field_1724.method_6104(class_1268.field_5808);
         lastActionMs = now;
      } else {
         currentTarget = target.method_10062();
         mc.field_1761.method_2910(currentTarget, class_2350.field_11036);
         mc.field_1724.method_6104(class_1268.field_5808);
         lastActionMs = now;
      }
   }

   private static void equipToolIfPossible(class_310 mc) {
      int axeSlot = findAxeSlot(mc);
      int slotToUse = axeSlot != -1 ? axeSlot : findEmptyHotbarSlot(mc);
      if (slotToUse != -1) {
         if (originalSlot == -1) {
            originalSlot = mc.field_1724.method_31548().field_7545;
         }

         mc.field_1724.method_31548().field_7545 = slotToUse;
      }
   }

   private static int findAxeSlot(class_310 mc) {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (stack != null && !stack.method_7960() && stack.method_7909() instanceof class_1743) {
            return i;
         }
      }

      return -1;
   }

   private static int findEmptyHotbarSlot(class_310 mc) {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (stack == null || stack.method_7960()) {
            return i;
         }
      }

      return -1;
   }

   public static void reset(class_310 mc) {
      currentTarget = null;
      SilentRotationUtil.clear();
      restoreSlot(mc);
      lastActionMs = 0L;
   }

   private static void restoreSlot(class_310 mc) {
      if (originalSlot != -1) {
         if (mc != null && mc.field_1724 != null) {
            mc.field_1724.method_31548().field_7545 = originalSlot;
         }

         originalSlot = -1;
      }
   }

   private static int readCooldownMs() {
      int cd = 80;
      AntiTrap mod = AntiTrap.INSTANCE;
      if (mod != null) {
         cd = (int)mod.getFenceCooldown();
      }

      if (cd < 0 || cd > 500) {
         cd = 80;
      }

      if (cd <= 0) {
         cd = 1;
      }

      return cd;
   }

   private static boolean isCobweb(class_2248 block) {
      return block instanceof class_2560;
   }

   private static boolean isFenceOrWall(class_2248 block) {
      return block instanceof class_2354 || block instanceof class_2544;
   }

   private static float[] calcYawPitch(class_243 eye, class_243 target) {
      double dx = target.field_1352 - eye.field_1352;
      double dy = target.field_1351 - eye.field_1351;
      double dz = target.field_1350 - eye.field_1350;
      float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
      yaw = class_3532.method_15393(yaw);
      pitch = class_3532.method_15363(pitch, -90.0F, 90.0F);
      return new float[]{yaw, pitch};
   }
}
