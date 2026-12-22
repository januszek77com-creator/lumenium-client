package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_1074;
import net.minecraft.class_2172;
import polar.ru.polar;
import polar.ru.api.commands.Command;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.cmd.waypoint.Waypoint;

public class GPSCommand extends Command {
   public GPSCommand() {
      super("gps");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      ((LiteralArgumentBuilder)builder.then(
            this.arg("X", IntegerArgumentType.integer()).then(this.arg("Z", IntegerArgumentType.integer()).executes(context -> {
               int x = (Integer)context.getArgument("X", Integer.class);
               int z = (Integer)context.getArgument("Z", Integer.class);
               Waypoint waypoint = new Waypoint(x, z);
               polar.INSTANCE.waypointStorage.set(waypoint);
               ChatUtils.sendMessage(class_1074.method_4662("Marker placed: ", new Object[]{x, z}));
               return 1;
            }))
         ))
         .then(this.literal("remove").executes(context -> {
            if (!polar.INSTANCE.waypointStorage.isEmpty()) {
               polar.INSTANCE.waypointStorage.clear();
               ChatUtils.sendMessage(class_1074.method_4662("Marker removed!", new Object[0]));
            } else {
               ChatUtils.sendMessage(class_1074.method_4662("No marker", new Object[0]));
            }

            return 1;
         }));
   }
}
