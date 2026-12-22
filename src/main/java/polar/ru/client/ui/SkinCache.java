package polar.ru.client.ui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;

/** Skins for the account cards: bundled placeholder first, real Mojang skin once downloaded. */
final class SkinCache {
   record Skin(class_2960 texture, boolean slim, boolean legacy) {
   }

   private static final String[] BUNDLED = {"dinnerbone", "grumm", "technoblade", "captainsparklez", "ph1lza", "vurb", "purpled", "punz"};
   private static final Map<String, Skin> CACHE = new ConcurrentHashMap<>();
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

   static Skin get(String name) {
      String key = name.toLowerCase(Locale.ROOT);
      Skin cached = CACHE.get(key);
      if (cached != null) {
         return cached;
      }

      int i = Math.floorMod(key.hashCode(), BUNDLED.length);
      Skin fallback = new Skin(class_2960.method_60655("lumenium", "textures/skins/" + BUNDLED[i] + ".png"), i >= 5, false);
      CACHE.put(key, fallback);
      if (name.matches("[A-Za-z0-9_]{1,16}")) {
         download(key, name);
      }

      return fallback;
   }

   private static CompletableFuture<HttpResponse<byte[]>> fetch(String url) {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).GET().build();
      return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray());
   }

   private static JsonObject json(HttpResponse<byte[]> response) {
      if (response.statusCode() != 200) {
         throw new IllegalStateException("HTTP " + response.statusCode());
      }

      return JsonParser.parseString(new String(response.body(), StandardCharsets.UTF_8)).getAsJsonObject();
   }

   private static void download(String key, String name) {
      fetch("https://api.mojang.com/users/profiles/minecraft/" + name)
         .thenCompose(r -> fetch("https://sessionserver.mojang.com/session/minecraft/profile/" + json(r).get("id").getAsString()))
         .thenCompose(r -> {
            String value = json(r).getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
            JsonObject skin = JsonParser.parseString(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8))
               .getAsJsonObject()
               .getAsJsonObject("textures")
               .getAsJsonObject("SKIN");
            boolean slim = skin.has("metadata") && "slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString());
            String url = skin.get("url").getAsString().replaceFirst("^http:", "https:");
            return fetch(url).thenAccept(png -> class_310.method_1551().execute(() -> register(key, png.body(), slim)));
         })
         .exceptionally(error -> null);
   }

   private static void register(String key, byte[] png, boolean slim) {
      try {
         class_1011 image = class_1011.method_4309(new ByteArrayInputStream(png));
         boolean legacy = image.method_4323() == 32;
         class_2960 id = class_2960.method_60655("lumenium", "skins/" + key);
         class_310.method_1551().method_1531().method_4616(id, new class_1043(image));
         CACHE.put(key, new Skin(id, slim, legacy));
      } catch (Exception ignored) {
      }
   }
}
