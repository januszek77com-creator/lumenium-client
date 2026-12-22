package polar.ru.api.storages.implement;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_124;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.api.utils.cmd.macro.Macro;
import ru.virtuoz.convert.Convert;

public class MacroStorage implements QClient {
   private final List<Macro> macros = new ArrayList<>();
   private final List<String> names = new ArrayList<>();

   public MacroStorage() {
      EventInvoker.register(this);
   }

   @Convert(Convert.ConvertType.ULTRA)
   public void add(Macro macro) {
      if (macro != null && macro.getName() != null && !macro.getName().isBlank() && this.getMacro(macro.getName()) == null) {
         this.macros.add(macro);
         this.names.add(macro.getName());
         this.save();
      }
   }

   public void remove(Macro macro) {
      if (macro != null) {
         this.macros.remove(macro);
         this.names.remove(macro.getName());
         this.save();
      }
   }

   public void clear() {
      if (!this.macros.isEmpty()) {
         this.macros.clear();
      }

      if (!this.names.isEmpty()) {
         this.names.clear();
      }

      this.save();
   }

   private void save() {
      try {
         polar.INSTANCE.configStorage.saveGlobals();
      } catch (Exception var2) {
      }
   }

   public boolean isEmpty() {
      return this.macros.isEmpty();
   }

   public Macro getMacro(String name) {
      for (Macro macro : this.macros) {
         if (macro.getName().equalsIgnoreCase(name)) {
            return macro;
         }
      }

      return null;
   }

   @EventLink
   public void onKey(EventBinding e) {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null && mc.field_1724.field_3944 != null && !this.macros.isEmpty()) {
         for (Macro macro : this.macros) {
            if (macro != null && macro.getBind() != null && macro.getBind().getKey() == e.getKey()) {
               this.executeMacro(macro);
            }
         }
      }
   }

   private void executeMacro(Macro macro) {
      String command = macro.getCommand();
      if (command != null && !command.isBlank()) {
         if (command.startsWith("/")) {
            mc.field_1724.field_3944.method_45730(command.substring(1));
         } else {
            String prefix = polar.INSTANCE.commandStorage.getPrefix();
            if (prefix != null && !prefix.isEmpty() && !polar.INSTANCE.commandStorage.isDestroyed() && command.startsWith(prefix)) {
               try {
                  polar.INSTANCE.commandStorage.getDispatcher().execute(command.substring(prefix.length()), polar.INSTANCE.commandStorage.getSource());
               } catch (CommandSyntaxException var5) {
                  ChatUtils.sendMessage(class_124.field_1061 + "Macro usage error " + macro.getName() + "!");
               }
            } else {
               mc.field_1724.field_3944.method_45729(command);
            }
         }
      }
   }

   public List<Macro> getMacros() {
      return this.macros;
   }

   public List<String> getNames() {
      return this.names;
   }
}
