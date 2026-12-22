package polar.ru.client.modules.impl.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_243;
import net.minecraft.class_476;
import net.minecraft.class_640;
import net.minecraft.class_7439;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AutoDuel extends Module {
   public static AutoDuel INSTANCE = new AutoDuel();
   public ModeSetting mode = new ModeSetting("Mode", "Orbs", "Shield", "Thorns", "Bow", "Totems", "NoDebuff", "Orbs", "Classic", "Cheater", "Nether");
   private static final Pattern NAME_PATTERN = Pattern.compile("^\\w{3,16}$");
   private final List<String> sent = new ArrayList<>();
   private final TimerUtils duelT = new TimerUtils();
   private final TimerUtils clrT = new TimerUtils();
   private final TimerUtils pickT = new TimerUtils();
   private final TimerUtils setT = new TimerUtils();
   private class_243 lastPos;
   private boolean inDuel;

   public AutoDuel() {
      super("AutoDuel", "Automatically sends a duel", Module.ModuleCategory.MISC);
      this.addSettings(this.mode);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.sent.clear();
      this.inDuel = false;
      if (mc.field_1724 != null) {
         this.lastPos = mc.field_1724.method_19538();
      }

      this.duelT.reset();
      this.clrT.reset();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.sent.clear();
      this.inDuel = false;
   }

   @EventLink
   public void onUpdate(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null && !this.inDuel) {
         if (this.lastPos != null && mc.field_1724.method_19538().method_1022(this.lastPos) > 500.0) {
            this.toggle();
         } else {
            this.lastPos = mc.field_1724.method_19538();
            if (this.clrT.getElapsedTime() >= 30000L) {
               this.sent.clear();
               this.clrT.reset();
            }

            if (this.duelT.getElapsedTime() >= 350L) {
               this.sendDuel();
               this.duelT.reset();
            }

            this.handleGui();
         }
      }
   }

   @EventLink
   public void onPacket(EventPacket e) {
      if (mc.field_1724 != null && mc.field_1687 != null && e.getType() == EventPacket.Type.RECEIVE && e.getPacket() instanceof class_7439 p) {
         String msg = p.comp_763().getString().toLowerCase();
         if (msg.contains("начало") && msg.contains("через") && msg.contains("секунд") || msg.contains("поединок начался") || msg.contains("во время поединка")
            )
          {
            this.inDuel = true;
            this.toggle();
         }
      }
   }

   private void sendDuel() {
      for (String p : this.getPlayers()) {
         if (!this.sent.contains(p) && !p.equals(mc.field_1724.method_5477().getString())) {
            mc.method_1562().method_45730("duel " + p);
            this.sent.add(p);
            break;
         }
      }
   }

   private void handleGui() {
      if (mc.field_1755 instanceof class_476 s) {
         int var4 = ((class_1707)s.method_17577()).field_7763;
         String t = s.method_25440().getString();
         if (t.contains("Set Selection") && this.pickT.getElapsedTime() >= 50L) {
            mc.field_1761.method_2906(var4, this.getModeSlot(), 0, class_1713.field_7794, mc.field_1724);
            this.pickT.reset();
         } else if (t.contains("Duel Settings") && this.setT.getElapsedTime() >= 50L) {
            mc.field_1761.method_2906(var4, 0, 0, class_1713.field_7794, mc.field_1724);
            this.setT.reset();
         }
      }
   }

   private int getModeSlot() {
      if (this.mode.is("Shield")) {
         return 0;
      } else if (this.mode.is("Thorns")) {
         return 1;
      } else if (this.mode.is("Bow")) {
         return 2;
      } else if (this.mode.is("Totems")) {
         return 3;
      } else if (this.mode.is("NoDebuff")) {
         return 4;
      } else if (this.mode.is("Orbs")) {
         return 5;
      } else if (this.mode.is("Classic")) {
         return 6;
      } else if (this.mode.is("Cheater")) {
         return 7;
      } else {
         return this.mode.is("Nether") ? 8 : 5;
      }
   }

   private List<String> getPlayers() {
      List list = new ArrayList();
      if (mc.method_1562() == null) {
         return list;
      }

      for (class_640 e : mc.method_1562().method_2880()) {
         String n = e.method_2966().getName();
         if (NAME_PATTERN.matcher(n).matches()) {
            list.add(n);
         }
      }

      return list;
   }
}
