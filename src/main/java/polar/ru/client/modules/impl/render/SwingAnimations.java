package polar.ru.client.modules.impl.render;

import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class SwingAnimations extends Module {
   public static SwingAnimations INSTANCE = new SwingAnimations();
   public boolean swimmingAnimation = true;
   public boolean climbAndCrawl = true;
   public boolean mb3DCompat = false;
   public final BooleanSetting hmiEnable = new BooleanSetting("Nice Hands Mod", false);
   public final ModeSetting hmiAnimationType = new ModeSetting("Animation Style", "Classic", "Classic", "Sharp").visible(this.hmiEnable::isState);
   public final FloatSetting hmiSmoothness = new FloatSetting("Animation Smoothness", 1.0F, 0.35F, 2.5F, 0.05F).visible(this.hmiEnable::isState);
   public final BooleanSetting swingEnabled = new BooleanSetting("Swing animation", true).visible(() -> !this.hmiEnable.isState());
   public final ModeSetting swingType = new ModeSetting(
         "Swing Type", "Smooth", "Smooth", "Static", "Down", "DropDown", "Poke", "SelfBack", "Feast", "ToBack", "Block", "Akrien", "Break", "Pander", "Slant"
      )
      .visible(() -> !this.hmiEnable.isState() && this.swingEnabled.isState());
   public final FloatSetting swingStrength = new FloatSetting("Animation Strength", 1.0F, 0.1F, 3.0F, 0.01F)
      .visible(() -> !this.hmiEnable.isState() && this.swingEnabled.isState() && !this.swingType.is("Pander"));
   public final FloatSetting corner = new FloatSetting("DropDown Angle", 12.0F, 1.0F, 360.0F, 1.0F)
      .visible(() -> !this.hmiEnable.isState() && this.swingEnabled.isState() && this.swingType.is("DropDown"));
   public final FloatSetting slant = new FloatSetting("DropDown Tilt", 12.0F, 1.0F, 360.0F, 1.0F)
      .visible(() -> !this.hmiEnable.isState() && this.swingEnabled.isState() && this.swingType.is("DropDown"));
   public final BooleanSetting smoothEnabled = new BooleanSetting("Smooth Animation", false).visible(() -> !this.hmiEnable.isState());
   public final FloatSetting slowAnimationSpeed = new FloatSetting("Animation Speed", 12.0F, 1.0F, 50.0F, 1.0F)
      .visible(() -> !this.hmiEnable.isState() && this.smoothEnabled.isState());
   public final BooleanSetting auraTargetOnly = new BooleanSetting("Only With Aura", false).visible(() -> !this.hmiEnable.isState());
   public final BooleanSetting swapHands = new BooleanSetting("Hand Swap", false).visible(() -> !this.hmiEnable.isState());
   public final BooleanSetting eatAnim = new BooleanSetting("Eating animation", false).visible(() -> !this.hmiEnable.isState());
   public final FloatSetting hmiSwingSpeed = new FloatSetting("Hit Speed", 1.0F, 0.25F, 3.0F, 0.05F).visible(this.hmiEnable::isState);

   public SwingAnimations() {
      super("SwingAnimations", "Custom Attack Animation", Module.ModuleCategory.RENDER);
      this.addSettings(
         this.hmiEnable,
         this.hmiAnimationType,
         this.hmiSmoothness,
         this.hmiSwingSpeed,
         this.swingEnabled,
         this.swingType,
         this.swingStrength,
         this.corner,
         this.slant,
         this.smoothEnabled,
         this.slowAnimationSpeed,
         this.auraTargetOnly,
         this.swapHands,
         this.eatAnim
      );
   }
}
