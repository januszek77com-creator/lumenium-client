package polar.ru.mixin;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_5251;
import net.minecraft.class_9011;
import net.minecraft.class_9022;
import net.minecraft.class_9025;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import polar.ru.api.QClient;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.SidebarEntry;
import polar.ru.client.modules.impl.hud.CustomHotbarModule;
import polar.ru.client.modules.impl.hud.CustomScoreBoard;
import polar.ru.client.modules.impl.misc.NameProtect;
import polar.ru.client.modules.impl.render.SmoothSwapping;

@Mixin(class_329.class)
public class InGameGuiMixin implements QClient {
   private boolean polar$smoothHotbarPushed;
   private static final int DOMAIN_COLOR = 15557921;
   private long polar$sbFingerprint = Long.MIN_VALUE;
   private long polar$sbCachedAtMs = 0L;
   private List<SidebarEntry> polar$sbCachedLines = null;
   private class_2561 polar$sbCachedTitle = null;
   private int polar$sbCachedTitleWidth = 0;
   private int polar$sbCachedMaxWidth = 0;
   @Shadow
   @Final
   private class_310 field_2035;
   @Shadow
   @Final
   private static class_2960 field_45311;

   @Inject(method = "method_1753", at = @At("HEAD"))
   private void render(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      if (EventInvoker.hasListeners(EventRender.Default.class)) {
         new EventRender.Default(context, tickCounter.method_60637(true)).call();
      }
   }

   @Shadow
   private class_1657 method_1737() {
      return null;
   }

   private boolean polar$customHotbarActive() {
      try {
         return CustomHotbarModule.INSTANCE != null && CustomHotbarModule.INSTANCE.isEnable();
      } catch (Throwable var2) {
         return false;
      }
   }

   @Inject(method = "method_1759", at = @At("HEAD"), cancellable = true)
   private void polar$renderHotbarHead(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      if (this.polar$customHotbarActive()) {
         ci.cancel();
      } else {
         class_1657 player = this.method_1737();
         if (player != null) {
            SmoothSwapping.INSTANCE.beginHotbarFrame(context.method_51421(), context.method_51443(), player.method_31548());
         }
      }
   }

   @Inject(method = "method_1760", at = @At("HEAD"), cancellable = true)
   private void polar$suppressVanillaStatusBars(class_332 context, CallbackInfo ci) {
      if (this.polar$customHotbarActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1754", at = @At("HEAD"), cancellable = true)
   private void polar$suppressVanillaExperienceBar(class_332 context, int x, CallbackInfo ci) {
      if (this.polar$customHotbarActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_56136", at = @At("HEAD"), cancellable = true)
   private void polar$suppressVanillaExperienceLevel(class_332 context, class_9779 tickCounter, CallbackInfo ci) {
      if (this.polar$customHotbarActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1762", at = @At("HEAD"))
   private void polar$renderHotbarItemHead(
      class_332 context, int x, int y, class_9779 tickCounter, class_1657 player, class_1799 stack, int seed, CallbackInfo ci
   ) {
      int slot = seed - 1;
      this.polar$smoothHotbarPushed = slot >= 0 && slot < 9 && SmoothSwapping.INSTANCE.applyHotbarTransform(context.method_51448(), slot, stack, x, y);
   }

   @Inject(method = "method_1762", at = @At("RETURN"))
   private void polar$renderHotbarItemReturn(
      class_332 context, int x, int y, class_9779 tickCounter, class_1657 player, class_1799 stack, int seed, CallbackInfo ci
   ) {
      SmoothSwapping.INSTANCE.popTransform(context.method_51448(), this.polar$smoothHotbarPushed);
      this.polar$smoothHotbarPushed = false;
   }

   @Redirect(
      method = "method_1759",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_52706(Ljava/util/function/Function;Lnet/minecraft/class_2960;IIII)V", ordinal = 1)
   )
   private void polar$drawAnimatedHotbarSelection(
      class_332 context, Function<class_2960, class_1921> renderLayers, class_2960 texture, int x, int y, int width, int height
   ) {
      if (field_45311.equals(texture)) {
         x = SmoothSwapping.INSTANCE.getAnimatedSelectedSlotX(x);
      }

      context.method_52706(renderLayers, texture, x, y, width, height);
   }

   @Inject(method = "method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V", at = @At("HEAD"), cancellable = true)
   private void polar$renderPatchedScoreboard(class_332 drawContext, class_266 objective, CallbackInfo ci) {
      if (CustomScoreBoard.INSTANCE != null && CustomScoreBoard.INSTANCE.isEnable() && CustomScoreBoard.INSTANCE.renderCustom(drawContext, objective)) {
         ci.cancel();
      } else {
         if (this.polar$shouldPatchScoreboard()) {
            try {
               long nowMs = System.currentTimeMillis();
               long fp = this.polar$scoreboardFingerprint(objective);
               if (this.polar$sbCachedLines == null || fp != this.polar$sbFingerprint || nowMs - this.polar$sbCachedAtMs >= 1500L) {
                  class_269 scoreboard = objective.method_1117();
                  class_9022 numberFormat = objective.method_55380(class_9025.field_47567);
                  List<SidebarEntry> lines = scoreboard.method_1184(objective)
                     .stream()
                     .filter(entry -> !entry.method_55385())
                     .sorted(Comparator.comparing(class_9011::comp_2128).reversed().thenComparing(class_9011::comp_2127, String.CASE_INSENSITIVE_ORDER))
                     .limit(15L)
                     .map(entry -> {
                        try {
                           class_268 team = scoreboard.method_1164(entry.comp_2127());
                           class_2561 name = this.polar$patchText(class_268.method_1142(team, entry.method_55387()));
                           class_2561 score = entry.method_55386(numberFormat);
                           int scoreWidth = this.field_2035.field_1772.method_27525(score);
                           return new SidebarEntry(name, score, scoreWidth);
                        } catch (Exception var8x) {
                           class_2561 fallback = class_2561.method_43470("???");
                           return new SidebarEntry(fallback, fallback, 0);
                        }
                     })
                     .toList();

                  class_2561 title;
                  try {
                     title = this.polar$patchText(objective.method_1114());
                  } catch (Exception var22) {
                     title = class_2561.method_43470("???");
                  }

                  int titleWidth = this.field_2035.field_1772.method_27525(title);
                  int maxWidth = titleWidth;
                  int separatorWidth = this.field_2035.field_1772.method_1727(": ");

                  for (SidebarEntry line : lines) {
                     maxWidth = Math.max(
                        maxWidth, this.field_2035.field_1772.method_27525(line.name) + (line.scoreWidth > 0 ? separatorWidth + line.scoreWidth : 0)
                     );
                  }

                  this.polar$sbCachedLines = lines;
                  this.polar$sbCachedTitle = title;
                  this.polar$sbCachedTitleWidth = titleWidth;
                  this.polar$sbCachedMaxWidth = maxWidth;
                  this.polar$sbFingerprint = fp;
                  this.polar$sbCachedAtMs = nowMs;
               }

               List<SidebarEntry> cachedLines = this.polar$sbCachedLines;
               class_2561 title = this.polar$sbCachedTitle;
               int titleWidth = this.polar$sbCachedTitleWidth;
               int maxWidth = this.polar$sbCachedMaxWidth;
               int lineCount = cachedLines.size();
               int totalHeight = lineCount * 9;
               int bottom = drawContext.method_51443() / 2 + totalHeight / 3;
               int left = drawContext.method_51421() - maxWidth - 3;
               int right = drawContext.method_51421() - 1;
               int bodyColor = this.field_2035.field_1690.method_19345(0.3F);
               int headerColor = this.field_2035.field_1690.method_19345(0.4F);
               int top = bottom - lineCount * 9;
               drawContext.method_25294(left - 2, top - 10, right, top - 1, headerColor);
               drawContext.method_25294(left - 2, top - 1, right, bottom, bodyColor);
               drawContext.method_51439(this.field_2035.field_1772, title, left + maxWidth / 2 - titleWidth / 2, top - 9, -1, false);

               for (int index = 0; index < lineCount; index++) {
                  SidebarEntry line = cachedLines.get(index);
                  int y = bottom - (lineCount - index) * 9;
                  drawContext.method_51439(this.field_2035.field_1772, line.name, left, y, -1, false);
                  drawContext.method_51439(this.field_2035.field_1772, line.score, right - line.scoreWidth, y, -1, false);
               }

               ci.cancel();
            } catch (Exception var23) {
               this.polar$sbCachedLines = null;
               this.polar$sbFingerprint = Long.MIN_VALUE;
            }
         }
      }
   }

   private long polar$scoreboardFingerprint(class_266 objective) {
      long fp = 17L;
      fp = fp * 31L + (this.polar$shouldPatchScoreboard() ? 1L : 0L);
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

   private boolean polar$shouldPatchScoreboard() {
      return ModuleClass.INSTANCE != null && ModuleClass.nameProtect != null && ModuleClass.nameProtect.isEnable();
   }

   private class_2561 polar$patchText(class_2561 text) {
      NameProtect nameProtect = ModuleClass.nameProtect;
      class_2561 patched = nameProtect.patchText(text);
      String patchedString = patched.getString();
      if (nameProtect.shouldHideGrief()) {
         if (patchedString.contains("Анархия-")) {
            patchedString = patchedString.replaceAll("Анархия-\\d+", "Lumenium");
         }

         if (patchedString.contains("ГРИФ #")) {
            patchedString = patchedString.replaceAll("ГРИФ #\\d+", "Lumenium");
         }
      }

      patchedString = this.polar$sanitizeForIdentifier(patchedString);
      return (class_2561)(patchedString.equals(patched.getString())
         ? patched
         : class_2561.method_43470(patchedString).method_10862(patched.method_10866().method_27703(class_5251.method_27717(15557921))));
   }

   private String polar$sanitizeForIdentifier(String input) {
      if (input == null) {
         return "";
      }

      StringBuilder sb = new StringBuilder(input.length());

      for (int i = 0; i < input.length(); i++) {
         char c = input.charAt(i);
         if (c >= ' ' && c != 127) {
            sb.append(c);
         }
      }

      return sb.toString();
   }
}
