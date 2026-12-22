package polar.ru.api.storages.implement;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import polar.ru.polar;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.cmd.macro.Macro;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.namespaced.FileUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.ElytraTarget;
import polar.ru.client.modules.impl.hud.HudElementModule;
import polar.ru.client.modules.impl.render.Interface;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;
import polar.ru.client.modules.impl.render.base.implement.WaterMark;
import polar.ru.client.modules.settings.Setting;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;
import polar.ru.client.ui.MainMenuScreen;
import ru.virtuoz.convert.Convert;

public class ConfigStorage {
   public String currentConfig = "default";
   private final String extension = ".lc";
   private boolean fwBoostMigrated = false;

   public ConfigStorage() {
      this.loadAll();
      Runtime.getRuntime().addShutdownHook(new Thread(this::saveAll));
   }

   private void loadAll() {
      try {
         this.loadGlobals();
         this.loadConfig(this.currentConfig);
         this.migrateFireworkBoostDefault();
      } catch (Exception var2) {
         var2.printStackTrace(System.err);
      }
   }

   private void migrateFireworkBoostDefault() {
      try {
         if (this.fwBoostMigrated) {
            return;
         }

         this.fwBoostMigrated = true;
         ElytraTarget elytraTarget = ElytraTarget.INSTANCE;
         if (elytraTarget != null && elytraTarget.fireworkBoost != null && !elytraTarget.fireworkBoost.isState()) {
            elytraTarget.fireworkBoost.setState(true);
         }

         this.saveGlobals();
      } catch (Exception var2) {
         var2.printStackTrace(System.err);
      }
   }

   @Convert(Convert.ConvertType.ULTRA)
   private void saveAll() {
      try {
         this.saveGlobals();
      } catch (Exception var2) {
         var2.printStackTrace(System.err);
      }
   }

   @Convert(Convert.ConvertType.ULTRA)
   public void saveConfig(String config) throws Exception {
      ensureConfigName(config);
      if (!polar.INSTANCE.configsDir.exists() && !polar.INSTANCE.configsDir.mkdirs()) {
         throw new IOException("Unable to create configs directory");
      }

      File file = new File(polar.INSTANCE.configsDir, config + ".lc");
      JsonObject object = this.buildConfigObject(config);

      try (Writer writer = new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8)) {
         writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(object));
      }

      this.currentConfig = config;
      this.saveGlobals();
   }

   public void loadConfig(String config) throws Exception {
      ensureConfigName(config);
      File file = this.findConfigFile(config);
      if (file != null) {
         JsonObject object;
         try (
            InputStream stream = Files.newInputStream(file.toPath());
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
         ) {
            object = JsonParser.parseReader(reader).getAsJsonObject();
         }

         this.applyConfigObject(object);
         this.currentConfig = config;
         this.saveGlobals();
      }
   }

   public JsonObject buildConfigObject(String config) {
      JsonObject object = new JsonObject();
      object.add("config", new JsonPrimitive(config));
      object.add("theme", new JsonPrimitive(polar.INSTANCE.themeStorage.getThemes().name()));
      object.add("language", new JsonPrimitive(polar.INSTANCE.localizationStorage.getLanguage().name()));
      object.add("modules", this.serializeModules());
      object.add("draggables", this.serializeDraggables());
      object.add("hud", this.serializeHudState());
      return object;
   }

   public String exportCurrentConfigJson(String config) {
      return new GsonBuilder().create().toJson(this.buildConfigObject(config));
   }

   public void applyConfigJson(String json) throws Exception {
      JsonObject object = JsonParser.parseString(json).getAsJsonObject();
      this.applyConfigObject(object);
      this.saveGlobals();
   }

   private void applyConfigObject(JsonObject object) throws Exception {
      if (object.has("theme")) {
         String themeName = object.get("theme").getAsString();

         for (ThemeStorage.Themes theme : ThemeStorage.Themes.values()) {
            if (theme.name().equals(themeName)) {
               polar.INSTANCE.themeStorage.setThemes(theme);
               break;
            }
         }
      }

      if (object.has("language")) {
         try {
            polar.INSTANCE.localizationStorage.setLanguage(LocalizationStorage.Language.valueOf(object.get("language").getAsString()));
         } catch (Exception var7) {
         }
      }

      if (object.has("modules")) {
         this.deserializeModules(object.get("modules").getAsJsonObject());
      }

      if (object.has("draggables")) {
         this.deserializeDraggables(object.get("draggables").getAsJsonObject());
      }

      if (object.has("hud")) {
         this.deserializeHudState(object.get("hud").getAsJsonObject());
      }
   }

   public File[] listConfigFiles() {
      File[] files = polar.INSTANCE.configsDir.listFiles((dir, name) -> {
         String lower = name.toLowerCase(Locale.ROOT);
         return lower.endsWith(".lc") || lower.endsWith(".polar") || lower.endsWith(".cfg");
      });
      return files == null ? new File[0] : files;
   }

   private File findConfigFile(String config) {
      File lcFile = new File(polar.INSTANCE.configsDir, config + ".lc");
      if (lcFile.isFile()) {
         return lcFile;
      }

      File polarFile = new File(polar.INSTANCE.configsDir, config + ".polar");
      if (polarFile.isFile()) {
         return polarFile;
      }

      File cfgFile = new File(polar.INSTANCE.configsDir, config + ".cfg");
      return cfgFile.isFile() ? cfgFile : null;
   }

   private static void ensureConfigName(String config) throws IOException {
      if (config == null || config.isBlank() || config.contains("..") || config.indexOf(47) >= 0 || config.indexOf(92) >= 0) {
         throw new IOException("Invalid config name");
      }
   }

   @Convert(Convert.ConvertType.ULTRA)
   public void saveGlobals() throws Exception {
      File file = new File(polar.INSTANCE.globalsDir, "globals.lc");
      JsonObject object = new JsonObject();
      object.add("config", new JsonPrimitive(this.currentConfig));
      object.add("theme", new JsonPrimitive(polar.INSTANCE.themeStorage.getThemes().name()));
      object.add("language", new JsonPrimitive(polar.INSTANCE.localizationStorage.getLanguage().name()));
      JsonArray friendsArray = new JsonArray();
      polar.INSTANCE.friendStorage.getFriends().forEach(friendsArray::add);
      object.add("friends", friendsArray);
      JsonArray accountsArray = new JsonArray();
      polar.INSTANCE.accountStorage.getAccounts().forEach(accountsArray::add);
      object.add("accounts", accountsArray);
      object.add("selectedAccount", new JsonPrimitive(polar.INSTANCE.accountStorage.getSelected()));
      object.add("mainMenuBackground", new JsonPrimitive(MainMenuScreen.getMainMenuTheme()));
      object.add("mainMenuColor", new JsonPrimitive(MainMenuScreen.getMainMenuColor()));
      object.add("fwBoostMigrated", new JsonPrimitive(this.fwBoostMigrated));
      JsonArray staffsArray = new JsonArray();
      polar.INSTANCE.staffStorage.getStaffs().forEach(staffsArray::add);
      object.add("staffs", staffsArray);
      JsonArray macrosArray = new JsonArray();
      polar.INSTANCE.macroStorage.getMacros().forEach(macro -> {
         JsonObject macroObject = new JsonObject();
         macroObject.addProperty("name", macro.getName());
         macroObject.addProperty("command", macro.getCommand());
         macroObject.addProperty("key", macro.getBind().getKey());
         macrosArray.add(macroObject);
      });
      object.add("macros", macrosArray);

      try (Writer writer = new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8)) {
         writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(object));
      }
   }

   public void loadGlobals() throws Exception {
      File globalsFile = new File(polar.INSTANCE.globalsDir, "globals.lc");
      if (!globalsFile.isFile()) {
         File legacy = new File(polar.INSTANCE.globalsDir, "globals.polar");
         if (legacy.isFile()) {
            globalsFile = legacy;
         }
      }

      if (FileUtils.exists(globalsFile.getAbsolutePath())) {
         JsonObject object;
         try (
            InputStream stream = Files.newInputStream(globalsFile.toPath());
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
         ) {
            object = JsonParser.parseReader(reader).getAsJsonObject();
         }

         if (object.has("config")) {
            this.currentConfig = object.get("config").getAsString();
         }

         if (object.has("theme")) {
            String themeName = object.get("theme").getAsString();

            for (ThemeStorage.Themes theme : ThemeStorage.Themes.values()) {
               if (theme.name().equals(themeName)) {
                  polar.INSTANCE.themeStorage.setThemes(theme);
                  break;
               }
            }
         }

         if (object.has("language")) {
            try {
               polar.INSTANCE.localizationStorage.setLanguage(LocalizationStorage.Language.valueOf(object.get("language").getAsString()));
            } catch (Exception var11) {
            }
         }

         if (object.has("mainMenuBackground")) {
            MainMenuScreen.setMainMenuTheme(object.get("mainMenuBackground").getAsString());
         }

         if (object.has("mainMenuColor")) {
            MainMenuScreen.setMainMenuColor(object.get("mainMenuColor").getAsString());
         }

         if (object.has("fwBoostMigrated")) {
            this.fwBoostMigrated = object.get("fwBoostMigrated").getAsBoolean();
         }

         if (object.has("friends")) {
            for (JsonElement element : object.get("friends").getAsJsonArray()) {
               if (!polar.INSTANCE.friendStorage.isFriend(element.getAsString())) {
                  polar.INSTANCE.friendStorage.add(element.getAsString());
               }
            }
         }

         if (object.has("accounts")) {
            try {
               List loadedAccounts = new ArrayList();

               for (JsonElement elementx : object.get("accounts").getAsJsonArray()) {
                  String name = elementx.getAsString();
                  if (name != null && !name.isEmpty()) {
                     loadedAccounts.add(name);
                  }
               }

               polar.INSTANCE.accountStorage.setAccountsSilently(loadedAccounts);
               if (object.has("selectedAccount")) {
                  polar.INSTANCE.accountStorage.setSelectedSilently(object.get("selectedAccount").getAsString());
               }
            } catch (Exception var15) {
            }
         }

         if (object.has("staffs")) {
            for (JsonElement elementxx : object.get("staffs").getAsJsonArray()) {
               if (!polar.INSTANCE.staffStorage.isStaff(elementxx.getAsString())) {
                  polar.INSTANCE.staffStorage.add(elementxx.getAsString());
               }
            }
         }

         if (object.has("macros")) {
            for (JsonElement elementxxx : object.get("macros").getAsJsonArray()) {
               try {
                  String name;
                  String command;
                  int key;
                  if (elementxxx.isJsonObject()) {
                     JsonObject macroObject = elementxxx.getAsJsonObject();
                     name = macroObject.has("name") ? macroObject.get("name").getAsString() : "";
                     command = macroObject.has("command") ? macroObject.get("command").getAsString() : "";
                     key = macroObject.has("key") ? macroObject.get("key").getAsInt() : -1;
                  } else {
                     String[] split = elementxxx.getAsString().split(":", 3);
                     if (split.length < 3) {
                        continue;
                     }

                     name = split[0];
                     command = split[1];
                     key = Integer.parseInt(split[2]);
                  }

                  if (!name.isBlank() && polar.INSTANCE.macroStorage.getMacro(name) == null) {
                     polar.INSTANCE.macroStorage.add(new Macro(name, command, new BindSetting("bind", key)));
                  }
               } catch (Exception var14) {
               }
            }
         }
      }
   }

   private JsonObject serializeModules() {
      JsonObject modules = new JsonObject();
      ObjectListIterator var2 = ModuleClass.INSTANCE.getObject().iterator();

      while (var2.hasNext()) {
         Module module = (Module)var2.next();

         try {
            JsonObject object = new JsonObject();
            object.add("toggled", new JsonPrimitive(module.isEnable()));
            object.add("bind", new JsonPrimitive(module.getKey()));
            JsonObject settings = new JsonObject();

            for (Setting s : module.getSettings()) {
               try {
                  if (s instanceof BooleanSetting bool) {
                     settings.add(s.name(), new JsonPrimitive(bool.isState()));
                  } else if (s instanceof FloatSetting num) {
                     settings.add(s.name(), new JsonPrimitive(num.getValue().floatValue()));
                  } else if (s instanceof ModeSetting mode) {
                     settings.add(s.name(), new JsonPrimitive(mode.getCurrent()));
                  } else if (s instanceof TextSetting text) {
                     settings.add(s.name(), new JsonPrimitive(text.get()));
                  } else if (s instanceof BindSetting bind) {
                     settings.add(s.name(), new JsonPrimitive(bind.getKey()));
                  } else if (s instanceof ListSetting list) {
                     JsonObject listObj = new JsonObject();

                     for (BooleanSetting setting : list.getSettings()) {
                        listObj.add(setting.name(), new JsonPrimitive(setting.isState()));
                     }

                     settings.add(list.name(), listObj);
                  } else if (s instanceof BlockSelectSetting blockSel) {
                     JsonArray ids = new JsonArray();

                     for (String id : blockSel.getSelected()) {
                        ids.add(new JsonPrimitive(id));
                     }

                     settings.add(s.name(), ids);
                  }
               } catch (Exception var18) {
               }
            }

            object.add("settings", settings);
            object.add("settingsV2", this.serializeSettingsV2(module));
            modules.add(module.getName(), object);
         } catch (Exception var19) {
         }
      }

      return modules;
   }

   private JsonArray serializeSettingsV2(Module module) {
      JsonArray settings = new JsonArray();

      for (int index = 0; index < module.getSettings().size(); index++) {
         Setting setting = module.getSettings().get(index);
         JsonObject entry = new JsonObject();
         entry.addProperty("index", index);
         if (setting instanceof BooleanSetting value) {
            entry.addProperty("type", "boolean");
            entry.addProperty("value", value.isState());
         } else if (setting instanceof FloatSetting value) {
            entry.addProperty("type", "float");
            entry.addProperty("value", value.get());
         } else if (setting instanceof ModeSetting value) {
            entry.addProperty("type", "mode");
            entry.addProperty("value", value.getCurrent());
         } else if (setting instanceof TextSetting value) {
            entry.addProperty("type", "text");
            entry.addProperty("value", value.get());
         } else if (setting instanceof BindSetting value) {
            entry.addProperty("type", "bind");
            entry.addProperty("value", value.getKey());
         } else {
            if (!(setting instanceof ListSetting value)) {
               if (!(setting instanceof BlockSelectSetting blockSel)) {
                  continue;
               }

               entry.addProperty("type", "blockSelect");
               JsonArray ids = new JsonArray();

               for (String id : blockSel.getSelected()) {
                  ids.add(new JsonPrimitive(id));
               }

               entry.add("value", ids);
               settings.add(entry);
               continue;
            }

            entry.addProperty("type", "list");
            JsonObject var12 = new JsonObject();

            for (BooleanSetting option : value.getSettings()) {
               var12.addProperty(option.name(), option.isState());
            }

            entry.add("value", var12);
         }

         settings.add(entry);
      }

      return settings;
   }

   private void deserializeSettingsV2(Module module, JsonArray entries) {
      for (JsonElement element : entries) {
         try {
            JsonObject entry = element.getAsJsonObject();
            int index = entry.get("index").getAsInt();
            if (index >= 0 && index < module.getSettings().size() && entry.has("value")) {
               Setting setting = module.getSettings().get(index);
               JsonElement value = entry.get("value");
               if (setting instanceof BooleanSetting target) {
                  target.setState(value.getAsBoolean());
               } else if (setting instanceof FloatSetting target) {
                  target.setValue(value.getAsFloat());
               } else if (setting instanceof ModeSetting target) {
                  target.set(value.getAsString());
               } else if (setting instanceof TextSetting target) {
                  target.setText(value.getAsString());
               } else if (setting instanceof BindSetting target) {
                  target.setKey(value.getAsInt());
               } else if (setting instanceof ListSetting target) {
                  JsonObject values = value.getAsJsonObject();

                  for (BooleanSetting option : target.getSettings()) {
                     if (values.has(option.name())) {
                        option.setState(values.get(option.name()).getAsBoolean());
                     }
                  }
               } else if (setting instanceof BlockSelectSetting blockSel && value.isJsonArray()) {
                  Set ids = new LinkedHashSet();

                  for (JsonElement idElement : value.getAsJsonArray()) {
                     try {
                        ids.add(idElement.getAsString());
                     } catch (Exception var20) {
                     }
                  }

                  blockSel.setSelected(ids);
               }
            }
         } catch (Exception var21) {
         }
      }
   }

   private void deserializeModules(JsonObject modules) {
      Map<Module, Boolean> targetStates = new LinkedHashMap<>();
      ObjectListIterator var3 = ModuleClass.INSTANCE.getObject().iterator();

      while (var3.hasNext()) {
         Module module = (Module)var3.next();

         try {
            JsonObject object = modules.has(module.getName()) ? modules.get(module.getName()).getAsJsonObject() : null;
            boolean toggled;
            if (object != null && object.has("toggled")) {
               toggled = object.get("toggled").getAsBoolean();
            } else if (object == null && module instanceof HudElementModule hudElement) {
               toggled = hudElement.isDefaultOn();
            } else {
               toggled = false;
            }

            targetStates.put(module, toggled);
            if (module.isEnable()) {
               module.setEnabled(false);
            }
         } catch (Exception var25) {
            targetStates.put(module, false);
         }
      }

      var3 = ModuleClass.INSTANCE.getObject().iterator();

      while (var3.hasNext()) {
         Module module = (Module)var3.next();

         try {
            if (modules.has(module.getName())) {
               JsonObject object = modules.get(module.getName()).getAsJsonObject();
               if (object.has("bind")) {
                  module.setKey(object.get("bind").getAsInt());
               }

               if (object.has("settings")) {
                  if (object.has("settingsV2") && object.get("settingsV2").isJsonArray()) {
                     this.deserializeSettingsV2(module, object.getAsJsonArray("settingsV2"));
                  } else {
                     JsonObject settings = object.get("settings").getAsJsonObject();

                     for (Setting s : module.getSettings()) {
                        try {
                           if (settings.has(s.name())) {
                              JsonElement element = settings.get(s.name());
                              if (s instanceof BooleanSetting bool) {
                                 bool.setState(element.getAsBoolean());
                              } else if (s instanceof FloatSetting num) {
                                 num.setValue(element.getAsFloat());
                              } else if (s instanceof ModeSetting mode) {
                                 mode.set(element.getAsString());
                              } else if (s instanceof TextSetting text) {
                                 text.setText(element.getAsString());
                              } else if (s instanceof BindSetting bind) {
                                 bind.setKey(element.getAsInt());
                              } else if (s instanceof ListSetting list) {
                                 JsonObject listObj = element.getAsJsonObject();

                                 for (BooleanSetting setting : list.getSettings()) {
                                    if (listObj.has(setting.name())) {
                                       setting.setState(listObj.get(setting.name()).getAsBoolean());
                                    }
                                 }
                              } else if (s instanceof BlockSelectSetting blockSel) {
                                 Set legacyIds = new LinkedHashSet();

                                 for (JsonElement idElement : element.getAsJsonArray()) {
                                    try {
                                       legacyIds.add(idElement.getAsString());
                                    } catch (Exception var22) {
                                    }
                                 }

                                 blockSel.setSelected(legacyIds);
                              }
                           }
                        } catch (Exception var23) {
                        }
                     }
                  }
               }
            }
         } catch (Exception var24) {
         }
      }

      for (Entry<Module, Boolean> entry : targetStates.entrySet()) {
         try {
            entry.getKey().setEnabled(entry.getValue());
         } catch (Exception var21) {
         }
      }
   }

   private JsonObject serializeHudState() {
      JsonObject hud = new JsonObject();
      Interface interfaceModule = ModuleClass.interfaceModule;
      if (interfaceModule == null) {
         return hud;
      }

      for (Entry<String, InterfaceProcessing> entry : interfaceModule.getConfigurableHudElements().entrySet()) {
         InterfaceProcessing element = entry.getValue();
         if (element != null) {
            JsonObject object = new JsonObject();
            object.add("unusualRectType", new JsonPrimitive(element.isUnusualRectType()));
            if (element instanceof WaterMark waterMark) {
               object.add("showFps", new JsonPrimitive(waterMark.isShowFps()));
               object.add("showMs", new JsonPrimitive(waterMark.isShowMs()));
            }

            hud.add(entry.getKey(), object);
         }
      }

      return hud;
   }

   private void deserializeHudState(JsonObject hud) {
      Interface interfaceModule = ModuleClass.interfaceModule;
      if (interfaceModule != null) {
         for (Entry<String, InterfaceProcessing> entry : interfaceModule.getConfigurableHudElements().entrySet()) {
            if (hud.has(entry.getKey())) {
               try {
                  JsonObject object = hud.get(entry.getKey()).getAsJsonObject();
                  InterfaceProcessing element = entry.getValue();
                  if (object.has("unusualRectType")) {
                     element.setUnusualRectType(object.get("unusualRectType").getAsBoolean());
                  }

                  if (element instanceof WaterMark waterMark) {
                     if (object.has("showFps")) {
                        waterMark.setShowFps(object.get("showFps").getAsBoolean());
                     }

                     if (object.has("showMs")) {
                        waterMark.setShowMs(object.get("showMs").getAsBoolean());
                     }
                  }
               } catch (Exception var8) {
               }
            }
         }
      }
   }

   private JsonObject serializeDraggables() {
      JsonObject draggables = new JsonObject();

      for (Draggable drag : DragStorage.draggables.values()) {
         JsonObject object = new JsonObject();
         object.add("x", new JsonPrimitive(drag.getX()));
         object.add("y", new JsonPrimitive(drag.getY()));
         draggables.add(drag.getName(), object);
      }

      return draggables;
   }

   private void deserializeDraggables(JsonObject draggables) {
      for (String name : draggables.keySet()) {
         Draggable drag = DragStorage.draggables.get(name);
         if (drag != null) {
            JsonObject object = draggables.get(name).getAsJsonObject();
            boolean isCustomHotbar = "Custom Hotbar".equals(name);
            boolean loaded = false;
            if (object.has("x")) {
               drag.setX(object.get("x").getAsFloat());
               loaded = true;
            }

            if (object.has("y")) {
               drag.setY(object.get("y").getAsFloat());
               loaded = true;
            }

            if (loaded && (!isCustomHotbar || !(Math.abs(drag.getX() - 216.0F) < 0.01F) || !(Math.abs(drag.getY() - 280.0F) < 0.01F))) {
               drag.markCustomPositioned();
            }
         }
      }
   }
}
