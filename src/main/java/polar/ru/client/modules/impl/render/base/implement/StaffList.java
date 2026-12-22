package polar.ru.client.modules.impl.render.base.implement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.minecraft.class_1934;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_640;
import net.minecraft.class_742;
import polar.ru.polar;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.draggable.Draggable;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.FontBridge;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.api.utils.render.fonts.ttf.MCFontRenderer;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;

public class StaffList extends InterfaceProcessing {
   private static final float BASE_MIN_WIDTH = 64.0F;
   private static final float EXTRA_WIDTH = 0.0F;
   private static final float ROW_RIGHT_MARGIN = 25.0F;
   private static final float ROW_HEIGHT = 10.9F;
   private static final float HEADER_HEIGHT = 16.0F;
   private static final float HEADER_GAP = 0.0F;
   private static final float CONTENT_PAD_TOP = 2.0F;
   private static final float CONTENT_PAD_BOTTOM = 0.8F;
   private static final int STATUS_VANISH_COLOR = -47526;
   private static final int STATUS_GM3_COLOR = -9146;
   private static final int STATUS_ONLINE_COLOR = -10158216;
   private static final int STATUS_NEAR_COLOR = -10170369;
   private final class_310 mc = class_310.method_1551();
   private final Map<String, StaffList.StaffData> staffDataCache = new LinkedHashMap<>();
   private final Map<String, AnimationUtils> staffAnimations = new HashMap<>();
   private final Set<String> activeStaff = new HashSet<>();
   private final Pattern namePattern = Pattern.compile("^\\w{3,16}$");
   private final Pattern botPattern = Pattern.compile("^\\d+$");
   private final Set<String> validStaffPrefixes = new HashSet<>();
   private final AnimationUtils widthAnimation = new AnimationUtils(60.0F, 10.5F, Easings.QUAD_OUT);
   private final AnimationUtils heightAnimation = new AnimationUtils(16.0F, 10.5F, Easings.QUAD_OUT);
   private long lastStaffUpdate = 0L;
   private final List<String> visiblePlayers = new ArrayList<>();
   private final Set<String> animationScratch = new HashSet<>();
   private Font font12;
   private Font font13;
   private Font font14;
   private Font iconFont;

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   private Font icons(int size) {
      return Fonts.getFont("icon", size);
   }

   private MCFontRenderer divineIcons(int size) {
      return FontBridge.ttf("divine_icons.ttf", size);
   }

   public StaffList(Draggable draggable) {
      super(draggable);
      this.validStaffPrefixes
         .addAll(
            Arrays.asList(
               "mod",
               "der",
               "мод",
               "модер",
               "модератор",
               "moder",
               "moderator",
               "ml. moder",
               "мл. модер",
               "ml moder",
               "moder+",
               "модер+",
               "d.moder",
               "st. moder",
               "ст. модер",
               "st moder",
               "старший модер",
               "gl. moder",
               "гл. модер",
               "gl moder",
               "главный модер",
               "adm",
               "адм",
               "админ",
               "admin",
               "administrator",
               "ml. admin",
               "мл. админ",
               "ml admin",
               "владе",
               "owner",
               "wne",
               "supp",
               "ꜱupp",
               "support",
               "media",
               "помо",
               "помощ",
               "помощник",
               "d. helper",
               "дежурный",
               "helper",
               "хелпер",
               "dev",
               "раз",
               "разработчик",
               "developer",
               "таф",
               "taf",
               "staff",
               "стафф",
               "сотрудник",
               "curat",
               "курато",
               "куратор",
               "yt",
               "ютуб",
               "youtube",
               "стажер",
               "trainee",
               "отри"
            )
         );
   }

   private AnimationUtils getAnimation(String name) {
      return this.staffAnimations.computeIfAbsent(name, n -> new AnimationUtils(0.0F, 10.5F, Easings.QUAD_OUT));
   }

   private void initFonts() {
      if (this.font12 == null) {
         this.font12 = Fonts.getFont("suisse", 12);
         this.font13 = Fonts.getFont("suisse", 13);
         this.font14 = Fonts.getFont("suisse", 14);
         this.iconFont = Fonts.getFont("icon", 13);
      }
   }

   private boolean isBot(String name) {
      return this.botPattern.matcher(name).matches();
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      if (this.mc.field_1724 != null && this.mc.field_1687 != null) {
         this.initFonts();
         long now = System.currentTimeMillis();
         if (now - this.lastStaffUpdate > 500L) {
            this.updateStaffCache();
            this.lastStaffUpdate = now;
         }

         this.updateAnimations();
         List<String> visible = this.getVisiblePlayers();
         boolean hasVisibleStaff = false;

         for (String name : visible) {
            AnimationUtils anim = this.getAnimation(name);
            if (anim.getValue() > 0.01F) {
               hasVisibleStaff = true;
               break;
            }
         }

         if (!hasVisibleStaff) {
            this.draggable.setWidth(0.0F);
            this.draggable.setHeight(0.0F);
         } else {
            this.renderDefaultStyle(eventRender);
            super.onRender(eventRender);
         }
      }
   }

   private boolean matchesStaffPrefix(String prefix) {
      String lower = prefix.toLowerCase(Locale.ROOT);

      for (String p : this.validStaffPrefixes) {
         if (lower.contains(p)) {
            return true;
         }
      }

      return false;
   }

   private void updateStaffCache() {
      this.activeStaff.clear();
      String selfName = this.mc.field_1724.method_5477().getString();

      for (class_268 team : this.mc.field_1687.method_8428().method_1159()) {
         Collection<String> players = team.method_1204();
         if (players.size() == 1) {
            String name = players.iterator().next();
            if (this.namePattern.matcher(name).matches() && !this.isBot(name) && !name.equals(selfName)) {
               class_640 info = this.mc.method_1562().method_2874(name);
               boolean vanish = info == null;
               boolean isGM3 = info != null && info.method_2958() == class_1934.field_9219;
               class_2561 prefixText = team.method_1144();
               if (this.matchesStaffPrefix(prefixText.getString()) || vanish || isGM3 || polar.INSTANCE.staffStorage.isStaff(name)) {
                  this.activeStaff.add(name);
                  boolean isNear = !vanish && !isGM3 && this.isPlayerNearby(name);
                  String status = vanish ? "VANISH" : (isGM3 ? "GM3" : (isNear ? "NEAR" : "ONLINE"));
                  StaffList.StaffData existing = this.staffDataCache.computeIfAbsent(name, n -> new StaffList.StaffData(status));
                  existing.status = status;
                  existing.prefix = prefixText.getString();
                  existing.rankLabel = this.resolveRankLabel(team, existing.prefix, name);
                  existing.segments = new ArrayList<>();
                  this.calculateWidths(existing, name);
               }
            }
         }
      }
   }

   private boolean isPlayerNearby(String name) {
      if (this.mc.field_1687 == null) {
         return false;
      }

      for (class_742 player : this.mc.field_1687.method_18456()) {
         if (player.method_5477().getString().equals(name)) {
            return true;
         }
      }

      return false;
   }

   private void calculateWidths(StaffList.StaffData data, String name) {
      data.prefixWidth12 = this.issue(12).getWidth(data.prefix == null ? "" : data.prefix) + 4.0F;
      data.rankWidth12 = data.rankLabel != null && !data.rankLabel.isEmpty() ? this.issue(12).getWidth(data.rankLabel) + 3.0F : 0.0F;
      data.nameWidth12 = this.issue(12).getWidth(name);
   }

   private void updateAnimations() {
      this.animationScratch.clear();
      this.animationScratch.addAll(this.staffAnimations.keySet());
      this.animationScratch.addAll(this.activeStaff);

      for (String name : this.animationScratch) {
         this.getAnimation(name).update(this.activeStaff.contains(name) ? 1.0F : 0.0F);
      }
   }

   private List<String> getVisiblePlayers() {
      this.visiblePlayers.clear();

      for (Entry<String, AnimationUtils> e : this.staffAnimations.entrySet()) {
         if (e.getValue().getValue() > 0.01F) {
            this.visiblePlayers.add(e.getKey());
         }
      }

      Collections.sort(this.visiblePlayers);
      return this.visiblePlayers;
   }

   private int getStatusColor(String status) {
      return switch (status) {
         case "VANISH" -> -47526;
         case "GM3" -> -9146;
         case "NEAR" -> -10170369;
         default -> -10158216;
      };
   }

   private String getStatusLabel(String status) {
      return switch (status) {
         case "VANISH" -> "Vanish";
         case "GM3" -> "GM3";
         case "NEAR" -> "Near";
         default -> "Online";
      };
   }

   private String resolveRankLabel(class_268 team, String prefix, String name) {
      String label = this.getRankLabel(prefix);
      if (!label.isEmpty()) {
         return label;
      }

      if (team != null) {
         label = this.getRankLabel(team.method_1197());
         if (!label.isEmpty()) {
            return label;
         }
      }

      return polar.INSTANCE.staffStorage != null && polar.INSTANCE.staffStorage.isStaff(name) ? "staff" : "";
   }

   private String getRankLabel(String prefix) {
      if (prefix == null) {
         return "";
      } else {
         String lower = prefix.toLowerCase(Locale.ROOT);
         if (lower.contains("?") || lower.contains("spectator")) {
            return "? Spectator";
         } else if (lower.contains("media")) {
            return "ꔁ media";
         } else if (lower.contains("helper")) {
            return "ꔉ helper";
         } else if (lower.contains("ml. moder") || lower.contains("ml moder")) {
            return "ꔓ ml.moder";
         } else if (lower.contains("moder+") || lower.contains("d.moder")) {
            return "ꔡ moder+";
         } else if (lower.contains("st. moder") || lower.contains("st moder") || lower.contains("старший мод")) {
            return "ꔥ st.moder";
         } else if (lower.contains("gl. moder") || lower.contains("gl moder") || lower.contains("главный мод")) {
            return "ꔩ gl.moder";
         } else if (lower.contains("ml. admin") || lower.contains("ml admin")) {
            return "ꔳ ml.admin";
         } else if (lower.contains("?") || lower.contains("d.mladmin") || lower.contains("d.ml admin")) {
            return "? d.mladmin";
         } else if (!lower.contains("admin") && !lower.contains("adm") && !lower.contains("админ")) {
            return lower.contains("moder") ? "ꔗ moder" : "";
         } else {
            return "ꔷ admin";
         }
      }
   }

   private void renderDefaultStyle(EventRender.Default eventRender) {
      float baseX = this.draggable.getX();
      float y = this.draggable.getY();
      class_4587 matrices = eventRender.getContext().method_51448();
      int colorTheme = this.getStableThemeColor();
      List<String> visible = this.getVisiblePlayers();
      float targetWidth = 64.0F;
      int visibleCount = 0;

      for (String name : visible) {
         AnimationUtils anim = this.getAnimation(name);
         if (!(anim.getValue() <= 0.01F)) {
            StaffList.StaffData data = this.staffDataCache.get(name);
            if (data != null) {
               visibleCount++;
               String statusLabel = this.getStatusLabel(data.status);
               float statusWidth = this.issue(10).getWidth(statusLabel) + 4.0F;
               float rowWidth = data.nameWidth12 + 4.0F + statusWidth + 25.0F + 5.0F;
               if (rowWidth > targetWidth) {
                  targetWidth = rowWidth;
               }
            }
         }
      }

      float targetHeight = 18.0F + visibleCount * 10.9F + 0.8F;
      this.widthAnimation.update(targetWidth);
      this.heightAnimation.update(targetHeight);
      float width = this.widthAnimation.getValue() + 0.0F;
      float height = this.heightAnimation.getValue();
      float rightEdge = baseX + width;
      float x = baseX;
      RenderUtils.drawDefaultHudElementRects(matrices, baseX, y, width, height, colorTheme, this.isUnusualRectType());
      this.issue(14).draw(matrices, "Staffs", baseX + 5.2F, y + 6.0F, -1);
      MCFontRenderer divineIcon = this.divineIcons(14);
      if (divineIcon != null) {
         divineIcon.drawString("d", rightEdge - 12.0F, y + 7.0F, colorTheme);
      } else {
         this.icons(14).draw(matrices, "F", rightEdge - 12.0F, y + 7.0F, colorTheme);
      }

      float offsetY = 18.0F;

      for (String namex : visible) {
         AnimationUtils anim = this.getAnimation(namex);
         float animValue = anim.getValue();
         if (!(animValue <= 0.01F)) {
            StaffList.StaffData data = this.staffDataCache.get(namex);
            if (data != null) {
               ScissorUtils.push();
               ScissorUtils.setFromComponentCoordinates(x, y, width, height);
               int alpha = (int)(255.0F * animValue);
               int textColor = ColorUtils.rgba(255, 255, 255, alpha);
               float textX = x + 5.2F;
               if (data.rankLabel != null && !data.rankLabel.isEmpty()) {
                  String roleText = "  [" + data.rankLabel + "]";
                  this.issue(12).draw(matrices, roleText, textX, y + offsetY + 1.0F, ColorUtils.rgba(150, 255, 180, alpha));
                  textX += this.issue(12).getWidth(roleText) + 4.0F;
               }

               this.issue(13).draw(matrices, namex, textX, y + offsetY + 1.0F, textColor);
               String statusLabel = this.getStatusLabel(data.status);
               float statusBoxWidth = Math.max(this.issue(10).getStringWidth(statusLabel) + 4.0F, 9.0F);
               float statusBoxX = rightEdge - statusBoxWidth - 3.0F;
               RenderUtils.drawBlur(
                  matrices, statusBoxX - 0.25F, y + offsetY - 2.4F, statusBoxWidth + 0.5F, 9.5F, 1.5F, 5.0F, ColorUtils.rgba(255, 255, 255, 255)
               );
               RenderUtils.drawBlur(matrices, statusBoxX - 0.25F, y + offsetY - 2.4F, statusBoxWidth + 0.5F, 9.5F, 1.5F, 5.0F, ColorUtils.rgba(0, 0, 0, 180));
               int statusColor = this.getStatusColor(data.status);
               this.issue(12)
                  .drawCenteredString(
                     matrices, statusLabel, statusBoxX + statusBoxWidth / 2.0F, y + offsetY + 1.5F, ColorUtils.setAlphaColor(statusColor, alpha)
                  );
               offsetY += 10.9F * animValue;
               ScissorUtils.pop();
               ScissorUtils.unset();
            }
         }
      }

      this.draggable.setWidth(width);
      this.draggable.setHeight(height);
   }

   private int getStableThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private static class PrefixSegment {
      final String text;
      final int color;
      float width12;

      PrefixSegment(String text, int color) {
         this.text = text;
         this.color = color;
      }
   }

   private static class StaffData {
      String status;
      String prefix;
      String rankLabel;
      List<StaffList.PrefixSegment> segments;
      float prefixWidth12;
      float rankWidth12;
      float nameWidth12;

      StaffData(String status) {
         this.status = status;
         this.segments = new ArrayList<>();
      }
   }
}
