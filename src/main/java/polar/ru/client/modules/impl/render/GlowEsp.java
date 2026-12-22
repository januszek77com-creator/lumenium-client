package polar.ru.client.modules.impl.render;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.AntiBot;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ListSetting;

public class GlowEsp extends Module {
   public static GlowEsp INSTANCE = new GlowEsp();
   private final ListSetting targets = new ListSetting(
      "Targets", new BooleanSetting("Players", true), new BooleanSetting("Self", false), new BooleanSetting("Entities", false)
   );
   private final BooleanSetting onlyInvisible = new BooleanSetting("Only Invisible", false);

   public GlowEsp() {
      super("Glow Esp", "Theme colored player outline", Module.ModuleCategory.RENDER);
      this.addSettings(this.targets, this.onlyInvisible);
   }

   public boolean shouldGlow(class_1297 entity) {
      if (!this.isEnable() || entity == null || mc.field_1724 == null || mc.field_1687 == null) {
         return false;
      } else if (!entity.method_5805()) {
         return false;
      } else if (entity.method_31481()) {
         return false;
      } else if (this.onlyInvisible.isState() && !entity.method_5767()) {
         return false;
      } else if (entity == mc.field_1724) {
         return this.targets.is("Self");
      } else if (entity instanceof class_1309 living && AntiBot.checkBot(living)) {
         return false;
      } else {
         return entity instanceof class_1657 ? this.targets.is("Players") : this.targets.is("Entities");
      }
   }

   public int getGlowColor() {
      return ColorUtils.setAlphaColor(ColorUtils.getThemeColor(), 255);
   }
}
