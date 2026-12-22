package polar.ru.client.ui;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.storages.implement.AccountStorage;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.mixin.IMinecraftClientAccessor;

/** Cover-flow account manager shown inside the main menu. */
final class AccountPage {
   static final float WIDTH = 400.0F;
   static final float HEIGHT = 190.0F;
   private static final float CARD_W = 90.0F;
   private static final float CARD_H = 120.0F;
   private static final float SPACING = 68.0F;
   private static final String[] NAME_PARTS = {
      "Void", "Nova", "Echo", "Frost", "Ember", "Lunar", "Cyber", "Neon", "Shadow", "Prism",
      "Riot", "Drift", "Pulse", "Zen", "Flux", "Onyx", "Vertex", "Quartz", "Raven", "Solar"
   };

   private record Box(float x, float y, float w, float h) {
      boolean has(double mx, double my) {
         return mx >= x && mx <= x + w && my >= y && my <= y + h;
      }
   }

   private record Hit(Box box, Runnable action) {
   }

   private final List<Hit> hits = new ArrayList<>();
   private final StringBuilder input = new StringBuilder();
   private boolean typing;
   private float scroll;
   private int target;
   private boolean initialized;
   private long confirmClearUntil;
   private String status = "";

   private static AccountStorage storage() {
      return polar.INSTANCE.accountStorage;
   }

   void show() {
      this.initialized = false;
      this.typing = false;
      this.status = "";
   }

   void render(class_332 context, float x, float y, int mouseX, int mouseY) {
      class_4587 matrices = context.method_51448();
      List<String> accounts = storage().getAccounts();
      this.hits.clear();
      if (!this.initialized) {
         this.initialized = true;
         for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).equalsIgnoreCase(storage().getSelected())) {
               this.target = i;
            }
         }

         this.scroll = this.target;
      }

      this.target = Math.max(0, Math.min(accounts.size() - 1, this.target));
      this.scroll += (this.target - this.scroll) * 0.18F;
      float centerX = x + WIDTH / 2.0F;

      if (accounts.isEmpty()) {
         glass(matrices, centerX - 100.0F, y + 25.0F, 200.0F, 70.0F);
         text(matrices, "semibold", 12, "No accounts yet", centerX, y + 45.0F, -1);
         text(matrices, "sf_regular", 9, "Type a nickname below and press Add", centerX, y + 66.0F, ColorUtils.rgba(170, 175, 195, 255));
      } else {
         this.renderCards(matrices, accounts, centerX, y, mouseX, mouseY);
         int active = this.target;
         boolean selected = accounts.get(active).equalsIgnoreCase(storage().getSelected());
         this.button(matrices, selected ? "Selected" : "Select", centerX - 83.0F, y + 126.0F, 90.0F, selected, mouseX, mouseY,
            () -> this.select(accounts.get(active)));
         this.button(matrices, "Remove", centerX + 13.0F, y + 126.0F, 70.0F, false, mouseX, mouseY,
            () -> storage().remove(accounts.get(active)));
      }

      float rowY = y + 152.0F;
      float fieldX = x + 25.0F;
      glass(matrices, fieldX, rowY, 140.0F, 20.0F);
      if (this.typing) {
         RenderUtils.drawRoundedRectOutline(matrices, fieldX, rowY, 140.0F, 20.0F, 7.0F, 7.0F, 7.0F, 7.0F, 1.0F, MainMenuScreen.getReadableMenuAccent());
      }

      String shown = this.input.isEmpty() && !this.typing ? "Username" : this.input + (this.typing && System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
      Font field = Fonts.getFont("sf_regular", 10);
      field.drawString(matrices, shown, fieldX + 8.0F, rowY + (20.0F - field.getHeight()) / 2.0F,
         this.input.isEmpty() && !this.typing ? ColorUtils.rgba(150, 155, 170, 255) : -1);
      this.hits.add(new Hit(new Box(fieldX, rowY, 140.0F, 20.0F), () -> this.typing = true));

      this.button(matrices, "Add", fieldX + 146.0F, rowY, 56.0F, true, mouseX, mouseY, this::add);
      this.button(matrices, "Random", fieldX + 208.0F, rowY, 66.0F, false, mouseX, mouseY, this::random);
      boolean confirming = System.currentTimeMillis() < this.confirmClearUntil;
      this.button(matrices, confirming ? "Confirm?" : "Clear all", fieldX + 280.0F, rowY, 70.0F, false, mouseX, mouseY, () -> {
         if (confirming) {
            storage().clear();
            this.status = "All accounts removed";
            this.confirmClearUntil = 0L;
         } else {
            this.confirmClearUntil = System.currentTimeMillis() + 3000L;
         }
      });
      text(matrices, "sf_regular", 9, this.status, centerX, y + 178.0F, ColorUtils.rgba(185, 190, 210, 255));
   }

   private void renderCards(class_4587 matrices, List<String> accounts, float centerX, float y, int mouseX, int mouseY) {
      List<Integer> order = new ArrayList<>();
      for (int i = 0; i < accounts.size(); i++) {
         if (Math.abs(i - this.scroll) < 2.4F) {
            order.add(i);
         }
      }

      order.sort(Comparator.comparingDouble((Integer i) -> -Math.abs(i - this.scroll)));
      for (int i : order) {
         String name = accounts.get(i);
         float dist = i - this.scroll;
         float abs = Math.abs(dist);
         float scale = Math.max(0.68F, 1.0F - 0.16F * abs);
         float fade = Math.max(0.0F, Math.min(1.0F, 1.0F - (abs - 1.5F) / 0.9F));
         float shade = Math.max(0.3F, 1.0F - abs * 0.35F);
         float w = CARD_W * scale;
         float h = CARD_H * scale;
         float cx = centerX + Math.signum(dist) * (Math.min(abs, 1.0F) * SPACING + Math.max(0.0F, abs - 1.0F) * SPACING * 0.7F);
         float cardX = cx - w / 2.0F;
         float cardY = y + (CARD_H - h) / 2.0F;
         boolean selected = name.equalsIgnoreCase(storage().getSelected());
         Box box = new Box(cardX, cardY, w, h);

         RenderUtils.drawRoundedRect(matrices, cardX, cardY, w, h, 9.0F * scale, ColorUtils.rgba(22, 24, 34, (int)(225.0F * fade)));
         if (selected || box.has(mouseX, mouseY)) {
            int accent = ColorUtils.setAlphaColor(MainMenuScreen.getReadableMenuAccent(), Math.max(5, (int)(255.0F * fade * shade)));
            RenderUtils.drawRoundedRectOutline(matrices, cardX, cardY, w, h, 9.0F * scale, 9.0F * scale, 9.0F * scale, 9.0F * scale, 1.0F, accent);
         }

         float unit = 2.0F * scale;
         drawSkin(matrices, SkinCache.get(name), cx - 8.0F * unit, cardY + 8.0F * scale, unit,
            ColorUtils.rgba((int)(255 * shade), (int)(255 * shade), (int)(255 * shade), Math.max(5, (int)(255.0F * fade))));

         int alpha = Math.max(5, (int)(255.0F * fade * shade));
         text(matrices, "semibold", Math.round(11.0F * scale), name, cx, cardY + h - 34.0F * scale, ColorUtils.rgba(255, 255, 255, alpha));
         text(matrices, "sf_regular", 8, "Offline", cx, cardY + h - 17.0F * scale, ColorUtils.rgba(175, 180, 200, alpha));

         // Front cards are drawn last, so they are added to the front of the hit list.
         int index = i;
         this.hits.add(0, new Hit(box, () -> {
            if (index == this.target) {
               this.select(accounts.get(index));
            } else {
               this.target = index;
            }
         }));
      }
   }

   private static void drawSkin(class_4587 matrices, SkinCache.Skin skin, float x, float y, float u, int color) {
      float th = skin.legacy() ? 32.0F : 64.0F;
      int arm = skin.slim() ? 3 : 4;
      part(matrices, skin, x + 4 * u, y, u, 8, 8, 8, 8, th, color);
      part(matrices, skin, x + 4 * u, y, u, 40, 8, 8, 8, th, color);
      part(matrices, skin, x + 4 * u, y + 8 * u, u, 20, 20, 8, 12, th, color);
      part(matrices, skin, x + (4 - arm) * u, y + 8 * u, u, 44, 20, arm, 12, th, color);
      part(matrices, skin, x + 4 * u, y + 20 * u, u, 4, 20, 4, 12, th, color);
      if (skin.legacy()) {
         // 64x32 skins have one arm and one leg; reuse them mirrored.
         mirrored(matrices, skin, x + 12 * u, y + 8 * u, u, 44, 20, arm, 12, color);
         mirrored(matrices, skin, x + 8 * u, y + 20 * u, u, 4, 20, 4, 12, color);
      } else {
         part(matrices, skin, x + 12 * u, y + 8 * u, u, 36, 52, arm, 12, th, color);
         part(matrices, skin, x + 8 * u, y + 20 * u, u, 20, 52, 4, 12, th, color);
         part(matrices, skin, x + 4 * u, y + 8 * u, u, 20, 36, 8, 12, th, color);
         part(matrices, skin, x + (4 - arm) * u, y + 8 * u, u, 44, 36, arm, 12, th, color);
         part(matrices, skin, x + 12 * u, y + 8 * u, u, 52, 52, arm, 12, th, color);
         part(matrices, skin, x + 4 * u, y + 20 * u, u, 4, 36, 4, 12, th, color);
         part(matrices, skin, x + 8 * u, y + 20 * u, u, 4, 52, 4, 12, th, color);
      }
   }

   private static void part(class_4587 m, SkinCache.Skin skin, float x, float y, float u, int tu, int tv, int w, int h, float th, int color) {
      RenderUtils.drawTexture(m, skin.texture(), x, y, w * u, h * u, tu / 64.0F, tv / th, (tu + w) / 64.0F, (tv + h) / th, color);
   }

   private static void mirrored(class_4587 m, SkinCache.Skin skin, float x, float y, float u, int tu, int tv, int w, int h, int color) {
      RenderUtils.drawTexture(m, skin.texture(), x, y, w * u, h * u, (tu + w) / 64.0F, tv / 32.0F, tu / 64.0F, (tv + h) / 32.0F, color);
   }

   private static void glass(class_4587 matrices, float x, float y, float w, float h) {
      RenderUtils.drawRoundedRect(matrices, x, y, w, h, 7.0F, ColorUtils.rgba(28, 28, 36, 170));
   }

   private static void text(class_4587 matrices, String font, int size, String value, float cx, float y, int color) {
      Font f = Fonts.getFont(font, size);
      f.drawString(matrices, value, cx - f.getWidth(value) / 2.0F, y, color);
   }

   private void button(class_4587 matrices, String label, float x, float y, float w, boolean accent, int mouseX, int mouseY, Runnable action) {
      Box box = new Box(x, y, w, 20.0F);
      boolean hovered = box.has(mouseX, mouseY);
      int fill = ColorUtils.rgba(28, 28, 36, hovered ? 225 : 170);
      RenderUtils.drawRoundedRect(matrices, x, y, w, 20.0F, 7.0F, fill);
      if (accent || hovered) {
         RenderUtils.drawRoundedRectOutline(matrices, x, y, w, 20.0F, 7.0F, 7.0F, 7.0F, 7.0F, 1.0F, MainMenuScreen.getReadableMenuAccent());
      }

      Font f = Fonts.getFont("sf_regular", 10);
      f.drawString(matrices, label, x + (w - f.getWidth(label)) / 2.0F, y + (20.0F - f.getHeight()) / 2.0F, -1);
      this.hits.add(new Hit(box, action));
   }

   private void add() {
      String name = this.input.toString().trim();
      if (name.isEmpty()) {
         this.typing = true;
         return;
      }

      int before = storage().getAccounts().size();
      storage().add(name);
      if (storage().getAccounts().size() > before) {
         this.target = before;
         this.status = "Added account " + name;
         this.input.setLength(0);
         this.typing = false;
      } else {
         this.status = "That account is already on the list";
      }
   }

   private void random() {
      ThreadLocalRandom r = ThreadLocalRandom.current();
      this.input.setLength(0);
      this.input.append(NAME_PARTS[r.nextInt(NAME_PARTS.length)])
         .append(NAME_PARTS[r.nextInt(NAME_PARTS.length)].toLowerCase(java.util.Locale.ROOT))
         .append(r.nextInt(10, 100));
   }

   private void select(String name) {
      storage().select(name);
      try {
         UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
         class_320 session = new class_320(name, uuid, "", Optional.empty(), Optional.empty(), class_320.class_321.field_1990);
         ((IMinecraftClientAccessor)class_310.method_1551()).setSession(session);
         this.status = "Selected account " + name;
      } catch (Exception e) {
         this.status = "Could not switch account";
      }
   }

   boolean click(double mouseX, double mouseY) {
      this.typing = false;
      for (Hit hit : this.hits) {
         if (hit.box().has(mouseX, mouseY)) {
            hit.action().run();
            return true;
         }
      }

      return false;
   }

   void scroll(double amount) {
      if (amount != 0.0) {
         this.target += amount < 0.0 ? 1 : -1;
      }
   }

   boolean key(int key, int modifiers) {
      if (this.typing) {
         if (key == GLFW.GLFW_KEY_BACKSPACE && !this.input.isEmpty()) {
            this.input.setLength(this.input.length() - 1);
         } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            this.add();
         } else if (key == GLFW.GLFW_KEY_V && (modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0) {
            String clip = GLFW.glfwGetClipboardString(0L);
            if (clip != null) {
               clip.chars().forEach(c -> this.type((char)c));
            }
         } else {
            return false;
         }

         return true;
      }

      if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
         this.target += key == GLFW.GLFW_KEY_RIGHT ? 1 : -1;
         return true;
      }

      return false;
   }

   boolean type(char c) {
      if (this.typing && this.input.length() < 16 && (c == '_' || c < 128 && Character.isLetterOrDigit(c))) {
         this.input.append(c);
         return true;
      }

      return false;
   }
}
