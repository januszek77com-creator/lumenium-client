package polar.ru.client.modules.impl.misc;

import net.minecraft.class_437;
import net.minecraft.class_591;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BindSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.ui.EmoteWheelScreen;

public class Emotions extends Module {
   public static final Emotions INSTANCE = new Emotions();
   private final BindSetting button = new BindSetting("Button", -1);
   private final FloatSetting duration = new FloatSetting("Duration", 4.0F, 2.0F, 8.0F, 1.0F);
   private static Emotions.Emote activeEmote = null;
   private static long emoteStartNanos = 0L;

   private Emotions() {
      super("Emotions", "Opens a wheel of emotes - your character visually performs them", Module.ModuleCategory.MISC);
      this.addSettings(this.button, this.duration);
   }

   @Override
   public void onDisable() {
      activeEmote = null;
      class_437 current = mc != null ? mc.field_1755 : null;
      if (current instanceof EmoteWheelScreen) {
         current.method_25419();
      }

      super.onDisable();
   }

   @EventLink
   public void onBinding(EventBinding event) {
      int bind = this.button.getKey();
      if (bind != -1 && event.getKey() == bind) {
         if (mc.field_1755 instanceof EmoteWheelScreen wheel) {
            wheel.method_25419();
         } else if (mc.field_1755 == null && mc.field_1724 != null) {
            mc.method_1507(new EmoteWheelScreen());
         }
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null) {
         activeEmote = null;
      } else {
         if (activeEmote != null && this.getEmoteSecondsLeft() <= 0.0F) {
            activeEmote = null;
         }
      }
   }

   public float getEmoteSecondsLeft() {
      if (activeEmote == null) {
         return 0.0F;
      }

      float elapsed = (float)((System.nanoTime() - emoteStartNanos) / 1.0E9);
      return Math.max(0.0F, this.duration.get() - elapsed);
   }

   public static void startEmote(Emotions.Emote emote) {
      activeEmote = emote;
      emoteStartNanos = System.nanoTime();
   }

   public static void stopEmote() {
      activeEmote = null;
   }

   public static boolean hasActiveEmote() {
      return INSTANCE.isEnable() && activeEmote != null;
   }

   public static Emotions.Emote getActiveEmote() {
      return activeEmote;
   }

   public static void applyEmoteAngles(class_591 model) {
      if (hasActiveEmote()) {
         float t = (float)((System.nanoTime() - emoteStartNanos) / 1.0E9);
         activeEmote.apply(model, t);
      }
   }

   public static float getSpinBodyAngle() {
      float t = (float)((System.nanoTime() - emoteStartNanos) / 1.0E9);
      return t * 540.0F % 360.0F;
   }

   public enum Emote {
      DANCE("Dance") {
         @Override
         public void apply(class_591 model, float t) {
            float s = (float)Math.sin(t * 7.0);
            model.field_3401.field_3654 = s * 1.1F - 0.3F;
            model.field_3401.field_3674 = -0.35F - s * 0.55F;
            model.field_3401.field_3675 = 0.0F;
            model.field_27433.field_3654 = -s * 1.1F - 0.3F;
            model.field_27433.field_3674 = 0.35F - s * 0.55F;
            model.field_27433.field_3675 = 0.0F;
            model.field_3392.field_3654 = s * 0.45F;
            model.field_3397.field_3654 = -s * 0.45F;
            model.field_3398.field_3654 = (float)Math.sin(t * 14.0) * 0.1F;
            model.field_3398.field_3675 = s * 0.35F;
         }
      },
      WAVE("Wave") {
         @Override
         public void apply(class_591 model, float t) {
            model.field_3401.field_3654 = -2.5F;
            model.field_3401.field_3674 = -0.25F + (float)Math.sin(t * 9.0) * 0.5F;
            model.field_3401.field_3675 = 0.0F;
            model.field_27433.field_3654 = 0.0F;
            model.field_27433.field_3674 = 0.0F;
            model.field_27433.field_3675 = 0.0F;
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3398.field_3654 = 0.0F;
            model.field_3398.field_3675 = 0.0F;
            model.field_3398.field_3674 = 0.1F;
         }
      },
      T_POSE("T-Pose") {
         @Override
         public void apply(class_591 model, float t) {
            model.field_3401.field_3654 = 0.0F;
            model.field_3401.field_3675 = 0.0F;
            model.field_3401.field_3674 = (float) (-Math.PI / 2);
            model.field_27433.field_3654 = 0.0F;
            model.field_27433.field_3675 = 0.0F;
            model.field_27433.field_3674 = (float) (Math.PI / 2);
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3398.field_3654 = 0.0F;
            model.field_3398.field_3675 = 0.0F;
            model.field_3398.field_3674 = 0.0F;
         }
      },
      FLOSS("Floss") {
         @Override
         public void apply(class_591 model, float t) {
            float s = (float)Math.sin(t * 10.0);
            model.field_3401.field_3654 = -1.0F;
            model.field_3401.field_3674 = -0.5F + s * 0.8F;
            model.field_3401.field_3675 = 0.0F;
            model.field_27433.field_3654 = -1.0F;
            model.field_27433.field_3674 = 0.5F + s * 0.8F;
            model.field_27433.field_3675 = 0.0F;
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3392.field_3674 = s * 0.18F;
            model.field_3397.field_3674 = s * 0.18F;
            model.field_3398.field_3654 = 0.0F;
            model.field_3398.field_3675 = -s * 0.3F;
            model.field_3398.field_3674 = 0.0F;
         }
      },
      FACEPALM("Facepalm") {
         @Override
         public void apply(class_591 model, float t) {
            model.field_3401.field_3654 = -2.3F;
            model.field_3401.field_3675 = 0.35F;
            model.field_3401.field_3674 = (float)Math.sin(t * 16.0) * 0.03F;
            model.field_27433.field_3654 = 0.1F;
            model.field_27433.field_3675 = 0.0F;
            model.field_27433.field_3674 = 0.0F;
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3398.field_3654 = 0.4F;
            model.field_3398.field_3675 = 0.0F;
            model.field_3398.field_3674 = 0.0F;
         }
      },
      CRY("Cry") {
         @Override
         public void apply(class_591 model, float t) {
            float s = (float)Math.sin(t * 15.0);
            model.field_3401.field_3654 = -1.9F;
            model.field_3401.field_3675 = -0.4F;
            model.field_3401.field_3674 = s * 0.04F;
            model.field_27433.field_3654 = -1.9F;
            model.field_27433.field_3675 = 0.4F;
            model.field_27433.field_3674 = s * 0.04F;
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3398.field_3654 = 0.45F + s * 0.05F;
            model.field_3398.field_3675 = 0.0F;
            model.field_3398.field_3674 = 0.0F;
         }
      },
      SPIN("Spin") {
         @Override
         public void apply(class_591 model, float t) {
            model.field_3401.field_3654 = 0.0F;
            model.field_3401.field_3675 = 0.0F;
            model.field_3401.field_3674 = -0.5F;
            model.field_27433.field_3654 = 0.0F;
            model.field_27433.field_3675 = 0.0F;
            model.field_27433.field_3674 = 0.5F;
            model.field_3392.field_3654 = 0.0F;
            model.field_3397.field_3654 = 0.0F;
            model.field_3398.field_3654 = 0.0F;
            model.field_3398.field_3675 = 0.0F;
            model.field_3398.field_3674 = 0.0F;
         }
      };

      private final String label;

      Emote(String label) {
         this.label = label;
      }

      public String getLabel() {
         return this.label;
      }

      public abstract void apply(class_591 var1, float var2);
   }
}
