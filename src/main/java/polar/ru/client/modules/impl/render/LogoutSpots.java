package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_10142;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4587;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.client.modules.Module;

public class LogoutSpots extends Module {
   public static final LogoutSpots INSTANCE = new LogoutSpots();
   private final Map<UUID, LogoutSpots.Spot> seen = new HashMap<>();
   private final Map<UUID, LogoutSpots.Spot> spots = new HashMap<>();
   private Object lastWorld;

   public LogoutSpots() {
      super("LogoutSpots", "Marks where players logged out", Module.ModuleCategory.RENDER);
   }

   @Override
   public void onDisable() {
      this.seen.clear();
      this.spots.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || mc.method_1562() == null) {
         return;
      }

      // zmiana swiata lub serwera czysci liste
      if (this.lastWorld != mc.field_1687) {
         this.lastWorld = mc.field_1687;
         this.seen.clear();
         this.spots.clear();
      }

      this.spots.keySet().removeIf(id -> mc.method_1562().method_2871(id) != null);

      for (Map.Entry<UUID, LogoutSpots.Spot> entry : this.seen.entrySet()) {
         if (mc.method_1562().method_2871(entry.getKey()) == null) {
            LogoutSpots.Spot spot = entry.getValue();
            this.spots.put(entry.getKey(), spot);
            class_243 p = spot.pos();
            mc.field_1724
               .method_7353(
                  class_2561.method_30163(
                     "[Lumenium] " + spot.name() + " wylogował się: " + (int)p.field_1352 + " " + (int)p.field_1351 + " " + (int)p.field_1350
                  ),
                  false
               );
         }
      }

      this.seen.clear();

      for (class_1657 player : mc.field_1687.method_18456()) {
         // tylko gracze z listy serwera, bez botow i fake playerow
         if (player != mc.field_1724 && mc.method_1562().method_2871(player.method_5667()) != null) {
            this.seen.put(player.method_5667(), new LogoutSpots.Spot(player.method_5477().getString(), player.method_19538()));
         }
      }
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 == null || this.spots.isEmpty()) {
         return;
      }

      class_4587 matrices = event.getMatrices();
      class_243 camera = mc.field_1773.method_19418().method_19326();
      matrices.method_22903();
      matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      int theme = ColorUtils.getThemeColor();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_287 lines = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);

      for (LogoutSpots.Spot spot : this.spots.values()) {
         this.addOutlinedBox(lines, matrix, spot.pos(), (theme >> 16 & 0xFF) / 255.0F, (theme >> 8 & 0xFF) / 255.0F, (theme & 0xFF) / 255.0F, 1.0F);
      }

      class_286.method_43433(lines.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      matrices.method_22909();
   }

   private void addOutlinedBox(class_287 buffer, Matrix4f matrix, class_243 pos, float r, float g, float b, float a) {
      float minX = (float)pos.field_1352 - 0.3F;
      float minY = (float)pos.field_1351;
      float minZ = (float)pos.field_1350 - 0.3F;
      float maxX = minX + 0.6F;
      float maxY = minY + 1.8F;
      float maxZ = minZ + 0.6F;
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
   }

   private record Spot(String name, class_243 pos) {
   }
}
