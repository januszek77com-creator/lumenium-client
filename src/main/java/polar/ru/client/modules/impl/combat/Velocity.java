package polar.ru.client.modules.impl.combat;

import java.util.Optional;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_2743;
import net.minecraft.class_3532;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMoveInput;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class Velocity extends Module {
   public static final Velocity INSTANCE = new Velocity();
   private final ModeSetting mode = new ModeSetting("Mode", "Grim", "Grim", "Cancel", "Simple");
   private final BooleanSetting explosions = new BooleanSetting("Explosions", true);
   private final FloatSetting horizontal = new FloatSetting("Horizontal", 20.0F, 0.0F, 100.0F, 1.0F).visible(() -> this.mode.getCurrent().equals("Simple"));
   private final FloatSetting vertical = new FloatSetting("Vertical", 100.0F, 0.0F, 100.0F, 1.0F).visible(() -> this.mode.getCurrent().equals("Simple"));
   private final BooleanSetting jumpReset = new BooleanSetting("Jump Reset", true).visible(() -> this.mode.getCurrent().equals("Grim"));
   private final BooleanSetting counterInput = new BooleanSetting("Counter Input", true).visible(() -> this.mode.getCurrent().equals("Grim"));
   private final FloatSetting counterTicks = new FloatSetting("Counter Ticks", 3.0F, 1.0F, 10.0F, 1.0F)
      .visible(() -> this.mode.getCurrent().equals("Grim") && this.counterInput.isState());
   private double pendingKbX;
   private double pendingKbY;
   private double pendingKbZ;
   private int counterLeft;
   private boolean jumpQueued;

   private Velocity() {
      super(
         "Velocity",
         "Removes or reduces knockback. Grim: full-accept + auto jump reset + counter input (prediction-legal). Cancel: full client-side removal. Simple: percentage.",
         Module.ModuleCategory.COMBAT
      );
      this.addSettings(this.mode, this.explosions, this.horizontal, this.vertical, this.jumpReset, this.counterInput, this.counterTicks);
   }

   @Override
   public void onEnable() {
      this.resetState();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private void resetState() {
      this.counterLeft = 0;
      this.jumpQueued = false;
      this.pendingKbX = 0.0;
      this.pendingKbY = 0.0;
      this.pendingKbZ = 0.0;
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (event.getType() == EventPacket.Type.RECEIVE && this.isEnable() && mc.field_1724 != null && mc.field_1687 != null) {
         if (event.getPacket() instanceof class_2743 packet && packet.method_11818() == mc.field_1724.method_5628()) {
            this.handleSelfKnockback(packet.method_11815(), packet.method_11816(), packet.method_11819(), event);
         } else if (this.explosions.isState() && event.getPacket() instanceof class_2664 packet) {
            Optional<class_243> knockback = packet.comp_2884();
            if (knockback.isPresent()) {
               class_243 kb = knockback.get();
               this.handleSelfKnockback(kb.field_1352, kb.field_1351, kb.field_1350, event);
            }
         }
      }
   }

   private void handleSelfKnockback(double x, double y, double z, EventPacket event) {
      String current = this.mode.getCurrent();
      if (current.equals("Cancel")) {
         event.cancel();
      } else if (current.equals("Simple")) {
         event.cancel();
         float h = this.horizontal.getValue().floatValue() / 100.0F;
         float v = this.vertical.getValue().floatValue() / 100.0F;
         mc.field_1724.method_5762(x * h, y * v, z * h);
      } else {
         this.armGrimCompensation(x, y, z);
      }
   }

   private void armGrimCompensation(double x, double y, double z) {
      double horizontalDistance = Math.sqrt(x * x + z * z);
      if (!(horizontalDistance < 0.05) || !(Math.abs(y) < 0.05)) {
         this.pendingKbX = x;
         this.pendingKbY = y;
         this.pendingKbZ = z;
         this.counterLeft = this.counterInput.isState() && horizontalDistance >= 0.05 ? Math.max(1, Math.round(this.counterTicks.getValue().floatValue())) : 0;
         this.jumpQueued = this.jumpReset.isState() && mc.field_1724.method_24828();
      }
   }

   @EventLink
   public void onMoveInput(EventMoveInput event) {
      if (this.isEnable() && this.mode.getCurrent().equals("Grim") && mc.field_1724 != null && this.counterLeft > 0) {
         if (this.jumpQueued) {
            event.setJump(true);
            this.jumpQueued = false;
         }

         double length = Math.sqrt(this.pendingKbX * this.pendingKbX + this.pendingKbZ * this.pendingKbZ);
         if (length >= 0.05 && !mc.field_1724.method_6128()) {
            double dx = -this.pendingKbX / length;
            double dz = -this.pendingKbZ / length;
            float yawRad = mc.field_1724.method_36454() * (float) (Math.PI / 180.0);
            float sin = class_3532.method_15374(yawRad);
            float cos = class_3532.method_15362(yawRad);
            float forward = (float)(sin * -dx + cos * dz);
            float strafe = (float)(cos * dx + sin * dz);
            event.setForward(forward);
            event.setStrafe(strafe);
         }

         this.counterLeft--;
      }
   }
}
