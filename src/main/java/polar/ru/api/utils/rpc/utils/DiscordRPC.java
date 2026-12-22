package polar.ru.api.utils.rpc.utils;

import com.sun.jna.Library;
import com.sun.jna.Native;
import java.lang.reflect.Proxy;

public interface DiscordRPC extends Library {
   DiscordRPC INSTANCE = DiscordRPC.Holder.load();
   boolean NATIVE_LOADED = DiscordRPC.Holder.available;

   void Discord_UpdateHandlers(DiscordEventHandlers var1);

   void Discord_UpdatePresence(DiscordRichPresence var1);

   void Discord_Respond(String var1, int var2);

   void Discord_Register(String var1, String var2);

   void Discord_Shutdown();

   void Discord_UpdateConnection();

   void Discord_RegisterSteamGame(String var1, String var2);

   void Discord_RunCallbacks();

   void Discord_Initialize(String var1, DiscordEventHandlers var2, boolean var3, String var4);

   void Discord_ClearPresence();

   enum DiscordReply {
      NO(0),
      IGNORE(2),
      YES(1);

      public final int reply;

      DiscordReply(int reply) {
         this.reply = reply;
      }

      private static DiscordRPC.DiscordReply[] getReplies() {
         return new DiscordRPC.DiscordReply[]{NO, YES, IGNORE};
      }
   }

   final class Holder {
      static boolean available = false;

      static DiscordRPC load() {
         try {
            DiscordRPC rpc = (DiscordRPC)Native.loadLibrary("discord-rpc", DiscordRPC.class);
            available = true;
            return rpc;
         } catch (Throwable var11) {
            System.err.println("[Lumenium] discord-rpc native not available (" + var11.getClass().getSimpleName() + ") - Discord RPC disabled");
            return (DiscordRPC)Proxy.newProxyInstance(DiscordRPC.class.getClassLoader(), new Class[]{DiscordRPC.class}, (proxy, method, args) -> {
               String name = method.getName();
               if (name.equals("toString")) {
                  return "discord-rpc(no-op)";
               } else if (name.equals("hashCode")) {
                  return 0;
               } else {
                  return name.equals("equals") ? proxy == args[0] : null;
               }
            });
         }
      }
   }
}
