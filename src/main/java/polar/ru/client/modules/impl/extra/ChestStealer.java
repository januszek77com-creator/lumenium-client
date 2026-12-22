package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_476;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class ChestStealer extends Module {
   private final FloatSetting delay = new FloatSetting("Delay (ticks)", 2.0F, 0.0F, 10.0F, 1.0F);
   private final BooleanSetting autoClose = new BooleanSetting("Auto Close", true);
   private int wait = 0;

   public ChestStealer() {
      super("Chest Stealer", "Takes all items from an open chest", Module.ModuleCategory.MISC);
      this.addSettings(this.delay, this.autoClose);
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (!X.ready() || !(mc.field_1755 instanceof class_476)) {
         this.wait = 0;
      } else if (this.wait > 0) {
         this.wait--;
      } else {
         class_476 var2 = (class_476)mc.field_1755;
         class_1703 var3 = var2.method_17577();
         if (var3 != null && var3.field_7761 != null) {
            int var4 = var3.field_7761.size();
            int var5 = var4 - 36;
            if (var5 > 0) {
               Object var6 = X.enumConst("net.minecraft.class_1713", "QUICK_MOVE");
               if (var6 != null) {
                  for (int var7 = 0; var7 < var5; var7++) {
                     class_1735 var8 = var3.method_7611(var7);
                     if (var8 != null && var8.method_7681()) {
                        mc.field_1761.method_2906(var3.field_7763, var7, 0, (class_1713)var6, mc.field_1724);
                        this.wait = (int)this.delay.get();
                        return;
                     }
                  }

                  if (this.autoClose.isState()) {
                     var2.method_25419();
                  }
               }
            }
         }
      }
   }
}
