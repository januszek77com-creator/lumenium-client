package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_10142;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.Aura;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class TargetESP extends Module {
   public static TargetESP INSTANCE = new TargetESP();
   private static final float GHOST_ALPHA_MULT = 0.6F;
   private static final float CELKA_SPEED_MULT = 1.2F;
   private static final float SCALE_FACTOR = 0.007F;
   static final long CUBE_ATTACH_LIFE_MS = 560L;
   static final long CUBE_FADE_LIFE_MS = 320L;
   static final int MAX_CUBE_PARTICLES = 72;
   static final byte[][] CUBE_EDGES = new byte[][]{
      {-1, -1, -1, 1, -1, -1},
      {1, -1, -1, 1, -1, 1},
      {1, -1, 1, -1, -1, 1},
      {-1, -1, 1, -1, -1, -1},
      {-1, 1, -1, 1, 1, -1},
      {1, 1, -1, 1, 1, 1},
      {1, 1, 1, -1, 1, 1},
      {-1, 1, 1, -1, 1, -1},
      {-1, -1, -1, -1, 1, -1},
      {1, -1, -1, 1, 1, -1},
      {1, -1, 1, 1, 1, 1},
      {-1, -1, 1, -1, 1, 1}
   };
   private final ModeSetting mode = new ModeSetting(
      "Mode", "Image 1", "Image 1", "Image 2", "Ring", "Ring 2", "Souls", "Target", "Chains", "Cubes", "Crystals", "Kraken", "Soul Target"
   );
   private final FloatSetting size = new FloatSetting("Size", 1.15F, 0.6F, 2.5F, 0.05F);
   private final FloatSetting ringRadius = new FloatSetting("Ring Radius", 0.5F, 0.3F, 1.5F, 0.05F);
   private final FloatSetting ringSpeed = new FloatSetting("Ring Speed", 1.0F, 0.3F, 3.0F, 0.1F);
   private final FloatSetting rotateSpeed = new FloatSetting("Rotation Speed", 1.2F, 0.2F, 4.0F, 0.05F);
   private final BooleanSetting hurtColor = new BooleanSetting("Coloring On Hit", true);
   private final BooleanSetting saturationMode = new BooleanSetting("Saturation Mode", true);
   private final FloatSetting bmwGhostCount = new FloatSetting("Ghost Count", 3.0F, 2.0F, 5.0F, 1.0F);
   private final FloatSetting bmwGhostLife = new FloatSetting("Lifetime (ms)", 350.0F, 150.0F, 500.0F, 25.0F);
   private final FloatSetting bmwStrengthXZ = new FloatSetting("XZ Cycle", 2000.0F, 1000.0F, 5000.0F, 100.0F);
   private final FloatSetting bmwStrengthY = new FloatSetting("Y Cycle", 1700.0F, 1000.0F, 5000.0F, 100.0F);
   private float appearValue = 0.0F;
   private float scaleValue = 0.0F;
   private float rotProgress = 0.0F;
   private float rotFrom = -280.0F;
   private float rotTo = 280.0F;
   private long lastRotateUpdate = System.currentTimeMillis();
   private class_1309 lastTarget = null;
   private class_1309 lastHandledTarget = null;
   private class_243 lastTargetPos = null;
   private float lastTargetHeight = 1.8F;
   private float lastTargetWidth = 0.6F;
   private final CopyOnWriteArrayList<TargetESP.GlowPoint> bmwPoints = new CopyOnWriteArrayList<>();
   private final CopyOnWriteArrayList<TargetESP.GlowPoint> followGhostPoints = new CopyOnWriteArrayList<>();
   private float crystalRotationAngle = 0.0F;
   private float crystalAnimation = 0.0F;
   private float spawnAccumulator = 0.0F;
   private long lastCubeTime = 0L;
   private final ArrayList<CubeParticle> cubeParticles = new ArrayList<>();
   private final ArrayList<CubeParticle> renderCubeParticles = new ArrayList<>();
   private static final float SPAWN_INTERVAL = 0.022F;
   private static final int PARTICLES_PER_SPAWN = 1;
   private float ring2Angle = 0.0F;
   private long ring2LastUpdateMs = 0L;
   private static final int RING2_GLOW_MAX = 8192;
   private static final long RING2_GLOW_LIFE = 400L;
   private final float[] ring2GlowX = new float[8192];
   private final float[] ring2GlowY = new float[8192];
   private final float[] ring2GlowZ = new float[8192];
   private final long[] ring2GlowTime = new long[8192];
   private final int[] ring2GlowHue = new int[8192];
   private int ring2GlowHead = 0;
   private int ring2GlowCount = 0;
   private float chainSpawnAnimation = 0.0F;
   private class_243 chainLastRenderPosition = null;
   private class_1309 chainLastTarget = null;

   public TargetESP() {
      super("TargetESP", "Target highlight and effects", Module.ModuleCategory.RENDER);
      this.mode.addMode("Souls 2");
      this.mode.addMode("Dots");
      this.size.visible(this::isImageMode);
      this.rotateSpeed.visible(this::isImageMode);
      this.saturationMode.visible(() -> this.isImageMode() || this.mode.is("Ring 2") || this.mode.is("Chains"));
      this.bmwGhostCount.visible(() -> this.mode.is("Rider") || this.mode.is("Soul Target"));
      this.bmwGhostLife.visible(() -> this.mode.is("Rider") || this.mode.is("Soul Target"));
      this.bmwStrengthXZ.visible(() -> this.mode.is("Rider") || this.mode.is("Soul Target"));
      this.bmwStrengthY.visible(() -> this.mode.is("Rider") || this.mode.is("Soul Target"));
      this.ringRadius.visible(() -> this.mode.is("Ring"));
      this.ringSpeed.visible(() -> this.mode.is("Ring"));
      this.addSettings(
         this.mode,
         this.size,
         this.rotateSpeed,
         this.hurtColor,
         this.saturationMode,
         this.ringRadius,
         this.ringSpeed,
         this.bmwGhostCount,
         this.bmwGhostLife,
         this.bmwStrengthXZ,
         this.bmwStrengthY
      );
   }

   @Override
   public void onDisable() {
      this.appearValue = 0.0F;
      this.scaleValue = 0.0F;
      this.lastTarget = null;
      this.lastHandledTarget = null;
      this.lastTargetPos = null;
      this.rotProgress = 0.0F;
      this.rotFrom = -280.0F;
      this.rotTo = 280.0F;
      this.bmwPoints.clear();
      this.followGhostPoints.clear();
      this.crystalRotationAngle = 0.0F;
      this.crystalAnimation = 0.0F;
      this.spawnAccumulator = 0.0F;
      this.lastCubeTime = 0L;
      this.cubeParticles.clear();
      this.renderCubeParticles.clear();
      this.ring2Angle = 0.0F;
      this.ring2GlowCount = 0;
      this.ring2GlowHead = 0;
      this.ring2LastUpdateMs = 0L;
      this.chainSpawnAnimation = 0.0F;
      this.chainLastRenderPosition = null;
      this.chainLastTarget = null;
      super.onDisable();
   }

   private boolean isImageMode() {
      return this.mode.is("Image 1") || this.mode.is("Image 2");
   }

   private class_2960 getCaptureTexture() {
      return this.mode.is("Image 2")
         ? class_2960.method_60655("lumenium", "textures/targetesp/targetesp_3.png")
         : class_2960.method_60655("lumenium", "textures/targetesp/targetesp_2.png");
   }

   private class_2960 getBloomTexture() {
      return class_2960.method_60655("lumenium", "textures/targetesp/bloom.png");
   }

   private int getESPColor() {
      int var1 = ColorUtils.getThemeColor();
      if ((var1 >> 24 & 0xFF) == 0) {
         var1 |= -16777216;
      }

      return var1;
   }

   private float animateTo(float var1, float var2, float var3) {
      if (var1 < var2) {
         var1 = Math.min(var1 + var3, var2);
      } else if (var1 > var2) {
         var1 = Math.max(var1 - var3, var2);
      }

      return var1;
   }

   private float getDistanceScale(class_243 var1, double var2, double var4, double var6) {
      double var8 = var2 - var1.field_1352;
      double var10 = var4 - var1.field_1351;
      double var12 = var6 - var1.field_1350;
      double var14 = Math.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
      return (float)Math.max(0.1, var14 * 0.007F);
   }

   @EventLink(priority = -100)
   public void onRender3D(Event3DRender var1) {
      if (mc != null && mc.field_1724 != null && mc.field_1687 != null) {
         Aura var2 = ModuleClass.aura;
         boolean var3 = var2 != null && var2.isEnable();
         class_1309 var4 = var3 ? var2.getTarget() : null;
         if (var4 == null && mc.field_1692 instanceof class_1309 var21 && !var21.method_31481() && var21.method_5805()) {
            var4 = var21;
         }

         boolean var5 = var4 != null && var4.method_5805();
         float var6 = 0.05F;
         this.appearValue = this.animateTo(this.appearValue, var5 ? 1.0F : 0.0F, var6);
         this.scaleValue = this.animateTo(this.scaleValue, var5 ? 1.0F : 0.5F, var6);
         if (var5) {
            this.lastTarget = var4;
            this.lastHandledTarget = var4;
         }

         if (this.isCrystalMode()) {
            float var7 = var5 ? 0.045F : 0.03F;
            this.crystalAnimation = this.animateTo(this.crystalAnimation, var5 ? 1.0F : 0.0F, var7);
            if (var5) {
               this.crystalRotationAngle += 0.35F;
            }
         }

         if (!(this.appearValue <= 0.001F) || var5 || this.isCrystalMode() && !(this.crystalAnimation <= 0.001F)) {
            if (var5 && var4 != null) {
               float var22 = var1.getTickDelta();
               this.lastTargetPos = new class_243(
                  class_3532.method_16436(var22, var4.field_6038, var4.method_23317()),
                  class_3532.method_16436(var22, var4.field_5971, var4.method_23318()),
                  class_3532.method_16436(var22, var4.field_5989, var4.method_23321())
               );
               this.lastTargetHeight = var4.method_17682();
               this.lastTargetWidth = var4.method_17681();
            }

            if (this.lastTargetPos != null) {
               if (this.mode.is("Rider")) {
                  if (var5 && var4 != null) {
                     this.addBMWGhosts(
                        var4,
                        var1.getTickDelta(),
                        Math.max(1, Math.round(this.bmwGhostCount.getValue().floatValue())),
                        Math.max(1, Math.round(this.bmwGhostLife.getValue().floatValue())),
                        this.getESPColor()
                     );
                  }

                  this.bmwPoints.removeIf(TargetESP.GlowPoint::shouldRemove);
                  this.drawBMW3D(var1);
               } else if (this.mode.is("Crystals")) {
                  class_1309 var23 = var5 ? var4 : this.lastTarget;
                  if ((var23 != null || this.lastTargetPos != null) && this.crystalAnimation > 0.01F) {
                     this.renderCrystals3D(var1.getMatrices(), var23, var1.getTickDelta());
                  }
               } else if (this.mode.is("Soul Target")) {
                  this.renderFollowingGhosts(var1, var4, var5);
               } else {
                  if (this.isImageMode()) {
                     this.renderMarker3D(var1);
                  }

                  if (this.mode.is("Dots")) {
                     this.drawTargetPoints3D(var1);
                  }

                  if (this.mode.is("Souls 2")) {
                     this.drawSouls2_3D(var1);
                  }

                  if (this.mode.is("Souls")) {
                     this.drawSouls3D(var1);
                  }

                  if (this.mode.is("Ghosts")) {
                     this.drawCelka3D(var1);
                  }

                  if (this.mode.is("Ring")) {
                     this.drawRing3D(var1);
                  }

                  if (this.mode.is("Ring 2")) {
                     this.drawRing2_3D(var1);
                  }

                  if (this.mode.is("Target")) {
                     this.drawCelka2_3D(var1);
                  }

                  if (this.mode.is("Chains")) {
                     this.drawChains3D(var1, var4, var5);
                  }

                  if (this.mode.is("Cubes")) {
                     this.renderCubes(var1, var4, var5);
                  }

                  if (this.mode.is("Kraken")) {
                     this.renderKraken(var1, var4, var5);
                  }
               }
            }
         } else {
            this.lastTarget = null;
            this.lastTargetPos = null;
         }
      }
   }

   private void renderKraken(Event3DRender var1, class_1309 var2, boolean var3) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         class_1309 var4 = var3 ? var2 : this.lastTarget;
         class_243 var5;
         float var6;
         if (var4 != null && var4.method_5805()) {
            float var7 = var1.getTickDelta();
            var5 = new class_243(
               class_3532.method_16436(var7, var4.field_6038, var4.method_23317()),
               class_3532.method_16436(var7, var4.field_5971, var4.method_23318()),
               class_3532.method_16436(var7, var4.field_5989, var4.method_23321())
            );
            var6 = var4.method_17682();
         } else {
            var5 = this.lastTargetPos;
            var6 = this.lastTargetHeight;
         }

         class_243 var55 = mc.field_1773.method_19418().method_19326();
         float var8 = this.getHurtPC(var4);
         int var9 = this.overCol(this.multAlpha(ColorUtils.getThemeColor(0), this.appearValue), this.multAlpha(this.getSoftRedColor(), this.appearValue), var8);
         int var10 = this.overCol(
            this.multAlpha(ColorUtils.getThemeColor(90), this.appearValue), this.multAlpha(this.getSoftRedColor(), this.appearValue), var8
         );
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());
         byte var11 = 4;
         byte var12 = 70;
         float var13 = var6 * 1.2F;
         float var14 = 0.3F;
         float var15 = 0.7F;
         float var16 = 0.4F;
         long var17 = 600L;
         float var19 = 0.45F;
         long var20 = System.currentTimeMillis();
         double var22 = var20 * 5.0E-4;

         for (int var24 = 0; var24 < 4; var24++) {
            long var25 = var20 + var24 * 600L / 3L;
            double var27 = var25 % 600L / 600.0 * Math.PI * 2.0;
            double var29 = Math.sin(var27);
            double var31 = var24 / 4.0 * Math.PI * 2.0 + (Math.PI / 4) + var22;
            class_243 var33 = new class_243(Math.cos(var31), 0.0, Math.sin(var31));
            class_243 var34 = new class_243(-var33.field_1350, 0.0, var33.field_1352);

            for (int var35 = 0; var35 < 70; var35++) {
               float var36 = var35 / 69.0F;
               double var37 = Math.sin(var36 * Math.PI) * 0.4F;
               double var39 = var5.field_1352 + var33.field_1352 * (0.3F + var37);
               double var41 = var5.field_1350 + var33.field_1350 * (0.3F + var37);
               double var43 = var5.field_1351 + var36 * var13;
               double var45 = var36 * var36;
               double var47 = var34.field_1352 * var29 * 0.45F * var45;
               double var49 = var34.field_1350 * var29 * 0.45F * var45;
               float var51 = (float)Math.pow(1.0F - var36, 1.5);
               float var52 = 0.7F * var51 / 1.5F;
               if (!(var52 < 0.05F)) {
                  float var53 = (1.0F - var36 * 0.5F) * this.appearValue;
                  int var54 = this.setAlpha(this.overCol(var9, var10, var36), var53);
                  this.drawStaticBillboard(var1.getMatrices(), var55, var39 + var47, var43, var41 + var49, var52, var54, 0.0F);
               }
            }
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void renderCubes(Event3DRender var1, class_1309 var2, boolean var3) {
      long var4 = System.currentTimeMillis();
      if (this.lastCubeTime == 0L) {
         this.lastCubeTime = var4;
      }

      float var6 = Math.min((float)(var4 - this.lastCubeTime) / 1000.0F, 0.1F);
      this.lastCubeTime = var4;
      if (Float.isFinite(var6) && mc.field_1773 != null && mc.field_1773.method_19418() != null) {
         if (var3 && var2 != null) {
            this.lastTarget = var2;
            this.spawnAccumulator += var6;

            while (this.spawnAccumulator >= 0.022F) {
               this.spawnAccumulator -= 0.022F;
               if (this.cubeParticles.size() >= 72) {
                  break;
               }

               for (int var7 = 0; var7 < 1; var7++) {
                  double var8 = Math.random() * 360.0;
                  double var10 = Math.cos(Math.toRadians(var8)) * 0.7;
                  double var12 = 0.02 + Math.random() * 0.1;
                  double var14 = Math.sin(Math.toRadians(var8)) * 0.7;
                  this.cubeParticles.add(new CubeParticle(var2, var10, var12, var14));
               }
            }
         } else {
            this.spawnAccumulator = 0.0F;
         }

         this.renderCubeParticles.clear();

         for (int var32 = this.cubeParticles.size() - 1; var32 >= 0; var32--) {
            CubeParticle var34 = this.cubeParticles.get(var32);

            try {
               var34.update(var6, var4, var3 ? var2 : null);
               if (var34.shouldRemove(var4)) {
                  this.cubeParticles.remove(var32);
               } else {
                  this.renderCubeParticles.add(var34);
               }
            } catch (Throwable var31) {
               this.cubeParticles.remove(var32);
            }
         }

         if (!this.renderCubeParticles.isEmpty()) {
            float var33 = var1.getTickDelta();
            class_4587 var35 = var1.getMatrices();
            class_243 var9 = mc.field_1773.method_19418().method_19326();
            class_1309 var36 = var3 ? var2 : this.lastTarget;
            float var11 = this.getHurtPC(var36);
            int var37 = this.getESPColor();
            int var13 = this.getSoftRedColor();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.blendFunc(770, 1);
            RenderSystem.setShader(class_10142.field_53876);
            class_287 var38 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
            boolean var15 = false;
            int var16 = 0;

            for (int var17 = this.renderCubeParticles.size(); var16 < var17; var16++) {
               CubeParticle var18 = this.renderCubeParticles.get(var16);

               try {
                  int var19 = var18.getRenderColor(var37, var13, var11, var4);
                  if ((var19 >> 24 & 0xFF) > 0 && var18.appendCubeFaces(var38, var35, var9, var33, var19)) {
                     var15 = true;
                  }
               } catch (Throwable var30) {
               }
            }

            if (var15) {
               class_286.method_43433(var38.method_60800());
            }

            class_287 var39 = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
            boolean var40 = false;
            int var41 = 0;

            for (int var20 = this.renderCubeParticles.size(); var41 < var20; var41++) {
               CubeParticle var21 = this.renderCubeParticles.get(var41);

               try {
                  int var22 = var21.getRenderColor(var37, var13, var11, var4);
                  if ((var22 >> 24 & 0xFF) > 0 && var21.appendCubeLines(var39, var35, var9, var33, var22)) {
                     var40 = true;
                  }
               } catch (Throwable var29) {
               }
            }

            if (var40) {
               class_286.method_43433(var39.method_60800());
            }

            RenderSystem.setShader(class_10142.field_53880);
            RenderSystem.setShaderTexture(0, this.getBloomTexture());
            class_287 var42 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
            boolean var43 = false;
            float var44 = mc.field_1773.method_19418().method_19330();
            float var23 = mc.field_1773.method_19418().method_19329();
            int var24 = 0;

            for (int var25 = this.renderCubeParticles.size(); var24 < var25; var24++) {
               CubeParticle var26 = this.renderCubeParticles.get(var24);

               try {
                  int var27 = var26.getRenderColor(var37, var13, var11, var4);
                  if (var26.appendBloom(var42, var35, var9, var44, var23, var33, var27, var4)) {
                     var43 = true;
                  }
               } catch (Throwable var28) {
               }
            }

            if (var43) {
               class_286.method_43433(var42.method_60800());
            }

            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
         }
      }
   }

   private void drawRing3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         float var2 = mc.method_61966().method_60637(true);
         class_1309 var3 = this.lastTarget;
         class_243 var4;
         float var5;
         if (var3 != null && var3.method_5805()) {
            var4 = new class_243(
               class_3532.method_16436(var2, var3.field_6038, var3.method_23317()),
               class_3532.method_16436(var2, var3.field_5971, var3.method_23318()),
               class_3532.method_16436(var2, var3.field_5989, var3.method_23321())
            );
            var5 = var3.method_17682();
         } else {
            var4 = this.lastTargetPos;
            var5 = this.lastTargetHeight;
         }

         class_243 var6 = mc.field_1773.method_19418().method_19326();
         double var7 = var4.field_1352 - var6.field_1352;
         double var9 = var4.field_1351 - var6.field_1351;
         double var11 = var4.field_1350 - var6.field_1350;
         double var13 = 2000.0 / this.ringSpeed.get();
         double var15 = System.currentTimeMillis() % (long)var13;
         boolean var17 = var15 > var13 / 2.0;
         double var18 = var15 / (var13 / 2.0);
         if (var17) {
            var18--;
         } else {
            var18 = 1.0 - var18;
         }

         var18 = var18 < 0.5 ? 2.0 * var18 * var18 : 1.0 - Math.pow(-2.0 * var18 + 2.0, 2.0) / 2.0;
         double var20 = var5 / 1.2 * (var18 > 0.5 ? 1.0 - var18 : var18) * (var17 ? -1 : 1);
         int var22 = this.getESPColor();
         float var23 = this.getHurtPC(var3);
         int var24 = this.getSoftRedColor();
         int var25 = this.overCol(var22, var24, var23);
         int var26 = this.setAlpha(var25, 0.88235295F * this.appearValue);
         int var27 = this.setAlpha(var25, 0.003921569F * this.appearValue);
         int var28 = this.setAlpha(var25, this.appearValue);
         double var29 = this.ringRadius.get();
         class_4587 var31 = var1.getMatrices();
         Matrix4f var32 = var31.method_23760().method_23761();
         RenderSystem.depthMask(false);
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.disableCull();
         RenderSystem.setShader(class_10142.field_53876);
         class_287 var33 = class_289.method_1348().method_60827(class_5596.field_27380, class_290.field_1576);

         for (int var34 = 0; var34 <= 360; var34++) {
            double var35 = Math.toRadians(var34);
            float var37 = (float)(var7 + Math.cos(var35) * var29);
            float var38 = (float)(var11 + Math.sin(var35) * var29);
            float var39 = (float)(var9 + var5 * var18);
            float var40 = (float)(var9 + var5 * var18 + var20);
            var33.method_22918(var32, var37, var39, var38).method_39415(var26);
            var33.method_22918(var32, var37, var40, var38).method_39415(var27);
         }

         class_286.method_43433(var33.method_60800());
         RenderSystem.lineWidth(1.5F);
         class_287 var43 = class_289.method_1348().method_60827(class_5596.field_29345, class_290.field_1576);

         for (int var44 = 0; var44 <= 360; var44++) {
            double var36 = Math.toRadians(var44);
            float var45 = (float)(var7 + Math.cos(var36) * var29);
            float var46 = (float)(var11 + Math.sin(var36) * var29);
            float var47 = (float)(var9 + var5 * var18);
            var43.method_22918(var32, var45, var47, var46).method_39415(var28);
         }

         class_286.method_43433(var43.method_60800());
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
      }
   }

   private int setAlpha(int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      return var1 & 16777215 | (int)(var2 * 255.0F) << 24;
   }

   @EventLink(priority = -100)
   public void onRender2D(EventRender.Default var1) {
      if (this.mode.is("Crystals") && !(this.crystalAnimation <= 0.001F) && this.lastTargetPos != null) {
         class_1309 var2 = this.lastTarget != null && this.lastTarget.method_5805() ? this.lastTarget : null;
         this.drawCrystalGlow2D(var1.getContext().method_51448(), var2);
      }
   }

   private int multAlpha(int var1, float var2) {
      int var3 = (int)((var1 >> 24 & 0xFF) * var2);
      var3 = Math.max(0, Math.min(255, var3));
      return var3 << 24 | var1 & 16777215;
   }

   private int replAlpha(int var1, int var2) {
      var2 = Math.max(0, Math.min(255, var2));
      return var2 << 24 | var1 & 16777215;
   }

   int overCol(int var1, int var2, float var3) {
      var3 = Math.max(0.0F, Math.min(1.0F, var3));
      int var4 = var1 >> 16 & 0xFF;
      int var5 = var1 >> 8 & 0xFF;
      int var6 = var1 & 0xFF;
      int var7 = var1 >> 24 & 0xFF;
      int var8 = var2 >> 16 & 0xFF;
      int var9 = var2 >> 8 & 0xFF;
      int var10 = var2 & 0xFF;
      int var11 = var2 >> 24 & 0xFF;
      int var12 = (int)(var4 + (var8 - var4) * var3);
      int var13 = (int)(var5 + (var9 - var5) * var3);
      int var14 = (int)(var6 + (var10 - var6) * var3);
      int var15 = (int)(var7 + (var11 - var7) * var3);
      return var15 << 24 | var12 << 16 | var13 << 8 | var14;
   }

   private int getSoftRedColor() {
      return ColorUtils.rgb(255, 180, 180);
   }

   private float getHurtPC(class_1309 var1) {
      if (this.hurtColor.isState() && var1 != null) {
         float var2 = mc != null ? mc.method_61966().method_60637(true) : 0.0F;
         float var3 = class_3532.method_15363(var1.field_6235 - var2, 0.0F, 10.0F);
         float var4 = var3 / 10.0F;
         return var4 * var4 * (3.0F - 2.0F * var4);
      } else {
         return 0.0F;
      }
   }

   private void drawBillboard(class_4587 var1, class_243 var2, double var3, double var5, double var7, float var9, int var10, float var11) {
      float var12 = this.getDistanceScale(var2, var3, var5, var7);
      float var13 = var9 * var12 * 0.5F;
      this.drawBillboardInternal(var1, var2, var3, var5, var7, var13, var10, var11);
   }

   private void drawStaticBillboard(class_4587 var1, class_243 var2, double var3, double var5, double var7, float var9, int var10, float var11) {
      float var12 = var9 * 0.5F;
      this.drawBillboardInternal(var1, var2, var3, var5, var7, var12, var10, var11);
   }

   private void drawBillboardInternal(class_4587 var1, class_243 var2, double var3, double var5, double var7, float var9, int var10, float var11) {
      int var12 = var10 >> 16 & 0xFF;
      int var13 = var10 >> 8 & 0xFF;
      int var14 = var10 & 0xFF;
      int var15 = var10 >> 24 & 0xFF;
      if (var15 > 0) {
         var1.method_22903();
         var1.method_22904(var3 - var2.field_1352, var5 - var2.field_1351, var7 - var2.field_1350);
         var1.method_22907(class_7833.field_40716.rotationDegrees(-mc.field_1773.method_19418().method_19330()));
         var1.method_22907(class_7833.field_40714.rotationDegrees(mc.field_1773.method_19418().method_19329()));
         if (var11 != 0.0F) {
            var1.method_22907(class_7833.field_40718.rotationDegrees(var11));
         }

         Matrix4f var16 = var1.method_23760().method_23761();
         class_287 var17 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         var17.method_22918(var16, -var9, -var9, 0.0F).method_22913(0.0F, 1.0F).method_1336(var12, var13, var14, var15);
         var17.method_22918(var16, -var9, var9, 0.0F).method_22913(0.0F, 0.0F).method_1336(var12, var13, var14, var15);
         var17.method_22918(var16, var9, var9, 0.0F).method_22913(1.0F, 0.0F).method_1336(var12, var13, var14, var15);
         var17.method_22918(var16, var9, -var9, 0.0F).method_22913(1.0F, 1.0F).method_1336(var12, var13, var14, var15);
         class_286.method_43433(var17.method_60800());
         var1.method_22909();
      }
   }

   private void renderMarker3D(Event3DRender var1) {
      if (this.lastTargetPos != null && !(this.appearValue <= 0.001F)) {
         class_243 var2 = mc.field_1773.method_19418().method_19326();
         double var3 = this.lastTargetPos.field_1352;
         double var5 = this.lastTargetPos.field_1351 + (this.lastTargetHeight + 0.4F) * 0.5F;
         double var7 = this.lastTargetPos.field_1350;
         float var9 = this.size.getValue().floatValue() * 12.0F;
         float var10 = var9 * this.scaleValue;
         long var11 = System.currentTimeMillis();
         float var13 = Math.max(0.001F, (float)(var11 - this.lastRotateUpdate) / 1000.0F);
         this.lastRotateUpdate = var11;
         float var14 = Math.max(0.35F, 2.2F / this.rotateSpeed.getValue().floatValue());

         for (this.rotProgress += var13 / var14; this.rotProgress >= 1.0F; this.rotTo = this.rotTo > 0.0F ? -280.0F : 280.0F) {
            this.rotProgress--;
            this.rotFrom = this.rotTo;
         }

         float var15 = (float)Easings.SINE_IN_OUT.ease(this.rotProgress);
         float var16 = class_3532.method_16439(var15, this.rotFrom, this.rotTo);
         float var17 = this.getHurtPC(this.lastTarget);
         int var18 = this.multAlpha(this.getESPColor(), this.appearValue);
         int var19 = this.multAlpha(this.getSoftRedColor(), this.appearValue);
         int var20 = this.overCol(var18, var19, var17);
         RenderSystem.enableBlend();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getCaptureTexture());
         this.drawBillboard(var1.getMatrices(), var2, var3, var5, var7, var10, var20, var16);
         if (this.saturationMode.isState()) {
            this.drawBillboard(var1.getMatrices(), var2, var3, var5, var7, var10, var20, var16);
         }

         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private void drawSouls3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         float var2 = mc.method_61966().method_60637(true);
         class_1309 var3 = this.lastTarget;
         class_243 var4;
         float var5;
         if (var3 != null && var3.method_5805()) {
            var4 = new class_243(
               class_3532.method_16436(var2, var3.field_6038, var3.method_23317()),
               class_3532.method_16436(var2, var3.field_5971, var3.method_23318()),
               class_3532.method_16436(var2, var3.field_5989, var3.method_23321())
            );
            var5 = var3.method_17682();
         } else {
            var4 = this.lastTargetPos;
            var5 = this.lastTargetHeight;
         }

         class_243 var6 = mc.field_1773.method_19418().method_19326();
         double var7 = var4.field_1352;
         double var9 = var4.field_1351 + var5 / 2.0F;
         double var11 = var4.field_1350;
         double var13 = 0.7;
         float var15 = 4.0F;
         long var16 = System.currentTimeMillis();
         float var18 = this.getHurtPC(var3);
         int var19 = this.getESPColor();
         int var20 = this.getSoftRedColor();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());
         class_4587 var21 = var1.getMatrices();

         for (int var22 = 0; var22 < 20; var22++) {
            float var23 = 1.0F - var22 / 20.0F * 0.7F;
            double var24 = 0.15 * (var16 - var22 * 10.0) / 25.0;
            double var26 = Math.sin(var24) * var13;
            double var28 = Math.cos(var24) * var13;
            double var30 = var7 + var26;
            double var32 = var9 + var28;
            double var34 = var11 - var28;
            float var36 = var15 * var23;
            float var37 = this.appearValue * 0.6F;
            int var38 = this.multAlpha(var19, var37 * this.appearValue);
            int var39 = this.multAlpha(var20, var37 * this.appearValue);
            int var40 = this.overCol(var38, var39, var18);
            this.drawStaticBillboard(var21, var6, var30, var32, var34, var36 * 0.12F, var40, 0.0F);
            int var41 = this.multAlpha(var40, 0.45F);
            this.drawStaticBillboard(var21, var6, var30, var32, var34, var36 * 0.21F, var41, 0.0F);
         }

         for (int var42 = 0; var42 < 20; var42++) {
            float var44 = 1.0F - var42 / 20.0F * 0.7F;
            double var46 = 0.15 * (var16 - var42 * 10.0) / 25.0;
            double var48 = Math.sin(var46) * var13;
            double var50 = Math.cos(var46) * var13;
            double var52 = var7 - var48;
            double var54 = var9 + var48;
            double var56 = var11 - var50;
            float var58 = var15 * var44;
            float var60 = this.appearValue * 0.6F;
            int var62 = this.multAlpha(var19, var60 * this.appearValue);
            int var64 = this.multAlpha(this.getSoftRedColor(), var60 * this.appearValue);
            int var66 = this.overCol(var62, var64, var18);
            this.drawStaticBillboard(var21, var6, var52, var54, var56, var58 * 0.12F, var66, 0.0F);
            int var68 = this.multAlpha(var66, 0.45F);
            this.drawStaticBillboard(var21, var6, var52, var54, var56, var58 * 0.21F, var68, 0.0F);
         }

         for (int var43 = 0; var43 < 20; var43++) {
            float var45 = 1.0F - var43 / 20.0F * 0.7F;
            double var47 = 0.15 * (var16 - var43 * 10.0) / 25.0;
            double var49 = Math.sin(var47) * var13;
            double var51 = Math.cos(var47) * var13;
            double var53 = var7 - var49;
            double var55 = var9 - var49;
            double var57 = var11 + var51;
            float var59 = var15 * var45;
            float var61 = this.appearValue * 0.6F;
            int var63 = this.multAlpha(var19, var61 * this.appearValue);
            int var65 = this.multAlpha(var20, var61 * this.appearValue);
            int var67 = this.overCol(var63, var65, var18);
            this.drawStaticBillboard(var21, var6, var53, var55, var57, var59 * 0.12F, var67, 0.0F);
            int var69 = this.multAlpha(var67, 0.45F);
            this.drawStaticBillboard(var21, var6, var53, var55, var57, var59 * 0.21F, var69, 0.0F);
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void drawTargetPoints3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         class_1309 var2 = this.lastTarget;
         class_243 var3 = this.lastTargetPos;
         float var4 = this.lastTargetHeight;
         if (var2 != null && var2.method_5805()) {
            float var5 = var1.getTickDelta();
            var3 = new class_243(
               class_3532.method_16436(var5, var2.field_6038, var2.method_23317()),
               class_3532.method_16436(var5, var2.field_5971, var2.method_23318()),
               class_3532.method_16436(var5, var2.field_5989, var2.method_23321())
            );
            var4 = var2.method_17682();
         }

         float var22 = this.appearValue * this.appearValue * (3.0F - 2.0F * this.appearValue);
         int var6 = this.getESPColor();
         int var7 = this.getSoftRedColor();
         int var8 = this.overCol(this.multAlpha(var6, var22), this.multAlpha(var7, var22), this.getHurtPC(var2));
         class_243 var9 = var1.getCamera().method_19326();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());
         double var10 = var3.field_1352;
         double var12 = var3.field_1350;
         double[] var14 = new double[]{var4 * 0.87, var4 * 0.52, var4 * 0.16};

         for (double var18 : var14) {
            double var20 = var3.field_1351 + var18;
            this.drawStaticBillboard(var1.getMatrices(), var9, var10, var20, var12, 0.82F * var22, this.multAlpha(var8, 0.3F), 0.0F);
            this.drawStaticBillboard(var1.getMatrices(), var9, var10, var20, var12, 0.32F * var22, var8, 0.0F);
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void drawSouls2_3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         class_1309 var2 = this.lastTarget;
         class_243 var3 = this.lastTargetPos;
         float var4 = this.lastTargetHeight;
         if (var2 != null && var2.method_5805()) {
            float var5 = var1.getTickDelta();
            var3 = new class_243(
               class_3532.method_16436(var5, var2.field_6038, var2.method_23317()),
               class_3532.method_16436(var5, var2.field_5971, var2.method_23318()),
               class_3532.method_16436(var5, var2.field_5989, var2.method_23321())
            );
            var4 = var2.method_17682();
         }

         class_243 var25 = var1.getCamera().method_19326();
         float var6 = (float)System.currentTimeMillis() * 45.0F / 4800.0F;
         float var7 = this.getHurtPC(var2);
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());
         byte var8 = 17;

         for (int var9 = 0; var9 < 3; var9++) {
            int var10 = var9 * 3;
            int var11 = var10 * var10;

            for (int var12 = 0; var12 < var8; var12++) {
               float var13 = var6 + var12 * 0.1F;
               double var14 = var3.field_1352 + 0.8F * class_3532.method_15374(var13 + var11);
               double var16 = var3.field_1351 + 0.5 + 0.3F * class_3532.method_15374(var6 + var12 * 0.2F) + 0.2F * var10;
               double var18 = var3.field_1350 + 0.8F * class_3532.method_15362(var13 - var11);
               float var20 = Math.max(0.0F, 1.0F - (float)var12 / var8 * 14.0F / 20.0F);
               int var21 = Math.round(this.appearValue * 255.0F * var20);
               int var22 = this.overCol(ColorUtils.setAlphaColor(this.getESPColor(), var21), ColorUtils.setAlphaColor(ColorUtils.rgb(255, 50, 50), var21), var7);
               float var23 = 0.075F + var12 / 18000.0F;
               this.drawStaticBillboard(var1.getMatrices(), var25, var14, var16, var18, var23, var22, 0.0F);
            }
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void addBMWGhosts(class_1309 var1, float var2, int var3, int var4, int var5) {
      float var6 = 0.7F;
      float var7 = var1.method_17682();
      int var8 = (int)this.bmwStrengthXZ.getValue().floatValue();
      int var9 = (int)this.bmwStrengthY.getValue().floatValue();
      long var10 = System.currentTimeMillis();
      float var12 = (float)(var10 % var8) / var8;
      float var13 = var12 * 360.0F;
      float var14 = (float)(var10 % var9) / var9;
      float var15 = 0.5F - 0.5F * class_3532.method_15362(var14 * (float) (Math.PI * 2));

      for (int var16 = 0; var16 < var3; var16++) {
         float var17 = (float)var16 / var3;
         double var18 = Math.toRadians(class_3532.method_15393(var17 * 360.0F + var13));
         float var20 = -((float)Math.sin(var18)) * var6;
         float var21 = var7 * var15;
         float var22 = (float)Math.cos(var18) * var6;
         this.bmwPoints.add(new TargetESP.GlowPoint(var20, var21, var22, var4, var5));
      }
   }

   private void drawBMW3D(Event3DRender var1) {
      if (!this.bmwPoints.isEmpty() && !(this.appearValue <= 0.001F)) {
         class_1309 var2 = this.lastTarget != null ? this.lastTarget : this.lastHandledTarget;
         if (var2 != null || this.lastTargetPos != null) {
            float var3 = mc.method_61966().method_60637(true);
            class_243 var4;
            if (var2 != null && var2.method_5805()) {
               var4 = new class_243(
                  class_3532.method_16436(var3, var2.field_6038, var2.method_23317()),
                  class_3532.method_16436(var3, var2.field_5971, var2.method_23318()),
                  class_3532.method_16436(var3, var2.field_5989, var2.method_23321())
               );
            } else {
               var4 = this.lastTargetPos;
            }

            if (var4 != null) {
               class_243 var5 = mc.field_1773.method_19418().method_19326();
               float var6 = this.getHurtPC(var2);
               float var7 = 6.0F;
               RenderSystem.disableDepthTest();
               RenderSystem.enableBlend();
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               RenderSystem.blendFunc(770, 1);
               RenderSystem.setShader(class_10142.field_53880);
               RenderSystem.setShaderTexture(0, this.getBloomTexture());
               class_4587 var8 = var1.getMatrices();

               for (TargetESP.GlowPoint var10 : this.bmwPoints) {
                  float var11 = var10.getTimeProgress();
                  float var12 = 1.0F - var11 * 0.6F;
                  double var13 = var4.field_1352 + var10.x;
                  double var15 = var4.field_1351 + var10.y;
                  double var17 = var4.field_1350 + var10.z;
                  float var19 = var7 * var12;
                  int var20 = (int)(255.0F * this.appearValue * var12 * 0.8F);
                  var20 = Math.max(0, Math.min(255, var20));
                  int var21 = this.replAlpha(var10.baseColor, var20);
                  int var22 = this.replAlpha(this.getSoftRedColor(), var20);
                  int var23 = this.overCol(var21, var22, var6);
                  this.drawBillboard(var8, var5, var13, var15, var17, var19, var23, 0.0F);
               }

               RenderSystem.enableCull();
               RenderSystem.enableDepthTest();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableBlend();
               RenderSystem.depthMask(true);
            }
         }
      }
   }

   private void drawCelka3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         float var2 = mc.method_61966().method_60637(true);
         class_1309 var3 = this.lastTarget;
         class_243 var4;
         if (var3 != null && var3.method_5805()) {
            var4 = new class_243(
               class_3532.method_16436(var2, var3.field_6038, var3.method_23317()),
               class_3532.method_16436(var2, var3.field_5971, var3.method_23318()),
               class_3532.method_16436(var2, var3.field_5989, var3.method_23321())
            );
            float var48 = var3.method_17682();
         } else {
            var4 = this.lastTargetPos;
            float var5 = this.lastTargetHeight;
         }

         class_243 var49 = mc.field_1773.method_19418().method_19326();
         double var6 = var4.field_1352;
         double var8 = var4.field_1351;
         double var10 = var4.field_1350;
         double var12 = System.currentTimeMillis() / 384.61539872299335 * 1.2F;
         double var14 = System.currentTimeMillis() / 666.6666666666666 * 1.2F;
         int var16 = this.getESPColor();
         float var17 = 4.0F;
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());
         class_4587 var18 = var1.getMatrices();
         float var19 = 0.65F;

         for (int var20 = 0; var20 < 4; var20++) {
            for (int var21 = 0; var21 < 20; var21++) {
               float var22 = var21 / 20.0F;
               float var23 = 1.0F - var22 * 0.55F;
               double var24 = var12 - var21 * 0.05;
               double var26 = var14 - var21 * 0.05;
               double var28 = (Math.sin(var26) + 1.0) * 0.5;
               double var30 = Math.toRadians(var20 * 90.0 + var24 * 50.0 % 360.0);
               double var32 = Math.cos(var30) * var19;
               double var34 = Math.sin(var30) * var19;
               double var36 = var20 % 2 == 0 ? 0.1 + 1.7 * var28 : 1.8 - 1.7 * var28;
               double var38 = var6 + var32;
               double var40 = var8 + var36;
               double var42 = var10 + var34;
               float var44 = var17 * var23;
               int var45 = (int)(255.0F * this.appearValue * 0.6F);
               int var46 = this.replAlpha(var16, var45);
               this.drawBillboard(var18, var49, var38, var40, var42, var44, var46, 0.0F);
               int var47 = this.multAlpha(var46, 0.45F);
               this.drawBillboard(var18, var49, var38, var40, var42, var44 * 1.75F, var47, 0.0F);
            }

            var19 *= -1.0F;
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void renderCrystals3D(class_4587 var1, class_1309 var2, float var3) {
      if (this.lastTargetPos != null && !(this.crystalAnimation <= 0.01F)) {
         class_243 var4 = mc.field_1773.method_19418().method_19326();
         int var5 = ColorUtils.getThemeColor();
         int var6 = this.multAlpha(var5, this.crystalAnimation);
         int var7 = this.multAlpha(var5, this.crystalAnimation * 0.28F);
         float var8 = this.getHurtPC(var2);
         if (var8 > 0.0F) {
            int var9 = this.multAlpha(this.getSoftRedColor(), this.crystalAnimation);
            var6 = this.overCol(var6, var9, var8);
            var7 = this.overCol(var7, this.multAlpha(var9, 0.65F), var8);
         }

         float var32 = var2 != null ? var2.method_17681() : this.lastTargetWidth;
         float var10 = var2 != null ? var2.method_17682() : this.lastTargetHeight;
         float var11 = var32 * 1.5F;
         class_243 var12;
         if (var2 != null && var2.method_5805()) {
            var12 = new class_243(
               class_3532.method_16436(var3, var2.field_6038, var2.method_23317()),
               class_3532.method_16436(var3, var2.field_5971, var2.method_23318()),
               class_3532.method_16436(var3, var2.field_5989, var2.method_23321())
            );
         } else {
            var12 = this.lastTargetPos;
         }

         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         float var13 = 1.2F - 0.5F * this.crystalAnimation;
         var1.method_22903();
         var1.method_22904(var12.field_1352 - var4.field_1352, var12.field_1351 - var4.field_1351, var12.field_1350 - var4.field_1350);
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_10142.field_53876);
         class_287 var14 = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

         for (byte var15 = 0; var15 < 360; var15 += 20) {
            float var16 = (float)Math.toRadians(var15 + this.crystalRotationAngle);
            float var17 = (float)(Math.sin(var16) * var11 * var13);
            float var18 = (float)(Math.cos(var16) * var11 * var13);
            float var19 = 0.1F;
            float var20 = 0.1F + var10 * Math.abs(class_3532.method_15374(var15));
            float var21 = var10 / 2.0F;
            float var22 = -var17;
            float var23 = var21 - var20;
            float var24 = -var18;
            float var25 = (float)Math.sqrt(var22 * var22 + var23 * var23 + var24 * var24);
            if (!(var25 < 0.001F)) {
               var22 /= var25;
               var23 /= var25;
               var24 /= var25;
               var1.method_22903();
               var1.method_46416(var17, var20, var18);
               Vector3f var26 = new Vector3f(0.0F, 1.0F, 0.0F);
               Vector3f var27 = new Vector3f(var22, var23, var24);
               Vector3f var28 = new Vector3f();
               var26.cross(var27, var28);
               float var29 = var28.length();
               if (var29 >= 0.001F) {
                  var28.div(var29);
                  float var30 = Math.max(-1.0F, Math.min(1.0F, var26.dot(var27)));
                  float var31 = (float)Math.acos(var30);
                  var1.method_22907(new Quaternionf().setAngleAxis(var31, var28.x, var28.y, var28.z));
               }

               this.renderCrystalShape(var14, var1.method_23760().method_23761(), var19, var6);
               var1.method_22909();
            }
         }

         class_286.method_43433(var14.method_60800());
         var1.method_22909();
         float var33 = 4.5F + var32 * 3.0F;
         float var34 = var33 * 1.28F;
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());

         for (byte var35 = 0; var35 < 360; var35 += 20) {
            float var36 = (float)Math.toRadians(var35 + this.crystalRotationAngle);
            float var37 = (float)(Math.sin(var36) * var11 * var13);
            float var38 = (float)(Math.cos(var36) * var11 * var13);
            float var39 = 0.1F + var10 * Math.abs(class_3532.method_15374(var35));
            double var41 = var12.field_1352 + var37;
            double var44 = var12.field_1351 + var39;
            double var45 = var12.field_1350 + var38;
            this.drawBillboard(var1, var4, var41, var44, var45, var34, this.multAlpha(var7, 0.24F), this.crystalRotationAngle + var35);
            this.drawBillboard(var1, var4, var41, var44, var45, var33, var7, -(this.crystalRotationAngle + var35 * 0.5F));
         }

         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void renderCrystalShape(class_287 var1, Matrix4f var2, float var3, int var4) {
      int var5 = var4 >> 16 & 0xFF;
      int var6 = var4 >> 8 & 0xFF;
      int var7 = var4 & 0xFF;
      int var8 = var4 >> 24 & 0xFF;
      float var9 = 0.34F * var3 / 0.1F;
      float var10 = 1.15F * var3 / 0.1F;
      var9 = 0.06F;
      var10 = 0.2F;
      this.tri(var1, var2, 0.0F, var10, 0.0F, var9, 0.0F, 0.0F, 0.0F, 0.0F, var9, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, var10, 0.0F, 0.0F, 0.0F, var9, -var9, 0.0F, 0.0F, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, var10, 0.0F, -var9, 0.0F, 0.0F, 0.0F, 0.0F, -var9, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, var10, 0.0F, 0.0F, 0.0F, -var9, var9, 0.0F, 0.0F, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, -var10, 0.0F, var9, 0.0F, 0.0F, 0.0F, 0.0F, var9, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, -var10, 0.0F, 0.0F, 0.0F, var9, -var9, 0.0F, 0.0F, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, -var10, 0.0F, -var9, 0.0F, 0.0F, 0.0F, 0.0F, -var9, var5, var6, var7, var8);
      this.tri(var1, var2, 0.0F, -var10, 0.0F, 0.0F, 0.0F, -var9, var9, 0.0F, 0.0F, var5, var6, var7, var8);
   }

   private boolean isCrystalMode() {
      return this.mode.is("Crystals");
   }

   private void renderFollowingGhosts(Event3DRender var1, class_1309 var2, boolean var3) {
      if (var3 && var2 != null && var2.method_5805()) {
         this.addFollowingGhostPoints(
            var2,
            var1.getTickDelta(),
            Math.max(1, Math.round(this.bmwGhostCount.getValue().floatValue())),
            Math.max(50, Math.round(this.bmwGhostLife.getValue().floatValue())),
            this.getESPColor(),
            this.bmwStrengthXZ.getValue().floatValue(),
            this.bmwStrengthY.getValue().floatValue()
         );
      }

      this.followGhostPoints.removeIf(TargetESP.GlowPoint::shouldRemove);
      if (!this.followGhostPoints.isEmpty()) {
         class_243 var4 = mc.field_1773.method_19418().method_19326();
         class_4587 var5 = var1.getMatrices();
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, this.getBloomTexture());

         for (TargetESP.GlowPoint var7 : this.followGhostPoints) {
            float var8 = var7.getTimeProgress();
            float var9 = 0.5F * (1.0F - var8);
            int var10 = var7.getColor(var8);
            this.drawStaticBillboard(var5, var4, var7.x, var7.y, var7.z, var9, var10, 0.0F);
         }

         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
      }
   }

   private void addFollowingGhostPoints(class_1309 var1, float var2, int var3, int var4, int var5, float var6, float var7) {
      float var8 = (float)class_3532.method_16436(var2, var1.field_6038, var1.method_23317());
      float var9 = (float)class_3532.method_16436(var2, var1.field_5971, var1.method_23318());
      float var10 = (float)class_3532.method_16436(var2, var1.field_5989, var1.method_23321());
      float var11 = Math.max(0.35F, var1.method_17681());
      float var12 = var1.method_17682();
      int var13 = Math.max(1, (int)var6);
      int var14 = Math.max(1, (int)var7);
      long var15 = System.currentTimeMillis();

      for (int var17 = 0; var17 < var3; var17++) {
         float var18 = (float)var17 / var3;
         float var19 = (float)((var15 + (int)(var13 * var18)) % var13) / var13 * 360.0F;
         float var20 = (float)((var15 + (int)(var14 * var18)) % var14) / var14;
         var20 = (var20 > 0.5F ? 1.0F - var20 : var20) * 2.0F;
         var20 *= var20;
         double var21 = Math.toRadians(class_3532.method_15393(var18 * 360.0F + var19));
         float var23 = var8 - (float)Math.sin(var21) * var11;
         float var24 = var9 + var12 * var20;
         float var25 = var10 + (float)Math.cos(var21) * var11;
         this.followGhostPoints.add(new TargetESP.GlowPoint(var23, var24, var25, var4, var5));
      }
   }

   private float[] project2D(double var1, double var3, double var5) {
      return null;
   }

   private double getScale(double var1, double var3, double var5) {
      class_243 var7 = mc.field_1773.method_19418().method_19326();
      double var8 = var1 - var7.field_1352;
      double var10 = var3 - var7.field_1351;
      double var12 = var5 - var7.field_1350;
      double var14 = Math.sqrt(var8 * var8 + var10 * var10 + var12 * var12);
      return Math.max(0.5, 8.0 / Math.max(0.1, var14));
   }

   private void drawTexturedRect2D(class_4587 var1, float var2, float var3, float var4, float var5, int var6) {
      int var7 = var6 >> 16 & 0xFF;
      int var8 = var6 >> 8 & 0xFF;
      int var9 = var6 & 0xFF;
      int var10 = var6 >> 24 & 0xFF;
      if (var10 > 0) {
         Matrix4f var11 = var1.method_23760().method_23761();
         class_287 var12 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
         var12.method_22918(var11, var2, var3, 0.0F).method_22913(0.0F, 0.0F).method_1336(var7, var8, var9, var10);
         var12.method_22918(var11, var2, var3 + var5, 0.0F).method_22913(0.0F, 1.0F).method_1336(var7, var8, var9, var10);
         var12.method_22918(var11, var2 + var4, var3 + var5, 0.0F).method_22913(1.0F, 1.0F).method_1336(var7, var8, var9, var10);
         var12.method_22918(var11, var2 + var4, var3, 0.0F).method_22913(1.0F, 0.0F).method_1336(var7, var8, var9, var10);
         class_286.method_43433(var12.method_60800());
      }
   }

   private void drawCrystalGlow2D(class_4587 var1, class_1309 var2) {
   }

   private void drawRing2_3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         float var2 = mc.method_61966().method_60637(true);
         class_1309 var3 = this.lastTarget;
         class_243 var4;
         float var5;
         if (var3 != null && var3.method_5805()) {
            var4 = new class_243(
               class_3532.method_16436(var2, var3.field_6038, var3.method_23317()),
               class_3532.method_16436(var2, var3.field_5971, var3.method_23318()),
               class_3532.method_16436(var2, var3.field_5989, var3.method_23321())
            );
            var5 = var3.method_17682();
         } else {
            var4 = this.lastTargetPos;
            var5 = this.lastTargetHeight;
         }

         class_243 var6 = mc.field_1773.method_19418().method_19326();
         double var7 = 1800.0;
         double var9 = System.currentTimeMillis() % var7;
         boolean var11 = var9 > var7 / 2.0;
         double var12 = var9 / (var7 / 2.0);
         var12 = var11 ? var12 - 1.0 : 1.0 - var12;
         var12 = var12 < 0.5 ? 2.0 * var12 * var12 : 1.0 - Math.pow(-2.0 * var12 + 2.0, 2.0) / 2.0;
         double var14 = var4.field_1352;
         double var16 = var4.field_1351;
         double var18 = var4.field_1350;
         long var20 = System.currentTimeMillis();
         float var22 = this.ring2LastUpdateMs == 0L ? 0.016F : Math.min((float)(var20 - this.ring2LastUpdateMs) / 1000.0F, 0.1F);
         this.ring2LastUpdateMs = var20;
         this.ring2Angle += 360.0F * var22;
         float var23 = (float)(var5 * var12);
         float var24 = this.lastTargetWidth * 0.7F;
         short var25 = 180;

         for (int var26 = 0; var26 < 180; var26++) {
            float var27 = 2.0F * var26;
            double var28 = Math.toRadians(var27);
            int var30 = this.ring2GlowHead & 8191;
            this.ring2GlowX[var30] = (float)(var14 + Math.cos(var28) * var24);
            this.ring2GlowY[var30] = (float)(var16 + var23);
            this.ring2GlowZ[var30] = (float)(var18 + Math.sin(var28) * var24);
            this.ring2GlowTime[var30] = var20;
            this.ring2GlowHue[var30] = (int)(var27 * 8.0F);
            this.ring2GlowHead++;
            if (this.ring2GlowCount < 8192) {
               this.ring2GlowCount++;
            }
         }

         if (this.ring2GlowCount != 0) {
            int var51 = this.getESPColor();
            float var52 = this.getHurtPC(var3);
            int var53 = this.getSoftRedColor();
            GL11.glDisable(2929);
            GL11.glDepthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(770, 1);
            RenderSystem.setShader(class_10142.field_53880);
            RenderSystem.setShaderTexture(0, this.getBloomTexture());
            class_4587 var29 = var1.getMatrices();
            long var54 = 160L;
            int var32 = Math.min(this.ring2GlowCount, 8192);

            for (int var33 = 0; var33 < var32; var33++) {
               int var34 = this.ring2GlowHead - 1 - var33 & 8191;
               long var35 = var20 - this.ring2GlowTime[var34];
               if (var35 < var54) {
                  float var37 = 1.0F - (float)var35 / (float)var54;
                  float var38 = this.appearValue * var37 * var37;
                  if (!(var38 <= 0.01F)) {
                     double var39 = this.ring2GlowX[var34] - var6.field_1352;
                     double var41 = this.ring2GlowY[var34] - var6.field_1351;
                     double var43 = this.ring2GlowZ[var34] - var6.field_1350;
                     int var45 = this.ring2GlowHue[var34];
                     int var46 = ColorUtils.getThemeColor(var45);
                     int var47 = this.overCol(this.multAlpha(var46, var38), this.multAlpha(var53, var38), var52);
                     int var48 = this.replAlpha(var47, class_3532.method_15340((int)(255.0F * var38), 0, 255));
                     this.drawStaticBillboard(var29, var6, var39 + var6.field_1352, var41 + var6.field_1351, var43 + var6.field_1350, 0.1F, var48, 0.0F);
                     if (this.saturationMode.isState()) {
                        this.drawStaticBillboard(var29, var6, var39 + var6.field_1352, var41 + var6.field_1351, var43 + var6.field_1350, 0.1F, var48, 0.0F);
                     }
                  }
               }
            }

            GL11.glDepthMask(true);
            GL11.glEnable(2929);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
         }
      } else {
         this.ring2Angle = 0.0F;
         this.ring2GlowCount = 0;
         this.ring2GlowHead = 0;
      }
   }

   private void drawCelka2_3D(Event3DRender var1) {
      if (!(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
         float var2 = mc.method_61966().method_60637(true);
         class_1309 var3 = this.lastTarget;
         class_243 var4;
         if (var3 != null && var3.method_5805()) {
            var4 = new class_243(
               class_3532.method_16436(var2, var3.field_6038, var3.method_23317()),
               class_3532.method_16436(var2, var3.field_5971, var3.method_23318()),
               class_3532.method_16436(var2, var3.field_5989, var3.method_23321())
            );
            float var55 = var3.method_17682();
         } else {
            var4 = this.lastTargetPos;
            float var5 = this.lastTargetHeight;
         }

         class_243 var56 = mc.field_1773.method_19418().method_19326();
         double var6 = var4.field_1352;
         double var8 = var4.field_1351;
         double var10 = var4.field_1350;
         float var12 = 1.3F;
         byte var13 = 20;
         float var14 = 0.7F;
         float var15 = 1.8F;
         float var16 = 0.1F;
         long var17 = System.currentTimeMillis();
         double var19 = var17 / 384.61539872299335;
         double var21 = var17 / 666.6666666666666;
         int var23 = this.getESPColor();
         float var24 = this.getHurtPC(var3);
         int var25 = ColorUtils.rgb(190, 100, 100);
         GL11.glDepthMask(false);
         GL11.glDisable(2929);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         RenderSystem.setShader(class_10142.field_53880);
         RenderSystem.setShaderTexture(0, class_2960.method_60655("lumenium", "textures/trajectories/glow.png"));
         class_4587 var26 = var1.getMatrices();
         float var27 = 0.7F;

         for (int var28 = 0; var28 < 4; var28++) {
            for (int var29 = 0; var29 < 20; var29++) {
               float var30 = var29 / 20.0F;
               double var31 = var19 - var29 * 0.05;
               double var33 = var21 - var29 * 0.05;
               double var35 = (Math.sin(var33) + 1.0) * 0.5;
               double var37 = Math.toRadians(var28 * 90.0 + var31 * 50.0 % 360.0);
               double var39 = Math.cos(var37) * var27;
               double var41 = Math.sin(var37) * var27;
               double var43 = var28 % 2 == 0 ? 0.1F + 1.6999999F * var35 : 1.8F - 1.6999999F * var35;
               float var45 = 1.0F - var30 * 0.6F;
               float var46 = 0.45F * var45;
               int var47 = class_3532.method_15340((int)(255.0F * this.appearValue), 0, 255);
               int var48 = this.replAlpha(this.overCol(this.multAlpha(var23, this.appearValue), this.multAlpha(var25, this.appearValue), var24), var47);
               double var49 = var6 + var39;
               double var51 = var8 + var43;
               double var53 = var10 + var41;
               this.drawStaticBillboard(var26, var56, var49, var51, var53, var46, var48, 0.0F);
            }

            var27 *= -1.0F;
         }

         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
      }
   }

   private void drawChains3D(Event3DRender var1, class_1309 var2, boolean var3) {
      boolean var4 = this.mode.is("Chains");
      class_1309 var5 = var4 && var3 ? var2 : null;
      boolean var6 = var5 != null && var5.method_5805();
      boolean var7 = var5 != null;
      if (var6 && this.chainSpawnAnimation < 1.0F) {
         this.chainSpawnAnimation += 0.04F;
      } else if (!var7 && this.chainSpawnAnimation > 0.0F) {
         this.chainSpawnAnimation -= 0.04F;
      }

      this.chainSpawnAnimation = class_3532.method_15363(this.chainSpawnAnimation, 0.0F, 1.0F);
      if (var5 != null) {
         this.chainLastTarget = var5;
      }

      if (this.chainSpawnAnimation > 0.0F && this.chainLastTarget != null) {
         float var8 = this.getHurtPC(this.chainLastTarget);
         this.renderChains(this.chainLastTarget, var1.getMatrices(), var1.getTickDelta(), this.chainSpawnAnimation, var8);
      } else if (this.chainSpawnAnimation <= 0.0F) {
         this.chainLastRenderPosition = null;
         this.chainLastTarget = null;
      }
   }

   private void renderChains(class_1309 var1, class_4587 var2, float var3, float var4, float var5) {
      if (var1 != null) {
         var2.method_22903();
         class_243 var6 = mc.field_1773.method_19418().method_19326();
         class_243 var7 = new class_243(
            class_3532.method_16436(var3, var1.field_6038, var1.method_23317()),
            class_3532.method_16436(var3, var1.field_5971, var1.method_23318()),
            class_3532.method_16436(var3, var1.field_5989, var1.method_23321())
         );
         double var8 = var7.field_1352 - var6.field_1352;
         double var10 = var7.field_1351 - var6.field_1351 - 0.5;
         double var12 = var7.field_1350 - var6.field_1350;
         float var14 = (float)(System.currentTimeMillis() % 3600000L) / 10.0F;
         float var15 = (float)(20.0 * Math.min(1.0 + Math.sin(Math.toRadians(var14)), 1.0));
         float var16 = (float)(20.0 * (Math.min(1.0 + Math.sin(Math.toRadians(var14)), 2.0) - 1.0));
         float var17 = 1.25F - 0.5F * var4;
         float var18 = var1.method_17681() * 1.8F * var17;
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(770, 1);
         int var19 = this.getESPColor();
         int var20 = this.getSoftRedColor();
         int var21 = this.overCol(var19, var20, var5);
         class_289 var22 = class_289.method_1348();
         GL11.glDisable(2884);
         RenderSystem.depthMask(true);
         class_2960 var23 = class_2960.method_60655("lumenium", "textures/targetesp/chain.png");
         RenderSystem.setShaderTexture(0, var23);
         byte var24 = 18;
         short var25 = 720;
         float var26 = 4.0F;
         float var27 = 1.0F;

         for (int var28 = 0; var28 < 2; var28++) {
            float var29 = 1.2F - 0.5F * (var28 == 0 ? 1.0F : 0.9F);
            var2.method_22903();
            var2.method_22904(var8, var10 + var1.method_17682() / 2.0F, var12);
            float var30 = 0.0F;
            float var31 = 0.0F;
            float var32 = 0.0F;
            Matrix4f var33 = var2.method_23760().method_23761();
            var2.method_22907(class_7833.field_40718.rotationDegrees(var28 == 0 ? var15 : -var15));
            var2.method_22907(class_7833.field_40714.rotationDegrees(var28 == 0 ? var16 : -var16));
            int var34 = class_3532.method_15340((int)(var4 * 255.0F), 0, 255);
            int var35 = this.replAlpha(var21, var34);
            RenderSystem.setShader(class_10142.field_53880);
            class_287 var36 = var22.method_60827(class_5596.field_27382, class_290.field_1575);
            int var37 = var24 / 2;

            for (int var38 = 0; var38 < var25; var38 += var37) {
               float var39 = (float)(var30 + (var28 == 0 ? var15 : -var15) / 100.0F + Math.sin(Math.toRadians(var38 - var37 + var14 * 0.5F)) * var18 * var29);
               float var40 = (float)(var32 + (var28 == 0 ? -var16 : var16) / 100.0F + Math.cos(Math.toRadians(var38 - var37 + var14 * 0.5F)) * var18 * var29);
               float var41 = (float)(var30 + (var28 == 0 ? var15 : -var15) / 100.0F + Math.sin(Math.toRadians(var38 + var14 * 0.5F)) * var18 * var29);
               float var42 = (float)(var32 + (var28 == 0 ? -var16 : var16) / 100.0F + Math.cos(Math.toRadians(var38 + var14 * 0.5F)) * var18 * var29);
               int var43 = var35 >> 16 & 0xFF;
               int var44 = var35 >> 8 & 0xFF;
               int var45 = var35 & 0xFF;
               int var46 = var35 >> 24 & 0xFF;
               var36.method_22918(var33, var39, var31, var40)
                  .method_22913(0.0027777778F * (var38 - var37) * var26, 0.0F)
                  .method_1336(var43, var44, var45, var46);
               var36.method_22918(var33, var41, var31, var42).method_22913(0.0027777778F * var38 * var26, 0.0F).method_1336(var43, var44, var45, var46);
               var36.method_22918(var33, var41, var31 + var27, var42)
                  .method_22913(0.0027777778F * var38 * var26, 0.99F)
                  .method_1336(var43, var44, var45, var46);
               var36.method_22918(var33, var39, var31 + var27, var40)
                  .method_22913(0.0027777778F * (var38 - var37) * var26, 0.99F)
                  .method_1336(var43, var44, var45, var46);
            }

            class_286.method_43433(var36.method_60800());
            var2.method_22909();
            if (this.saturationMode.isState()) {
               var2.method_22903();
               var2.method_22904(var8, var10 + var1.method_17682() / 2.0F, var12);
               var33 = var2.method_23760().method_23761();
               var2.method_22907(class_7833.field_40718.rotationDegrees(var28 == 0 ? var15 : -var15));
               var2.method_22907(class_7833.field_40714.rotationDegrees(var28 == 0 ? var16 : -var16));
               int var50 = var35;
               class_287 var51 = var22.method_60827(class_5596.field_27382, class_290.field_1575);

               for (int var52 = 0; var52 < var25; var52 += var37) {
                  float var53 = (float)(var30 + (var28 == 0 ? var15 : -var15) / 100.0F + Math.sin(Math.toRadians(var52 - var37 + var14 * 0.5F)) * var18 * var29);
                  float var54 = (float)(var32 + (var28 == 0 ? -var16 : var16) / 100.0F + Math.cos(Math.toRadians(var52 - var37 + var14 * 0.5F)) * var18 * var29);
                  float var55 = (float)(var30 + (var28 == 0 ? var15 : -var15) / 100.0F + Math.sin(Math.toRadians(var52 + var14 * 0.5F)) * var18 * var29);
                  float var56 = (float)(var32 + (var28 == 0 ? -var16 : var16) / 100.0F + Math.cos(Math.toRadians(var52 + var14 * 0.5F)) * var18 * var29);
                  int var57 = var50 >> 16 & 0xFF;
                  int var58 = var50 >> 8 & 0xFF;
                  int var47 = var50 & 0xFF;
                  int var48 = var50 >> 24 & 0xFF;
                  var51.method_22918(var33, var53, var31, var54)
                     .method_22913(0.0027777778F * (var52 - var37) * var26, 0.0F)
                     .method_1336(var57, var58, var47, var48);
                  var51.method_22918(var33, var55, var31, var56).method_22913(0.0027777778F * var52 * var26, 0.0F).method_1336(var57, var58, var47, var48);
                  var51.method_22918(var33, var55, var31 + var27, var56)
                     .method_22913(0.0027777778F * var52 * var26, 0.99F)
                     .method_1336(var57, var58, var47, var48);
                  var51.method_22918(var33, var53, var31 + var27, var54)
                     .method_22913(0.0027777778F * (var52 - var37) * var26, 0.99F)
                     .method_1336(var57, var58, var47, var48);
               }

               class_286.method_43433(var51.method_60800());
               var2.method_22909();
            }
         }

         RenderSystem.defaultBlendFunc();
         RenderSystem.disableBlend();
         RenderSystem.enableDepthTest();
         GL11.glEnable(2884);
         var2.method_22909();
      }
   }

   private void tri(
      class_287 var1,
      Matrix4f var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      int var12,
      int var13,
      int var14,
      int var15
   ) {
      var1.method_22918(var2, var3, var4, var5).method_1336(var12, var13, var14, var15);
      var1.method_22918(var2, var6, var7, var8).method_1336(var12, var13, var14, var15);
      var1.method_22918(var2, var9, var10, var11).method_1336(var12, var13, var14, var15);
   }

   private static class GlowPoint {
      final float x;
      final float y;
      final float z;
      final long startTime;
      final int maxLife;
      final int baseColor;

      GlowPoint(float x, float y, float z, int maxLife, int baseColor) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.startTime = System.currentTimeMillis();
         this.maxLife = maxLife;
         this.baseColor = baseColor;
      }

      boolean shouldRemove() {
         return System.currentTimeMillis() - this.startTime >= this.maxLife;
      }

      float getTimeProgress() {
         return class_3532.method_15363((float)(System.currentTimeMillis() - this.startTime) / this.maxLife, 0.0F, 1.0F);
      }

      int getColor(float timePC) {
         int a = (int)((this.baseColor >> 24 & 0xFF) * (1.0F - timePC));
         a = Math.max(0, Math.min(255, a));
         return a << 24 | this.baseColor & 16777215;
      }
   }
}
