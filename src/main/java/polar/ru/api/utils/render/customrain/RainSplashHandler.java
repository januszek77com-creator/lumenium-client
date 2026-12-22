package polar.ru.api.utils.render.customrain;

import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_3610;
import net.minecraft.class_5819;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2902.class_2903;
import polar.ru.client.modules.impl.render.CustomRain;

public final class RainSplashHandler {
   public static final class_3414 SPLASH = class_3414.method_47908(class_2960.method_60655("customrain", "splash"));

   private RainSplashHandler() {
   }

   public static void tick(class_310 mc, CustomRain m) {
      class_638 w = mc != null ? mc.field_1687 : null;
      class_746 p = mc != null ? mc.field_1724 : null;
      if (w != null && p != null) {
         float rain = w.method_8430(1.0F);
         if (!(rain <= 0.01F)) {
            class_5819 r = w.method_8409();
            int count = Math.round(m.getSplashesPerTick() * rain);
            int rad = m.getRadius();
            int sounds = 0;
            class_2339 col = new class_2339();

            for (int i = 0; i < count; i++) {
               int x = p.method_31477() + r.method_43048(rad * 2 + 1) - rad;
               int z = p.method_31479() + r.method_43048(rad * 2 + 1) - rad;
               col.method_10103(x, 0, z);
               if (w.method_8477(col)) {
                  int topY = SurfaceFinder.top(w, class_2903.field_13197, x, z);
                  int underY = topY - 1;
                  if (underY > w.method_31607()) {
                     class_2338 under = new class_2338(x, underY, z);
                     class_2680 state = w.method_8320(under);
                     if (!state.method_26215()) {
                        class_3610 fluid = state.method_26227();
                        double y;
                        if (!fluid.method_15769()) {
                           y = underY + fluid.method_15763(w, under);
                        } else {
                           class_265 shape = state.method_26220(w, under);
                           y = shape.method_1110() ? underY : underY + shape.method_1105(class_2351.field_11052);
                        }

                        double px = x + r.method_43058();
                        double pz = z + r.method_43058();
                        y += 0.02;
                        w.method_8406(class_2398.field_11242, px, y, pz, 0.0, 0.0, 0.0);
                        if (r.method_43057() < m.getSplashParticleChance()) {
                           w.method_8406(
                              class_2398.field_11202,
                              px,
                              y,
                              pz,
                              (r.method_43058() - 0.5) * 0.04,
                              0.05 + r.method_43058() * 0.04,
                              (r.method_43058() - 0.5) * 0.04
                           );
                        }

                        if (sounds < m.getMaxSoundsPerTick() && r.method_43057() < m.getSoundChance()) {
                           sounds++;
                           float vol = 0.18F + r.method_43057() * 0.22F;
                           float pitch = 0.9F + r.method_43057() * 0.5F;
                           w.method_43128((class_1657)null, px, y, pz, SPLASH, class_3419.field_15252, vol, pitch);
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
