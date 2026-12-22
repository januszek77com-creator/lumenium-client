package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_243;
import net.minecraft.class_3966;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class TriggerBot extends Module {
   public static TriggerBot INSTANCE = new TriggerBot();
   private final FloatSetting range = new FloatSetting("Range", 3.0F, 3.0F, 6.0F, 0.1F);
   private final FloatSetting cps = new FloatSetting("CPS", 8.0F, 1.0F, 20.0F, 0.5F);
   private final BooleanSetting syncCooldown = new BooleanSetting("Sync Cooldown", true);
   private final BooleanSetting onlyVisible = new BooleanSetting("Only Visible", true);
   private final BooleanSetting playersOnly = new BooleanSetting("Players Only", false);
   private long lastAttackTime = 0L;
   private boolean errorReported = false;

   public TriggerBot() {
      super("TriggerBot", "Attacks when the crosshair is on a target, Grim-safe", Module.ModuleCategory.COMBAT);
      this.addSettings(this.range, this.cps, this.syncCooldown, this.onlyVisible, this.playersOnly);
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.handleAttack();
      }
   }

   private void handleAttack() {
      long now = System.currentTimeMillis();
      long interval = (long)(1000.0F / Math.max(1.0F, this.cps.get()));
      if (now - this.lastAttackTime >= interval
         && (!this.syncCooldown.isState() || !(mc.field_1724.method_7261(0.0F) < 0.98F))
         && !mc.field_1724.method_6115()
         && !mc.field_1724.method_6039()) {
         class_1309 target = this.findCrosshairTarget();
         if (target != null) {
            try {
               mc.field_1761.method_2918(mc.field_1724, target);
               mc.field_1724.method_6104(class_1268.field_5808);
               this.lastAttackTime = now;
            } catch (Throwable var7) {
               if (!this.errorReported) {
                  this.errorReported = true;
                  System.err.println("[TriggerBot] attack failed once: " + var7);
               }
            }
         }
      }
   }

   private class_1309 findCrosshairTarget() {
      class_3966 hit = this.getAttackRaycastResult();
      if (!(hit != null && hit.method_17782() instanceof class_1309 living)) {
         return null;
      } else if (living == mc.field_1724
         || !living.method_5805()
         || living.method_6032() <= 0.0F
         || living instanceof class_1531
         || AntiBot.checkBot(living)
         || GhostRenderUtils.isGhostEntity(living)
         || polar.INSTANCE == null
         || polar.INSTANCE.friendStorage == null) {
         return null;
      } else if (living instanceof class_1657 player && polar.INSTANCE.friendStorage.isFriend(player.method_5477().getString())) {
         return null;
      } else if (this.playersOnly.isState() && !(living instanceof class_1657)) {
         return null;
      } else {
         return this.onlyVisible.isState() && !mc.field_1724.method_6057(living) ? null : living;
      }
   }

   private class_3966 getAttackRaycastResult() {
      float reach = this.range.get();
      class_243 eyePos = mc.field_1724.method_5836(1.0F);
      class_243 lookVec = mc.field_1724.method_5828(1.0F);
      class_243 reachVec = eyePos.method_1019(lookVec.method_1021(reach));
      return class_1675.method_18075(
         mc.field_1724, eyePos, reachVec, mc.field_1724.method_5829().method_1014(reach), ex -> ex != mc.field_1724 && ex.method_5805(), reach * 3.0F
      );
   }
}
