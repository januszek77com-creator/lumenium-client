package polar.ru.client.modules.impl.extra;

import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_746;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public abstract class AutoConsume extends Module {
   protected final FloatSetting hp;
   private int state = 0;
   private int prevSlot = -1;
   private int ticks = 0;
   private int cooldown = 0;

   protected AutoConsume(String var1, String var2, Module.ModuleCategory var3, float var4) {
      super(var1, var2, var3);
      this.hp = new FloatSetting("HP", var4, 1.0F, 20.0F, 1.0F);
      this.addSettings(this.hp);
   }

   protected abstract boolean accept(String var1, class_1799 var2);

   protected boolean canEat() {
      return true;
   }

   @Override
   public void onDisable() {
      if (this.state == 1 && X.ready()) {
         this.finish();
      }

      this.state = 0;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate var1) {
      if (!X.ready()) {
         this.state = 0;
      } else {
         class_746 var2 = mc.field_1724;
         if (mc.field_1755 != null) {
            if (this.state == 1) {
               this.finish();
            }
         } else {
            if (this.cooldown > 0) {
               this.cooldown--;
            }

            if (this.state == 0) {
               if (this.cooldown > 0 || var2.method_6032() > this.hp.get() || !this.canEat()) {
                  return;
               }

               class_1661 var3 = var2.method_31548();
               class_1799 var4 = var3.method_5438(var3.field_7545);
               if (this.accept(X.key(var4), var4)) {
                  this.prevSlot = -1;
               } else {
                  int var5 = X.findHotbar(var1x -> this.accept(var1x, null));
                  if (var5 < 0) {
                     return;
                  }

                  this.prevSlot = X.selected();
                  X.select(var5);
               }

               this.state = 1;
               this.ticks = 0;
               X.use(true);
            } else {
               this.ticks++;
               class_1661 var6 = var2.method_31548();
               class_1799 var7 = var6.method_5438(var6.field_7545);
               if (!this.accept(X.key(var7), var7) || this.ticks > 4 && !var2.method_6115() || this.ticks > 80) {
                  this.finish();
                  return;
               }

               X.use(true);
            }
         }
      }
   }

   private void finish() {
      X.use(false);
      if (this.prevSlot >= 0) {
         X.select(this.prevSlot);
      }

      this.prevSlot = -1;
      this.state = 0;
      this.cooldown = 3;
      this.ticks = 0;
   }
}
