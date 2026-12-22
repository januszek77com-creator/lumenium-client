package polar.ru.client.modules.impl.render;

import net.minecraft.class_1109;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class HitSound extends Module {
   public static HitSound INSTANCE = new HitSound();
   private final ModeSetting sound = new ModeSetting(
      "Sound", "1 (soft bell)", "1 (soft bell)", "2 (soft hit)", "3 (bell)", "4 (Neverlose)", "5 (soft)", "6 (bell 2)"
   );
   private final FloatSetting volume = new FloatSetting("Volume", 1.0F, 0.1F, 2.0F, 0.05F);
   private final FloatSetting pitch = new FloatSetting("Pitch", 1.0F, 0.5F, 2.0F, 0.05F);
   private long lastPlay;

   public HitSound() {
      super("Hit Sound", "Plays a sound when you hit someone", Module.ModuleCategory.RENDER);
      this.addSettings(this.sound, this.volume, this.pitch);
   }

   @Override
   public void onEnable() {
      this.lastPlay = 0L;
      super.onEnable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null && event.getTarget() != null) {
         long now = System.currentTimeMillis();
         if (now - this.lastPlay >= 50L) {
            this.lastPlay = now;
            class_3414 soundEvent = this.resolveSound();
            if (soundEvent != null) {
               mc.method_1483().method_4873(class_1109.method_4757(soundEvent, this.pitch.get(), this.volume.get()));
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
