package polar.ru.client.modules.impl.player;

import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.PlaceUtil;

public class AutoMLG extends Module {
   public static final AutoMLG INSTANCE = new AutoMLG();
   private boolean placed;
   private int previousSlot = -1;
   private int wait;

   public AutoMLG() {
      super("AutoMLG", "Places water before you hit the ground", Module.ModuleCategory.PLAYER);
   }

   @Override
   public void onDisable() {
      this.placed = false;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null) {
         this.placed = false;
         return;
      }

      if (this.placed) {
         // po wyladowaniu zbieramy wode z powrotem
         if (++this.wait >= 3 && (mc.field_1724.method_24828() || mc.field_1724.method_5799())) {
            int bucket = PlaceUtil.findHotbar(class_1802.field_8550);
            if (bucket >= 0) {
               PlaceUtil.select(bucket);
               mc.field_1724.method_36457(90.0F);
               mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            }

            PlaceUtil.select(this.previousSlot);
            this.placed = false;
         } else if (this.wait > 40) {
            this.placed = false;
         }

         return;
      }

      if (mc.field_1724.field_6017 > 3.0F && !mc.field_1724.method_6128() && mc.field_1724.method_18798().field_1351 < 0.0) {
         int water = PlaceUtil.findHotbar(class_1802.field_8705);
         if (water < 0) {
            return;
         }

         class_2338 pos = mc.field_1724.method_24515();

         for (int i = 1; i <= 3; i++) {
            if (!mc.field_1687.method_8320(pos.method_10087(i)).method_45474()) {
               this.previousSlot = mc.field_1724.method_31548().field_7545;
               PlaceUtil.select(water);
               mc.field_1724.method_36457(90.0F);
               mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
               this.placed = true;
               this.wait = 0;
               return;
            }
         }
      }
   }
}
