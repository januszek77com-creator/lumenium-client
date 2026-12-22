package polar.ru.client.modules.impl.combat;

import com.google.common.collect.Queues;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_10142;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2664;
import net.minecraft.class_2813;
import net.minecraft.class_2824;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.network.NetworkUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class FakeLag extends Module {
   public static final FakeLag INSTANCE = new FakeLag();
   private static final int MAX_QUEUED = 1024;
   public final Queue<class_2596<?>> packetQueue = Queues.newConcurrentLinkedQueue();
   public boolean flushing = false;
   public class_243 pos = class_243.field_1353;
   private final FakeLag.Timer timer = new FakeLag.Timer();
   private final FloatSetting minDelay = new FloatSetting("Min Delay", 100.0F, 0.0F, 1000.0F, 1.0F);
   private final FloatSetting maxDelay = new FloatSetting("Max Delay", 200.0F, 0.0F, 1000.0F, 1.0F);
   private final BooleanSetting cancelOnElytra = new BooleanSetting("Cancel on Elytra", false);
   private final BooleanSetting smoothRender = new BooleanSetting("Player Model", false);
   private final BooleanSetting realistic = new BooleanSetting("Realistic", false).visible(() -> this.smoothRender.isState());
   private final FloatSetting smoothSpeed = new FloatSetting("Smooth Speed", 4.0F, 1.0F, 12.0F, 0.5F).visible(() -> this.smoothRender.isState());
   private final BooleanSetting smoothBox = new BooleanSetting("Smooth", true);
   private final FloatSetting catchUpSpeed = new FloatSetting("Catch Up Speed", 4.0F, 1.0F, 12.0F, 0.5F).visible(() -> this.smoothBox.isState());
   private final FloatSetting boxAlpha = new FloatSetting("Box Alpha", 0.35F, 0.05F, 1.0F, 0.05F)
      .visible(() -> this.smoothRender.isState() || this.smoothBox.isState());
   private long currentDelay;
   private final double[] smoothBoxPos = new double[6];
   private final double[] smoothBoxTarget = new double[6];
   private boolean smoothBoxInit = false;
   private long smoothBoxTime = 0L;
   private static final float[] FILL_RGBA = new float[4];
   private static final float[] LINE_RGBA = new float[4];

   private FakeLag() {
      super("FakeLag", "Makes it impossible to aim at you by creating a lagging effect", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.minDelay,
         this.maxDelay,
         this.cancelOnElytra,
         this.smoothRender,
         this.realistic,
         this.smoothSpeed,
         this.smoothBox,
         this.catchUpSpeed,
         this.boxAlpha
      );
   }

   @Override
   public void onEnable() {
      try {
         this.timer.reset();
         if (mc.field_1724 != null) {
            this.pos = mc.field_1724.method_19538();
         }

         this.currentDelay = this.randomDelay();
         this.smoothBoxInit = false;
      } catch (Throwable var2) {
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      try {
         this.flush();
      } catch (Throwable var2) {
      }

      GhostRenderUtils.reset("fakelag");
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      try {
         if (GhostRenderUtils.isGhostEntity(event.getTarget())) {
            event.cancel();
         }
      } catch (Throwable var3) {
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      try {
         if (mc.field_1724 != null && mc.field_1687 != null && this.timer.finished(this.currentDelay) && !mc.field_1724.method_6115()) {
            this.flush();
            this.currentDelay = this.randomDelay();
         }
      } catch (Throwable var3) {
      }
   }

   @EventLink
   public void onPacket(EventPacket event) {
      try {
         this.handlePacketEvent(event);
      } catch (Throwable var3) {
      }
   }

   private void handlePacketEvent(EventPacket event) {
      if (mc.field_1687 != null) {
         if (event.getType() == EventPacket.Type.RECEIVE) {
            if ((mc.field_1724 == null || !mc.field_1724.method_29504()) && event.getPacket() instanceof class_2664) {
               this.flush();
            }
         } else if (mc.field_1724 != null && !mc.field_1724.method_29504() && !mc.field_1724.method_6115()) {
            class_2596 packet = event.getPacket();
            if (!(packet instanceof class_2824) && !(packet instanceof class_2879) && !(packet instanceof class_2885) && !(packet instanceof class_2813)) {
               if (this.cancelOnElytra.isState() && mc.field_1724.method_31548().method_7372(2).method_7909() == class_1802.field_8833) {
                  this.flush();
               } else if (!this.flushing) {
                  while (this.packetQueue.size() >= 1024) {
                     this.packetQueue.poll();
                  }

                  this.packetQueue.add(packet);
                  event.cancel();
               }
            } else {
               this.flush();
            }
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         try {
            this.renderFakeLag(event);
         } catch (Throwable var3) {
         }
      }
   }

   private void renderFakeLag(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         boolean model = this.smoothRender.isState();
         if (model) {
            GhostRenderUtils.renderGhost(
               event.getMatrices(),
               event.getCamera().method_19326(),
               "fakelag",
               mc.field_1724,
               this.pos,
               mc.field_1724.field_6283,
               mc.field_1724.field_6241,
               mc.field_1724.method_36455(),
               mc.field_1724.method_18376(),
               mc.field_1724.method_5715(),
               event.getTickDelta(),
               true,
               this.smoothSpeed.get(),
               this.boxAlpha.get(),
               this.realistic.isState()
            );
         }

         if (this.smoothBox.isState()) {
            class_238 sb = mc.field_1724.method_5829();
            double halfW = (sb.field_1320 - sb.field_1323) / 2.0;
            double height = sb.field_1325 - sb.field_1322;
            int themeColor = this.getSafeThemeColor();
            int fill = themeColor & 16777215 | (int)(this.boxAlpha.get() * 255.0F) << 24;
            this.updateSmoothBox(
               event,
               this.pos.field_1352 - halfW,
               this.pos.field_1351,
               this.pos.field_1350 - halfW,
               this.pos.field_1352 + halfW,
               this.pos.field_1351 + height,
               this.pos.field_1350 + halfW,
               fill,
               themeColor,
               !this.packetQueue.isEmpty()
            );
         } else if (!model && !this.packetQueue.isEmpty()) {
            class_238 pb = mc.field_1724.method_5829();
            double halfW = (pb.field_1320 - pb.field_1323) / 2.0;
            double height = pb.field_1325 - pb.field_1322;
            int themeColor = this.getSafeThemeColor();
            this.drawFilledBox(
               event.getMatrices(),
               (float)(this.pos.field_1352 - halfW),
               (float)this.pos.field_1351,
               (float)(this.pos.field_1350 - halfW),
               (float)(this.pos.field_1352 + halfW),
               (float)(this.pos.field_1351 + height),
               (float)(this.pos.field_1350 + halfW),
               themeColor,
               themeColor,
               1.0F
            );
         }
      }
   }

   private void flush() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.method_1562() != null) {
         this.flushing = true;
         synchronized (this.packetQueue) {
            while (!this.packetQueue.isEmpty()) {
               class_2596 packet = this.packetQueue.poll();
               if (packet != null) {
                  NetworkUtils.sendSilentPacket(packet);
               }
            }
         }

         this.flushing = false;
         this.timer.reset();
         if (mc.field_1724 != null) {
            this.pos = mc.field_1724.method_19538();
         }
      }
   }

   private long randomDelay() {
      long min = (long)this.minDelay.get();
      long max = (long)this.maxDelay.get();
      return min >= max ? min : min + (long)(ThreadLocalRandom.current().nextDouble() * (max - min));
   }

   private void updateSmoothBox(
      Event3DRender event, double tx0, double ty0, double tz0, double tx1, double ty1, double tz1, int fillColor, int outlineColor, boolean renderWhenCaughtUp
   ) {
      long now = System.currentTimeMillis();
      double alpha;
      if (!this.smoothBoxInit) {
         this.smoothBoxInit = true;
         this.smoothBoxPos[0] = tx0;
         this.smoothBoxPos[1] = ty0;
         this.smoothBoxPos[2] = tz0;
         this.smoothBoxPos[3] = tx1;
         this.smoothBoxPos[4] = ty1;
         this.smoothBoxPos[5] = tz1;
         alpha = 0.0;
      } else {
         double dt = Math.min((now - this.smoothBoxTime) / 1000.0, 0.25);
         alpha = 1.0 - Math.exp(-this.catchUpSpeed.get() * dt);
      }

      this.smoothBoxTime = now;
      this.smoothBoxTarget[0] = tx0;
      this.smoothBoxTarget[1] = ty0;
      this.smoothBoxTarget[2] = tz0;
      this.smoothBoxTarget[3] = tx1;
      this.smoothBoxTarget[4] = ty1;
      this.smoothBoxTarget[5] = tz1;
      double maxDelta = 0.0;

      for (int i = 0; i < 6; i++) {
         double delta = this.smoothBoxTarget[i] - this.smoothBoxPos[i];
         double abs = delta < 0.0 ? -delta : delta;
         if (abs > maxDelta) {
            maxDelta = abs;
         }

         this.smoothBoxPos[i] = this.smoothBoxPos[i] + delta * alpha;
      }

      if (renderWhenCaughtUp || maxDelta > 0.01) {
         this.drawFilledBox(
            event.getMatrices(),
            (float)this.smoothBoxPos[0],
            (float)this.smoothBoxPos[1],
            (float)this.smoothBoxPos[2],
            (float)this.smoothBoxPos[3],
            (float)this.smoothBoxPos[4],
            (float)this.smoothBoxPos[5],
            fillColor,
            outlineColor,
            1.0F
         );
      }
   }

   private void drawFilledBox(
      class_4587 matrices, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int fillColor, int outlineColor, float lineWidth
   ) {
      class_243 camera = mc.field_1773.method_19418().method_19326();
      storeRgba(fillColor, FILL_RGBA);
      storeRgba(outlineColor, LINE_RGBA);
      float[] f = FILL_RGBA;
      float[] c = LINE_RGBA;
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
      class_287 fill = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
      quad(fill, matrix, f, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
      quad(fill, matrix, f, minX, maxY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, minX, maxY, maxZ);
      quad(fill, matrix, f, minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ);
      quad(fill, matrix, f, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
      quad(fill, matrix, f, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
      quad(fill, matrix, f, maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
      class_286.method_43433(fill.method_60800());
      RenderSystem.lineWidth(lineWidth);
      class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
      line(lines, matrix, c, minX, minY, minZ, maxX, minY, minZ);
      line(lines, matrix, c, maxX, minY, minZ, maxX, minY, maxZ);
      line(lines, matrix, c, maxX, minY, maxZ, minX, minY, maxZ);
      line(lines, matrix, c, minX, minY, maxZ, minX, minY, minZ);
      line(lines, matrix, c, minX, maxY, minZ, maxX, maxY, minZ);
      line(lines, matrix, c, maxX, maxY, minZ, maxX, maxY, maxZ);
      line(lines, matrix, c, maxX, maxY, maxZ, minX, maxY, maxZ);
      line(lines, matrix, c, minX, maxY, maxZ, minX, maxY, minZ);
      line(lines, matrix, c, minX, minY, minZ, minX, maxY, minZ);
      line(lines, matrix, c, maxX, minY, minZ, maxX, maxY, minZ);
      line(lines, matrix, c, maxX, minY, maxZ, maxX, maxY, maxZ);
      line(lines, matrix, c, minX, minY, maxZ, minX, maxY, maxZ);
      class_286.method_43433(lines.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      matrices.method_22909();
   }

   private static void storeRgba(int color, float[] out) {
      out[0] = (color >> 16 & 0xFF) / 255.0F;
      out[1] = (color >> 8 & 0xFF) / 255.0F;
      out[2] = (color & 0xFF) / 255.0F;
      out[3] = (color >>> 24) / 255.0F;
   }

   private static void quad(
      class_287 buffer,
      Matrix4f matrix,
      float[] c,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4
   ) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x4, y4, z4).method_22915(c[0], c[1], c[2], c[3]);
   }

   private static void line(class_287 buffer, Matrix4f matrix, float[] c, float x1, float y1, float z1, float x2, float y2, float z2) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
   }

   private int getSafeThemeColor() {
      return polar.INSTANCE != null && polar.INSTANCE.themeStorage != null ? ColorUtils.getThemeColor(0) : -1;
   }

   private void drawBox(class_4587 matrices, class_238 box, int color, float lineWidth) {
      class_243 camera = mc.field_1773.method_19418().method_19326();
      float[] c = ColorUtils.rgba(color);
      matrices.method_22903();
      matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      RenderSystem.lineWidth(lineWidth);
      class_289 tessellator = class_289.method_1348();
      class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(c[0], c[1], c[2], c[3]);
      class_286.method_43433(buffer.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      matrices.method_22909();
   }

   private static final class Timer {
      private long start;

      void reset() {
         this.start = System.currentTimeMillis();
      }

      boolean finished(long ms) {
         return System.currentTimeMillis() - this.start >= ms;
      }
   }
}
