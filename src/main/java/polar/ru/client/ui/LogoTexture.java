package polar.ru.client.ui;

import java.io.InputStream;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class LogoTexture {
   public static final class_2960 TEXTURE_ID = class_2960.method_60655("lumenium", "textures/ui/logo_l.png");
   public static final float WIDTH = 234.0F;
   public static final float HEIGHT = 276.0F;
   private static final int STATE_PENDING = 0;
   private static final int STATE_READY = 1;
   private static final int STATE_FAILED = 2;
   private static volatile int loadState = 0;

   private LogoTexture() {
   }

   public static boolean ensureLoaded() {
      int state = loadState;
      if (state == 1) {
         return true;
      }

      if (state == 2) {
         return false;
      }

      class_310 mc = class_310.method_1551();
      if (mc != null && mc.method_1478() != null && mc.method_1531() != null) {
         try {
            Optional<class_3298> resource = mc.method_1478().method_14486(TEXTURE_ID);
            if (resource.isEmpty()) {
               loadState = 2;
               return false;
            }

            try (InputStream input = resource.get().method_14482()) {
               class_1011 image = class_1011.method_4309(input);
               if (image == null) {
                  loadState = 2;
                  return false;
               }

               try {
                  mc.method_1531().method_4616(TEXTURE_ID, new class_1043(image));
                  loadState = 1;
                  return true;
               } catch (Throwable var6) {
                  image.close();
                  loadState = 2;
                  return false;
               }
            }
         } catch (Throwable var7) {
            loadState = 2;
            return false;
         }
      } else {
         return false;
      }
   }
}
