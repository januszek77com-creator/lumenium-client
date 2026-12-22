package polar.ru.api.utils.features;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public class PriceParser {
   private static final Pattern NUM_PATTERN = Pattern.compile("(\\d{1,3}(?:[\\s,._]\\d{3})+|\\d+)");

   public int getPrice(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         class_9290 lore = (class_9290)stack.method_57824(class_9334.field_49632);
         if (lore == null) {
            return -1;
         }

         int count = Math.max(1, stack.method_7947());
         int best = -1;

         for (class_2561 line : lore.comp_2400()) {
            int price = this.findTotalPriceInText(this.stripFormatting(line.getString()), count);
            if (price >= 0 && (best < 0 || price < best)) {
               best = price;
            }
         }

         return best;
      } else {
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
}
