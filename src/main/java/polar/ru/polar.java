package polar.ru;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.Start;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import polar.ru.api.QClient;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.storages.InitializeStorage;
import polar.ru.api.storages.implement.AccountStorage;
import polar.ru.api.storages.implement.CommandStorage;
import polar.ru.api.storages.implement.ConfigStorage;
import polar.ru.api.storages.implement.DragStorage;
import polar.ru.api.storages.implement.FreeLookStorage;
import polar.ru.api.storages.implement.FriendStorage;
import polar.ru.api.storages.implement.LocalizationStorage;
import polar.ru.api.storages.implement.MacroStorage;
import polar.ru.api.storages.implement.ModuleStorage;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.storages.implement.ServerStorage;
import polar.ru.api.storages.implement.StaffStorage;
import polar.ru.api.storages.implement.ThemeStorage;
import polar.ru.api.storages.implement.WaypointStorage;
import polar.ru.api.utils.client.UserInfo;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.rpc.DiscordManager;
import polar.ru.api.utils.tps.TPSCalc;
import polar.ru.client.modules.Module;
import ru.virtuoz.convert.Convert;

public class polar implements ModInitializer, QClient {
   public static polar INSTANCE;
   public boolean isServer;
   private static double prevTime = 0.0;
   public static double deltaTime = 0.0;
   public InitializeStorage initializer;
   public ModuleStorage moduleStorage;
   public ThemeStorage themeStorage;
   public TPSCalc tpsCalc;
   public ServerStorage serverStorage;
   public RotationStorage rotationStorage;
   public FreeLookStorage freeLookStorage;
   public CommandStorage commandStorage;
   public LocalizationStorage localizationStorage;
   public ConfigStorage configStorage;
   public FriendStorage friendStorage;
   public AccountStorage accountStorage;
   public MacroStorage macroStorage;
   public StaffStorage staffStorage;
   public WaypointStorage waypointStorage;
   public DiscordManager discordManager;
   public UserInfo userInfo = UserInfo.empty();
   public File globalsDir;
   public File configsDir;
   public File abItemsDir;

   public polar() {
      INSTANCE = this;
   }

   @Convert(Convert.ConvertType.ULTRA)
   public void onInitialize() {
      try {
         this.initStorage();
      } catch (Throwable var3) {
         System.err.println("[Lumenium] Init armor: initStorage failed - client degraded to vanilla, game continues: " + var3);
         var3.printStackTrace();
      }

      try {
         WorldRenderEvents.START.register((Start)client -> {
            try {
               double currentTime = GLFW.glfwGetTime();
               deltaTime = currentTime - prevTime;
               prevTime = currentTime;
               deltaTime = mc != null && mc.method_1493() ? 0.0 : Math.min(0.05, deltaTime);
            } catch (Throwable var3x) {
               System.err.println("[Lumenium] Init armor: deltaTime tick failed: " + var3x);
            }
         });
      } catch (Throwable var2) {
         System.err.println("[Lumenium] Init armor: WorldRenderEvents register failed: " + var2);
         var2.printStackTrace();
      }
   }

   @Convert(Convert.ConvertType.ULTRA)
   private void initStorage() {
      this.globalsDir = new File(FabricLoader.getInstance().getGameDir().toFile(), "Lumenium");
      this.configsDir = new File(this.globalsDir, "configs");
      this.abItemsDir = new File(this.globalsDir, "abitems");
      EventInvoker.register(this);
      migrateLegacyPolarDir(new File(FabricLoader.getInstance().getGameDir().toFile(), "polar"), this.globalsDir);
      this.createDirs(this.globalsDir, this.configsDir, this.abItemsDir);
      this.initializer = new InitializeStorage();
      this.initializer.onInitialize();
      Thread var4 = new Thread(() -> {
         try {
            this.discordManager = new DiscordManager().start();
         } catch (Throwable var2x) {
            this.discordManager = null;
            System.err.println("[Lumenium] Discord RPC disabled (init failed on this platform): " + var2x);
            var2x.printStackTrace();
         }
      }, "Lumenium-RPC-Init");
      var4.setDaemon(true);
      var4.start();
   }

   private static void migrateLegacyPolarDir(File legacyDir, File newDir) {
      try {
         if (!legacyDir.isDirectory()) {
            return;
         }

         File newGlobals = new File(newDir, "globals.lc");
         if (newGlobals.isFile() || new File(newDir, "globals.polar").isFile()) {
            return;
         }

         File legacyGlobals = new File(legacyDir, "globals.polar");
         if (!legacyGlobals.isFile()) {
            return;
         }

         copyTree(legacyDir, newDir);
      } catch (Throwable var4) {
      }
   }

   private static void copyTree(File src, File dst) {
      File[] children = src.listFiles();
      if (children != null) {
         dst.mkdirs();

         for (File child : children) {
            String name = child.getName();
            String targetName = name.endsWith(".polar") ? name.substring(0, name.length() - ".polar".length()) + ".lc" : name;
            File target = new File(dst, targetName);
            if (child.isDirectory()) {
               copyTree(child, target);
            } else {
               try {
                  Files.copy(child.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
               } catch (Exception var11) {
               }
            }
         }
      }
   }

   private void createDirs(File... file) {
      for (File f : file) {
         f.mkdirs();
      }
   }

   public void closeMinecraft() {
      try {
         this.configStorage.saveConfig(this.configStorage.currentConfig);
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      if (this.discordManager != null) {
         this.discordManager.stopRPC();
      }
   }

   public static Draggable draggable(Module module, String name, float x, float y) {
      DragStorage.draggables.put(name, new Draggable(module, name, x, y));
      return DragStorage.draggables.get(name);
   }

   public void setUserInfo(UserInfo userInfo) {
      this.userInfo = userInfo == null ? UserInfo.empty() : userInfo;
   }

   public UserInfo getUserInfo() {
      return this.userInfo;
   }
}
