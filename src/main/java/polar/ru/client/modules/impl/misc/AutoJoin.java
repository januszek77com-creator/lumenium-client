package polar.ru.client.modules.impl.misc;

import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_2678;
import net.minecraft.class_476;
import net.minecraft.class_7439;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoJoin extends Module {
   public static AutoJoin INSTANCE = new AutoJoin();
   private final FloatSetting griefSelection = new FloatSetting("Grief World", 1.0F, 1.0F, 54.0F, 1.0F);
   private final FloatSetting speed = new FloatSetting("Speed", 3.0F, 1.0F, 10.0F, 1.0F);
   private final TimerUtils timerUtil = new TimerUtils();

   public AutoJoin() {
      super("AutoJoin", "Automatically joins the server", Module.ModuleCategory.MISC);
      this.addSettings(this.griefSelection, this.speed);
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      this.handleEventUpdate();
   }

   @EventLink
   public void onPacket(EventPacket eventPacket) {
      if (eventPacket.getType() == EventPacket.Type.RECEIVE) {
         if (eventPacket.getPacket() instanceof class_2678) {
            try {
               if (mc.field_1705 == null || mc.field_1705.method_1750() == null) {
                  return;
               }
            } catch (Exception var4) {
            }
         }

         if (eventPacket.getPacket() instanceof class_7439 packet) {
            String message = packet.comp_763().getString();
            if (!message.contains("К сожалению сервер переполнен") && !message.contains("Wait 20 seconds!") && message.contains("большой поток игроков")) {
            }
         }
      }
   }

   private void handleEventUpdate() {
      if (mc.field_1724 != null && mc.field_1755 != null && mc.field_1755 instanceof class_476 screen) {
         try {
            class_1703 container = screen.method_17577();

            for (int i = 0; i < container.field_7761.size(); i++) {
               String s = ((class_1735)container.field_7761.get(i)).method_7677().method_7964().getString();
               int numberGrief = this.griefSelection.getValue().intValue();
               if ((s.contains("ГРИФЕРСКОЕ ВЫЖИВАНИЕ") || s.contains("ГРИФ #" + numberGrief + " (1.16.5+)"))
                  && this.timerUtil.finished(this.speed.getValue().longValue())) {
                  mc.field_1761.method_2906(container.field_7763, i, 0, class_1713.field_7790, mc.field_1724);
                  this.timerUtil.reset();
               }
            }
         } catch (Exception var6) {
         }
      }
   }
}
