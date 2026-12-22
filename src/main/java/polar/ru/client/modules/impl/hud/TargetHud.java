package polar.ru.client.modules.impl.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.misc.NameProtect;
import polar.ru.client.modules.impl.misc.ScoreboardHP;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public final class TargetHud extends Module {
   public static TargetHud INSTANCE = new TargetHud();
   private static final float W_BASE = 120.0F;
   private static final float H_BASE = 35.0F;
   private static final float RADIUS = 10.0F;
   private static final float HEAD_SIZE = 22.0F;
   private static final float HEAD_PADDING = 6.0F;
   private static final float CONTENT_X = 34.0F;
   private static final float NAME_Y = 8.0F;
   private static final float BAR_HEIGHT = 4.0F;
   private static final float BAR_Y = 21.0F;
   private static final float ITEM_SIZE = 12.0F;
   private static final float ITEM_CELL = 16.0F;
   private static final float ITEM_SPACING = 18.0F;
   private static final float ITEM_Y = 39.0F;
   private static final long HOLD_MS = 400L;
   private static final int HP_GREEN = ColorUtils.rgba(60, 220, 110, 255);
   private static final int HP_ORANGE = ColorUtils.rgba(255, 150, 30, 255);
   private static final int HP_RED = ColorUtils.rgba(235, 50, 50, 255);
   private final AnimationUtils openAnimation = new AnimationUtils(0.0F, 8.0F, Easings.CUBIC_OUT);
   private final AnimationUtils hpAnimation = new AnimationUtils(1.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils hpTrailAnimation = new AnimationUtils(1.0F, 6.0F, Easings.QUAD_OUT);
   private final AnimationUtils hpValueAnimation = new AnimationUtils(20.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils absorptionAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final Draggable draggable = polar.draggable(this, "TargetHud", 30.0F, 90.0F);
   private final TargetTracker tracker = new TargetTracker();
   private final BooleanSetting healthColor = new BooleanSetting("Health Color", true);
   private class_1309 lastTarget;
   private long lastSeenMs;

   private TargetHud() {
      super("TargetHud", "Shows a card with your target's head, name, health and equipment", Module.ModuleCategory.HUD);
      this.addSettings(this.tracker.settings());
      this.addSettings(this.healthColor);
   }

   private Font font(float size) {
      return Fonts.getFont("suisse", Math.round(size));
   }

   static String formatHp1(float v) {
      int tenths = (int)Math.floor(v * 10.0 + 0.5);
      int whole = tenths / 10;
      int frac = tenths - whole * 10;
      return new StringBuilder(8).append(whole).append('.').append(frac).toString();
   }

   static int lerpColor(int from, int to, float t) {
      float k = class_3532.method_15363(t, 0.0F, 1.0F);
      int r = Math.round(ColorUtils.red(from) + (ColorUtils.red(to) - ColorUtils.red(from)) * k);
      int g = Math.round(ColorUtils.green(from) + (ColorUtils.green(to) - ColorUtils.green(from)) * k);
      int b = Math.round(ColorUtils.blue(from) + (ColorUtils.blue(to) - ColorUtils.blue(from)) * k);
      return ColorUtils.rgba(r, g, b, 255);
   }

   static int healthColorFor(float p) {
      if (p >= 0.7F) {
         return HP_GREEN;
      } else if (p >= 0.5F) {
         return lerpColor(HP_ORANGE, HP_GREEN, (p - 0.5F) / 0.2F);
      } else if (p >= 0.35F) {
         return HP_ORANGE;
      } else {
         return p >= 0.2F ? lerpColor(HP_RED, HP_ORANGE, (p - 0.2F) / 0.15F) : HP_RED;
      }
   }

   private int themeColor() {
      if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null) {
         try {
            if (!polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")) {
               return polar.INSTANCE.themeStorage.getThemes().getTheme().color[0];
            }
         } catch (Throwable var2) {
         }
      }

      return ColorUtils.getThemeColor();
   }

   private String displayName(class_1309 target) {
      String raw = target.method_5477().getString();
      if (raw == null || raw.isEmpty()) {
         raw = "Unknown";
      }

      NameProtect np = NameProtect.INSTANCE;
      if (np != null && np.isEnable()) {
         String patched = np.patch(raw);
         if (patched != null) {
            return patched;
         }
      }

      return raw;
   }

   @EventLink
   public void onEvent(EventRender.Default event) {
      class_4587 matrices = event.getContext().method_51448();
      matrices.method_22903();
      this.draggable.beginRenderTilt(matrices);
      TargetHud.RenderSystemState.push();

      try {
         this.render(event, matrices);
      } catch (Throwable var7) {
      } finally {
         TargetHud.RenderSystemState.pop();
         this.draggable.endRenderTilt(matrices);
         matrices.method_22909();
      }
   }

   private void render(EventRender.Default event, class_4587 matrices) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1309 target = this.pickTarget();
         boolean visible = target != null;
         this.openAnimation.setSpeed(visible ? 8.0F : 12.0F);
         this.openAnimation.update(visible ? 1.0F : 0.0F);
         float alpha = class_3532.method_15363(this.openAnimation.getValue(), 0.0F, 1.0F);
         if (visible && !(alpha <= 0.01F)) {
            List<class_1799> items = this.getEquipment(target);
            float totalHeight = 35.0F + (items.isEmpty() ? 0.0F : 24.0F);
            float w = 120.0F;
            float x;
            float y;
            if (this.tracker.isTracking() && target != mc.field_1724) {
               this.tracker.update(target, event.getPartialTicks(), w, totalHeight);
               if (!this.tracker.isValid()) {
                  this.draggable.setWidth(0.0F);
                  this.draggable.setHeight(0.0F);
                  return;
               }

               x = this.tracker.getX();
               y = this.tracker.getY();
            } else {
               x = this.draggable.getX();
               y = this.draggable.getY();
            }

            this.draggable.setWidth(w);
            this.draggable.setHeight(totalHeight);
            int theme = this.themeColor();
            int fade = (int)(255.0F * alpha);
            int shadow = ColorUtils.applyAlpha(ColorUtils.rgba(0, 0, 0, 255), 0.16F * alpha);
            RenderUtils.drawShadow(matrices, x, y, w, 35.0F, 10.0F, 8.0F, shadow);
            RenderUtils.drawBlur(matrices, x, y, w, 35.0F, 10.0F, 6.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), 0.05F * alpha));
            RenderUtils.drawRoundedRect(matrices, x, y, w, 35.0F, 10.0F, ColorUtils.applyAlpha(ColorUtils.rgba(18, 18, 20, 255), 0.88F * alpha));
            RenderUtils.drawRoundedRect(matrices, x, y, w, 35.0F, 10.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), 0.045F * alpha));
            float headY = y + 6.5F;
            float hurtPercent = target.field_6235 > 0 ? class_3532.method_15363(target.field_6235 / 10.0F * 0.55F, 0.0F, 0.55F) : 0.0F;
            RenderUtils.drawPlayerHead(matrices, target.method_5477().getString(), x + 6.0F, headY, 22.0F, 6.0F, alpha, hurtPercent);
            String name = this.displayName(target);
            Font nameFont = this.font(11.0F);
            nameFont.draw(matrices, name, x + 34.0F, y + 8.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), alpha));
            float currentHP = Math.max(0.0F, ScoreboardHP.getHealth(target));
            float totalHP = Math.max(currentHP, ScoreboardHP.getHealthWithAbsorption(target));
            float absorptionHP = Math.max(0.0F, totalHP - currentHP);
            float maxHP = Math.max(1.0F, target.method_6063());
            this.hpValueAnimation.update(totalHP);
            float displayHP = class_3532.method_15363(this.hpValueAnimation.getValue(), 0.0F, maxHP + absorptionHP);
            String hpText = formatHp1(displayHP);
            Font hpFont = this.font(10.0F);
            float barX = x + 34.0F;
            float barY = y + 21.0F;
            float barW = w - 34.0F - 6.0F;
            float hpProgress = class_3532.method_15363(currentHP / maxHP, 0.0F, 1.0F);
            float absorptionProgress = class_3532.method_15363(absorptionHP / maxHP, 0.0F, 1.0F);
            this.hpAnimation.update(hpProgress);
            this.hpTrailAnimation.update(this.hpAnimation.getValue());
            this.absorptionAnimation.update(absorptionProgress);
            float hpFill = class_3532.method_15363(this.hpAnimation.getValue(), 0.0F, 1.0F) * barW;
            float hpTrail = class_3532.method_15363(this.hpTrailAnimation.getValue(), 0.0F, 1.0F) * barW;
            float abFill = class_3532.method_15363(this.absorptionAnimation.getValue(), 0.0F, 1.0F) * barW;
            int hpBase = this.healthColor.isState() ? healthColorFor(this.hpAnimation.getValue()) : theme;
            int hpColor = ColorUtils.applyAlpha(hpBase, alpha);
            float hpTextX = x + w - 6.0F - hpFont.getWidth(hpText);
            hpFont.draw(matrices, hpText, hpTextX, y + 8.0F + 0.5F, hpColor);
            RenderUtils.drawRoundedRect(matrices, barX, barY, barW, 4.0F, 2.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), 0.13F * alpha));
            if (hpTrail - hpFill > 0.5F) {
               RenderUtils.drawRoundedRect(matrices, barX, barY, hpTrail, 4.0F, 2.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), 0.28F * alpha));
            }

            if (hpFill > 0.3F) {
               RenderUtils.drawRoundedRect(matrices, barX, barY, hpFill, 4.0F, 2.0F, hpColor);
            }

            if (abFill > 0.3F) {
               float abStart = Math.min(barW - abFill, hpFill + 1.0F);
               RenderUtils.drawRoundedRect(matrices, barX + abStart, barY, abFill, 4.0F, 2.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 215, 0, 255), alpha));
            }

            if (!items.isEmpty()) {
               float totalItemsWidth = items.size() * 18.0F - 2.0F;
               float itemX = x + w - totalItemsWidth - 10.0F;
               float itemBgY = y + 39.0F;

               for (class_1799 stack : items) {
                  RenderUtils.drawRoundedRect(
                     matrices, itemX, itemBgY, 16.0F, 16.0F, 3.0F, ColorUtils.applyAlpha(ColorUtils.rgba(18, 18, 20, 255), 0.85F * alpha)
                  );
                  RenderUtils.drawRoundedRect(
                     matrices, itemX, itemBgY, 16.0F, 16.0F, 3.0F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 255, 255, 255), 0.05F * alpha)
                  );
                  float itemScale = 0.7125F;
                  float itemScreenSize = 16.0F * itemScale;
                  matrices.method_22903();
                  matrices.method_46416(itemX + (16.0F - itemScreenSize) / 2.0F, itemBgY + (16.0F - itemScreenSize) / 2.0F, 0.0F);
                  matrices.method_22905(itemScale, itemScale, 1.0F);
                  event.getContext().method_51427(stack, 0, 0);
                  matrices.method_22909();
                  itemX += 18.0F;
               }
            }
         } else {
            this.draggable.setWidth(0.0F);
            this.draggable.setHeight(0.0F);
         }
      } else {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      }
   }

   private class_1309 pickTarget() {
      if (mc.field_1755 instanceof class_408) {
         class_1309 self = mc.field_1724;
         this.lastTarget = self;
         this.lastSeenMs = System.currentTimeMillis();
         return self;
      } else {
         Aura aura = ModuleClass.aura;
         class_1309 auraTarget = aura != null ? aura.getTarget() : null;
         if (auraTarget != null && !auraTarget.method_31481() && auraTarget.method_5805()) {
            this.lastTarget = auraTarget;
            this.lastSeenMs = System.currentTimeMillis();
            return auraTarget;
         } else if (mc.field_1692 instanceof class_1309 living && !living.method_31481() && living.method_5805()) {
            this.lastTarget = living;
            this.lastSeenMs = System.currentTimeMillis();
            return living;
         } else {
            class_1309 last = this.lastTarget;
            return last != null
                  && last.method_5805()
                  && !last.method_31481()
                  && mc.field_1687 != null
                  && mc.field_1687.method_8469(last.method_5628()) == last
                  && System.currentTimeMillis() - this.lastSeenMs <= 400L
               ? last
               : null;
         }
      }
   }

   private List<class_1799> getEquipment(class_1309 entity) {
      List<class_1799> items = new ArrayList<>();

      for (class_1304 slot : new class_1304[]{
         class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171
      }) {
         class_1799 stack = entity.method_6118(slot);
         if (!stack.method_7960()) {
            items.add(stack);
         }
      }

      return items;
   }

   private static final class RenderSystemState {
      static void push() {
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
      }

      static void pop() {
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
      }
   }
}
