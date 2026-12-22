package polar.ru.api.utils.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public final class AiAssistantService {
   public static final String[] MODELS = new String[]{"openai", "mistral", "llama"};
   public static final String DEFAULT_API_URL = "https://text.pollinations.ai/openai";
   private static final int MAX_HISTORY = 40;
   private static final String SYSTEM_PROMPT = "Jestes asystentem AI klienta Minecraft Lumenium (1.21.4 Fabric). Znasz DOKLADNA liste modulow i ustawien klienta - jest ona dolaczona nizej. ZASADY: 1) Kiedy mowisz o modulach albo ustawieniach, uzywaj WYLACZNIE nazw z dolaczonej listy, litera w litera. NIGDY nie wymyslaj modulow ani opcji, ktorych nie ma na liscie. 2) Gdy uzytkownik prosi o config albo ustawienie builda (np. 'zrob mi config pod anarchia.gg'), najpierw napisz krotkie wyjasnienie (jak dziala, na co uwazac przy antycheacie), a na koncu DODAJ blok w dokladnie tym formacie:\n[config]\nNazwa Modulu: Ustawienie = wartosc, Inne Ustawienie = wartosc\nInny Modul: on\n[/config]\nZasady bloku: przelacznik przyjmuje on/off; tryb - dokladna opcja z nawiasu; suwak - liczba z podanego zakresu; linijka 'Modul: on' lub 'Modul: off' wlacza/wylacza caly modul. Umieszczaj w bloku tylko ustawienia obecne na liscie. Klient zastosuje ten blok automatycznie. 3) Gdy pytanie nie dotyczy konfiguracji, odpowiadaj normalnie bez bloku [config]. 4) Odpowiadaj w jezyku, w ktorym pisze uzytkownik, krotko i konkretnie (maksymalnie ~200 slow), prostym formatem z kropkami/punktami.";
   private static final List<AiAssistantService.Message> MESSAGES = new ArrayList<>();
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
   private static volatile boolean waiting;
   private static int modelIndex;
   private static volatile String apiUrl = "https://text.pollinations.ai/openai";
   private static volatile String apiKey = "";
   private static volatile String capabilitiesCache;

   private AiAssistantService() {
   }

   public static synchronized List<AiAssistantService.Message> getMessages() {
      return new ArrayList<>(MESSAGES);
   }

   public static boolean isWaiting() {
      return waiting;
   }

   public static String getModel() {
      return MODELS[Math.floorMod(modelIndex, MODELS.length)];
   }

   public static void cycleModel() {
      modelIndex++;
   }

   public static String getApiUrl() {
      return apiUrl;
   }

   public static void setApiUrl(String url) {
      apiUrl = url != null && !url.isBlank() ? url.trim() : "https://text.pollinations.ai/openai";
   }

   public static String getApiKey() {
      return apiKey;
   }

   public static void setApiKey(String key) {
      apiKey = key == null ? "" : key.trim();
   }

   public static synchronized void clear() {
      MESSAGES.clear();
   }

   public static void send(String text) {
      String question = text == null ? "" : text.trim();
      if (!waiting && !question.isEmpty()) {
         synchronized (MESSAGES) {
            MESSAGES.add(new AiAssistantService.Message("user", question, false));
            trimHistoryLocked();
         }

         waiting = true;
         HttpRequest request = buildRequest();
         HTTP.sendAsync(request, BodyHandlers.ofString()).whenComplete((response, throwable) -> {
            if (throwable != null) {
               fail("API error: " + throwable.getMessage());
            } else if (response.statusCode() != 200) {
               fail("API HTTP " + response.statusCode() + ": " + shorten(response.body()));
            } else {
               String answer = parseAnswer(response.body());
               if (answer == null) {
                  fail("Unexpected API response format.");
               } else {
                  complete(answer);
               }
            }
         });
      }
   }

   private static HttpRequest buildRequest() {
      JsonObject payload = new JsonObject();
      payload.addProperty("model", getModel());
      payload.addProperty("private", true);
      JsonArray messages = new JsonArray();
      JsonObject system = new JsonObject();
      system.addProperty("role", "system");
      system.addProperty(
         "content",
         "Jestes asystentem AI klienta Minecraft Lumenium (1.21.4 Fabric). Znasz DOKLADNA liste modulow i ustawien klienta - jest ona dolaczona nizej. ZASADY: 1) Kiedy mowisz o modulach albo ustawieniach, uzywaj WYLACZNIE nazw z dolaczonej listy, litera w litera. NIGDY nie wymyslaj modulow ani opcji, ktorych nie ma na liscie. 2) Gdy uzytkownik prosi o config albo ustawienie builda (np. 'zrob mi config pod anarchia.gg'), najpierw napisz krotkie wyjasnienie (jak dziala, na co uwazac przy antycheacie), a na koncu DODAJ blok w dokladnie tym formacie:\n[config]\nNazwa Modulu: Ustawienie = wartosc, Inne Ustawienie = wartosc\nInny Modul: on\n[/config]\nZasady bloku: przelacznik przyjmuje on/off; tryb - dokladna opcja z nawiasu; suwak - liczba z podanego zakresu; linijka 'Modul: on' lub 'Modul: off' wlacza/wylacza caly modul. Umieszczaj w bloku tylko ustawienia obecne na liscie. Klient zastosuje ten blok automatycznie. 3) Gdy pytanie nie dotyczy konfiguracji, odpowiadaj normalnie bez bloku [config]. 4) Odpowiadaj w jezyku, w ktorym pisze uzytkownik, krotko i konkretnie (maksymalnie ~200 slow), prostym formatem z kropkami/punktami.\n\nLISTA MODULOW I USTAWIEN KLIENTA (uzywaj wylacznie tych nazw):\n"
            + buildCapabilities()
      );
      messages.add(system);
      synchronized (MESSAGES) {
         for (AiAssistantService.Message message : MESSAGES) {
            if (!message.error) {
               JsonObject entry = new JsonObject();
               entry.addProperty("role", message.role);
               entry.addProperty("content", message.text);
               messages.add(entry);
            }
         }
      }

      payload.add("messages", messages);
      Builder builder = HttpRequest.newBuilder()
         .uri(URI.create(apiUrl))
         .timeout(Duration.ofSeconds(90L))
         .header("Content-Type", "application/json")
         .POST(BodyPublishers.ofString(payload.toString()));
      if (!apiKey.isEmpty()) {
         builder.header("Authorization", "Bearer " + apiKey);
      }

      return builder.build();
   }

   private static String parseAnswer(String body) {
      try {
         JsonElement parsed = JsonParser.parseString(body);
         if (!parsed.isJsonObject()) {
            return null;
         }

         JsonObject json = parsed.getAsJsonObject();
         if (json.has("choices") && json.get("choices").isJsonArray() && json.getAsJsonArray("choices").size() > 0) {
            JsonElement first = json.getAsJsonArray("choices").get(0);
            if (first.isJsonObject() && first.getAsJsonObject().has("message")) {
               JsonObject message = first.getAsJsonObject().getAsJsonObject("message");
               if (message.has("content") && message.get("content").isJsonPrimitive()) {
                  return message.get("content").getAsString().trim();
               }
            }
         }

         if (json.has("content") && json.get("content").isJsonPrimitive()) {
            return json.get("content").getAsString().trim();
         }
      } catch (Exception var5) {
      }

      return null;
   }

   private static String shorten(String body) {
      if (body == null) {
         return "";
      }

      String clean = body.replace('\n', ' ').trim();
      return clean.length() > 90 ? clean.substring(0, 90) + "..." : clean;
   }

   private static void complete(String answer) {
      synchronized (MESSAGES) {
         MESSAGES.add(new AiAssistantService.Message("assistant", answer, false));
         trimHistoryLocked();
      }

      waiting = false;
      String configBlock = AiConfigApplier.extractConfig(answer);
      if (configBlock != null) {
         String block = configBlock;
         class_310 client = class_310.method_1551();
         if (client != null) {
            client.execute(() -> pushConfigStatus(block));
         } else {
            pushConfigStatus(block);
         }
      }
   }

   private static void pushConfigStatus(String configBlock) {
      try {
         String status = AiConfigApplier.apply(configBlock);
         synchronized (MESSAGES) {
            MESSAGES.add(new AiAssistantService.Message("assistant", status, false));
            trimHistoryLocked();
         }
      } catch (Exception var5) {
      }
   }

   private static String buildCapabilities() {
      String cached = capabilitiesCache;
      if (cached != null) {
         return cached;
      }

      StringBuilder builder = new StringBuilder(8192);

      try {
         for (ObjectListIterator built = ModuleClass.INSTANCE.getObject().iterator(); built.hasNext(); builder.append('\n')) {
            Module module = (Module)built.next();
            builder.append("- ").append(module.getName()).append(" [").append(module.getCategory().getName()).append(']');
            List<Setting> settings = module.getSettings();
            if (settings != null && !settings.isEmpty()) {
               builder.append(": ");
               boolean first = true;

               for (Setting setting : settings) {
                  String described = describeSetting(setting);
                  if (!described.isEmpty()) {
                     if (!first) {
                        builder.append(", ");
                     }

                     builder.append(described);
                     first = false;
                  }
               }
            }
         }
      } catch (Exception var9) {
      }

      String built = builder.toString();
      if (built.indexOf(10) >= 0) {
         capabilitiesCache = built;
      }

      return built;
   }

   private static String describeSetting(Setting setting) {
      if (setting instanceof ModeSetting modeSetting) {
         return setting.name() + " (" + String.join("/", modeSetting.getMods()) + ")";
      } else if (setting instanceof FloatSetting floatSetting) {
         String step = floatSetting.getIncrement() > 0.0F ? "; krok " + trimNumber(floatSetting.getIncrement()) : "";
         return setting.name() + " (" + trimNumber(floatSetting.getMin()) + ".." + trimNumber(floatSetting.getMax()) + step + ")";
      } else if (!(setting instanceof ListSetting listSetting)) {
         if (setting instanceof BooleanSetting) {
            return setting.name() + " (on/off)";
         } else {
            return setting instanceof TextSetting ? setting.name() + " (tekst)" : "";
         }
      } else {
         List<String> options = new ArrayList<>();

         for (BooleanSetting option : listSetting.getSettings()) {
            options.add(option.name());
         }

         return setting.name() + " {" + String.join(", ", options) + "}";
      }
   }

   private static String trimNumber(float value) {
      return value == Math.floor(value) ? String.valueOf((long)value) : String.valueOf(value).replace(',', '.').toLowerCase(Locale.ROOT);
   }

   private static void fail(String error) {
      synchronized (MESSAGES) {
         MESSAGES.add(new AiAssistantService.Message("assistant", error, true));
         trimHistoryLocked();
      }

      waiting = false;
   }

   private static void trimHistoryLocked() {
      while (MESSAGES.size() > 40) {
         MESSAGES.remove(0);
      }
   }

   public static final class Message {
      public final String role;
      public final String text;
      public final boolean error;

      public Message(String role, String text, boolean error) {
         this.role = role;
         this.text = text;
         this.error = error;
      }
   }
}
