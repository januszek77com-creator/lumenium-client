package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.io.File;
import java.util.Arrays;
import net.minecraft.class_2172;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.Module;

public class ConfigCommand extends Command {
   public ConfigCommand() {
      this("config");
   }

   public ConfigCommand(String command) {
      super(command);
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(
                     this.literal("reset").executes(context -> {
                        int disabled = 0;
                        ObjectListIterator var2 = ModuleClass.INSTANCE.getObject().iterator();

                        while (var2.hasNext()) {
                           Module module = (Module)var2.next();
                           if (module.isEnable()) {
                              module.setEnabled(false);
                              disabled++;
                           }
                        }

                        ChatUtils.sendMessage("Modules disabled: " + disabled);
                        return 1;
                     })
                  ))
                  .then(
                     this.literal("save")
                        .then(
                           this.arg("config", StringArgumentType.word())
                              .suggests(
                                 (context, builder1) -> {
                                    if (polar.INSTANCE.configsDir.exists() && polar.INSTANCE.configsDir.isDirectory()) {
                                       Arrays.stream(polar.INSTANCE.configStorage.listConfigFiles())
                                          .map(File::getName)
                                          .map(ConfigCommand::withoutExtension)
                                          .forEach(builder1::suggest);
                                    }

                                    return builder1.buildFuture();
                                 }
                              )
                              .executes(context -> {
                                 String config = (String)context.getArgument("config", String.class);

                                 try {
                                    polar.INSTANCE.configStorage.saveConfig(config);
                                    ChatUtils.sendMessage("Config " + config + " was saved successfully!");
                                 } catch (Exception var3) {
                                    ChatUtils.sendMessage("Error saving config " + config + "!");
                                    var3.printStackTrace();
                                 }

                                 return 1;
                              })
                        )
                  ))
               .then(this.literal("load").then(this.arg("config", StringArgumentType.word()).suggests((context, builder1) -> {
                  if (polar.INSTANCE.configsDir.exists() && polar.INSTANCE.configsDir.isDirectory()) {
                     Arrays.stream(polar.INSTANCE.configStorage.listConfigFiles())
                        .map(File::getName)
                        .map(ConfigCommand::withoutExtension)
                        .forEach(builder1::suggest);
                  }

                  return builder1.buildFuture();
               }).executes(context -> {
                  String config = (String)context.getArgument("config", String.class);

                  try {
                     polar.INSTANCE.configStorage.loadConfig(config);
                     ChatUtils.sendMessage("Config " + config + " was loaded successfully!");
                  } catch (Exception var3) {
                     ChatUtils.sendMessage("Error loading config " + config + "!");
                     var3.printStackTrace();
                  }

                  return 1;
               }))))
            .then(this.literal("list").executes(context -> {
               File[] files = polar.INSTANCE.configStorage.listConfigFiles();
               if (files.length == 0) {
                  ChatUtils.sendMessage("Configs list is empty!");
               } else {
                  StringBuilder builder1 = new StringBuilder();

                  for (int i = 0; i < files.length; i++) {
                     String fileName = withoutExtension(files[i].getName());
                     builder1.append(fileName);
                     if (i < files.length - 1) {
                        builder1.append(", ");
                     }
                  }

                  ChatUtils.sendMessage("Configs: " + builder1);
               }

               return 1;
            })))
         .then(this.literal("dir").executes(context -> {
            try {
               File configsDir = new File(polar.INSTANCE.globalsDir, "configs");
               if (!configsDir.exists()) {
                  configsDir.mkdirs();
               }

               new ProcessBuilder("explorer.exe", configsDir.getAbsolutePath()).start();
               ChatUtils.sendMessage("Configs folder opened!");
            } catch (Exception var21) {
               ChatUtils.sendMessage("Error opening the configs folder!");
               var21.printStackTrace();
            }

            return 1;
         }));
   }

   private static String withoutExtension(String name) {
      return name.replaceFirst("(?i)\\.(polar|cfg)$", "");
   }
}
