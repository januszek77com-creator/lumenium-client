package polar.ru.api.utils.rpc;

import java.util.Arrays;
import net.minecraft.class_642;
import polar.ru.api.QClient;
import polar.ru.api.utils.rpc.utils.DiscordEventHandlers;
import polar.ru.api.utils.rpc.utils.DiscordRPC;
import polar.ru.api.utils.rpc.utils.DiscordRichPresence;
import ru.virtuoz.convert.Convert;

public class DiscordManager implements QClient {
   private DiscordManager.DiscordDaemonThread discordDaemonThread;
   private long APPLICATION_ID;
   private boolean running;
   private String image;
   private String site;
   private String discord;
   public static DiscordRichPresence discordRichPresence = null;
   public static DiscordRPC discordRPC = null;

   private void cppInit() {
      this.discordDaemonThread = new DiscordManager.DiscordDaemonThread();
      this.APPLICATION_ID = 1518324607998885908L;
      this.running = true;
      this.image = "https://files.catbox.moe/bfi6g2.gif";
      this.site = "https://polardlc.ru";
      this.discord = "https://discord.gg/zqgU8kcKmh";
   }

   @Convert(Convert.ConvertType.ULTRA)
   public void init() {
      if (DiscordRPC.NATIVE_LOADED && discordRichPresence != null && discordRPC != null) {
         this.cppInit();
         DiscordEventHandlers handlers = new DiscordEventHandlers.Builder().ready(user -> {
            if (user != null) {
               String userId = user.userId;
               String name = user.username;
               String avatar = user.avatar;
               DiscordProfileCache.onReady(userId, name, avatar);
            }
         }).build();
         DiscordRPC.INSTANCE.Discord_Initialize(String.valueOf(this.APPLICATION_ID), handlers, true, "");
         discordRichPresence.startTimestamp = System.currentTimeMillis() / 1000L;
         discordRPC.Discord_UpdatePresence(discordRichPresence);
         new Thread(() -> {
            while (this.running) {
               try {
                  String playerName = DiscordProfileCache.getDisplayUsername();
                  discordRichPresence.details = "Name - " + playerName;
                  discordRichPresence.state = this.getServerDisplayName();
                  discordRichPresence.largeImageKey = this.image;
                  discordRichPresence.button_label_1 = "Website";
                  discordRichPresence.button_url_1 = this.site;
                  discordRichPresence.button_label_2 = "Discord";
                  discordRichPresence.button_url_2 = this.discord;
                  DiscordRPC.INSTANCE.Discord_UpdatePresence(discordRichPresence);
                  Thread.sleep(2000L);
               } catch (InterruptedException var2) {
                  Thread.currentThread().interrupt();
                  return;
               }
            }
         }, "Discord-RPC-Updater").start();
         this.discordDaemonThread.start();
      } else {
         this.running = false;
      }
   }

   public DiscordManager start() {
      this.init();
      return this;
   }

   private String getServerDisplayName() {
      if (mc == null) {
         return "Idle";
      }

      class_642 info = mc.method_1558();
      if (info != null && info.field_3761 != null && !info.field_3761.isEmpty()) {
         String host = info.field_3761;
         int portIndex = host.indexOf(58);
         if (portIndex > 0) {
            host = host.substring(0, portIndex);
         }

         String[] parts = host.split("\\.");
         return parts.length >= 3 ? String.join(".", Arrays.copyOfRange(parts, 1, parts.length)) : host;
      } else {
         return "Singleplayer";
      }
   }

   public void stopRPC() {
      this.running = false;
      DiscordRPC.INSTANCE.Discord_Shutdown();
      if (this.discordDaemonThread != null) {
         this.discordDaemonThread.interrupt();
      }
   }

   public DiscordManager.DiscordDaemonThread getDiscordDaemonThread() {
      return this.discordDaemonThread;
   }

   public long getAPPLICATION_ID() {
      return this.APPLICATION_ID;
   }

   public boolean isRunning() {
      return this.running;
   }

   public String getImage() {
      return this.image;
   }

   public String getSite() {
      return this.site;
   }

   public String getDiscord() {
      return this.discord;
   }

   static {
      try {
         discordRichPresence = new DiscordRichPresence();
      } catch (Throwable var2) {
         System.err.println("[Lumenium] Discord RPC disabled (JNA structures unavailable): " + var2);
      }

      try {
         discordRPC = DiscordRPC.INSTANCE;
      } catch (Throwable var1) {
         System.err.println("[Lumenium] Discord RPC disabled (JNA unavailable): " + var1);
      }
   }

   private class DiscordDaemonThread extends Thread {
      @Override
      public void run() {
         this.setName("Discord-RPC");

         try {
            while (DiscordManager.this.running) {
               DiscordRPC.INSTANCE.Discord_RunCallbacks();
               Thread.sleep(2000L);
            }
         } catch (Exception var2) {
            DiscordManager.this.stopRPC();
         }

         super.run();
      }
   }
}
