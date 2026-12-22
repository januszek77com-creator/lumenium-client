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
import net.minecraft.class_746;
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

public final class VenturaTargetHud extends Module {
   public static VenturaTargetHud INSTANCE = new VenturaTargetHud();
   private static final float W = 120.0F;
   private static final float H = 32.0F;
   private static final float RADIUS = 5.0F;
   private static final float LEFT_W = 32.0F;
   private static final float FRAME_SIZE = 21.0F;
   private static final float FRAME_RADIUS = 5.0F;
   private static final float HEAD_SIZE = 19.0F;
   private static final float HEAD_RADIUS = 4.0F;
   private static final float CONTENT_X = 38.0F;
   private static final float RIGHT_PAD = 5.0F;
   private static final float NAME_Y = 6.0F;
   private static final float BADGE_Y = 5.5F;
   private static final float BADGE_H = 7.5F;
   private static final float BADGE_PAD = 3.0F;
   private static final float BAR_Y = 23.0F;
   private static final float BAR_H = 3.5F;
   private static final float ITEM_CELL = 16.0F;
   private static final float ITEM_STEP = 17.0F;
   private static final float TAB_PAD = 5.0F;
   private static final float TAB_H = 21.0F;
   private static final float TAB_RADIUS = 6.0F;
   private static final long HOLD_MS = 400L;
   private final AnimationUtils openAnimation = new AnimationUtils(0.0F, 6.0F, Easings.CUBIC_OUT);
   private final AnimationUtils hpAnimation = new AnimationUtils(1.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils hpValueAnimation = new AnimationUtils(20.0F, 9.0F, Easings.QUAD_OUT);
   private final AnimationUtils absorptionAnimation = new AnimationUtils(0.0F, 9.0F, Easings.QUAD_OUT);
   private final Draggable draggable = polar.draggable(this, "VenturaTargetHud", 30.0F, 90.0F);
   private final TargetTracker tracker = new TargetTracker();
   private final BooleanSetting healthColor = new BooleanSetting("Health Color", false);
   private class_1309 lastTarget;
   private long lastSeenMs;
   private Font nameFontCache;
   private Font badgeFontCache;

   private VenturaTargetHud() {
      super("Ventura TargetHud", "Dark Ventura-style card with your target's head, nick, health, armor and hand items", Module.ModuleCategory.HUD);
      this.addSettings(this.tracker.settings());
      this.addSettings(this.healthColor);
   }

   private Font nameFont() {
      Font var1 = this.nameFontCache;
      return var1 != null ? var1 : (this.nameFontCache = Fonts.getFont("semibold", 10));
   }

   private Font badgeFont() {
      Font var1 = this.badgeFontCache;
      return var1 != null ? var1 : (this.badgeFontCache = Fonts.getFont("semibold", 8));
   }

   private String displayName(class_1309 var1) {
      String var2 = var1.method_5477().getString();
      if (var2 == null || var2.isEmpty()) {
         var2 = "Unknown";
      }

      NameProtect var3 = NameProtect.INSTANCE;
      if (var3 != null && var3.isEnable()) {
         String var4 = var3.patch(var2);
         if (var4 != null) {
            return var4;
         }
      }

      return var2;
   }

   @EventLink
   public void onEvent(EventRender.Default var1) {
      class_4587 var2 = var1.getContext().method_51448();
      var2.method_22903();
      this.draggable.beginRenderTilt(var2);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);

      try {
         this.render(var1, var2);
      } catch (Throwable var7) {
      } finally {
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         this.draggable.endRenderTilt(var2);
         var2.method_22909();
      }
   }

   private void render(EventRender.Default var1, class_4587 var2) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1309 var3 = this.pickTarget();
         boolean var4 = var3 != null;
         this.openAnimation.setSpeed(var4 ? 6.0F : 12.0F);
         this.openAnimation.update(var4 ? 1.0F : 0.0F);
         float var5 = class_3532.method_15363(this.openAnimation.getValue(), 0.0F, 1.0F);
         if (var4 && !(var5 <= 0.01F)) {
            List var6 = this.getEquipment(var3);
            float var7 = var6.isEmpty() ? 0.0F : 21.0F;
            float var8 = var7 + 32.0F;
            float var9;
            float var10;
            if (this.tracker.isTracking() && var3 != mc.field_1724) {
               this.tracker.update(var3, var1.getPartialTicks(), 120.0F, var8);
               if (!this.tracker.isValid()) {
                  this.draggable.setWidth(0.0F);
                  this.draggable.setHeight(0.0F);
                  return;
               }

               var9 = this.tracker.getX();
               var10 = this.tracker.getY();
            } else {
               var9 = this.draggable.getX();
               var10 = this.draggable.getY();
            }

            this.draggable.setWidth(120.0F);
            this.draggable.setHeight(var8);
            float var11 = var10 + var7;
            boolean var12 = false;
            int var13 = ColorUtils.rgba(255, 255, 255, 255);
            if (!var6.isEmpty()) {
               float var14 = var6.size() * 17.0F - 1.0F + 7.5F;
               float var15 = var9 + (120.0F - var14) / 2.0F;
               this.drawPanel(var2, var15, var10, var14, var7, 6.0F, 6.0F, 0.0F, 0.0F, var5, var12);
               float var16 = var15 + 5.0F;
               float var17 = var10 + (var7 - 16.0F) / 2.0F - 1.0F;

               for (class_1799 var19 : (Iterable<class_1799>)var6) {
                  var2.method_22903();
                  var2.method_46416(var16, var17, 0.0F);
                  var1.getContext().method_51427(var19, 0, 0);
                  var2.method_22909();
                  var16 += 17.0F;
               }
            }

            RenderUtils.drawShadow(var2, var9, var11, 120.0F, 32.0F, 5.0F, 6.0F, ColorUtils.applyAlpha(ColorUtils.rgba(0, 0, 0, 255), 0.22F * var5));
            this.drawPanel(var2, var9, var11, 120.0F, 32.0F, 5.0F, 5.0F, 5.0F, 5.0F, var5, var12);
            if (var5 > 0.2F) {
               RenderUtils.drawRoundedRectOutline(var2, var9, var11, 120.0F, 32.0F, 5.0F, 5.0F, 5.0F, 5.0F, 0.6F, ColorUtils.applyAlpha(var13, 0.07F * var5));
            }

            float var35 = var9 + 5.0F;
            float var36 = var11 + 5.0F;
            RenderUtils.drawRoundedRect(var2, var35, var36, 21.0F, 21.0F, 5.0F, ColorUtils.applyAlpha(ColorUtils.rgba(24, 22, 24, 255), var5));
            RenderUtils.drawRoundedRectOutline(
               var2, var35, var36, 21.0F, 21.0F, 5.0F, 5.0F, 5.0F, 5.0F, 0.8F, ColorUtils.applyAlpha(ColorUtils.rgba(138, 112, 78, 255), 0.85F * var5)
            );
            float var37 = var35 + 1.5F;
            float var38 = var36 + 1.5F;
            float var39 = var3.field_6235 > 0 ? class_3532.method_15363(var3.field_6235 / 7.5F * 0.55F, 0.0F, 0.55F) : 0.0F;
            RenderUtils.drawPlayerHead(var2, var3.method_5477().getString(), var37, var38, 19.0F, 4.0F, var5, var39);
            if (var5 > 0.2F) {
               RenderUtils.drawRoundedRect(var2, var9 + 32.0F - 0.25F, var11 + 3.0F, 0.5F, 36.0F, 0.0F, ColorUtils.applyAlpha(var13, 0.11F * var5));
            }

            float var40 = Math.max(0.0F, ScoreboardHP.getHealth(var3));
            float var20 = Math.max(var40, ScoreboardHP.getHealthWithAbsorption(var3));
            float var21 = Math.max(0.0F, var20 - var40);
            float var22 = Math.max(1.0F, var3.method_6063());
            this.hpAnimation.update(class_3532.method_15363(var40 / var22, 0.0F, 1.0F));
            this.absorptionAnimation.update(class_3532.method_15363(var21 / var22, 0.0F, 1.0F));
            float var23 = class_3532.method_15363(this.hpAnimation.getValue(), 0.0F, 1.0F);
            int var24;
            int var25;
            if (this.healthColor.isState()) {
               int var26 = TargetHud.healthColorFor(var23);
               var25 = var26;
               var24 = TargetHud.lerpColor(var26, var13, 0.35F);
            } else {
               var24 = ColorUtils.rgba(214, 202, 255, 255);
               var25 = ColorUtils.rgba(166, 138, 250, 255);
            }

            Font var41 = this.nameFont();
            String var27 = this.displayName(var3);
            float var28 = var9 + 120.0F - 5.0F - (var9 + 38.0F);
            if (var41.getWidth(var27) > var28) {
               while (var27.length() > 1 && var41.getWidth(var27 + "..") > var28) {
                  var27 = var27.substring(0, var27.length() - 1);
               }

               var27 = var27 + "..";
            }

            var41.draw(var2, var27, var9 + 38.0F, var11 + 6.0F, ColorUtils.applyAlpha(var13, var5));
            float var29 = var9 + 38.0F;
            float var30 = var11 + 23.0F;
            float var31 = 77.0F;
            RenderUtils.drawRoundedRect(var2, var29, var30, var31, 3.5F, 1.7F, ColorUtils.applyAlpha(var13, 0.09F * var5));
            float var32 = var23 * var31;
            if (var32 > 0.3F) {
               float var33 = Math.max(var32, 3.5F);
               RenderUtils.drawGradientRect(var2, var29, var30, var33, 3.5F, 1.7F, ColorUtils.applyAlpha(var24, var5), ColorUtils.applyAlpha(var25, var5), true);
            }

            float var42 = class_3532.method_15363(this.absorptionAnimation.getValue(), 0.0F, 1.0F) * var31;
            if (var42 > 0.3F) {
               float var34 = Math.min(var31 - var42, var32 + 1.0F);
               RenderUtils.drawRoundedRect(var2, var29 + var34, var30, var42, 3.5F, 1.7F, ColorUtils.applyAlpha(ColorUtils.rgba(255, 215, 0, 255), var5));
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

   private void drawPanel(
      class_4587 var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, boolean var11
   ) {
      RenderUtils.drawRoundedRect(var1, var2, var3, var4, var5, var6, var7, var8, var9, ColorUtils.applyAlpha(ColorUtils.rgba(10, 10, 14, 255), 0.94F * var10));
   }

   private class_1309 pickTarget() {
      if (mc.field_1755 instanceof class_408) {
         class_746 var5 = mc.field_1724;
         this.lastTarget = var5;
         this.lastSeenMs = System.currentTimeMillis();
         return var5;
      } else {
         Aura var1 = ModuleClass.aura;
         class_1309 var2 = var1 != null ? var1.getTarget() : null;
         if (var2 != null && !var2.method_31481() && var2.method_5805()) {
            this.lastTarget = var2;
            this.lastSeenMs = System.currentTimeMillis();
            return var2;
         } else if (mc.field_1692 instanceof class_1309 var3 && !var3.method_31481() && var3.method_5805()) {
            this.lastTarget = var3;
            this.lastSeenMs = System.currentTimeMillis();
            return var3;
         } else {
            class_1309 var6 = this.lastTarget;
            return var6 != null
                  && var6.method_5805()
                  && !var6.method_31481()
                  && mc.field_1687 != null
                  && mc.field_1687.method_8469(var6.method_5628()) == var6
                  && System.currentTimeMillis() - this.lastSeenMs <= 400L
               ? var6
               : null;
         }
      }
   }

   private List<class_1799> getEquipment(class_1309 var1) {
      ArrayList var2 = new ArrayList();

      for (class_1304 var6 : new class_1304[]{
         class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171
      }) {
         class_1799 var7 = var1.method_6118(var6);
         if (!var7.method_7960()) {
            var2.add(var7);
         }
      }

      return var2;
   }
}
