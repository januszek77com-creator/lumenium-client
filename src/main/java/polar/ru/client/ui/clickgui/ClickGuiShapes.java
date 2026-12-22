package polar.ru.client.ui.clickgui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_10142;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

public final class ClickGuiShapes {
   private ClickGuiShapes() {
   }

   private static float[] starPoints(float cx, float cy, float outerR, float innerR) {
      float[] pts = new float[20];

      for (int i = 0; i < 10; i++) {
         float radius = (i & 1) == 0 ? outerR : innerR;
         double angle = (-Math.PI / 2) + i * Math.PI / 5.0;
         pts[i * 2] = cx + (float)Math.cos(angle) * radius;
         pts[i * 2 + 1] = cy + (float)Math.sin(angle) * radius;
      }

      return pts;
   }

   private static void begin() {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.setShader(class_10142.field_53876);
   }

   public static void drawStarFilled(class_4587 matrices, float cx, float cy, float outerR, int color) {
      float[] pts = starPoints(cx, cy, outerR, outerR * 0.45F);
      Matrix4f matrix = matrices.method_23760().method_23761();
      begin();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i = 0; i < 10; i++) {
         int j = (i + 1) % 10;
         buffer.method_22918(matrix, cx, cy, 0.0F).method_39415(color);
         buffer.method_22918(matrix, pts[i * 2], pts[i * 2 + 1], 0.0F).method_39415(color);
         buffer.method_22918(matrix, pts[j * 2], pts[j * 2 + 1], 0.0F).method_39415(color);
      }

      class_286.method_43433(buffer.method_60800());
   }

   public static void drawStarOutline(class_4587 matrices, float cx, float cy, float outerR, float thickness, int color) {
      float[] pts = starPoints(cx, cy, outerR, outerR * 0.45F);
      Matrix4f matrix = matrices.method_23760().method_23761();
      float half = thickness * 0.5F;
      begin();
      class_287 buffer = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i = 0; i < 10; i++) {
         int j = (i + 1) % 10;
         float x1 = pts[i * 2];
         float y1 = pts[i * 2 + 1];
         float x2 = pts[j * 2];
         float y2 = pts[j * 2 + 1];
         float dx = x2 - x1;
         float dy = y2 - y1;
         float len = (float)Math.sqrt(dx * dx + dy * dy);
         if (!(len < 1.0E-4F)) {
            float nx = -dy / len * half;
            float ny = dx / len * half;
            buffer.method_22918(matrix, x1 + nx, y1 + ny, 0.0F).method_39415(color);
            buffer.method_22918(matrix, x1 - nx, y1 - ny, 0.0F).method_39415(color);
            buffer.method_22918(matrix, x2 - nx, y2 - ny, 0.0F).method_39415(color);
            buffer.method_22918(matrix, x1 + nx, y1 + ny, 0.0F).method_39415(color);
            buffer.method_22918(matrix, x2 - nx, y2 - ny, 0.0F).method_39415(color);
            buffer.method_22918(matrix, x2 + nx, y2 + ny, 0.0F).method_39415(color);
         }
      }

      class_286.method_43433(buffer.method_60800());
   }
}
