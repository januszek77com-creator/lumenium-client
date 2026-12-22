package polar.ru.client.modules.impl.combat;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_10264;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import net.minecraft.class_2663;
import net.minecraft.class_2684;
import net.minecraft.class_2716;
import net.minecraft.class_2743;
import net.minecraft.class_2777;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_6374;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventTickPre;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.network.NetworkUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class BacktrackV2 extends Module {
   public static final BacktrackV2 INSTANCE = new BacktrackV2();
   private static final double REACH = 4.0;
   private static final int MAX_HELD = 1024;
   private static final int MAX_HISTORY = 512;
   private final FloatSetting minDelay = new FloatSetting("Min Delay", 0.0F, 0.0F, 1000.0F, 10.0F);
   private final FloatSetting maxDelay = new FloatSetting("Max Delay", 200.0F, 50.0F, 1000.0F, 10.0F);
   private final BooleanSetting autoRelease = new BooleanSetting("Auto Release", true);
   private final BooleanSetting esp = new BooleanSetting("Render", true);
   private final ModeSetting renderType = new ModeSetting("Render Type", "Box", "Box", "Model").visible(() -> this.esp.isState());
   private final FloatSetting espAlpha = new FloatSetting("Box Alpha", 180.0F, 0.0F, 255.0F, 5.0F).visible(() -> this.esp.isState());
   private long currentDelay;
   private class_1657 target;
   private class_243 targetPos;
   private class_243 renderPos;
   private float trackedYaw;
   private float trackedPitch;
   private float trailAccum;
   private float trailPulse;
   private long lastAttackMs;
   private volatile boolean releasing;
   private class_1937 lastWorld;
   private final Object lock = new Object();
   private final List<BacktrackV2.TrailPoint> history = new ArrayList<>();
   private final List<BacktrackV2.Held> heldS2C = new ArrayList<>();
   private final List<BacktrackV2.Held> heldPongs = new ArrayList<>();
   private final List<class_2743> heldVelocity = new ArrayList<>();

   private BacktrackV2() {
      super("Backtrack", "Allows hitting players at their previous server positions.", Module.ModuleCategory.COMBAT);
      this.addSettings(this.minDelay, this.maxDelay, this.autoRelease, this.esp, this.renderType, this.espAlpha);
   }

   private long randomDelay() {
      long min = (long)this.minDelay.get();
      long max = (long)this.maxDelay.get();
      return max > min ? min + (long)(Math.random() * (max - min)) : min;
   }

   private void resetState() {
      synchronized (this.lock) {
         this.history.clear();
         this.heldS2C.clear();
         this.heldPongs.clear();
         this.heldVelocity.clear();
         this.target = null;
         this.targetPos = null;
         this.renderPos = null;
         this.trackedYaw = 0.0F;
         this.trackedPitch = 0.0F;
         this.trailAccum = 0.0F;
         this.trailPulse = 0.0F;
         this.lastAttackMs = 0L;
         this.releasing = false;
      }
   }

   @Override
   public void onEnable() {
      try {
         this.resetState();
         this.currentDelay = this.randomDelay();
         this.lastWorld = mc.field_1687;
      } catch (Throwable var2) {
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      try {
         this.releaseEverything(true);
      } catch (Throwable var2) {
      }

      GhostRenderUtils.reset("backtrackv2");
      this.resetState();
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      try {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            class_1297 e = event.getTarget();
            if (e instanceof class_1657 && e != mc.field_1724) {
               class_1657 p = (class_1657)e;
               if (this.target != p) {
                  if (this.target != null) {
                     this.releaseEverything(true);
                  }

                  this.initTarget(p);
                  this.currentDelay = this.randomDelay();
               }

               this.lastAttackMs = System.currentTimeMillis();
            }
         }
      } catch (Throwable var4) {
      }
   }

   private void initTarget(class_1657 p) {
      synchronized (this.lock) {
         this.target = p;
         this.targetPos = p.method_19538();
         this.renderPos = this.targetPos;
         this.trailAccum = 0.0F;
         this.trailPulse = 0.0F;
         this.trackedYaw = p.method_36454();
         this.trackedPitch = p.method_36455();
         this.history.clear();
         this.history.add(new BacktrackV2.TrailPoint(this.targetPos, System.currentTimeMillis()));
         this.lastAttackMs = System.currentTimeMillis();
      }
   }

   @EventLink
   public void onPacket(EventPacket event) {
      try {
         this.handlePacket(event);
      } catch (Throwable var3) {
      }
   }

   private void handlePacket(EventPacket event) {
      if (!this.releasing && mc.field_1724 != null && mc.field_1687 != null) {
         class_2596<?> pkt = event.getPacket();
         if (event.getType() == EventPacket.Type.SEND) {
            if (pkt instanceof class_6374 && !event.isCancelled() && this.target != null) {
               synchronized (this.lock) {
                  this.heldPongs.add(new BacktrackV2.Held(pkt, System.currentTimeMillis()));

                  while (this.heldPongs.size() > 1024) {
                     this.heldPongs.remove(0);
                  }
               }

               event.cancel();
            }
         } else {
            this.handleReceive(event, pkt);
         }
      }
   }

   private void handleReceive(EventPacket event, class_2596<?> pkt) {
      if (pkt instanceof class_2716 destroy) {
         if (this.target != null && this.containsId(destroy, this.target.method_5628())) {
            synchronized (this.lock) {
               this.heldS2C.clear();
               this.history.clear();
               this.target = null;
               this.targetPos = null;
               this.renderPos = null;
            }

            this.releaseAuxiliaries();
         }
      } else {
         if (pkt instanceof class_2663 status && status.method_11470() == 2) {
            class_1297 de = status.method_11469(mc.field_1687);
            if (de instanceof class_1657 && de != mc.field_1724 && this.target != de) {
               if (this.target != null) {
                  this.releaseEverything(true);
               }

               this.initTarget((class_1657)de);
               this.currentDelay = this.randomDelay();
            }

            if (this.target == null) {
               return;
            }
         }

         if (this.target == null) {
            return;
         }

         if (pkt instanceof class_2743 velocity) {
            if (velocity.method_11818() == mc.field_1724.method_5628()) {
               synchronized (this.lock) {
                  this.heldVelocity.add(velocity);
               }

               event.cancel();
            } else if (velocity.method_11818() == this.target.method_5628()) {
               synchronized (this.lock) {
                  this.heldS2C.add(new BacktrackV2.Held(velocity, System.currentTimeMillis()));
                  this.trimHeld();
               }

               event.cancel();
            }
         } else if (pkt instanceof class_2777 abs && abs.comp_3237() == this.target.method_5628()) {
            this.registerPosition(abs.comp_3238().comp_3148());
            synchronized (this.lock) {
               this.heldS2C.add(new BacktrackV2.Held(pkt, System.currentTimeMillis()));
               this.trimHeld();
            }

            event.cancel();
         } else if (pkt instanceof class_10264 sync && sync.comp_3223() == this.target.method_5628()) {
            this.registerPosition(sync.comp_3224().comp_3148());
            synchronized (this.lock) {
               this.heldS2C.add(new BacktrackV2.Held(pkt, System.currentTimeMillis()));
               this.trimHeld();
            }

            event.cancel();
         } else if (pkt instanceof class_2684 rel) {
            class_1297 ent = rel.method_11645(mc.field_1687);
            if (ent == this.target) {
               synchronized (this.lock) {
                  if (this.targetPos == null) {
                     this.targetPos = ent.method_19538();
                  }

                  class_243 np = this.targetPos.method_1031(rel.method_36150() / 4096.0, rel.method_36151() / 4096.0, rel.method_36152() / 4096.0);
                  this.registerPosition(np);
                  this.heldS2C.add(new BacktrackV2.Held(pkt, System.currentTimeMillis()));
                  this.trimHeld();
               }

               event.cancel();
            }
         }
      }
   }

   private void trimHeld() {
      while (this.heldS2C.size() > 1024) {
         this.heldS2C.remove(0);
      }
   }

   private boolean containsId(class_2716 pkt, int id) {
      IntListIterator var3 = pkt.method_36548().iterator();

      while (var3.hasNext()) {
         int i = (Integer)var3.next();
         if (i == id) {
            return true;
         }
      }

      return false;
   }

   private void registerPosition(class_243 np) {
      synchronized (this.lock) {
         if (np != null) {
            if (this.targetPos != null) {
               double dx = np.field_1352 - this.targetPos.field_1352;
               double dz = np.field_1350 - this.targetPos.field_1350;
               double dist = Math.sqrt(dx * dx + dz * dz);
               this.trailAccum += (float)(dist * 4.0);
               this.trailPulse = Math.min(1.0F, (float)(dist * 10.0));
            }

            this.targetPos = np;
            this.history.add(new BacktrackV2.TrailPoint(np, System.currentTimeMillis()));

            while (this.history.size() > 512) {
               this.history.remove(0);
            }
         }
      }
   }

   @EventLink
   public void onTickPre(EventTickPre event) {
      try {
         this.tick();
      } catch (Throwable var3) {
      }
   }

   private void tick() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (mc.field_1687 != this.lastWorld) {
            this.lastWorld = mc.field_1687;
            this.resetState();
            this.currentDelay = this.randomDelay();
         } else if (this.target != null) {
            if (!this.target.method_5805() || this.target.method_31481() || mc.field_1687.method_8469(this.target.method_5628()) != this.target) {
               this.releaseEverything(true);
            } else if (this.autoRelease.isState()) {
               long now = System.currentTimeMillis();
               long dly = this.currentDelay;
               synchronized (this.lock) {
                  Iterator<BacktrackV2.TrailPoint> it = this.history.iterator();

                  while (it.hasNext()) {
                     if (it.next().time() < now - dly) {
                        it.remove();
                     }
                  }
               }

               if (!fakeLagActive() && !this.heldPongs.isEmpty() && mc.method_1562() != null) {
                  this.releasing = true;

                  try {
                     while (!this.heldPongs.isEmpty() && now - this.heldPongs.get(0).time() - dly >= 0L) {
                        BacktrackV2.Held h = this.heldPongs.remove(0);
                        NetworkUtils.sendSilentPacket(h.packet());
                     }
                  } finally {
                     this.releasing = false;
                  }
               }

               boolean flush = !this.inReach() || now - this.lastAttackMs - dly > 0L || !this.heldS2C.isEmpty() && now - this.heldS2C.get(0).time() - dly > 0L;
               if (flush) {
                  this.releaseEverything(true);
               }
            }
         }
      }
   }

   private static boolean fakeLagActive() {
      return FakeLag.INSTANCE.isEnable();
   }

   private boolean inReach() {
      if (this.target != null && mc.field_1724 != null) {
         class_243 eye = mc.field_1724.method_33571();
         synchronized (this.lock) {
            if (this.history.isEmpty()) {
               if (this.targetPos == null) {
                  return false;
               }

               class_238 box = this.target.method_5829().method_997(this.targetPos.method_1020(this.target.method_19538()));
               return pointDistToBox(eye, box) <= 4.0;
            } else {
               for (BacktrackV2.TrailPoint tp : this.history) {
                  class_238 box = this.target.method_5829().method_997(tp.pos().method_1020(this.target.method_19538()));
                  if (pointDistToBox(eye, box) <= 4.0) {
                     return true;
                  }
               }

               return false;
            }
         }
      } else {
         return false;
      }
   }

   private static double pointDistToBox(class_243 p, class_238 box) {
      double x = Math.max(box.field_1323, Math.min(p.field_1352, box.field_1320));
      double y = Math.max(box.field_1322, Math.min(p.field_1351, box.field_1325));
      double z = Math.max(box.field_1321, Math.min(p.field_1350, box.field_1324));
      return p.method_1022(new class_243(x, y, z));
   }

   private void releaseEverything(boolean replay) {
      class_1657 t;
      class_243 pos;
      List<BacktrackV2.Held> copy;
      synchronized (this.lock) {
         copy = new ArrayList<>(this.heldS2C);
         this.heldS2C.clear();
         t = this.target;
         pos = this.targetPos;
         this.target = null;
         this.targetPos = null;
         this.renderPos = null;
         this.history.clear();
      }

      boolean valid = replay && t != null && t.method_5805() && !t.method_31481() && mc.field_1687 != null && mc.field_1687.method_8469(t.method_5628()) == t;
      if (valid && pos != null && mc.method_1562() != null) {
         this.releasing = true;

         try {
            for (BacktrackV2.Held h : copy) {
               applyToHandler(h.packet());
            }

            try {
               t.method_5808(pos.field_1352, pos.field_1351, pos.field_1350, t.method_36454(), t.method_36455());
            } catch (Throwable var12) {
            }
         } finally {
            this.releasing = false;
         }
      }

      this.releaseAuxiliaries();
   }

   private void releaseAuxiliaries() {
      if (mc.method_1562() == null) {
         synchronized (this.lock) {
            this.heldPongs.clear();
            this.heldVelocity.clear();
         }
      } else {
         this.releasing = true;

         try {
            for (class_2743 v : new ArrayList<>(this.heldVelocity)) {
               applyToHandler(v);
            }

            for (BacktrackV2.Held h : new ArrayList<>(this.heldPongs)) {
               NetworkUtils.sendSilentPacket(h.packet());
            }
         } finally {
            this.releasing = false;
            synchronized (this.lock) {
               this.heldVelocity.clear();
               this.heldPongs.clear();
            }
         }
      }
   }

   private static void applyToHandler(class_2596<?> pkt) {
      if (mc.method_1562() != null) {
         try {
            class_2596<class_2547> raw = (class_2596<class_2547>)pkt;
            raw.method_65081(mc.method_1562());
         } catch (Throwable var2) {
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      try {
         if (this.esp.isState() && mc.field_1724 != null && mc.field_1687 != null && this.target != null && this.targetPos != null) {
            this.render(event);
         }
      } catch (Throwable var3) {
      }
   }

   private void render(Event3DRender event) {
      class_243 rp;
      synchronized (this.lock) {
         rp = this.renderPos == null
            ? this.targetPos
            : new class_243(
               this.renderPos.field_1352 + (this.targetPos.field_1352 - this.renderPos.field_1352) * 0.2,
               this.renderPos.field_1351 + (this.targetPos.field_1351 - this.renderPos.field_1351) * 0.2,
               this.renderPos.field_1350 + (this.targetPos.field_1350 - this.renderPos.field_1350) * 0.2
            );
         this.renderPos = rp;
      }

      int rgb = ColorUtils.getThemeColor() & 16777215;
      float alpha = this.espAlpha.get() / 255.0F;
      if ("Model".equals(this.renderType.getCurrent())) {
         GhostRenderUtils.renderGhost(
            event.getMatrices(),
            event.getCamera().method_19326(),
            "backtrackv2",
            this.target,
            this.targetPos,
            this.trackedYaw,
            this.trackedYaw,
            this.trackedPitch,
            this.target.method_18376(),
            this.target.method_5715(),
            event.getTickDelta(),
            false,
            12.0,
            alpha
         );
         this.trailPulse *= 0.82F;
      } else {
         class_238 box = this.target.method_5829().method_997(rp.method_1020(this.target.method_19538()));
         drawBox(event.getMatrices(), box, rgb, alpha);
      }
   }

   private static void drawBox(class_4587 matrices, class_238 box, int rgb, float alpha) {
      int argb = rgb & 16777215 | (int)(alpha * 255.0F) << 24;
      class_243 cam = mc.field_1773.method_19418().method_19326();
      float[] c = new float[]{(argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24) / 255.0F};
      float x0 = (float)box.field_1323;
      float y0 = (float)box.field_1322;
      float z0 = (float)box.field_1321;
      float x1 = (float)box.field_1320;
      float y1 = (float)box.field_1325;
      float z1 = (float)box.field_1324;
      matrices.method_22903();
      matrices.method_22904(-cam.field_1352, -cam.field_1351, -cam.field_1350);
      Matrix4f m = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 tess = class_289.method_1348();
      class_287 buf = tess.method_60827(class_5596.field_27382, class_290.field_1576);
      vertex(buf, m, c, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
      vertex(buf, m, c, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
      vertex(buf, m, c, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
      vertex(buf, m, c, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
      vertex(buf, m, c, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
      vertex(buf, m, c, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
      class_286.method_43433(buf.method_60800());
      RenderSystem.lineWidth(1.0F);
      class_287 lb = tess.method_60827(class_5596.field_29344, class_290.field_1576);
      edge(lb, m, c, x0, y0, z0, x1, y0, z0);
      edge(lb, m, c, x1, y0, z0, x1, y0, z1);
      edge(lb, m, c, x1, y0, z1, x0, y0, z1);
      edge(lb, m, c, x0, y0, z1, x0, y0, z0);
      edge(lb, m, c, x0, y1, z0, x1, y1, z0);
      edge(lb, m, c, x1, y1, z0, x1, y1, z1);
      edge(lb, m, c, x1, y1, z1, x0, y1, z1);
      edge(lb, m, c, x0, y1, z1, x0, y1, z0);
      edge(lb, m, c, x0, y0, z0, x0, y1, z0);
      edge(lb, m, c, x1, y0, z0, x1, y1, z0);
      edge(lb, m, c, x1, y0, z1, x1, y1, z1);
      edge(lb, m, c, x0, y0, z1, x0, y1, z1);
      class_286.method_43433(lb.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      matrices.method_22909();
   }

   private static void vertex(
      class_287 buf,
      Matrix4f m,
      float[] c,
      float x0,
      float y0,
      float z0,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3
   ) {
      buf.method_22918(m, x0, y0, z0).method_22915(c[0], c[1], c[2], c[3]);
      buf.method_22918(m, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buf.method_22918(m, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
      buf.method_22918(m, x3, y3, z3).method_22915(c[0], c[1], c[2], c[3]);
   }

   private static void edge(class_287 buf, Matrix4f m, float[] c, float x0, float y0, float z0, float x1, float y1, float z1) {
      buf.method_22918(m, x0, y0, z0).method_22915(c[0], c[1], c[2], c[3]);
      buf.method_22918(m, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
   }

   private record Held(class_2596<?> packet, long time) {
   }

   private record TrailPoint(class_243 pos, long time) {
   }
}
