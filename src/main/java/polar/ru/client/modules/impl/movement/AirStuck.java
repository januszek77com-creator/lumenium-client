package polar.ru.client.modules.impl.movement;

import net.minecraft.class_1304;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2815;
import net.minecraft.class_2828;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventMove;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.utils.player.InventoryUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AirStuck extends Module {
   public static AirStuck INSTANCE = new AirStuck();
   private final BooleanSetting lonyGriefBypass = new BooleanSetting("Melt On Timing", false);
   public final BooleanSetting extraRangeEnabled = new BooleanSetting("Extra Distance On", false);
   public final FloatSetting extraRange = new FloatSetting("Extra Distance", 1.0F, 1.0F, 5.0F, 0.1F);
   private class_243 freezePosition = class_243.field_1353;
   private boolean frozen = false;
   private boolean swapped = false;

   public AirStuck() {
      super("Air Stuck", "Allows hanging in the air", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.lonyGriefBypass, this.extraRangeEnabled, this.extraRange);
   }

   @Override
   public void onEnable() {
      this.frozen = false;
      this.swapped = false;
      if (mc.field_1724 != null) {
         if (!this.lonyGriefBypass.isState()) {
            this.freezePosition = mc.field_1724.method_19538();
            this.frozen = true;
         }

         class_1799 chestStack = mc.field_1724.method_6118(class_1304.field_6174);
         if (chestStack.method_31574(class_1802.field_8833)) {
            int slot = InventoryUtils.findBestChestplateSlot();
            if (slot != -1) {
               this.performSwap(slot);
               this.swapped = true;
            }
         }
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      int slot = InventoryUtils.findBestElytraSlot();
      if (slot != -1) {
         this.performSwap(slot);
      }

      this.swapped = false;
      this.frozen = false;
      super.onDisable();
   }

   private void performSwap(int slot) {
      if (slot >= 0 && slot < 9) {
         mc.field_1761.method_2906(0, 6, slot, class_1713.field_7791, mc.field_1724);
      } else {
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, 6, 0, class_1713.field_7791, mc.field_1724);
         mc.field_1761.method_2906(0, slot, 0, class_1713.field_7791, mc.field_1724);
      }

      mc.field_1724.field_3944.method_52787(new class_2815(0));
   }

   @EventLink
   public void onMove(EventMove e) {
      if (mc.field_1724 != null) {
         if (this.lonyGriefBypass.isState() && !this.frozen && mc.field_1724.field_6017 > 0.0F && mc.field_1724.method_18798().field_1351 < 0.0) {
            this.freezePosition = mc.field_1724.method_19538();
            this.frozen = true;
         }

         if (this.frozen) {
            e.setMovePos(class_243.field_1353);
            mc.field_1724.method_5814(this.freezePosition.field_1352, this.freezePosition.field_1351, this.freezePosition.field_1350);
            mc.field_1724.method_18800(0.0, 0.0, 0.0);
         }
      }
   }

   @EventLink
   public void onPacket(EventPacket e) {
      if (this.frozen && mc.field_1724 != null && e.getPacket() instanceof class_2828) {
         e.cancel();
      }
   }

   public float getExtraRangeValue() {
      return this.isEnable() && this.extraRangeEnabled.isState() ? this.extraRange.getValue().floatValue() : 0.0F;
   }
}
