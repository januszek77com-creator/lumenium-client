package polar.ru.api.commands.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.class_2172;
import polar.ru.api.commands.Command;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.impl.combat.Aura;

public class NeuroCommand extends Command {
   public NeuroCommand() {
      super("neuro");
   }

   @Override
   public void execute(LiteralArgumentBuilder<class_2172> builder) {
      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)builder.executes(context -> {
         this.status();
         return 1;
      })).then(this.literal("recode").executes(context -> {
         Aura aura = this.aura();
         aura.getDataSystem().startRecording();
         aura.rotationType.set("NoRotate");
         if (RotationStorage.instance != null) {
            RotationStorage.instance.stopRotation();
         }

         ChatUtils.sendMessage("Neuro: recording started in NoRotate mode. Each hit is one sample.");
         return 1;
      }))).then(this.literal("stop").then(this.arg("name", StringArgumentType.greedyString()).executes(context -> {
         this.stop((String)context.getArgument("name", String.class));
         return 1;
      })))).then(this.literal("load").then(this.arg("name", StringArgumentType.word()).suggests((context, suggestions) -> {
         this.aura().getDataSystem().getPatternNames().forEach(suggestions::suggest);
         return suggestions.buildFuture();
      }).executes(context -> {
         this.load((String)context.getArgument("name", String.class));
         return 1;
      })))).then(this.literal("list").executes(context -> {
         ChatUtils.sendMessage("Neuro profiles: " + String.join(", ", this.aura().getDataSystem().getPatternNames()));
         return 1;
      }));
   }

   private void stop(String name) {
      Aura aura = this.aura();
      if (!aura.getDataSystem().isRecording()) {
         ChatUtils.sendMessage("Neuro: recording not started.");
      } else if (!aura.getDataSystem().savePatterns(name)) {
         ChatUtils.sendMessage("Neuro: could not save — specify a name and make at least one hit.");
      } else {
         aura.getDataSystem().stopRecording();
         ChatUtils.sendMessage("Neuro: saved «" + name + "», samples: " + aura.getDataSystem().getPatternCount());
      }
   }

   private void load(String name) {
      Aura aura = this.aura();
      if (!aura.getDataSystem().loadPatterns(name)) {
         ChatUtils.sendMessage("Neuro: profile not found or corrupted.");
      } else {
         aura.getDataSystem().setRecording(false);
         aura.getDataSystem().setUsingNeuro(true);
         aura.rotationType.set("Neuro");
         ChatUtils.sendMessage("Neuro: loaded «" + name + "», samples: " + aura.getDataSystem().getPatternCount());
      }
   }

   private void status() {
      ChatUtils.sendMessage(this.aura().getDataSystem().getStatusString());
   }

   private Aura aura() {
      return ModuleClass.aura;
   }
}
