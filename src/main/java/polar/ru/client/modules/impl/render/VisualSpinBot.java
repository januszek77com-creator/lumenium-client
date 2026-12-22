package polar.ru.client.modules.impl.render;

import net.minecraft.class_3532;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.FreeLookStorage;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.input.MovingUtil;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class VisualSpinBot extends Module {
   public static final VisualSpinBot INSTANCE = new VisualSpinBot();
   private final FloatSetting speed = new FloatSetting("Speed", 10.0F, 10.0F, 100.0F, 5.0F);
   private final BooleanSetting spinHead = new BooleanSetting("Spin Head", true);
   private final BooleanSetting notVisual = new BooleanSetting("Not Visual", false);
   private final FloatSetting serverSpeed = new FloatSetting("Server Speed", 15.0F, 1.0F, 45.0F, 1.0F).visible(() -> this.notVisual.isState());
   private final BooleanSetting pitchSpin = new BooleanSetting("Pitch Spin", false).visible(() -> true);
   private final FloatSetting pitchRange = new FloatSetting("Pitch Range", 90.0F, 5.0F, 90.0F, 5.0F).visible(() -> this.pitchSpin.isState());
   private long startTime;
   private float angle;
   private float serverAngle;

   private VisualSpinBot() {
      super("Spin Bot", "Spins like a helicopter (visual)", Module.ModuleCategory.RENDER);
      this.addSettings(this.speed, this.spinHead, this.notVisual, this.serverSpeed, this.pitchSpin, this.pitchRange);
   }

   @Override
   public void onEnable() {
      this.startTime = System.nanoTime();
      this.angle = 0.0F;
      this.serverAngle = 0.0F;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.stopServerSpin();
      this.serverAngle = 0.0F;
      super.onDisable();
   }

   private void updateAngle() {
      float var1 = Math.max(0.05F, this.speed.get());
      double var2 = (System.nanoTime() - this.startTime) / 1.0E9;
      this.angle = (float)(var2 * var1 * 360.0 % 360.0);
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (!this.notVisual.isState()) {
            this.stopServerSpin();
         } else {
            float var2 = class_3532.method_15363(this.serverSpeed.get(), 1.0F, 45.0F);
            float var3 = (float)(Math.random() - 0.5) * var2 * 0.3F;
            this.serverAngle += var2 + var3;
            float var4 = this.serverAngle;
            float var6 = var2 * 1.5F;
            float var5;
            if (this.pitchSpin.isState()) {
               float var7 = class_3532.method_15363(this.pitchRange.get(), 5.0F, 90.0F);
               var5 = (Math.random() < 0.5 ? 1.0F : -1.0F) * var7;
               var6 = Math.max(var6, var7 * (float)Math.toRadians(var2) * 1.6F);
            } else {
               var5 = FreeLookStorage.isActive() ? FreeLookStorage.getFreePitch() : mc.field_1724.method_36455();
            }

            RotationStorage.update(new Rotation(var4, var5), var2 * 1.5F, var6, var2 * 2.0F, Math.max(var2 * 2.0F, var6), 3, 0, false);
         }
      }
   }

   @EventLink
   public void onMoveInput(EventMoveInput var1) {
      if (this.isEnable() && this.notVisual.isState() && mc.field_1724 != null && FreeLookStorage.isActive() && !SpinFix.auraBusy()) {
         MovingUtil.fixMovementFree(var1);
      }
   }

   private void stopServerSpin() {
      try {
         if (mc.field_1724 != null
            && RotationStorage.instance != null
            && RotationStorage.instance.isRotating()
            && RotationStorage.instance.currentPriority() <= 0) {
            RotationStorage.instance.stopRotation();
         }
      } catch (Throwable var2) {
      }
   }

   public static boolean isSpinning() {
      return INSTANCE.isEnable() && !INSTANCE.notVisual.isState() && mc.field_1724 != null;
   }

   public static boolean isGhostSpinning() {
      return INSTANCE.isEnable() && mc.field_1724 != null;
   }

   public static float getSpinAngle() {
      INSTANCE.updateAngle();
      return INSTANCE.angle;
   }

   public static float getGhostSpinAngle() {
      if (INSTANCE.notVisual.isState() && INSTANCE.isEnable()) {
         return mc.field_1724 != null ? mc.field_1724.method_36454() : INSTANCE.serverAngle;
      }

      INSTANCE.updateAngle();
      return INSTANCE.angle;
   }

   public static boolean shouldSpinHead() {
      return INSTANCE.spinHead.isState();
   }

   public static boolean isPitchSpinning() {
      return INSTANCE.isEnable() && INSTANCE.pitchSpin.isState();
   }

   public static float getSpinPitch() {
      float var0 = class_3532.method_15363(INSTANCE.pitchRange.get(), 5.0F, 90.0F);
      return Math.random() < 0.5 ? var0 : -var0;
   }

   public static boolean isServerSpinning() {
      return INSTANCE.isEnable() & INSTANCE.notVisual.isState();
   }
}
