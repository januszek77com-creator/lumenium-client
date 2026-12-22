package polar.ru.api.utils.client;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent.Type;
import net.minecraft.class_1109;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;

public final class ClientSoundPlayer {
   private static final boolean SOUND_AVAILABLE = detectSound();
   private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
      Thread thread = new Thread(r, "polar-ClientSounds");
      thread.setDaemon(true);
      return thread;
   });

   private static boolean detectSound() {
      try {
         Class.forName("javax.sound.sampled.AudioSystem");
         return true;
      } catch (Throwable var1) {
         return false;
      }
   }

   public static void playSound(String fileName, double volume, float pitch) {
      if (fileName != null && !fileName.isEmpty() && !(volume <= 0.0)) {
         if (!playViaMinecraft(fileName, volume, pitch) && SOUND_AVAILABLE) {
            EXECUTOR.execute(() -> playInternal(fileName, volume, pitch));
         }
      }
   }

   private static boolean playViaMinecraft(String fileName, double volume, float pitch) {
      try {
         class_310 client = class_310.method_1551();
         if (client != null && client.method_1483() != null) {
            int dot = fileName.lastIndexOf(46);
            String base = dot > 0 ? fileName.substring(0, dot) : fileName;
            class_2960 id = class_2960.method_60655("lumenium", "client_" + base);
            if (client.method_1483().method_4869(id) == null) {
               return false;
            }

            float clampedVolume = (float)Math.max(0.0, Math.min(1.0, volume));
            float clampedPitch = Math.max(0.5F, Math.min(2.0F, pitch));
            client.execute(() -> {
               try {
                  client.method_1483().method_4873(class_1109.method_4757(class_3414.method_47908(id), clampedPitch, clampedVolume));
               } catch (Throwable var5x) {
               }
            });
            return true;
         } else {
            return false;
         }
      } catch (Throwable ignored) {
         return false;
      }
   }

   private static void playInternal(String fileName, double volume, float pitch) {
      if (SOUND_AVAILABLE) {
         String resourcePath = "/assets/lumenium/sounds/" + fileName;

         try (InputStream inputStream = ClientSoundPlayer.class.getResourceAsStream(resourcePath)) {
            if (inputStream != null) {
               try (
                  BufferedInputStream bufferedIn = new BufferedInputStream(inputStream);
                  AudioInputStream baseStream = AudioSystem.getAudioInputStream(bufferedIn);
                  AudioInputStream pitchedStream = resampleStream(baseStream, pitch);
               ) {
                  Clip clip = AudioSystem.getClip();
                  clip.addLineListener(event -> {
                     if (event.getType() == Type.STOP) {
                        clip.close();
                     }
                  });
                  clip.open(pitchedStream);
                  setVolume(clip, volume);
                  clip.start();
               }
            }
         } catch (Throwable var19) {
         }
      }
   }

   private static AudioInputStream resampleStream(AudioInputStream originalStream, float pitch) throws IOException {
      AudioFormat originalFormat = originalStream.getFormat();
      byte[] audioBytes = originalStream.readAllBytes();
      float newSampleRate = originalFormat.getSampleRate() * Math.max(0.5F, Math.min(2.0F, pitch));
      AudioFormat newFormat = new AudioFormat(
         newSampleRate, originalFormat.getSampleSizeInBits(), originalFormat.getChannels(), true, originalFormat.isBigEndian()
      );
      return new AudioInputStream(new ByteArrayInputStream(audioBytes), newFormat, audioBytes.length / newFormat.getFrameSize());
   }

   private static void setVolume(Clip clip, double volume) {
      if (clip.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
         double clampedVolume = Math.max(0.0, Math.min(1.0, volume));
         FloatControl volumeControl = (FloatControl)clip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
         float dB = (float)(Math.log10(clampedVolume <= 0.0 ? 1.0E-4 : clampedVolume) * 20.0);
         volumeControl.setValue(dB);
      }
   }

   private ClientSoundPlayer() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
