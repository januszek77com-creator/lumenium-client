package polar.ru.client.modules.impl.movement;

import net.minecraft.class_1268;
import net.minecraft.class_2886;
import net.minecraft.class_7202;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventSlowWalking;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.mixin.IClientWorldAccessor;

public final class NoSlow extends Module {
   public static final NoSlow INSTANCE = new NoSlow();
   private final ModeSetting mode = new ModeSetting("Mode", "Grim Old", "Grim New", "Grim Old");
   private final BooleanSetting sprint = new BooleanSetting("Sprint", true).visible(() -> this.mode.getCurrent().equals("Grim Old"));

   private NoSlow() {
      super("NoSlow", "Removes slow down while using items (eating, drinking, drawing a bow)", Module.ModuleCategory.MOVEMENT);
      this.addSettings(this.mode, this.sprint);
   }

   @EventLink
   public void onItemUse(EventSlowWalking event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.method_1562() != null) {
         if (this.mode.getCurrent().equals("Grim New")) {
            if (mc.field_1724.method_6048() % 2 == 0) {
               event.setCancelled(true);
            }
         } else {
            if (this.sprint.isState()) {
               this.forceSprint();
            }

            this.sendUseItem(mc.field_1724.method_6058() == class_1268.field_5808 ? class_1268.field_5810 : class_1268.field_5808);
            event.setCancelled(true);
         }
      }
   }

   private void forceSprint() {
      boolean canSprint = mc.field_1724.method_7344().method_7586() > 6 || mc.field_1724.method_31549().field_7478;
      mc.field_1724
         .method_5728(
            canSprint
               && mc.field_1724.field_3913.field_3905 > 0.0F
               && !mc.field_1724.method_5715()
               && !mc.field_1724.method_6128()
               && !mc.field_1724.method_5799()
         );
   }

   private void sendUseItem(class_1268 hand) {
      class_7202 pending = ((IClientWorldAccessor)mc.field_1687).getPendingUpdateManager();
      pending.method_41937();
      int sequence = pending.method_41942();
      pending.close();
      mc.method_1562().method_52787(new class_2886(hand, sequence, mc.field_1724.method_36454(), mc.field_1724.method_36455()));
   }
}
