package polar.ru.client.modules.impl.movement;

import net.minecraft.class_10255;
import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class BoatFly extends Module {
   public static BoatFly INSTANCE = new BoatFly();
   private final FloatSetting speed = new FloatSetting("Speed", 1.5F, 0.1F, 5.0F, 0.1F);
   private final FloatSetting verticalSpeed = new FloatSetting("Vertical Speed", 1.0F, 0.1F, 3.0F, 0.1F);
   private final BooleanSetting zeroFall = new BooleanSetting("Reset Fall Distance", true);

   public BoatFly() {
      super("BoatFly", "Lets you fly with a boat", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.speed, this.verticalSpeed, this.zeroFall);
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1724.method_5854() instanceof class_10255 boat) {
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

         boat.method_18799(new class_243(motionX, motionY, motionZ));
         if (this.zeroFall.isState()) {
            boat.field_6017 = 0.0F;
            mc.field_1724.field_6017 = 0.0F;
         }
      }
   }
}
