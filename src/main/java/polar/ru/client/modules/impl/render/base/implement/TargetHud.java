package polar.ru.client.modules.impl.render.base.implement;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.impl.misc.NameProtect;
import polar.ru.client.modules.impl.misc.ScoreboardHP;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class TargetHud extends InterfaceProcessing {
   private final AnimationUtils alphaAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils hpAnimation = new AnimationUtils(1.0F, 9.2F, Easings.QUAD_OUT);
   private final AnimationUtils hpTrailAnimation = new AnimationUtils(1.0F, 7.4F, Easings.QUAD_OUT);
   private final AnimationUtils hpValueAnimation = new AnimationUtils(20.0F, 7.0F, Easings.QUAD_OUT);
   private final AnimationUtils abValueAnimation = new AnimationUtils(0.0F, 7.0F, Easings.QUAD_OUT);
   private final AnimationUtils goldenHpAnimation = new AnimationUtils(0.0F, 9.2F, Easings.QUAD_OUT);
   private final AnimationUtils goldenAlphaAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final List<TargetHud.HeadParticle> headParticles = new ObjectArrayList();
   private class_1309 lastTarget;
   private float maxAbsorption = 20.0F;
   private boolean headParticlesEnabled = true;
   private boolean healthBarStyleEnabled = false;
   private long lastParticleUpdateNs = System.nanoTime();
   private class_1309 particleTarget;
   private int lastTargetHurtTime = 0;
   private int cachedBarThemeColor = ColorUtils.rgba(124, 91, 242, 255);
   private final class_1799[] armorScratch = new class_1799[4];

   public TargetHud(Draggable draggable) {
      super(draggable);
   }

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   public boolean isHeadParticlesEnabled() {
      return this.headParticlesEnabled;
   }

   public void setHeadParticlesEnabled(boolean headParticlesEnabled) {
      this.headParticlesEnabled = headParticlesEnabled;
      if (!headParticlesEnabled) {
         this.headParticles.clear();
      }
   }

   public boolean isHealthBarStyleEnabled() {
      return this.healthBarStyleEnabled;
   }

   public void setHealthBarStyleEnabled(boolean healthBarStyleEnabled) {
      this.healthBarStyleEnabled = healthBarStyleEnabled;
   }

   private void drawBlurPanel(class_4587 matrices, float x, float y, float width, float height, float radius) {
      RenderUtils.drawHudPanel(matrices, x, y, width, height, radius);
   }

   private int getDurabilityColor(float progress) {
      if (progress > 0.6F) {
         return ColorUtils.rgba(80, 220, 120, 255);
      } else {
         return progress > 0.3F ? ColorUtils.rgba(230, 190, 50, 255) : ColorUtils.rgba(220, 70, 70, 255);
      }
   }

   private void drawDurabilityBar(class_4587 matrices, float x, float y, float width, float height, float progress, float alpha) {
      int bg = ColorUtils.rgba(30, 32, 42, (int)(160.0F * alpha));
      RenderUtils.drawRoundedRect(matrices, x, y, width, height, 1.0F, bg);
      if (!(progress <= 0.01F)) {
         float fillW = Math.max(2.0F, width * progress);
         int color = this.getDurabilityColor(progress);
         int fillLeft = ColorUtils.applyAlpha(ColorUtils.darken(color, 0.45F), alpha);
         int fillRight = ColorUtils.applyAlpha(color, alpha);
         int glowColor = ColorUtils.applyAlpha(color, alpha * 0.28F);
         RenderUtils.drawRoundedRect(matrices, x, y - 0.35F, fillW, height + 0.7F, 1.0F, glowColor);
         RenderUtils.drawGradientRect(matrices, x, y, fillW, height, 1.0F, fillLeft, fillRight, true);
      }
   }

   private float getItemDurabilityProgress(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7963()) {
         int max = stack.method_7936();
         return max <= 0 ? -1.0F : class_3532.method_15363((float)(max - stack.method_7919()) / max, 0.0F, 1.0F);
      } else {
         return -1.0F;
      }
   }

   private void updateAndRenderHeadParticles(class_4587 matrices, class_1309 target, float headX, float headY, float headSize, float alpha, int themeColor) {
      if (target != null && !(alpha <= 0.02F)) {
         long now = System.nanoTime();
         float deltaTicks = class_3532.method_15363((float)(now - this.lastParticleUpdateNs) / 1.0E9F * 60.0F, 0.2F, 3.0F);
         this.lastParticleUpdateNs = now;
         if (this.particleTarget != target) {
            this.headParticles.clear();
            this.particleTarget = target;
            this.lastTargetHurtTime = Math.max(0, target.field_6235);
         }

         ThreadLocalRandom random = ThreadLocalRandom.current();
         float centerX = headX + headSize * 0.5F;
         float centerY = headY + headSize * 0.5F;
         int hurtTime = Math.max(0, target.field_6235);
         boolean spawnBurst = hurtTime > 0 && (hurtTime > this.lastTargetHurtTime || hurtTime % 3 == 0);
         this.lastTargetHurtTime = hurtTime;
         if (spawnBurst) {
            int burstCount = 1 + random.nextInt(2);

            for (int n = 0; n < burstCount && this.headParticles.size() < 14; n++) {
               float angle = (float)(random.nextDouble() * Math.PI * 2.0);
               float radius = random.nextFloat() * headSize * 0.24F;
               float spreadAngle = (float)(random.nextDouble() * Math.PI * 2.0);
               float speed = 0.58F + random.nextFloat() * 0.9F;
               TargetHud.HeadParticle p = new TargetHud.HeadParticle();
               p.x = centerX + class_3532.method_15362(angle) * radius;
               p.y = centerY + class_3532.method_15374(angle) * radius;
               p.vx = class_3532.method_15362(spreadAngle) * speed + (p.x - centerX) * 0.025F;
               p.vy = class_3532.method_15374(spreadAngle) * speed + (p.y - centerY) * 0.025F;
               p.size = 3.8F + random.nextFloat() * 1.4F;
               p.age = 0.0F;
               p.maxAge = 74.0F + random.nextFloat() * 42.0F;
               this.headParticles.add(p);
            }
         }

         float velocityDrag = (float)Math.pow(0.975F, deltaTicks);

         for (int i = this.headParticles.size() - 1; i >= 0; i--) {
            TargetHud.HeadParticle p = this.headParticles.get(i);
            p.age += deltaTicks;
            if (p.age >= p.maxAge) {
               this.headParticles.remove(i);
            } else {
               p.x = p.x + p.vx * deltaTicks;
               p.y = p.y + p.vy * deltaTicks;
               p.vx *= velocityDrag;
               p.vy *= velocityDrag;
               p.vy += 0.0012F * deltaTicks;
               float life = 1.0F - p.age / p.maxAge;
               float smoothLife = life * life * (3.0F - 2.0F * life);
               float particleAlpha = alpha * smoothLife;
               if (!(particleAlpha <= 0.02F)) {
                  RenderUtils.drawRoundedRect(
                     matrices,
                     p.x - p.size * 0.5F,
                     p.y - p.size * 0.5F,
                     p.size,
                     p.size,
                     p.size * 0.45F,
                     ColorUtils.applyAlpha(themeColor, particleAlpha * 0.58F)
                  );
               }
            }
         }
      } else {
         this.headParticles.clear();
         this.particleTarget = target;
         this.lastTargetHurtTime = 0;
      }
   }

   private void drawTargetHudItem(
      EventRender.Default eventRender, class_4587 matrices, class_1799 stack, float slotX, float slotY, float slotSize, float itemScale
   ) {
      if (!stack.method_7960() && !(itemScale < 0.05F)) {
         float itemScreenSize = 16.0F * itemScale;
         float offsetX = slotX + (slotSize - itemScreenSize) / 2.0F;
         float offsetY = slotY + (slotSize - itemScreenSize) / 2.0F;
         matrices.method_22903();
         matrices.method_46416(offsetX, offsetY, 0.0F);
         matrices.method_22905(itemScale, itemScale, 1.0F);
         eventRender.getContext().method_51427(stack, 0, 0);
         matrices.method_22909();
      }
   }

   private String getDisplayName(class_1309 target) {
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

   private int getThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   public void DefaultStyle(EventRender.Default eventRender) {
      if (mc.field_1724 == null) {
         this.headParticles.clear();
         this.lastTargetHurtTime = 0;
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         Aura aura = ModuleClass.aura;
         boolean chatOpen = mc.field_1755 instanceof class_408;
         class_1309 auraTarget = aura != null ? aura.getTarget() : null;
         boolean showTargetHud = chatOpen || auraTarget != null;
         this.alphaAnimation.setSpeed(showTargetHud ? 9.0F : 5.0F);
         this.alphaAnimation.update(showTargetHud ? 1.0F : 0.0F);
         float alpha = class_3532.method_15363(this.alphaAnimation.getValue(), 0.0F, 1.0F);
         if (showTargetHud) {
            this.lastTarget = (class_1309)(chatOpen ? mc.field_1724 : auraTarget);
         }

         class_1309 target = (class_1309)(showTargetHud ? (chatOpen ? mc.field_1724 : auraTarget) : this.lastTarget);
         if (target != null && !(alpha <= 0.01F)) {
            float currentAbsorption = target.method_6067();
            if (currentAbsorption > this.maxAbsorption) {
               this.maxAbsorption = currentAbsorption;
            }

            float maxHealth = Math.max(1.0F, target.method_6063());
            float targetHealthForAnim = showTargetHud ? ScoreboardHP.getHealth(target) : 0.0F;
            this.hpValueAnimation.update(targetHealthForAnim);
            float animatedHealthValue = class_3532.method_15363(this.hpValueAnimation.getValue(), 0.0F, maxHealth);
            float healthProgress = class_3532.method_15363(targetHealthForAnim / maxHealth, 0.0F, 1.0F);
            this.hpAnimation.update(healthProgress);
            float hpProgressAnimated = class_3532.method_15363(this.hpAnimation.getValue(), 0.0F, 1.0F);
            if (hpProgressAnimated > this.hpTrailAnimation.getValue()) {
               this.hpTrailAnimation.setValue(class_3532.method_16439(0.78F, this.hpTrailAnimation.getValue(), hpProgressAnimated));
            } else {
               this.hpTrailAnimation.update(hpProgressAnimated);
            }

            float hpTrailProgressAnimated = class_3532.method_15363(this.hpTrailAnimation.getValue(), 0.0F, 1.0F);
            boolean hidingHud = !showTargetHud;
            if (hidingHud) {
               hpTrailProgressAnimated = hpProgressAnimated;
            }

            int colorTheme = this.getThemeColor();
            if (showTargetHud) {
               this.cachedBarThemeColor = colorTheme;
            }

            int barColor = showTargetHud ? colorTheme : this.cachedBarThemeColor;
            String name = this.getDisplayName(target);
            String hpText = "HP: " + (int)animatedHealthValue;
            float x = this.draggable.getX();
            float y = this.draggable.getY();
            int armorCount = 0;

            for (class_1799 stack : target.method_5661()) {
               if (!stack.method_7960() && armorCount < this.armorScratch.length) {
                  this.armorScratch[armorCount++] = stack;
               }
            }

            class_1799 mainHand = target.method_6047();
            class_1799 offHand = target.method_6079();
            class_1799[] handStacks = new class_1799[2];
            int handCount = 0;
            if (!offHand.method_7960()) {
               handStacks[handCount++] = offHand;
            }

            if (!mainHand.method_7960()) {
               handStacks[handCount++] = mainHand;
            }

            boolean hasArmor = armorCount > 0;
            boolean hasHands = handCount > 0;
            float slotSize = 10.0F;
            float slotGap = 1.5F;
            float slotPad = 1.5F;
            float itemsGap = 2.0F;
            float handSideGap = 3.0F;
            float blurRadius = 4.0F;
            float durBarH = 2.0F;
            float durGap = 1.0F;
            float slotBlockH = slotSize + durGap + durBarH;
            float armorContW = hasArmor ? slotPad * 2.0F + armorCount * slotSize + (armorCount - 1) * slotGap : 0.0F;
            float armorContH = hasArmor ? slotPad * 2.0F + slotBlockH : 0.0F;
            float handsContW = hasHands ? slotPad * 2.0F + slotSize : 0.0F;
            float handsContH = hasHands ? slotPad * 2.0F + handCount * slotSize + Math.max(0, handCount - 1) * slotGap : 0.0F;
            float armorRowH = hasArmor ? armorContH + itemsGap : 0.0F;
            float panelY = y + armorRowH;
            float headSize = 20.0F;
            float padding = 4.5F;
            float gap = 7.0F;
            float rightPad = 7.0F;
            float height = headSize + padding * 2.0F;
            float textW = Math.max(this.issue(14).getWidth(name), this.issue(12).getWidth(hpText));
            float barH = 4.0F;
            float width = Math.max(90.0F, padding + headSize + gap + textW + rightPad);
            float headX = x + padding;
            float headY = panelY + padding;
            float textX = headX + headSize + gap - 2.0F;
            float nameY = headY + 1.5F;
            float hpTextY = nameY + 8.0F;
            float barY = headY + headSize - barH - 0.5F;
            float barW = width - (textX - x) - rightPad;
            int drawAlphaInt = (int)(255.0F * alpha);
            class_4587 matrices = eventRender.getContext().method_51448();
            matrices.method_22903();
            float armorContX = x + (width - armorContW) * 0.5F;
            if (hasArmor) {
               this.drawBlurPanel(matrices, armorContX, y, armorContW, armorContH, blurRadius);
            }

            this.drawBlurPanel(matrices, x, panelY, width, height, 6.0F);
            if (this.headParticlesEnabled) {
               this.updateAndRenderHeadParticles(matrices, target, headX, headY, headSize, alpha, barColor);
            } else {
               this.headParticles.clear();
            }

            float hurtPercent = 0.0F;
            if (target.field_6235 > 0) {
               hurtPercent = class_3532.method_15363(target.field_6235 / 10.0F * 0.55F, 0.0F, 0.55F);
            }

            if (target instanceof class_1657 playerEntity) {
               RenderUtils.drawPlayerHead(matrices, playerEntity.method_5667(), headX, headY, headSize, 5.0F, alpha, hurtPercent);
            } else {
               RenderUtils.drawTargetHudDefaultPlaceholder(matrices, headX, headY, alpha);
            }

            this.issue(14).drawString(matrices, name, textX, nameY, ColorUtils.rgba(255, 255, 255, drawAlphaInt));
            this.issue(12).drawString(matrices, hpText, textX, hpTextY, ColorUtils.rgba(160, 165, 175, drawAlphaInt));
            this.goldenAlphaAnimation.setSpeed(currentAbsorption > 0.0F ? 9.0F : 5.0F);
            this.goldenAlphaAnimation.update(currentAbsorption > 0.0F ? 1.0F : 0.0F);
            float goldenAlpha = class_3532.method_15363(this.goldenAlphaAnimation.getValue(), 0.0F, 1.0F);
            if (goldenAlpha > 0.01F) {
               String abText = "+" + (int)currentAbsorption + "AB";
               float abTW = this.issue(12).getWidth(abText);
               float abX = textX + barW - abTW;
               int goldenAlphaInt = (int)(255.0F * goldenAlpha * alpha);
               this.issue(12)
                  .drawGradientStringHorizontal(
                     matrices, abText, abX, hpTextY, ColorUtils.rgba(236, 183, 39, goldenAlphaInt), ColorUtils.rgba(200, 140, 20, goldenAlphaInt)
                  );
            }

            int barBg = ColorUtils.rgba(40, 42, 55, (int)(180.0F * alpha));
            RenderUtils.drawRoundedRect(matrices, textX, barY, barW, barH, 1.5F, barBg);
            float goldenReservedW = 0.0F;
            if (goldenAlpha > 0.01F && currentAbsorption > 0.0F) {
               this.abValueAnimation.update(showTargetHud ? currentAbsorption : 0.0F);
               float maxAB = Math.max(1.0F, this.maxAbsorption);
               this.goldenHpAnimation.update(class_3532.method_15363(currentAbsorption / maxAB, 0.0F, 1.0F));
               float goldenFill = class_3532.method_15363(this.goldenHpAnimation.getValue(), 0.0F, 1.0F);
               goldenReservedW = barW * goldenFill;
               if (goldenReservedW > 1.0F) {
                  float goldenX = textX + barW - goldenReservedW;
                  int goldenL = ColorUtils.applyAlpha(ColorUtils.rgba(147, 108, 16, 255), goldenAlpha * alpha);
                  int goldenR = ColorUtils.applyAlpha(ColorUtils.rgba(236, 183, 39, 255), goldenAlpha * alpha);
                  RenderUtils.drawGradientRect(matrices, goldenX, barY, goldenReservedW, barH, 1.5F, goldenL, goldenR, true);
               }
            }

            float hpZoneW = barW - goldenReservedW;
            float trailW = hpZoneW * hpTrailProgressAnimated;
            if (!hidingHud && trailW > 1.0F) {
               int trailBase = this.healthBarStyleEnabled ? ColorUtils.rgba(180, 60, 30, 255) : barColor;
               int trailColorL = ColorUtils.applyAlpha(ColorUtils.darken(trailBase, 0.8F), alpha * 0.5F);
               int trailColorR = ColorUtils.applyAlpha(ColorUtils.darken(trailBase, 0.5F), alpha * 0.5F);
               RenderUtils.drawGradientRect(matrices, textX, barY, trailW, barH, 1.5F, trailColorL, trailColorR, true);
            }

            float fillW = hpZoneW * hpProgressAnimated;
            if (fillW > 1.0F) {
               int fillColorL;
               int fillColorR;
               if (this.healthBarStyleEnabled) {
                  int healthColor;
                  if (hpProgressAnimated > 0.5F) {
                     float t = (hpProgressAnimated - 0.5F) / 0.5F;
                     healthColor = ColorUtils.rgba((int)(255.0F * (1.0F - t)), 200, 50, 255);
                  } else {
                     float t = hpProgressAnimated / 0.5F;
                     healthColor = ColorUtils.rgba(220, (int)(180.0F * t), 30, 255);
                  }

                  fillColorL = ColorUtils.applyAlpha(ColorUtils.darken(healthColor, 0.6F), alpha);
                  fillColorR = ColorUtils.applyAlpha(healthColor, alpha);
               } else {
                  fillColorL = ColorUtils.applyAlpha(ColorUtils.darken(barColor, 0.5F), alpha);
                  fillColorR = ColorUtils.applyAlpha(barColor, alpha);
               }

               RenderUtils.drawGradientRect(matrices, textX, barY, fillW, barH, 1.5F, fillColorL, fillColorR, true);
            }

            float itemScale = 0.52F * alpha;
            if (hasHands) {
               float handsContX = x + width + handSideGap;
               float handsContY = panelY + (height - handsContH) * 0.5F;
               this.drawBlurPanel(matrices, handsContX, handsContY, handsContW, handsContH, blurRadius);

               for (int i = 0; i < handCount; i++) {
                  float sx = handsContX + slotPad;
                  float sy = handsContY + slotPad + i * (slotSize + slotGap);
                  this.drawTargetHudItem(eventRender, matrices, handStacks[i], sx, sy, slotSize, itemScale);
               }
            }

            if (hasArmor) {
               for (int i = 0; i < armorCount; i++) {
                  float sx = armorContX + slotPad + i * (slotSize + slotGap);
                  float sy = y + slotPad;
                  class_1799 stackx = this.armorScratch[i];
                  this.drawTargetHudItem(eventRender, matrices, stackx, sx, sy, slotSize, itemScale);
                  float durProgress = this.getItemDurabilityProgress(stackx);
                  if (durProgress >= 0.0F) {
                     this.drawDurabilityBar(matrices, sx, sy + slotSize + durGap, slotSize, durBarH, durProgress, alpha);
                  }

                  this.armorScratch[i] = class_1799.field_8037;
               }
            }

            matrices.method_22909();
            float totalWidth = Math.max(width, armorContW) + (hasHands ? handSideGap + handsContW : 0.0F);
            this.draggable.setWidth(totalWidth);
            this.draggable.setHeight(armorRowH + height);
         } else {
            this.headParticles.clear();
            this.lastTargetHurtTime = 0;
            this.draggable.setWidth(0.0F);
            this.draggable.setHeight(0.0F);
            this.goldenAlphaAnimation.setValue(0.0F);
            this.abValueAnimation.setValue(0.0F);
            this.goldenHpAnimation.setValue(0.0F);
         }
      }
   }

   private static final class HeadParticle {
      float x;
      float y;
      float vx;
      float vy;
      float size;
      float age;
      float maxAge;
   }
}
