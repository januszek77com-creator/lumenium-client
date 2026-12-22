package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10142;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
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
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class HoleESP extends Module {
   public static final HoleESP INSTANCE = new HoleESP();
   private final FloatSetting range = new FloatSetting("Range", 8.0F, 3.0F, 16.0F, 1.0F);
   // true = dziura w samym bedrocku
   private final Map<class_2338, Boolean> holes = new HashMap<>();
   private long lastScan;

   public HoleESP() {
      super("HoleESP", "Shows safe bedrock and obsidian holes", Module.ModuleCategory.RENDER);
      this.addSettings(this.range);
   }

   @Override
   public void onDisable() {
      this.holes.clear();
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 == null || mc.field_1687 == null || System.currentTimeMillis() - this.lastScan < 500L) {
         return;
      }

      this.lastScan = System.currentTimeMillis();
      this.holes.clear();
      int r = Math.round(this.range.get());
      class_2338 center = mc.field_1724.method_24515();

      for (int x = -r; x <= r; x++) {
         for (int y = -4; y <= 2; y++) {
            for (int z = -r; z <= r; z++) {
               this.check(center.method_10069(x, y, z));
            }
         }
      }
   }

   private void check(class_2338 pos) {
      if (!mc.field_1687.method_8320(pos).method_26215()
         || !mc.field_1687.method_8320(pos.method_10084()).method_26215()
         || !mc.field_1687.method_8320(pos.method_10086(2)).method_26215()) {
         return;
      }

      boolean bedrockOnly = true;

      for (class_2350 dir : class_2350.values()) {
         if (dir != class_2350.field_11036) {
            class_2680 state = mc.field_1687.method_8320(pos.method_10093(dir));
            if (!state.method_27852(class_2246.field_9987)) {
               if (!state.method_27852(class_2246.field_10540)) {
                  return;
               }

               bedrockOnly = false;
            }
         }
      }

      this.holes.put(pos, bedrockOnly);
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 == null || this.holes.isEmpty()) {
         return;
      }

      class_4587 matrices = event.getMatrices();
      class_243 camera = mc.field_1773.method_19418().method_19326();
      matrices.method_22903();
      matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 tessellator = class_289.method_1348();
      class_287 fill = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

      for (Map.Entry<class_2338, Boolean> hole : this.holes.entrySet()) {
         boolean safe = hole.getValue();
         this.addFilledBox(fill, matrix, hole.getKey(), safe ? 0.1F : 1.0F, safe ? 1.0F : 0.25F, 0.15F, 0.25F);
      }

      class_286.method_43433(fill.method_60800());
      class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

      for (Map.Entry<class_2338, Boolean> hole : this.holes.entrySet()) {
         boolean safe = hole.getValue();
         this.addOutlinedBox(lines, matrix, hole.getKey(), safe ? 0.1F : 1.0F, safe ? 1.0F : 0.25F, 0.15F, 1.0F);
      }

      class_286.method_43433(lines.method_60800());
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      matrices.method_22909();
   }

   private void addFilledBox(class_287 buffer, Matrix4f matrix, class_2338 pos, float r, float g, float b, float a) {
      float minX = pos.method_10263();
      float minY = pos.method_10264();
      float minZ = pos.method_10260();
      float maxX = minX + 1.0F;
      float maxY = minY + 0.12F;
      float maxZ = minZ + 1.0F;
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, minY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, minX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, minZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, maxY, maxZ).method_22915(r, g, b, a);
      buffer.method_22918(matrix, maxX, minY, maxZ).method_22915(r, g, b, a);
   }

   private void addOutlinedBox(class_287 buffer, Matrix4f matrix, class_2338 pos, float r, float g, float b, float a) {
      float minX = pos.method_10263();
      float minY = pos.method_10264();
      float minZ = pos.method_10260();
      float maxX = minX + 1.0F;
      float maxY = minY + 0.12F;
      float maxZ = minZ + 1.0F;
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

}
