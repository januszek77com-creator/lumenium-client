package polar.ru.client.modules.impl.render;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_1109;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class KillSounds extends Module {
   public static KillSounds INSTANCE = new KillSounds();
   private static final long TRACK_TIMEOUT_MS = 10000L;
   private final ModeSetting sound = new ModeSetting(
      "Sound", "1 (Penetration)", "1 (Penetration)", "2 (iphone)", "3 (rampage)", "4 (Headshot)", "5 (Tank destroyed)", "6 (To the head)", "7 (TF2 Crit)"
   );
   private final FloatSetting volume = new FloatSetting("Volume", 1.0F, 0.1F, 2.0F, 0.05F);
   private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", false);
   private final Map<class_1297, Long> tracked = new IdentityHashMap<>();

   public KillSounds() {
      super("Kill Sounds", "Plays a sound when you kill someone", Module.ModuleCategory.RENDER);
      this.addSettings(this.sound, this.volume, this.onlyPlayers);
   }

   @Override
   public void onEnable() {
      this.tracked.clear();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.tracked.clear();
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1297 target = event.getTarget();
         if (target instanceof class_1309 && target != mc.field_1724 && (!this.onlyPlayers.isState() || target instanceof class_1657)) {
            this.tracked.put(target, System.currentTimeMillis());
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && !this.tracked.isEmpty()) {
         long now = System.currentTimeMillis();
         Iterator<Entry<class_1297, Long>> it = this.tracked.entrySet().iterator();

         while (it.hasNext()) {
            Entry<class_1297, Long> entry = it.next();
            class_1297 entity = entry.getKey();
            boolean dead = entity instanceof class_1309 living && (living.method_29504() || living.method_6032() <= 0.0F);
            if (dead) {
               this.playKillSound();
               it.remove();
            } else if (entity.method_31481() || now - entry.getValue() > 10000L) {
               it.remove();
            }
         }
      }
   }

   private void playKillSound() {
      String current = this.sound.getCurrent();
      int number = current.isEmpty() ? 1 : Math.max(1, Math.min(7, current.charAt(0) - '0'));
      class_3414 event = class_3414.method_47908(class_2960.method_60655("lumenium", "kill_" + number));
      mc.method_1483().method_4873(class_1109.method_4757(event, 1.0F, this.volume.get()));
   }
}
