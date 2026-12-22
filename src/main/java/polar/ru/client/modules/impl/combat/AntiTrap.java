package polar.ru.client.modules.impl.combat;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1533;
import net.minecraft.class_1534;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2560;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AntiTrap extends Module {
   public static AntiTrap INSTANCE = new AntiTrap();
   private final BooleanSetting itemFrames = new BooleanSetting("Item Frames", true);
   private final BooleanSetting paintings = new BooleanSetting("Paintings", true);
   private final FloatSetting rotateTime = new FloatSetting("Rotate Time", 80.0F, 1.0F, 500.0F, 5.0F);
   private final BooleanSetting autoFence = new BooleanSetting("Auto Fence", true);
   private final FloatSetting fenceCooldown = new FloatSetting("Fence Cooldown", 80.0F, 1.0F, 500.0F, 5.0F);
   private static final double AUTO_BREAK_RANGE_SQ = 9.0;
   private static final long AUTO_BREAK_COOLDOWN_MS = 350L;
   private static final int ROTATE_PRIORITY = 3;
   private static final Map<Integer, Long> recentBreaks = new HashMap<>();

   private AntiTrap() {
      super("AntiTrap", "Breaks item frames and paintings that can trap you", Module.ModuleCategory.MISC);
      this.addSettings(this.itemFrames, this.paintings, this.rotateTime, this.autoFence, this.fenceCooldown);
   }

   public boolean isAutoFenceEnabled() {
      return this.autoFence.isState();
   }

   public float getFenceCooldown() {
      return this.fenceCooldown.get();
   }

   @Override
   public void onDisable() {
      recentBreaks.clear();
      AutoPlotekUtil.reset(mc);
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.autoFence.isState() && AutoPlotekUtil.tick(mc)) {
            return;
         }

         if (mc.field_1761 == null) {
            return;
         }

         long now = System.currentTimeMillis();
         recentBreaks.entrySet().removeIf(e -> now - e.getValue() > 350L);
         class_1297 target = this.findBreakTarget(now);
         if (target != null) {
            class_243 eye = mc.field_1724.method_33571();
            class_243 center = target.method_5829().method_1005();
            float[] rot = this.calcYawPitch(eye, center);
            Rotation goal = new Rotation(rot[0], rot[1]);
            float speed = 9000.0F / Math.max(1.0F, this.rotateTime.get());
            RotationStorage.update(goal, speed, speed, 360.0F, 360.0F, 0, 3, false);
            if (new Rotation(mc.field_1724).getDelta(goal) < 1.0F) {
               mc.field_1761.method_2918(mc.field_1724, target);
               mc.field_1724.method_6104(class_1268.field_5808);
               recentBreaks.put(target.method_5628(), now);
            }
         }
      }
   }

   private class_1297 findBreakTarget(long now) {
      class_1297 best = null;
      double bestDist = Double.MAX_VALUE;
      class_238 searchBox = mc.field_1724.method_5829().method_1014(3.0);

      for (class_1297 e : mc.field_1687
         .method_8390(
            class_1297.class,
            searchBox,
            candidate -> candidate != null
               && !candidate.method_31481()
               && (this.itemFrames.isState() && candidate instanceof class_1533 || this.paintings.isState() && candidate instanceof class_1534)
               && !recentBreaks.containsKey(candidate.method_5628())
               && !(mc.field_1724.method_5858(candidate) > 9.0)
         )) {
         double dist = mc.field_1724.method_5858(e);
         if (this.canSeeThroughCobwebs(mc.field_1724.method_33571(), e.method_5829().method_1005()) && dist < bestDist) {
            bestDist = dist;
            best = e;
         }
      }

      return best;
   }

   private boolean canSeeThroughCobwebs(class_243 start, class_243 end) {
      class_243 dir = end.method_1020(start);
      if (dir.method_1027() < 1.0E-6) {
         return true;
      }

      class_243 curStart = start;
      class_243 stepDir = dir.method_1029();

      for (int i = 0; i < 8; i++) {
         class_3965 hit = mc.field_1687.method_17742(new class_3959(curStart, end, class_3960.field_17559, class_242.field_1348, mc.field_1724));
         if (hit.method_17783() == class_240.field_1333) {
            return true;
         }

         class_2680 state = mc.field_1687.method_8320(hit.method_17777());
         if (!(state.method_26204() instanceof class_2560)) {
            return false;
         }

         curStart = this.advancePastHit(hit, stepDir);
         if (curStart == null) {
            return false;
         }
      }

      return false;
   }

   private class_243 advancePastHit(class_3965 hit, class_243 dirNorm) {
      class_2338 hitPos = hit.method_17777();
      class_243 step = dirNorm.method_1021(0.2);
      class_243 p = hit.method_17784();

      for (int i = 0; i < 10; i++) {
         p = p.method_1019(step);
         if (!class_2338.method_49638(p).equals(hitPos)) {
            return p;
         }
      }

      return p;
   }

   private int readRotateMs() {
      int rt = (int)this.rotateTime.get();
      return rt >= 1 && rt <= 500 ? rt : 80;
   }

   private float[] calcYawPitch(class_243 eye, class_243 target) {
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
