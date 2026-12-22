package polar.ru.client.modules.impl.misc;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_1707;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2653;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_465;
import net.minecraft.class_476;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.features.PriceParser;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.script.DelayScript;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class AhHelper extends Module {
   private static final long PULSE_MS = 900L;
   private static final float PULSE_MIN_ALPHA = 0.35F;
   private static final float PULSE_MAX_ALPHA = 1.0F;
   private static final long RECALC_MIN_MS = 90L;
   private static final long RECALC_IDLE_MS = 650L;
   private static final int IGNORE_CONTROL_ROW_Y = 104;
   private static final int COLOR_GREEN = -11796661;
   private static final int COLOR_RED = -46261;
   private static final Pattern NUM_PATTERN = Pattern.compile("(\\d{1,3}(?:[\\s,._]\\d{3})+|\\d+)");
   private static boolean tooltipInit;
   private static Method mGetTooltip;
   private static AhHelper.TooltipArg[] tooltipArgs;
   private static Field guiLeftField;
   private static Field guiTopField;
   private static boolean screenFieldsInit;
   public static AhHelper INSTANCE = new AhHelper();
   private final PriceParser priceParser = new PriceParser();
   private final DelayScript script = new DelayScript();
   private class_1735 cheapestSlot;
   private class_1735 costEffectiveSlot;
   private int lastSyncId = -1;
   private long lastRecalcMs;
   private boolean dirty;
   private boolean recalcQueued;
   private final ModeSetting cheapestItemColorSetting = new ModeSetting("Cheapest Item", "Green", "Green", "Red");
   private final ModeSetting costEffectiveItemColorSetting = new ModeSetting("Economical Item", "Red", "Green", "Red");

   public AhHelper() {
      super("AhHelper", "Highlights the best auction deals", Module.ModuleCategory.RENDER);
      this.addSettings(this.cheapestItemColorSetting, this.costEffectiveItemColorSetting);
      this.initScreenReflection();
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (event.getType() == EventPacket.Type.RECEIVE && event.getPacket() instanceof class_2653) {
         if (!(mc.field_1755 instanceof class_476 screen)) {
            return;
         }

         if (!this.isAuctionScreen(screen)) {
            return;
         }

         this.dirty = true;
         if (!this.recalcQueued) {
            this.recalcQueued = true;
            this.script.cleanup().addTickStep(0, () -> {
               this.recalcQueued = false;
               if (mc.field_1755 instanceof class_476 s && this.isAuctionScreen(s)) {
                  this.recalc(s);
               }
            });
         }
      }
   }

   @EventLink
   public void onTick(EventUpdate event) {
      this.script.update(event);
      if (mc.field_1755 instanceof class_476 screen) {
         if (!this.isAuctionScreen(screen)) {
            this.resetCalcState();
         } else {
            long now = System.currentTimeMillis();
            if (!this.dirty && now - this.lastRecalcMs >= 650L) {
               this.recalc(screen);
            }
         }
      } else {
         this.resetCalcState();
      }
   }

   public void renderFromMixin(class_332 context, int mouseX, int mouseY) {
      if (this.isEnable()) {
         if (mc.field_1755 instanceof class_476 screen && this.isAuctionScreen(screen)) {
            long now = System.currentTimeMillis();
            this.ensureCalculated(screen, now);
            int guiLeft = this.getGuiLeft(screen);
            int guiTop = this.getGuiTop(screen);
            int cheapColor = this.pulsing(this.colorOf(this.cheapestItemColorSetting));
            int effColor = this.pulsing(this.colorOf(this.costEffectiveItemColorSetting));
            if (this.cheapestSlot != null) {
               this.highlightSlot(context, guiLeft, guiTop, this.cheapestSlot, cheapColor);
            }

            if (this.costEffectiveSlot != null) {
               this.highlightSlot(context, guiLeft, guiTop, this.costEffectiveSlot, effColor);
            }
         } else {
            this.resetCalcState();
         }
      }
   }

   private void ensureCalculated(class_476 screen, long now) {
      int syncId = ((class_1707)screen.method_17577()).field_7763;
      if (syncId != this.lastSyncId) {
         this.lastSyncId = syncId;
         this.dirty = true;
         this.recalcQueued = false;
         this.cheapestSlot = null;
         this.costEffectiveSlot = null;
      }

      if (this.dirty && now - this.lastRecalcMs >= 90L) {
         this.recalc(screen);
      }
   }

   private void recalc(class_476 screen) {
      if (mc.field_1724 == null) {
         this.resetCalcState();
      } else {
         long now = System.currentTimeMillis();
         List<class_1735> slots = ((class_1707)screen.method_17577()).field_7761;
         int n = slots.size();
         int[] prices = new int[n];
         int[] counts = new int[n];
         class_1735 bestCheap = null;
         int bestCheapPrice = Integer.MAX_VALUE;

         for (int i = 0; i < n; i++) {
            class_1735 slot = slots.get(i);
            class_1799 stack = slot.method_7677();
            if (stack.method_7960()) {
               prices[i] = -1;
               counts[i] = 0;
            } else if (slot.field_7871 == mc.field_1724.method_31548()) {
               prices[i] = -1;
               counts[i] = 0;
            } else if (slot.field_7872 >= 104) {
               prices[i] = -1;
               counts[i] = 0;
            } else {
               int price = this.getTotalPrice(stack);
               prices[i] = price;
               counts[i] = Math.max(1, stack.method_7947());
               if (price >= 0 && price < bestCheapPrice) {
                  bestCheapPrice = price;
                  bestCheap = slot;
               }
            }
         }

         class_1735 bestEff = null;
         double bestEffPpi = Double.POSITIVE_INFINITY;
         int bestEffTotal = Integer.MAX_VALUE;

         for (int ix = 0; ix < n; ix++) {
            int price = prices[ix];
            if (price >= 0) {
               class_1735 slot = slots.get(ix);
               if (slot != bestCheap) {
                  int count = Math.max(1, counts[ix]);
                  double ppi = (double)price / count;
                  boolean better = ppi < bestEffPpi - 1.0E-9;
                  boolean equal = Math.abs(ppi - bestEffPpi) <= 1.0E-9;
                  if (better || equal && price < bestEffTotal) {
                     bestEffPpi = ppi;
                     bestEffTotal = price;
                     bestEff = slot;
                  }
               }
            }
         }

         this.cheapestSlot = bestCheap;
         this.costEffectiveSlot = bestEff;
         this.dirty = false;
         this.lastRecalcMs = now;
      }
   }

   private int getTotalPrice(class_1799 stack) {
      int price = -1;

      try {
         price = this.priceParser.getPrice(stack);
      } catch (Throwable var4) {
      }

      return price >= 0 ? price : this.extractTotalPriceFallback(stack);
   }

   private int extractTotalPriceFallback(class_1799 stack) {
      try {
         int count = Math.max(1, stack.method_7947());
         List lines = this.collectTooltipLines(stack);
         String blob = String.join(" ", lines);
         return this.findTotalPriceInText(blob, count);
      } catch (Throwable var5) {
         return -1;
      }
   }

   private int findTotalPriceInText(String s, int count) {
      if (s != null && !s.isEmpty()) {
         String lower = s.toLowerCase();
         Matcher m = NUM_PATTERN.matcher(s);
         int bestScore = -1;
         long best = -1L;

         while (m.find()) {
            int start = m.start(1);
            int end = m.end(1);
            long val = this.parseDigitsToLong(m.group(1));
            if (val > 0L) {
               long mul = this.readSuffixMultiplier(lower, end);
               if (mul != 1L) {
                  val *= mul;
               }

               int cs = Math.max(0, start - 52);
               int ce = Math.min(lower.length(), end + 52);
               String ctx = lower.substring(cs, ce);
               if (this.hasPriceKeyword(ctx)) {
                  boolean per = ctx.contains("за шт")
                     || ctx.contains("/ea")
                     || ctx.contains("шт.")
                     || ctx.contains(" per ")
                     || ctx.contains(" each ")
                     || ctx.contains("за 1")
                     || ctx.contains("за шту");
                  boolean total = ctx.contains("всего") || ctx.contains("итого") || ctx.contains("total") || ctx.contains("сумм") || ctx.contains("общ");
                  int score = 3;
                  if (total) {
                     score += 3;
                  }

                  if (per) {
                     score++;
                  }

                  long totalVal = per ? val * count : val;
                  if (totalVal > 0L && (score > bestScore || score == bestScore && totalVal > best)) {
                     bestScore = score;
                     best = totalVal;
                  }
               }
            }
         }

         if (best <= 0L) {
            return -1;
         } else {
            return best > 2147483647L ? Integer.MAX_VALUE : (int)best;
         }
      } else {
         return -1;
      }
   }

   private boolean hasPriceKeyword(String ctx) {
      return ctx.contains("цена")
         || ctx.contains("price")
         || ctx.contains("стоим")
         || ctx.contains("руб")
         || ctx.contains("монет")
         || ctx.contains("coins")
         || ctx.contains("коин")
         || ctx.contains("buy")
         || ctx.contains("куп")
         || ctx.contains("$")
         || ctx.contains("₽");
   }

   private long readSuffixMultiplier(String lower, int end) {
      if (end >= lower.length()) {
         return 1L;
      } else {
         char c0 = lower.charAt(end);
         char c1 = end + 1 < lower.length() ? lower.charAt(end + 1) : '\u0000';
         if (c0 != 'k' && c0 != 1082) {
            return c0 != 'm' && c0 != 1084 ? 1L : 1000000L;
         } else {
            return c1 != 'k' && c1 != 1082 ? 1000L : 1000000L;
         }
      }
   }

   private long parseDigitsToLong(String raw) {
      long v = 0L;

      for (int i = 0; i < raw.length(); i++) {
         char c = raw.charAt(i);
         if (c >= '0' && c <= '9') {
            v = v * 10L + (c - '0');
         }
      }

      return v;
   }

   private List<String> collectTooltipLines(class_1799 stack) {
      ArrayList<String> api = this.tryCollectTooltipApi(stack);
      if (api != null && !api.isEmpty()) {
         for (int i = 0; i < api.size(); i++) {
            api.set(i, this.stripFormatting(api.get(i)));
         }

         return api;
      } else {
         ArrayList<String> out = new ArrayList<>(8);
         out.add(this.safeName(stack));

         for (int i = 0; i < out.size(); i++) {
            out.set(i, this.stripFormatting(out.get(i)));
         }

         return out;
      }
   }

   private ArrayList<String> tryCollectTooltipApi(class_1799 stack) {
      try {
         if (!tooltipInit) {
            this.initTooltipApi(stack);
         }

         if (mGetTooltip != null && tooltipArgs != null) {
            Object[] args = new Object[tooltipArgs.length];

            for (int i = 0; i < tooltipArgs.length; i++) {
               args[i] = tooltipArgs[i].value(mc.field_1724);
            }

            if (mGetTooltip.invoke(stack, args) instanceof List list) {
               ArrayList out = new ArrayList(list.size());

               for (Object o : list) {
                  if (o instanceof class_2561 t) {
                     out.add(t.getString());
                  } else if (o != null) {
                     out.add(String.valueOf(o));
                  }
               }

               return out;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Throwable var8) {
         return null;
      }
   }

   private void initTooltipApi(class_1799 stack) {
      tooltipInit = true;
      if (stack != null) {
         for (Method m : stack.getClass().getMethods()) {
            if ("getTooltip".equals(m.getName()) && List.class.isAssignableFrom(m.getReturnType())) {
               Class[] pts = m.getParameterTypes();
               AhHelper.TooltipArg[] plan = this.buildTooltipPlan(pts);
               if (plan != null) {
                  try {
                     Object[] args = new Object[plan.length];

                     for (int i = 0; i < plan.length; i++) {
                        args[i] = plan[i].value(mc.field_1724);
                     }

                     Object res = m.invoke(stack, args);
                     if (res instanceof List) {
                        mGetTooltip = m;
                        tooltipArgs = plan;
                        return;
                     }
                  } catch (Throwable var10) {
                  }
               }
            }
         }

         mGetTooltip = null;
         tooltipArgs = null;
      }
   }

   private AhHelper.TooltipArg[] buildTooltipPlan(Class<?>[] pts) {
      if (pts == null) {
         return null;
      }

      AhHelper.TooltipArg[] out = new AhHelper.TooltipArg[pts.length];

      for (int i = 0; i < pts.length; i++) {
         Class pt = pts[i];
         if (pt == null) {
            return null;
         }

         if (mc.field_1724 != null && pt.isAssignableFrom(mc.field_1724.getClass())) {
            out[i] = AhHelper.TooltipArg.player();
         } else if (pt == boolean.class || pt == Boolean.class) {
            out[i] = AhHelper.TooltipArg.boolFalse();
         } else if (pt == int.class || pt == Integer.class) {
            out[i] = AhHelper.TooltipArg.intZero();
         } else if (pt.isEnum()) {
            Object pick = this.pickEnum(pt, "NORMAL", "DEFAULT", "BASIC", "REGULAR");
            out[i] = AhHelper.TooltipArg.fixed(pick);
         } else {
            Object st = this.pickStatic(pt, "DEFAULT", "NORMAL", "BASIC", "REGULAR", "STANDARD");
            if (st != null) {
               out[i] = AhHelper.TooltipArg.fixed(st);
            } else if (pt.isInterface()) {
               out[i] = AhHelper.TooltipArg.proxy(pt);
            } else {
               out[i] = AhHelper.TooltipArg.fixed(null);
            }
         }
      }

      return out;
   }

   private Object pickStatic(Class<?> type, String... names) {
      try {
         for (String n : names) {
            try {
               Field f = type.getField(n);
               if (type.isAssignableFrom(f.getType())) {
                  return f.get(null);
               }
            } catch (Throwable var8) {
            }
         }
      } catch (Throwable var9) {
      }

      return null;
   }

   private Object pickEnum(Class<?> enumType, String... prefer) {
      try {
         Object[] cs = enumType.getEnumConstants();
         if (cs != null && cs.length != 0) {
            for (String p : prefer) {
               if (p != null) {
                  for (Object c : cs) {
                     if (c != null && p.equalsIgnoreCase(String.valueOf(c))) {
                        return c;
                     }
                  }
               }
            }

            return cs[0];
         } else {
            return null;
         }
      } catch (Throwable var12) {
         return null;
      }
   }

   private String safeName(class_1799 stack) {
      try {
         return stack.method_7964().getString();
      } catch (Throwable var3) {
         return "";
      }
   }

   private int pulsing(int color) {
      long now = System.currentTimeMillis();
      float t = (float)(now % 900L) / 900.0F;
      float wave = 0.5F - 0.5F * class_3532.method_15362(t * (float) (Math.PI * 2));
      float alpha = class_3532.method_15363(0.35F + 0.65F * wave, 0.0F, 1.0F);
      return ColorUtils.multAlpha(color, alpha);
   }

   private void highlightSlot(class_332 context, int guiLeft, int guiTop, class_1735 slot, int color) {
      int x = guiLeft + slot.field_7873;
      int y = guiTop + slot.field_7872;
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, 16.0F, 16.0F, 0.0F, color);
   }

   private int colorOf(ModeSetting setting) {
      return setting.is("Red") ? -46261 : -11796661;
   }

   private boolean isAuctionScreen(class_476 screen) {
      String title = screen.method_25440() == null ? "" : screen.method_25440().getString();
      return title.contains("Аукцион") || title.contains("Аукционы") || title.contains("Поиск");
   }

   private void resetCalcState() {
      this.cheapestSlot = null;
      this.costEffectiveSlot = null;
      this.lastSyncId = -1;
      this.lastRecalcMs = 0L;
      this.dirty = false;
      this.recalcQueued = false;
      this.script.cleanup();
   }

   private String stripFormatting(String s) {
      if (s != null && !s.isEmpty()) {
         StringBuilder out = new StringBuilder(s.length());

         for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 167) {
               i++;
            } else {
               out.append(c);
            }
         }

         return out.toString();
      } else {
         return "";
      }
   }

   private void initScreenReflection() {
      if (!screenFieldsInit) {
         screenFieldsInit = true;

         try {
            for (Field field : class_465.class.getDeclaredFields()) {
               field.setAccessible(true);
               String name = field.getName();
               if (field.getType() == int.class) {
                  if (guiLeftField != null || !name.equals("x") && !name.contains("Left") && !name.equals("x")) {
                     if (guiTopField == null && (name.equals("y") || name.contains("Top") || name.equals("y"))) {
                        guiTopField = field;
                     }
                  } else {
                     guiLeftField = field;
                  }
               }
            }
         } catch (Throwable var6) {
         }
      }
   }

   private int getGuiLeft(class_465<?> screen) {
      try {
         if (guiLeftField != null) {
            return guiLeftField.getInt(screen);
         }
      } catch (Throwable var3) {
      }

      return (mc.method_22683().method_4486() - 176) / 2;
   }

   private int getGuiTop(class_465<?> screen) {
      try {
         if (guiTopField != null) {
            return guiTopField.getInt(screen);
         }
      } catch (Throwable var3) {
      }

      return (mc.method_22683().method_4502() - 166) / 2;
   }

   private static class TooltipArg {
      private final int kind;
      private final Object fixed;
      private final Class<?> iface;

      private TooltipArg(int kind, Object fixed, Class<?> iface) {
         this.kind = kind;
         this.fixed = fixed;
         this.iface = iface;
      }

      static AhHelper.TooltipArg fixed(Object v) {
         return new AhHelper.TooltipArg(0, v, null);
      }

      static AhHelper.TooltipArg player() {
         return new AhHelper.TooltipArg(1, null, null);
      }

      static AhHelper.TooltipArg boolFalse() {
         return new AhHelper.TooltipArg(2, null, null);
      }

      static AhHelper.TooltipArg intZero() {
         return new AhHelper.TooltipArg(3, null, null);
      }

      static AhHelper.TooltipArg proxy(Class<?> iface) {
         return new AhHelper.TooltipArg(4, null, iface);
      }

      Object value(Object player) {
         return switch (this.kind) {
            case 1 -> player;
            case 2 -> false;
            case 3 -> 0;
            case 4 -> this.makeProxy(this.iface);
            default -> this.fixed;
         };
      }

      private Object makeProxy(Class<?> iface) {
         try {
            return Proxy.newProxyInstance(iface.getClassLoader(), new Class[]{iface}, (p, m, a) -> {
               Class rt = m.getReturnType();
               if (rt == boolean.class || rt == Boolean.class) {
                  return false;
               } else if (rt == int.class || rt == Integer.class) {
                  return 0;
               } else if (rt != float.class && rt != Float.class) {
                  return rt != double.class && rt != Double.class ? null : 0.0;
               } else {
                  return 0.0F;
               }
            });
         } catch (Throwable var3) {
            return null;
         }
      }
   }
}
