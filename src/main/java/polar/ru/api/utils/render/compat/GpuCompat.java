package polar.ru.api.utils.render.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import org.lwjgl.opengl.GL11;

public final class GpuCompat {
   private static final String FORCE_SAFE_PROPERTY = "lumenium.safeGl";
   private static boolean detected;
   private static boolean forceSafeGl;
   private static boolean conservativeGl;

   private GpuCompat() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   private static boolean forceSafeGlRequested() {
      try {
         return Boolean.getBoolean("lumenium.safeGl");
      } catch (Throwable var1) {
         return false;
      }
   }

   private static boolean androidLauncherEnv() {
      try {
         return System.getenv("POJAV_BIG_CORE_AFFINITY") != null
            || System.getenv("POJAV_VSYNC_IN_ZINK") != null
            || System.getenv("POJAV_RENDERER") != null
            || System.getenv("MOD_ANDROID_RUNTIME") != null
            || System.getenv("LIBGL_ES") != null;
      } catch (Throwable var1) {
         return false;
      }
   }

   private static void detectIfNeeded() {
      if (!detected && RenderSystem.isOnRenderThread()) {
         detected = true;
         forceSafeGl = forceSafeGlRequested();
         if (forceSafeGl) {
            conservativeGl = true;
         } else {
            try {
               String version = GL11.glGetString(7938);
               String renderer = GL11.glGetString(7937);
               String combined = (version == null ? "" : version) + " " + (renderer == null ? "" : renderer);
               combined = combined.toLowerCase(Locale.ROOT);
               String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
               String home = System.getProperty("user.home", "").toLowerCase(Locale.ROOT);
               boolean mobileDriver = combined.contains("gl4es") || combined.contains("virgl");
               boolean androidDevice = combined.contains("zink")
                  || combined.contains("angle")
                  || os.contains("android")
                  || home.contains("pojav")
                  || home.contains("mojo")
                  || home.contains("mjlaunch")
                  || home.contains("/data/user/")
                  || androidLauncherEnv();
               conservativeGl = mobileDriver || androidDevice;
            } catch (Throwable var7) {
               conservativeGl = false;
            }
         }
      }
   }

   public static boolean allowDepthBlit() {
      detectIfNeeded();
      return !conservativeGl;
   }

   public static boolean allowCustomShaderPasses() {
      detectIfNeeded();
      return !forceSafeGl;
   }

   public static boolean isValidBufferSize(int width, int height) {
      return width > 0 && height > 0 && width <= 8192 && height <= 8192;
   }

   public static boolean isConservativeMode() {
      detectIfNeeded();
      return conservativeGl;
   }
}
