package polar.ru.api.storages.implement;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import ru.virtuoz.convert.Convert;

public class ThemeStorage {
   private ObjectArrayList<ThemeStorage.Themes> themeList = new ObjectArrayList();
   private ThemeStorage.Themes themes;

   public ThemeStorage() {
      this.onInitialize();
   }

   @Convert(Convert.ConvertType.ULTRA)
   private void onInitialize() {
      this.themeList
         .addAll(
            Arrays.asList(
               ThemeStorage.Themes.Custom,
               ThemeStorage.Themes.Purple,
               ThemeStorage.Themes.Red,
               ThemeStorage.Themes.Blue,
               ThemeStorage.Themes.Green,
               ThemeStorage.Themes.Pink,
               ThemeStorage.Themes.Orange,
               ThemeStorage.Themes.Blues,
               ThemeStorage.Themes.Yellows,
               ThemeStorage.Themes.White,
               ThemeStorage.Themes.Black
            )
         );
      this.themes = (ThemeStorage.Themes)this.themeList.get(1);
   }

   public ObjectArrayList<ThemeStorage.Themes> getThemeList() {
      return this.themeList;
   }

   public ThemeStorage.Themes getThemes() {
      return this.themes;
   }

   public void setThemeList(ObjectArrayList<ThemeStorage.Themes> themeList) {
      this.themeList = themeList;
   }

   public void setThemes(ThemeStorage.Themes themes) {
      this.themes = themes;
   }

   public enum Themes {
      Custom(new Theme("Rainbow", ColorUtils.rgba(255, 255, 255, 0))),
      Purple(new Theme("Lavender", ColorUtils.rgba(190, 143, 255, 255), ColorUtils.darken(ColorUtils.rgba(190, 143, 255, 255), 0.35F))),
      Red(new Theme("Blood", ColorUtils.rgba(230, 50, 57, 255), ColorUtils.darken(ColorUtils.rgba(230, 50, 57, 255), 0.35F))),
      Blue(new Theme("Ocean", ColorUtils.rgba(95, 113, 191, 255), ColorUtils.darken(ColorUtils.rgba(95, 113, 191, 255), 0.35F))),
      Green(new Theme("Emerald", ColorUtils.rgba(60, 220, 140, 255), ColorUtils.darken(ColorUtils.rgba(60, 220, 140, 255), 0.35F))),
      Pink(new Theme("Rose", ColorUtils.rgba(255, 120, 190, 255), ColorUtils.darken(ColorUtils.rgba(255, 120, 190, 255), 0.35F))),
      Orange(new Theme("Gold", ColorUtils.rgba(255, 125, 0, 255), ColorUtils.darken(ColorUtils.rgba(255, 125, 0, 255), 0.35F))),
      Blues(new Theme("Diamond", ColorUtils.rgba(125, 217, 250, 255), ColorUtils.darken(ColorUtils.rgba(125, 217, 250, 255), 0.35F))),
      Yellows(new Theme("Sun", ColorUtils.rgba(252, 231, 88, 255), ColorUtils.darken(ColorUtils.rgba(252, 231, 88, 255), 0.35F))),
      White(new Theme("White", ColorUtils.rgba(245, 245, 245, 255), ColorUtils.darken(ColorUtils.rgba(245, 245, 245, 255), 0.35F))),
      Black(new Theme("Black", ColorUtils.rgba(18, 18, 20, 255), ColorUtils.darken(ColorUtils.rgba(18, 18, 20, 255), 0.35F)));

      final Theme theme;

      Themes(final Theme theme) {
         this.theme = theme;
      }

      public Theme getTheme() {
         return this.theme;
      }
   }
}
