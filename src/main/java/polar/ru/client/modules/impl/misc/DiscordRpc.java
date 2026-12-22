package polar.ru.client.modules.impl.misc;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.StandardProtocolFamily;
import java.net.URI;
import java.net.UnixDomainSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.WebSocket.Listener;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.class_642;
import polar.ru.polar;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public class DiscordRpc extends Module {
   public static final DiscordRpc INSTANCE = new DiscordRpc();
   private static final String DEFAULT_APP_ID = "1518324607998885908";
   private static final String DEFAULT_IMAGE = "https://files.catbox.moe/bfi6g2.gif";
   private final TextSetting title = new TextSetting("Title", "Lumenium Client", 64);
   private final BooleanSetting showNick = new BooleanSetting("Show Nick", true);
   private final BooleanSetting showServer = new BooleanSetting("Show Server", true);
   private final BooleanSetting showTime = new BooleanSetting("Show Time", true);
   private final TextSetting image = new TextSetting("Logo (auto / URL / asset key)", "auto", 256);
   private final TextSetting appId = new TextSetting("Application ID", "1518324607998885908", 24);
   private final ModeSetting mode = new ModeSetting("Mode", "Auto", "Auto", "Desktop", "Mobile");
   private final TextSetting token = new TextSetting("Mobile: Account Token", "", 128).visible(() -> !this.mode.is("Desktop"));
   private volatile boolean authFailed;
   private volatile Thread worker;
   private volatile boolean running;
   private static volatile String autoLogoUrl;
   private static volatile boolean autoLogoStarted;

   public DiscordRpc() {
      super("Discord Rpc", "Shows Lumenium Client, your nick and server in Discord", Module.ModuleCategory.MISC);
      this.addSettings(this.mode, this.token, this.title, this.showNick, this.showServer, this.showTime, this.image, this.appId);
   }

   @Override
   public void onEnable() {
      super.onEnable();

      try {
         polar var1 = polar.INSTANCE;
         if (var1 != null && var1.discordManager != null && var1.discordManager.isRunning()) {
            var1.discordManager.stopRPC();
         }
      } catch (Throwable var4) {
      }

      this.running = true;
      long var5 = System.currentTimeMillis() / 1000L;
      Thread var3 = new Thread(() -> this.loop(var5), "Lumenium-DiscordRpc");
      var3.setDaemon(true);
      this.worker = var3;
      var3.start();
   }

   @Override
   public void onDisable() {
      this.running = false;
      Thread var1 = this.worker;
      if (var1 != null) {
         var1.interrupt();
      }

      super.onDisable();
   }

   private void loop(long var1) {
      this.authFailed = false;

      while (this.running) {
         boolean var3 = !this.mode.is("Mobile");
         boolean var4 = this.token.get() != null && !this.token.get().isBlank();
         boolean var5 = false;
         if (var3) {
            var5 = this.desktopSession(var1);
         }

         if (!this.running) {
            break;
         }

         if (!var5 && !this.mode.is("Desktop") && var4 && !this.authFailed) {
            this.gatewaySession(var1);
         }

         try {
            Thread.sleep(8000L);
         } catch (InterruptedException var7) {
            break;
         }
      }
   }

   private String appIdValue() {
      String var1 = this.appId.get();
      return var1 != null && !var1.isBlank() ? var1.trim() : "1518324607998885908";
   }

   private boolean desktopSession(long var1) {
      DiscordRpc.Ipc var3 = null;
      boolean var4 = false;

      try {
         var3 = DiscordRpc.Ipc.connect(this.appIdValue());
         var4 = true;

         while (this.running) {
            var3.setActivity(this.buildActivity(var1));
            Thread.sleep(5000L);
         }
      } catch (InterruptedException var7) {
      } catch (Throwable var8) {
      }

      if (var3 != null) {
         try {
            var3.setActivity(null);
         } catch (Throwable var6) {
         }

         var3.closeQuietly();
      }

      return var4;
   }

   private String resolveImage(HttpClient var1, String var2) {
      String var3 = this.logoValue();
      if (var3 != null && !var3.isBlank()) {
         var3 = var3.trim();
         if (!var3.startsWith("http")) {
            return var3;
         }

         try {
            JsonObject var4 = new JsonObject();
            JsonArray var5 = new JsonArray();
            var5.add(var3);
            var4.add("urls", var5);
            HttpRequest var6 = HttpRequest.newBuilder(URI.create("https://discord.com/api/v10/applications/" + this.appIdValue() + "/external-assets"))
               .header("Authorization", var2)
               .header("Content-Type", "application/json")
               .timeout(Duration.ofSeconds(15L))
               .POST(BodyPublishers.ofString(var4.toString()))
               .build();
            HttpResponse var7 = var1.send(var6, BodyHandlers.ofString());
            if (var7.statusCode() / 100 == 2) {
               JsonArray var8 = JsonParser.parseString((String)var7.body()).getAsJsonArray();
               if (var8.size() > 0) {
                  return "mp:" + var8.get(0).getAsJsonObject().get("external_asset_path").getAsString();
               }
            }
         } catch (InterruptedException var9) {
            Thread.currentThread().interrupt();
         } catch (Throwable var10) {
         }

         return null;
      } else {
         return null;
      }
   }

   private JsonObject gatewayPresence(long var1, String var3) {
      JsonObject var4 = new JsonObject();
      String var5 = this.title.get() != null && !this.title.get().isBlank() ? this.title.get() : "Lumenium Client";
      var4.addProperty("name", var5);
      var4.addProperty("type", 0);
      var4.addProperty("application_id", this.appIdValue());
      var4.addProperty("details", this.showNick.isState() ? var5 + " - " + this.nick() : var5);
      if (this.showServer.isState()) {
         var4.addProperty("state", this.where());
      }

      if (this.showTime.isState()) {
         JsonObject var6 = new JsonObject();
         var6.addProperty("start", var1 * 1000L);
         var4.add("timestamps", var6);
      }

      if (var3 != null) {
         JsonObject var8 = new JsonObject();
         var8.addProperty("large_image", var3);
         var8.addProperty("large_text", var5);
         var4.add("assets", var8);
      }

      JsonArray var9 = new JsonArray();
      var9.add(var4);
      JsonObject var7 = new JsonObject();
      var7.addProperty("since", 0);
      var7.add("activities", var9);
      var7.addProperty("status", "online");
      var7.addProperty("afk", false);
      return var7;
   }

   private void gatewaySession(final long var1) {
      final String var3 = this.token.get().trim();
      HttpClient var4 = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15L)).build();
      String[] var5 = new String[]{this.logoValue()};
      final AtomicReference var6 = new AtomicReference<>(this.resolveImage(var4, var3));
      final CompletableFuture var7 = new CompletableFuture();
      final AtomicInteger var8 = new AtomicInteger(-1);
      AtomicReference var9 = new AtomicReference();
      final ScheduledExecutorService var10 = Executors.newSingleThreadScheduledExecutor(var0 -> {
         Thread var1x = new Thread(var0, "Lumenium-DiscordRpc-HB");
         var1x.setDaemon(true);
         return var1x;
      });
      final boolean[] var11 = new boolean[]{false};
      Listener var12 = new Listener() {
         private final StringBuilder buf = new StringBuilder();

         @Override
         public void onOpen(WebSocket var1x) {
            var1x.request(1L);
         }

         @Override
         public CompletionStage<?> onText(WebSocket var1x, CharSequence var2, boolean var3x) {
            this.buf.append(var2);
            if (var3x) {
               String var4x = this.buf.toString();
               this.buf.setLength(0);

               try {
                  JsonObject var5x = JsonParser.parseString(var4x).getAsJsonObject();
                  int var6x = var5x.get("op").getAsInt();
                  if (var5x.has("s") && !var5x.get("s").isJsonNull()) {
                     var8.set(var5x.get("s").getAsInt());
                  }

                  if (var6x == 10) {
                     long var7x = var5x.getAsJsonObject("d").get("heartbeat_interval").getAsLong();
                     var10.scheduleAtFixedRate(() -> {
                        try {
                           JsonObject var2x = new JsonObject();
                           var2x.addProperty("op", 1);
                           if (var8.get() >= 0) {
                              var2x.addProperty("d", var8.get());
                           } else {
                              var2x.add("d", JsonNull.INSTANCE);
                           }

                           var1x.sendText(var2x.toString(), true);
                        } catch (Throwable var3xxx) {
                        }
                     }, var7x, var7x, TimeUnit.MILLISECONDS);
                     JsonObject var9x = new JsonObject();
                     var9x.addProperty("os", "Android");
                     var9x.addProperty("browser", "Discord Android");
                     var9x.addProperty("device", "Discord Android");
                     JsonObject var10x = new JsonObject();
                     var10x.addProperty("token", var3);
                     var10x.add("properties", var9x);
                     var10x.add("presence", DiscordRpc.this.gatewayPresence(var1, (String)var6.get()));
                     JsonObject var11x = new JsonObject();
                     var11x.addProperty("op", 2);
                     var11x.add("d", var10x);
                     var1x.sendText(var11x.toString(), true);
                  } else if (var6x == 0 && var5x.has("t") && "READY".equals(var5x.get("t").getAsString())) {
                     var11[0] = true;
                  } else if (var6x == 7 || var6x == 9) {
                     var7.complete(-1);
                  }
               } catch (Throwable var12x) {
               }
            }

            var1x.request(1L);
            return null;
         }

         @Override
         public CompletionStage<?> onClose(WebSocket var1x, int var2, String var3x) {
            var7.complete(var2);
            return null;
         }

         @Override
         public void onError(WebSocket var1x, Throwable var2) {
            var7.complete(-2);
         }
      };

      try {
         WebSocket var13 = var4.newWebSocketBuilder().buildAsync(URI.create("wss://gateway.discord.gg/?v=10&encoding=json"), var12).get(20L, TimeUnit.SECONDS);
         var9.set(var13);

         while (this.running && !var7.isDone()) {
            Thread.sleep(5000L);
            if (var11[0] && this.running && !var7.isDone()) {
               String var14 = this.logoValue();
               if (!var14.equals(var5[0])) {
                  var5[0] = var14;
                  var6.set(this.resolveImage(var4, var3));
               }

               JsonObject var15 = new JsonObject();
               var15.addProperty("op", 3);
               var15.add("d", this.gatewayPresence(var1, (String)var6.get()));
               var13.sendText(var15.toString(), true);
            }
         }

         if (var7.isDone() && java.util.Objects.equals(var7.getNow(0), 4004)) {
            this.authFailed = true;
         }
      } catch (InterruptedException var28) {
      } catch (Throwable var29) {
      } finally {
         var10.shutdownNow();
         WebSocket var17 = (WebSocket)var9.get();
         if (var17 != null) {
            try {
               JsonObject var18 = new JsonObject();
               var18.addProperty("since", 0);
               var18.add("activities", new JsonArray());
               var18.addProperty("status", "online");
               var18.addProperty("afk", false);
               JsonObject var19 = new JsonObject();
               var19.addProperty("op", 3);
               var19.add("d", var18);
               var17.sendText(var19.toString(), true).get(2L, TimeUnit.SECONDS);
               var17.sendClose(1000, "bye");
            } catch (Throwable var27) {
            }
         }
      }
   }

   private String logoValue() {
      String var1 = this.image.get();
      if (var1 != null && !var1.isBlank() && !var1.trim().equalsIgnoreCase("auto")) {
         return var1.trim();
      }

      if (autoLogoUrl != null) {
         return autoLogoUrl;
      }

      if (!autoLogoStarted) {
         autoLogoStarted = true;
         Thread var2 = new Thread(DiscordRpc::prepareAutoLogo, "Lumenium-DiscordRpc-Logo");
         var2.setDaemon(true);
         var2.start();
      }

      return "https://files.catbox.moe/bfi6g2.gif";
   }

   private static void prepareAutoLogo() {
      Path var0 = Path.of("lumenium_rpc_logo.txt");

      try {
         if (Files.exists(var0)) {
            String var1 = Files.readString(var0).trim();
            if (var1.startsWith("https://")) {
               autoLogoUrl = var1;
               return;
            }
         }

         byte[] var11;
         try (InputStream var2 = DiscordRpc.class.getResourceAsStream("/assets/lumenium/textures/ui/logo_l.png")) {
            if (var2 == null) {
               return;
            }

            var11 = var2.readAllBytes();
         }

         String var12 = "----lumenium" + UUID.randomUUID().toString().replace("-", "");
         ByteArrayOutputStream var3 = new ByteArrayOutputStream();
         String var4 = "--"
            + var12
            + "\r\nContent-Disposition: form-data; name=\"reqtype\"\r\n\r\nfileupload\r\n--"
            + var12
            + "\r\nContent-Disposition: form-data; name=\"fileToUpload\"; filename=\"lumenium_logo.png\"\r\nContent-Type: image/png\r\n\r\n";
         var3.write(var4.getBytes(StandardCharsets.UTF_8));
         var3.write(var11);
         var3.write(("\r\n--" + var12 + "--\r\n").getBytes(StandardCharsets.UTF_8));
         HttpRequest var5 = HttpRequest.newBuilder(URI.create("https://catbox.moe/user/api.php"))
            .header("Content-Type", "multipart/form-data; boundary=" + var12)
            .timeout(Duration.ofSeconds(30L))
            .POST(BodyPublishers.ofByteArray(var3.toByteArray()))
            .build();
         HttpResponse var6 = HttpClient.newHttpClient().send(var5, BodyHandlers.ofString());
         String var7 = var6.body() == null ? "" : ((String)var6.body()).trim();
         if (var6.statusCode() / 100 == 2 && var7.startsWith("https://")) {
            autoLogoUrl = var7;
            Files.writeString(var0, var7);
         }
      } catch (Throwable var10) {
      }
   }

   private String nick() {
      try {
         return mc.method_1548().method_1676();
      } catch (Throwable var2) {
         return "Player";
      }
   }

   private String where() {
      if (mc.field_1687 == null) {
         return "In menu";
      } else {
         class_642 var1 = mc.method_1558();
         if (var1 != null && var1.field_3761 != null && !var1.field_3761.isEmpty()) {
            String var2 = var1.field_3761;
            int var3 = var2.indexOf(58);
            return "Playing on " + (var3 > 0 ? var2.substring(0, var3) : var2);
         } else {
            return "Singleplayer";
         }
      }
   }

   private JsonObject buildActivity(long var1) {
      String var3 = this.title.get() != null && !this.title.get().isBlank() ? this.title.get() : "Lumenium Client";
      JsonObject var4 = new JsonObject();
      var4.addProperty("type", 0);
      var4.addProperty("name", var3);
      var4.addProperty("details", this.showNick.isState() ? var3 + " - " + this.nick() : var3);
      if (this.showServer.isState()) {
         var4.addProperty("state", this.where());
      }

      var4.addProperty("instance", true);
      if (this.showTime.isState()) {
         JsonObject var5 = new JsonObject();
         var5.addProperty("start", var1);
         var4.add("timestamps", var5);
      }

      String var7 = this.logoValue();
      if (var7 != null && !var7.isBlank()) {
         JsonObject var6 = new JsonObject();
         var6.addProperty("large_image", var7.trim());
         var6.addProperty("large_text", var3);
         var4.add("assets", var6);
      }

      return var4;
   }

   private static final class Ipc implements Closeable {
      private final InputStream in;
      private final OutputStream out;
      private final Closeable handle;

      private Ipc(InputStream var1, OutputStream var2, Closeable var3) {
         this.in = var1;
         this.out = var2;
         this.handle = var3;
      }

      static DiscordRpc.Ipc connect(String var0) throws IOException {
         IOException var1 = null;

         for (int var2 = 0; var2 < 10; var2++) {
            for (String var4 : candidates(var2)) {
               DiscordRpc.Ipc var5 = null;

               try {
                  var5 = open(var4);
                  JsonObject var6 = new JsonObject();
                  var6.addProperty("v", 1);
                  var6.addProperty("client_id", var0);
                  var5.write(0, var6);
                  var5.readFrame();
                  return var5;
               } catch (IOException var7) {
                  var1 = var7;
                  if (var5 != null) {
                     var5.closeQuietly();
                  }
               }
            }
         }

         throw new IOException("Discord is not available", var1);
      }

      private static List<String> candidates(int var0) {
         ArrayList var1 = new ArrayList();
         if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            var1.add("\\\\?\\pipe\\discord-ipc-" + var0);
            return var1;
         }

         ArrayList var2 = new ArrayList();

         for (String var6 : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
            String var7 = System.getenv(var6);
            if (var7 != null && !var7.isEmpty()) {
               var2.add(var7);
            }
         }

         var2.add("/tmp");
         String var8 = System.getenv("XDG_RUNTIME_DIR");
         if (var8 != null && !var8.isEmpty()) {
            var2.add(var8 + "/snap.discord");
            var2.add(var8 + "/app/com.discordapp.Discord");
         }

         for (String var10 : (Iterable<String>)var2) {
            var1.add(var10 + "/discord-ipc-" + var0);
         }

         return var1;
      }

      private static DiscordRpc.Ipc open(String var0) throws IOException {
         if (var0.startsWith("\\\\")) {
            RandomAccessFile var4 = new RandomAccessFile(var0, "rw");
            return new DiscordRpc.Ipc(new FileInputStream(var4.getFD()), new FileOutputStream(var4.getFD()), var4);
         }

         if (!Files.exists(Path.of(var0))) {
            throw new IOException("no socket " + var0);
         }

         SocketChannel var1 = SocketChannel.open(StandardProtocolFamily.UNIX);

         try {
            var1.connect(UnixDomainSocketAddress.of(var0));
         } catch (IOException var3) {
            var1.close();
            throw var3;
         }

         return new DiscordRpc.Ipc(Channels.newInputStream(var1), Channels.newOutputStream(var1), var1);
      }

      void write(int var1, JsonObject var2) throws IOException {
         byte[] var3 = var2.toString().getBytes(StandardCharsets.UTF_8);
         ByteBuffer var4 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
         var4.putInt(var1);
         var4.putInt(var3.length);
         this.out.write(var4.array());
         this.out.write(var3);
         this.out.flush();
      }

      JsonObject readFrame() throws IOException {
         DataInputStream var1 = new DataInputStream(this.in);

         while (true) {
            byte[] var2 = new byte[8];
            var1.readFully(var2);
            ByteBuffer var3 = ByteBuffer.wrap(var2).order(ByteOrder.LITTLE_ENDIAN);
            int var4 = var3.getInt();
            int var5 = var3.getInt();
            if (var5 < 0 || var5 > 1048576) {
               throw new IOException("bad frame");
            }

            byte[] var6 = new byte[var5];
            var1.readFully(var6);
            if (var4 == 2) {
               throw new EOFException("closed by Discord");
            }

            if (var4 != 3) {
               JsonObject var7 = JsonParser.parseString(new String(var6, StandardCharsets.UTF_8)).getAsJsonObject();
               if (var7.has("evt") && !var7.get("evt").isJsonNull() && "ERROR".equals(var7.get("evt").getAsString())) {
                  throw new IOException("Discord RPC error: " + var7);
               }

               return var7;
            }

            this.out.write((byte[])var2.clone());
         }
      }

      void setActivity(JsonObject var1) throws IOException {
         JsonObject var2 = new JsonObject();
         JsonObject var3 = new JsonObject();
         var2.addProperty("cmd", "SET_ACTIVITY");
         var2.addProperty("nonce", UUID.randomUUID().toString());
         var3.addProperty("pid", ProcessHandle.current().pid());
         if (var1 != null) {
            var3.add("activity", var1);
         }

         var2.add("args", var3);
         this.write(1, var2);
         this.readFrame();
      }

      void closeQuietly() {
         try {
            this.close();
         } catch (IOException var2) {
         }
      }

      @Override
      public void close() throws IOException {
         this.handle.close();
      }
   }
}
