package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.lang.reflect.Field;
import net.minecraft.class_2172;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.cmd.macro.Macro;
import polar.ru.client.modules.settings.implement.BindSetting;

public class MacroCommand extends Command {
   public MacroCommand() {
      super("macro");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(
                  this.literal("add")
                     .then(this.arg("name", StringArgumentType.word()).then(this.arg("bind", StringArgumentType.word()).suggests((context, builder1) -> {
                        for (Field field : GLFW.class.getDeclaredFields()) {
                           String name = field.getName();
                           if (name.startsWith("GLFW_KEY_")) {
                              String bind = name.replace("GLFW_KEY_", "");
                              if (bind.startsWith(builder1.getRemaining())) {
                                 builder1.suggest(bind);
                              }
                           }
                        }

                        if ("NONE".startsWith(builder1.getRemaining().toUpperCase())) {
                           builder1.suggest("NONE");
                        }

                        return builder1.buildFuture();
                     }).then(this.arg("command", StringArgumentType.greedyString()).executes(context -> {
                        String name = (String)context.getArgument("name", String.class);
                        String bind = ((String)context.getArgument("bind", String.class)).toUpperCase();
                        String command = (String)context.getArgument("command", String.class);
                        if (polar.INSTANCE.macroStorage.getMacro(name) != null) {
                           ChatUtils.sendMessage("Macro " + name + " already exists!");
                           return 1;
                        }

                        try {
                           int key = "NONE".equals(bind) ? -1 : GLFW.class.getField("GLFW_KEY_" + bind).getInt(null);
                           polar.INSTANCE.macroStorage.add(new Macro(name, command, new BindSetting("bind", key)));
                           ChatUtils.sendMessage("Macro " + name + " has been added!");
                        } catch (Exception var51) {
                           ChatUtils.sendMessage("Invalid bind: " + bind);
                        }

                        return 1;
                     }))))
               ))
               .then(this.literal("remove").then(this.arg("name", StringArgumentType.word()).suggests((context, builder1) -> {
                  polar.INSTANCE.macroStorage.getNames().stream().filter(name -> name.startsWith(builder1.getRemaining())).forEach(builder1::suggest);
                  return builder1.buildFuture();
               }).executes(context -> {
                  String name = (String)context.getArgument("name", String.class);
                  if (polar.INSTANCE.macroStorage.isEmpty()) {
                     ChatUtils.sendMessage("Macros list is empty!");
                     return 1;
                  } else {
                     Macro macro = polar.INSTANCE.macroStorage.getMacro(name);
                     if (macro == null) {
                        ChatUtils.sendMessage("Macro " + name + " not found!");
                        return 1;
                     } else {
                        polar.INSTANCE.macroStorage.remove(macro);
                        ChatUtils.sendMessage("Macro " + name + " has been removed!");
                        return 1;
                     }
                  }
               }))))
            .then(this.literal("list").executes(context -> {
               StringBuilder builder1 = new StringBuilder();
               if (polar.INSTANCE.macroStorage.getNames().isEmpty()) {
                  ChatUtils.sendMessage("Macros list is empty!");
               } else {
                  for (int i = 0; i < polar.INSTANCE.macroStorage.getNames().size(); i++) {
                     builder1.append(polar.INSTANCE.macroStorage.getNames().get(i));
                     if (i < polar.INSTANCE.macroStorage.getNames().size() - 1) {
                        builder1.append(", ");
                     }
                  }

                  builder1.append(".");
                  ChatUtils.sendMessage("Macros: " + builder1);
               }

               return 1;
            })))
         .then(this.literal("clear").executes(context -> {
            if (!polar.INSTANCE.macroStorage.isEmpty()) {
               polar.INSTANCE.macroStorage.clear();
               ChatUtils.sendMessage("All macros have been deleted!");
            } else {
               ChatUtils.sendMessage("Macros list is empty!");
            }

            return 1;
         }));
   }
}
