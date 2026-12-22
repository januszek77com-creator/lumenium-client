package polar.ru.api.events.implement;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import polar.ru.api.events.Event;

public class EventThorns extends Event {
   private final class_1309 user;
   private final class_1297 attacker;
   private final int level;
   private float damage;

   public EventThorns(class_1309 user, class_1297 attacker, int level, float damage) {
      this.user = user;
      this.attacker = attacker;
      this.level = level;
      this.damage = damage;
   }

   public class_1309 getUser() {
      return this.user;
   }

   public class_1297 getAttacker() {
      return this.attacker;
   }

   public int getLevel() {
      return this.level;
   }

   public float getDamage() {
      return this.damage;
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }
}
