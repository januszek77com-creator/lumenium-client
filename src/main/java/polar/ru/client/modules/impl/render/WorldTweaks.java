package polar.ru.client.modules.impl.render;

import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class WorldTweaks extends Module {
   public static WorldTweaks INSTANCE = new WorldTweaks();
   private final ListSetting worldSettings = new ListSetting(
      "World Settings", new BooleanSetting("Time", true), new BooleanSetting("Fog", true), new BooleanSetting("SkyShader", false)
   );
   private final FloatSetting timeSetting = new FloatSetting("Time", 12.0F, 0.0F, 24.0F, 1.0F).visible(() -> this.worldSettings.is("Time"));
   private final FloatSetting fogDistanceSetting = new FloatSetting("Fog Distance", 100.0F, 20.0F, 200.0F, 1.0F).visible(() -> this.worldSettings.is("Fog"));
   private final ModeSetting skyMode = new ModeSetting(
         "Sky", "Default", "Default", "Space", "Plasma", "Balatro", "Summer", "Sakura", "Ether", "Blizzard", "Super Taffne"
      )
      .visible(() -> this.worldSettings.is("SkyShader"));
   private final ModeSetting skySummerVariant = new ModeSetting("Summer Variant", "Default", "Default", "Night")
      .visible(() -> this.worldSettings.is("SkyShader") && this.skyMode.is("Summer"));
   private final FloatSetting skyScale = new FloatSetting("Sky Scale", 1.0F, 0.2F, 3.0F, 0.05F)
      .visible(() -> this.worldSettings.is("SkyShader") && this.shouldUseCustomSky());
   private final FloatSetting skySpeed = new FloatSetting("Sky Speed", 1.0F, 0.0F, 3.0F, 0.05F)
      .visible(() -> this.worldSettings.is("SkyShader") && this.shouldUseCustomSky());

   public WorldTweaks() {
      super("CustomWorld", "Time, fog and sky settings", Module.ModuleCategory.RENDER);
      this.addSettings(this.worldSettings, this.timeSetting, this.fogDistanceSetting, this.skyMode, this.skySummerVariant, this.skyScale, this.skySpeed);
   }

   public boolean isTimeEnabled() {
      return this.isEnable() && this.worldSettings.is("Time");
   }

   public boolean isFogEnabled() {
      return this.isEnable() && this.worldSettings.is("Fog");
   }

   public long getForcedTime() {
      return (long)(this.timeSetting.get() * 1000.0F);
   }

   public float getFogDistance() {
      return this.fogDistanceSetting.get();
   }

   public int getFogColor() {
      return this.getThemeBaseColor();
   }

   public boolean shouldUseCustomSky() {
      return this.isEnable() && this.worldSettings.is("SkyShader") && !this.skyMode.is("Default");
   }

   public boolean isSummerNightSky() {
      return this.skyMode.is("Summer") && this.skySummerVariant.is("Night");
   }

   public String getSkyMode() {
      return this.skyMode.getCurrent();
   }

   public float getSkyScale() {
      return this.skyScale.get();
   }

   public float getSkySpeed() {
      return this.skySpeed.get();
   }

   public float getSkyModeIndex() {
      if (this.skyMode.is("Ether") || this.skyMode.is("Blizzard") || this.skyMode.is("Sakura")) {
         return 1.0F;
      } else if (this.skyMode.is("Balatro")) {
         return 2.0F;
      } else {
         return this.skyMode.is("Space") ? 3.0F : 0.0F;
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.isTimeEnabled() && mc.field_1687 != null) {
         mc.field_1687.method_28104().method_165(this.getForcedTime());
      }
   }

   private int getThemeBaseColor() {
      if (polar.INSTANCE != null
         && polar.INSTANCE.themeStorage != null
         && polar.INSTANCE.themeStorage.getThemes() != null
         && polar.INSTANCE.themeStorage.getThemes().getTheme() != null) {
         Theme theme = polar.INSTANCE.themeStorage.getThemes().getTheme();
         return !"Rainbow".equals(theme.getName()) && theme.color != null && theme.color.length > 0 ? theme.color[0] : ColorUtils.getThemeColor();
      } else {
         return ColorUtils.getThemeColor();
      }
   }
}
