package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2828.class_2829;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventAttackEntityPost;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class MaceKill extends Module {
   public static MaceKill INSTANCE = new MaceKill();
   private static final double CLEARANCE = 0.05;
   private final FloatSetting spoofFall = new FloatSetting("Spoof Fall", 20.0F, 10.0F, 100.0F, 1.0F);
   private final FloatSetting maxDistance = new FloatSetting("Max Distance", 3.0F, 2.0F, 6.0F, 0.5F);
   private final FloatSetting cooldown = new FloatSetting("Cooldown", 1000.0F, 0.0F, 5000.0F, 100.0F);
   private final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);
   private final BooleanSetting ignoreFriends = new BooleanSetting("Ignore Friends", true);
   private boolean pendingCleanup;
   private long lastSpoofMs;

   private MaceKill() {
      super("Mace Kill", "Makes every mace hit one-shot the target even without falling", Module.ModuleCategory.COMBAT);
      this.addSettings(this.spoofFall, this.maxDistance, this.cooldown, this.playersOnly, this.ignoreFriends);
   }

   @Override
   public void onDisable() {
      this.pendingCleanup = false;
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      class_1297 rawTarget = event.getTarget();
      if (this.isEnable()
         && mc.field_1724 != null
         && mc.field_1687 != null
         && mc.method_1562() != null
         && event.getPlayer() == mc.field_1724
         && rawTarget instanceof class_1309 target
         && target != mc.field_1724
         && !(rawTarget instanceof class_1531)
         && !GhostRenderUtils.isGhostEntity(rawTarget)
         && !this.pendingCleanup) {
         if (!this.playersOnly.isState() || rawTarget instanceof class_1657) {
            if (!this.ignoreFriends.isState()
               || polar.INSTANCE == null
               || polar.INSTANCE.friendStorage == null
               || !polar.INSTANCE.friendStorage.isFriend(rawTarget.method_5477().getString())) {
               class_1799 hand = mc.field_1724.method_6047();
               if (!hand.method_7960() && hand.method_31574(class_1802.field_49814)) {
                  if (!mc.field_1724.method_6128() && !mc.field_1724.method_6101() && !mc.field_1724.method_5799() && !mc.field_1724.method_5771()) {
                     double reach = this.maxDistance.get();
                     double dx = mc.field_1724.method_33571().field_1352 - target.method_23317();
                     double dy = mc.field_1724.method_33571().field_1351 - target.method_5829().method_1005().field_1351;
                     double dz = mc.field_1724.method_33571().field_1350 - target.method_23321();
                     if (!(dx * dx + dy * dy + dz * dz > reach * reach)) {
                        long now = System.currentTimeMillis();
                        if (!((float)(now - this.lastSpoofMs) < this.cooldown.get())) {
                           this.sendFallSpoof(this.spoofFall.get());
                           this.lastSpoofMs = now;
                           this.pendingCleanup = true;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventLink
   public void onAttackPost(EventAttackEntityPost event) {
      if (this.pendingCleanup && event.getPlayer() == mc.field_1724) {
         this.pendingCleanup = false;
         if (mc.field_1724 != null && mc.method_1562() != null) {
            this.sendMove(mc.field_1724.method_23317(), mc.field_1724.method_23318() + 0.6, mc.field_1724.method_23321(), false);
         }
      }
   }

   private void sendFallSpoof(float height) {
      double x = mc.field_1724.method_23317();
      double y = mc.field_1724.method_23318();
      double z = mc.field_1724.method_23321();
      double total = Math.min(100.0, Math.max(10.0, height));
      int packet = 0;
      double climbed = 0.0;

      while (climbed < total - 1.0E-4 && packet < 64) {
         double limit = 10.0 * Math.sqrt(++packet);
         double delta = Math.min(limit, total - climbed);
         climbed += delta;
         this.sendMove(x, y + climbed, z, false);
      }

      double need = climbed - 0.05;
      double descended = 0.0;

      while (descended < need - 1.0E-4 && packet < 128) {
         double limit = 10.0 * Math.sqrt(++packet);
         double delta = Math.min(limit, need - descended);
         descended += delta;
         this.sendMove(x, y + climbed - descended, z, false);
      }
   }

   private void sendMove(double x, double y, double z, boolean onGround) {
      mc.method_1562().method_52787(new class_2829(x, y, z, onGround, false));
   }
}
