package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_10142;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventAttackEntity;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class KillEffect extends Module {
   public static KillEffect INSTANCE = new KillEffect();
   private static final class_2960 GLOW_TEX = class_2960.method_60655("lumenium", "textures/particle/bloom.png");
   private static final float DURATION = 1.5F;
   private static final float HEIGHT = 4.0F;
   private static final float MAX_RADIUS = 1.0F;
   private static final int SLICES = 40;
   private final Map<class_1297, class_243> trackedEntities = new IdentityHashMap<>();
   private final List<KillEffect.ActiveEffect> effects = new ArrayList<>();
   private final ModeSetting mode = new ModeSetting("Mode", "Ghost", "Ghost", "Kaboom");

   public KillEffect() {
      super("KillEffect", "Effect on target disappear", Module.ModuleCategory.RENDER);
      this.addSettings(this.mode);
   }

   @Override
   public void onDisable() {
      this.trackedEntities.clear();
      this.effects.clear();
      super.onDisable();
   }

   @EventLink
   public void onAttack(EventAttackEntity event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_1297 target = event.getTarget();
         if (target instanceof class_1309 && target != mc.field_1724) {
            this.trackedEntities.put(target, target.method_19538());
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         long currentTime = System.currentTimeMillis();
         Iterator<Entry<class_1297, class_243>> trackIterator = this.trackedEntities.entrySet().iterator();

         while (trackIterator.hasNext()) {
            Entry<class_1297, class_243> entry = trackIterator.next();
            class_1297 entity = entry.getKey();
            if (!entity.method_31481() && entity.method_5805()) {
               entry.setValue(entity.method_19538());
            } else {
               this.effects.add(new KillEffect.ActiveEffect(entry.getValue(), currentTime));
               trackIterator.remove();
            }
         }

         RenderSystem.enableBlend();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE, class_4535.ZERO, class_4534.ONE);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, GLOW_TEX);
         Iterator<KillEffect.ActiveEffect> effectIterator = this.effects.iterator();

         while (effectIterator.hasNext()) {
            KillEffect.ActiveEffect effect = effectIterator.next();
            float progress = (float)(currentTime - effect.startTime) / 1500.0F;
            if (progress >= 1.0F) {
               effectIterator.remove();
            } else if (this.mode.is("Kaboom")) {
               this.renderKaboom(event.getMatrices(), effect, mc.field_1773.method_19418().method_19326(), progress);
            } else {
               this.renderEffect(event.getMatrices(), effect, mc.field_1773.method_19418().method_19326(), progress);
            }
         }

         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private void renderEffect(class_4587 matrices, KillEffect.ActiveEffect effect, class_243 cameraPos, float progress) {
      int color = ColorUtils.getThemeColor();
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float globalAlpha = progress < 0.15F ? progress / 0.15F : (progress > 0.75F ? (1.0F - progress) / 0.25F : 1.0F);
      float sliceHeight = 0.1F;

      for (int i = 0; i < 40; i++) {
         float t = i / 40.0F;
         float y = t * 4.0F;
         float radius = 1.0F * class_3532.method_15374((float)(Math.PI * t));
         float sliceAlpha = (1.0F - Math.abs(2.0F * t - 1.0F) * 0.25F) * globalAlpha;
         class_243 pos = effect.position.method_1031(0.0, y, 0.0);
         this.renderGlow(matrices, cameraPos, pos, radius * 2.1F, r, g, b, sliceAlpha * 0.22F);
         this.renderGlow(matrices, cameraPos, pos, radius * 1.15F, r, g, b, sliceAlpha * 0.48F);
         this.renderGlow(matrices, cameraPos, pos, radius * 0.55F, r, g, b, sliceAlpha * 0.85F);
      }

      for (int i = 0; i < 10; i++) {
         float t = i / 10.0F;
         float spread = 1.0F - t;
         float bottomRadius = 3.6F * spread;
         float bottomAlpha = spread * spread * globalAlpha * 0.38F;
         class_243 bPos = effect.position.method_1031(0.0, t * 0.45F, 0.0);
         this.renderGlow(matrices, cameraPos, bPos, bottomRadius, r, g, b, bottomAlpha);
         this.renderGlow(matrices, cameraPos, bPos, bottomRadius * 0.35F, r, g, b, bottomAlpha * 1.7F);
      }
   }

   private void renderKaboom(class_4587 matrices, KillEffect.ActiveEffect effect, class_243 cameraPos, float progress) {
      int color = ColorUtils.getThemeColor();
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float warmR = 1.0F;
      float warmG = 0.52F;
      float warmB = 0.12F;
      float globalAlpha = progress < 0.08F ? progress / 0.08F : (float)Math.pow(1.0F - progress, 1.25);
      float flashT = 1.0F - progress;
      float flashSize = 5.2F * (0.35F + 0.65F * flashT);
      class_243 flashPos = effect.position.method_1031(0.0, 0.25F + 0.9F * flashT, 0.0);
      this.renderGlow(
         matrices,
         cameraPos,
         flashPos,
         flashSize,
         class_3532.method_16439(0.45F, warmR, r),
         class_3532.method_16439(0.45F, warmG, g),
         class_3532.method_16439(0.45F, warmB, b),
         globalAlpha * 0.8F
      );
      this.renderGlow(matrices, cameraPos, flashPos, flashSize * 0.45F, r, g, b, globalAlpha * 0.95F);

      for (int ring = 0; ring < 3; ring++) {
         float delay = ring * 0.13F;
         float rp = class_3532.method_15363((progress - delay) / (1.0F - delay), 0.0F, 1.0F);
         if (!(rp <= 0.0F)) {
            float radius = easeOutCubic(rp) * (4.6F - ring * 0.9F);
            float ringAlpha = (1.0F - rp) * (1.0F - rp) * globalAlpha * (0.5F - ring * 0.11F);
            if (!(ringAlpha <= 0.015F)) {
               int points = 24;
               float lift = (float)Math.sin(rp * (float) Math.PI) * (0.45F - ring * 0.12F) + 0.18F;
               float size = 0.62F * (1.0F - rp * 0.45F);

               for (int k = 0; k < points; k++) {
                  float ang = (float)(k * Math.PI * 2.0 / points) + ring * 0.11F;
                  class_243 p = effect.position.method_1031(class_3532.method_15362(ang) * radius, lift, class_3532.method_15374(ang) * radius);
                  this.renderGlow(matrices, cameraPos, p, size, r, g, b, ringAlpha);
               }
            }
         }
      }

      for (int i = 0; i < 12; i++) {
         float hash = (float)(effect.startTime + i * 1013904223L >> 8 & 65535L) / 65535.0F;
         float ang = hash * (float) (Math.PI * 2);
         float dist = (0.7F + (1.0F - hash) * 1.6F) * easeOutCubic(progress);
         float px = (float)(effect.position.field_1352 + (double)class_3532.method_15362(ang) * dist);
         float pz = (float)(effect.position.field_1350 + (double)class_3532.method_15374(ang) * dist);
         float py = (float)(effect.position.field_1351 + 0.2 + Math.sin(Math.min(progress * 1.15F, 1.0F) * Math.PI) * (1.3F + hash * 1.7F));
         this.renderGlow(
            matrices,
            cameraPos,
            new class_243(px, py, pz),
            0.34F * (1.0F - progress * 0.5F),
            class_3532.method_16439(0.3F, warmR, r),
            class_3532.method_16439(0.3F, warmG, g),
            class_3532.method_16439(0.3F, warmB, b),
            (1.0F - progress) * globalAlpha * 0.7F
         );
      }
   }

   private static float easeOutCubic(float x) {
      return 1.0F - (float)Math.pow(1.0F - x, 3.0);
   }

   private void renderGlow(class_4587 matrices, class_243 cameraPos, class_243 position, float size, float r, float g, float b, float a) {
      if (!(a <= 0.01F)) {
         matrices.method_22903();
         matrices.method_22904(
            position.field_1352 - cameraPos.field_1352, position.field_1351 - cameraPos.field_1351, position.field_1350 - cameraPos.field_1350
         );
         matrices.method_22907(class_7833.field_40716.rotationDegrees(-mc.field_1773.method_19418().method_19330()));
         matrices.method_22907(class_7833.field_40714.rotationDegrees(mc.field_1773.method_19418().method_19329()));
         Matrix4f matrix = matrices.method_23760().method_23761();
         float half = size * 0.5F;
         int rInt = Math.min(255, (int)(r * 255.0F));
         int gInt = Math.min(255, (int)(g * 255.0F));
         int bInt = Math.min(255, (int)(b * 255.0F));
         int aInt = Math.min(255, (int)(a * 255.0F));
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         buffer.method_22918(matrix, -half, -half, 0.0F).method_22913(0.0F, 1.0F).method_1336(rInt, gInt, bInt, aInt);
         buffer.method_22918(matrix, -half, half, 0.0F).method_22913(0.0F, 0.0F).method_1336(rInt, gInt, bInt, aInt);
         buffer.method_22918(matrix, half, half, 0.0F).method_22913(1.0F, 0.0F).method_1336(rInt, gInt, bInt, aInt);
         buffer.method_22918(matrix, half, -half, 0.0F).method_22913(1.0F, 1.0F).method_1336(rInt, gInt, bInt, aInt);
         class_286.method_43433(buffer.method_60800());
         matrices.method_22909();
      }
   }

   private static class ActiveEffect {
      final class_243 position;
      final long startTime;

      ActiveEffect(class_243 position, long startTime) {
         this.position = position;
         this.startTime = startTime;
      }
   }
}
