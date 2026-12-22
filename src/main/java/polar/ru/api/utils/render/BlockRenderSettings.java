package polar.ru.api.utils.render;

import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_4587;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class BlockRenderSettings {
   public static final float MIN_FADE_MS = 50.0F;
   public static final float MAX_FADE_MS = 1000.0F;
   public final BooleanSetting enabled;
   public final ModeSetting mode;
   public final FloatSetting outlineFade;

   public BlockRenderSettings(String enabledName, boolean enabledByDefault) {
      this.enabled = new BooleanSetting(enabledName, enabledByDefault);
      this.mode = new ModeSetting("Render Mode", "Normal", "Normal", "Glow", "Line", "Taffne", "Nwm").visible(this.enabled::isState);
      this.outlineFade = new FloatSetting("Outline Fade", 1000.0F, 50.0F, 1000.0F, 10.0F).visible(this.enabled::isState);
   }

   public BlockRenderSettings() {
      this("Blocks Render", true);
   }

   public Setting[] all() {
      return new Setting[]{this.enabled, this.mode, this.outlineFade};
   }

   public boolean isEnabled() {
      return this.enabled.isState();
   }

   public long durationMs() {
      return (long)this.outlineFade.get();
   }

   public void add(List<BlockHighlightRender.Highlight> list, class_2338 pos, int max) {
      BlockHighlightRender.add(list, pos, max);
   }

   public void prune(List<BlockHighlightRender.Highlight> list, long now) {
      BlockHighlightRender.prune(list, now, this.durationMs());
   }

   public void render(class_4587 matrices, List<BlockHighlightRender.Highlight> list) {
      if (this.isEnabled() && !list.isEmpty()) {
         long now = System.currentTimeMillis();
         this.prune(list, now);
         if (!list.isEmpty()) {
            BlockHighlightRender.draw(matrices, list, BlockHighlightRender.themeColor(), now, this.mode.getCurrent(), this.durationMs());
         }
      }
   }
}
