package polar.ru.client.modules.impl.misc;

import java.net.URI;
import net.minecraft.class_2535;
import net.minecraft.class_2720;
import net.minecraft.class_2856;
import net.minecraft.class_2856.class_2857;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.network.NetworkUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class AntiTexturePack extends Module {
   public static final AntiTexturePack INSTANCE = new AntiTexturePack();
   private static final long NOTIFY_COOLDOWN_MS = 5000L;
   private final BooleanSetting notify = new BooleanSetting("Notify", true);
   private long lastNotifyAt;

   public AntiTexturePack() {
      super("Anti Texture Pack", "Does not download the server texture pack and sends the server a fake loaded status", Module.ModuleCategory.MISC);
      this.addSettings(this.notify);
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (this.isEnable() && event.getType() == EventPacket.Type.RECEIVE) {
         if (event.getPacket() instanceof class_2720 pack) {
            event.cancel();
            class_2535 connection = NetworkUtils.getCurrentConnection();
            if (connection != null && connection.method_10758()) {
               connection.method_10743(new class_2856(pack.comp_2158(), class_2857.field_13016));
               connection.method_10743(new class_2856(pack.comp_2158(), class_2857.field_13017));
            }

            this.notifyBlocked(pack.comp_2159());
         }
      }
   }

   private void notifyBlocked(String url) {
      if (this.notify.isState()) {
         long now = System.currentTimeMillis();
         if (now - this.lastNotifyAt >= 5000L) {
            this.lastNotifyAt = now;
            String host = url;

            try {
               String parsed = new URI(url).getHost();
               if (parsed != null && !parsed.isBlank()) {
                  host = parsed;
               }
            } catch (Exception var6) {
            }

            String label = host == null ? "server" : host;
            mc.execute(() -> ChatUtils.sendMessage("Blocked texture pack download: " + label));
         }
      }
   }
}
