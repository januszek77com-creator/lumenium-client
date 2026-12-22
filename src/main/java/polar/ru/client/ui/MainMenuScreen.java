package polar.ru.client.ui;

import java.awt.Color;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_4587;
import net.minecraft.class_500;
import net.minecraft.class_526;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;

public class MainMenuScreen extends class_437 {
   private static volatile boolean disabled = false;
   private static final String VERSION_TEXT = "1.2 beta Owner PiekneJaderko";
   private static final String[] THEME_NAMES = {
      "Sadnes Landscape", "Sky Landscape", "Classic", "Galaxy", "Anime", "Night City", "Miku Stage", "Miku Winter"
   };
   private static final class_2960[] THEME_TEXTURES = {
      texture("sadnes"), texture("sky"), null, texture("galaxy"), texture("anime"), texture("nightcity"), texture("miku_stage"), texture("miku_winter")
   };
   private static final float[] THEME_ASPECTS = {16.0F / 9.0F, 16.0F / 9.0F, 2.0F, 2.0F, 2.0F, 2.0F, 16.0F / 9.0F, 16.0F / 9.0F};
   private static String themeName = "Sadnes Landscape";
   private static String menuColorName = "Black";

   // Icon glyphs in the "zenithicons" font
   private static final char VISUALS = 57346;
   private static final char SINGLEPLAYER = 57356;
   private static final char MULTIPLAYER = 57357;
   private static final char ACCOUNTS = 57358;
   private static final char PROFILE = 57358;
   private static final char MODS = 57354;
   private static final char SETTINGS = 57360;
   private static final char EXIT = 57361;
   private static final char COLOR = 57377;

   private record Area(float x, float y, float w, float h, Runnable action) {
      boolean has(double mx, double my) {
         return mx >= x && mx <= x + w && my >= y && my <= y + h;
      }
   }

   private final java.util.List<Area> areas = new java.util.ArrayList<>();
   private final java.util.Map<String, Float> hovers = new java.util.HashMap<>();
   private final AccountPage accountPage = new AccountPage();
   private boolean accountsOpen;
   private float pageAnim;
   private float parallaxX;
   private float parallaxY;
   private float fit = 1.0F;
   private long toastStart;
   private String toast = "";

   private static class_2960 texture(String name) {
      return class_2960.method_60655("lumenium", "textures/menu/" + name + ".png");
   }

   private static final MainMenuScreen.MenuPalette[] PALETTES = new MainMenuScreen.MenuPalette[]{
      new MainMenuScreen.MenuPalette(
         "Black",
         new Color(25, 25, 25, 255).getRGB(),
         new Color(48, 48, 48, 255).getRGB(),
         new Color(216, 216, 216, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Red",
         new Color(92, 20, 20, 255).getRGB(),
         new Color(135, 30, 30, 255).getRGB(),
         new Color(255, 90, 90, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Blue",
         new Color(20, 32, 84, 255).getRGB(),
         new Color(30, 48, 125, 255).getRGB(),
         new Color(125, 165, 255, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Green",
         new Color(18, 62, 30, 255).getRGB(),
         new Color(28, 90, 46, 255).getRGB(),
         new Color(125, 255, 165, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Purple",
         new Color(46, 26, 74, 255).getRGB(),
         new Color(68, 38, 105, 255).getRGB(),
         new Color(195, 125, 255, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Orange",
         new Color(94, 52, 16, 255).getRGB(),
         new Color(135, 74, 22, 255).getRGB(),
         new Color(255, 175, 85, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Pink",
         new Color(88, 26, 58, 255).getRGB(),
         new Color(125, 38, 80, 255).getRGB(),
         new Color(255, 145, 205, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "Cyan",
         new Color(15, 62, 68, 255).getRGB(),
         new Color(22, 90, 98, 255).getRGB(),
         new Color(125, 235, 245, 255).getRGB(),
         new Color(255, 255, 255, 255).getRGB()
      ),
      new MainMenuScreen.MenuPalette(
         "White",
         new Color(226, 226, 226, 255).getRGB(),
         new Color(242, 228, 228, 255).getRGB(),
         new Color(160, 60, 60, 255).getRGB(),
         new Color(30, 30, 30, 255).getRGB()
      )
   };

   public static boolean isDisabled() {
      return disabled;
   }

   public static void forceDisable() {
      disabled = true;
      System.err.println("[MainMenu] Custom menu disabled by SelfDestruct");
   }

   private static void markDisabled() {
      disabled = true;
      System.err.println("[MainMenu] Custom menu disabled after an unexpected error");
   }

   public MainMenuScreen() {
      super(class_2561.method_43470("Lumenium"));
   }

   public static String getMainMenuTheme() {
      return themeName;
   }

   public static void setMainMenuTheme(String name) {
      if (name != null) {
         for (String candidate : THEME_NAMES) {
            if (candidate.equals(name)) {
               themeName = candidate;
               return;
            }
         }
      }
   }

   private static int themeIndex() {
      for (int i = 0; i < THEME_NAMES.length; i++) {
         if (THEME_NAMES[i].equals(themeName)) {
            return i;
         }
      }

      return 0;
   }

   private static void cycleTheme(int direction) {
      int next = (themeIndex() + direction + THEME_NAMES.length) % THEME_NAMES.length;
      themeName = THEME_NAMES[next];
   }

   public static String getMainMenuColor() {
      return menuColorName;
   }

   public static int getMenuAccent() {
      return palette().accent;
   }

   public static int getReadableMenuAccent() {
      int accent = palette().accent;
      int r = accent >> 16 & 0xFF;
      int g = accent >> 8 & 0xFF;
      int b = accent & 0xFF;
      float lum = 0.2126F * r + 0.7152F * g + 0.0722F * b;
      if (lum < 70.0F) {
         float t = Math.min(0.9F, (70.0F - lum) / 70.0F + 0.35F);
         r = Math.max(0, Math.min(255, (int)(r + (255.0F - r) * t)));
         g = Math.max(0, Math.min(255, (int)(g + (255.0F - g) * t)));
         b = Math.max(0, Math.min(255, (int)(b + (255.0F - b) * t)));
         return accent & 0xFF000000 | r << 16 | g << 8 | b;
      } else {
         return accent;
      }
   }

   public static void setMainMenuColor(String name) {
      if (name != null) {
         for (MainMenuScreen.MenuPalette candidate : PALETTES) {
            if (candidate.name.equals(name)) {
               menuColorName = candidate.name;
               return;
            }
         }
      }
   }

   private static MainMenuScreen.MenuPalette palette() {
      for (MainMenuScreen.MenuPalette candidate : PALETTES) {
         if (candidate.name.equals(menuColorName)) {
            return candidate;
         }
      }

      return PALETTES[0];
   }

   private static int paletteIndex() {
      for (int i = 0; i < PALETTES.length; i++) {
         if (PALETTES[i].name.equals(menuColorName)) {
            return i;
         }
      }

      return 0;
   }

   private static void cycleColor(int direction) {
      int next = (paletteIndex() + direction + PALETTES.length) % PALETTES.length;
      menuColorName = PALETTES[next].name;
   }

   @Override
   public boolean method_25421() {
      return false;
   }

   @Override
   public boolean method_25422() {
      return false;
   }

   @Override
   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }

   @Override
   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (disabled) {
         this.field_22787.method_63588(() -> this.field_22787.method_1507(new class_442()));
         return;
      }

      try {
         this.renderMenu(context, mouseX, mouseY);
      } catch (Throwable error) {
         markDisabled();
         error.printStackTrace();
         this.field_22787.method_63588(() -> this.field_22787.method_1507(new class_442()));
      }
   }

   private void renderMenu(class_332 context, int mouseX, int mouseY) {
      class_4587 matrices = context.method_51448();
      float width = this.field_22789;
      float height = this.field_22790;
      this.areas.clear();
      this.parallaxX += (Math.max(-1.0F, Math.min(1.0F, mouseX / width * 2.0F - 1.0F)) - this.parallaxX) * 0.08F;
      this.parallaxY += (Math.max(-1.0F, Math.min(1.0F, mouseY / height * 2.0F - 1.0F)) - this.parallaxY) * 0.08F;
      this.renderBackground(matrices);

      if (this.accountsOpen) {
         this.pageAnim += (1.0F - this.pageAnim) * 0.15F;
         float available = height - 24.0F - 62.0F;
         this.fit = Math.max(0.55F, Math.min(1.0F, Math.min(available / AccountPage.HEIGHT, (width - 20.0F) / AccountPage.WIDTH)));
         float x = (width / this.fit - AccountPage.WIDTH) / 2.0F;
         float y = 24.0F / this.fit + Math.max(0.0F, (available / this.fit - AccountPage.HEIGHT) / 2.0F);
         matrices.method_22903();
         matrices.method_22905(this.fit, this.fit, 1.0F);
         matrices.method_46416(0.0F, (1.0F - this.pageAnim) * 18.0F, 0.0F);
         this.accountPage.render(context, x, y, (int)(mouseX / this.fit), (int)(mouseY / this.fit));
         matrices.method_22909();
      } else {
         centered(matrices, Fonts.getFont("semibold", 40), "Lumenium", width / 2.0F, height * 0.32F, -1);
         centered(matrices, Fonts.getFont("sf_regular", 13), "Welcome back", width / 2.0F, height * 0.32F + 40.0F,
            ColorUtils.rgba(200, 205, 225, 220));
      }

      this.renderUserBadge(matrices);
      this.renderSidebar(matrices, mouseX, mouseY);
      this.renderDock(matrices, mouseX, mouseY);
      Font version = Fonts.getFont("sf_regular", 9);
      version.drawString(matrices, VERSION_TEXT, 8.0F, 8.0F, ColorUtils.rgba(220, 220, 225, 200));
   }

   private void renderBackground(class_4587 matrices) {
      float width = this.field_22789;
      float height = this.field_22790;
      int index = themeIndex();
      class_2960 image = THEME_TEXTURES[index];
      if (image != null) {
         float targetW = width + 40.0F;
         float targetH = height + 40.0F;
         float aspect = THEME_ASPECTS[index];
         float drawW = targetW / targetH > aspect ? targetW : targetH * aspect;
         float drawH = drawW / aspect;
         RenderUtils.drawImage(matrices, image, (width - drawW) / 2.0F - this.parallaxX * 14.0F,
            (height - drawH) / 2.0F - this.parallaxY * 14.0F, drawW, drawH, -1);
         RenderUtils.drawRoundedRect(matrices, -1.0F, -1.0F, width + 2.0F, height + 2.0F, 0.0F, ColorUtils.rgba(0, 0, 0, 45));
      } else {
         double t = System.currentTimeMillis() % 10000L / 10000.0 * Math.PI * 2.0;
         int a = ColorUtils.rgba(40 + (int)(Math.sin(t) * 30), 20 + (int)(Math.cos(t) * 20), 40 + (int)(Math.sin(t) * 25), 255);
         int b = ColorUtils.rgba(50 + (int)(Math.cos(t) * 35), 25 + (int)(Math.sin(t) * 20), 55 + (int)(Math.cos(t) * 30), 255);
         RenderUtils.drawGradientRect(matrices, -1.0F, -1.0F, width + 2.0F, height + 2.0F, 0.0F, a, b);
      }
   }

   private static void centered(class_4587 matrices, Font font, String text, float cx, float y, int color) {
      font.drawString(matrices, text, cx - font.getWidth(text) / 2.0F, y, color);
   }

   private static void glass(class_4587 matrices, float x, float y, float w, float h, float radius) {
      RenderUtils.drawBlur(matrices, x, y, w, h, radius, -1);
      RenderUtils.drawRoundedRect(matrices, x, y, w, h, radius, ColorUtils.rgba(28, 28, 36, 135));
   }

   private float hover(String key, boolean hovered) {
      float value = this.hovers.getOrDefault(key, 0.0F);
      value += ((hovered ? 1.0F : 0.0F) - value) * 0.2F;
      this.hovers.put(key, value);
      return value;
   }

   private static void icon(class_4587 matrices, char glyph, float size, float cx, float cy, float scale, int color) {
      Font font = Fonts.getFont("zenithicons", Math.round(size));
      String text = String.valueOf(glyph);
      matrices.method_22903();
      matrices.method_46416(cx, cy, 0.0F);
      matrices.method_22905(scale, scale, 1.0F);
      font.drawString(matrices, text, -font.getWidth(text) / 2.0F, -font.getHeight() / 2.0F, color);
      matrices.method_22909();
   }

   private void renderUserBadge(class_4587 matrices) {
      String name = this.field_22787.method_1548().method_1676();
      Font font = Fonts.getFont("semibold", 12);
      float w = 34.0F + font.getWidth(name);
      float x = this.field_22789 - w - 16.0F;
      glass(matrices, x, 16.0F, w, 24.0F, 9.0F);
      icon(matrices, PROFILE, 13.0F, x + 14.0F, 28.0F, 1.0F, getReadableMenuAccent());
      font.drawString(matrices, name, x + 25.0F, 16.0F + (24.0F - font.getHeight()) / 2.0F, -1);
   }

   private void renderSidebar(class_4587 matrices, int mouseX, int mouseY) {
      float x = 16.0F;
      float y = (this.field_22790 - 51.0F) / 2.0F;
      glass(matrices, x, y, 26.0F, 51.0F, 9.0F);
      this.sideButton(matrices, "background", VISUALS, x + 2.0F, y + 3.0F, mouseX, mouseY, () -> {
         cycleTheme(1);
         this.showToast("Background: " + themeName);
      });
      this.sideButton(matrices, "color", COLOR, x + 2.0F, y + 26.0F, mouseX, mouseY, () -> {
         cycleColor(1);
         this.showToast("Color: " + menuColorName);
      });

      long age = System.currentTimeMillis() - this.toastStart;
      if (age < 2400L) {
         int alpha = Math.max(5, (int)(255.0F * Math.min(1.0F, (2400L - age) / 600.0F)));
         Font font = Fonts.getFont("sf_regular", 10);
         float w = font.getWidth(this.toast) + 16.0F;
         RenderUtils.drawRoundedRect(matrices, x + 32.0F, y + 15.0F, w, 20.0F, 6.0F, ColorUtils.rgba(28, 28, 36, alpha * 2 / 3));
         font.drawString(matrices, this.toast, x + 40.0F, y + 15.0F + (20.0F - font.getHeight()) / 2.0F, ColorUtils.rgba(255, 255, 255, alpha));
      }
   }

   private void showToast(String text) {
      this.toast = text;
      this.toastStart = System.currentTimeMillis();
      this.saveThemeChoice();
   }

   private void sideButton(class_4587 matrices, String key, char glyph, float x, float y, int mouseX, int mouseY, Runnable action) {
      Area area = new Area(x, y, 22.0F, 22.0F, action);
      float h = this.hover(key, area.has(mouseX, mouseY));
      icon(matrices, glyph, 12.0F, x + 11.0F, y + 11.0F, 1.0F + 0.28F * h,
         ColorUtils.interpolateColor(ColorUtils.rgba(185, 190, 205, 255), -1, h));
      this.areas.add(area);
   }

   private void renderDock(class_4587 matrices, int mouseX, int mouseY) {
      float total = 14.0F + 4 * 52.0F + 3 * 2.0F + 13.0F + 2 * 26.0F + 2.0F;
      float x = (this.field_22789 - total) / 2.0F;
      float y = this.field_22790 - 58.0F;
      glass(matrices, x, y, total, 36.0F, 11.0F);
      float cur = x + 7.0F;
      cur = this.dockButton(matrices, "Singleplayer", SINGLEPLAYER, cur, y, mouseX, mouseY, false,
         () -> this.field_22787.method_1507(new class_526(this)));
      cur = this.dockButton(matrices, "Multiplayer", MULTIPLAYER, cur, y, mouseX, mouseY, false,
         () -> this.field_22787.method_1507(new class_500(this)));
      cur = this.dockButton(matrices, "Accounts", ACCOUNTS, cur, y, mouseX, mouseY, this.accountsOpen, this::toggleAccounts);
      cur = this.dockButton(matrices, "Mods", MODS, cur, y, mouseX, mouseY, false,
         () -> this.field_22787.method_1507(new MenuPanel()));
      RenderUtils.drawRoundedRect(matrices, cur + 4.0F, y + 11.0F, 1.0F, 14.0F, 0.0F, ColorUtils.rgba(255, 255, 255, 40));
      cur += 11.0F;
      this.sideButton(matrices, "settings", SETTINGS, cur + 2.0F, y + 7.0F, mouseX, mouseY,
         () -> this.field_22787.method_1507(new class_429(this, this.field_22787.field_1690)));
      this.sideButton(matrices, "exit", EXIT, cur + 30.0F, y + 7.0F, mouseX, mouseY, () -> this.field_22787.method_1592());
   }

   private float dockButton(class_4587 matrices, String label, char glyph, float x, float y, int mouseX, int mouseY, boolean active, Runnable action) {
      Area area = new Area(x, y + 4.0F, 52.0F, 28.0F, action);
      float h = this.hover(label, area.has(mouseX, mouseY));
      int color = ColorUtils.interpolateColor(ColorUtils.rgba(180, 185, 204, 255), -1, active ? 1.0F : h);
      icon(matrices, glyph, 12.0F, x + 26.0F, y + 13.0F, 1.0F + 0.28F * h, color);
      centered(matrices, Fonts.getFont("sf_regular", 8), label, x + 26.0F, y + 22.0F, color);
      this.areas.add(area);
      return x + 54.0F;
   }

   private void toggleAccounts() {
      this.accountsOpen = !this.accountsOpen;
      this.pageAnim = 0.0F;
      if (this.accountsOpen) {
         this.accountPage.show();
      }
   }

   private void saveThemeChoice() {
      try {
         if (polar.INSTANCE != null && polar.INSTANCE.configStorage != null) {
            polar.INSTANCE.configStorage.saveGlobals();
         }
      } catch (Exception ignored) {
      }
   }

   @Override
   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (disabled || button != 0) {
         return false;
      }

      for (Area area : this.areas) {
         if (area.has(mouseX, mouseY)) {
            area.action().run();
            return true;
         }
      }

      return this.accountsOpen && this.accountPage.click(mouseX / this.fit, mouseY / this.fit);
   }

   @Override
   public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.accountsOpen) {
         this.accountPage.scroll(vertical);
         return true;
      }

      return false;
   }

   @Override
   public boolean method_25404(int key, int scanCode, int modifiers) {
      if (this.accountsOpen) {
         if (key == GLFW.GLFW_KEY_ESCAPE) {
            this.toggleAccounts();
            return true;
         }

         if (this.accountPage.key(key, modifiers)) {
            return true;
         }
      }

      return super.method_25404(key, scanCode, modifiers);
   }

   @Override
   public boolean method_25400(char chr, int modifiers) {
      return this.accountsOpen && this.accountPage.type(chr) || super.method_25400(chr, modifiers);
   }

   private static final class MenuPalette {
      final String name;
      final int base;
      final int hover;
      final int accent;
      final int text;

      MenuPalette(String name, int base, int hover, int accent, int text) {
         this.name = name;
         this.base = base;
         this.hover = hover;
         this.accent = accent;
         this.text = text;
      }
   }
}
