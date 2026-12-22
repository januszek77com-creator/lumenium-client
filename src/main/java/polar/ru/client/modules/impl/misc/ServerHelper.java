package polar.ru.client.modules.impl.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1268;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1839;
import net.minecraft.class_2815;
import net.minecraft.class_2868;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class ServerHelper extends Module {
   public static ServerHelper INSTANCE = new ServerHelper();
   private final ModeSetting mode = new ModeSetting("Mode", "HolyWorld", "HolyWorld", "ReallyWorld", "LonyGrief");
   private final BindSetting stickHW = new BindSetting("Explosion Gadget", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting gulHW = new BindSetting("Ghoul", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting stunHW = new BindSetting("Stun", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting trapkaHW = new BindSetting("Explosion Trap", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting snowHW = new BindSetting("Snow", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting trapkHW = new BindSetting("Trap", -1).visible(() -> this.mode.is("HolyWorld"));
   private final BindSetting antipoletRW = new BindSetting("Anti Fly", -1).visible(() -> this.mode.is("ReallyWorld"));
   private final BindSetting lovushkaRW = new BindSetting("Trap", -1).visible(() -> this.mode.is("ReallyWorld"));
   private final BindSetting unictrapkaLG = new BindSetting("Unique Trap", -1).visible(() -> this.mode.is("LonyGrief"));
   private final BindSetting deflivaLG = new BindSetting("Default Quit", -1).visible(() -> this.mode.is("LonyGrief"));
   private final BindSetting platformaLG = new BindSetting("Platform Quit", -1).visible(() -> this.mode.is("LonyGrief"));
   private final BindSetting disorientationSP = new BindSetting("Disorientation", -1).visible(() -> this.mode.is("Spooky"));
   private final BindSetting trapSP = new BindSetting("Trap", -1).visible(() -> this.mode.is("Spooky"));
   private final BindSetting plastSP = new BindSetting("Layer", -1).visible(() -> this.mode.is("Spooky"));
   private final BindSetting pilSP = new BindSetting("Clear Dust", -1).visible(() -> this.mode.is("Spooky"));
   private final BindSetting snegSP = new BindSetting("Freeze Snow", -1).visible(() -> this.mode.is("Spooky"));
   private final BindSetting auraSP = new BindSetting("God Aura", -1).visible(() -> this.mode.is("Spooky"));
   private class_1792 pendingItem;
   private ServerHelper.Action pendingAction;

   public ServerHelper() {
      super("ServerHelper", "Server helper", Module.ModuleCategory.MISC);
      this.addSettings(
         this.mode,
         this.stickHW,
         this.gulHW,
         this.stunHW,
         this.trapkaHW,
         this.snowHW,
         this.trapkHW,
         this.antipoletRW,
         this.lovushkaRW,
         this.unictrapkaLG,
         this.deflivaLG,
         this.platformaLG,
         this.disorientationSP,
         this.trapSP,
         this.plastSP,
         this.pilSP,
         this.snegSP,
         this.auraSP
      );
   }

   public boolean isSpookyMode() {
      return this.mode.is("Spooky");
   }

   public boolean isLonyMode() {
      return this.mode.is("LonyGrief");
   }

   public boolean isHolyWorldMode() {
      return this.mode.is("HolyWorld");
   }

   public boolean isReallyWorldMode() {
      return this.mode.is("ReallyWorld");
   }

   public List<ServerHelper.HelperBind> getActiveHelperBinds() {
      if (this.mode.is("HolyWorld")) {
         return this.getHolyWorldHelperBinds();
      } else if (this.mode.is("ReallyWorld")) {
         return this.getReallyWorldHelperBinds();
      } else if (this.mode.is("LonyGrief")) {
         return this.getLonyHelperBinds();
      } else {
         return this.mode.is("Spooky") ? this.getSpookyHelperBinds() : List.of();
      }
   }

   public List<ServerHelper.HelperBind> getAllHelperBinds() {
      List binds = new ArrayList();
      binds.addAll(this.getHolyWorldHelperBinds());
      binds.addAll(this.getReallyWorldHelperBinds());
      binds.addAll(this.getLonyHelperBinds());
      binds.addAll(this.getSpookyHelperBinds());
      return binds;
   }

   public String resolveHelperBindName(class_1792 item) {
      String currentModeName = this.resolveHelperBindName(this.getActiveHelperBinds(), item);
      return currentModeName != null ? currentModeName : this.resolveHelperBindName(this.getAllHelperBinds(), item);
   }

   private String resolveHelperBindName(List<ServerHelper.HelperBind> binds, class_1792 item) {
      String resolved = null;

      for (ServerHelper.HelperBind helperBind : binds) {
         if (helperBind.item() == item) {
            if (resolved == null) {
               resolved = helperBind.name();
            } else if (!resolved.equals(helperBind.name())) {
               return null;
            }
         }
      }

      return resolved;
   }

   public List<ServerHelper.HelperBind> getHolyWorldHelperBinds() {
      return List.of(
         new ServerHelper.HelperBind("Explosion Gadget", class_1802.field_8814, this.stickHW),
         new ServerHelper.HelperBind("Ghoul", class_1802.field_8450, this.gulHW),
         new ServerHelper.HelperBind("Stun", class_1802.field_8137, this.stunHW),
         new ServerHelper.HelperBind("Explosion Trap", class_1802.field_8662, this.trapkaHW),
         new ServerHelper.HelperBind("Snow", class_1802.field_8543, this.snowHW),
         new ServerHelper.HelperBind("Trap", class_1802.field_8882, this.trapkHW)
      );
   }

   public List<ServerHelper.HelperBind> getReallyWorldHelperBinds() {
      return List.of(
         new ServerHelper.HelperBind("Anti Fly", class_1802.field_8450, this.antipoletRW),
         new ServerHelper.HelperBind("Trap", class_1802.field_8207, this.lovushkaRW)
      );
   }

   public List<ServerHelper.HelperBind> getLonyHelperBinds() {
      return List.of(
         new ServerHelper.HelperBind("Unique Trap", class_1802.field_22421, this.unictrapkaLG),
         new ServerHelper.HelperBind("Default Quit", class_1802.field_8135, this.deflivaLG),
         new ServerHelper.HelperBind("Platform Quit", class_1802.field_8696, this.platformaLG)
      );
   }

   public List<ServerHelper.HelperBind> getSpookyHelperBinds() {
      return List.of(
         new ServerHelper.HelperBind("Disorientation", class_1802.field_8449, this.disorientationSP),
         new ServerHelper.HelperBind("Trap", class_1802.field_22021, this.trapSP),
         new ServerHelper.HelperBind("Layer", class_1802.field_8551, this.plastSP),
         new ServerHelper.HelperBind("Clear Dust", class_1802.field_8479, this.pilSP),
         new ServerHelper.HelperBind("Freeze Snow", class_1802.field_8543, this.snegSP),
         new ServerHelper.HelperBind("God Aura", class_1802.field_8614, this.auraSP)
      );
   }

   @Override
   public void onEnable() {
      this.pendingItem = null;
      this.pendingAction = null;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.pendingItem = null;
      this.pendingAction = null;
      super.onDisable();
   }

   @EventLink
   public void onBinding(EventBinding event) {
      if (mc.field_1755 == null) {
         int key = event.getKey();
         if (this.mode.is("HolyWorld")) {
            if (key == this.stickHW.getKey()) {
               this.pendingAction = ServerHelper.Action.STICK_HW;
               this.pendingAction = ServerHelper.Action.STICK_HW;
            } else if (key == this.gulHW.getKey()) {
               this.pendingAction = ServerHelper.Action.GUL_HW;
            } else if (key == this.stunHW.getKey()) {
               this.pendingAction = ServerHelper.Action.STUN_HW;
            } else if (key == this.trapkaHW.getKey()) {
               this.pendingAction = ServerHelper.Action.TRAPKA_HW;
            } else if (key == this.snowHW.getKey()) {
               this.pendingAction = ServerHelper.Action.SNOW_HW;
            } else if (key == this.trapkHW.getKey()) {
               this.pendingAction = ServerHelper.Action.TRAPK_HW;
            }
         } else if (this.mode.is("ReallyWorld")) {
            if (key == this.antipoletRW.getKey()) {
               this.pendingAction = ServerHelper.Action.ANTIPOLET_RW;
            } else if (key == this.lovushkaRW.getKey()) {
               this.pendingAction = ServerHelper.Action.LOVUSHKA_RW;
            }
         } else if (this.mode.is("LonyGrief")) {
            if (key == this.unictrapkaLG.getKey()) {
               this.pendingItem = class_1802.field_22421;
            } else if (key == this.deflivaLG.getKey()) {
               this.pendingItem = class_1802.field_8135;
            } else if (key == this.platformaLG.getKey()) {
               this.pendingItem = class_1802.field_8696;
            }
         } else if (this.mode.is("Spooky")) {
            if (key == this.disorientationSP.getKey()) {
               this.pendingAction = ServerHelper.Action.DISORIENTATION_SP;
            } else if (key == this.trapSP.getKey()) {
               this.pendingAction = ServerHelper.Action.TRAP_SP;
            } else if (key == this.plastSP.getKey()) {
               this.pendingAction = ServerHelper.Action.PLAST_SP;
            } else if (key == this.pilSP.getKey()) {
               this.pendingAction = ServerHelper.Action.DUST_SP;
            } else if (key == this.snegSP.getKey()) {
               this.pendingAction = ServerHelper.Action.FREEZE_SNOW_SP;
            } else if (key == this.auraSP.getKey()) {
               this.pendingAction = ServerHelper.Action.AURA_SP;
            }
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         this.pendingItem = null;
         this.pendingAction = null;
      } else if (this.mode.is("LonyGrief")) {
         if (this.pendingItem != null) {
            InventoryUtils.swapAndUseHvH(this.pendingItem);
            this.pendingItem = null;
         }
      } else if (this.pendingAction != null && mc.field_1761 != null) {
         if (this.mode.is("ReallyWorld")) {
            if (this.pendingAction == ServerHelper.Action.ANTIPOLET_RW) {
               if (!InventoryUtils.hasItem(class_1802.field_8450)) {
                  ChatUtils.sendMessage("Anti Fly not found!");
                  this.pendingAction = null;
                  return;
               }

               if (mc.field_1724.method_7357().method_7904(new class_1799(class_1802.field_8450))) {
                  ChatUtils.sendMessage("The flight item is on cooldown");
                  this.pendingAction = null;
                  return;
               }

               boolean used = InventoryUtils.antipoletrwfix(class_1802.field_8450);
               ChatUtils.sendMessage(used ? "Used Anti Fly!" : "Anti Fly not found!");
               this.pendingAction = null;
               return;
            }

            if (this.pendingAction == ServerHelper.Action.LOVUSHKA_RW) {
               this.useSimpleItem(class_1802.field_8207, "Used Trap!", "Trap not found!");
               this.pendingAction = null;
               return;
            }
         }

         this.useAction(this.pendingAction);
         this.pendingAction = null;
      }
   }

   private void useSimpleItem(class_1792 item, String successText, String failText) {
      if (mc.field_1724.method_7357().method_7904(new class_1799(item))) {
         ChatUtils.sendMessage("The item is on cooldown");
      } else if (mc.field_1724.method_6047().method_7909() == item) {
         mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
         mc.field_1724.method_6104(class_1268.field_5808);
         ChatUtils.sendMessage(successText);
      } else if (mc.field_1724.method_6079().method_7909() == item) {
         mc.field_1761.method_2919(mc.field_1724, class_1268.field_5810);
         mc.field_1724.method_6104(class_1268.field_5810);
         ChatUtils.sendMessage(successText);
      } else {
         int hotbarSlot = this.findItemSlot(item, 0, 8);
         if (hotbarSlot != -1) {
            int previousSlot = mc.field_1724.method_31548().field_7545;
            mc.field_1724.field_3944.method_52787(new class_2868(hotbarSlot));
            mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            mc.field_1724.method_6104(class_1268.field_5808);
            mc.field_1724.field_3944.method_52787(new class_2868(previousSlot));
            ChatUtils.sendMessage(successText);
         } else {
            int inventorySlot = this.findItemSlot(item, 9, 35);
            if (inventorySlot != -1) {
               this.useFromInventorySlot(inventorySlot);
               ChatUtils.sendMessage(successText);
            } else {
               ChatUtils.sendMessage(failText);
            }
         }
      }
   }

   private void useAction(ServerHelper.Action action) {
      if (mc.field_1724.method_7357().method_7904(new class_1799(action.item))) {
         ChatUtils.sendMessage("The item " + action.cooldownName + " is on cooldown");
      } else if (this.matchesAction(mc.field_1724.method_6047(), action)) {
         mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
         mc.field_1724.method_6104(class_1268.field_5808);
         ChatUtils.sendMessage(action.successText);
      } else if (this.matchesAction(mc.field_1724.method_6079(), action)) {
         mc.field_1761.method_2919(mc.field_1724, class_1268.field_5810);
         mc.field_1724.method_6104(class_1268.field_5810);
         ChatUtils.sendMessage(action.successText);
      } else {
         int hotbarSlot = this.findMatchingSlot(action, 0, 8);
         if (hotbarSlot != -1) {
            int previousSlot = mc.field_1724.method_31548().field_7545;
            mc.field_1724.field_3944.method_52787(new class_2868(hotbarSlot));
            mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            mc.field_1724.method_6104(class_1268.field_5808);
            mc.field_1724.field_3944.method_52787(new class_2868(previousSlot));
            ChatUtils.sendMessage(action.successText);
         } else {
            int inventorySlot = this.findMatchingSlot(action, 9, 35);
            if (inventorySlot != -1) {
               this.useFromInventorySlot(inventorySlot);
               ChatUtils.sendMessage(action.successText);
            } else {
               ChatUtils.sendMessage(action.failText);
            }
         }
      }
   }

   private void useFromInventorySlot(int inventorySlot) {
      int previousSlot = mc.field_1724.method_31548().field_7545;
      int hotbarSlot = this.findTemporaryHotbarSlot();
      int screenSlot = this.toScreenSlot(inventorySlot);
      mc.field_1761.method_2906(0, screenSlot, hotbarSlot, class_1713.field_7791, mc.field_1724);
      mc.field_1724.field_3944.method_52787(new class_2815(0));
      mc.field_1724.field_3944.method_52787(new class_2868(hotbarSlot));
      mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
      mc.field_1724.method_6104(class_1268.field_5808);
      mc.field_1724.field_3944.method_52787(new class_2868(previousSlot));
      mc.field_1761.method_2906(0, screenSlot, hotbarSlot, class_1713.field_7791, mc.field_1724);
      mc.field_1724.field_3944.method_52787(new class_2815(0));
   }

   private int findTemporaryHotbarSlot() {
      int fallback = 8;

      for (int slot = 0; slot < 9; slot++) {
         if (slot != mc.field_1724.method_31548().field_7545) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
            if (stack.method_7960()) {
               return slot;
            }

            if (stack.method_7976() == class_1839.field_8952) {
               fallback = slot;
            }
         }
      }

      return fallback;
   }

   private int findItemSlot(class_1792 item, int start, int end) {
      for (int slot = start; slot <= end; slot++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960() && stack.method_7909() == item) {
            return slot;
         }
      }

      return -1;
   }

   private int findMatchingSlot(ServerHelper.Action action, int start, int end) {
      for (int slot = start; slot <= end; slot++) {
         if (this.matchesAction(mc.field_1724.method_31548().method_5438(slot), action)) {
            return slot;
         }
      }

      return -1;
   }

   private int toScreenSlot(int inventorySlot) {
      return inventorySlot >= 0 && inventorySlot <= 8 ? 36 + inventorySlot : inventorySlot;
   }

   private boolean matchesAction(class_1799 stack, ServerHelper.Action action) {
      return stack != null && !stack.method_7960() && stack.method_7909() == action.item
         ? stack.method_7964().getString().toLowerCase(Locale.ROOT).contains(action.query)
         : false;
   }

   private enum Action {
      STICK_HW("взрыв", "штучки", class_1802.field_8814, "Used explosion gadget!", "Explosion gadget not found!"),
      GUL_HW("гул", "гула", class_1802.field_8450, "Used ghoul!", "Ghoul not found!"),
      STUN_HW("стан", "стана", class_1802.field_8137, "Used stun!", "Stun not found!"),
      TRAPKA_HW("взрыв", "трапки", class_1802.field_8662, "Used explosion trap!", "Explosion trap not found!"),
      SNOW_HW("снег", "снега", class_1802.field_8543, "Used snow!", "Snow not found!"),
      TRAPK_HW("трапка", "трапки", class_1802.field_8882, "Used trap!", "Trap not found!"),
      ANTIPOLET_RW("анти", "полёта", class_1802.field_8450, "Used Anti Fly!", "Anti Fly not found!"),
      LOVUSHKA_RW("ловушка", "ловушки", class_1802.field_8207, "Used Trap!", "Trap not found!"),
      DISORIENTATION_SP("дезориентация", "дезориентации", class_1802.field_8449, "Used Disorientation!", "Disorientation not found!"),
      TRAP_SP("трапка", "трапки", class_1802.field_22021, "Used trap!", "Trap not found!"),
      PLAST_SP("пласт", "пласта", class_1802.field_8551, "Used plastic!", "Plastic not found!"),
      DUST_SP("явная пыль", "пыли", class_1802.field_8479, "Used dust!", "Dust not found!"),
      FREEZE_SNOW_SP("заморозка", "снега", class_1802.field_8543, "Used snow!", "Snow not found!"),
      AURA_SP("божья", "ауры", class_1802.field_8614, "Used aura!", "Aura not found!");

      private final String query;
      private final String cooldownName;
      private final class_1792 item;
      private final String successText;
      private final String failText;

      Action(String query, String cooldownName, class_1792 item, String successText, String failText) {
         this.query = query;
         this.cooldownName = cooldownName;
         this.item = item;
         this.successText = successText;
         this.failText = failText;
      }
   }

   public record HelperBind(String name, class_1792 item, BindSetting bind) {
   }
}
