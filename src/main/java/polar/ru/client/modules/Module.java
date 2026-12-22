package polar.ru.client.modules;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.notification.NotificationManager;
import polar.ru.client.modules.settings.Setting;

public abstract class Module implements QClient {
   private String name;
   private String description;
   private int key;
   private Module.ModuleCategory category;
   private boolean isOpen;
   private boolean enable;
   private final List<Setting> settings = new ArrayList<>();
   private final AnimationUtils animka = new AnimationUtils(60.0F, 11.0F, Easings.LINEAR);
   private final AnimationUtils arrayAnimka = new AnimationUtils(0.0F, 11.0F, Easings.LINEAR);

   public Module(String name, String description, Module.ModuleCategory category) {
      this.name = name;
      this.description = description;
      this.category = category;
      this.key = -1;
   }

   public Module(String name, Module.ModuleCategory category) {
      this.name = name;
      this.description = "NULLABLE";
      this.category = category;
      this.key = -1;
   }

   public void onEnable() {
      this.enable = true;
      EventInvoker.register(this);
      this.animka.update(1.0F);
      NotificationManager.push(NameSwap.of(this.name), this.category.getIcons(), true);
   }

   public void onDisable() {
      this.enable = false;
      EventInvoker.unregister(this);
      this.animka.update(0.0F);
      NotificationManager.push(NameSwap.of(this.name), this.category.getIcons(), false);
   }

   public void toggle() {
      this.enable = !this.enable;
      if (this.enable) {
         this.onEnable();
      } else {
         this.onDisable();
      }
   }

   public void setEnabled(boolean state) {
      boolean lastState = this.enable;
      this.enable = state;

      try {
         if (state) {
            this.onEnable();
         } else if (lastState) {
            this.onDisable();
         }
      } catch (Exception var4) {
         this.enable = false;
         this.onDisable();
      }
   }

   public void addSettings(Setting... settings) {
      if (settings != null && settings.length != 0) {
         Arrays.stream(settings).filter(Objects::nonNull).forEach(this.settings::add);
      }
   }

   public String getDisplayName() {
      return NameSwap.of(this.name);
   }

   public String getDisplayDescription() {
      if (this.description != null
         && !this.description.isBlank()
         && !"NULLABLE".equalsIgnoreCase(this.description)
         && !"desc".equalsIgnoreCase(this.description)) {
         return polar.INSTANCE.localizationStorage == null ? this.description : polar.INSTANCE.localizationStorage.translateModuleDescription(this.description);
      } else {
         return "";
      }
   }

   public String getName() {
      return this.name;
   }

   public String getDescription() {
      return this.description;
   }

   public int getKey() {
      return this.key;
   }

   public Module.ModuleCategory getCategory() {
      return this.category;
   }

   public boolean isOpen() {
      return this.isOpen;
   }

   public boolean isEnable() {
      return this.enable;
   }

   public List<Setting> getSettings() {
      return this.settings;
   }

   public AnimationUtils getAnimka() {
      return this.animka;
   }

   public AnimationUtils getArrayAnimka() {
      return this.arrayAnimka;
   }

   public void setName(String name) {
      this.name = name;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public void setKey(int key) {
      this.key = key;
   }

   public void setCategory(Module.ModuleCategory category) {
      this.category = category;
   }

   public void setOpen(boolean isOpen) {
      this.isOpen = isOpen;
   }

   public void setEnable(boolean enable) {
      this.enable = enable;
   }

   public enum ModuleCategory {
      COMBAT("Combat", "B"),
      MOVEMENT("Movement", "C"),
      RENDER("Visuals", "D"),
      MISC("Util", "E"),
      PLAYER("Player", "A"),
      AI_ASSISTANT("Ai Asystent", "m"),
      HUD("Hud", "G");

      private final String name;
      private final String icons;

      ModuleCategory(final String name, final String icons) {
         this.name = name;
         this.icons = icons;
      }

      public String getName() {
         return this.name;
      }

      public String getIcons() {
         return this.icons;
      }
   }
}
