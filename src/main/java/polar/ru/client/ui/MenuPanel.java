package polar.ru.client.ui;

import net.minecraft.class_1041;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import polar.ru.api.QClient;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.client.ClientSoundPlayer;
import polar.ru.client.ui.clickgui.ClickGuiAiPanel;
import polar.ru.client.ui.clickgui.ClickGuiConfigPanel;
import polar.ru.client.ui.clickgui.ClickGuiInputHandler;
import polar.ru.client.ui.clickgui.ClickGuiRenderer;
import polar.ru.client.ui.clickgui.ClickGuiSettingRenderer;
import polar.ru.client.ui.clickgui.ClickGuiState;
import polar.ru.client.ui.clickgui.ClickGuiThemeSelector;

public class MenuPanel extends class_437 implements QClient {
   private static final float OPEN_SPEED = 7.5F;
   private static final float PANEL_OFFSET_Y_MUL = 22.0F;
   private static final ClickGuiState SHARED_STATE = new ClickGuiState();
   private final ClickGuiState state = SHARED_STATE;
   private final ClickGuiThemeSelector themeSelector = new ClickGuiThemeSelector();
   private final ClickGuiConfigPanel configPanel = new ClickGuiConfigPanel();
   private final ClickGuiAiPanel aiPanel = new ClickGuiAiPanel();
   private final ClickGuiRenderer renderer = new ClickGuiRenderer(this.state, new ClickGuiSettingRenderer(), this.themeSelector, this.configPanel, this.aiPanel);
   private final ClickGuiInputHandler inputHandler = new ClickGuiInputHandler(this.state, this.themeSelector, this.configPanel, this.aiPanel);
   private final AnimationUtils openAnimation = new AnimationUtils(0.0F, 7.5F, Easings.CUBIC_OUT);
   private boolean closing;
   private boolean closeSoundPlayed;
   private volatile boolean renderFailed;

   public MenuPanel() {
      super(class_2561.method_30163("ClickGui"));
      this.state.refreshModules();
   }

   private class_1041 getWindow() {
      return mc == null ? null : mc.method_22683();
   }

   private void syncLayout() {
      class_1041 window = this.getWindow();
      if (window != null) {
         this.state.updatePosition(window);
      }
   }

   protected void method_25426() {
      super.method_25426();
      this.openAnimation.setValue(0.0F);
      this.openAnimation.setEasing(Easings.CUBIC_OUT);
      this.closing = false;
      this.closeSoundPlayed = false;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (!this.renderFailed) {
         class_1041 window = this.getWindow();
         if (window != null) {
            try {
               this.updateAnimation();
               float progress = this.getAnimationProgress();
               if (!this.closing || !(progress <= 0.001F)) {
                  this.state.updatePosition(window);
                  this.state.setRenderOffsetY(this.getPanelOffsetY(progress));
                  this.renderer.render(context, mouseX, mouseY, window, progress);
                  super.method_25394(context, mouseX, mouseY, delta);
               } else if (mc != null) {
                  mc.method_1507(null);
               }
            } catch (Throwable var7) {
               this.renderFailed = true;
               var7.printStackTrace();
               if (mc != null) {
                  mc.method_1507(null);
               }
            }
         }
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.closing) {
         return true;
      }

      this.syncLayout();
      this.state.setRenderOffsetY(this.getPanelOffsetY(this.getAnimationProgress()));
      return this.inputHandler.mouseClicked(mouseX, mouseY, button, this.getWindow()) || super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      if (this.closing) {
         return true;
      }

      this.syncLayout();
      return this.inputHandler.mouseReleased(button) || super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25403(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      if (this.closing) {
         return true;
      }

      this.syncLayout();
      this.state.setRenderOffsetY(this.getPanelOffsetY(this.getAnimationProgress()));
      return this.inputHandler.mouseDragged(mouseX, mouseY, button) || super.method_25403(mouseX, mouseY, button, deltaX, deltaY);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.closing) {
         return true;
      }

      this.syncLayout();
      this.state.setRenderOffsetY(this.getPanelOffsetY(this.getAnimationProgress()));
      return this.inputHandler.mouseScrolled(mouseX, mouseY, verticalAmount) || super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (this.closing) {
         return true;
      } else if (this.inputHandler.keyPressed(keyCode, modifiers)) {
         return true;
      } else if (keyCode == 256) {
         this.startClosing();
         return true;
      } else {
         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public boolean method_25400(char chr, int modifiers) {
      return this.closing ? true : this.inputHandler.charTyped(chr) || super.method_25400(chr, modifiers);
   }

   public void method_25419() {
      this.startClosing();
   }

   public void method_25432() {
      if (!this.closeSoundPlayed) {
         this.closeSoundPlayed = true;
         ClientSoundPlayer.playSound("closegui.wav", 0.6, 1.0F);
      }

      super.method_25432();
   }

   private void startClosing() {
      if (!this.closing) {
         this.closing = true;
         this.openAnimation.setEasing(Easings.CUBIC_IN);
         if (!this.closeSoundPlayed) {
            this.closeSoundPlayed = true;
            ClientSoundPlayer.playSound("closegui.wav", 0.6, 1.0F);
         }
      }
   }

   private void updateAnimation() {
      if (this.closing) {
         this.openAnimation.update(0.0F);
      } else {
         this.openAnimation.setEasing(Easings.CUBIC_OUT);
         this.openAnimation.update(1.0F);
      }
   }

   private float getAnimationProgress() {
      return class_3532.method_15363(this.openAnimation.getValue(), 0.0F, 1.0F);
   }

   private float getPanelOffsetY(float progress) {
      return (1.0F - progress) * 22.0F;
   }
}
