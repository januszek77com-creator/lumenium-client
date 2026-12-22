package polar.ru.api.utils.rpc;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import polar.ru.api.QClient;

public final class DiscordProfileCache implements QClient {
   public static final class_2960 AVATAR_TEXTURE_ID = class_2960.method_60655("lumenium", "discord_avatar");
   private static volatile String username = "";
   private static volatile boolean avatarReady;
   private static volatile String lastAvatarUrl = "";

   private DiscordProfileCache() {
   }

   public static void onReady(String userId, String discordUsername, String avatarHash) {
      if (discordUsername != null && !discordUsername.isEmpty()) {
         username = discordUsername;
      }

      String avatarUrl = buildAvatarUrl(userId, avatarHash);
      if (avatarUrl != null && !avatarUrl.isEmpty() && (!avatarUrl.equals(lastAvatarUrl) || !avatarReady)) {
         lastAvatarUrl = avatarUrl;
         avatarReady = false;
         new Thread(() -> loadAvatar(avatarUrl), "Discord-Avatar-Loader").start();
      }
   }

   public static String getUsername() {
      return username;
   }

   public static String getDisplayUsername() {
      if (username != null && !username.isEmpty()) {
         return username;
      }

      if (mc != null && mc.method_1548() != null) {
         String sessionName = mc.method_1548().method_1676();
         if (sessionName != null && !sessionName.isEmpty()) {
            return sessionName;
         }
      }

      return "Player";
   }

   public static boolean hasAvatar() {
      return avatarReady;
   }

   public static class_2960 getAvatarTexture() {
      return AVATAR_TEXTURE_ID;
   }

   private static String buildAvatarUrl(String userId, String avatarHash) {
      if (userId == null || userId.isEmpty()) {
         return null;
      }

      if (avatarHash != null && !avatarHash.isEmpty()) {
         return "https://cdn.discordapp.com/avatars/" + userId + "/" + avatarHash + ".png?size=64";
      }

      int index = 0;

      try {
         index = (int)(Long.parseLong(userId) % 5L);
      } catch (NumberFormatException var4) {
      }

      return "https://cdn.discordapp.com/embed/avatars/" + index + ".png";
   }

   private static void loadAvatar(String avatarUrl) {
      try {
         URL url = URI.create(avatarUrl).toURL();
         HttpURLConnection connection = (HttpURLConnection)url.openConnection();
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);
         connection.setRequestProperty("User-Agent", "LumeniumClient/1.0");

         try (InputStream input = connection.getInputStream()) {
            class_1011 image = class_1011.method_4309(input);
            if (image != null) {
               if (mc != null) {
                  mc.execute(() -> registerAvatarTexture(image));
                  return;
               }

               image.close();
               return;
            }
         } finally {
            connection.disconnect();
         }
      } catch (Exception var14) {
      }
   }

   private static void registerAvatarTexture(class_1011 image) {
      if (mc == null) {
         image.close();
      } else {
         try {
            if (mc.method_1531().method_4619(AVATAR_TEXTURE_ID) != null) {
               mc.method_1531().method_4615(AVATAR_TEXTURE_ID);
            }

            mc.method_1531().method_4616(AVATAR_TEXTURE_ID, new class_1043(image));
            avatarReady = true;
         } catch (Exception var2) {
            image.close();
            avatarReady = false;
         }
      }
   }
}
