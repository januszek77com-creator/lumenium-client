package polar.ru.client.modules.impl.movement;

import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class Fly extends Module {
   public static Fly INSTANCE = new Fly();
   private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla", "Smooth");
   private final FloatSetting speed = new FloatSetting("Speed", 2.0F, 0.1F, 10.0F, 0.1F);
   private final FloatSetting verticalSpeed = new FloatSetting("Vertical Speed", 1.0F, 0.1F, 5.0F, 0.1F);
   private final BooleanSetting zeroFall = new BooleanSetting("Reset Fall Distance", true);
   private double smoothX;
   private double smoothY;
   private double smoothZ;

   public Fly() {
      super("Fly", "Makes you fly", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode, this.speed, this.verticalSpeed, this.zeroFall);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.smoothX = 0.0;
      this.smoothY = 0.0;
      this.smoothZ = 0.0;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (mc.field_1724 != null) {
         mc.field_1724.method_18799(class_243.field_1353);
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         double spd = this.speed.get();
         double vspd = this.verticalSpeed.get();
         float yaw = (float)Math.toRadians(mc.field_1724.method_36454());
         double forward = 0.0;
         double strafe = 0.0;
         if (mc.field_1690.field_1894.method_1434()) {
            forward++;
         }

         if (mc.field_1690.field_1881.method_1434()) {
            forward--;
         }

         if (mc.field_1690.field_1913.method_1434()) {
            strafe++;
         }

         if (mc.field_1690.field_1849.method_1434()) {
            strafe--;
         }

         double motionX = 0.0;
         double motionZ = 0.0;
         if (forward != 0.0 || strafe != 0.0) {
            double angle = Math.atan2(forward, strafe) - (Math.PI / 2);
            motionX = -Math.sin(yaw + angle) * spd;
            motionZ = Math.cos(yaw + angle) * spd;
         }

         double motionY = 0.0;
         if (mc.field_1690.field_1903.method_1434()) {
            motionY = vspd;
         } else if (mc.field_1690.field_1832.method_1434()) {
            motionY = -vspd;
         }

         if (this.mode.is("Smooth")) {
            double alpha = 0.25;
            this.smoothX = this.smoothX + (motionX - this.smoothX) * alpha;
            this.smoothY = this.smoothY + (motionY - this.smoothY) * alpha;
            this.smoothZ = this.smoothZ + (motionZ - this.smoothZ) * alpha;
            if (Math.abs(this.smoothX) < 0.005) {
               this.smoothX = 0.0;
            }

            if (Math.abs(this.smoothY) < 0.005) {
               this.smoothY = 0.0;
            }

            if (Math.abs(this.smoothZ) < 0.005) {
               this.smoothZ = 0.0;
            }

            mc.field_1724.method_18799(new class_243(this.smoothX, this.smoothY, this.smoothZ));
         } else {
            this.smoothX = motionX;
            this.smoothY = motionY;
            this.smoothZ = motionZ;
            mc.field_1724.method_18799(new class_243(motionX, motionY, motionZ));
         }

         if (this.zeroFall.isState()) {
            mc.field_1724.field_6017 = 0.0F;
         }
      }
   }
}
