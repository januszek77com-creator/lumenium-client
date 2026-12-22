package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.AntiBot;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class ZjebEsp extends Module {
   public static ZjebEsp INSTANCE = new ZjebEsp();
   private static final String LABEL = "zjeb";
   private final FloatSetting range = new FloatSetting("Range", 64.0F, 8.0F, 128.0F, 1.0F);
   private final FloatSetting scale = new FloatSetting("Scale", 1.0F, 0.5F, 2.5F, 0.05F);
   private final Matrix4f projectionMatrix = new Matrix4f();
   private final Quaternionf cameraRotation = new Quaternionf();
   private class_243 cameraPos = class_243.field_1353;
   private boolean hasProjection;
   private final List<class_742> cachedPlayers = new ArrayList<>();
   private long lastCacheUpdate;
   private boolean cacheInvalid;

   public ZjebEsp() {
      super("Zjeb Esp", "Shows a zjeb arrow above nearby players", Module.ModuleCategory.RENDER);
      this.addSettings(this.range, this.scale);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.cacheInvalid = true;
   }

   @Override
   public void onDisable() {
      this.hasProjection = false;
      this.cachedPlayers.clear();
      super.onDisable();
   }

   @EventLink(priority = 100)
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.hasProjection = true;
         this.projectionMatrix.set(event.getProjectionMatrix());
         this.cameraPos = event.getCamera().method_19326();
         this.cameraRotation.set(event.getCamera().method_23767());
         long now = System.currentTimeMillis();
         if (this.cacheInvalid || now - this.lastCacheUpdate > 250L) {
            this.updateCache();
            this.lastCacheUpdate = now;
            this.cacheInvalid = false;
         }
      }
   }

   private void updateCache() {
      this.cachedPlayers.clear();
      double maxRange = this.range.get();

      for (class_742 player : mc.field_1687.method_18456()) {
         if (player != mc.field_1724
            && player.method_5805()
            && !player.method_7325()
            && !GhostRenderUtils.isGhostEntity(player)
            && !AntiBot.checkBot(player)
            && !(mc.field_1724.method_5858(player) > maxRange * maxRange)) {
            this.cachedPlayers.add(player);
         }
      }
   }

   @EventLink(priority = 100)
   public void onRender2D(EventRender.Default event) {
      if (this.hasProjection && mc.field_1687 != null && mc.field_1724 != null && !mc.field_1690.field_1842) {
         class_4587 matrices = event.getContext().method_51448();
         Font font = Fonts.getFont("sf_semibold", 16);
         if (font != null && !this.cachedPlayers.isEmpty()) {
            double maxRange = this.range.get();
            float scaleValue = this.scale.get();
            int themeColor = ColorUtils.getThemeColor();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            for (int i = 0; i < this.cachedPlayers.size(); i++) {
               class_742 player = this.cachedPlayers.get(i);
               if (player != null && player.method_5805() && !player.method_31481()) {
                  double distance = mc.field_1724.method_33571().method_1022(player.method_19538());
                  if (!(distance > maxRange)) {
                     float headTop = player.method_17682() + 0.55F;
                     class_243 anchor = MathUtils.interpolate(player, event.getPartialTicks()).method_1031(0.0, headTop, 0.0);
                     class_243 screenPos = this.worldToScreen(anchor);
                     if (screenPos != null) {
                        this.drawZjebTag(matrices, font, (float)screenPos.field_1352, (float)screenPos.field_1351, scaleValue, themeColor);
                     }
                  }
               }
            }

            RenderSystem.disableBlend();
         }
      }
   }

   private void drawZjebTag(class_4587 matrices, Font font, float x, float y, float scaleValue, int color) {
      float textWidth = font.getStringWidth("zjeb");
      float textHeight = font.getHeight();
      float arrowWidth = 9.0F * scaleValue;
      float arrowHeight = 11.0F * scaleValue;
      float gap = 2.0F * scaleValue;
      float textY = y - arrowHeight - gap - textHeight - 2.0F * scaleValue;
      float textX = x - textWidth / 2.0F;
      font.drawString(matrices, "zjeb", textX + 1.0F, textY + 1.0F, ColorUtils.applyAlpha(ColorUtils.darken(color, 0.4F), 0.63F));
      font.drawString(matrices, "zjeb", textX, textY, color);
      float halfWidth = arrowWidth / 2.0F;
      float topY = y - arrowHeight;
      this.drawTriangle(matrices, x - halfWidth, topY, x + halfWidth, topY, x, y, color);
   }

   private void drawTriangle(class_4587 matrices, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
      class_4665 entry = matrices.method_23760();
      Matrix4f matrix = entry.method_23761();
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      buffer.method_22918(matrix, x1, y1, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x2, y2, 0.0F).method_22915(r, g, b, a);
      buffer.method_22918(matrix, x3, y3, 0.0F).method_22915(r, g, b, a);
      RenderSystem.setShader(class_10142.field_53876);
      class_286.method_43433(buffer.method_60800());
   }

   private class_243 worldToScreen(class_243 worldPos) {
      Vector3f relative = new Vector3f(
         (float)(worldPos.field_1352 - this.cameraPos.field_1352),
         (float)(worldPos.field_1351 - this.cameraPos.field_1351),
         (float)(worldPos.field_1350 - this.cameraPos.field_1350)
      );
      Quaternionf invCameraRotation = new Quaternionf(this.cameraRotation).conjugate();
      relative.rotate(invCameraRotation);
      Vector4f clip = new Vector4f(relative.x, relative.y, relative.z, 1.0F);
      this.projectionMatrix.transform(clip);
      float w = clip.w;
      if (w <= 1.0E-5F) {
         return null;
      } else {
         float ndcX = clip.x / w;
         float ndcY = clip.y / w;
         float screenX = (ndcX * 0.5F + 0.5F) * mc.method_22683().method_4486();
         float screenY = (1.0F - (ndcY * 0.5F + 0.5F)) * mc.method_22683().method_4502();
         if (!Float.isNaN(screenX) && !Float.isNaN(screenY)) {
            return !Float.isInfinite(screenX) && !Float.isInfinite(screenY) ? new class_243(screenX, screenY, 0.0) : null;
         } else {
            return null;
         }
      }
   }
}
