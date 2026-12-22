package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1297;
import net.minecraft.class_2663;
import net.minecraft.class_2743;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventThorns;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class AntiThorns extends Module {
   private static final int THORNS_VELOCITY_SUPPRESS_TICKS = 8;
   private static final byte THORNS_ENTITY_STATUS_OPCODE = 33;
   public static final AntiThorns INSTANCE = new AntiThorns();
   private int suppressVelocityTicks;

   public AntiThorns() {
      super("AntiThorns", "Removes thorns damage and knockback", Module.ModuleCategory.COMBAT);
   }

   @EventLink
   public void onThornsDamage(EventThorns event) {
      if (this.shouldCancelThornsDamage(event.getAttacker())) {
         event.cancel();
      }
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (event.getType() == EventPacket.Type.RECEIVE && mc.field_1724 != null && mc.field_1687 != null) {
         if (event.getPacket() instanceof class_2663 packet) {
            if (packet.method_11470() == 33 && packet.method_11469(mc.field_1687) == mc.field_1724 && this.isLocalPlayerGliding()) {
               this.armVelocitySuppress();
            }
         } else if (event.getPacket() instanceof class_2743 packetx && this.shouldCancelVelocityPacket(packetx)) {
            event.cancel();
            this.resetVelocitySuppress();
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      this.tickSuppressTimer();
   }

   public void tickSuppressTimer() {
      if (mc.field_1724 == null || !this.isLocalPlayerGliding()) {
         this.resetVelocitySuppress();
      } else if (this.suppressVelocityTicks > 0) {
         this.suppressVelocityTicks--;
      }
   }

   public boolean shouldCancelThornsDamage(class_1297 attacker) {
      if (this.isEnable() && mc.field_1724 != null && attacker == mc.field_1724) {
         if (this.isLocalPlayerGliding()) {
            this.armVelocitySuppress();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean shouldCancelVelocityPacket(class_2743 packet) {
      return this.isVelocitySuppressActive() && packet != null && mc.field_1724 != null && packet.method_11818() == mc.field_1724.method_5628();
   }

   public boolean isVelocitySuppressActive() {
      return this.suppressVelocityTicks > 0 && this.isLocalPlayerGliding();
   }

   public int getSuppressVelocityTicks() {
      return this.suppressVelocityTicks;
   }

   public void armVelocitySuppress() {
      this.suppressVelocityTicks = 8;
   }

   public void resetVelocitySuppress() {
      this.suppressVelocityTicks = 0;
   }

   @Override
   public void onEnable() {
      this.resetVelocitySuppress();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.resetVelocitySuppress();
      super.onDisable();
   }

   private boolean isLocalPlayerGliding() {
      return mc.field_1724 != null && mc.field_1724.method_6128();
   }
}
