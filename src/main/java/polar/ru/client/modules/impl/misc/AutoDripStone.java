package polar.ru.client.modules.impl.misc;

import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_2760;
import net.minecraft.class_2848;
import net.minecraft.class_3965;
import net.minecraft.class_2848.class_2849;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;

public class AutoDripStone extends Module {
   public static AutoDripStone INSTANCE = new AutoDripStone();
   private boolean lastUsePressed = false;

   private AutoDripStone() {
      super("AutoDripStone", "Places dripstone under closed trapdoors automatically", Module.ModuleCategory.MISC);
   }

   @Override
   public void onDisable() {
      this.lastUsePressed = false;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null && mc.method_1562() != null) {
         boolean usePressed = mc.field_1690.field_1904.method_1434();
         boolean edge = usePressed && !this.lastUsePressed;
         this.lastUsePressed = usePressed;
         if (edge && mc.field_1755 == null && mc.field_1724.method_6047().method_31574(class_1802.field_28042) && mc.field_1765 instanceof class_3965 hitResult
            )
          {
            class_2338 blockPos = hitResult.method_17777();
            class_2680 blockState = mc.field_1687.method_8320(blockPos);
            if (blockState.method_26204() instanceof class_2533 && !(Boolean)blockState.method_11654(class_2533.field_11631)) {
               class_2338 down = blockPos.method_10074();
               if (mc.field_1687.method_8320(down).method_26215()) {
                  boolean pressedSneak = false;
                  if (!mc.field_1724.method_5715()) {
                     mc.method_1562().method_52787(new class_2848(mc.field_1724, class_2849.field_12979));
                     mc.field_1724.method_5660(true);
                     pressedSneak = true;
                  }

                  try {
                     double hitY = blockState.method_11654(class_2533.field_11625) == class_2760.field_12619
                        ? blockPos.method_10264() + 1.0 - 0.001
                        : blockPos.method_10264() + 0.001;
                     class_243 downHitPos = new class_243(blockPos.method_10263() + 0.5, hitY, blockPos.method_10260() + 0.5);
                     class_3965 downHit = new class_3965(downHitPos, class_2350.field_11033, blockPos, false);
                     class_1269 placeResult = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, downHit);
                     if (placeResult.method_23665()) {
                        mc.field_1724.method_6104(class_1268.field_5808);
                     }
                  } finally {
                     if (pressedSneak) {
                        mc.method_1562().method_52787(new class_2848(mc.field_1724, class_2849.field_12984));
                        mc.field_1724.method_5660(false);
                     }
                  }
               }
            }
         }
      }
   }
}
