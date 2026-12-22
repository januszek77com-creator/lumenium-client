package polar.ru.client.modules.impl.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2848;
import net.minecraft.class_2828.class_2829;
import net.minecraft.class_2828.class_2830;
import net.minecraft.class_2848.class_2849;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class Criticals extends Module {
   public static final Criticals INSTANCE = new Criticals();
   private final BooleanSetting multitask = new BooleanSetting("Multitask", true);
   private final ModeSetting mode = new ModeSetting("Mode", "Packet", "Packet", "PacketStrict", "Vanilla", "Grim", "GrimV3", "LowHop");
   private final BooleanSetting phaseOnly = new BooleanSetting("PhasedOnly", false);
   private final BooleanSetting wallsOnly = new BooleanSetting("WallsOnly", false);
   private final BooleanSetting moveFix = new BooleanSetting("MoveFix", false);
   private long lastAttackMs = 0L;
   private boolean postUpdateGround;
   private boolean postUpdateSprint;
   private static volatile boolean failureReported = false;

   private Criticals() {
      super("Criticals", "Modifies attacks to always land critical hits", Module.ModuleCategory.COMBAT);
      this.addSettings(this.multitask, this.mode, this.phaseOnly, this.wallsOnly, this.moveFix);
   }

   @Override
   public void onEnable() {
      this.postUpdateGround = false;
      this.postUpdateSprint = false;
      this.lastAttackMs = 0L;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.postUpdateGround = false;
      this.postUpdateSprint = false;
      super.onDisable();
   }

   public String getModuleData() {
      return this.mode.getCurrent();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null) {
         this.postUpdateGround = false;
         this.postUpdateSprint = false;
      } else {
         if (this.postUpdateGround) {
            mc.field_1724
               .field_3944
               .method_52787(new class_2829(mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321(), false, false));
            this.postUpdateGround = false;
         }

         if (this.postUpdateSprint) {
            mc.field_1724.field_3944.method_52787(new class_2848(mc.field_1724, class_2849.field_12981));
            this.postUpdateSprint = false;
         }
      }
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      try {
         this.onAttackInner(event);
      } catch (Throwable var3) {
         reportFailure(var3);
         this.postUpdateGround = false;
         this.postUpdateSprint = false;
      }
   }

   private void onAttackInner(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (AutoCrystal.INSTANCE.isEnable()) {
            return;
         }

         if (!this.multitask.isState()
            && (
               AutoTrap.INSTANCE.isEnable()
                  || AutoWeb.INSTANCE.isEnable()
                  || SelfTrap.INSTANCE.isEnable()
                  || AutoTrapV2.INSTANCE.isEnable()
                  || AutoWebV2.INSTANCE.isEnable()
                  || SelfTrapV2.INSTANCE.isEnable()
            )) {
            return;
         }

         class_1297 e = event.getTarget();
         if (e == null || !e.method_5805() || !(e instanceof class_1309)) {
            return;
         }

         if (mc.field_1724.method_3144()
            || mc.field_1724.method_6128()
            || mc.field_1724.method_5799()
            || mc.field_1724.method_5771()
            || mc.field_1724.method_21754()
            || mc.field_1724.method_6059(class_1294.field_5919)) {
            return;
         }

         this.postUpdateSprint = mc.field_1724.method_5624();
         if (this.postUpdateSprint) {
            mc.field_1724.field_3944.method_52787(new class_2848(mc.field_1724, class_2849.field_12985));
         }

         this.attackSpoofJump(e);
      }
   }

   private void attackSpoofJump(class_1297 e) {
      double x = mc.field_1724.method_23317();
      double y = mc.field_1724.method_23318();
      double z = mc.field_1724.method_23321();
      ThreadLocalRandom random = ThreadLocalRandom.current();
      String var9 = this.mode.getCurrent();
      switch (var9) {
         case "Vanilla":
            if (mc.field_1724.method_24828() && !mc.field_1724.field_3913.field_54155.comp_3163()) {
               double d = 1.0E-7 + 1.0E-7 * (1.0 + random.nextInt(random.nextBoolean() ? 34 : 43));
               this.sendPosition(x, y + 0.1016F + d * 3.0, z, false);
               this.sendPosition(x, y + 0.0202F + d * 2.0, z, false);
               this.sendPosition(x, y + 3.239E-4 + d, z, false);
               mc.field_1724.method_7277(e);
            }
            break;
         case "Packet":
            if (mc.field_1724.method_24828() && !mc.field_1724.field_3913.field_54155.comp_3163()) {
               this.sendPosition(x, y + 0.0625, z, false);
               this.sendPosition(x, y, z, false);
               mc.field_1724.method_7277(e);
            }
            break;
         case "PacketStrict":
            if (this.attackTimerPassed(500L) && mc.field_1724.method_24828() && !mc.field_1724.field_3913.field_54155.comp_3163()) {
               this.sendPosition(x, y + 1.1E-7F, z, false);
               this.sendPosition(x, y + 1.0E-8F, z, false);
               this.postUpdateGround = true;
               this.resetAttackTimer();
            }
            break;
         case "Grim":
            if (this.phaseOnly.isState() && (this.wallsOnly.isState() ? !this.isDoublePhased() : !this.isPhased())) {
               return;
            }

            if (this.moveFix.isState() && this.isMovingInput()) {
               return;
            }

            if (this.attackTimerPassed(250L) && mc.field_1724.method_24828() && !mc.field_1724.method_20448()) {
               float yaw = this.getServerYaw();
               float pitch = this.getServerPitch();
               this.sendFull(x, y + 0.0625, z, yaw, pitch, false);
               this.sendFull(x, y + 0.0625013579, z, yaw, pitch, false);
               this.sendFull(x, y + 1.3579E-6, z, yaw, pitch, false);
               this.resetAttackTimer();
            }
            break;
         case "GrimV3":
            if (this.phaseOnly.isState() && (this.wallsOnly.isState() ? !this.isDoublePhased() : !this.isPhased())) {
               return;
            }

            if (this.moveFix.isState() && this.isMovingInput()) {
               return;
            }

            if (mc.field_1724.method_24828() && !mc.field_1724.method_20448()) {
               float yaw = this.getServerYaw();
               float pitch = this.getServerPitch();
               this.sendFull(x, y, z, yaw, pitch, true);
               this.sendFull(x, y + 0.0625, z, yaw, pitch, false);
               this.sendFull(x, y + 0.04535F, z, yaw, pitch, false);
            }
            break;
         case "LowHop":
            mc.field_1724.method_18800(mc.field_1724.method_18798().field_1352, 0.3425, mc.field_1724.method_18798().field_1350);
      }
   }

   private void sendPosition(double x, double y, double z, boolean onGround) {
      mc.field_1724.field_3944.method_52787(new class_2829(x, y, z, onGround, false));
   }

   private void sendFull(double x, double y, double z, float yaw, float pitch, boolean onGround) {
      mc.field_1724.field_3944.method_52787(new class_2830(x, y, z, yaw, pitch, onGround, false));
   }

   private float getServerYaw() {
      try {
         if (RotationStorage.instance != null && RotationStorage.instance.isRotating()) {
            Rotation target = RotationStorage.instance.targetRotation();
            if (target != null && Float.isFinite(target.getYaw())) {
               return target.getYaw();
            }
         }
      } catch (Throwable var2) {
      }

      return mc.field_1724.method_36454();
   }

   private float getServerPitch() {
      try {
         if (RotationStorage.instance != null && RotationStorage.instance.isRotating()) {
            Rotation target = RotationStorage.instance.targetRotation();
            if (target != null && Float.isFinite(target.getPitch())) {
               return target.getPitch();
            }
         }
      } catch (Throwable var2) {
      }

      return mc.field_1724.method_36455();
   }

   private boolean isMovingInput() {
      return mc.field_1724.field_3913 != null
         && (
            mc.field_1724.field_3913.field_54155.comp_3159()
               || mc.field_1724.field_3913.field_54155.comp_3160()
               || mc.field_1724.field_3913.field_54155.comp_3161()
               || mc.field_1724.field_3913.field_54155.comp_3162()
         );
   }

   private boolean attackTimerPassed(long ms) {
      return System.currentTimeMillis() - this.lastAttackMs >= ms;
   }

   private void resetAttackTimer() {
      this.lastAttackMs = System.currentTimeMillis();
   }

   public boolean isDoublePhased() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_238 box = mc.field_1724.method_5829();

         for (class_2338 pos : class_2338.method_29715(box).map(class_2338::method_10062).toList()) {
            if (mc.field_1687.method_8320(pos).method_51366() && mc.field_1687.method_8320(pos.method_10084()).method_51366()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean isPhased() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_238 box = mc.field_1724.method_5829();

         for (class_2338 pos : class_2338.method_29715(box).map(class_2338::method_10062).toList()) {
            if (mc.field_1687.method_8320(pos).method_51366()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void reportFailure(Throwable t) {
      if (!failureReported) {
         failureReported = true;
         System.err.println("[Lumenium] Criticals kept the game alive after an error (logged once): " + t);
         t.printStackTrace();
      }
   }
}
