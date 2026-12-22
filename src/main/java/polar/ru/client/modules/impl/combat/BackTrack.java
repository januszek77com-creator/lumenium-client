package polar.ru.client.modules.impl.combat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.class_10142;
import net.minecraft.class_10264;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import net.minecraft.class_2661;
import net.minecraft.class_2663;
import net.minecraft.class_2664;
import net.minecraft.class_2675;
import net.minecraft.class_2678;
import net.minecraft.class_2684;
import net.minecraft.class_2708;
import net.minecraft.class_2724;
import net.minecraft.class_2726;
import net.minecraft.class_2739;
import net.minecraft.class_2743;
import net.minecraft.class_2749;
import net.minecraft.class_2767;
import net.minecraft.class_2777;
import net.minecraft.class_2824;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2940;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_6373;
import net.minecraft.class_7422;
import net.minecraft.class_8043;
import net.minecraft.class_8143;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_2945.class_7834;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.mixin.PlayerInteractEntityC2SPacketAccessor;

public final class BackTrack extends Module {
   public static final BackTrack INSTANCE = new BackTrack();
   private static final int MAX_QUEUED = 1024;
   private static final int MAX_SELF_QUEUED = 1024;
   private final FloatSetting minRange = new FloatSetting("Min Range", 0.0F, 0.0F, 10.0F, 0.01F);
   private final FloatSetting maxRange = new FloatSetting("Max Range", 10.0F, 0.0F, 10.0F, 0.01F);
   private final FloatSetting delay = new FloatSetting("Delay", 50000.0F, 0.0F, 50000.0F, 1.0F);
   private final BooleanSetting autoRelease = new BooleanSetting("Auto Release", false);
   private final BooleanSetting fakeHealth = new BooleanSetting("Slow Packet", true);
   private final BooleanSetting smoothRender = new BooleanSetting("Player Model", false);
   private final BooleanSetting realistic = new BooleanSetting("Realistic", false).visible(() -> this.smoothRender.isState());
   private final FloatSetting smoothSpeed = new FloatSetting("Smooth Speed", 4.0F, 1.0F, 12.0F, 0.5F).visible(() -> this.smoothRender.isState());
   private final BooleanSetting smoothBox = new BooleanSetting("Smooth", true);
   private final FloatSetting catchUpSpeed = new FloatSetting("Catch Up Speed", 4.0F, 1.0F, 12.0F, 0.5F).visible(() -> this.smoothBox.isState());
   private final FloatSetting boxAlpha = new FloatSetting("Box Alpha", 0.35F, 0.05F, 1.0F, 0.05F)
      .visible(() -> this.smoothRender.isState() || this.smoothBox.isState());
   private final BackTrack.ServDelayEngine packets = new BackTrack.ServDelayEngine();
   private final BackTrack.ServDelayEngine.ReleaseSampler delaySampler = (i, arg) -> (long)this.delay.get();
   private final BackTrack.ServDelayEngine selfEngine = new BackTrack.ServDelayEngine();
   private final BackTrack.ServDelayEngine.ReleaseSampler selfHoldSampler = (i, arg) -> Long.MAX_VALUE;
   private static final int HEALTH_TRACKER_ID = resolveTrackerId("net.minecraft.entity.LivingEntity", "HEALTH");
   private static final int ABSORPTION_TRACKER_ID = resolveTrackerId("net.minecraft.entity.player.PlayerEntity", "ABSORPTION_AMOUNT");
   private boolean healthFrozen = false;
   private float frozenHealth = -1.0F;
   private float frozenAbsorption = -1.0F;
   private float realAbsorption = -1.0F;
   private class_1657 slowPacketOpponent;
   private int lastCombatPacketTick = -1000;
   private class_1297 target;
   private class_7422 trackedPosition;
   private volatile boolean releasing = false;
   private final double[] smoothBoxPos = new double[6];
   private final double[] smoothBoxTarget = new double[6];
   private boolean smoothBoxInit = false;
   private long smoothBoxTime = 0L;
   private static final float[] FILL_RGBA = new float[4];
   private static final float[] LINE_RGBA = new float[4];

   private BackTrack() {
      super("ServDelayer", "Delays entity packets to hit their previous positions - Slow Packet hides incoming damage", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.minRange,
         this.maxRange,
         this.delay,
         this.autoRelease,
         this.fakeHealth,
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
         this.resetState(false, false);
         this.smoothBoxInit = false;
         this.selfEngine.clear();
         this.slowPacketOpponent = null;
      } catch (Throwable var2) {
      }

      GhostRenderUtils.reset("backtrack");
      super.onEnable();
   }

   @Override
   public void onDisable() {
      try {
         this.endFakeHealth();
         this.resetState(true, false);
      } catch (Throwable var2) {
      }

      GhostRenderUtils.reset("backtrack");
      super.onDisable();
   }

   private void resetState(boolean bl, boolean bl2) {
      if (bl2) {
         this.packets.clear();
      } else if (bl) {
         this.releasePackets(true);
      }

      this.target = null;
      this.trackedPosition = null;
   }

   private boolean shouldKeepGhostTarget() {
      if (this.target != null && this.target.method_5805() && !this.target.method_31481()) {
         if (mc.field_1687 != null && mc.field_1687.method_8469(this.target.method_5628()) == this.target) {
            double keepRange = this.maxRange.get() + 8.0;
            double distSq = this.squaredDistanceToNearestPoint(mc.field_1724.method_19538(), this.target.method_5829());
            return distSq <= keepRange * keepRange;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void resetStateKeepGhost(boolean bl) {
      if (bl) {
         this.releasePackets(true);
      }

      if (!this.shouldKeepGhostTarget()) {
         this.target = null;
         this.trackedPosition = null;
      } else if (this.trackedPosition == null) {
         this.trackedPosition = new class_7422();
         this.trackedPosition.method_43494(this.target.method_43389().method_60933());
      }
   }

   private boolean isValidTarget(class_1297 arg) {
      if (arg instanceof class_1657 && arg != mc.field_1724) {
         double var2 = this.squaredDistanceToNearestPoint(mc.field_1724.method_19538(), arg.method_5829());
         double var4 = this.minRange.get();
         double var6 = this.maxRange.get();
         return var2 >= var4 * var4 && var2 <= var6 * var6;
      } else {
         return false;
      }
   }

   private boolean hasValidTarget() {
      return this.target != null && this.target.method_5805() && this.isValidTarget(this.target);
   }

   private static boolean shouldDelay(class_2596<?> arg) {
      return arg instanceof class_6373
         || arg instanceof class_2726
         || arg instanceof class_2777
         || arg instanceof class_10264
         || arg instanceof class_2743
         || arg instanceof class_2684
         || arg instanceof class_2675
         || arg instanceof class_2664;
   }

   private void setTarget(class_1297 arg) {
      if (arg != null && this.isValidTarget(arg)) {
         if (arg != this.target) {
            this.resetState(true, false);
            this.trackedPosition = new class_7422();
            this.trackedPosition.method_43494(arg.method_19538());
         }

         this.target = arg;
      }
   }

   private void releasePackets(boolean bl) {
      if (mc.method_1562() == null) {
         this.packets.clear();
      } else if (!this.packets.isEmpty()) {
         List<BackTrack.ServDelayEngine.Queued> var2 = bl ? this.packets.releaseAll() : this.packets.releaseAged();
         if (!var2.isEmpty()) {
            this.releasing = true;

            try {
               for (BackTrack.ServDelayEngine.Queued var4 : var2) {
                  this.handlePacket(var4.packet());
               }
            } finally {
               this.releasing = false;
            }
         }
      }
   }

   private void handlePacket(class_2596<?> arg) {
      if (mc.method_1562() != null && mc.field_1687 != null) {
         try {
            class_2596<class_2547> raw = (class_2596<class_2547>)arg;
            raw.method_65081(mc.method_1562());
         } catch (Throwable var3) {
         }
      }
   }

   private void updateTrackedPosition(class_2596<?> arg) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.target != null) {
         class_243 var2 = null;
         if (arg instanceof class_2684 var3) {
            class_1297 var6 = var3.method_11645(mc.field_1687);
            if (var6 == this.target && this.trackedPosition != null) {
               var2 = this.trackedPosition.method_43489(var3.method_36150(), var3.method_36151(), var3.method_36152());
            }
         } else if (arg instanceof class_2777 var4) {
            if (var4.comp_3237() == this.target.method_5628()) {
               var2 = var4.comp_3238().comp_3148();
            }
         } else if (arg instanceof class_10264 var5 && var5.comp_3223() == this.target.method_5628()) {
            var2 = var5.comp_3224().comp_3148();
         }

         if (var2 != null) {
            if (this.trackedPosition == null) {
               this.trackedPosition = new class_7422();
            }

            this.trackedPosition.method_43494(var2);
            if (this.autoRelease.isState()) {
               class_238 var8 = this.target.method_5829().method_997(var2.method_1020(this.target.method_19538()));
               double var9 = this.squaredDistanceToNearestPoint(mc.field_1724.method_19538(), var8);
               double var10 = this.squaredDistanceToNearestPoint(mc.field_1724.method_19538(), this.target.method_5829());
               if (var9 < var10) {
                  this.releasePackets(true);
               }
            }
         }
      }
   }

   private class_238 getTrackedBox() {
      return this.target != null && this.trackedPosition != null
         ? this.target.method_5829().method_997(this.trackedPosition.method_60933().method_1020(this.target.method_19538()))
         : null;
   }

   private double squaredDistanceToNearestPoint(class_243 arg, class_238 arg2) {
      double var3 = class_3532.method_15350(arg.field_1352, arg2.field_1323, arg2.field_1320);
      double var5 = class_3532.method_15350(arg.field_1351, arg2.field_1322, arg2.field_1325);
      double var7 = class_3532.method_15350(arg.field_1350, arg2.field_1321, arg2.field_1324);
      double var9 = var3 - arg.field_1352;
      double var11 = var5 - arg.field_1351;
      double var13 = var7 - arg.field_1350;
      return var9 * var9 + var11 * var11 + var13 * var13;
   }

   @EventLink
   public void onPacket(EventPacket eventPacket) {
      try {
         this.handlePacketEvent(eventPacket);
      } catch (Throwable var3) {
      }
   }

   private void handlePacketEvent(EventPacket eventPacket) {
      if (!this.releasing) {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            class_2596 var2 = eventPacket.getPacket();
            if (eventPacket.getType() == EventPacket.Type.SEND) {
               if (var2 instanceof class_2824 var3) {
                  int var4 = ((PlayerInteractEntityC2SPacketAccessor)var3).getEntityId();
                  class_1297 var5 = mc.field_1687.method_8469(var4);
                  if (var5 != null) {
                     this.setTarget(var5);
                  }
               }
            } else if (var2 instanceof class_2708 || var2 instanceof class_2724 || var2 instanceof class_2678 || var2 instanceof class_2661) {
               this.endFakeHealth();
               this.resetStateKeepGhost(true);
            } else if (!this.handleSelfPacket(eventPacket, var2)) {
               if (var2 instanceof class_2749 var6 && var6.method_11833() <= 0.0F) {
                  this.resetState(true, false);
               } else if (!this.packets.isEmpty() || this.hasValidTarget()) {
                  this.updateTrackedPosition(var2);
                  if (!(var2 instanceof class_2767) && !(var2 instanceof class_2739) && shouldDelay(var2)) {
                     eventPacket.cancel();
                     this.packets.enqueue(var2, this.target != null ? this.target.method_5628() : -1, this.delaySampler, 1024);
                  }
               }
            }
         } else {
            this.resetState(true, true);
            this.selfEngine.clear();
         }
      }
   }

   private boolean handleSelfPacket(EventPacket eventPacket, class_2596<?> arg) {
      if (!this.fakeHealth.isState() || !mc.field_1724.method_5805()) {
         return false;
      }

      if (arg instanceof class_2749 var3) {
         float var17 = var3.method_11833();
         if (var17 <= 0.0F) {
            this.endFakeHealth();
            return false;
         }

         if (!this.healthFrozen) {
            if (this.slowPacketOpponent == null) {
               return false;
            }

            this.startFakeHealth();
         }

         this.lastCombatPacketTick = mc.field_1724.field_6012;
         eventPacket.cancel();
         this.enqueueSelf(arg);
         this.handlePacket(new class_2749(this.frozenHealth, var3.method_11831(), var3.method_11834()));
         return true;
      } else {
         int var4 = mc.field_1724.method_5628();
         if (arg instanceof class_8143 var5 && var5.comp_1267() == var4) {
            if (!this.healthFrozen) {
               if (this.slowPacketOpponent == null) {
                  return false;
               }

               this.startFakeHealth();
            }

            this.lastCombatPacketTick = mc.field_1724.field_6012;
            eventPacket.cancel();
            this.enqueueSelf(arg);
            return true;
         } else if (arg instanceof class_8043 var6 && var6.comp_1202() == var4) {
            if (!this.healthFrozen) {
               if (this.slowPacketOpponent == null) {
                  return false;
               }

               this.startFakeHealth();
            }

            this.lastCombatPacketTick = mc.field_1724.field_6012;
            eventPacket.cancel();
            this.enqueueSelf(arg);
            return true;
         } else if (arg instanceof class_2663 var7 && this.healthFrozen && var7.method_11469(mc.field_1687) == mc.field_1724) {
            this.lastCombatPacketTick = mc.field_1724.field_6012;
            eventPacket.cancel();
            this.enqueueSelf(arg);
            return true;
         } else if (arg instanceof class_2739 var8 && var8.comp_1127() == var4 && this.healthFrozen) {
            List<class_7834<?>> var9 = var8.comp_1128();
            ArrayList<class_7834<?>> var10 = new ArrayList<>(var9.size());
            boolean var11 = false;

            for (class_7834 var13 : var9) {
               class_7834 var14 = var13;
               if (var13.comp_1115() == HEALTH_TRACKER_ID && HEALTH_TRACKER_ID >= 0) {
                  var14 = new class_7834(var13.comp_1115(), var13.comp_1116(), this.frozenHealth);
                  var11 = true;
               } else if (var13.comp_1115() == ABSORPTION_TRACKER_ID && ABSORPTION_TRACKER_ID >= 0) {
                  if (var13.comp_1117() instanceof Float var15) {
                     this.realAbsorption = var15;
                  }

                  var14 = new class_7834(var13.comp_1115(), var13.comp_1116(), this.frozenAbsorption);
                  var11 = true;
               }

               var10.add(var14);
            }

            if (var11) {
               eventPacket.cancel();
               this.handlePacket(new class_2739(var8.comp_1127(), var10));
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private static int resolveTrackerId(String string, String string2) {
      try {
         Class var2 = Class.forName(string);
         Field var3 = var2.getDeclaredField(string2);
         var3.setAccessible(true);
         return var3.get(null) instanceof class_2940 var5 ? var5.comp_2327() : -1;
      } catch (Throwable var6) {
         return -1;
      }
   }

   private void startFakeHealth() {
      this.healthFrozen = true;
      this.frozenHealth = mc.field_1724.method_6032();
      this.frozenAbsorption = mc.field_1724.method_6067();
      this.realAbsorption = this.frozenAbsorption;
   }

   private boolean isSlowPacketOpponentGone() {
      return this.slowPacketOpponent == null
         || !this.slowPacketOpponent.method_5805()
         || mc.field_1687.method_8469(this.slowPacketOpponent.method_5628()) != this.slowPacketOpponent;
   }

   private void endFakeHealth() {
      this.slowPacketOpponent = null;
      if (!this.healthFrozen) {
         this.flushSelfQueue();
      } else {
         this.healthFrozen = false;
         this.frozenHealth = -1.0F;
         this.frozenAbsorption = -1.0F;
         List<BackTrack.ServDelayEngine.Queued> var1 = this.selfEngine.releaseAll();
         class_2749 var2 = null;

         for (BackTrack.ServDelayEngine.Queued var4 : var1) {
            if (var4.packet() instanceof class_2749 var5) {
               var2 = var5;
            }
         }

         this.selfEngine.clear();
         if (mc.method_1562() != null && mc.field_1687 != null) {
            this.releasing = true;

            try {
               if (var2 != null && mc.field_1724 != null && mc.field_1724.method_6032() > 0.0F) {
                  this.handlePacket(var2);
               }

               if (this.realAbsorption >= 0.0F && mc.field_1724 != null) {
                  mc.field_1724.method_6073(this.realAbsorption);
               }

               this.realAbsorption = -1.0F;
            } finally {
               this.releasing = false;
            }
         }
      }
   }

   private void enqueueSelf(class_2596<?> arg) {
      if (this.selfEngine.size() >= 1024) {
         this.endFakeHealth();
      }

      this.selfEngine.enqueue(arg, mc.field_1724.method_5628(), this.selfHoldSampler, 0);
   }

   private void flushSelfQueue() {
      List<BackTrack.ServDelayEngine.Queued> var1 = this.selfEngine.releaseAll();
      if (!var1.isEmpty()) {
         if (mc.method_1562() == null) {
            this.selfEngine.clear();
         } else {
            this.releasing = true;

            try {
               for (BackTrack.ServDelayEngine.Queued var3 : var1) {
                  this.handlePacket(var3.packet());
               }
            } finally {
               this.releasing = false;
            }
         }
      }
   }

   @EventLink
   public void onAttack(EventAttackEntity eventAttackEntity) {
      try {
         if (GhostRenderUtils.isGhostEntity(eventAttackEntity.getTarget())) {
            eventAttackEntity.cancel();
            return;
         }

         if (mc.field_1724 != null && mc.field_1687 != null) {
            this.setTarget(eventAttackEntity.getTarget());
            if (eventAttackEntity.getTarget() instanceof class_1657) {
               this.slowPacketOpponent = (class_1657)eventAttackEntity.getTarget();
            }
         }
      } catch (Throwable var3) {
      }
   }

   @EventLink
   public void onUpdate(EventUpdate eventUpdate) {
      try {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            if (this.healthFrozen && (!this.fakeHealth.isState() || !mc.field_1724.method_5805() || this.isSlowPacketOpponentGone())) {
               this.endFakeHealth();
            }

            if (this.hasValidTarget()) {
               this.releasePackets(false);
            } else if (this.shouldKeepGhostTarget()) {
               if (this.trackedPosition == null) {
                  this.trackedPosition = new class_7422();
                  this.trackedPosition.method_43494(this.target.method_43389().method_60933());
               }

               this.releasePackets(false);
            } else {
               this.resetState(true, false);
            }
         } else {
            this.resetState(true, true);
         }
      } catch (Throwable var3) {
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event3DRender) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         try {
            this.renderBacktrack(event3DRender);
         } catch (Throwable var3) {
         }
      }
   }

   private void renderBacktrack(Event3DRender event3DRender) {
      if (this.trackedPosition != null && this.target != null) {
         boolean var2 = this.smoothRender.isState();
         if (var2 && this.target instanceof class_1657 var3 && this.trackedPosition != null) {
            class_243 var8 = this.trackedPosition.method_60933();
            GhostRenderUtils.renderGhost(
               event3DRender.getMatrices(),
               event3DRender.getCamera().method_19326(),
               "backtrack",
               var3,
               var8,
               Float.NaN,
               Float.NaN,
               Float.NaN,
               var3.method_18376(),
               var3.method_5715(),
               event3DRender.getTickDelta(),
               false,
               this.smoothSpeed.get(),
               this.boxAlpha.get(),
               this.realistic.isState()
            );
         }

         if (this.smoothBox.isState()) {
            class_238 var6 = this.getTrackedBox();
            if (var6 != null) {
               int var9 = this.getSafeThemeColor();
               int var5 = var9 & 16777215 | (int)(this.boxAlpha.get() * 255.0F) << 24;
               this.updateSmoothBox(
                  event3DRender,
                  var6.field_1323,
                  var6.field_1322,
                  var6.field_1321,
                  var6.field_1320,
                  var6.field_1325,
                  var6.field_1324,
                  var5,
                  var9,
                  !this.packets.isEmpty()
               );
            }
         } else if (!var2 && !this.packets.isEmpty()) {
            class_238 var7 = this.getTrackedBox();
            if (var7 != null) {
               int var10 = this.getSafeThemeColor();
               this.drawFilledBox(
                  event3DRender.getMatrices(),
                  (float)var7.field_1323,
                  (float)var7.field_1322,
                  (float)var7.field_1321,
                  (float)var7.field_1320,
                  (float)var7.field_1325,
                  (float)var7.field_1324,
                  var10,
                  var10,
                  1.0F
               );
            }
         }
      }
   }

   private void updateSmoothBox(Event3DRender event3DRender, double d, double e, double f, double g, double h, double i, int j, int k, boolean bl) {
      long var17 = System.currentTimeMillis();
      double var19;
      if (!this.smoothBoxInit) {
         this.smoothBoxInit = true;
         this.smoothBoxPos[0] = d;
         this.smoothBoxPos[1] = e;
         this.smoothBoxPos[2] = f;
         this.smoothBoxPos[3] = g;
         this.smoothBoxPos[4] = h;
         this.smoothBoxPos[5] = i;
         var19 = 0.0;
      } else {
         double var21 = Math.min((var17 - this.smoothBoxTime) / 1000.0, 0.25);
         var19 = 1.0 - Math.exp(-this.catchUpSpeed.get() * var21);
      }

      this.smoothBoxTime = var17;
      this.smoothBoxTarget[0] = d;
      this.smoothBoxTarget[1] = e;
      this.smoothBoxTarget[2] = f;
      this.smoothBoxTarget[3] = g;
      this.smoothBoxTarget[4] = h;
      this.smoothBoxTarget[5] = i;
      double var28 = 0.0;

      for (int var23 = 0; var23 < 6; var23++) {
         double var24 = this.smoothBoxTarget[var23] - this.smoothBoxPos[var23];
         double var26 = var24 < 0.0 ? -var24 : var24;
         if (var26 > var28) {
            var28 = var26;
         }

         this.smoothBoxPos[var23] = this.smoothBoxPos[var23] + var24 * var19;
      }

      if (bl || var28 > 0.01) {
         this.drawFilledBox(
            event3DRender.getMatrices(),
            (float)this.smoothBoxPos[0],
            (float)this.smoothBoxPos[1],
            (float)this.smoothBoxPos[2],
            (float)this.smoothBoxPos[3],
            (float)this.smoothBoxPos[4],
            (float)this.smoothBoxPos[5],
            j,
            k,
            1.0F
         );
      }
   }

   private void drawFilledBox(class_4587 arg, float f, float g, float h, float i, float j, float k, int l, int m, float n) {
      class_243 var11 = mc.field_1773.method_19418().method_19326();
      storeRgba(l, FILL_RGBA);
      storeRgba(m, LINE_RGBA);
      float[] var12 = FILL_RGBA;
      float[] var13 = LINE_RGBA;
      arg.method_22903();
      arg.method_22904(-var11.field_1352, -var11.field_1351, -var11.field_1350);
      Matrix4f var14 = arg.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 var15 = class_289.method_1348();
      class_287 var16 = var15.method_60827(class_5596.field_27382, class_290.field_1576);
      quad(var16, var14, var12, f, g, h, i, g, h, i, g, k, f, g, k);
      quad(var16, var14, var12, f, j, h, i, j, h, i, j, k, f, j, k);
      quad(var16, var14, var12, f, g, h, i, g, h, i, j, h, f, j, h);
      quad(var16, var14, var12, f, g, k, i, g, k, i, j, k, f, j, k);
      quad(var16, var14, var12, f, g, h, f, g, k, f, j, k, f, j, h);
      quad(var16, var14, var12, i, g, h, i, g, k, i, j, k, i, j, h);
      class_286.method_43433(var16.method_60800());
      RenderSystem.lineWidth(n);
      class_287 var17 = var15.method_60827(class_5596.field_29344, class_290.field_1576);
      line(var17, var14, var13, f, g, h, i, g, h);
      line(var17, var14, var13, i, g, h, i, g, k);
      line(var17, var14, var13, i, g, k, f, g, k);
      line(var17, var14, var13, f, g, k, f, g, h);
      line(var17, var14, var13, f, j, h, i, j, h);
      line(var17, var14, var13, i, j, h, i, j, k);
      line(var17, var14, var13, i, j, k, f, j, k);
      line(var17, var14, var13, f, j, k, f, j, h);
      line(var17, var14, var13, f, g, h, f, j, h);
      line(var17, var14, var13, i, g, h, i, j, h);
      line(var17, var14, var13, i, g, k, i, j, k);
      line(var17, var14, var13, f, g, k, f, j, k);
      class_286.method_43433(var17.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      arg.method_22909();
   }

   private static void storeRgba(int i, float[] fs) {
      fs[0] = (i >> 16 & 0xFF) / 255.0F;
      fs[1] = (i >> 8 & 0xFF) / 255.0F;
      fs[2] = (i & 0xFF) / 255.0F;
      fs[3] = (i >>> 24) / 255.0F;
   }

   private static void quad(
      class_287 arg, Matrix4f matrix4f, float[] fs, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q
   ) {
      arg.method_22918(matrix4f, f, g, h).method_22915(fs[0], fs[1], fs[2], fs[3]);
      arg.method_22918(matrix4f, i, j, k).method_22915(fs[0], fs[1], fs[2], fs[3]);
      arg.method_22918(matrix4f, l, m, n).method_22915(fs[0], fs[1], fs[2], fs[3]);
      arg.method_22918(matrix4f, o, p, q).method_22915(fs[0], fs[1], fs[2], fs[3]);
   }

   private static void line(class_287 arg, Matrix4f matrix4f, float[] fs, float f, float g, float h, float i, float j, float k) {
      arg.method_22918(matrix4f, f, g, h).method_22915(fs[0], fs[1], fs[2], fs[3]);
      arg.method_22918(matrix4f, i, j, k).method_22915(fs[0], fs[1], fs[2], fs[3]);
   }

   private int getSafeThemeColor() {
      return polar.INSTANCE != null && polar.INSTANCE.themeStorage != null ? ColorUtils.getThemeColor(0) : -1;
   }

   private void drawBoxOutline(class_4587 arg, class_238 arg2, int i, float f) {
      class_243 var5 = mc.field_1773.method_19418().method_19326();
      float[] var6 = ColorUtils.rgba(i);
      arg.method_22903();
      arg.method_22904(-var5.field_1352, -var5.field_1351, -var5.field_1350);
      Matrix4f var7 = arg.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      RenderSystem.lineWidth(f);
      class_289 var8 = class_289.method_1348();
      class_287 var9 = var8.method_60827(class_5596.field_29344, class_290.field_1576);
      float var10 = (float)arg2.field_1323;
      float var11 = (float)arg2.field_1322;
      float var12 = (float)arg2.field_1321;
      float var13 = (float)arg2.field_1320;
      float var14 = (float)arg2.field_1325;
      float var15 = (float)arg2.field_1324;
      var9.method_22918(var7, var10, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var12).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var13, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var11, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      var9.method_22918(var7, var10, var14, var15).method_22915(var6[0], var6[1], var6[2], var6[3]);
      class_286.method_43433(var9.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      arg.method_22909();
   }

   public static final class ServDelayEngine {
      private final LinkedHashSet<BackTrack.ServDelayEngine.Queued> packets = new LinkedHashSet<>();

      public synchronized void clear() {
         this.packets.clear();
      }

      public synchronized boolean isEmpty() {
         return this.packets.isEmpty();
      }

      public synchronized int size() {
         return this.packets.size();
      }

      public synchronized boolean hasEntity(int i) {
         if (i >= 0) {
            for (BackTrack.ServDelayEngine.Queued var3 : this.packets) {
               if (var3.entityId() == i) {
                  return true;
               }
            }
         }

         return false;
      }

      public synchronized int entityCount(int i) {
         int var2 = 0;
         if (i >= 0) {
            for (BackTrack.ServDelayEngine.Queued var4 : this.packets) {
               if (var4.entityId() == i) {
                  var2++;
               }
            }
         }

         return var2;
      }

      public synchronized void enqueue(class_2596<?> arg, int i, BackTrack.ServDelayEngine.ReleaseSampler releaseSampler, int j) {
         if (j > 0 && this.packets.size() >= j) {
            Iterator<BackTrack.ServDelayEngine.Queued> var5 = this.packets.iterator();
            if (var5.hasNext()) {
               var5.next();
               var5.remove();
            }
         }

         long var11 = System.currentTimeMillis();
         long var7 = Math.max(0L, releaseSampler.releaseDelay(i, arg));
         long var9 = var7 >= 4611686018427387903L ? Long.MAX_VALUE : var11 + var7;
         this.packets.add(new BackTrack.ServDelayEngine.Queued(arg, i, var11, var9));
      }

      public synchronized List<BackTrack.ServDelayEngine.Queued> releaseAged() {
         return this.drain(queued -> System.currentTimeMillis() >= queued.releaseAt());
      }

      public synchronized List<BackTrack.ServDelayEngine.Queued> releaseAll() {
         return this.drain(queued -> true);
      }

      public synchronized List<BackTrack.ServDelayEngine.Queued> releaseEntity(int i) {
         return i >= 0 ? this.drain(queued -> queued.entityId() == i) : List.of();
      }

      private List<BackTrack.ServDelayEngine.Queued> drain(Predicate<BackTrack.ServDelayEngine.Queued> predicate) {
         ArrayList<BackTrack.ServDelayEngine.Queued> var2 = null;
         Iterator<BackTrack.ServDelayEngine.Queued> var3 = this.packets.iterator();

         while (var3.hasNext()) {
            BackTrack.ServDelayEngine.Queued var4 = var3.next();
            if (predicate.test(var4)) {
               if (var2 == null) {
                  var2 = new ArrayList<>();
               }

               var2.add(var4);
               var3.remove();
            }
         }

         return var2 != null ? var2 : List.of();
      }

      public record Queued(class_2596<?> packet, int entityId, long enqueuedAt, long releaseAt) {
      }

      public interface ReleaseSampler {
         long releaseDelay(int var1, class_2596<?> var2);
      }
   }
}
