package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_2172;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.ui.AltManagerScreen;

public class AltCommand extends Command {
   public AltCommand() {
      super("alt");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      builder.executes(context -> {
         mc.method_63588(() -> mc.method_1507(new AltManagerScreen(null)));
         return 1;
      });
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.then(
                  this.literal("add").then(this.arg("name", StringArgumentType.word()).executes(context -> {
                     String name = (String)context.getArgument("name", String.class);
                     polar.INSTANCE.accountStorage.add(name);
                     ChatUtils.sendMessage("Account " + name + " added to the alt manager!");
                     return 1;
                  }))
               ))
               .then(this.literal("remove").then(this.arg("name", StringArgumentType.word()).executes(context -> {
                  String name = (String)context.getArgument("name", String.class);
                  if (polar.INSTANCE.accountStorage.isAccount(name)) {
                     polar.INSTANCE.accountStorage.remove(name);
                     ChatUtils.sendMessage("Account " + name + " removed from the alt manager!");
                  } else {
                     ChatUtils.sendMessage("Account " + name + " is not in the alt manager!");
                  }

                  return 1;
               }))))
            .then(this.literal("list").executes(context -> {
               if (polar.INSTANCE.accountStorage.getAccounts().isEmpty()) {
                  ChatUtils.sendMessage("The alt manager list is empty!");
               } else {
                  StringBuilder list = new StringBuilder("Accounts: ");

                  for (int i = 0; i < polar.INSTANCE.accountStorage.getAccounts().size(); i++) {
                     list.append(polar.INSTANCE.accountStorage.getAccounts().get(i));
                     if (i < polar.INSTANCE.accountStorage.getAccounts().size() - 1) {
                        list.append(", ");
                     }
                  }

                  ChatUtils.sendMessage(list.toString());
               }

               return 1;
            })))
         .then(this.literal("select").then(this.arg("name", StringArgumentType.word()).executes(context -> {
            String name = (String)context.getArgument("name", String.class);
            if (polar.INSTANCE.accountStorage.isAccount(name)) {
               polar.INSTANCE.accountStorage.select(name);
               ChatUtils.sendMessage("Selected account " + name + "! Open the alt manager (RALT) to switch session.");
            } else {
               ChatUtils.sendMessage("Account " + name + " is not in the alt manager!");
            }

            return 1;
         })));
   }
}
