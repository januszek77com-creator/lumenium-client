package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.combat.AntiBot;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ListSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class Tracers extends Module {
   public static Tracers INSTANCE = new Tracers();
   private final ListSetting targets = new ListSetting(
      "Display",
      new BooleanSetting("Players", true),
      new BooleanSetting("Friends", true),
      new BooleanSetting("Items", false),
      new BooleanSetting("Mobs", false)
   );
   private final FloatSetting lineWidth = new FloatSetting("Thickness", 1.0F, 0.5F, 5.0F, 0.1F);
   private final ModeSetting colorMode = new ModeSetting("Color", "By Type", "By Type", "Theme", "White", "Red", "Green", "Blue", "Cyan", "Yellow", "Custom");
   private final FloatSetting customRed = new FloatSetting("Red", 255.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));
   private final FloatSetting customGreen = new FloatSetting("Green", 255.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));
   private final FloatSetting customBlue = new FloatSetting("Blue", 255.0F, 0.0F, 255.0F, 1.0F).visible(() -> this.colorMode.is("Custom"));

   public Tracers() {
      super("Tracers", "Draws lines to entities", Module.ModuleCategory.RENDER);
      this.addSettings(this.targets, this.lineWidth, this.colorMode, this.customRed, this.customGreen, this.customBlue);
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         class_4184 camera = event.getCamera();
         class_243 cameraPos = camera.method_19326();
         class_243 start = cameraPos.method_1019(class_243.method_1030(camera.method_19329(), camera.method_19330()).method_1021(150.0));
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.setShader(class_10142.field_53876);
         RenderSystem.lineWidth(this.lineWidth.get());
         class_4587 matrices = event.getMatrices();
         matrices.method_22903();
         matrices.method_22904(-cameraPos.field_1352, -cameraPos.field_1351, -cameraPos.field_1350);
         Matrix4f matrix = matrices.method_23760().method_23761();
         class_287 buffer = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
         float tickDelta = event.getTickDelta();
         boolean hasLines = false;

         for (class_1297 entity : mc.field_1687.method_18112()) {
            if (this.shouldRender(entity)) {
               class_243 pos = MathUtils.interpolate(entity, tickDelta).method_1031(0.0, entity.method_17682() * 0.5, 0.0);
               int color = this.getEntityColor(entity);
               int a = Math.max(color >> 24 & 0xFF, 255);
               int r = color >> 16 & 0xFF;
               int g = color >> 8 & 0xFF;
               int b = color & 0xFF;
               buffer.method_22918(matrix, (float)start.field_1352, (float)start.field_1351, (float)start.field_1350).method_1336(r, g, b, a);
               buffer.method_22918(matrix, (float)pos.field_1352, (float)pos.field_1351, (float)pos.field_1350).method_1336(r, g, b, a);
               hasLines = true;
            }
         }

         if (hasLines) {
            class_286.method_43433(buffer.method_60800());
         }

         matrices.method_22909();
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(1.0F);
      }
   }

   private boolean shouldRender(class_1297 entity) {
      if (entity != null && entity != mc.field_1724) {
         if (entity instanceof class_1309 living && !living.method_5805()) {
            return false;
         } else if (entity instanceof class_1657 player) {
            if (AntiBot.checkBot(player)) {
               return false;
            }

            if (player.method_7325()) {
               return false;
            }

            boolean friend = this.isFriend(player);
            return friend ? this.targets.is("Friends") : this.targets.is("Players");
         } else {
            return entity instanceof class_1542
               ? this.targets.is("Items")
               : (entity instanceof class_1429 || entity instanceof class_1308) && this.targets.is("Mobs");
         }
      } else {
         return false;
      }
   }

   private int getEntityColor(class_1297 entity) {
      if (!this.colorMode.is("By Type")) {
         return this.getSelectedColor();
      } else if (entity instanceof class_1657 player) {
         return this.isFriend(player) ? ColorUtils.rgba(0, 255, 255, 255) : ColorUtils.getThemeColor();
      } else {
         return entity instanceof class_1542 ? ColorUtils.rgba(0, 255, 0, 255) : ColorUtils.rgba(255, 0, 0, 255);
      }
   }

   private int getSelectedColor() {
      if (this.colorMode.is("Theme")) {
         return ColorUtils.getThemeColor();
      } else if (this.colorMode.is("White")) {
         return ColorUtils.rgba(255, 255, 255, 255);
      } else if (this.colorMode.is("Red")) {
         return ColorUtils.rgba(255, 0, 0, 255);
      } else if (this.colorMode.is("Green")) {
         return ColorUtils.rgba(0, 255, 0, 255);
      } else if (this.colorMode.is("Blue")) {
         return ColorUtils.rgba(0, 90, 255, 255);
      } else if (this.colorMode.is("Cyan")) {
         return ColorUtils.rgba(0, 255, 255, 255);
      } else {
         return this.colorMode.is("Yellow")
            ? ColorUtils.rgba(255, 230, 0, 255)
            : ColorUtils.rgba(this.customRed.getValue().intValue(), this.customGreen.getValue().intValue(), this.customBlue.getValue().intValue(), 255);
      }
   }

   private boolean isFriend(class_1657 player) {
      return polar.INSTANCE.friendStorage.isFriend(player.method_7334().getName());
   }
}
