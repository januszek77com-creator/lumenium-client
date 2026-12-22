package polar.ru.client.modules.impl.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_9011;
import net.minecraft.class_9022;
import net.minecraft.class_9025;
import polar.ru.polar;
import polar.ru.api.storages.implement.helpertstorages.Theme;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.misc.NameProtect;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class CustomScoreBoard extends Module {
   public static final CustomScoreBoard INSTANCE = new CustomScoreBoard();
   private static final long APPEAR_MS = 240L;
   private static final int LINE_H = 11;
   private static final int TITLE_H = 13;
   private static final int PAD_X = 5;
   private final ModeSetting color = new ModeSetting("Color", "Theme", "Theme", "Rainbow", "White", "Red", "Orange", "Yellow", "Green", "Blue", "Pink");
   private final FloatSetting opacity = new FloatSetting("Opacity", 0.7F, 0.1F, 1.0F, 0.05F);
   private final FloatSetting maxLines = new FloatSetting("Max Lines", 15.0F, 5.0F, 15.0F, 1.0F);
   private final BooleanSetting animations = new BooleanSetting("Animations", true);
   private final BooleanSetting scores = new BooleanSetting("Scores", true);
   private final BooleanSetting shadow = new BooleanSetting("Text Shadow", true);
   private final Map<String, Long> firstSeen = new HashMap<>();
   private AnimationUtils widthAnim = new AnimationUtils(0.0F, 9.0F, Easings.SINE_IN_OUT);
   private boolean renderFailed = false;
   private long cachedFingerprint = Long.MIN_VALUE;
   private long cachedAtMs = 0L;
   private List<CustomScoreBoard.Line> cachedLines = null;
   private class_2561 cachedTitle = null;

   private CustomScoreBoard() {
      super("Custom ScoreBoard", "Custom smooth scoreboard with animated entries", Module.ModuleCategory.HUD);
      this.color.visible(this::isEnable);
      this.opacity.visible(this::isEnable);
      this.maxLines.visible(this::isEnable);
      this.animations.visible(this::isEnable);
      this.scores.visible(this::isEnable);
      this.shadow.visible(this::isEnable);
      this.addSettings(this.color, this.opacity, this.maxLines, this.animations, this.scores, this.shadow);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.firstSeen.clear();
      this.widthAnim = new AnimationUtils(0.0F, 9.0F, Easings.SINE_IN_OUT);
      this.cachedLines = null;
      this.cachedFingerprint = Long.MIN_VALUE;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.firstSeen.clear();
      this.cachedLines = null;
      this.cachedFingerprint = Long.MIN_VALUE;
   }

   public boolean renderCustom(class_332 context, class_266 objective) {
      if (this.isEnable() && !this.renderFailed && mc.field_1687 != null) {
         try {
            long now = System.currentTimeMillis();
            long fp = this.computeFingerprint(objective);
            if (this.cachedLines == null || fp != this.cachedFingerprint || now - this.cachedAtMs >= 1500L) {
               List<CustomScoreBoard.Line> lines = this.collectLines(objective);
               if (lines == null) {
                  this.cachedLines = null;
                  this.cachedFingerprint = Long.MIN_VALUE;
                  return false;
               }

               this.cachedLines = lines;
               this.cachedTitle = this.patch(objective.method_1114());
               this.cachedFingerprint = fp;
               this.cachedAtMs = now;
            }

            this.drawSidebar(context, this.cachedLines, this.cachedTitle);
            return true;
         } catch (Throwable t) {
            this.renderFailed = true;
            System.err.println("[CustomScoreBoard] render failed once, vanilla fallback for this session: " + t);
            return false;
         }
      } else {
         return false;
      }
   }

   private long computeFingerprint(class_266 objective) {
      long fp = 17L;
      fp = fp * 31L + Float.floatToIntBits(this.maxLines.get());
      fp = fp * 31L + (this.scores.isState() ? 1L : 0L);
      fp = fp * 31L + (NameProtect.INSTANCE != null && NameProtect.INSTANCE.isEnable() ? 1L : 0L);
      fp = fp * 31L + objective.method_1114().hashCode();
      fp = fp * 31L + objective.method_55380(class_9025.field_47567).hashCode();
      class_269 scoreboard = objective.method_1117();
      int count = 0;

      for (class_9011 entry : scoreboard.method_1184(objective)) {
         if (!entry.method_55385()) {
            fp += entry.comp_2127().hashCode() * 1000003L;
            fp += entry.comp_2128();
            class_268 team = scoreboard.method_1164(entry.comp_2127());
            fp += (team == null ? 0 : team.method_1202().hashCode() + team.method_1140().hashCode()) * 31L;
            count++;
         }
      }

      return fp * 31L + count;
   }

   private List<CustomScoreBoard.Line> collectLines(class_266 objective) {
      class_310 client = class_310.method_1551();
      class_269 scoreboard = objective.method_1117();
      class_9022 numberFormat = objective.method_55380(class_9025.field_47567);
      int limit = Math.max(5, (int)this.maxLines.get());
      List<CustomScoreBoard.Line> lines = new ArrayList<>();
      scoreboard.method_1184(objective)
         .stream()
         .filter(entry -> !entry.method_55385())
         .sorted(Comparator.comparing(class_9011::comp_2128).reversed().thenComparing(class_9011::comp_2127, String.CASE_INSENSITIVE_ORDER))
         .limit(limit)
         .forEachOrdered(entry -> {
            try {
               class_268 team = scoreboard.method_1164(entry.comp_2127());
               class_2561 name = this.patch(class_268.method_1142(team, entry.method_55387()));
               class_2561 score = this.scores.isState() ? entry.method_55386(numberFormat) : class_2561.method_43473();
               int scoreWidth = client.field_1772.method_27525(score);
               int nameWidth = client.field_1772.method_27525(name);
               lines.add(new CustomScoreBoard.Line(entry.comp_2127() + "|" + name.getString(), name, score, nameWidth, scoreWidth));
            } catch (Exception e) {
               class_2561 fallback = class_2561.method_43470("...");
               lines.add(new CustomScoreBoard.Line("err", fallback, class_2561.method_43473(), 0, 0));
            }
         });
      this.cleanupCache();
      return lines;
   }

   private void drawSidebar(class_332 context, List<CustomScoreBoard.Line> lines, class_2561 title) {
      class_310 client = class_310.method_1551();
      int titleWidth = client.field_1772.method_27525(title);
      int textWidth = titleWidth;

      for (CustomScoreBoard.Line line : lines) {
         int w = line.nameWidth + (line.scoreWidth > 0 ? 4 + line.scoreWidth : 0);
         textWidth = Math.max(textWidth, w);
      }

      int panelW = textWidth + 10;
      float smoothW = panelW;
      if (this.animations.isState()) {
         this.widthAnim.update(panelW);
         smoothW = Math.max(12.0F, this.widthAnim.getValue());
      }

      int panelH = 14 + lines.size() * 11 + 2;
      int windowW = context.method_51421();
      int windowH = context.method_51443();
      int bottom = windowH / 2 + panelH / 3;
      int top = bottom - panelH;
      int right = windowW - 3;
      float left = right - smoothW;
      int accent = this.resolveAccentColor();
      int bgAlpha = Math.max(24, (int)(255.0F * (0.35F + 0.65F * this.opacity.get())));
      int bg = ColorUtils.rgba(0, 0, 0, bgAlpha);
      RenderUtils.drawRoundedRect(context.method_51448(), left, top, smoothW, panelH, 5.0F, bg);
      RenderUtils.drawRoundedRect(context.method_51448(), left + 3.0F, top + 3, smoothW - 6.0F, 2.0F, 1.0F, ColorUtils.applyAlpha(accent, 0.9F));
      RenderUtils.drawRoundedRect(context.method_51448(), left + 3.0F, top + 13, smoothW - 6.0F, 0.8F, 0.4F, ColorUtils.rgba(255, 255, 255, 26));
      int textFlags = this.shadow.isState() ? 1 : 0;
      long now = System.currentTimeMillis();
      int titleColor = -1;
      context.method_51439(client.field_1772, title, (int)(right - smoothW / 2.0F) - titleWidth / 2, top + 5, titleColor, this.shadow.isState());

      for (int i = 0; i < lines.size(); i++) {
         CustomScoreBoard.Line line = lines.get(i);
         float ease = 1.0F;
         if (this.animations.isState()) {
            Long seen = this.firstSeen.putIfAbsent(line.key, now);
            long age = now - (seen == null ? now : seen);
            float p = Math.min(1.0F, (float)age / 240.0F);
            ease = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
         } else {
            this.firstSeen.put(line.key, 0L);
         }

         float dx = (1.0F - ease) * 7.0F;
         int alpha = (int)(255.0F * ease);
         if (alpha > 4) {
            int y = top + 13 + 1 + i * 11 + 1;
            int nameColor = 16777215 | alpha << 24;
            int xName = (int)left + 5 + (int)dx;
            context.method_51439(client.field_1772, line.name, xName, y, nameColor, this.shadow.isState());
            if (line.scoreWidth > 0) {
               int scoreColor = 16777215 | alpha << 24;
               context.method_51439(client.field_1772, line.score, (int)(right - 5.0F - line.scoreWidth - dx), y, scoreColor, this.shadow.isState());
            }
         }
      }
   }

   private class_2561 patch(class_2561 text) {
      try {
         if (NameProtect.INSTANCE != null && NameProtect.INSTANCE.isEnable()) {
            return NameProtect.INSTANCE.patchText(text);
         }
      } catch (Throwable var3) {
      }

      return text;
   }

   private void cleanupCache() {
      if (this.firstSeen.size() > 128) {
         this.firstSeen.clear();
      }
   }

   private int resolveAccentColor() {
      String mode = this.color.getCurrent();
      if ("Theme".equals(mode)) {
         if (polar.INSTANCE != null && polar.INSTANCE.themeStorage != null) {
            Theme theme = polar.INSTANCE.themeStorage.getThemes().getTheme();
            if (!theme.getName().equals("Rainbow")) {
               return ColorUtils.applyAlpha(theme.color[0], 1.0F);
            }
         }

         return ColorUtils.getThemeColor();
      } else {
         if ("Rainbow".equals(mode)) {
            return ColorUtils.rainbow(30, 0, 0.65F, 1.0F, 1.0F);
         }

         int rgb = switch (mode) {
            case "White" -> 15921906;
            case "Red" -> 14694970;
            case "Orange" -> 15237162;
            case "Yellow" -> 15256362;
            case "Green" -> 4183659;
            case "Blue" -> 3829728;
            case "Pink" -> 15756223;
            default -> 10181616;
         };
         return ColorUtils.rgba(ColorUtils.r(rgb), ColorUtils.g(rgb), ColorUtils.b(rgb), 255);
      }
   }

   private static final class Line {
      final String key;
      final class_2561 name;
      final class_2561 score;
      final int nameWidth;
      final int scoreWidth;

      Line(String key, class_2561 name, class_2561 score, int nameWidth, int scoreWidth) {
         this.key = key;
         this.name = name;
         this.score = score;
         this.nameWidth = nameWidth;
         this.scoreWidth = scoreWidth;
      }
   }
}
