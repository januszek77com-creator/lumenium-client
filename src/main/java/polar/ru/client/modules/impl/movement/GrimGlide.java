package polar.ru.client.modules.impl.movement;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_243;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;
import ru.virtuoz.convert.Convert;

@Convert(Convert.ConvertType.MUTATION)
public class GrimGlide extends Module {
   public static GrimGlide INSTANCE = new GrimGlide();
   private static final double EVEN_TICK_SPEED = 0.087;
   private static final double ODD_TICK_SPEED = 0.09;
   private static final double VERTICAL_BOOST = 0.00600000075995922;
   private static final double MIN_VELOCITY_MULTIPLIER = 1.001;
   private static final double MAX_VELOCITY_MULTIPLIER = 1.0021;
   private static final long VELOCITY_UPDATE_DELAY = 40L;
   private final ModeSetting mode = new ModeSetting("Mode", "CakeWorld", "CakeWorld");
   private final TimerUtils timer = new TimerUtils();
   private long ticksTwo = 0L;

   public GrimGlide() {
      super("GrimGlide", "Grim Glide On Elytra", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode);
   }

   @EventLink
   @Convert(Convert.ConvertType.ULTRA)
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1724.method_6128()) {
         switch (this.mode.getCurrent()) {
            case "CakeWorld":
               this.handleCakeWorld();
         }
      }
   }

   private void handleCakeWorld() {
      this.ticksTwo++;
      float yaw = this.resolveYaw();
      GrimGlide.MovementVector movement = calculateMovement(yaw, mc.field_1724.field_6012);
      this.movePlayer(movement);
      this.updateVelocityIfReady(movement);
   }

   @Convert(Convert.ConvertType.ULTRA)
   @Override
   public void onDisable() {
      this.timer.reset();
      this.ticksTwo = 0L;
      super.onDisable();
   }

   @Convert(Convert.ConvertType.ULTRA)
   public long getTicksTwo() {
      return this.ticksTwo;
   }

   @Convert(Convert.ConvertType.ULTRA)
   private float resolveYaw() {
      RotationStorage storage = RotationStorage.instance;
      if (storage != null && storage.isRotating()) {
         Rotation rotation = storage.targetRotation();
         if (rotation != null) {
            return rotation.getYaw();
         }
      }

      return mc.field_1724.method_36454();
   }

   @Convert(Convert.ConvertType.ULTRA)
   private void movePlayer(GrimGlide.MovementVector movement) {
      mc.field_1724.method_30634(mc.field_1724.method_23317() + movement.dx, mc.field_1724.method_23318(), mc.field_1724.method_23321() + movement.dz);
   }

   @Convert(Convert.ConvertType.ULTRA)
   private void updateVelocityIfReady(GrimGlide.MovementVector movement) {
      if (this.timer.finished(40L)) {
         class_243 currentVelocity = mc.field_1724.method_18798();
         ThreadLocalRandom random = ThreadLocalRandom.current();
         double xMultiplier = random.nextDouble(1.001, 1.0021);
         double zMultiplier = random.nextDouble(1.001, 1.0021);
         mc.field_1724.method_18799(new class_243(movement.dx * xMultiplier, currentVelocity.field_1351 + 0.00600000075995922, movement.dz * zMultiplier));
         this.timer.reset();
      }
   }

   @Convert(Convert.ConvertType.ULTRA)
   private static GrimGlide.MovementVector calculateMovement(float yaw, int playerAge) {
      double speed = playerAge % 2 == 0 ? 0.087 : 0.09;
      return GrimGlide.MovementVector.fromYaw(yaw, speed);
   }

   private static final class MovementVector {
      private final double dx;
      private final double dz;

      private MovementVector(double dx, double dz) {
         this.dx = dx;
         this.dz = dz;
      }

      private static GrimGlide.MovementVector fromYaw(float yaw, double speed) {
         double radians = Math.toRadians(yaw);
         return new GrimGlide.MovementVector(-Math.sin(radians) * speed, Math.cos(radians) * speed);
      }
   }
}
