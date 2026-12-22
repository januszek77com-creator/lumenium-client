package polar.ru.api.utils.render.fonts;

import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.ttf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;

public final class FontBridge {
   private FontBridge() {
   }

   public static MCFontRenderer ttf(String name, float size) {
      return Fonts.getFont(name, size);
   }

   public static Font msdf(String name, int size) {
      return polar.ru.api.utils.render.fonts.msdf.Fonts.getFont(name, size);
   }
}
