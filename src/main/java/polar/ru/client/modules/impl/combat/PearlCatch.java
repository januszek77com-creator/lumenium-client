package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2868;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.extra.HardenUtil;
import polar.ru.client.modules.impl.movement.Sprint;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class PearlCatch extends Module {
   public static final PearlCatch INSTANCE = new PearlCatch();
   private static final int PHASE_IDLE = 0;
   private static final int PHASE_WIND = 1;
   private static final int PHASE_RETURN = 2;
   private final BindSetting clutchKey = new BindSetting("Clutch Button", -1);
   private final ModeSetting pearlDirection = new ModeSetting("Pearl Direction", "Up", "Up", "Look");
   private final ModeSetting windDirection = new ModeSetting("Wind Direction", "Up", "Up", "Feet", "Look");
   private final FloatSetting windDelay = new FloatSetting("Wind Delay", 2.0F, 0.0F, 20.0F, 1.0F);
   private final FloatSetting cooldown = new FloatSetting("Cooldown", 800.0F, 0.0F, 5000.0F, 100.0F);
   private final BooleanSetting silentRotation = new BooleanSetting("Silent Rotation", true);
   private final BooleanSetting grimSafe = new BooleanSetting("Grim Safe", true);
   private int phase = 0;
   private int phaseTicks = 0;
   private int windWaitTicks = 0;
   private int prevSlot = -1;
   private boolean sprintPaused = false;
   private long lastClutchMs = 0L;
   private int pendingPearlSlot = -1;
   private int serverSlot = -1;

   private PearlCatch() {
      super(
         "Auto Pearl Catch",
         "On a button press silently throws an ender pearl and then a wind charge upward, so the wind burst boosts the pearl and teleports you high up",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.clutchKey, this.pearlDirection, this.windDirection, this.windDelay, this.cooldown, this.silentRotation, this.grimSafe);
   }

   @Override
   public void onDisable() {
      this.phase = 0;
      this.phaseTicks = 0;
      this.windWaitTicks = 0;
      this.pendingPearlSlot = -1;
      this.stopSprintPause();
      super.onDisable();
   }

   @EventLink
   public void onBinding(EventBinding event) {
      if (mc.field_1755 == null
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.method_1562() != null
         && mc.field_1761 != null
         && !mc.field_1724.method_7325()
         && !mc.field_1724.method_6115()
         && this.phase == 0
         && event.getKey() == this.clutchKey.getKey()
         && System.currentTimeMillis() - this.lastClutchMs >= (long)this.cooldown.get()) {
         int pearlSlot = this.findHotbarSlot(class_1802.field_8634);
         int windSlot = this.findHotbarSlot(class_1802.field_49098);
         if (pearlSlot != -1 || windSlot != -1) {
            this.prevSlot = mc.field_1724.method_31548().field_7545;
            this.phase = 1;
            this.phaseTicks = 0;
            this.windWaitTicks = Math.max(0, Math.round(this.windDelay.get()));
            this.serverSlot = this.prevSlot;
            if (this.grimSafe.isState()) {
               this.windWaitTicks = Math.max(2, this.windWaitTicks);
            }

            this.lastClutchMs = System.currentTimeMillis();
            if (this.pearlDirection.is("Up")) {
               this.rotateUp();
            }

            if (this.grimSafe.isState()) {
               mc.field_1724.method_5728(false);
               this.pauseSprint();
            }

            if (pearlSlot != -1) {
               if (this.grimSafe.isState() && this.pearlDirection.is("Up")) {
                  this.pendingPearlSlot = pearlSlot;
               } else {
                  this.throwFromSlot(pearlSlot);
               }
            }
         }
      }
   }

   @EventLink
   public void onInput(EventMoveInput event) {
      if (this.grimSafe.isState() && mc.field_1724 != null && this.phase != 0) {
         mc.field_1724.method_5728(false);
         event.setForward(0.0F);
         event.setStrafe(0.0F);
         event.setJump(false);
         event.setSneak(false);
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.phase != 0) {
         this.phaseTicks++;
         if (this.pendingPearlSlot != -1) {
            int slot = this.pendingPearlSlot;
            this.pendingPearlSlot = -1;
            this.throwFromSlot(slot);
         }

         if (this.phase == 1) {
            if (this.phaseTicks >= this.windWaitTicks) {
               int windSlot = this.findHotbarSlot(class_1802.field_49098);
               if (windSlot != -1) {
                  if (this.windDirection.is("Feet")) {
                     this.rotatePitch(85.0F);
                  } else if (this.windDirection.is("Up")) {
                     this.rotateUp();
                  }

                  this.throwFromSlot(windSlot);
               }

               this.phase = 2;
               this.phaseTicks = 0;
            }
         } else if (this.phase == 2 && this.phaseTicks >= 2) {
            if (this.prevSlot != -1 && mc.method_1562() != null && this.serverSlot != this.prevSlot) {
               mc.method_1562().method_52787(new class_2868(this.prevSlot));
            }

            this.serverSlot = -1;
            this.prevSlot = -1;
            this.stopSprintPause();
            this.phase = 0;
            this.phaseTicks = 0;
         }
      }
   }

   private void rotateUp() {
      this.rotatePitch(-90.0F);
   }

   private void rotatePitch(float pitch) {
      if (mc.field_1724 != null) {
         Rotation target = new Rotation(mc.field_1724.method_36454(), pitch);
         if (this.silentRotation.isState()) {
            RotationStorage.update(target, 360.0F, 360.0F, 45.0F, 45.0F, 12, 2, false);
         } else {
            mc.field_1724.method_36457(Math.max(-90.0F, Math.min(90.0F, pitch)));
         }
      }
   }

   private void throwFromSlot(int slot) {
      HardenUtil.pearlThrow(slot);
   }

   private int findHotbarSlot(class_1792 item) {
      if (mc.field_1724 == null) {
         return -1;
      }

      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (!stack.method_7960() && stack.method_31574(item)) {
            return i;
         }
      }

      return -1;
   }

   private void pauseSprint() {
      if (!this.sprintPaused) {
         Sprint.pushPause(1000L);
         this.sprintPaused = true;
      }
   }

   private void stopSprintPause() {
      if (this.sprintPaused) {
         this.sprintPaused = false;
         Sprint.popPause();
      }
   }
}
