package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1835;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;

public class ItemRelease extends Module {
   public static ItemRelease INSTANCE = new ItemRelease();
   private final ListSetting items = new ListSetting(
      "Items", new BooleanSetting("Bow", true), new BooleanSetting("Trident", false), new BooleanSetting("Crossbow", true)
   );
   private final FloatSetting tickBow = new FloatSetting("Shot Delay", 2.5F, 2.0F, 5.0F, 0.05F).visible(() -> this.items.is("Bow"));

   public ItemRelease() {
      super("ItemRelease", "Automatically releases an item when fully charged", Module.ModuleCategory.COMBAT);
      this.addSettings(this.items, this.tickBow);
   }

   @EventLink
   public void onUpdate(EventUpdate e) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.items.is("Bow")
            && mc.field_1724.method_6047().method_7909() instanceof class_1753
            && mc.field_1724.method_6115()
            && mc.field_1724.method_6048() >= this.tickBow.getValue().floatValue()) {
            mc.field_1761.method_2897(mc.field_1724);
         }

         if (this.items.is("Trident")
            && mc.field_1724.method_6047().method_7909() instanceof class_1835
            && mc.field_1724.method_6115()
            && mc.field_1724.method_6048() >= 10) {
            mc.field_1761.method_2897(mc.field_1724);
         }

         if (this.items.is("Crossbow")
            && mc.field_1724.method_6047().method_7909() instanceof class_1764
            && mc.field_1724.method_6115()
            && mc.field_1724.method_6048() >= class_1764.method_7775(mc.field_1724.method_6047(), mc.field_1724)) {
            mc.field_1761.method_2897(mc.field_1724);
         }
      }
   }
}
