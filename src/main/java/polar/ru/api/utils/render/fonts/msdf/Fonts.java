package polar.ru.api.utils.render.fonts.msdf;

import java.util.HashMap;
import java.util.HashSet;
import net.minecraft.class_4587;

public class Fonts {
   private static final HashMap<String, MsdfFont> loadedFonts = new HashMap<>();
   private static final HashMap<String, Font[]> fontCache = new HashMap<>();
   private static final HashSet<String> failedFonts = new HashSet<>();
   private static boolean initialized = false;
   private static Font emptyFont;
   private static final HashMap<String, String[]> fontFallbacks = new HashMap<>();
   private static final String[] DEFAULT_FALLBACKS = new String[]{"semibold", "sf_regular", "suisse"};

   public static void init() {
      if (!initialized) {
         initialized = true;
         loadFont("sf_regular");
         loadFont("wave");
         loadFont("icon");
         loadFont("icon1");
         loadFont("iconnew");
         loadFont("suisse");
         loadFont("divine_icons");
         loadFont("divine");
         loadFont("waypoint_icons");
         loadFont("myfont");
         loadFont("sfregular");
         loadFont("sf_semibold");
         loadFont("sf_regular");
         loadFont("sf_medium");
         loadFont("sf_bold");
         loadFont("mototanya");
         loadFont("lox");
         loadFont("moe1");
         loadFont("moe2");
         loadFont("moe3");
         loadFont("energy");
      }
   }

   private static void loadFont(String name) {
      if (!failedFonts.contains(name)) {
         try {
            MsdfFont msdfFont = MsdfFont.builder().atlas(name).data(name).build();
            loadedFonts.put(name, msdfFont);
            Font[] fonts = new Font[100];

            for (int i = 8; i < 100; i++) {
               fonts[i] = new Font(msdfFont, i);
            }

            fontCache.put(name, fonts);
         } catch (Throwable var4) {
            failedFonts.add(name);
            System.err.println("[Fonts] Failed to load " + name + ": " + var4.getClass().getSimpleName() + ": " + var4.getMessage());
         }
      }
   }

   public static Font getFont(String name, int size) {
      if (!initialized) {
         init();
      }

      String cleanName = name.indexOf(".ttf") < 0 ? name : name.replace(".ttf", "");
      if (size < 8) {
         size = 8;
      }

      if (size >= 100) {
         size = 99;
      }

      Font font = loadAndGetFont(cleanName, size);
      if (font != null) {
         return font;
      }

      String[] chain = fontFallbacks.get(cleanName);
      if (chain == null) {
         chain = DEFAULT_FALLBACKS;
      }

      for (String fallbackName : chain) {
         if (!fallbackName.equals(cleanName)) {
            font = loadAndGetFont(fallbackName, size);
            if (font != null) {
               return font;
            }
         }
      }

      return emptyFont();
   }

   private static Font emptyFont() {
      if (emptyFont == null) {
         emptyFont = new Font(MsdfFont.empty(), 8.0F);
      }

      return emptyFont;
   }

   private static Font loadAndGetFont(String name, int size) {
      if (!loadedFonts.containsKey(name)) {
         loadFont(name);
      }

      Font[] fonts = fontCache.get(name);
      return fonts != null && fonts[size] != null ? fonts[size] : null;
   }

   public static void drawStringWithFade(Font font, String text, float x, float y, float maxWidth, int color) {
      if (font != null) {
         class_4587 stack = new class_4587();
         font.drawStringWithFade(stack, text, x, y, maxWidth, color);
      }
   }

   static {
      fontFallbacks.put("sf_bold", new String[]{"semibold", "sf_regular", "suisse"});
      fontFallbacks.put("sf_semibold", new String[]{"semibold", "sf_regular", "suisse"});
      fontFallbacks.put("sf_medium", new String[]{"sf_regular", "suisse", "semibold"});
      fontFallbacks.put("sfregular", new String[]{"sf_regular", "suisse"});
      fontFallbacks.put("myfont", new String[]{"sf_regular", "suisse"});
      fontFallbacks.put("divine", new String[]{"icon", "iconnew", "sf_regular"});
      fontFallbacks.put("divine_icons", new String[]{"icon", "iconnew", "sf_regular"});
      fontFallbacks.put("waypoint_icons", new String[]{"icon", "iconnew", "sf_regular"});
      fontFallbacks.put("mototanya", new String[]{"semibold", "sf_regular"});
      fontFallbacks.put("lox", new String[]{"sf_regular", "semibold"});
   }
}
