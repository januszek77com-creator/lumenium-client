package polar.ru.client.modules.impl.render;

import net.minecraft.class_1109;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class HitSounds extends Module {
   public static HitSounds INSTANCE = new HitSounds();
   private final ModeSetting sound = new ModeSetting(
      "Sound", "1 (soft bell)", "1 (soft bell)", "2 (soft hit)", "3 (bell)", "4 (Neverlose)", "5 (soft)", "6 (bell 2)"
   );
   private final FloatSetting volume = new FloatSetting("Volume", 1.0F, 0.1F, 2.0F, 0.1F);
   private final BooleanSetting onlyPlayers = new BooleanSetting("Only Players", false);
   private long lastPlay;

   public HitSounds() {
      super("Hit Sounds", "Plays a sound when you hit a target", Module.ModuleCategory.RENDER);
      this.addSettings(this.sound, this.volume, this.onlyPlayers);
   }

   @Override
   public void onEnable() {
      this.lastPlay = 0L;
      super.onEnable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null && event.getTarget() != null) {
         if (this.onlyPlayers.isState() && !(event.getTarget() instanceof class_1657)) {
            return;
         }

         long now = System.currentTimeMillis();
         if (now - this.lastPlay >= 50L) {
            this.lastPlay = now;
            class_3414 soundEvent = this.resolveSound();
            if (soundEvent != null) {
               mc.method_1483().method_4873(class_1109.method_4757(soundEvent, 1.0F, this.volume.get()));
            }
         }
      }
   }

   private class_3414 resolveSound() {
      String current = this.sound.getCurrent();
      int number = current.isEmpty() ? 1 : Math.max(1, Math.min(6, current.charAt(0) - '0'));
      return class_3414.method_47908(class_2960.method_60655("lumenium", "hit_" + number));
   }
}
