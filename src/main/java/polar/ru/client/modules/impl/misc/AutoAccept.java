package polar.ru.client.modules.impl.misc;

import java.util.Locale;
import net.minecraft.class_7439;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class AutoAccept extends Module {
   public static AutoAccept INSTANCE = new AutoAccept();
   private final BooleanSetting onlyFriend = new BooleanSetting("Friends Only", false);

   public AutoAccept() {
      super("AutoAccept", "Automatically accepts teleport", Module.ModuleCategory.MISC);
      this.addSettings(this.onlyFriend);
   }

   @EventLink
   public void onEvent(EventPacket event) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && event.getType() == EventPacket.Type.RECEIVE
         && event.getPacket() instanceof class_7439 messagePacket) {
         String raw = messagePacket.comp_763().getString().toLowerCase(Locale.ROOT);
         if (raw.contains("телепортироваться")
            || raw.contains("has requested teleport")
            || raw.contains("просит к вам телепортироваться")
            || raw.contains("запрашивает телепорт к вам")) {
            if (this.onlyFriend.isState()) {
               boolean isFriend = false;
               if (polar.INSTANCE.friendStorage != null) {
                  for (String friend : polar.INSTANCE.friendStorage.getFriends()) {
                     if (raw.contains(friend.toLowerCase(Locale.ROOT))) {
                        isFriend = true;
                        break;
                     }
                  }
               }

               if (!isFriend) {
                  return;
               }
            }

            mc.field_1724.field_3944.method_45730("tpyes");
         }
      }
   }
}
