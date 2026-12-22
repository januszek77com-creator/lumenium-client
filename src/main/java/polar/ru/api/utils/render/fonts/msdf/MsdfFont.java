package polar.ru.api.utils.render.fonts.msdf;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_4588;
import org.joml.Matrix4f;
import polar.ru.api.QClient;

public final class MsdfFont implements QClient {
   private static final ConcurrentHashMap<class_2960, class_1044> UPLOADED_ATLASES = new ConcurrentHashMap<>();
   private final String name;
   private final class_2960 atlasIdentifier;
   private volatile class_1044 texture;
   private volatile boolean atlasFailed;
   private final float atlasWidth;
   private final float atlasHeight;
   private final float range;
   private final float lineHeight;
   private final float ascender;
   private final float descender;
   private final HashMap<Integer, MsdfGlyph> glyphs;
   private final int[] glyphKeys;
   private final MsdfGlyph[] glyphVals;
   private boolean filtered = false;

   private MsdfFont(
      String name,
      class_2960 atlasIdentifier,
      float atlasWidth,
      float atlasHeight,
      float range,
      float lineHeight,
      float ascender,
      float descender,
      HashMap<Integer, MsdfGlyph> glyphs
   ) {
      this.name = name;
      this.atlasIdentifier = atlasIdentifier;
      this.texture = null;
      this.atlasWidth = atlasWidth;
      this.atlasHeight = atlasHeight;
      this.range = range;
      this.lineHeight = lineHeight;
      this.ascender = ascender;
      this.descender = descender;
      this.glyphs = glyphs;
      int n = glyphs.size();
      if (n == 0) {
         this.glyphKeys = new int[0];
         this.glyphVals = new MsdfGlyph[0];
      } else {
         int[] keys = new int[n];
         MsdfGlyph[] vals = new MsdfGlyph[n];
         int idx = 0;

         for (Entry<Integer, MsdfGlyph> entry : glyphs.entrySet()) {
            keys[idx] = entry.getKey();
            vals[idx] = entry.getValue();
            idx++;
         }

         for (int i = 1; i < n; i++) {
            int key = keys[i];
            MsdfGlyph val = vals[i];

            int j;
            for (j = i - 1; j >= 0 && keys[j] > key; j--) {
               keys[j + 1] = keys[j];
               vals[j + 1] = vals[j];
            }

            keys[j + 1] = key;
            vals[j + 1] = val;
         }

         this.glyphKeys = keys;
         this.glyphVals = vals;
      }
   }

   private MsdfGlyph getGlyph(int codePoint) {
      int[] keys = this.glyphKeys;
      int lo = 0;
      int hi = keys.length - 1;

      while (lo <= hi) {
         int mid = lo + hi >>> 1;
         int key = keys[mid];
         if (key == codePoint) {
            return this.glyphVals[mid];
         }

         if (key < codePoint) {
            lo = mid + 1;
         } else {
            hi = mid - 1;
         }
      }

      return null;
   }

   public void setFiltered() {
      if (!this.filtered && this.texture != null) {
         this.texture.method_4527(true, false);
         this.filtered = true;
      }
   }

   private void ensureTexture() {
      if (this.texture == null && this.atlasIdentifier != null && !this.atlasFailed) {
         class_1044 cached = UPLOADED_ATLASES.get(this.atlasIdentifier);
         if (cached != null) {
            this.texture = cached;
         } else if (mc != null && mc.method_1531() != null) {
            try {
               class_1011 image = readResourceImage(this.atlasIdentifier);
               class_1043 uploaded = new class_1043(image);
               uploaded.method_4624();
               uploaded.method_4527(true, false);
               mc.method_1531().method_4616(this.atlasIdentifier, uploaded);
               UPLOADED_ATLASES.put(this.atlasIdentifier, uploaded);
               this.texture = uploaded;
               this.filtered = true;
               System.out.println("[Fonts] atlas uploaded: " + this.atlasIdentifier);
            } catch (Throwable var4) {
               this.atlasFailed = true;
               System.err.println("[Fonts] Failed to upload atlas " + this.atlasIdentifier + ": " + var4.getClass().getSimpleName() + ": " + var4.getMessage());
            }
         }
      }
   }

   public int getTextureId() {
      this.ensureTexture();
      return this.texture != null ? this.texture.method_4624() : 0;
   }

   public static MsdfFont empty() {
      return new MsdfFont("empty", null, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, new HashMap<>());
   }

   public float getAtlasWidth() {
      return this.atlasWidth;
   }

   public float getAtlasHeight() {
      return this.atlasHeight;
   }

   public float getRange() {
      return this.range;
   }

   public float getLineHeight() {
      return this.lineHeight;
   }

   public float getBaselineHeight() {
      return this.lineHeight + this.descender;
   }

   public String getName() {
      return this.name;
   }

   public void applyGlyphs(
      Matrix4f matrix, class_4588 consumer, float size, String text, float thickness, float x, float y, float z, int red, int green, int blue, int alpha
   ) {
      text = replaceSymbols(text);

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == 167 && i + 1 < text.length()) {
            i++;
         } else {
            MsdfGlyph glyph = this.getGlyph(c);
            if (glyph != null) {
               x += glyph.apply(matrix, consumer, size, x, y, z, red, green, blue, alpha) + thickness;
            }
         }
      }
   }

   public float getWidth(String text, float size) {
      text = replaceSymbols(text);
      float width = 0.0F;

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (c == 167 && i + 1 < text.length()) {
            i++;
         } else {
            MsdfGlyph glyph = this.getGlyph(c);
            if (glyph != null) {
               width += glyph.getWidth(size);
            }
         }
      }

      return width;
   }

   private static String replaceSymbols(String text) {
      if (text == null) {
         return "";
      }

      for (int i = 0; i < text.length(); i++) {
         if (isSymbolChar(text.charAt(i))) {
            return replaceSymbolsSlow(text);
         }
      }

      return text;
   }

   private static boolean isSymbolChar(char c) {
      switch (c) {
         case 'ǫ':
         case 'ɢ':
         case 'ɪ':
         case 'ɴ':
         case 'ʀ':
         case 'ʏ':
         case 'ʙ':
         case 'ʜ':
         case 'ʟ':
         case 'ғ':
         case 'ᴀ':
         case 'ᴄ':
         case 'ᴅ':
         case 'ᴇ':
         case 'ᴊ':
         case 'ᴋ':
         case 'ᴍ':
         case 'ᴏ':
         case 'ᴘ':
         case 'ᴛ':
         case 'ᴜ':
         case 'ᴠ':
         case 'ᴡ':
         case 'ᴢ':
         case 'ꜰ':
         case 'ꜱ':
            return true;
         default:
            return false;
      }
   }

   private static String replaceSymbolsSlow(String text) {
      return text.replace("ᴀ", "A")
         .replace("ʙ", "B")
         .replace("ᴄ", "C")
         .replace("ᴅ", "D")
         .replace("ᴇ", "E")
         .replace("ғ", "F")
         .replace("ɢ", "G")
         .replace("ʜ", "H")
         .replace("ɪ", "I")
         .replace("ᴊ", "J")
         .replace("ᴋ", "K")
         .replace("ʟ", "L")
         .replace("ᴍ", "M")
         .replace("ɴ", "N")
         .replace("ᴏ", "O")
         .replace("ᴘ", "P")
         .replace("ǫ", "Q")
         .replace("ʀ", "R")
         .replace("ꜱ", "S")
         .replace("ᴛ", "T")
         .replace("ᴜ", "U")
         .replace("ᴠ", "V")
         .replace("ᴡ", "W")
         .replace("ʏ", "Y")
         .replace("ᴢ", "Z")
         .replace("ꜰ", "F");
   }

   private static String readResource(class_2960 identifier) {
      String resourceManagerError = null;

      try {
         InputStream inputStream = mc.method_1478().open(identifier);
         String result = readAll(inputStream);
         if (result != null) {
            return result;
         }

         resourceManagerError = "empty stream";
      } catch (Throwable var7) {
         resourceManagerError = var7.getClass().getSimpleName() + ": " + var7.getMessage();
      }

      String classLoaderError = null;

      try {
         String path = "assets/" + identifier.method_12836() + "/" + identifier.method_12832();
         InputStream inputStream = MsdfFont.class.getClassLoader().getResourceAsStream(path);
         if (inputStream != null) {
            String result = readAll(inputStream);
            if (result != null) {
               System.out.println("[Fonts] " + identifier + " loaded via classloader fallback");
               return result;
            }
         }

         classLoaderError = "resource not found";
      } catch (Throwable var6) {
         classLoaderError = var6.getClass().getSimpleName() + ": " + var6.getMessage();
      }

      throw new RuntimeException(
         "Failed to read resource: " + identifier + " (resourceManager: " + resourceManagerError + ", classloader: " + classLoaderError + ")"
      );
   }

   private static class_1011 readResourceImage(class_2960 identifier) throws Exception {
      String resourceManagerError = null;

      try {
         InputStream inputStream = mc.method_1478().open(identifier);
         class_1011 image = class_1011.method_4309(inputStream);
         if (image != null) {
            return image;
         }

         resourceManagerError = "empty image";
      } catch (Throwable var7) {
         resourceManagerError = var7.getClass().getSimpleName() + ": " + var7.getMessage();
      }

      String classLoaderError = null;

      try {
         String path = "assets/" + identifier.method_12836() + "/" + identifier.method_12832();
         InputStream inputStream = MsdfFont.class.getClassLoader().getResourceAsStream(path);
         if (inputStream != null) {
            class_1011 image = class_1011.method_4309(inputStream);
            if (image != null) {
               return image;
            }
         }

         classLoaderError = "resource not found";
      } catch (Throwable var6) {
         classLoaderError = var6.getClass().getSimpleName() + ": " + var6.getMessage();
      }

      throw new RuntimeException(
         "Failed to read image: " + identifier + " (resourceManager: " + resourceManagerError + ", classloader: " + classLoaderError + ")"
      );
   }

   private static String readAll(InputStream inputStream) {
      if (inputStream == null) {
         return null;
      }

      try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
         return reader.lines().collect(Collectors.joining("\n"));
      } catch (Exception var7) {
         return null;
      }
   }

   public static MsdfFont.Builder builder() {
      return new MsdfFont.Builder();
   }

   public static class Builder {
      private String name = "?";
      private class_2960 dataIdentifier;
      private class_2960 atlasIdentifier;

      public MsdfFont.Builder name(String name) {
         this.name = name;
         return this;
      }

      public MsdfFont.Builder data(String dataFileName) {
         this.dataIdentifier = class_2960.method_60655("lumenium", "fonts/msdf/" + dataFileName + "/font.json");
         return this;
      }

      public MsdfFont.Builder atlas(String atlasFileName) {
         this.atlasIdentifier = class_2960.method_60655("lumenium", "fonts/msdf/" + atlasFileName + "/font.png");
         return this;
      }

      public MsdfFont build() {
         String json = MsdfFont.readResource(this.dataIdentifier);
         JsonObject root = JsonParser.parseString(json).getAsJsonObject();
         JsonObject atlasObj = root.getAsJsonObject("atlas");
         float atlasWidth = atlasObj.get("width").getAsFloat();
         float atlasHeight = atlasObj.get("height").getAsFloat();
         float range = atlasObj.get("distanceRange").getAsFloat();
         JsonObject metricsObj = root.getAsJsonObject("metrics");
         float lineHeight = metricsObj.get("lineHeight").getAsFloat();
         float ascender = metricsObj.get("ascender").getAsFloat();
         float descender = metricsObj.get("descender").getAsFloat();
         HashMap glyphs = new HashMap();

         for (JsonElement element : root.getAsJsonArray("glyphs")) {
            JsonObject glyphObj = element.getAsJsonObject();
            int unicode = glyphObj.get("unicode").getAsInt();
            float advance = glyphObj.get("advance").getAsFloat();
            float planeLeft = 0.0F;
            float planeTop = 0.0F;
            float planeRight = 0.0F;
            float planeBottom = 0.0F;
            if (glyphObj.has("planeBounds") && !glyphObj.get("planeBounds").isJsonNull()) {
               JsonObject plane = glyphObj.getAsJsonObject("planeBounds");
               planeLeft = plane.get("left").getAsFloat();
               planeTop = plane.get("top").getAsFloat();
               planeRight = plane.get("right").getAsFloat();
               planeBottom = plane.get("bottom").getAsFloat();
            }

            float atlasLeft = 0.0F;
            float atlasTop = 0.0F;
            float atlasRight = 0.0F;
            float atlasBottom = 0.0F;
            if (glyphObj.has("atlasBounds") && !glyphObj.get("atlasBounds").isJsonNull()) {
               JsonObject atlas = glyphObj.getAsJsonObject("atlasBounds");
               atlasLeft = atlas.get("left").getAsFloat();
               atlasTop = atlas.get("top").getAsFloat();
               atlasRight = atlas.get("right").getAsFloat();
               atlasBottom = atlas.get("bottom").getAsFloat();
            }

            MsdfGlyph glyph = new MsdfGlyph(
               unicode, advance, planeLeft, planeTop, planeRight, planeBottom, atlasLeft, atlasTop, atlasRight, atlasBottom, atlasWidth, atlasHeight
            );
            glyphs.put(unicode, glyph);
         }

         return new MsdfFont(this.name, this.atlasIdentifier, atlasWidth, atlasHeight, range, lineHeight, ascender, descender, glyphs);
      }
   }
}
