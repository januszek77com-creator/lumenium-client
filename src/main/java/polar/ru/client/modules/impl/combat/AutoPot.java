package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_243;
import net.minecraft.class_2868;
import net.minecraft.class_9334;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoPot extends Module {
   public static final AutoPot INSTANCE = new AutoPot();
   private final FloatSetting health = new FloatSetting("Health", 12.0F, 1.0F, 20.0F, 0.5F);
   private final FloatSetting cooldown = new FloatSetting("Cooldown", 1000.0F, 100.0F, 5000.0F, 50.0F);
   private final BooleanSetting silentSwitch = new BooleanSetting("Silent Switch", true);
   private final BooleanSetting silentRotation = new BooleanSetting("Silent Rotation", true);
   private long lastThrow = 0L;

   private AutoPot() {
      super("AutoPot", "Throws a splash potion of instant healing at low HP with a silent switch and rotation", Module.ModuleCategory.COMBAT);
      this.addSettings(this.health, this.cooldown, this.silentSwitch, this.silentRotation);
   }

   @Override
   public void onEnable() {
      this.lastThrow = 0L;
      super.onEnable();
   }

   private static boolean isHealingSplash(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7909() == class_1802.field_8436) {
         class_1844 contents = (class_1844)stack.method_57824(class_9334.field_49651);
         if (contents == null) {
            return false;
         }

         for (class_1293 effect : contents.method_57397()) {
            if (effect.method_5579() == class_1294.field_5915) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private int findHealingSplashSlot() {
      for (int i = 0; i < 9; i++) {
         if (isHealingSplash(mc.field_1724.method_31548().method_5438(i))) {
            return i;
         }
      }

      return -1;
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null
         && mc.field_1687 != null
         && mc.field_1761 != null
         && !mc.field_1724.method_29504()
         && !mc.field_1724.method_7325()
         && !mc.field_1724.method_6115()
         && !(mc.field_1724.method_6032() > this.health.get())) {
         long now = System.currentTimeMillis();
         if (now - this.lastThrow >= (long)this.cooldown.get()) {
            int potSlot = this.findHealingSplashSlot();
            if (potSlot != -1) {
               class_243 aim = mc.field_1724.method_19538();
               Rotation angle = RotationUtils.fromVec3d(aim.method_1020(mc.field_1724.method_33571()));
               if (this.silentRotation.isState()) {
                  RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 2, false);
               } else {
                  mc.field_1724.method_36456(angle.getYaw());
                  mc.field_1724.method_36457(angle.getPitch());
               }

               int oldSlot = mc.field_1724.method_31548().field_7545;
               if (this.silentSwitch.isState()) {
                  mc.field_1724.field_3944.method_52787(new class_2868(potSlot));
                  mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                  mc.field_1724.field_3944.method_52787(new class_2868(oldSlot));
               } else {
                  mc.field_1724.method_31548().field_7545 = potSlot;
                  mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
                  mc.field_1724.method_31548().field_7545 = oldSlot;
               }

               mc.field_1724.method_6104(class_1268.field_5808);
               this.lastThrow = now;
            }
         }
      }
   }
}
