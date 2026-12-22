package polar.ru.client.modules.impl.hud;

import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.class_1659;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_338;
import net.minecraft.class_3532;
import net.minecraft.class_9848;
import net.minecraft.class_303.class_7590;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public final class CustomChat extends Module {
   public static final CustomChat INSTANCE = new CustomChat();
   private static final long APPEAR_MS = 260L;
   private static final long STRIP_MS = 1000L;
   private final ModeSetting color = new ModeSetting("Color", "Theme", "Theme", "Rainbow", "White", "Red", "Orange", "Yellow", "Green", "Blue", "Pink");
   private final FloatSetting opacity = new FloatSetting("Opacity", 1.0F, 0.1F, 1.0F, 0.05F);
   private final BooleanSetting rounded = new BooleanSetting("Rounded Background", true);
   private final BooleanSetting animations = new BooleanSetting("Animations", true);
   private final BooleanSetting strip = new BooleanSetting("New Indicator", true);
   private final BooleanSetting shadow = new BooleanSetting("Text Shadow", true);
   private final WeakHashMap<Object, Long> firstSeen = new WeakHashMap<>();
   private boolean renderFailed = false;

   private CustomChat() {
      super("Custom Chat", "Custom smooth chat with animated messages", Module.ModuleCategory.HUD);
      this.color.visible(this::isEnable);
      this.opacity.visible(this::isEnable);
      this.rounded.visible(this::isEnable);
      this.animations.visible(this::isEnable);
      this.strip.visible(this::isEnable);
      this.shadow.visible(this::isEnable);
      this.addSettings(this.color, this.opacity, this.rounded, this.animations, this.strip, this.shadow);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.firstSeen.clear();
   }

   public boolean renderCustom(
      class_310 client,
      List<class_7590> visibleMessages,
      int scrolledLines,
      boolean hasUnreadNewMessages,
      class_332 context,
      int currentTick,
      int mouseX,
      int mouseY,
      boolean focused
   ) {
      if (this.isEnable() && !this.renderFailed) {
         try {
            class_338 hud = client.field_1705.method_1743();
            if (client.field_1690.method_42539().method_41753() != class_1659.field_7536 && !visibleMessages.isEmpty()) {
               int visibleLineCount = hud.method_1813();
               float scale = (float)hud.method_1814();
               int chatWidth = class_3532.method_15386(hud.method_1811() / scale);
               int scaledHeight = context.method_51443();
               context.method_51448().method_22903();
               context.method_51448().method_22905(scale, scale, 1.0F);
               context.method_51448().method_46416(4.0F, 0.0F, 0.0F);
               int bottom = class_3532.method_15375((scaledHeight - 40) / scale);
               double textOpacity = (Double)client.field_1690.method_42542().method_41753() * 0.9 + 0.1;
               double bgOpacity = 0.35 + 0.65 * this.opacity.get();
               double lineSpacing = (Double)client.field_1690.method_42546().method_41753();
               int lineHeight = (int)(9.0 * (lineSpacing + 1.0));
               int textYOffset = (int)Math.round(-8.0 * (lineSpacing + 1.0) + 4.0 * lineSpacing);
               long now = System.currentTimeMillis();
               int accent = this.resolveAccentColor();
               int drawnLines = 0;

               for (int r = 0; r + scrolledLines < visibleMessages.size() && r < visibleLineCount; r++) {
                  int index = r + scrolledLines;
                  class_7590 visible = visibleMessages.get(index);
                  if (visible != null) {
                     int ageTicks = currentTick - visible.comp_895();
                     if (ageTicks < 200 || focused) {
                        double fade = focused ? 1.0 : getVanillaFade(ageTicks);
                        int textAlpha = (int)(255.0 * fade * textOpacity);
                        int bgAlpha = (int)(255.0 * fade * bgOpacity);
                        drawnLines++;
                        if (textAlpha > 3) {
                           int y = bottom - r * lineHeight;
                           int textY = y + textYOffset;
                           long seen = this.firstSeen.computeIfAbsent(visible, k -> now);
                           float appear = 1.0F;
                           float dx = 0.0F;
                           if (this.animations.isState()) {
                              float p = Math.min(1.0F, (float)(now - seen) / 260.0F);
                              appear = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
                              dx = (1.0F - appear) * 8.0F;
                           }

                           if (this.rounded.isState()) {
                              if (bgAlpha > 4) {
                                 RenderUtils.drawRoundedRect(
                                    context.method_51448(),
                                    -3.5F,
                                    y - lineHeight + 0.5F,
                                    chatWidth + 7.0F,
                                    lineHeight - 1.0F,
                                    3.0F,
                                    ColorUtils.rgba(0, 0, 0, bgAlpha)
                                 );
                              }
                           } else {
                              context.method_25294(-4, y - lineHeight, chatWidth + 8, y, bgAlpha << 24);
                           }

                           if (this.strip.isState()) {
                              long sinceNew = now - seen;
                              if (sinceNew < 1000L) {
                                 float stripFade = Math.min(1.0F, (float)(1000L - sinceNew) / 400.0F);
                                 int stripAlpha = (int)(255.0F * stripFade * fade);
                                 RenderUtils.drawRoundedRect(
                                    context.method_51448(),
                                    -3.5F,
                                    y - lineHeight + 0.5F,
                                    1.5F,
                                    lineHeight - 1.0F,
                                    0.75F,
                                    ColorUtils.rgba(ColorUtils.r(accent), ColorUtils.g(accent), ColorUtils.b(accent), stripAlpha)
                                 );
                              }
                           }

                           context.method_51448().method_22903();
                           context.method_51448().method_46416(dx, 0.0F, 50.0F);
                           context.method_51430(client.field_1772, visible.comp_896(), 0, textY, class_9848.method_61330(textAlpha, -1), this.shadow.isState());
                           context.method_51448().method_22909();
                        }
                     }
                  }
               }

               long unprocessed = client.method_44714().method_44944();
               if (unprocessed > 0L) {
                  int queueAlpha = (int)(128.0 * textOpacity);
                  int queueBg = (int)(255.0 * bgOpacity);
                  context.method_51448().method_22903();
                  context.method_51448().method_46416(0.0F, bottom, 0.0F);
                  context.method_25294(-2, 0, chatWidth + 4, 9, queueBg << 24);
                  context.method_51448().method_46416(0.0F, 0.0F, 50.0F);
                  context.method_51439(
                     client.field_1772,
                     class_2561.method_43469("chat.queue", new Object[]{unprocessed}),
                     0,
                     1,
                     16777215 + (queueAlpha << 24),
                     this.shadow.isState()
                  );
                  context.method_51448().method_22909();
               }

               if (focused) {
                  int totalHeight = visibleMessages.size() * lineHeight;
                  int shownHeight = drawnLines * lineHeight;
                  if (totalHeight != shownHeight && totalHeight > 0) {
                     int scrollOffset = scrolledLines * shownHeight / visibleMessages.size() - bottom;
                     int barHeight = shownHeight * shownHeight / totalHeight;
                     int barAlpha = scrollOffset > 0 ? 170 : 96;
                     int barColor = hasUnreadNewMessages ? 13382451 : 3355562;
                     int barX = chatWidth + 4;
                     context.method_51737(barX, -scrollOffset, barX + 2, -scrollOffset - barHeight, 100, barColor + (barAlpha << 24));
                     context.method_51737(barX + 2, -scrollOffset, barX + 1, -scrollOffset - barHeight, 100, 13421772 + (barAlpha << 24));
                  }
               }

               context.method_51448().method_22909();
               return true;
            } else {
               return true;
            }
         } catch (Throwable t) {
            this.renderFailed = true;
            System.err.println("[CustomChat] render failed once, vanilla fallback for this session: " + t);
            return false;
         }
      } else {
         return false;
      }
   }

   private static double getVanillaFade(int ageTicks) {
      double d = ageTicks / 200.0;
      d = 1.0 - d;
      d *= 10.0;
      d = class_3532.method_15350(d, 0.0, 1.0);
      return d * d;
   }

   private int resolveAccentColor() {
      String mode = this.color.getCurrent();
      if ("Theme".equals(mode)) {
         return ColorUtils.getThemeColor();
      }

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
