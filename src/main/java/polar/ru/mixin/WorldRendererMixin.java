package polar.ru.mixin;

import net.minecraft.class_10209;
import net.minecraft.class_243;
import net.minecraft.class_3695;
import net.minecraft.class_4063;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4604;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9922;
import net.minecraft.class_9958;
import net.minecraft.class_9960;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.QClient;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.render.world.WorldShaderRenderer;
import polar.ru.client.modules.impl.render.Chams;
import polar.ru.client.modules.impl.render.CustomRain;
import polar.ru.client.modules.impl.render.Removals;
import polar.ru.client.modules.impl.render.ShaderEsp;
import polar.ru.client.modules.impl.render.Sonar;

@Mixin(class_761.class)
public class WorldRendererMixin implements QClient {
   @Shadow
   @Final
   private class_9960 field_53081;
   private boolean polar$skyHooked = false;

   @Inject(method = "method_62200", at = @At("HEAD"), cancellable = true)
   private void polar$renderSky(class_9909 frameGraphBuilder, class_4184 camera, float tickDelta, class_9958 fog, CallbackInfo ci) {
      this.polar$skyHooked = true;
      WorldShaderRenderer renderer = WorldShaderRenderer.getInstance();
      if (renderer.shouldRender()) {
         class_9916 pass = frameGraphBuilder.method_61911("polar_sky");
         this.field_53081.field_53091 = pass.method_61933(this.field_53081.field_53091);
         pass.method_61929(() -> renderer.render(camera, tickDelta, fog));
         ci.cancel();
      }
   }

   @Inject(method = "method_62200", at = @At("RETURN"))
   private void polar$renderSkyFog(class_9909 frameGraphBuilder, class_4184 camera, float tickDelta, class_9958 fog, CallbackInfo ci) {
      WorldShaderRenderer renderer = WorldShaderRenderer.getInstance();
      if (renderer.shouldRenderFogOnly()) {
         class_9916 pass = frameGraphBuilder.method_61911("polar_sky_fog");
         this.field_53081.field_53091 = pass.method_61933(this.field_53081.field_53091);
         pass.method_61929(() -> renderer.renderFogOnly(camera));
      }
   }

   @Inject(method = "method_62202", at = @At("HEAD"))
   private void polar$renderMainSkyFallback(
      class_9909 frameGraphBuilder,
      class_4604 frustum,
      class_4184 camera,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      class_9958 fog,
      boolean renderBlockOutline,
      boolean renderEntityOutlines,
      class_9779 tickCounter,
      class_3695 profiler,
      CallbackInfo ci
   ) {
      WorldShaderRenderer renderer = WorldShaderRenderer.getInstance();
      if (renderer.shouldRender() && !this.polar$skyHooked) {
         class_9916 pass = frameGraphBuilder.method_61911("polar_sky");
         this.field_53081.field_53091 = pass.method_61933(this.field_53081.field_53091);
         pass.method_61929(() -> renderer.render(camera, tickCounter.method_60637(false), fog));
      } else if (renderer.shouldRenderFogOnly() && !this.polar$skyHooked) {
         class_9916 pass = frameGraphBuilder.method_61911("polar_sky_fog");
         this.field_53081.field_53091 = pass.method_61933(this.field_53081.field_53091);
         pass.method_61929(() -> renderer.renderFogOnly(camera));
      }

      this.polar$skyHooked = false;
   }

   @Inject(method = "method_62201", at = @At("HEAD"), cancellable = true)
   private void polar$renderParticles(class_9909 frameGraphBuilder, class_4184 camera, float tickDelta, class_9958 fog, CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Particles")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_62203", at = @At("HEAD"), cancellable = true)
   private void polar$renderWeather(class_9909 frameGraphBuilder, class_243 pos, float tickDelta, class_9958 fog, CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Weather")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_62209", at = @At("HEAD"), cancellable = true)
   private void polar$addWeatherParticlesAndSound(class_4184 camera, CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Weather")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_62204", at = @At("HEAD"), cancellable = true)
   private void polar$renderClouds(
      class_9909 frameGraphBuilder,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      class_4063 renderMode,
      class_243 cameraPos,
      float ticks,
      int color,
      float cloudHeight,
      CallbackInfo ci
   ) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Clouds")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_62208", at = @At("HEAD"), cancellable = true)
   private void polar$renderBlockEntities(
      class_4587 matrices, class_4598 mainConsumers, class_4598 translucentConsumers, class_4184 camera, float tickDelta, CallbackInfo ci
   ) {
      if (ModuleClass.INSTANCE != null) {
         Removals removals = ModuleClass.removals;
         if (removals != null && removals.isEnabled("Block Entities")) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_22710", at = @At("RETURN"))
   private void render(
      class_9922 allocator,
      class_9779 tickCounter,
      boolean renderBlockOutline,
      class_4184 camera,
      class_757 gameRenderer,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      Sonar sonar = ModuleClass.INSTANCE != null ? ModuleClass.sonar : null;
      boolean has3DListeners = EventInvoker.hasListeners(Event3DRender.class);
      boolean renderSonar = sonar != null && (sonar.isEnable() || sonar.shouldRenderWave());
      if (has3DListeners || renderSonar) {
         class_10209.method_64146().method_15405("polar_renderWorld");
         class_4587 matrices = new class_4587();
         matrices.method_34425(positionMatrix);
         if (has3DListeners) {
            new Event3DRender(matrices, positionMatrix, projectionMatrix, camera, tickCounter.method_60637(false)).call();
         }

         CustomRain.renderHook(camera);
         if (renderSonar) {
            sonar.renderFromMixin(positionMatrix, projectionMatrix, camera.method_19326());
         }
      }
   }

   @Inject(method = "method_3254", at = @At("HEAD"), cancellable = true)
   private void polar$drawEntityOutlinesFramebuffer(CallbackInfo ci) {
      if (ModuleClass.INSTANCE != null) {
         ShaderEsp shaderEsp = ModuleClass.shaderEsp;
         if (shaderEsp != null && shaderEsp.isEnable()) {
            ci.cancel();
         } else {
            Chams chams = ModuleClass.chams;
            if (chams != null && chams.shouldHideOutlineFramebuffer()) {
               ci.cancel();
            }
         }
      }
   }

   @Inject(method = "method_22712", at = @At("HEAD"), cancellable = true)
   public void onDrawBlockOutline(CallbackInfo ci) {
      if (ModuleClass.blockOverlay != null && ModuleClass.blockOverlay.isEnable()) {
         ci.cancel();
      }
   }
}
