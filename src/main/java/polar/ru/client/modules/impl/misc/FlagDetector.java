package polar.ru.client.modules.impl.misc;

import java.util.Locale;
import net.minecraft.class_243;
import net.minecraft.class_7439;
import net.minecraft.class_7827;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventTickPre;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.client.ClientSoundPlayer;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public class FlagDetector extends Module {
   public static FlagDetector INSTANCE = new FlagDetector();
   private static final String[] KEYWORDS = new String[]{
      "grim",
      "grimac",
      "vulcan",
      "matrix",
      "spartan",
      "nocheatplus",
      "nocheat",
      "ncp",
      "karhu",
      "intave",
      "verus",
      "buzz",
      "themis",
      "horizon",
      "kauri",
      "polar ac",
      "anticheat",
      "anti-cheat",
      "watchdog",
      "flag",
      "flags",
      "flagged",
      "vl ",
      " vl",
      "violation",
      "violations",
      "failed",
      "failure",
      "punish",
      "punishment",
      "check ",
      "checks",
      "✈",
      "⚠",
      "ac:",
      "[ac]",
      "suspicious",
      "wtf",
      "banned",
      "kick"
   };
   private final BooleanSetting sound = new BooleanSetting("Sound", true);
   private final BooleanSetting onlyMe = new BooleanSetting("Only Me", false);
   private final BooleanSetting showCounter = new BooleanSetting("Counter", true);
   private final BooleanSetting lagback = new BooleanSetting("Lagback", true);
   private int flags;
   private class_243 lastPos;
   private class_243 lastVel;
   private Object lastWorld;

   public FlagDetector() {
      super("Flag Detector", "Detects anti-cheat flags in chat", Module.ModuleCategory.MISC);
      this.addSettings(this.sound, this.onlyMe, this.showCounter, this.lagback);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.flags = 0;
      this.lastPos = null;
      this.lastVel = null;
      this.lastWorld = null;
   }

   @EventLink
   public void onEvent(EventPacket event) {
      if (mc.field_1724 != null && mc.field_1687 != null && event.getType() == EventPacket.Type.RECEIVE) {
         Object packet = event.getPacket();
         String raw = null;
         if (packet instanceof class_7439 gameMessage) {
            raw = gameMessage.comp_763().getString();
         } else if (packet instanceof class_7827 serverMessage) {
            raw = serverMessage.comp_1097().getString();
         }

         if (raw != null && !raw.isEmpty() && raw.length() <= 300) {
            String lower = raw.toLowerCase(Locale.ROOT);
            if (this.isFlag(lower)) {
               if (this.onlyMe.isState()) {
                  String name = mc.method_1548().method_1676();
                  if (name != null && !lower.contains(name.toLowerCase(Locale.ROOT))) {
                     return;
                  }
               }

               this.reportFlag(raw);
            }
         }
      }
   }

   @EventLink
   public void onTickPre(EventTickPre event) {
      if (this.lagback.isState() && mc.field_1724 != null && mc.field_1687 != null) {
         if (this.lastWorld != mc.field_1687) {
            this.lastWorld = mc.field_1687;
            this.lastPos = null;
            this.lastVel = null;
         } else {
            class_243 pos = mc.field_1724.method_19538();
            if (this.lastPos != null && this.lastVel != null) {
               double dx = pos.field_1352 - this.lastPos.field_1352;
               double dz = pos.field_1350 - this.lastPos.field_1350;
               double dist = Math.sqrt(dx * dx + dz * dz);
               if (dist > 2.5 && dist < 64.0) {
                  double vx = this.lastVel.field_1352;
                  double vz = this.lastVel.field_1350;
                  double horizontalSpeed = Math.sqrt(vx * vx + vz * vz);
                  if (horizontalSpeed > 0.15 && vx * dx + vz * dz < 0.0) {
                     this.reportFlag("Lagback / rubberband (server correction)");
                     this.lastPos = null;
                     this.lastVel = null;
                     return;
                  }
               }
            }

            this.lastPos = pos;
            this.lastVel = mc.field_1724.method_18798();
         }
      }
   }

   private void reportFlag(String raw) {
      this.flags++;
      String prefix = this.showCounter.isState() ? "[" + this.flags + "] " : "";
      ChatUtils.sendMessage(prefix + raw);
      if (this.sound.isState()) {
         ClientSoundPlayer.playSound("second.wav", 0.5, 1.2F);
      }
   }

   private boolean isFlag(String lower) {
      for (String keyword : KEYWORDS) {
         if (lower.contains(keyword)) {
            return true;
         }
      }

      return false;
   }
}
