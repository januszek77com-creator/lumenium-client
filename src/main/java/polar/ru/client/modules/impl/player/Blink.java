package polar.ru.client.modules.impl.player;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.class_2596;
import net.minecraft.class_2828;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.network.NetworkUtils;
import polar.ru.client.modules.Module;

public class Blink extends Module {
   public static final Blink INSTANCE = new Blink();
   private final Queue<class_2596<?>> packets = new ConcurrentLinkedQueue<>();
   private volatile boolean flushing;

   public Blink() {
      super("Blink", "Holds movement packets and sends them when disabled", Module.ModuleCategory.PLAYER);
   }

   @Override
   public void onEnable() {
      this.packets.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.flush();
      super.onDisable();
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (!this.flushing && mc.field_1724 != null && event.getType() == EventPacket.Type.SEND && event.getPacket() instanceof class_2828) {
         this.packets.add(event.getPacket());
         event.cancel();
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.packets.clear();
      } else if (this.packets.size() > 400) {
         this.flush();
      }
   }

   private void flush() {
      if (mc.method_1562() == null) {
         this.packets.clear();
         return;
      }

      this.flushing = true;
      class_2596<?> packet;

      while ((packet = this.packets.poll()) != null) {
         NetworkUtils.sendSilentPacket(packet);
      }

      this.flushing = false;
   }
}
