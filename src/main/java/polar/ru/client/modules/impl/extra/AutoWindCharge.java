package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1268;
import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;

public class AutoWindCharge extends Module {
   private final BindSetting bind = new BindSetting("Bind", -1);
   private int state = 0;
   private int prevSlot = -1;
   private int ticks = 0;
   private int cooldown = 0;
   private float savedPitch;

   public AutoWindCharge() {
      super("Auto Wind Charge", "Press bind: throws Wind Charge under your feet, returns to previous slot", Module.ModuleCategory.COMBAT);
      this.addSettings(this.bind);
   }

   @Override
   public void onDisable() {
      if (this.state == 1 && X.ready()) {
         this.restore();
      }

      this.state = 0;
      super.onDisable();
   }

   @EventLink
   public void onBinding(EventBinding var1) {
      if (X.ready() && mc.field_1755 == null && this.state == 0 && this.cooldown <= 0) {
         if (this.bind.getKey() != -1 && var1.getKey() == this.bind.getKey()) {
            int var2 = X.findHotbar(var0 -> var0.endsWith("wind_charge"));
            if (var2 >= 0) {
               class_746 var3 = mc.field_1724;
               this.prevSlot = X.selected();
               X.select(var2);
               this.savedPitch = var3.method_36455();
               RotationStorage.update(new Rotation(var3.method_36454(), 90.0F), 360.0F, 360.0F, 45.0F, 45.0F, 12, 2, false);
               mc.field_1761.method_2919(var3, class_1268.field_5808);
               var3.method_6104(class_1268.field_5808);
               this.state = 1;
               this.ticks = 0;
            }
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (!X.ready()) {
         this.state = 0;
      } else {
         if (this.cooldown > 0) {
            this.cooldown--;
         }

         if (this.state == 1 && ++this.ticks >= 2) {
            this.restore();
         }
      }
   }

   private void restore() {
      if (this.prevSlot >= 0) {
         X.select(this.prevSlot);
      }

      this.prevSlot = -1;
      this.state = 0;
      this.cooldown = 10;
   }
}
