package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1309;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMove;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public class ElytraMotion extends Module {
   public static ElytraMotion INSTANCE = new ElytraMotion();
   private final ModeSetting mode = new ModeSetting("Mode", "New", "New", "Rw");
   public final BooleanSetting moment = new BooleanSetting("Moment", true);
   public final BooleanSetting speedCheck = new BooleanSetting("Speed Check", true);
   public final FloatSetting attackDistance = new FloatSetting("Distance", 3.0F, 1.0F, 6.0F, 0.1F);
   private final BooleanSetting autoFirework = new BooleanSetting("Auto Firework", false);
   private final TimerUtils timer = new TimerUtils();
   public boolean freeze = false;
   private boolean wasLocked = false;
   private class_243 frozenPosition = null;
   private class_243 beforeFreezeVelocity = null;

   public ElytraMotion() {
      super("Elytra Motion", "Stops movement during elytra combat", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode, this.moment, this.speedCheck, this.attackDistance, this.autoFirework);
   }

   @EventLink
   public void eventUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.mode.is("New")) {
            this.updateNew();
         } else {
            this.updateOld();
         }

         if (this.autoFirework.isState()) {
            Aura killAura = ModuleClass.aura;
            if (killAura != null && killAura.getTarget() != null && this.timer.finished(500L)) {
               InventoryUtils.swapAndUseHvH(class_1802.field_8639);
               this.timer.reset();
            }
         }
      } else {
         this.freeze = false;
         this.unlockKeys();
      }
   }

   private void updateNew() {
      if (mc.field_1724.method_6128() && !this.shouldSuspendForElytraTarget()) {
         Aura aura = ModuleClass.aura;
         class_1309 target = aura != null ? aura.getTarget() : null;
         boolean isSpeed = this.speedCheck.isState() && target != null && this.getEntityBPS(target) >= 20.0;
         if (target != null
            && this.getHeadDistance(target) <= this.attackDistance.getValue().doubleValue()
            && !isSpeed
            && (!this.moment.isState() || !target.method_6128())) {
            if (!this.freeze) {
               this.frozenPosition = mc.field_1724.method_19538();
               this.beforeFreezeVelocity = mc.field_1724.method_18798();
            }

            this.freeze = true;
            this.lockKeys();
         } else {
            if (this.beforeFreezeVelocity != null) {
               mc.field_1724.method_18800(this.beforeFreezeVelocity.field_1352, 0.0, this.beforeFreezeVelocity.field_1350);
            }

            this.unfreezeNew();
         }
      } else {
         this.unfreezeNew();
      }
   }

   private void updateOld() {
      if (!mc.field_1724.method_6128()) {
         this.freeze = false;
         this.unlockKeys();
      } else {
         Aura aura = ModuleClass.aura;
         ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
         this.freeze = this.checkOld(aura, elytraTarget);
         this.unlockKeys();
      }
   }

   @EventLink
   public void eventMotion(EventMove event) {
      if (mc.field_1724 != null && this.freeze) {
         if (this.mode.is("New") && mc.field_1724.method_6128() && this.frozenPosition != null) {
            event.setMovePos(class_243.field_1353);
            mc.field_1724.method_18800(0.0, 0.0, 0.0);
            mc.field_1724.method_30634(this.frozenPosition.field_1352, this.frozenPosition.field_1351, this.frozenPosition.field_1350);
         }

         if (this.mode.is("Rw") && mc.field_1724.method_6128()) {
            event.setMovePos(class_243.field_1353);
         }
      }
   }

   private boolean checkOld(Aura aura, ElytraTarget elytraTarget) {
      if (aura != null && elytraTarget != null) {
         class_1309 target = aura.getTarget();
         if (target != null && mc.field_1724.method_6128()) {
            boolean canTarget = elytraTarget.shouldSyncTargetFlight(target);
            return !canTarget && mc.field_1724.method_5739(target) < this.attackDistance.getValue().floatValue();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean shouldSuspendForElytraTarget() {
      ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
      if (elytraTarget != null && elytraTarget.isPredictionActive()) {
         Aura aura = ModuleClass.aura;
         class_1309 target = aura != null && aura.isEnable() ? aura.getTarget() : null;
         boolean auraFlightActive = mc.field_1724.method_6128() && target != null && target.method_6128();
         if (auraFlightActive) {
            this.freeze = false;
            this.frozenPosition = null;
            this.beforeFreezeVelocity = null;
         }

         return auraFlightActive;
      } else {
         return false;
      }
   }

   private double getHeadDistance(class_1309 target) {
      class_243 playerEye = mc.field_1724.method_33571();
      class_243 targetHead = target.method_33571().method_1031(0.0, (target.method_23318() - target.field_6036) * 2.0, 0.0);
      return playerEye.method_1022(targetHead);
   }

   private double getEntityBPS(class_1309 entity) {
      double dx = entity.method_23317() - entity.field_6014;
      double dz = entity.method_23321() - entity.field_5969;
      return Math.sqrt(dx * dx + dz * dz) * 20.0;
   }

   private void unfreezeNew() {
      this.freeze = false;
      this.frozenPosition = null;
      this.beforeFreezeVelocity = null;
      this.unlockKeys();
   }

   private void lockKeys() {
      if (!this.wasLocked) {
         mc.field_1690.field_1894.method_23481(false);
         mc.field_1690.field_1881.method_23481(false);
         mc.field_1690.field_1913.method_23481(false);
         mc.field_1690.field_1849.method_23481(false);
         mc.field_1690.field_1903.method_23481(false);
         mc.field_1690.field_1832.method_23481(false);
         this.wasLocked = true;
      }
   }

   private void unlockKeys() {
      if (this.wasLocked) {
         this.wasLocked = false;
      }
   }

   @Override
   public void onDisable() {
      this.freeze = false;
      this.frozenPosition = null;
      this.beforeFreezeVelocity = null;
      this.unlockKeys();
      super.onDisable();
   }
}
