package polar.ru.client.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AntiBot extends Module {
   public static AntiBot INSTANCE = new AntiBot();
   public static final List<class_1297> isBot = new ArrayList<>();
   private static final String MODE_DEFAULT = "Default";
   private static final String MODE_CAKE_ARTY = "Cake/Arty";
   private final ModeSetting mode = new ModeSetting("Mode", "Default", "Default", "Cake/Arty");

   public AntiBot() {
      super("AntiBot", "Removes anticheat bots", Module.ModuleCategory.COMBAT);
      this.addSettings(this.mode);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      this.newMatrix();
   }

   public void newMatrix() {
      if (mc.field_1687 != null) {
         for (class_1657 player : mc.field_1687.method_18456()) {
            if (mc.field_1724 != player) {
               boolean shouldRemove = this.mode.is("Cake/Arty") ? this.isCakeArtyBot(player) : this.isLegacyBot(player);
               if (shouldRemove) {
                  if (!isBot.contains(player)) {
                     isBot.add(player);
                  }
               } else {
                  isBot.remove(player);
               }
            }
         }
      }
   }

   private boolean isCakeArtyBot(class_1657 player) {
      if (player == null) {
         return false;
      } else {
         return !this.isInvisibleTarget(player) ? false : this.countArmorPieces(player) == 0;
      }
   }

   private boolean isInvisibleTarget(class_1657 player) {
      if (player.method_5767()) {
         return true;
      } else {
         return player.method_6059(class_1294.field_5905) ? true : mc.field_1724 != null && player.method_5756(mc.field_1724);
      }
   }

   private boolean isLegacyBot(class_1657 player) {
      return ((class_1799)player.method_31548().field_7548.get(0)).method_7909() != class_1802.field_8162
         && ((class_1799)player.method_31548().field_7548.get(1)).method_7909() != class_1802.field_8162
         && ((class_1799)player.method_31548().field_7548.get(2)).method_7909() != class_1802.field_8162
         && ((class_1799)player.method_31548().field_7548.get(3)).method_7909() != class_1802.field_8162
         && ((class_1799)player.method_31548().field_7548.get(0)).method_7923()
         && ((class_1799)player.method_31548().field_7548.get(1)).method_7923()
         && ((class_1799)player.method_31548().field_7548.get(2)).method_7923()
         && ((class_1799)player.method_31548().field_7548.get(3)).method_7923()
         && player.method_6079().method_7909() == class_1802.field_8162
         && (
            ((class_1799)player.method_31548().field_7548.get(0)).method_7909() == class_1802.field_8370
               || ((class_1799)player.method_31548().field_7548.get(1)).method_7909() == class_1802.field_8570
               || ((class_1799)player.method_31548().field_7548.get(2)).method_7909() == class_1802.field_8577
               || ((class_1799)player.method_31548().field_7548.get(3)).method_7909() == class_1802.field_8267
               || ((class_1799)player.method_31548().field_7548.get(0)).method_7909() == class_1802.field_8660
               || ((class_1799)player.method_31548().field_7548.get(1)).method_7909() == class_1802.field_8396
               || ((class_1799)player.method_31548().field_7548.get(2)).method_7909() == class_1802.field_8523
               || ((class_1799)player.method_31548().field_7548.get(3)).method_7909() == class_1802.field_8743
         )
         && player.method_6047().method_7909() != class_1802.field_8162
         && !((class_1799)player.method_31548().field_7548.get(0)).method_7986()
         && !((class_1799)player.method_31548().field_7548.get(1)).method_7986()
         && !((class_1799)player.method_31548().field_7548.get(2)).method_7986()
         && !((class_1799)player.method_31548().field_7548.get(3)).method_7986()
         && player.method_7344().method_7586() == 20;
   }

   private int countArmorPieces(class_1657 player) {
      int armorCount = 0;

      for (class_1799 stack : player.method_31548().field_7548) {
         if (stack != null && !stack.method_7960() && stack.method_7909() != class_1802.field_8162) {
            armorCount++;
         }
      }

      return armorCount;
   }

   public static boolean checkBot(class_1309 entity) {
      return entity instanceof class_1657 && isBot.contains(entity);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      isBot.clear();
   }
}
