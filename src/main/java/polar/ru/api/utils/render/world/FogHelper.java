package polar.ru.api.utils.render.world;

import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_4184;
import net.minecraft.class_5636;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.impl.render.WorldTweaks;

public final class FogHelper {
   private FogHelper() {
   }

   private static WorldTweaks worldTweaks() {
      return ModuleClass.INSTANCE != null ? ModuleClass.worldTweaks : null;
   }

   public static boolean isActive() {
      WorldTweaks wt = worldTweaks();
      return wt != null && wt.isFogEnabled();
   }

   public static int getColor() {
      WorldTweaks wt = worldTweaks();
      return wt != null ? wt.getFogColor() : -1;
   }

   public static float getEnd(float viewDistance) {
      WorldTweaks wt = worldTweaks();
      float distance = wt != null ? wt.getFogDistance() : viewDistance;
      return Math.max(12.0F, Math.min(viewDistance, distance));
   }

   public static float getStart(float end) {
      return Math.max(0.0F, end * 0.35F);
   }

   public static float getSkyStrength() {
      WorldTweaks wt = worldTweaks();
      float distance = wt != null ? wt.getFogDistance() : 100.0F;
      float min = 20.0F;
      float max = 200.0F;
      float t = Math.max(0.0F, Math.min(1.0F, (distance - min) / (max - min)));
      return 1.0F - 0.35F * t;
   }

   public static boolean canApply(class_4184 camera) {
      return camera != null && camera.method_19334() == class_5636.field_27888
         ? !(camera.method_19331() instanceof class_1309 living && (living.method_6059(class_1294.field_5919) || living.method_6059(class_1294.field_38092)))
         : false;
   }
}
