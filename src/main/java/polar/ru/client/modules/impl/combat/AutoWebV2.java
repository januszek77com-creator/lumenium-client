package polar.ru.client.modules.impl.combat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_10142;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_2868;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoWebV2 extends Module {
   public static final AutoWebV2 INSTANCE = new AutoWebV2();
   private final BooleanSetting multitask = new BooleanSetting("Multitask", true);
   private final FloatSetting placeRange = new FloatSetting("PlaceRange", 4.0F, 0.1F, 6.0F, 0.1F);
   private final FloatSetting enemyRange = new FloatSetting("EnemyRange", 10.0F, 0.1F, 15.0F, 0.1F);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", false);
   private final BooleanSetting coverHead = new BooleanSetting("CoverHead", false);
   private final FloatSetting shiftTicks = new FloatSetting("ShiftTicks", 2.0F, 1.0F, 5.0F, 1.0F);
   private final FloatSetting shiftDelay = new FloatSetting("ShiftDelay", 1.0F, 0.0F, 5.0F, 1.0F);
   private final BooleanSetting render = new BooleanSetting("Render", false);
   private final FloatSetting fadeTime = new FloatSetting("Fade-Time", 250.0F, 0.0F, 1000.0F, 10.0F);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private int visibleSwitchSlot = -1;
   private int visibleRestoreSlot = -1;
   private long visibleRestoreAt = 0L;
   private int shiftDelayCounter;
   private List<class_2338> webs = new ArrayList<>();
   private final Map<class_2338, Long> placedAt = new HashMap<>();
   private static final float[] LINE_RGBA = new float[4];

   private AutoWebV2() {
      super("AutoWebV2", "Automatically traps nearby entities in webs", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.multitask,
         this.placeRange,
         this.enemyRange,
         this.rotate,
         this.coverHead,
         this.shiftTicks,
         this.shiftDelay,
         this.render,
         this.fadeTime,
         this.swing
      );
   }

   @Override
   public void onEnable() {
      this.shiftDelayCounter = 0;
      this.webs = new ArrayList<>();
      this.placedAt.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.shiftDelayCounter = 0;
      this.webs = new ArrayList<>();
      this.placedAt.clear();
      this.restoreVisibleSwitch();
      super.onDisable();
   }

   private void sendSlotPacket(int slot) {
      try {
         if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
            mc.field_1724.field_3944.method_52787(new class_2868(slot));
         }
      } catch (Throwable var3) {
      }
   }

   private void restoreVisibleSwitch() {
      if (this.visibleRestoreSlot != -1 && mc.field_1724 != null) {
         if (mc.field_1724.method_31548().field_7545 == this.visibleSwitchSlot) {
            mc.field_1724.method_31548().field_7545 = this.visibleRestoreSlot;
            this.sendSlotPacket(this.visibleRestoreSlot);
         }

         this.visibleRestoreSlot = -1;
         this.visibleSwitchSlot = -1;
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.visibleRestoreSlot != -1 && System.currentTimeMillis() >= this.visibleRestoreAt) {
            this.restoreVisibleSwitch();
         }

         if (!this.multitask.isState() && mc.field_1724.method_6115()) {
            this.webs = new ArrayList<>();
            return;
         }

         int blocksPlaced = 0;
         int slot = this.getCobwebSlot();
         if (slot == -1) {
            this.webs = new ArrayList<>();
         } else {
            if (this.shiftDelayCounter < (int)this.shiftDelay.get()) {
               this.shiftDelayCounter++;
               return;
            }

            List webPlacements = new ArrayList();

            for (class_1657 entity : mc.field_1687.method_18456()) {
               if (entity != mc.field_1724
                  && !entity.method_7325()
                  && entity.method_5805()
                  && !GhostRenderUtils.isGhostEntity(entity)
                  && !polar.INSTANCE.friendStorage.isFriend(entity.method_5477().getString())) {
                  double d = mc.field_1724.method_5739(entity);
                  if (!(d > this.enemyRange.get())) {
                     class_2338 feetPos = entity.method_24515();
                     double dist = mc.field_1724.method_33571().method_1025(feetPos.method_46558());
                     if (mc.field_1687.method_8320(feetPos).method_26215() && dist <= this.placeRange.get() * this.placeRange.get()) {
                        webPlacements.add(feetPos);
                     }

                     if (this.coverHead.isState()) {
                        class_2338 headPos = feetPos.method_10084();
                        double dist2 = mc.field_1724.method_33571().method_1025(headPos.method_46558());
                        if (mc.field_1687.method_8320(headPos).method_26215() && dist2 <= this.placeRange.get() * this.placeRange.get()) {
                           webPlacements.add(headPos);
                        }
                     }
                  }
               }
            }

            this.webs = webPlacements;
            if (!this.webs.isEmpty()) {
               for (class_2338 targetPos : new ArrayList<>(this.webs)) {
                  if (blocksPlaced >= Math.max(1, (int)this.shiftTicks.get())) {
                     break;
                  }

                  blocksPlaced++;
                  this.shiftDelayCounter = 0;
                  this.placeWeb(targetPos, slot);
               }
            }
         }
      } else {
         this.webs = new ArrayList<>();
      }
   }

   private void placeWeb(class_2338 pos, int slot) {
      class_3965 bhr = this.tryBuildPlacementHit(pos);
      if (bhr != null) {
         int prevSlot = mc.field_1724.method_31548().field_7545;
         if (mc.field_1724.method_31548().method_5438(slot).method_7909() != class_1802.field_8786) {
            int newSlot = this.getCobwebSlot();
            if (newSlot == -1) {
               return;
            }

            slot = newSlot;
         }

         if (mc.field_1724.method_31548().field_7545 != slot) {
            mc.field_1724.method_31548().field_7545 = slot;
            this.sendSlotPacket(slot);
            this.visibleSwitchSlot = slot;
            this.visibleRestoreSlot = prevSlot;
            this.visibleRestoreAt = System.currentTimeMillis() + 250L;
         }

         if (this.rotate.isState()) {
            class_243 faceAim = this.faceCenter(bhr.method_17777(), bhr.method_17780());
            Rotation angle = RotationUtils.fromVec3d(faceAim.method_1020(mc.field_1724.method_33571()));
            RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
         }

         class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, bhr);
         if (result.method_23665()) {
            if (this.swing.isState()) {
               mc.field_1724.method_6104(class_1268.field_5808);
            }

            this.placedAt.put(pos, System.currentTimeMillis());
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.render.isState()) {
         long now = System.currentTimeMillis();
         float fadeMs = this.fadeTime.get();

         for (class_2338 pos : this.webs) {
            this.placedAt.put(pos, Math.min(this.placedAt.getOrDefault(pos, 0L), now));
         }

         this.placedAt.entrySet().removeIf(e -> fadeMs <= 0.0F || now - e.getValue() > (long)fadeMs + 500L);
         if (!this.webs.isEmpty() || !this.placedAt.isEmpty()) {
            this.drawBatch(event.getMatrices(), this.getSafeThemeColor(), now, fadeMs);
         }
      }
   }

   private void drawBatch(class_4587 matrices, int baseColor, long now, float fadeMs) {
      class_243 camera = mc.field_1773.method_19418().method_19326();
      matrices.method_22903();
      matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 tessellator = class_289.method_1348();
      class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

      for (class_2338 pos : this.webs) {
         storeRgba(applyAlpha(baseColor, 0.47F), LINE_RGBA);
         drawWebCross(lines, matrix, LINE_RGBA, pos, 1.0F);
      }

      for (Entry<class_2338, Long> entry : this.placedAt.entrySet()) {
         if (!this.webs.contains(entry.getKey())) {
            float fade = fadeMs <= 0.0F ? 1.0F : Math.max(0.0F, 1.0F - (float)(now - entry.getValue()) / fadeMs);
            if (!(fade <= 0.0F)) {
               storeRgba(applyAlpha(baseColor, 0.47F * fade), LINE_RGBA);
               drawWebCross(lines, matrix, LINE_RGBA, entry.getKey(), fade);
            }
         }
      }

      class_286.method_43433(lines.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      matrices.method_22909();
   }

   private static void drawWebCross(class_287 buffer, Matrix4f matrix, float[] c, class_2338 blockPos, float fade) {
      float x1 = blockPos.method_10263();
      float y1 = blockPos.method_10264();
      float z1 = blockPos.method_10260();
      float x2 = blockPos.method_10263() + 1.0F;
      float y2 = blockPos.method_10264() + 1.0F;
      float z2 = blockPos.method_10260() + 1.0F;
      int steps = 4;

      for (int i = 0; i < steps; i++) {
         float t0 = (float)i / steps;
         float t1 = (float)(i + 1) / steps;
         buffer.method_22918(matrix, x1 + (x2 - x1) * t0, y1 + (y2 - y1) * t0, z1 + (z2 - z1) * t0).method_22915(c[0], c[1], c[2], c[3]);
         buffer.method_22918(matrix, x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1, z1 + (z2 - z1) * t1).method_22915(c[0], c[1], c[2], c[3]);
         buffer.method_22918(matrix, x2 - (x2 - x1) * t0, y1 + (y2 - y1) * t0, z1 + (z2 - z1) * t0).method_22915(c[0], c[1], c[2], c[3]);
         buffer.method_22918(matrix, x2 - (x2 - x1) * t1, y1 + (y2 - y1) * t1, z1 + (z2 - z1) * t1).method_22915(c[0], c[1], c[2], c[3]);
      }
   }

   private class_243 faceCenter(class_2338 neighbor, class_2350 face) {
      class_243 center = class_243.method_24953(neighbor);
      class_243 offset = new class_243(face.method_10148(), face.method_10164(), face.method_10165()).method_1021(0.499);
      return center.method_1019(offset);
   }

   private class_3965 tryBuildPlacementHit(class_2338 target) {
      class_2350[] order = new class_2350[]{
         class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036, class_2350.field_11033
      };
      class_243 eye = mc.field_1724.method_33571();

      for (class_2350 face : order) {
         class_2338 neighbor = target.method_10093(face.method_10153());
         if (!mc.field_1687.method_8320(neighbor).method_26215()
            && !mc.field_1687.method_8320(neighbor).method_26220(mc.field_1687, neighbor).method_1110()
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

   private int getCobwebSlot() {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7909() == class_1802.field_8786) {
            return i;
         }
      }

      return -1;
   }

   private int getSafeThemeColor() {
      return polar.INSTANCE != null && polar.INSTANCE.themeStorage != null ? ColorUtils.getThemeColor(0) : -1;
   }

   private static int applyAlpha(int color, float alpha) {
      int a = Math.max(0, Math.min(255, (int)(255.0F * alpha)));
      return a << 24 | color & 16777215;
   }

   private static void storeRgba(int color, float[] out) {
      out[0] = (color >> 16 & 0xFF) / 255.0F;
      out[1] = (color >> 8 & 0xFF) / 255.0F;
      out[2] = (color & 0xFF) / 255.0F;
      out[3] = (color >>> 24) / 255.0F;
   }

   public boolean isPlacing() {
      return !this.webs.isEmpty();
   }
}
