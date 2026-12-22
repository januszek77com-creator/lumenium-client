package polar.ru.client.modules.impl.combat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_293.class_5596;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.combat.PredictUtils;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.render.BlockOverlay;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.mixin.ILivingEntity;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public class ElytraTarget extends Module {
   public static ElytraTarget INSTANCE = new ElytraTarget();
   public final ModeSetting mode = new ModeSetting("Mode", "Grim", "Grim", "Vanilla");
   public final FloatSetting forward = new FloatSetting("Prediction Strength", 3.0F, 1.0F, 6.0F, 1.0F);
   public final FloatSetting forwardValue = this.forward;
   public final BooleanSetting showIntercept = new BooleanSetting("Show Intercept", true);
   public final BooleanSetting targetNonGliding = new BooleanSetting("Target Non Gliding", false);
   public final ModeSetting bypass = new ModeSetting("Bypass", "Strict", "Strict", "Aggressive", "None");
   public final FloatSetting maxReach = new FloatSetting("Max Reach", 2.9F, 1.5F, 3.0F, 0.05F).visible(() -> !this.isVanillaMode());
   public final FloatSetting fireworkDelay = new FloatSetting("Firework Delay", 150.0F, 0.0F, 1000.0F, 50.0F).visible(() -> this.fireworkBoost.isState());
   public final BooleanSetting fireworkBoost = new BooleanSetting("Firework Boost", true);
   public final FloatSetting speed = new FloatSetting("Speed", 2.0F, 0.5F, 10.0F, 0.5F).visible(() -> this.fireworkBoost.isState());
   public final BooleanSetting onlyWithTarget = new BooleanSetting("Only With Target", false).visible(() -> this.fireworkBoost.isState());
   private long lastFireworkMs = 0L;
   private long lastAttackMs = 0L;
   private int glideTicks = 0;

   public ElytraTarget() {
      super("ElytraTarget", "Targets players on elytra (Grim bypass)", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.mode,
         this.bypass,
         this.forward,
         this.maxReach,
         this.showIntercept,
         this.targetNonGliding,
         this.fireworkBoost,
         this.fireworkDelay,
         this.speed,
         this.onlyWithTarget
      );
   }

   public boolean isGrimBypassActive() {
      return !this.isVanillaMode() && !this.bypass.is("None");
   }

   public boolean isAggressiveBypass() {
      return this.isGrimBypassActive() && this.bypass.is("Aggressive");
   }

   public boolean isVanillaMode() {
      return this.mode.is("Vanilla");
   }

   public boolean isNonGlidingTargetingActive() {
      return this.isEnable() && !this.isVanillaMode() && this.targetNonGliding.isState();
   }

   public boolean isPredictionActive() {
      return mc.field_1724 != null && this.isEnable() && mc.field_1724.method_6128();
   }

   public boolean isAuraActive() {
      return this.isPredictionActive();
   }

   public boolean isCakeWorldMode() {
      return false;
   }

   public int getForwardTicks() {
      return Math.max(0, Math.round(this.forward.getValue().floatValue()));
   }

   public boolean shouldSyncTargetFlight(class_1309 target) {
      return this.isAuraActive()
         && target != null
         && target.method_5805()
         && target.method_6128()
         && mc.field_1724 != null
         && mc.field_1724.method_5858(target) <= class_3532.method_33723(10.0);
   }

   public class_243 getPredictedPoint(class_1309 target, class_243 point) {
      if (target == null) {
         return point;
      }

      if (!this.isPredictionActive()) {
         return point;
      }

      int ticks = this.getForwardTicks();
      class_243 velocity = target.method_18798();
      double targetHorizontalSpeed = Math.hypot(velocity.field_1352, velocity.field_1350);
      double playerHorizontalSpeed = Math.hypot(mc.field_1724.method_18798().field_1352, mc.field_1724.method_18798().field_1350);
      double distance = mc.field_1724.method_33571().method_1022(point);
      class_243 horizontalToTarget = new class_243(point.field_1352 - mc.field_1724.method_23317(), 0.0, point.field_1350 - mc.field_1724.method_23321());
      class_243 playerHorizontalVelocity = new class_243(mc.field_1724.method_18798().field_1352, 0.0, mc.field_1724.method_18798().field_1350);
      boolean hasPassedTarget = playerHorizontalVelocity.method_1027() > 0.0025
         && playerHorizontalVelocity.method_1029().method_1026(horizontalToTarget) < -0.45;
      if (distance <= 4.25) {
         ticks = Math.min(ticks, 1);
      } else if (targetHorizontalSpeed > playerHorizontalSpeed + 0.03) {
         int bump = Math.min(4, (int)Math.ceil((targetHorizontalSpeed - playerHorizontalSpeed) * 10.0));
         if (this.isGrimBypassActive()) {
            bump = Math.min(bump, 2);
         }

         ticks += bump;
      }

      if (hasPassedTarget) {
         ticks = Math.max(ticks, this.getForwardTicks() + 2);
      }

      class_243 predicted = PredictUtils.predict(target, point, ticks);
      double maxVerticalLead = 1.25 + Math.min(1.25, targetHorizontalSpeed * 2.0);
      double limitedY = class_3532.method_15350(predicted.field_1351, point.field_1351 - maxVerticalLead, point.field_1351 + maxVerticalLead);
      class_243 intercept = new class_243(predicted.field_1352, limitedY, predicted.field_1350);
      if (!this.isVanillaMode()) {
         class_243 eye = mc.field_1724.method_33571();
         class_243 reachDelta = intercept.method_1020(eye);
         double maxReach = class_3532.method_15363(this.maxReach.get(), 1.5F, 3.0F);
         if (reachDelta.method_1027() > maxReach * maxReach) {
            intercept = eye.method_1019(reachDelta.method_1029().method_1021(maxReach));
         }
      }

      BlockOverlay.setPredictionBox(new class_238(intercept, intercept).method_1014(0.42));
      return intercept;
   }

   public class_243 getPredictedCenter(class_1309 target) {
      return target == null ? null : this.getPredictedPoint(target, target.method_5829().method_1005());
   }

   public class_243 getAimPoint(class_1309 target) {
      if (target == null) {
         return null;
      }

      class_243 center = target.method_5829().method_1005();
      class_243 predicted = this.getPredictedPoint(target, center);
      return predicted != null ? predicted : center;
   }

   public class_243 getAimVector(class_1309 target) {
      if (mc.field_1724 == null) {
         return class_243.field_1353;
      }

      class_243 aimPoint = this.getAimPoint(target);
      return aimPoint == null ? class_243.field_1353 : aimPoint.method_1020(mc.field_1724.method_33571());
   }

   public boolean shouldTarget(class_1309 livingEntity) {
      return this.isPredictionActive() && livingEntity != null && (livingEntity.method_6128() || !this.isVanillaMode() && this.targetNonGliding.isState());
   }

   public boolean canCriticalDuringChase() {
      return mc.field_1724 != null
         && mc.field_1724.method_6128()
         && !mc.field_1724.method_5799()
         && !mc.field_1724.method_5869()
         && !mc.field_1724.method_5771()
         && !mc.field_1724.method_5765()
         && !mc.field_1724.method_6059(class_1294.field_5902);
   }

   public boolean isReverseActive() {
      return false;
   }

   public boolean hasChasePosition() {
      return false;
   }

   public double getPredictedDistance() {
      return 0.0;
   }

   public void resetChase() {
      BlockOverlay.setPredictionBox(null);
   }

   public void updateChase(class_1309 target, boolean shouldPredict) {
   }

   public void syncTargetFlightSpeed(class_1309 target) {
   }

   public static void resetPredictState() {
   }

   @Override
   public void onDisable() {
      BlockOverlay.setPredictionBox(null);
      this.lastFireworkMs = 0L;
      super.onDisable();
   }

   @EventLink
   @Convert(Convert.ConvertType.EXCEPTION)
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (((ILivingEntity)mc.field_1724).getLastAttackedTicks() == 0) {
            this.lastAttackMs = System.currentTimeMillis();
         }

         if (mc.field_1724.method_6128()) {
            this.glideTicks++;
         } else {
            this.glideTicks = 0;
         }
      }

      if (mc.field_1724 != null && mc.field_1687 != null && this.fireworkBoost.isState() && mc.field_1724.method_6128()) {
         if (this.onlyWithTarget.isState()) {
            Aura aura = ModuleClass.aura;
            class_1309 target = aura != null && aura.isEnable() ? aura.getTarget() : null;
            if (target == null) {
               return;
            }
         }

         long now = System.currentTimeMillis();
         boolean bypassActive = this.isGrimBypassActive();
         if (bypassActive) {
            if (now - this.lastAttackMs < (long)this.fireworkDelay.get()) {
               return;
            }

            if (this.isAggressiveBypass()) {
               if (this.glideTicks < 3) {
                  return;
               }

               Aura aura = ModuleClass.aura;
               class_1309 target = aura != null && aura.isEnable() ? aura.getTarget() : null;
               if (target != null && mc.field_1724.method_33571().method_1022(target.method_5829().method_1005()) < 6.0) {
                  return;
               }
            }
         }

         long interval = (long)(1000.0F / Math.max(0.5F, this.speed.getValue().floatValue()));
         if (now - this.lastFireworkMs >= interval && ElytraTargetBypass.canUse(class_1802.field_8639)) {
            InventoryUtils.swapAndUseHvH(class_1802.field_8639);
            this.lastFireworkMs = now;
         }
      }
   }

   @EventLink
   @Convert(Convert.ConvertType.EXCEPTION)
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.showIntercept.isState()) {
         Aura aura = ModuleClass.aura;
         class_1309 target = aura != null && aura.isEnable() ? aura.getTarget() : null;
         if (target != null && target.method_6128()) {
            class_243 predictedCenter = this.getAimPoint(target);
            if (predictedCenter != null) {
               class_243 cam = event.getCamera().method_19326();
               class_238 box = new class_238(
                  predictedCenter.field_1352 - 0.35 - cam.field_1352,
                  predictedCenter.field_1351 - 0.35 - cam.field_1351,
                  predictedCenter.field_1350 - 0.35 - cam.field_1350,
                  predictedCenter.field_1352 + 0.35 - cam.field_1352,
                  predictedCenter.field_1351 + 0.35 - cam.field_1351,
                  predictedCenter.field_1350 + 0.35 - cam.field_1350
               );
               int baseColor = ColorUtils.getThemeColor();
               int fillColor = ColorUtils.setAlphaColor(baseColor, 40);
               int lineColor = ColorUtils.setAlphaColor(baseColor, 255);
               this.renderBox(event, box, fillColor, lineColor);
            }
         }
      }
   }

   private void renderBox(Event3DRender event, class_238 box, int fillColor, int lineColor) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      RenderSystem.lineWidth(2.0F);
      class_289 tessellator = class_289.method_1348();
      this.drawFilledBox(tessellator, event, box, fillColor);
      this.drawBoxOutline(tessellator, event, box, lineColor);
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
   }

   @Convert(Convert.ConvertType.EXCEPTION)
   private void drawFilledBox(class_289 tessellator, Event3DRender event, class_238 box, int color) {
      class_287 buffer = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, maxZ).method_39415(color);
      class_286.method_43433(buffer.method_60800());
   }

   private void drawBoxOutline(class_289 tessellator, Event3DRender event, class_238 box, int color) {
      class_287 buffer = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, minZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), maxX, maxY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, minY, maxZ).method_39415(color);
      buffer.method_22918(event.getMatrices().method_23760().method_23761(), minX, maxY, maxZ).method_39415(color);
      class_286.method_43433(buffer.method_60800());
   }
}
