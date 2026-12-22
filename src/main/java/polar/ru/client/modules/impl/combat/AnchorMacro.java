package polar.ru.client.modules.impl.combat;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.class_1268;
import net.minecraft.class_1713;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2885;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.extra.AnchorSwitch;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AnchorMacro extends Module {
   public static final AnchorMacro INSTANCE = new AnchorMacro();
   private static final int P_SHIELD = 0;
   private static final int P_CHARGE = 1;
   private static final int P_DETONATE = 2;
   private static final int P_VERIFY = 3;
   private static final int MAX_KNOWN = 256;
   private final FloatSetting range = new FloatSetting("Range", 4.5F, 2.0F, 8.0F, 0.1F);
   private final FloatSetting stepDelay = new FloatSetting("Step Delay", 1.0F, 0.0F, 10.0F, 1.0F);
   private final BooleanSetting silentRotation = new BooleanSetting("Silent Rotation", true);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private final BooleanSetting chatInfo = new BooleanSetting("Chat Info", true);
   private final BooleanSetting autoMoveDust = new BooleanSetting("Auto Move Glowstone", true);
   private final BooleanSetting safeAnchor = new BooleanSetting("Safe Anchor", false);
   private final BooleanSetting grimSafe = new BooleanSetting("Grim Safe", true);
   private final BooleanSetting randomize = new BooleanSetting("Randomize", true);
   private final FloatSetting maxReach = new FloatSetting("Max Reach", 4.0F, 3.0F, 4.5F, 0.1F);
   private final Random rand = new Random();
   private boolean running;
   private int phase;
   private int wait;
   private int stepTicks;
   private int totalTicks;
   private int chargeTries;
   private int detonateTries;
   private int noHit;
   private int now;
   private class_2338 anchor;
   private final Set<class_2338> mine = new HashSet<>();
   private final Set<class_2338> known = new HashSet<>();
   private class_2338 candClick;
   private class_2338 candOffset;
   private int candAge;
   private class_2338 pendingPlace;
   private int pendingAge;
   private class_243 aimPoint;
   private int aimTicks;
   private int aimNeed;
   private int aimLast;

   private AnchorMacro() {
      super(
         "AnchorMacro",
         "You place the respawn anchor - the macro packs ONE glowstone BLOCK into it (never dust), verifies the charge and detonates it",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(
         this.range,
         this.stepDelay,
         this.silentRotation,
         this.swing,
         this.chatInfo,
         this.autoMoveDust,
         this.safeAnchor,
         this.grimSafe,
         this.randomize,
         this.maxReach
      );
   }

   @Override
   public void onEnable() {
      this.abort();
      this.mine.clear();
      this.known.clear();
      this.candClick = this.candOffset = this.pendingPlace = null;
      this.candAge = this.pendingAge = 0;
      super.onEnable();
      this.info("wlaczony - postaw anchor: naladowanie + detonacja, TYLKO twoje anchory wybuchaja (wymagany blok glowstone, dziala poza Netherem)");
   }

   @Override
   public void onDisable() {
      this.abort();
      super.onDisable();
   }

   private void info(String var1) {
      if (this.chatInfo.isState() && mc.field_1724 != null) {
         ChatUtils.sendMessage("AnchorMacro: " + var1);
      }
   }

   private void abort() {
      AnchorSwitch.restore();
      this.running = false;
      this.phase = 1;
      this.wait = 0;
      this.stepTicks = 0;
      this.totalTicks = 0;
      this.noHit = 0;
      this.anchor = null;
      this.aimPoint = null;
   }

   private void finish() {
      this.abort();
      this.wait = 0;
   }

   @EventLink
   public void onPacketSend(EventPacket var1) {
      if (var1.getType() == EventPacket.Type.SEND) {
         if (var1.getPacket() instanceof class_2885 var3) {
            class_746 var4 = mc.field_1724;
            if (var4 != null && mc.field_1687 != null) {
               class_1799 var5 = var3.method_12546() == class_1268.field_5810 ? var4.method_6079() : var4.method_6047();
               if (var5.method_7909() == class_1802.field_23141) {
                  class_3965 var6 = var3.method_12543();
                  class_2338 var7 = var6.method_17777();
                  if (mc.field_1687.method_8320(var7).method_26204() != class_2246.field_23152) {
                     this.candClick = var7;
                     this.candOffset = var7.method_10093(var6.method_17780());
                     this.candAge = 0;
                  }
               }
            }
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      try {
         this.tick();
      } catch (Throwable var3) {
         var3.printStackTrace();
         this.abort();
      }
   }

   private void tick() {
      class_746 var1 = mc.field_1724;
      if (var1 != null && mc.field_1687 != null && mc.field_1761 != null) {
         this.now++;
         if (false) {
            if (this.running) {
               this.abort();
            }
         } else if (mc.field_1755 == null) {
            this.maintainMine();
            this.confirmOwnPlacements();
            if (!this.running) {
               this.capturePendingPlace();
               this.checkPending();
               if (!this.running) {
                  this.checkCrosshairOwn();
               }
            } else {
               this.capturePendingPlace();
               if (++this.totalTicks > 90) {
                  this.info("timeout - przerywam");
                  this.finish();
               } else {
                  switch (this.phase) {
                     case 0:
                        this.doShield();
                        break;
                     case 1:
                        this.doCharge();
                        break;
                     case 2:
                        this.doDetonate();
                        break;
                     default:
                        this.doVerify();
                  }
               }
            }
         }
      } else {
         this.abort();
      }
   }

   private void maintainMine() {
      this.mine.removeIf(var1 -> !this.isAnchorAt(var1));
      if (this.mine.size() > 256) {
         this.mine.clear();
      }

      if (this.known.size() > 256) {
         this.known.clear();
      }
   }

   private void confirmOwnPlacements() {
      if (this.candClick != null || this.candOffset != null) {
         if (++this.candAge > 40) {
            this.candClick = this.candOffset = null;
            this.candAge = 0;
         } else {
            class_2338 var1 = null;
            if (this.candClick != null && this.isAnchorAt(this.candClick) && this.inTrigger(this.candClick)) {
               var1 = this.candClick;
            } else if (this.candOffset != null && this.isAnchorAt(this.candOffset) && this.inTrigger(this.candOffset)) {
               var1 = this.candOffset;
            }

            if (var1 != null) {
               this.mine.add(var1);
               if (!this.running) {
                  this.candClick = this.candOffset = null;
                  this.start(var1);
               }
            }
         }
      }
   }

   private void capturePendingPlace() {
      class_2338 var1 = null;
      class_239 var2 = mc.field_1765;
      if (this.holdingAnchor() && var2 != null && var2.method_17783() == class_240.field_1332 && var2 instanceof class_3965 var3) {
         class_2338 var4 = var3.method_17777();
         class_2338 var5 = mc.field_1687.method_8320(var4).method_45474() ? var4 : var4.method_10093(var3.method_17780());
         class_2680 var6 = mc.field_1687.method_8320(var5);
         if ((var6.method_26215() || var6.method_45474()) && this.inTrigger(var5)) {
            var1 = var5;
         }
      }

      if (var1 != null) {
         if (!var1.equals(this.pendingPlace)) {
            this.pendingAge = 0;
         }

         this.pendingPlace = var1;
      } else if (this.pendingPlace != null && ++this.pendingAge > 12) {
         this.pendingPlace = null;
         this.pendingAge = 0;
      }
   }

   private void checkPending() {
      if (this.pendingPlace != null && this.isAnchorAt(this.pendingPlace) && this.inTrigger(this.pendingPlace)) {
         class_2338 var1 = this.pendingPlace;
         this.pendingPlace = null;
         this.pendingAge = 0;
         this.mine.add(var1);
         this.start(var1);
      }
   }

   private void checkCrosshairOwn() {
      class_239 var1 = mc.field_1765;
      if (var1 != null && var1.method_17783() == class_240.field_1332 && var1 instanceof class_3965) {
         class_2338 var2 = ((class_3965)var1).method_17777();
         if (this.mine.contains(var2) && this.isAnchorAt(var2) && this.charges(var2) == 0 && this.inTrigger(var2)) {
            this.start(var2);
         }
      }
   }

   private void start(class_2338 var1) {
      if (!this.running && this.isAnchorAt(var1)) {
         if (mc.field_1687.method_27983() == class_1937.field_25180) {
            if (this.known.add(var1)) {
               this.info("Nether - anchor ustawi punkt odrodzenia zamiast wybuchac, makro pomija");
            }
         } else if (this.findAnywhere(class_1802.field_8801) == -1) {
            if (this.known.add(var1)) {
               this.info("brak BLOKU glowstone w ekwipunku - dorzuc i postaw kolejny anchor");
            }
         } else {
            this.known.add(var1);
            this.anchor = var1;
            this.running = true;
            this.wait = 0;
            this.stepTicks = 0;
            this.totalTicks = 0;
            this.noHit = 0;
            this.chargeTries = 0;
            this.detonateTries = 0;
            this.aimPoint = null;
            this.phase = this.safeAnchor.isState() ? 0 : 1;
            this.info("anchor wykryty - pakuje jeden blok glowstone");
         }
      }
   }

   private int delayTicks() {
      int var1 = (int)this.stepDelay.get();
      if (this.randomize.isState() && var1 > 0 && this.rand.nextInt(3) == 0) {
         var1++;
      }

      return var1;
   }

   private void doShield() {
      if (!this.isAnchorAt(this.anchor)) {
         this.finish();
      } else {
         class_2350 var1 = this.anchorFace(this.anchor);
         class_2338 var2 = this.anchor.method_10093(var1);
         class_2680 var3 = mc.field_1687.method_8320(var2);
         int var4 = this.shieldSlot();
         class_3965 var5 = (var3.method_26215() || var3.method_45474()) && this.inTrigger(var2) && var4 != -1 ? this.bestHit(this.anchor, false) : null;
         if (var5 == null) {
            this.phase = 1;
            this.aimPoint = null;
         } else if (this.aim(var5.method_17784())) {
            AnchorSwitch.interact(var4, var5, this.swing.isState());
            this.info("Safe Anchor: postawiono oslonke");
            this.phase = 1;
            this.aimPoint = null;
            this.wait = this.delayTicks();
         }
      }
   }

   private void doCharge() {
      if (!this.isAnchorAt(this.anchor)) {
         this.finish();
      } else if (this.charges(this.anchor) > 0) {
         this.toDetonate();
      } else if (this.wait > 0) {
         this.wait--;
      } else if (++this.stepTicks > 20) {
         this.finish();
      } else {
         int var1 = this.ensureGlowstoneInHotbar();
         if (var1 == -1) {
            this.info("brak BLOKU glowstone w ekwipunku");
            this.finish();
         } else {
            class_3965 var2 = this.bestHit(this.anchor, !this.grimSafe.isState());
            if (var2 == null) {
               if (++this.noHit > 6) {
                  this.info("brak widocznej sciany anchora");
                  this.finish();
               }
            } else if (this.aim(var2.method_17784())) {
               AnchorSwitch.interact(var1, var2, this.swing.isState());
               if (this.charges(this.anchor) > 0) {
                  this.toDetonate();
               } else {
                  this.wait = 2;
                  if (++this.chargeTries > 3) {
                     this.info("nie udalo sie naladowac");
                     this.finish();
                  }
               }
            }
         }
      }
   }

   private void toDetonate() {
      this.phase = 2;
      this.stepTicks = 0;
      this.noHit = 0;
      this.wait = this.delayTicks();
      if (this.wait == 0) {
         this.doDetonate();
      }
   }

   private void doDetonate() {
      if (!this.isAnchorAt(this.anchor)) {
         this.finish();
      } else if (this.charges(this.anchor) <= 0) {
         this.phase = 1;
         this.stepTicks = 0;
         this.wait = 0;
      } else if (this.wait > 0) {
         this.wait--;
      } else {
         int var1 = this.detonateSlot();
         if (var1 == -1) {
            this.info("brak przedmiotu do detonacji");
            this.finish();
         } else {
            class_3965 var2 = this.bestHit(this.anchor, !this.grimSafe.isState());
            if (var2 == null) {
               if (++this.noHit > 6) {
                  this.finish();
               }
            } else if (this.aim(var2.method_17784())) {
               AnchorSwitch.interact(var1, var2, this.swing.isState());
               this.phase = 3;
               this.stepTicks = 0;
            }
         }
      }
   }

   private void doVerify() {
      if (!this.isAnchorAt(this.anchor)) {
         this.info("anchor zdetonowany");
         this.finish();
      } else {
         if (++this.stepTicks >= 4) {
            if (++this.detonateTries > 2) {
               this.info("detonacja nie potwierdzona");
               this.finish();
               return;
            }

            this.phase = this.charges(this.anchor) > 0 ? 2 : 1;
            this.stepTicks = 0;
            this.wait = 0;
         }
      }
   }

   private boolean aim(class_243 var1) {
      if (this.aimPoint != null && !(this.aimPoint.method_1025(var1) > 0.36)) {
         this.rotateTo(var1);
         if (this.aimLast != this.now) {
            this.aimTicks++;
            this.aimLast = this.now;
         }

         return this.aimTicks >= this.aimNeed;
      } else {
         this.aimPoint = var1;
         this.aimTicks = 0;
         this.aimLast = this.now;
         this.aimNeed = (this.grimSafe.isState() ? 1 : 0) + (this.randomize.isState() && this.rand.nextInt(4) == 0 ? 1 : 0);
         this.rotateTo(var1);
         return this.aimNeed <= 0;
      }
   }

   private void rotateTo(class_243 var1) {
      class_746 var2 = mc.field_1724;
      Rotation var3 = RotationUtils.fromVec3d(var1.method_1020(var2.method_33571()));
      if (this.silentRotation.isState()) {
         RotationStorage.update(var3, 360.0F, 360.0F, 360.0F, 360.0F, 1, 2, false);
      } else {
         var2.method_36456(var3.getYaw());
         var2.method_36457(var3.getPitch());
      }
   }

   private class_3965 ray(class_243 var1, class_243 var2) {
      return mc.field_1687.method_17742(new class_3959(var1, var2, class_3960.field_17559, class_242.field_1348, mc.field_1724));
   }

   private boolean hits(class_3965 var1, class_2338 var2, class_243 var3) {
      return var1 != null
         && var1.method_17783() == class_240.field_1332
         && var1.method_17777().equals(var2)
         && Math.sqrt(var1.method_17784().method_1025(var3)) <= this.maxReach.get();
   }

   private class_3965 bestHit(class_2338 var1, boolean var2) {
      class_243 var3 = mc.field_1724.method_33571();
      if (this.aimPoint != null) {
         class_3965 var4 = this.ray(var3, this.aimPoint);
         if (this.hits(var4, var1, var3)) {
            return new class_3965(var4.method_17784(), var4.method_17780(), var1, false);
         }
      }

      class_239 var28 = mc.field_1765;
      if (var28 != null
         && var28.method_17783() == class_240.field_1332
         && var28 instanceof class_3965 var5
         && var5.method_17777().equals(var1)
         && Math.sqrt(var5.method_17784().method_1025(var3)) <= this.maxReach.get()) {
         return new class_3965(var5.method_17784(), var5.method_17780(), var1, false);
      } else {
         class_243 var29 = class_243.method_24953(var1);
         double var6 = Double.MAX_VALUE;
         class_3965 var8 = null;

         for (class_2350 var12 : class_2350.values()) {
            int var13 = var12.method_10148();
            int var14 = var12.method_10164();
            int var15 = var12.method_10165();
            double var16 = this.randomize.isState() ? 0.28 : 0.0;
            double var18 = var13 == 0 ? (this.rand.nextDouble() * 2.0 - 1.0) * var16 : 0.0;
            double var20 = var14 == 0 ? (this.rand.nextDouble() * 2.0 - 1.0) * var16 : 0.0;
            double var22 = var15 == 0 ? (this.rand.nextDouble() * 2.0 - 1.0) * var16 : 0.0;
            class_243 var24 = var29.method_1031(var13 * 0.499 + var18, var14 * 0.499 + var20, var15 * 0.499 + var22);
            class_3965 var25 = this.ray(var3, var24);
            if (this.hits(var25, var1, var3)) {
               double var26 = var25.method_17784().method_1025(var3);
               if (var26 < var6) {
                  var6 = var26;
                  var8 = new class_3965(var25.method_17784(), var25.method_17780(), var1, false);
               }
            }
         }

         if (var8 == null && var2) {
            class_2350 var30 = this.anchorFace(var1);
            return new class_3965(
               var29.method_1031(var30.method_10148() * 0.499, var30.method_10164() * 0.499, var30.method_10165() * 0.499), var30, var1, false
            );
         } else {
            return var8;
         }
      }
   }

   private class_2350 anchorFace(class_2338 var1) {
      class_243 var2 = mc.field_1724.method_33571();
      double var3 = var2.field_1352 - (var1.method_10263() + 0.5);
      double var5 = var2.field_1351 - (var1.method_10264() + 0.5);
      double var7 = var2.field_1350 - (var1.method_10260() + 0.5);
      double var9 = Math.abs(var3);
      double var11 = Math.abs(var5);
      double var13 = Math.abs(var7);
      if (var9 >= var11 && var9 >= var13) {
         return var3 > 0.0 ? class_2350.field_11034 : class_2350.field_11039;
      } else if (var11 >= var9 && var11 >= var13) {
         return var5 > 0.0 ? class_2350.field_11036 : class_2350.field_11033;
      } else {
         return var7 > 0.0 ? class_2350.field_11035 : class_2350.field_11043;
      }
   }

   private boolean inTrigger(class_2338 var1) {
      double var2 = this.range.get() + 1.0;
      return mc.field_1724.method_33571().method_1025(class_243.method_24953(var1)) <= var2 * var2;
   }

   private boolean isAnchorAt(class_2338 var1) {
      return var1 != null && mc.field_1687.method_8320(var1).method_26204() == class_2246.field_23152;
   }

   private int charges(class_2338 var1) {
      class_2680 var2 = mc.field_1687.method_8320(var1);
      return !var2.method_28498(class_4969.field_23153) ? 0 : (Integer)var2.method_11654(class_4969.field_23153);
   }

   private boolean holdingAnchor() {
      return mc.field_1724.method_6047().method_7909() == class_1802.field_23141 || mc.field_1724.method_6079().method_7909() == class_1802.field_23141;
   }

   private int hotbarSlot(class_1792 var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (mc.field_1724.method_31548().method_5438(var2).method_7909() == var1) {
            return var2;
         }
      }

      return -1;
   }

   private int findAnywhere(class_1792 var1) {
      for (int var2 = 0; var2 < 36; var2++) {
         if (mc.field_1724.method_31548().method_5438(var2).method_7909() == var1) {
            return var2;
         }
      }

      return -1;
   }

   private int ensureGlowstoneInHotbar() {
      int var1 = this.hotbarSlot(class_1802.field_8801);
      if (var1 != -1) {
         return var1;
      }

      if (!this.autoMoveDust.isState()) {
         return -1;
      }

      int var2 = this.findAnywhere(class_1802.field_8801);
      if (var2 == -1) {
         return -1;
      }

      class_746 var3 = mc.field_1724;
      int var4 = -1;

      for (int var5 = 0; var5 < 9; var5++) {
         if (var3.method_31548().method_5438(var5).method_7960() && var5 != var3.method_31548().field_7545) {
            var4 = var5;
            break;
         }
      }

      if (var4 == -1) {
         var4 = (var3.method_31548().field_7545 + 1) % 9;
      }

      try {
         mc.field_1761.method_2906(var3.field_7498.field_7763, var2 < 9 ? 36 + var2 : var2, var4, class_1713.field_7791, var3);
      } catch (Throwable var6) {
         return -1;
      }

      this.info("przeniesiono glowstone na slot " + (var4 + 1));
      return this.hotbarSlot(class_1802.field_8801);
   }

   private int detonateSlot() {
      int var1 = mc.field_1724.method_31548().field_7545;
      if (mc.field_1724.method_31548().method_5438(var1).method_7909() != class_1802.field_8801) {
         return var1;
      }

      for (int var2 = 0; var2 < 9; var2++) {
         if (mc.field_1724.method_31548().method_5438(var2).method_7909() != class_1802.field_8801) {
            return var2;
         }
      }

      return -1;
   }

   private boolean shieldItem(class_1792 var1) {
      return var1 instanceof class_1747 && var1 != class_1802.field_8801 && var1 != class_1802.field_23141;
   }

   private int shieldSlot() {
      int var1 = mc.field_1724.method_31548().field_7545;
      if (this.shieldItem(mc.field_1724.method_31548().method_5438(var1).method_7909())) {
         return var1;
      }

      int var2 = -1;

      for (int var3 = 0; var3 < 9; var3++) {
         class_1792 var4 = mc.field_1724.method_31548().method_5438(var3).method_7909();
         if (this.shieldItem(var4)) {
            if (var4 == class_1802.field_8281) {
               return var3;
            }

            if (var2 == -1) {
               var2 = var3;
            }
         }
      }

      return var2;
   }
}
