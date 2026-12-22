package polar.ru.api.utils.notification;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_310;
import polar.ru.api.utils.client.ClientSoundPlayer;
import polar.ru.client.modules.impl.misc.ClientSounds;

public class NotificationManager {
   public static final long DURATION_MS = 1700L;
   private static final long MODULE_SOUND_STARTUP_MUTE_MS = 4000L;
   private static volatile long startupMuteUntilMs = 0L;
   private static final List<NotificationManager.Entry> entries = new ArrayList<>();

   public static void onClientReady() {
      startupMuteUntilMs = System.currentTimeMillis() + 4000L;
   }

   private static void pruneExpired() {
      long now = System.currentTimeMillis();
      entries.removeIf(e -> now - e.startTime > 1700L);
   }

   public static void push(String moduleName, String categoryIcon, boolean enabled) {
      if (moduleName != null && !moduleName.isEmpty()) {
         pruneExpired();
         entries.add(new NotificationManager.Entry(moduleName, categoryIcon, enabled, null, System.currentTimeMillis()));
         playModuleSound(enabled);
      }
   }

   public static void pushCustom(String text, String categoryIcon) {
      if (text != null && !text.isEmpty()) {
         entries.add(new NotificationManager.Entry(text, categoryIcon, false, text, System.currentTimeMillis()));
      }
   }

   public static List<NotificationManager.Entry> getActive() {
      long now = System.currentTimeMillis();
      Iterator<NotificationManager.Entry> it = entries.iterator();

      while (it.hasNext()) {
         NotificationManager.Entry e = it.next();
         if (now - e.startTime > 1700L) {
            it.remove();
         }
      }

      return entries;
   }

   private static void playModuleSound(boolean enabled) {
      class_310 client = class_310.method_1551();
      if (client != null && client.method_18506() == null && System.currentTimeMillis() >= startupMuteUntilMs) {
         ClientSounds clientSounds = ClientSounds.INSTANCE;
         if (clientSounds != null && clientSounds.isEnable()) {
            String soundName = clientSounds.stateSounds.getCurrent();
            if (!"No".equals(soundName)) {
               String fileName = switch (soundName) {
                  case "First" -> "first.wav";
                  case "Second" -> "second.wav";
                  case "Third" -> "third.wav";
                  case "Fourth" -> "fourth.wav";
                  case "Fifth" -> "fifth.wav";
                  case "Sixth" -> "sixth.wav";
                  default -> null;
               };
               if (fileName != null) {
                  float pitch = enabled ? 1.0F : 0.95F;
                  ClientSoundPlayer.playSound(fileName, clientSounds.volume.get() / clientSounds.volume.getMax(), pitch);
               }
            }
         }
      }
   }

   public static class Entry {
      public final String moduleName;
      public final String categoryIcon;
      public final boolean enabled;
      public final String customText;
      public final long startTime;

      public Entry(String moduleName, String categoryIcon, boolean enabled, String customText, long startTime) {
         this.moduleName = moduleName;
         this.categoryIcon = categoryIcon;
         this.enabled = enabled;
         this.customText = customText;
         this.startTime = startTime;
      }

      public boolean isCustom() {
         return this.customText != null && !this.customText.isEmpty();
      }
   }
}
