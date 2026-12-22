package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_2172;
import net.minecraft.class_640;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.utils.chat.ChatUtils;

public class StaffCommand extends Command {
   public StaffCommand() {
      super("staff");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(
                  this.literal("add").then(this.arg("player", StringArgumentType.word()).suggests((context, builder1) -> {
                     for (class_640 entry : mc.method_1562().method_2880()) {
                        String name = entry.method_2966().getName();
                        if (name.toLowerCase().startsWith(builder1.getRemaining().toLowerCase())) {
                           builder1.suggest(name);
                        }
                     }

                     return builder1.buildFuture();
                  }).executes(context -> {
                     String player = (String)context.getArgument("player", String.class);
                     if (!polar.INSTANCE.staffStorage.isStaff(player)) {
                        polar.INSTANCE.staffStorage.add(player);
                        ChatUtils.sendMessage("Player " + player + " added to the staff list!");
                     } else {
                        ChatUtils.sendMessage("Player " + player + " is already in the staff list!");
                     }

                     return 1;
                  }))
               ))
               .then(
                  this.literal("remove")
                     .then(
                        this.arg("player", StringArgumentType.word())
                           .suggests(
                              (context, builder1) -> {
                                 polar.INSTANCE
                                    .staffStorage
                                    .getStaffs()
                                    .stream()
                                    .sorted(String::compareTo)
                                    .filter(name -> name.startsWith(builder1.getRemaining()))
                                    .forEach(builder1::suggest);
                                 return builder1.buildFuture();
                              }
                           )
                           .executes(context -> {
                              String player = (String)context.getArgument("player", String.class);
                              if (polar.INSTANCE.staffStorage.isStaff(player)) {
                                 polar.INSTANCE.staffStorage.remove(player);
                                 ChatUtils.sendMessage("Player " + player + " removed from the staff list!");
                              } else {
                                 ChatUtils.sendMessage("Player " + player + " not found in the staff list!");
                              }

                              return 1;
                           })
                     )
               ))
            .then(this.literal("list").executes(context -> {
               StringBuilder builder1 = new StringBuilder();
               if (polar.INSTANCE.staffStorage.getStaffs().isEmpty()) {
                  ChatUtils.sendMessage("Staff list is empty!");
               } else {
                  for (int i = 0; i < polar.INSTANCE.staffStorage.getStaffs().size(); i++) {
                     builder1.append(polar.INSTANCE.staffStorage.getStaffs().get(i));
                     if (i < polar.INSTANCE.staffStorage.getStaffs().size() - 1) {
                        builder1.append(", ");
                     }
                  }

                  builder1.append(".");
                  ChatUtils.sendMessage("Staff: " + builder1);
               }

               return 1;
            })))
         .then(this.literal("clear").executes(context -> {
            if (!polar.INSTANCE.staffStorage.isEmpty()) {
               polar.INSTANCE.staffStorage.clear();
               ChatUtils.sendMessage("Staff list cleared!");
            } else {
               ChatUtils.sendMessage("Staff list is empty!");
            }

            return 1;
         }));
   }
}
