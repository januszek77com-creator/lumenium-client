package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_2172;
import net.minecraft.class_640;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.utils.chat.ChatUtils;

public class FriendCommand extends Command {
   public FriendCommand() {
      super("friend");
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
                     if (!polar.INSTANCE.friendStorage.isFriend(player)) {
                        polar.INSTANCE.friendStorage.add(player);
                        ChatUtils.sendMessage("Player " + player + " added to friends!");
                     } else {
                        ChatUtils.sendMessage("Player " + player + " is already in the friends list!");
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
                                    .friendStorage
                                    .getFriends()
                                    .stream()
                                    .sorted(String::compareTo)
                                    .filter(name -> name.startsWith(builder1.getRemaining()))
                                    .forEach(builder1::suggest);
                                 return builder1.buildFuture();
                              }
                           )
                           .executes(context -> {
                              String player = (String)context.getArgument("player", String.class);
                              if (polar.INSTANCE.friendStorage.isFriend(player)) {
                                 polar.INSTANCE.friendStorage.remove(player);
                                 ChatUtils.sendMessage("Player " + player + " removed from friends!");
                              } else {
                                 ChatUtils.sendMessage("Player " + player + " not found in the friends list!");
                              }

                              return 1;
                           })
                     )
               ))
            .then(this.literal("list").executes(context -> {
               if (polar.INSTANCE.friendStorage.getFriends().isEmpty()) {
                  ChatUtils.sendMessage("Friends list is empty!");
               } else {
                  StringBuilder builder1 = new StringBuilder();

                  for (int i = 0; i < polar.INSTANCE.friendStorage.getFriends().size(); i++) {
                     builder1.append(polar.INSTANCE.friendStorage.getFriends().get(i));
                     if (i < polar.INSTANCE.friendStorage.getFriends().size() - 1) {
                        builder1.append(", ");
                     }
                  }

                  ChatUtils.sendMessage("Friends: " + builder1);
               }

               return 1;
            })))
         .then(this.literal("clear").executes(context -> {
            if (!polar.INSTANCE.friendStorage.isEmpty()) {
               polar.INSTANCE.friendStorage.clear();
               ChatUtils.sendMessage("Friends list cleared!");
            } else {
               ChatUtils.sendMessage("Friends list is empty!");
            }

            return 1;
         }));
   }
}
