package polar.ru.client.modules.impl.render;

import polar.ru.api.utils.render.hands.ShaderHandsRenderer;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;
import polar.ru.client.modules.settings.implement.TextSetting;

public class ShaderHands extends Module {
   public static final ShaderHands INSTANCE = new ShaderHands();
   private static final ShaderHandsRenderer RENDERER = ShaderHandsRenderer.getInstance();
   public final ModeSetting mode = new ModeSetting("Mode", "Fill", "Fill", "Glass", "Mirror");
   public final ModeSetting mirrorColorMode = new ModeSetting("Mirror Color", "Interface", "Interface", "Custom")
      .visible(() -> this.mode.is("Mirror") && !this.fillRainbow.isState());
   public final TextSetting mirrorColor = new TextSetting("Color", "#8A98FF", 7)
      .visible(() -> this.mode.is("Mirror") && !this.fillRainbow.isState() && this.mirrorColorMode.is("Custom"));
   public final FloatSetting mixFactor = new FloatSetting("Blending", 0.0F, 0.0F, 0.5F, 0.01F).visible(() -> this.mode.is("Mirror"));
   public final BooleanSetting fillRainbow = new BooleanSetting("Rainbow", false).visible(this::rainbowLike);
   public final FloatSetting rainbowSpeed = new FloatSetting("Rainbow Speed", 0.4F, 0.0F, 2.0F, 0.05F)
      .visible(() -> this.rainbowLike() && this.fillRainbow.isState());
   public final FloatSetting rainbowScale = new FloatSetting("Rainbow Scale", 1.0F, 0.2F, 3.0F, 0.1F)
      .visible(() -> this.rainbowLike() && this.fillRainbow.isState());
   public final ModeSetting fillColorMode = new ModeSetting("Fill Color", "Custom", "Interface", "Custom")
      .visible(() -> this.fillLike() && !this.fillRainbow.isState());
   public final TextSetting fillColor = new TextSetting("Fill Color (Custom)", "#FF4444", 7)
      .visible(() -> this.mode.is("Fill") && !this.fillRainbow.isState() && this.fillColorMode.is("Custom"));
   public final FloatSetting fillAlpha = new FloatSetting("Fill Opacity", 0.8F, 0.0F, 1.0F, 0.05F).visible(this::fillLike);
   public final BooleanSetting keepShading = new BooleanSetting("Keep Shadows", true).visible(() -> this.fillLike() || this.mode.is("Mirror"));
   public final FloatSetting shadingStrength = new FloatSetting("Shadow Strength", 0.3F, 0.0F, 1.0F, 0.05F)
      .visible(() -> (this.fillLike() || this.mode.is("Mirror")) && this.keepShading.isState());
   public final BooleanSetting outlineEnabled = new BooleanSetting("Outline", false);
   public final FloatSetting outlineWidth = new FloatSetting("Outline Thickness", 1.0F, 0.5F, 3.0F, 0.5F).visible(this.outlineEnabled::isState);
   public final BooleanSetting glowEnabled = new BooleanSetting("Glow", true);
   public final FloatSetting glowRadius = new FloatSetting("Blur", 4.0F, 1.0F, 6.0F, 1.0F).visible(this.glowEnabled::isState);
   public final BooleanSetting outerGlow = new BooleanSetting("Outer Glow", true).visible(this.glowEnabled::isState);
   public final FloatSetting glowExposure = new FloatSetting("Brightness", 2.0F, 0.5F, 5.0F, 0.1F)
      .visible(() -> this.glowEnabled.isState() && this.outerGlow.isState());
   public final BooleanSetting autoColor = new BooleanSetting("Auto Color", false).visible(() -> this.glowEnabled.isState() || this.outlineEnabled.isState());
   public final FloatSetting saturation = new FloatSetting("Saturation", 1.4F, 0.5F, 3.0F, 0.1F)
      .visible(() -> (this.glowEnabled.isState() || this.outlineEnabled.isState()) && this.autoColor.isState());
   public final ModeSetting effectColorMode = new ModeSetting("Effect Color", "Custom", "Interface", "Custom")
      .visible(() -> (this.glowEnabled.isState() || this.outlineEnabled.isState()) && !this.autoColor.isState());
   public final TextSetting outlineColor = new TextSetting("Outline Color", "#8A98FF", 7)
      .visible(() -> this.outlineEnabled.isState() && this.effectColorMode.is("Custom"));
   public final TextSetting glowColor1 = new TextSetting("Glow Color 1", "#8A98FF", 7)
      .visible(() -> this.glowEnabled.isState() && !this.autoColor.isState() && this.effectColorMode.is("Custom"));
   public final TextSetting glowColor2 = new TextSetting("Glow Color 2", "#FF6BAC", 7)
      .visible(() -> this.glowEnabled.isState() && !this.autoColor.isState() && this.effectColorMode.is("Custom"));
   public final BooleanSetting trailEnabled = new BooleanSetting("Trail", true);
   public final FloatSetting trailFade = new FloatSetting("Fade Speed", 0.009F, 0.002F, 0.2F, 0.002F);
   public final FloatSetting trailRise = new FloatSetting("Ascent", 0.14F, 0.0F, 1.5F, 0.05F);
   public final FloatSetting trailSway = new FloatSetting("Swaying", 0.025F, 0.0F, 0.2F, 0.005F);
   public final FloatSetting trailTurb = new FloatSetting("Turbulence", 0.0F, 0.0F, 0.6F, 0.01F);
   public final FloatSetting trailFlicker = new FloatSetting("Flicker", 0.0F, 0.0F, 0.2F, 0.01F);
   public final BooleanSetting trailBurst = new BooleanSetting("Blow-Off On Hit", true);
   public final FloatSetting trailBurstPower = new FloatSetting("Blow Strength", 2.5F, 1.0F, 10.0F, 0.5F).visible(this.trailBurst::isState);
   public final BooleanSetting trailModel = new BooleanSetting("Model Trail", true);
   public final FloatSetting trailModelAlpha = new FloatSetting("Model Opacity", 0.4F, 0.1F, 1.0F, 0.05F).visible(this.trailModel::isState);

   public ShaderHands() {
      super("ShaderHands", "Applies an effect to your hands and held items", Module.ModuleCategory.RENDER);
      this.addSettings(
         this.mode,
         this.mirrorColorMode,
         this.mirrorColor,
         this.mixFactor,
         this.fillRainbow,
         this.rainbowSpeed,
         this.rainbowScale,
         this.fillColorMode,
         this.fillColor,
         this.fillAlpha,
         this.keepShading,
         this.shadingStrength,
         this.glowEnabled,
         this.glowRadius,
         this.outerGlow,
         this.glowExposure,
         this.autoColor,
         this.saturation,
         this.effectColorMode,
         this.glowColor1,
         this.glowColor2,
         this.trailEnabled,
         this.trailFade,
         this.trailRise,
         this.trailSway,
         this.trailTurb,
         this.trailFlicker,
         this.trailBurst,
         this.trailBurstPower,
         this.trailModel,
         this.trailModelAlpha,
         this.outlineEnabled,
         this.outlineWidth,
         this.outlineColor
      );
   }

   private boolean rainbowLike() {
      return this.mode.is("Fill") || this.mode.is("Glass") || this.mode.is("Mirror");
   }

   private boolean fillLike() {
      return this.mode.is("Fill") || this.mode.is("Glass");
   }

   @Override
   public void onDisable() {
      RENDERER.release();
      super.onDisable();
   }
}
