package polar.ru.client.modules.impl.misc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AutoLeave extends Module {
   public static final AutoLeave INSTANCE = new AutoLeave();
   private static final Set<String> STAFF_PREFIXES = new HashSet<>(
      Arrays.asList("supp", "mod", "der", "adm", "wne", "curat", "dev", "yt", "мод", "помо", "адм", "владе", "курато", "сапп", "ютуб", "стажер", "сотрудник")
   );
   private final FloatSetting leaveDistance = new FloatSetting("Trigger Distance", 5.0F, 3.0F, 50.0F, 1.0F);
   private final ListSetting leaveIfSeen = new ListSetting("Leave When Spotted", new BooleanSetting("Player", true), new BooleanSetting("Moderator", false));
   private final ModeSetting leaveType = new ModeSetting("Leave Type", "In Main Menu", "In Main Menu", "/hub", "/home", "/spawn");
   private final BooleanSetting leaveDisable = new BooleanSetting("Disable After Leaving", true);
   private int cooldownTicks;

   public AutoLeave() {
      super("AutoLeave", "Leaves the server when it notices a nearby player", Module.ModuleCategory.MISC);
      this.addSettings(this.leaveDistance, this.leaveIfSeen, this.leaveType, this.leaveDisable);
   }

   @Override
   public void onEnable() {
      this.cooldownTicks = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.cooldownTicks = 0;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
         } else {
            float maxDistance = this.leaveDistance.get();

            for (class_1657 player : mc.field_1687.method_18456()) {
               if (player != null && player != mc.field_1724 && mc.field_1724.method_5739(player) <= maxDistance && this.shouldLeaveFor(player)) {
                  this.triggerLeave();
                  break;
               }
            }
         }
      }
   }

   private boolean shouldLeaveFor(class_1657 player) {
      return this.isModerator(player) ? this.leaveIfSeen.is("Moderator") : this.leaveIfSeen.is("Player");
   }

   private boolean isModerator(class_1657 player) {
      if (player == null) {
         return false;
      }

      String name = player.method_5477().getString();
      if (polar.INSTANCE != null && polar.INSTANCE.staffStorage != null && polar.INSTANCE.staffStorage.isStaff(name)) {
         return true;
      }

      class_268 team = player.method_5781();
      if (team == null) {
         return false;
      }

      String prefix = team.method_1144().getString().toLowerCase(Locale.ROOT);

      for (String candidate : STAFF_PREFIXES) {
         if (prefix.contains(candidate)) {
            return true;
         }
      }

      return false;
   }

   private void triggerLeave() {
      String var1 = this.leaveType.getCurrent();
      switch (var1) {
         case "In Main Menu":
            this.disconnectLeave();
            break;
         case "/hub":
            this.commandLeave("hub");
            break;
         case "/home":
            this.commandLeave("home home");
            break;
         case "/spawn":
            this.commandLeave("spawn");
      }
   }

   private void disconnectLeave() {
      if (mc.method_1562() == null) {
         ChatUtils.sendMessage("Module does not work in singleplayer");
      } else {
         mc.method_1562().method_48296().method_10747(class_2561.method_43470("AutoLeave"));
         if (this.leaveDisable.isState()) {
            this.toggle();
         }
      }
   }

   private void commandLeave(String command) {
      if (mc.method_1562() == null) {
         ChatUtils.sendMessage("AutoLeave cannot be used in singleplayer!");
      } else {
         mc.method_1562().method_45730(command);
         this.cooldownTicks = this.leaveDisable.isState() ? 10 : 30;
         if (this.leaveDisable.isState()) {
            this.toggle();
         }
      }
   }
}
