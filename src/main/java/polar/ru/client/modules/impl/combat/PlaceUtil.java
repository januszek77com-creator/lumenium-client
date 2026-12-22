package polar.ru.client.modules.impl.combat;

import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2868;
import net.minecraft.class_3965;
import polar.ru.api.QClient;

public final class PlaceUtil implements QClient {
   private PlaceUtil() {
   }

   public static int findHotbar(class_1792 item) {
      for (int i = 0; i < 9; i++) {
         if (mc.field_1724.method_31548().method_5438(i).method_7909() == item) {
            return i;
         }
      }

      return -1;
   }

   public static void select(int slot) {
      mc.field_1724.method_31548().field_7545 = slot;
      mc.method_1562().method_52787(new class_2868(slot));
   }

   // Stawia blok w pos, klikajac w sciane sasiedniego bloku
   public static boolean place(class_2338 pos) {
      for (class_2350 dir : class_2350.values()) {
         class_2338 neighbour = pos.method_10093(dir);
         if (!mc.field_1687.method_8320(neighbour).method_45474()) {
            class_2350 face = dir.method_10153();
            class_243 hit = class_243.method_24953(neighbour)
               .method_1031(face.method_10148() * 0.5, face.method_10164() * 0.5, face.method_10165() * 0.5);
            mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, new class_3965(hit, face, neighbour, false));
            mc.field_1724.method_6104(class_1268.field_5808);
            return true;
         }
      }

      return false;
   }
}
