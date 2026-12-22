package polar.ru.client.modules.impl.movement;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_10185;
import net.minecraft.class_2596;
import net.minecraft.class_2813;
import net.minecraft.class_2815;
import net.minecraft.class_2824;
import net.minecraft.class_2851;
import net.minecraft.class_2879;
import net.minecraft.class_2885;
import net.minecraft.class_2886;
import net.minecraft.class_304;
import net.minecraft.class_3675;
import net.minecraft.class_408;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_490;
import net.minecraft.class_498;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.movement.InputUtils;
import polar.ru.api.utils.network.NetworkUtils;
import polar.ru.api.utils.script.ScriptManager;
import polar.ru.api.utils.script.ScriptTask;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.ui.MenuPanel;

public class InventoryWalk extends Module {
   public static InventoryWalk INSTANCE = new InventoryWalk();
   private final ModeSetting mode = new ModeSetting("Mode", "Default", "Default", "Bypass", "Legit");
   private final List<class_2596<?>> delayedPackets = new CopyOnWriteArrayList<>();
   private final ScriptManager scriptManager = new ScriptManager();
   private boolean processingPackets;
   private boolean movedInGui;
   public boolean swapBypass;

   public InventoryWalk() {
      super("GuiMove", "Allows moving with an open inventory without interrupting movement", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode);
   }

   public void setExternalMovementLock(boolean lock) {
      if (lock) {
         InputUtils.lockMovement();
      } else {
         InputUtils.unlockMovement();
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.scriptManager.tick(event);
         if (!this.isMovementScreen()) {
            if (!this.processingPackets && this.delayedPackets.isEmpty()) {
               this.movedInGui = false;
            }
         } else if (!(mc.field_1755 instanceof class_408)
            && !(mc.field_1755 instanceof class_498)
            && (!(mc.field_1755 instanceof class_465) || mc.field_1755 instanceof class_490)) {
            this.movedInGui = this.movedInGui | (this.movementKeysDown() && !this.delayedPackets.isEmpty());
            if (!InputUtils.isMovementLocked()) {
               InputUtils.syncMovementKeys(this.movementKeys(false));
            }
         }
      } else {
         this.cleanup();
      }
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (mc.field_1724 != null && mc.field_1687 != null && event.getType() == EventPacket.Type.SEND && !this.mode.is("Default") && !this.swapBypass) {
         boolean moving = this.movedInGui || this.movementKeysDown();
         this.movedInGui = this.movedInGui | (moving && !this.delayedPackets.isEmpty());
         class_2596 packet = event.getPacket();
         if (packet instanceof class_2813 clickPacket && mc.field_1755 instanceof class_490 && moving && this.shouldAllowMovement()) {
            this.delayedPackets.add(clickPacket);
            event.cancel();
         } else if (packet instanceof class_2815 closePacket && closePacket.method_36168() == 0 && moving && !this.processingPackets) {
            if (this.delayedPackets.isEmpty()) {
               event.cancel();
            } else {
               this.delayedPackets.add(closePacket);
               event.cancel();
               this.processDelayedPackets();
            }
         }

         if (this.processingPackets && packet instanceof class_2851) {
            event.cancel();
            NetworkUtils.sendSilentPacket(new class_2851(new class_10185(false, false, false, false, false, false, false)));
         }

         if (!this.delayedPackets.isEmpty()
            && this.processingPackets
            && (packet instanceof class_2879 || packet instanceof class_2824 || packet instanceof class_2886 || packet instanceof class_2885)) {
            event.cancel();
         }
      }
   }

   private void processDelayedPackets() {
      this.processingPackets = true;
      ScriptTask task = new ScriptTask();
      this.scriptManager.addTask(task);
      if (this.mode.is("Bypass")) {
         task.schedule(e -> {
            InputUtils.lockMovement();
            return true;
         }).schedule(e -> {
            for (class_2596 p : this.delayedPackets) {
               NetworkUtils.sendSilentPacket(p);
            }

            this.delayedPackets.clear();
            this.processingPackets = false;
            this.movedInGui = false;
            return true;
         }).schedule(e -> {
            for (class_2596 p : this.delayedPackets) {
               if (p instanceof class_2815) {
                  NetworkUtils.sendSilentPacket(p);
               }
            }

            InputUtils.unlockMovement();
            return true;
         });
      } else {
         task.schedule(e -> {
            InputUtils.lockMovement();
            return true;
         }).schedule(e -> true).schedule(e -> true).schedule(e -> {
            for (class_2596 p : this.delayedPackets) {
               if (!(p instanceof class_2815)) {
                  NetworkUtils.sendSilentPacket(p);
               }
            }

            return true;
         }).schedule(e -> true).schedule(e -> {
            for (class_2596 p : this.delayedPackets) {
               if (p instanceof class_2815) {
                  NetworkUtils.sendSilentPacket(p);
               }
            }

            this.delayedPackets.clear();
            return true;
         }).schedule(e -> true).schedule(e -> {
            InputUtils.unlockMovement();
            this.processingPackets = false;
            this.movedInGui = false;
            return true;
         });
      }
   }

   private boolean movementKeysDown() {
      if (mc != null && mc.method_22683() != null && mc.field_1690 != null) {
         boolean inventory = mc.field_1755 instanceof class_490 || mc.field_1755 instanceof class_481;

         for (class_304 binding : this.movementKeys(true)) {
            if ((
                  !inventory
                     || binding != mc.field_1690.field_1832
                        && (binding != mc.field_1690.field_1867 || mc.field_1690.field_1894.method_1435(mc.field_1690.field_1867))
               )
               && class_3675.method_15987(mc.method_22683().method_4490(), binding.method_1429().method_1444())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private class_304[] movementKeys(boolean includeModifiers) {
      return includeModifiers
         ? new class_304[]{
            mc.field_1690.field_1894,
            mc.field_1690.field_1881,
            mc.field_1690.field_1849,
            mc.field_1690.field_1913,
            mc.field_1690.field_1903,
            mc.field_1690.field_1832,
            mc.field_1690.field_1867
         }
         : new class_304[]{mc.field_1690.field_1894, mc.field_1690.field_1881, mc.field_1690.field_1849, mc.field_1690.field_1913, mc.field_1690.field_1903};
   }

   private boolean shouldAllowMovement() {
      return mc.field_1724 != null && mc.field_1724.field_7512 != null && mc.field_1724.field_7512.field_7761.size() >= 27;
   }

   private boolean isMovementScreen() {
      return mc.field_1755 instanceof class_490 || mc.field_1755 instanceof MenuPanel || mc.field_1755 instanceof class_481;
   }

   private void cleanup() {
      this.delayedPackets.clear();
      this.processingPackets = false;
      this.movedInGui = false;
      InputUtils.unlockMovement();
      this.scriptManager.clear();
   }

   @Override
   public void onDisable() {
      this.cleanup();
      this.swapBypass = false;
      super.onDisable();
   }
}
