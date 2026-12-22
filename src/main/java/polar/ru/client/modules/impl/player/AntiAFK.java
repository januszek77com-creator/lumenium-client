package polar.ru.client.modules.impl.player;

import net.minecraft.class_1268;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AntiAFK extends Module {
   public static final AntiAFK INSTANCE = new AntiAFK();
   private final FloatSetting interval = new FloatSetting("Interval", 30.0F, 5.0F, 120.0F, 5.0F);
   private final BooleanSetting jump = new BooleanSetting("Jump", true);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
   private long lastAction;

   public AntiAFK() {
      super("AntiAFK", "Keeps you from being kicked for idling", Module.ModuleCategory.PLAYER);
      this.addSettings(this.interval, this.jump, this.rotate);
   }

   @Override
   public void onEnable() {
      this.lastAction = System.currentTimeMillis();
      super.onEnable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || System.currentTimeMillis() - this.lastAction < this.interval.get() * 1000.0F) {
         return;
      }

      this.lastAction = System.currentTimeMillis();
      mc.field_1724.method_6104(class_1268.field_5808);
      if (this.rotate.isState()) {
         mc.field_1724.method_36456(mc.field_1724.method_36454() + 15.0F);
      }

      if (this.jump.isState() && mc.field_1724.method_24828()) {
         mc.field_1724.method_6043();
      }
   }
}
