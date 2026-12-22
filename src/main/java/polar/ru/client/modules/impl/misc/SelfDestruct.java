package polar.ru.client.modules.impl.misc;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_442;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.CommandStorage;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.ui.AltManagerScreen;
import polar.ru.client.ui.MainMenuScreen;
import polar.ru.client.ui.MenuPanel;

public class SelfDestruct extends Module {
   public static SelfDestruct INSTANCE = new SelfDestruct();
   private static volatile boolean active = false;
   private static volatile boolean jarDeleteStarted = false;
   private static boolean errorReported = false;
   private boolean triggerExecuted = false;
   private final BooleanSetting deleteJar = new BooleanSetting("Delete Jar", true);

   public SelfDestruct() {
      super("SelfDestruct", "Deletes the client jar, removes dot-commands and disables all modules", Module.ModuleCategory.MISC);
      this.addSettings(this.deleteJar);
   }

   public static boolean isActive() {
      return active;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (!this.triggerExecuted) {
         this.triggerExecuted = true;
         this.executeSelfDestruct();
      }
   }

   private void executeSelfDestruct() {
      active = true;

      try {
         List<Module> modules = ModuleClass.INSTANCE.getObject();

         for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            if (module != null && module != this) {
               try {
                  if (module.isEnable()) {
                     module.setEnabled(false);
                  }
               } catch (Throwable var6) {
                  reportError("disable module " + module.getName(), var6);
               }
            }
         }
      } catch (Throwable var8) {
         reportError("iterate modules", var8);
      }

      try {
         if (ModuleClass.interfaceModule != null && ModuleClass.interfaceModule.isEnable()) {
            ModuleClass.interfaceModule.setEnabled(false);
         }
      } catch (Throwable var9) {
         reportError("disable hud engine", var9);
      }

      try {
         CommandStorage commands = polar.INSTANCE != null ? polar.INSTANCE.commandStorage : null;
         if (commands != null) {
            commands.destroy();
         }
      } catch (Throwable var5) {
         reportError("destroy commands", var5);
      }

      try {
         MainMenuScreen.forceDisable();
         if (mc.field_1755 instanceof MainMenuScreen) {
            mc.execute(() -> mc.method_1507(new class_442()));
         } else if (mc.field_1755 instanceof MenuPanel || mc.field_1755 instanceof AltManagerScreen) {
            mc.execute(() -> mc.method_1507(null));
         }
      } catch (Throwable var7) {
         reportError("disable main menu", var7);
      }

      this.startJarDeletion();
      mc.execute(() -> {
         try {
            this.setEnabled(false);
         } catch (Throwable var2x) {
            reportError("self disable", var2x);
         }
      });
   }

   private void startJarDeletion() {
      try {
         if (this.deleteJar != null && !this.deleteJar.isState()) {
            System.err.println("[SelfDestruct] jar deletion disabled by setting - keeping the file");
            return;
         }
      } catch (Throwable var2) {
      }

      if (!jarDeleteStarted) {
         jarDeleteStarted = true;
         Thread deleter = new Thread(SelfDestruct::deleteModJar, "Lumenium-SelfDestruct");
         deleter.setDaemon(true);
         deleter.start();
      }
   }

   private static void deleteModJar() {
      try {
         Path jarPath = resolveOwnJar();
         if (jarPath == null) {
            System.err.println("[SelfDestruct] mod jar not found - skipping file deletion");
            return;
         }

         System.err.println("[SelfDestruct] deleting jar: " + jarPath);
         if (tryDelete(jarPath)) {
            System.err.println("[SelfDestruct] jar deleted");
            return;
         }

         Path renamed = jarPath.resolveSibling(jarPath.getFileName().toString() + ".destructed_" + System.currentTimeMillis());

         try {
            Files.move(jarPath, renamed);
            jarPath = renamed;
         } catch (IOException var3) {
            reportError("rename jar", var3);
         }

         if (tryDelete(jarPath)) {
            System.err.println("[SelfDestruct] renamed jar deleted");
            return;
         }

         writeDeletionMarker(jarPath);
         Path doomed = jarPath;
         Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
               Files.deleteIfExists(doomed);
            } catch (IOException var2x) {
            }
         }));
         System.err.println("[SelfDestruct] jar locked - will be deleted on JVM exit");
      } catch (Throwable var4) {
         reportError("delete jar", var4);
      }
   }

   private static boolean tryDelete(Path jarPath) {
      try {
         return Files.deleteIfExists(jarPath);
      } catch (IOException var2) {
         return false;
      }
   }

   private static void writeDeletionMarker(Path jarPath) {
      try {
         Path modsDir = getModsDir();
         if (modsDir != null) {
            Path marker = modsDir.resolve("lumenium_delete.marker");
            Files.write(marker, jarPath.toString().getBytes(StandardCharsets.UTF_8));
         }
      } catch (IOException var3) {
      }
   }

   private static Path resolveOwnJar() {
      try {
         Path codeSource = Paths.get(SelfDestruct.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         if (codeSource != null && Files.isRegularFile(codeSource) && codeSource.toString().toLowerCase(Locale.ROOT).endsWith(".jar")) {
            return codeSource;
         }
      } catch (SecurityException | URISyntaxException | IllegalArgumentException var6) {
      }

      Path modsDir = getModsDir();
      if (modsDir != null && Files.isDirectory(modsDir)) {
         try (Stream<Path> files = Files.list(modsDir)) {
            List<Path> jars = files.filter(p -> {
               String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
               return name.endsWith(".jar") && (name.contains("lumenium") || name.contains("polar") || name.contains("polardlc"));
            }).collect(Collectors.toList());
            return jars.isEmpty() ? null : jars.get(0);
         } catch (IOException var8) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static Path getModsDir() {
      try {
         return FabricLoader.getInstance().getGameDir().resolve("mods");
      } catch (Throwable var3) {
         try {
            return mc.field_1697.toPath().resolve("mods");
         } catch (Throwable var2) {
            return null;
         }
      }
   }

   private static void reportError(String what, Throwable t) {
      if (!errorReported) {
         errorReported = true;
         System.err.println("[SelfDestruct] failed to " + what + ": " + t);
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.isEnable() && !this.triggerExecuted) {
         this.triggerExecuted = true;
         this.executeSelfDestruct();
      }
   }

   @Override
   public void onDisable() {
   }
}
