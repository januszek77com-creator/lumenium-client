package polar.ru.api.storages.implement;

import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2172;
import net.minecraft.class_310;
import net.minecraft.class_637;
import polar.ru.api.commands.Command;
import polar.ru.api.commands.impl.AltCommand;
import polar.ru.api.commands.impl.BindCommand;
import polar.ru.api.commands.impl.ConfigCommand;
import polar.ru.api.commands.impl.FriendCommand;
import polar.ru.api.commands.impl.GPSCommand;
import polar.ru.api.commands.impl.MacroCommand;
import polar.ru.api.commands.impl.NeuroCommand;
import polar.ru.api.commands.impl.StaffCommand;
import polar.ru.api.commands.impl.VClipCommand;

public class CommandStorage {
   private CommandDispatcher<class_2172> dispatcher = new CommandDispatcher();
   private final List<Command> commands = new ArrayList<>();
   private String prefix = ".";
   private boolean destroyed = false;

   public CommandStorage() {
      this.registry();
   }

   public void destroy() {
      this.dispatcher = new CommandDispatcher();
      this.commands.clear();
      this.destroyed = true;
   }

   public boolean isDestroyed() {
      return this.destroyed;
   }

   private void registry() {
      this.addCommands(
         new FriendCommand(),
         new AltCommand(),
         new ConfigCommand(),
         new ConfigCommand("cfg"),
         new MacroCommand(),
         new GPSCommand(),
         new BindCommand(),
         new StaffCommand(),
         new VClipCommand(),
         new NeuroCommand()
      );
   }

   public class_2172 getSource() {
      return new class_637(null, class_310.method_1551());
   }

   private void addCommands(Command... command) {
      for (Command cmd : command) {
         cmd.register(this.dispatcher);
         this.commands.add(cmd);
      }
   }

   public CommandDispatcher<class_2172> getDispatcher() {
      return this.dispatcher;
   }

   public List<Command> getCommands() {
      return this.commands;
   }

   public String getPrefix() {
      return this.prefix;
   }

   public void setPrefix(String prefix) {
      this.prefix = prefix;
   }
}
