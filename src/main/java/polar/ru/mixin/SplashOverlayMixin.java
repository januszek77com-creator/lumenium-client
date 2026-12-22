package polar.ru.mixin;

import java.io.InputStream;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_156;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_425;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_425.class)
public abstract class SplashOverlayMixin {
   @Shadow
   @Final
   private class_310 field_18217;
   @Shadow
   @Final
   private boolean field_18219;
   @Shadow
   private float field_17770;
   @Shadow
   private long field_17771;
   @Shadow
   private long field_18220;
   @Unique
   private static final int POLAR_BG_TOP = 263692;
   @Unique
   private static final int POLAR_BG_BOTTOM = 791590;
   @Unique
   private static final int POLAR_TRACK = 1120812;
   @Unique
   private static final int POLAR_TRACK_BORDER = 2240583;
   @Unique
   private static final int POLAR_TICK = 1779520;
   @Unique
   private static final int POLAR_BAR_BLUE = 3046399;
   @Unique
   private static final int POLAR_BAR_BLUE_LIGHT = 7317759;
   @Unique
   private static final int POLAR_BAR_HEAD = 10274047;
   @Unique
   private static final int POLAR_DOT_DIM = 2766160;
   @Unique
   private static final int POLAR_DOT_LIT = 6068223;
   @Unique
   private static final int POLAR_TEXT_BLUE = 12572671;
   @Unique
   private static final int POLAR_AMBIENT = 3046399;
   @Unique
   private static final class_2960 POLAR_TITLE_TEX = class_2960.method_60655("lumenium", "textures/gui/lumenium_loading_title.png");
   @Unique
   private static final int POLAR_BAR_CYAN = 7329535;
   @Unique
   private static float polar$shown = 0.0F;
   @Unique
   private static long polar$lastMs = -1L;
   @Unique
   private static boolean polar$titleReady = false;
   @Unique
   private static boolean polar$titleFailed = false;
   @Unique
   private static int polar$titleW = 0;
   @Unique
   private static int polar$titleH = 0;
   @Unique
   private static boolean polar$reported = false;
   @Unique
   private static volatile boolean polar$disabled = false;
   @Unique
   private static volatile boolean polar$bootPhase = true;

   @Unique
   private static void polar$ellipse(class_332 c, int cx, int cy, int rx, int ry, int argb) {
      if (rx > 0 && ry > 0) {
         for (int dy = -ry; dy < ry; dy += 2) {
            float t = (float)(dy + 1) / ry;
            int hw = (int)(rx * Math.sqrt(Math.max(0.0F, 1.0F - t * t)));
            if (hw > 0) {
               c.method_25294(cx - hw, cy + dy, cx + hw, cy + dy + 2, argb);
            }
         }
      }
   }

   @Unique
   private static int polar$withAlpha(int rgb, int alpha) {
      return (alpha & 0xFF) << 24 | rgb & 16777215;
   }

   @Unique
   private static int polar$blend(int rgb, int globalAlpha, int elementAlpha) {
      return polar$withAlpha(rgb, globalAlpha * elementAlpha / 255);
   }

   @Unique
   private static int polar$lerpRgb(int from, int to, float t) {
      int r = (int)((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
      int g = (int)((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
      int b = (int)((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
      return r << 16 | g << 8 | b;
   }

   @Unique
   private static void polar$report(Throwable t) {
      if (!polar$reported) {
         polar$reported = true;
         System.out.println("[Lumenium] Custom loading screen disabled itself after an error (vanilla screen active): " + t);
      }
   }

   @Unique
   private static void polar$ensureTitleTexture() {
      if (!polar$titleReady && !polar$titleFailed) {
         class_1060 tm = class_310.method_1551().method_1531();
         if (tm != null) {
            try (InputStream in = SplashOverlayMixin.class.getResourceAsStream("/assets/lumenium/textures/gui/lumenium_loading_title.png")) {
               if (in != null) {
                  class_1011 img = class_1011.method_4309(in);
                  class_1043 tex = new class_1043(img);
                  tex.method_4527(true, false);
                  tm.method_4616(POLAR_TITLE_TEX, tex);
                  polar$titleW = img.method_4307();
                  polar$titleH = img.method_4323();
                  polar$titleReady = true;
               } else {
                  polar$titleFailed = true;
               }
            } catch (Throwable t) {
               polar$titleFailed = true;
               polar$report(t);
            }
         }
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"), require = 0)
   private void polar$customScreen(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!polar$disabled) {
         try {
            long now = class_156.method_658();
            if (this.field_17771 > -1L) {
               polar$bootPhase = false;
            }

            float f = this.field_17771 > -1L ? (float)(now - this.field_17771) / 1000.0F : -1.0F;
            float g = this.field_18220 > -1L ? (float)(now - this.field_18220) / 500.0F : -1.0F;
            int alpha;
            if (f >= 1.0F) {
               alpha = class_3532.method_15386((1.0F - class_3532.method_15363(f - 1.0F, 0.0F, 1.0F)) * 255.0F);
            } else if (this.field_18219) {
               alpha = class_3532.method_15386(class_3532.method_15363(g, 0.15F, 1.0F) * 255.0F);
            } else {
               alpha = 255;
            }

            if (alpha <= 2) {
               return;
            }

            int w = context.method_51421();
            int h = context.method_51443();
            float target = class_3532.method_15363(this.field_17770, 0.0F, 1.0F);
            float dt = polar$lastMs < 0L ? 0.0F : Math.min(0.1F, (float)(now - polar$lastMs) / 1000.0F);
            polar$lastMs = now;
            if (target < polar$shown - 0.3F) {
               polar$shown = target;
            }

            polar$shown = polar$shown + (target - polar$shown) * Math.min(1.0F, dt * 7.0F);
            if (target >= 0.999F) {
               polar$shown = Math.max(polar$shown, 0.999F);
            }

            int barW = (int)Math.min(w * 0.6F, 340.0F);
            int barH = 5;
            int x1 = w / 2 - barW / 2;
            int y1 = (int)(h * 0.58F) - barH / 2;
            int tw = 0;
            int th = 0;
            int tx = 0;
            int ty = 0;

            try {
               polar$ensureTitleTexture();
               if (polar$titleReady && polar$titleW > 0 && polar$titleH > 0) {
                  tw = (int)Math.min(w * 0.6F, 270.0F);
                  th = Math.max(1, (int)((float)tw * polar$titleH / polar$titleW));
                  tx = w / 2 - tw / 2;
                  ty = y1 - th - 16 + (int)(class_3532.method_15374((float)now / 950.0F) * 1.6F);
               }
            } catch (Throwable var31) {
               polar$titleFailed = true;
               polar$report(var31);
            }

            int bands = Math.max(8, Math.min(64, h / 6));

            for (int i = 0; i < bands; i++) {
               int by0 = h * i / bands;
               int by1 = h * (i + 1) / bands;
               int bg = polar$lerpRgb(263692, 791590, (i + 0.5F) / bands);
               context.method_25294(0, by0, w, by1, polar$blend(bg, alpha, 255));
            }

            for (int i = 0; i < 36; i++) {
               int period = 9 + i * 31 % 12;
               float t = ((float)now / 1000.0F / period + i * 0.137F) % 1.0F;
               float sx = i * 7919 % 1000 / 1000.0F;
               int px = (int)(w * sx + class_3532.method_15374((float)now / 1200.0F + i) * 6.0F);
               int py = (int)(h * (1.0F - t));
               int psize = i % 3 == 0 ? 2 : 1;
               float twinkle = 0.5F + 0.5F * class_3532.method_15374((float)now / 400.0F + i * 1.7F);
               int pa = (int)(150.0F * twinkle * class_3532.method_15374(t * (float) Math.PI));
               if (pa > 4) {
                  context.method_25294(px, py, px + psize, py + psize, polar$blend(i % 4 == 0 ? 10274047 : 6068223, alpha, pa));
               }
            }

            int gcy = th > 0 ? ty + th / 2 : y1 - 36;
            float breathe = 0.85F + 0.15F * class_3532.method_15374((float)now / 1100.0F);

            for (int layer = 0; layer < 4; layer++) {
               float k = 1.0F - layer * 0.22F;
               int rx = (int)(Math.min(w * 0.34F, 190.0F) * k * breathe);
               int ry = (int)(54.0F * k * breathe);
               polar$ellipse(context, w / 2, gcy, rx, ry, polar$blend(3046399, alpha, 9));
            }

            context.method_25294(0, y1 - 22, w, y1 + barH + 22, polar$blend(3046399, alpha, 6));
            context.method_25294(0, y1 - 11, w, y1 + barH + 11, polar$blend(3046399, alpha, 8));
            context.method_25294(x1 - 1, y1 - 1, x1 + barW + 1, y1 + barH + 1, polar$blend(2240583, alpha, 255));
            context.method_25294(x1, y1, x1 + barW, y1 + barH, polar$blend(1120812, alpha, 255));

            for (int i = 1; i < 10; i++) {
               int tickX = x1 + (int)((float)barW * i / 10.0F);
               context.method_25294(tickX, y1 + 1, tickX + 1, y1 + barH - 1, polar$blend(1779520, alpha, 255));
            }

            int fillW = class_3532.method_15386(barW * class_3532.method_15363(polar$shown, 0.0F, 1.0F));
            if (fillW > 0) {
               int strips = Math.min(fillW, 48);

               for (int k = 0; k < strips; k++) {
                  int xa = x1 + fillW * k / strips;
                  int xb = x1 + fillW * (k + 1) / strips;
                  float gt = (float)(xa - x1) / barW;
                  context.method_25294(xa, y1, xb, y1 + barH, polar$blend(polar$lerpRgb(3046399, 7329535, gt), alpha, 255));
               }

               context.method_25294(x1, y1, x1 + fillW, y1 + 1, polar$blend(16777215, alpha, 70));
               int shW = 20;
               float shT = (float)(now % 1900L) / 1900.0F;
               int shX = x1 - shW + (int)((barW + 2 * shW) * shT);
               int sa = Math.max(shX, x1);
               int sb = Math.min(shX + shW, x1 + fillW);
               if (sb > sa) {
                  context.method_25294(sa, y1, sb, y1 + barH, polar$blend(16777215, alpha, 38));
               }

               if (fillW >= 3) {
                  int hx = x1 + fillW;
                  context.method_25294(hx - 6, y1 - 2, hx + 2, y1 + barH + 2, polar$blend(10274047, alpha, 26));
                  context.method_25294(hx - 2, y1, hx, y1 + barH, polar$blend(10274047, alpha, 255));
               }
            }

            if (tw > 0 && th > 0) {
               try {
                  int pulse = 232 + (int)(23.0F * (0.5F + 0.5F * class_3532.method_15374((float)now / 1300.0F)));
                  int tint = polar$blend(16777215, alpha, Math.min(pulse, 255));
                  context.method_25293(
                     id -> class_1921.method_62277(id),
                     POLAR_TITLE_TEX,
                     tx,
                     ty,
                     0.0F,
                     0.0F,
                     tw,
                     th,
                     polar$titleW,
                     polar$titleH,
                     polar$titleW,
                     polar$titleH,
                     tint
                  );
               } catch (Throwable var31b) {
                  polar$titleFailed = true;
                  polar$report(var31b);
               }
            }

            int dotY = y1 + barH + 7;

            for (int i = 0; i < 3; i++) {
               float wave = 0.5F + 0.5F * class_3532.method_15374((float)now / 260.0F - i * 1.05F);
               int dotColor = polar$lerpRgb(2766160, 6068223, wave);
               int dotAlpha = (int)((110.0F + 145.0F * wave) * alpha / 255.0F);
               int dx = w / 2 - 9 + i * 8;
               context.method_25294(dx, dotY, dx + 2, dotY + 2, polar$withAlpha(dotColor, dotAlpha));
            }

            if (!polar$bootPhase) {
               try {
                  class_327 font = this.field_18217.field_1772;
                  if (font != null) {
                     String pct = (int)(class_3532.method_15363(this.field_17770, 0.0F, 1.0F) * 100.0F) + "%";
                     context.method_25300(font, pct, w / 2, dotY + 7, polar$blend(12572671, alpha, 200));
                  }
               } catch (Throwable var30) {
                  polar$report(var30);
               }
            }
         } catch (Throwable var32) {
            polar$disabled = true;
            polar$report(var32);
         }
      }
   }
}
