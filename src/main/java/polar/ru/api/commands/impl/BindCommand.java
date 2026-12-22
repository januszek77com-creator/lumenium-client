package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_2172;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.Module;

public class BindCommand extends Command {
   public BindCommand() {
      super("bind");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      builder.then(
         this.literal("add")
            .then(
               this.arg("module", StringArgumentType.word())
                  .suggests(
                     (context, suggestionsBuilder) -> {
                        String remaining = suggestionsBuilder.getRemaining().toLowerCase();
                        ModuleClass.INSTANCE
                           .getObject()
                           .stream()
                           .map(Module::getName)
                           .filter(name -> name.toLowerCase().startsWith(remaining))
                           .forEach(suggestionsBuilder::suggest);
                        return suggestionsBuilder.buildFuture();
                     }
                  )
                  .then(this.arg("key", StringArgumentType.word()).suggests((context, suggestionsBuilder) -> {
                     String remaining = suggestionsBuilder.getRemaining().toUpperCase();

                     for (Field field : GLFW.class.getDeclaredFields()) {
                        String fieldName = field.getName();
                        if (fieldName.startsWith("GLFW_KEY_")) {
                           String keyName = fieldName.replace("GLFW_KEY_", "");
                           if (keyName.startsWith(remaining)) {
                              suggestionsBuilder.suggest(keyName);
                           }
                        }
                     }

                     if ("NONE".startsWith(remaining)) {
                        suggestionsBuilder.suggest("NONE");
                     }

                     return suggestionsBuilder.buildFuture();
                  }).executes(ctx -> {
                     String moduleName = (String)ctx.getArgument("module", String.class);
                     Optional<Module> optionalModule = this.findModuleByName(moduleName);
                     if (optionalModule.isEmpty()) {
                        ChatUtils.sendMessage("Module " + moduleName + " not found");
                        return 1;
                     }

                     Module module = optionalModule.get();
                     String keyName = ((String)ctx.getArgument("key", String.class)).toUpperCase();
                     int keyCode = this.getKeyCode(keyName);
                     if (keyCode == -1) {
                        ChatUtils.sendMessage("Key " + keyName + " not found");
                     } else {
                        module.setKey(keyCode);
                        ChatUtils.sendMessage("Module " + module.getName() + " bound to key " + keyName);
                        this.saveConfig();
                     }

                     return 1;
                  }))
            )
      );
      builder.then(this.literal("remove").then(this.arg("module", StringArgumentType.word()).executes(ctx -> {
         String moduleName = (String)ctx.getArgument("module", String.class);
         Optional<Module> optionalModule = this.findModuleByName(moduleName);
         if (optionalModule.isEmpty()) {
            ChatUtils.sendMessage("Module " + moduleName + " not found");
            return 1;
         } else {
            Module module = optionalModule.get();
            module.setKey(-1);
            ChatUtils.sendMessage("Keybind for module " + module.getName() + " removed");
            return 1;
         }
      })));
      builder.then(this.literal("clear").executes(ctx -> {
         ModuleClass.INSTANCE.getObject().forEach(module -> module.setKey(-1));
         ChatUtils.sendMessage("All keybinds removed");
         return 1;
      }));
      builder.then(this.literal("list").executes(ctx -> {
         List<Module> boundModules = ModuleClass.INSTANCE.getObject().stream().filter(m -> m.getKey() != -1).toList();
         if (boundModules.isEmpty()) {
            ChatUtils.sendMessage("No modules with binds");
            return 1;
         }

         for (Module module : boundModules) {
            String keyName = this.getKeyName(module.getKey());
            ChatUtils.sendMessage("Module: " + module.getName() + " -> " + keyName);
         }

         return 1;
      }));
   }

   private Optional<Module> findModuleByName(String moduleName) {
      return ModuleClass.INSTANCE.getObject().stream().filter(module -> module.getName().equalsIgnoreCase(moduleName)).findFirst();
   }

   private int getKeyCode(String keyName) {
      if ("NONE".equalsIgnoreCase(keyName)) {
         return -1;
      }

      try {
         return GLFW.class.getField("GLFW_KEY_" + keyName).getInt(null);
      } catch (NoSuchFieldException | IllegalAccessException var3) {
         return -1;
      }
   }

   private String getKeyName(int keyCode) {
      for (Field field : GLFW.class.getDeclaredFields()) {
         String fieldName = field.getName();
         if (fieldName.startsWith("GLFW_KEY_")) {
            try {
               if (field.getInt(null) == keyCode) {
                  return fieldName.replace("GLFW_KEY_", "");
               }
            } catch (IllegalAccessException var8) {
            }
         }
      }

      return "UNKNOWN";
   }

   private void saveConfig() {
      try {
         polar.INSTANCE.configStorage.saveConfig(polar.INSTANCE.configStorage.currentConfig);
      } catch (Exception var2) {
      }
   }
}
