package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10142;
import net.minecraft.class_243;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3532;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public class CometTrail extends Module {
   public static CometTrail INSTANCE = new CometTrail();
   private static final float Y_OFFSET = 0.85F;
   private static final float BACK_OFFSET = 0.25F;
   private static final int SIDES = 16;
   private static final int SUBDIVISIONS = 3;
   private static final float MIN_MOVE = 0.01F;
   private static final int GLOW_LAYERS = 9;
   private static final float GLOW_SIZE = 1.9F;
   private static final float CORE_ALPHA = 1.0F;
   private static final float GLOW_ALPHA = 0.2F;
   private static final float FADE_POWER = 0.8F;
   private static final int COLOR_CORE = 16777215;
   private static final int COLOR_GLOW = 14471935;
   private static final int COLOR_HEAD = 8084735;
   private static final float HEAD_GLOW = 0.85F;
   private static final float HEAD_GLOW_RANGE = 0.18F;
   private static final float PULSE_AMOUNT = 0.0F;
   private static final float PULSE_SPEED = 0.5F;
   private final FloatSetting length = new FloatSetting("Length", 4.0F, 1.0F, 6.0F, 0.5F);
   private final FloatSetting width = new FloatSetting("Width", 0.3F, 0.1F, 0.6F, 0.01F);
   private final BooleanSetting firstPerson = new BooleanSetting("First Person", false);
   private final List<class_243> points = new ArrayList<>();
   private class_243 lastPos = null;
   private float time = 0.0F;

   public CometTrail() {
      super("CometTrail", "White comet light beam behind you", Module.ModuleCategory.RENDER);
      this.addSettings(this.length, this.width, this.firstPerson);
   }

   @Override
   public void onDisable() {
      this.points.clear();
      this.lastPos = null;
      super.onDisable();
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (this.isEnable()) {
         if (mc.field_1724 != null && mc.field_1687 != null) {
            this.time += 0.5F;
            float len = this.length.get();
            class_243 pos = new class_243(mc.field_1724.method_23317(), mc.field_1724.method_23318() + 0.85F, mc.field_1724.method_23321());
            boolean moved = this.lastPos == null || pos.method_1025(this.lastPos) > 1.0E-4F;
            if (moved) {
               this.points.add(0, pos);
               this.lastPos = pos;
            } else if (this.points.size() > 1) {
               this.points.remove(this.points.size() - 1);
            }

            double acc = 0.0;

            for (int i = 1; i < this.points.size(); i++) {
               acc += this.points.get(i).method_1022(this.points.get(i - 1));
               if (acc > len + 1.0F) {
                  while (this.points.size() > i + 1) {
                     this.points.remove(this.points.size() - 1);
                  }
                  break;
               }
            }

            while (this.points.size() > 400) {
               this.points.remove(this.points.size() - 1);
            }
         } else {
            this.points.clear();
            this.lastPos = null;
         }
      }
   }

   @EventLink
   public void onRender(Event3DRender event) {
      if (this.isEnable() && mc.field_1724 != null && mc.field_1687 != null && this.points.size() >= 2) {
         if (this.firstPerson.isState() || !mc.field_1690.method_31044().method_31034()) {
            float td = event.getTickDelta();
            float len = this.length.get();
            float radius = this.width.get();
            float endRadius = radius * 0.7333333F;
            class_243 head = new class_243(
               class_3532.method_16436(td, mc.field_1724.field_6038, mc.field_1724.method_23317()),
               class_3532.method_16436(td, mc.field_1724.field_5971, mc.field_1724.method_23318()) + 0.85F,
               class_3532.method_16436(td, mc.field_1724.field_5989, mc.field_1724.method_23321())
            );
            List<class_243> raw = new ArrayList<>();
            raw.add(head);
            double acc = 0.0;
            class_243 prev = head;

            for (class_243 pt : this.points) {
               double d = pt.method_1022(prev);
               if (!(d < 1.0E-6)) {
                  if (acc + d >= len) {
                     raw.add(prev.method_35590(pt, (float)(len - acc) / (float)d));
                     acc = len;
                     break;
                  }

                  raw.add(pt);
                  acc += d;
                  prev = pt;
               }
            }

            if (raw.size() >= 2) {
               class_243 dir = raw.get(1).method_1020(raw.get(0));
               if (dir.method_1027() > 1.0E-8) {
                  raw.set(0, raw.get(0).method_1019(dir.method_1029().method_1021(0.25)));
               }

               List<class_243> path = raw.size() >= 3 ? smooth(raw, 3) : raw;
               int n = path.size();
               double[] cum = new double[n];

               for (int i = 1; i < n; i++) {
                  cum[i] = cum[i - 1] + path.get(i).method_1022(path.get(i - 1));
               }

               double total = Math.max(cum[n - 1], 1.0E-6);
               class_243[] tan = new class_243[n];
               class_243[] us = new class_243[n];
               class_243[] vs = new class_243[n];

               for (int i = 0; i < n; i++) {
                  class_243 a = path.get(Math.max(i - 1, 0));
                  class_243 b = path.get(Math.min(i + 1, n - 1));
                  class_243 t = b.method_1020(a);
                  tan[i] = t.method_1027() < 1.0E-10 ? (i > 0 ? tan[i - 1] : new class_243(0.0, 0.0, 1.0)) : t.method_1029();
               }

               class_243 up0 = Math.abs(tan[0].field_1351) > 0.95 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
               us[0] = tan[0].method_1036(up0).method_1029();
               vs[0] = tan[0].method_1036(us[0]).method_1029();

               for (int i = 1; i < n; i++) {
                  class_243 u = us[i - 1].method_1020(tan[i].method_1021(us[i - 1].method_1026(tan[i])));
                  u = u.method_1027() < 1.0E-10 ? us[i - 1] : u.method_1029();
                  us[i] = u;
                  vs[i] = tan[i].method_1036(u).method_1029();
               }

               class_243 cam = event.getCamera().method_19326();
               Matrix4f mat = event.getMatrices().method_23760().method_23761();
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(class_4535.SRC_ALPHA, class_4534.ONE);
               RenderSystem.disableCull();
               RenderSystem.depthMask(false);
               RenderSystem.setShader(class_10142.field_53876);
               class_287 buf = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
               int layers = 10;

               for (int layer = 0; layer < layers; layer++) {
                  boolean core = layer == 0;
                  float k = core ? 0.0F : (float)layer / (layers - 1);
                  float mul = core ? 1.0F : class_3532.method_16439(k, 1.35F, 1.9F);
                  float layerAlpha = core ? 1.0F : 0.2F * (1.0F - k * 0.7F);
                  int rgb = core ? 16777215 : mix(16777215, 14471935, class_3532.method_15363(0.1F + k * 0.9F, 0.0F, 1.0F));
                  class_243[][] ring = new class_243[n][16];
                  int[] col = new int[n];

                  for (int i = 0; i < n; i++) {
                     float t = (float)(cum[i] / total);
                     float pulse = 1.0F + 0.0F * class_3532.method_15374(this.time - t * 8.0F);
                     float base = class_3532.method_16439((float)Math.pow(t, 0.7), radius, endRadius);
                     float r = base * mul * pulse;
                     class_243 p = path.get(i);

                     for (int s = 0; s < 16; s++) {
                        double a = (Math.PI * 2) * s / 16.0;
                        double c = Math.cos(a) * r;
                        double sn = Math.sin(a) * r;
                        ring[i][s] = new class_243(
                           p.field_1352 + us[i].field_1352 * c + vs[i].field_1352 * sn - cam.field_1352,
                           p.field_1351 + us[i].field_1351 * c + vs[i].field_1351 * sn - cam.field_1351,
                           p.field_1350 + us[i].field_1350 * c + vs[i].field_1350 * sn - cam.field_1350
                        );
                     }

                     float fade = (float)Math.pow(1.0F - t, 0.8F);
                     int a8 = class_3532.method_15340((int)(layerAlpha * fade * 255.0F), 0, 255);
                     float hk = class_3532.method_15363(1.0F - t / Math.max(0.18F, 0.01F), 0.0F, 1.0F);
                     float tint = core ? hk * 0.85F * 0.25F : hk * 0.85F * (0.4F + 0.6F * k);
                     int vrgb = mix(rgb, 8084735, class_3532.method_15363(tint, 0.0F, 1.0F));
                     col[i] = a8 << 24 | vrgb & 16777215;
                  }

                  for (int i = 0; i < n - 1; i++) {
                     for (int s = 0; s < 16; s++) {
                        int s2 = (s + 1) % 16;
                        v(buf, mat, ring[i][s], col[i]);
                        v(buf, mat, ring[i][s2], col[i]);
                        v(buf, mat, ring[i + 1][s2], col[i + 1]);
                        v(buf, mat, ring[i + 1][s], col[i + 1]);
                     }
                  }
               }

               class_286.method_43433(buf.method_60800());
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private static void v(class_287 b, Matrix4f m, class_243 p, int argb) {
      b.method_22918(m, (float)p.field_1352, (float)p.field_1351, (float)p.field_1350).method_39415(argb);
   }

   private static int mix(int c1, int c2, float k) {
      int r = (int)class_3532.method_16439(k, c1 >> 16 & 0xFF, c2 >> 16 & 0xFF);
      int g = (int)class_3532.method_16439(k, c1 >> 8 & 0xFF, c2 >> 8 & 0xFF);
      int b = (int)class_3532.method_16439(k, c1 & 0xFF, c2 & 0xFF);
      return r << 16 | g << 8 | b;
   }

   private static List<class_243> smooth(List<class_243> pts, int sub) {
      List<class_243> out = new ArrayList<>();
      int n = pts.size();

      for (int i = 0; i < n - 1; i++) {
         class_243 p0 = pts.get(Math.max(i - 1, 0));
         class_243 p1 = pts.get(i);
         class_243 p2 = pts.get(i + 1);
         class_243 p3 = pts.get(Math.min(i + 2, n - 1));

         for (int s = 0; s < sub; s++) {
            double t = (double)s / sub;
            double t2 = t * t;
            double t3 = t2 * t;
            out.add(
               new class_243(
                  cr(p0.field_1352, p1.field_1352, p2.field_1352, p3.field_1352, t, t2, t3),
                  cr(p0.field_1351, p1.field_1351, p2.field_1351, p3.field_1351, t, t2, t3),
                  cr(p0.field_1350, p1.field_1350, p2.field_1350, p3.field_1350, t, t2, t3)
               )
            );
         }
      }

      out.add(pts.get(n - 1));
      return out;
   }

   private static double cr(double a, double b, double c, double d, double t, double t2, double t3) {
      return 0.5 * (2.0 * b + (-a + c) * t + (2.0 * a - 5.0 * b + 4.0 * c - d) * t2 + (-a + 3.0 * b - 3.0 * c + d) * t3);
   }
}
