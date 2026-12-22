package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventGameUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class AutoClicker extends Module {
   public static AutoClicker INSTANCE = new AutoClicker();
   private final FloatSetting cps = new FloatSetting("CPS", 10.0F, 1.0F, 20.0F, 0.5F);
   private final FloatSetting jitter = new FloatSetting("Jitter", 10.0F, 0.0F, 50.0F, 1.0F);
   private final BooleanSetting onlyHolding = new BooleanSetting("Only When Holding", true);
   private final BooleanSetting onlyOnTarget = new BooleanSetting("Only On Target", false);
   private final BooleanSetting weaponsOnly = new BooleanSetting("Weapons Only", false);
   private long nextClick = 0L;

   public AutoClicker() {
      super("AutoClicker", "Automatically clicks the attack button", Module.ModuleCategory.COMBAT);
      this.addSettings(this.cps, this.jitter, this.onlyHolding, this.onlyOnTarget, this.weaponsOnly);
   }

   private boolean isWeapon(class_1799 stack) {
      return stack.method_7909() instanceof class_1829 || stack.method_7909() instanceof class_1743;
   }

   @EventLink
   public void onGameUpdate(EventGameUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (mc.field_1755 != null || !mc.field_1724.method_5805() || mc.field_1724.method_6115()) {
            return;
         }

         if (this.onlyHolding.isState() && !mc.field_1690.field_1886.method_1434()) {
            return;
         }

         if (this.weaponsOnly.isState() && !this.isWeapon(mc.field_1724.method_6047())) {
            return;
         }

         if (this.onlyOnTarget.isState() && !(mc.field_1765 instanceof class_3966)) {
            return;
         }

         long now = System.currentTimeMillis();
         if (now < this.nextClick) {
            return;
         }

         float jitter = this.jitter.get();
         double effective = this.cps.get();
         if (jitter > 0.0F) {
            effective *= 1.0 + (Math.random() * 2.0 - 1.0) * (jitter / 100.0);
         }

         this.nextClick = now + (long)(1000.0 / Math.max(0.1, effective));
         this.click();
      }
   }

   private void click() {
      if (mc.field_1765 instanceof class_3966 hit && hit.method_17782() != null && hit.method_17782().method_5805()) {
         mc.field_1761.method_2918(mc.field_1724, hit.method_17782());
         mc.field_1724.method_6104(class_1268.field_5808);
      } else if (mc.field_1765 instanceof class_3965 blockHit && mc.field_1690.field_1886.method_1434()) {
         if (mc.field_1761 != null) {
            mc.field_1761.method_2910(blockHit.method_17777(), blockHit.method_17780());
         }

         mc.field_1724.method_6104(class_1268.field_5808);
      } else {
         mc.field_1724.method_6104(class_1268.field_5808);
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.nextClick = 0L;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.nextClick = 0L;
   }
}
