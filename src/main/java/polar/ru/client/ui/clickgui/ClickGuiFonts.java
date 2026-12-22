package polar.ru.client.ui.clickgui;

import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;

public final class ClickGuiFonts {
   public static final String FAMILY = "sf_regular";

   private ClickGuiFonts() {
   }

   public static Font regular(int size) {
      return Fonts.getFont("sf_regular", size);
   }
}
