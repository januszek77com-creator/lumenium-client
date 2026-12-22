package polar.ru.client.modules.impl.render.base.implement;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10130;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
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
import polar.ru.client.modules.impl.misc.ServerHelper;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;
import polar.ru.mixin.ItemCooldownManagerAccessor;
import polar.ru.mixin.ItemCooldownManagerEntryAccessor;

public class Cooldowns extends InterfaceProcessing {
   private static final float BASE_MIN_WIDTH = 76.0F;
   private static final float EXTRA_WIDTH = 0.0F;
   private static final float ROW_RIGHT_MARGIN = 25.0F;
   private static final float ROW_HEIGHT = 10.9F;
   private static final float HEADER_HEIGHT = 16.0F;
   private static final float HEADER_GAP = 0.1F;
   private static final float CONTENT_PAD_TOP = 2.5F;
   private static final float CONTENT_PAD_BOTTOM = 0.8F;
   private static final long CHAT_HINT_TTL_MS = 120000L;
   private final Map<class_2960, AnimationUtils> animations = new HashMap<>();
   private final Map<class_2960, Cooldowns.CooldownSnapshot> snapshots = new HashMap<>();
   private final LinkedHashMap<class_2960, Cooldowns.CooldownSnapshot> resultScratch = new LinkedHashMap<>();
   private final AnimationUtils widthAnimation = new AnimationUtils(70.0F, 10.5F, Easings.QUAD_OUT);
   private final AnimationUtils heightAnimation = new AnimationUtils(16.0F, 10.5F, Easings.QUAD_OUT);
   private final Map<class_2960, Float> maxDurations = new HashMap<>();
   private static final Map<class_2960, Cooldowns.ChatHint> chatHints = new ConcurrentHashMap<>();

   public Cooldowns(Draggable draggable) {
      super(draggable);
   }

   private Font issue(int size) {
      return Fonts.getFont("suisse", size);
   }

   private Font icon(int size) {
      return Fonts.getFont("icon", size);
   }

   private MCFontRenderer divine_icons(int size) {
      return FontBridge.ttf("divine_icons.ttf", size);
   }

   private AnimationUtils getAnimation(class_2960 group) {
      return this.animations.computeIfAbsent(group, key -> new AnimationUtils(0.0F, 10.5F, Easings.QUAD_OUT));
   }

   public static void onGameMessage(String message) {
      if (message != null && !message.isBlank()) {
         String lower = message.toLowerCase(Locale.ROOT);
         long now = System.currentTimeMillis();
         putChatHint(lower, now, "использовал взрыв штучку", class_7923.field_41178.method_10221(class_1802.field_8814), "Explosion Gadget");
         putChatHint(lower, now, "использовал гул", class_7923.field_41178.method_10221(class_1802.field_8450), "Ghoul");
         putChatHint(lower, now, "использовал анти полет", class_7923.field_41178.method_10221(class_1802.field_8450), "Anti Fly");
         putChatHint(lower, now, "использовал стан", class_7923.field_41178.method_10221(class_1802.field_8137), "Stun");
         putChatHint(lower, now, "использовал взрыв трап", class_7923.field_41178.method_10221(class_1802.field_8662), "Explosion Trap");
         putChatHint(lower, now, "использовал снег заморозки", class_7923.field_41178.method_10221(class_1802.field_8543), "Freeze Snow");
         putChatHint(lower, now, "использовал снег", class_7923.field_41178.method_10221(class_1802.field_8543), "Snow");
         putChatHint(lower, now, "использовал трапку", class_7923.field_41178.method_10221(class_1802.field_8882), "Trap");
         putChatHint(lower, now, "использовал ловушку", class_7923.field_41178.method_10221(class_1802.field_8207), "Trap");
         putChatHint(lower, now, "использовал уник. трапка", class_7923.field_41178.method_10221(class_1802.field_22421), "Unique Trap");
         putChatHint(lower, now, "использовал деф лива", class_7923.field_41178.method_10221(class_1802.field_8135), "Default Quit");
         putChatHint(lower, now, "использовал лива с платформой", class_7923.field_41178.method_10221(class_1802.field_8696), "Platform Quit");
         putChatHint(lower, now, "использовал дезориентацию", class_7923.field_41178.method_10221(class_1802.field_8449), "Disorientation");
         putChatHint(lower, now, "использовал пласт", class_7923.field_41178.method_10221(class_1802.field_8551), "Layer");
         putChatHint(lower, now, "использовал явную пыль", class_7923.field_41178.method_10221(class_1802.field_8479), "Clear Dust");
         putChatHint(lower, now, "использовал божью ауру", class_7923.field_41178.method_10221(class_1802.field_8614), "God Aura");
      }
   }

   private static void putChatHint(String lowerMessage, long now, String needle, class_2960 group, String displayName) {
      if (lowerMessage.contains(needle)) {
         chatHints.put(group, new Cooldowns.ChatHint(displayName, now));
      }
   }

   private LinkedHashMap<class_2960, Cooldowns.CooldownSnapshot> collectCooldowns() {
      LinkedHashMap<class_2960, Cooldowns.CooldownSnapshot> result = this.resultScratch;
      result.clear();
      if (mc != null && mc.field_1724 != null) {
         if (!(mc.field_1724.method_7357() instanceof ItemCooldownManagerAccessor accessor)) {
            return result;
         } else {
            Map<class_2960, Object> entries = accessor.polar$getEntries();
            if (entries != null && !entries.isEmpty()) {
               for (Entry<class_2960, Object> cooldownEntry : entries.entrySet()) {
                  class_2960 group = cooldownEntry.getKey();
                  if (cooldownEntry.getValue() instanceof ItemCooldownManagerEntryAccessor entryAccessor) {
                     float remainingSeconds = this.getRemainingSeconds(accessor, entryAccessor);
                     if (!(remainingSeconds <= 0.01F)) {
                        class_1799 stack = this.findStackForGroup(group);
                        Cooldowns.CooldownSnapshot snapshot = this.snapshots.get(group);
                        if (stack != null) {
                           if (snapshot == null || !class_1799.method_7973(snapshot.stack, stack)) {
                              snapshot = new Cooldowns.CooldownSnapshot(stack.method_7972(), this.resolveDisplayName(stack.method_7909(), stack));
                           }
                        } else if (snapshot == null) {
                           snapshot = this.createSnapshotForGroup(group);
                           if (snapshot == null) {
                              continue;
                           }
                        }

                        this.snapshots.put(group, snapshot);
                        result.put(group, snapshot);
                     }
                  }
               }

               return result;
            } else {
               return result;
            }
         }
      } else {
         return result;
      }
   }

   private class_1799 findStackForGroup(class_2960 group) {
      if (mc != null && mc.field_1724 != null) {
         for (class_1799 stack : mc.field_1724.method_31548().field_7547) {
            if (stack != null && !stack.method_7960() && group.equals(this.getCooldownGroup(stack))) {
               return stack;
            }
         }

         for (class_1799 stack : mc.field_1724.method_31548().field_7548) {
            if (stack != null && !stack.method_7960() && group.equals(this.getCooldownGroup(stack))) {
               return stack;
            }
         }

         for (class_1799 stack : mc.field_1724.method_31548().field_7544) {
            if (stack != null && !stack.method_7960() && group.equals(this.getCooldownGroup(stack))) {
               return stack;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private Cooldowns.CooldownSnapshot createSnapshotForGroup(class_2960 group) {
      class_1792 item = (class_1792)class_7923.field_41178.method_63535(group);
      if (item == null) {
         return null;
      }

      class_1799 stack = item.method_7854();
      return stack.method_7960() ? null : new Cooldowns.CooldownSnapshot(stack, this.resolveDisplayName(item, stack));
   }

   private String resolveDisplayName(class_1792 item, class_1799 stack) {
      String serverHelperName = this.resolveServerHelperName(item);
      if (serverHelperName != null) {
         return serverHelperName;
      }

      String chatHint = this.resolveChatHint(item);
      return chatHint != null ? chatHint : stack.method_7964().getString();
   }

   private String resolveServerHelperName(class_1792 item) {
      return ServerHelper.INSTANCE == null ? null : ServerHelper.INSTANCE.resolveHelperBindName(item);
   }

   private String resolveChatHint(class_1792 item) {
      class_2960 group = class_7923.field_41178.method_10221(item);
      Cooldowns.ChatHint hint = chatHints.get(group);
      if (hint == null) {
         return null;
      } else if (System.currentTimeMillis() - hint.timestamp > 120000L) {
         chatHints.remove(group);
         return null;
      } else {
         return hint.displayName;
      }
   }

   private class_2960 getCooldownGroup(class_1799 stack) {
      class_10130 useCooldown = (class_10130)stack.method_57824(class_9334.field_53966);
      return useCooldown != null
         ? useCooldown.comp_3092().orElse(class_7923.field_41178.method_10221(stack.method_7909()))
         : class_7923.field_41178.method_10221(stack.method_7909());
   }

   private float getRemainingSeconds(ItemCooldownManagerAccessor accessor, ItemCooldownManagerEntryAccessor entryAccessor) {
      int currentTick = accessor.polar$getTick();
      int remainingTicks = entryAccessor.polar$getEndTick() - currentTick;
      return Math.max(0.0F, remainingTicks / 20.0F);
   }

   private float getRemainingSeconds(class_2960 group) {
      if (mc != null && mc.field_1724 != null) {
         if (mc.field_1724.method_7357() instanceof ItemCooldownManagerAccessor accessor) {
            Map<class_2960, Object> entries = accessor.polar$getEntries();
            if (entries == null) {
               return 0.0F;
            } else {
               return entries.get(group) instanceof ItemCooldownManagerEntryAccessor entryAccessor ? this.getRemainingSeconds(accessor, entryAccessor) : 0.0F;
            }
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private void drawItemIcon(class_332 context, class_1799 stack, float x, float y, float scale) {
      class_4587 matrices = context.method_51448();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      matrices.method_22903();
      matrices.method_46416(x, y, 0.0F);
      matrices.method_22905(scale, scale, 1.0F);
      context.method_51427(stack, 0, 0);
      matrices.method_22909();
      RenderSystem.depthMask(true);
      RenderSystem.disableDepthTest();
   }

   @Override
   public void onRender(EventRender.Default eventRender) {
      this.DefaultStyle(eventRender);
      super.onRender(eventRender);
   }

   public void DefaultStyle(EventRender.Default eventRender) {
      float x = this.draggable.getX();
      float y = this.draggable.getY();
      int colorTheme;
      if (!polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")) {
         colorTheme = polar.INSTANCE.themeStorage.getThemes().getTheme().color[0];
      } else {
         colorTheme = ColorUtils.getThemeColor();
      }

      LinkedHashMap<class_2960, Cooldowns.CooldownSnapshot> activeCooldowns = this.collectCooldowns();

      for (class_2960 group : activeCooldowns.keySet()) {
         this.getAnimation(group).update(1.0F);
      }

      for (Entry<class_2960, AnimationUtils> entry : this.animations.entrySet()) {
         if (!activeCooldowns.containsKey(entry.getKey())) {
            entry.getValue().update(0.0F);
         }
      }

      List<class_2960> renderOrder = new ArrayList<>(activeCooldowns.keySet());

      for (class_2960 group : this.animations.keySet()) {
         if (!activeCooldowns.containsKey(group)) {
            renderOrder.add(group);
         }
      }

      boolean hasVisibleCooldowns = false;

      for (class_2960 groupx : renderOrder) {
         Cooldowns.CooldownSnapshot snapshot = this.snapshots.get(groupx);
         if (snapshot != null) {
            float animValue = this.getAnimation(groupx).getValue();
            if (animValue > 0.01F) {
               hasVisibleCooldowns = true;
               break;
            }
         }
      }

      if (!hasVisibleCooldowns) {
         this.draggable.setWidth(0.0F);
         this.draggable.setHeight(0.0F);
      } else {
         int visibleCount = 0;
         float targetWidth = 76.0F;
         float targetHeight = 19.4F;

         for (class_2960 groupxx : renderOrder) {
            Cooldowns.CooldownSnapshot snapshot = this.snapshots.get(groupxx);
            if (snapshot != null) {
               float animValue = this.getAnimation(groupxx).getValue();
               if (!(animValue <= 0.01F)) {
                  float remainingSeconds = this.getRemainingSeconds(groupxx);
                  String timeText = snapshot.getTimeText(remainingSeconds);
                  float iconSize = 8.0F;
                  float nameWidth = iconSize + 3.0F + this.issue(12).getWidth(snapshot.displayName);
                  float ringSize = 6.0F;
                  float ringGap = 3.0F;
                  float timeBoxWidth = Math.max(this.issue(10).getStringWidth(timeText) + 4.0F, 9.0F);
                  float rowWidth = nameWidth + ringSize + ringGap + timeBoxWidth + 25.0F + 5.0F;
                  if (rowWidth > targetWidth) {
                     targetWidth = rowWidth;
                  }

                  targetHeight += 10.9F * animValue;
                  visibleCount++;
               }
            }
         }

         this.widthAnimation.update(targetWidth);
         this.heightAnimation.update(targetHeight);
         float width = this.widthAnimation.getValue() + 0.0F;
         float height = this.heightAnimation.getValue();
         float rightEdge = x + width;
         RenderUtils.drawDefaultHudElementRects(eventRender.getContext().method_51448(), x, y, width, height, colorTheme, this.isUnusualRectType());
         this.issue(14).draw(eventRender.getContext().method_51448(), "Cooldowns", x + 5.2F, y + 6.0F, -1);
         this.divine_icons(15).drawString("e", rightEdge - 12.0F, y + 7.0F, colorTheme);
         float offsetY = 18.6F;

         for (class_2960 groupxxx : renderOrder) {
            Cooldowns.CooldownSnapshot snapshot = this.snapshots.get(groupxxx);
            if (snapshot != null) {
               AnimationUtils animation = this.getAnimation(groupxxx);
               float animValue = animation.getValue();
               if (!(animValue <= 0.01F)) {
                  ScissorUtils.push();
                  ScissorUtils.setFromComponentCoordinates(x, y, width, height);
                  int alpha = (int)(255.0F * animValue);
                  float iconSize = 8.0F;
                  float iconX = x + 5.0F;
                  float iconY = y + offsetY - 2.0F;
                  this.drawItemIcon(eventRender.getContext(), snapshot.stack, iconX, iconY, 0.5F);
                  String displayName = snapshot.displayName;
                  float textX = iconX + iconSize + 3.0F;
                  float textY = y + 1.0F + offsetY;
                  this.issue(12).draw(eventRender.getContext().method_51448(), displayName, textX, textY, ColorUtils.rgba(255, 255, 255, alpha));
                  float remainingSeconds = this.getRemainingSeconds(groupxxx);
                  String timeText = snapshot.getTimeText(remainingSeconds);
                  float timeBoxWidth = Math.max(this.issue(10).getStringWidth(timeText) + 4.0F, 9.0F);
                  float ringSize = 6.0F;
                  float ringGap = 3.0F;
                  float timeBoxX = rightEdge - timeBoxWidth - 2.0F;
                  float ringX = timeBoxX - ringGap - ringSize + 2.0F;
                  float boxY = y + offsetY - 2.0F;
                  RenderUtils.drawBlur(
                     eventRender.getContext().method_51448(),
                     ringX - 2.0F,
                     boxY,
                     timeBoxX + timeBoxWidth - (ringX - 2.0F),
                     9.0F,
                     1.5F,
                     5.0F,
                     ColorUtils.rgba(255, 255, 255, 255)
                  );
                  RenderUtils.drawBlur(
                     eventRender.getContext().method_51448(),
                     ringX - 2.0F,
                     boxY,
                     timeBoxX + timeBoxWidth - (ringX - 2.0F),
                     9.0F,
                     1.5F,
                     5.0F,
                     ColorUtils.rgba(0, 0, 0, 180)
                  );
                  this.issue(12)
                     .drawCenteredString(
                        eventRender.getContext().method_51448(),
                        timeText,
                        timeBoxX + timeBoxWidth / 2.0F,
                        y + offsetY + 1.3F,
                        ColorUtils.rgba(255, 255, 255, alpha)
                     );
                  float progress = 1.0F;
                  Float maxDuration = this.maxDurations.get(groupxxx);
                  if (maxDuration != null && maxDuration > 0.0F) {
                     progress = class_3532.method_15363(remainingSeconds / maxDuration, 0.0F, 1.0F);
                  }

                  if (maxDuration == null || remainingSeconds > maxDuration) {
                     this.maxDurations.put(groupxxx, remainingSeconds);
                  }

                  int grayColor = ColorUtils.rgba(55, 55, 55, alpha);
                  int ringColor = ColorUtils.setAlphaColor(colorTheme, alpha);
                  float thickness = 1.75F;
                  float ringY = y + offsetY - 0.7F;
                  RenderUtils.drawRingArc(eventRender.getContext().method_51448(), ringX, ringY, ringSize, thickness, -90.0F, 270.0F, grayColor);
                  if (progress > 0.0F) {
                     float endAngle = -90.0F + 360.0F * progress;
                     RenderUtils.drawRingArc(eventRender.getContext().method_51448(), ringX, ringY, ringSize, thickness, -90.0F, endAngle, ringColor);
                  }

                  offsetY += 10.9F * animValue;
                  ScissorUtils.pop();
                  ScissorUtils.unset();
               }
            }
         }

         this.animations.entrySet().removeIf(entryx -> !activeCooldowns.containsKey(entryx.getKey()) && entryx.getValue().getValue() <= 0.01F);
         this.snapshots.keySet().removeIf(groupxxxx -> !this.animations.containsKey(groupxxxx));
         this.draggable.setWidth(width);
         this.draggable.setHeight(height);
      }
   }

   private record ChatHint(String displayName, long timestamp) {
   }

   private static final class CooldownSnapshot {
      private final class_1799 stack;
      private final String displayName;

      private CooldownSnapshot(class_1799 stack, String displayName) {
         this.stack = stack;
         this.displayName = displayName;
      }

      private String getTimeText(float remainingSeconds) {
         float seconds = Math.max(0.0F, remainingSeconds);
         return seconds >= 10.0F ? String.format(Locale.ROOT, "%.0fs", seconds) : String.format(Locale.ROOT, "%.1fs", seconds);
      }
   }
}
