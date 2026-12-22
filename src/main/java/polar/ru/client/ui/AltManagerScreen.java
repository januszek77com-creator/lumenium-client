package polar.ru.client.ui;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.minecraft.class_2561;
import net.minecraft.class_320;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_320.class_321;
import org.lwjgl.glfw.GLFW;
import polar.ru.polar;
import polar.ru.api.QClient;
import polar.ru.api.storages.implement.AccountStorage;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.MathUtil;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.api.utils.scissor.ScissorUtils;
import polar.ru.mixin.IMinecraftClientAccessor;

public class AltManagerScreen extends class_437 implements QClient {
   private static final String[] RANDOM_WORDS = new String[]{
      "Alex",
      "Iq",
      "Termo",
      "Al",
      "Silent",
      "Cat",
      "Lone",
      "Pro",
      "Meow",
      "Gator",
      "Ninja",
      "Shadow",
      "Fire",
      "Ice",
      "Dragon",
      "Wolf",
      "Eagle",
      "Storm",
      "Blade",
      "Ghost",
      "Pixel",
      "Neo",
      "Cyber",
      "Volt",
      "Echo",
      "Falcon",
      "Hawk",
      "Jaguar",
      "Knight",
      "Legend",
      "Mystic",
      "Nova",
      "Orbit",
      "Phantom",
      "Quest",
      "Ranger",
      "Spark",
      "Titan",
      "Ultra",
      "Vortex",
      "Warrior",
      "Xenon",
      "Yeti",
      "Zenith",
      "Alpha",
      "Beta",
      "Gamma",
      "Delta",
      "Epsilon"
   };
   private static final float SCALE = 1.4F;
   private final class_437 parent;
   private final AccountStorage storage = polar.INSTANCE.accountStorage;
   private boolean typing = false;
   private final StringBuilder inputText = new StringBuilder();
   private float scrollOffset = 0.0F;
   private float targetScrollOffset = 0.0F;
   private float[] hoverSelect;
   private float[] hoverDelete;
   private float inputHover = 0.0F;
   private int selectedAccountIndex = -1;
   private int shakeTime = 0;
   private float shakeOffsetY = 0.0F;
   private boolean showConfirmDialog = false;
   private float confirmHoverYes = 0.0F;
   private float confirmHoverNo = 0.0F;
   private volatile boolean renderFailed;

   public AltManagerScreen(class_437 parent) {
      super(class_2561.method_30163("AltManager"));
      this.parent = parent;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (!this.renderFailed) {
         try {
            this.renderInner(context, mouseX, mouseY, delta);
         } catch (Throwable var6) {
            this.renderFailed = true;
            var6.printStackTrace();
            if (mc != null) {
               mc.method_1507(null);
            }
         }
      }
   }

   private void renderInner(class_332 context, int mouseX, int mouseY, float delta) {
      class_4587 matrices = context.method_51448();
      long time = System.currentTimeMillis();
      float phase = (float)(time % 9000L) / 9000.0F;
      int r1 = 18 + (int)(Math.sin(phase * Math.PI * 2.0) * 8.0);
      int b1 = 30 + (int)(Math.cos(phase * Math.PI * 2.0) * 8.0);
      this.drawFill(context, 0, 0, this.field_22789, this.field_22790, ColorUtils.rgba(10 + Math.max(0, r1), 10, 14 + Math.max(0, b1), 245));
      RenderUtils.drawGradientRect(
         matrices, 0.0F, 0.0F, this.field_22789, this.field_22790, 0.0F, ColorUtils.rgba(14, 12, 20, 235), ColorUtils.rgba(10, 10, 14, 245)
      );
      if (this.shakeTime > 0) {
         this.shakeTime--;
         this.shakeOffsetY = (float)(Math.sin(this.shakeTime * 0.5F) * 3.0);
      } else {
         this.shakeOffsetY = 0.0F;
      }

      int centerX = this.field_22789 / 2;
      int panelWidth = 476;
      float titleBaseY = this.field_22790 / 7.0F + this.shakeOffsetY;
      Font titleFont = Fonts.getFont("semibold", 38);
      String title = "AltManager";
      titleFont.drawCenteredString(matrices, title, centerX, titleBaseY, MainMenuScreen.getReadableMenuAccent());
      int inputWidth = 322;
      int inputHeight = 23;
      int inputX = centerX - inputWidth / 2;
      int inputY = (int)(this.field_22790 / 2.0F - 147.0F);
      boolean hoveredInput = MathUtil.isHovered(mouseX, mouseY, inputX, inputY, inputWidth, inputHeight);
      this.inputHover = this.inputHover + (hoveredInput ? 1.0F : 0.0F - this.inputHover) * 0.25F;
      this.inputHover = Math.max(0.0F, Math.min(1.0F, this.inputHover));
      int inputBorder = ColorUtils.rgba(
         (int)(60.0F + 40.0F * this.inputHover), (int)(60.0F + 40.0F * this.inputHover), (int)(70.0F + 40.0F * this.inputHover), 220
      );
      RenderUtils.drawRoundedRect(matrices, inputX, inputY, inputWidth, inputHeight, 4.0F, ColorUtils.rgba(22, 22, 26, 190));
      RenderUtils.drawRoundedRectOutline(matrices, inputX, inputY, inputWidth, inputHeight, 4.0F, 4.0F, 4.0F, 4.0F, 1.0F, inputBorder);
      Font inputFont = Fonts.getFont("semibold", 18);
      int inputTextColor = ColorUtils.rgba(
         (int)(170.0F + 60.0F * this.inputHover), (int)(170.0F + 60.0F * this.inputHover), (int)(170.0F + 60.0F * this.inputHover), 255
      );
      String inputDraw;
      if (!this.typing) {
         StringBuilder placeholder = new StringBuilder("Enter account name");
         int dots = (int)(time / 500L % 4L);

         for (int i = 0; i < dots; i++) {
            placeholder.append(".");
         }

         inputDraw = placeholder.toString();
      } else {
         inputDraw = this.inputText.toString() + (time / 500L % 2L == 0L ? "_" : "");
      }

      inputFont.drawString(matrices, inputDraw, inputX + 8, inputY + (inputHeight - inputFont.getHeight()) / 2.0F, inputTextColor);
      int listX = inputX;
      int listY = (int)(this.field_22790 / 2.0F - 109.0F);
      int listHeight = 224;
      RenderUtils.drawRoundedRect(matrices, inputX, listY, inputWidth, listHeight, 4.0F, ColorUtils.rgba(20, 20, 24, 170));
      List<String> accounts = this.storage.getAccounts();
      if (this.hoverSelect == null || this.hoverSelect.length != accounts.size()) {
         this.hoverSelect = new float[accounts.size()];
      }

      if (this.hoverDelete == null || this.hoverDelete.length != accounts.size()) {
         this.hoverDelete = new float[accounts.size()];
      }

      float itemHeight = 56.0F;
      float contentHeight = accounts.size() * itemHeight + 10.0F;
      float maxScroll = Math.max(0.0F, contentHeight - listHeight);
      this.targetScrollOffset = Math.max(0.0F, Math.min(this.targetScrollOffset, maxScroll));
      this.scrollOffset = this.scrollOffset + (this.targetScrollOffset - this.scrollOffset) * 0.3F;
      ScissorUtils.push();
      ScissorUtils.setFromComponentCoordinates(inputX, listY, inputWidth, listHeight);
      Font nameFont = Fonts.getFont("sf_regular", 18);
      Font smallFont = Fonts.getFont("sf_regular", 14);
      Font buttonFont = Fonts.getFont("sf_regular", 15);
      float rowY = listY + 5 - this.scrollOffset;

      for (int i = 0; i < accounts.size(); i++) {
         String account = accounts.get(i);
         float y = rowY + i * itemHeight;
         if (!(y > listY + listHeight) && !(y + itemHeight < listY)) {
            int entryWidth = 196;
            int entryHeight = 44;
            boolean selectedRow = i == this.selectedAccountIndex || account.equalsIgnoreCase(this.storage.getSelected());
            int rowBg = selectedRow ? ColorUtils.rgba(45, 45, 62, 190) : ColorUtils.rgba(30, 30, 34, 130);
            RenderUtils.drawRoundedRect(matrices, listX + 6, y, entryWidth + 14.0F, entryHeight, 4.0F, rowBg);
            if (selectedRow) {
               RenderUtils.drawRoundedRectOutline(
                  matrices, listX + 6, y, entryWidth + 14.0F, entryHeight, 4.0F, 4.0F, 4.0F, 4.0F, 1.0F, MainMenuScreen.getReadableMenuAccent()
               );
            }

            nameFont.drawString(matrices, account, listX + 16, y + 6.0F, ColorUtils.rgba(215, 215, 220, 255));
            smallFont.drawString(matrices, "#" + (i + 1), listX + 16, y + entryHeight - smallFont.getHeight() - 4.0F, ColorUtils.rgba(120, 120, 128, 255));
            int btnWidth = 47;
            int btnHeight = 18;
            int selectBtnX = listX + 6 + entryWidth + 14 + 4;
            int selectBtnY = (int)y;
            boolean hoveredSelect = MathUtil.isHovered(mouseX, mouseY, selectBtnX, selectBtnY, btnWidth, btnHeight);
            this.hoverSelect[i] = this.hoverSelect[i] + (hoveredSelect ? 1.0F : 0.0F - this.hoverSelect[i]) * 0.3F;
            this.hoverSelect[i] = Math.max(0.0F, Math.min(1.0F, this.hoverSelect[i]));
            int selectBg = ColorUtils.rgba(
               (int)(32.0F + 18.0F * this.hoverSelect[i]), (int)(32.0F + 18.0F * this.hoverSelect[i]), (int)(36.0F + 20.0F * this.hoverSelect[i]), 200
            );
            RenderUtils.drawRoundedRect(matrices, selectBtnX, selectBtnY, btnWidth, btnHeight + 2.0F, 4.0F, selectBg);
            buttonFont.drawCenteredString(matrices, "Select", selectBtnX + btnWidth / 2, selectBtnY + (btnHeight - buttonFont.getHeight()) / 2.0F + 1.0F, -1);
            int deleteBtnX = selectBtnX + btnWidth + 4;
            int deleteBtnY = selectBtnY + btnHeight + 5;
            boolean hoveredDelete = MathUtil.isHovered(mouseX, mouseY, deleteBtnX, deleteBtnY, btnWidth, btnHeight);
            this.hoverDelete[i] = this.hoverDelete[i] + (hoveredDelete ? 1.0F : 0.0F - this.hoverDelete[i]) * 0.3F;
            this.hoverDelete[i] = Math.max(0.0F, Math.min(1.0F, this.hoverDelete[i]));
            int deleteBg = ColorUtils.rgba(
               (int)(32.0F + 18.0F * this.hoverDelete[i]), (int)(32.0F - 8.0F * this.hoverDelete[i]), (int)(36.0F - 10.0F * this.hoverDelete[i]), 200
            );
            RenderUtils.drawRoundedRect(matrices, deleteBtnX, deleteBtnY, btnWidth, btnHeight + 2.0F, 4.0F, deleteBg);
            buttonFont.drawCenteredString(matrices, "Delete", deleteBtnX + btnWidth / 2, deleteBtnY + (btnHeight - buttonFont.getHeight()) / 2.0F + 1.0F, -1);
         }
      }

      ScissorUtils.unset();
      ScissorUtils.pop();
      int buttonWidth = 106;
      int buttonsY = listY + listHeight + 14;
      int createX = centerX - buttonWidth - 8;
      int clearX = centerX - buttonWidth / 2;
      int randomX = centerX + buttonWidth - 36;
      this.drawActionButton(matrices, "Create", createX, buttonsY, buttonWidth, inputHeight, mouseX, mouseY);
      this.drawActionButton(matrices, "Clear all", clearX, buttonsY, buttonWidth, inputHeight, mouseX, mouseY);
      this.drawActionButton(matrices, "Random", randomX, buttonsY, buttonWidth, inputHeight, mouseX, mouseY);
      Font footerFont = Fonts.getFont("sf_regular", 16);
      String currentName = mc.method_1548() != null ? mc.method_1548().method_1676() : "n/a";
      String selectedName = this.storage.getSelected().isEmpty() ? "none" : this.storage.getSelected();
      footerFont.drawCenteredString(matrices, "Current account: " + currentName, centerX, buttonsY + inputHeight + 16, -1);
      footerFont.drawCenteredString(matrices, "Selected: " + selectedName, centerX, buttonsY + inputHeight + 34, -1);
      footerFont.drawCenteredString(matrices, "Quantity: " + accounts.size(), centerX, buttonsY + inputHeight + 52, -1);
      if (this.showConfirmDialog) {
         this.drawConfirmDialog(matrices, mouseX, mouseY);
      }
   }

   private void drawActionButton(class_4587 matrices, String label, int x, int y, int width, int height, int mouseX, int mouseY) {
      boolean hovered = MathUtil.isHovered(mouseX, mouseY, x, y, width, height);
      float anim = hovered ? 1.0F : 0.0F;
      RenderUtils.drawRoundedRect(
         matrices, x, y, width, height, 4.0F, ColorUtils.rgba(24 + (int)(16.0F * anim), 24 + (int)(16.0F * anim), 28 + (int)(16.0F * anim), 190)
      );
      int menuAccent = MainMenuScreen.getReadableMenuAccent();
      int accentR = menuAccent >> 16 & 0xFF;
      int accentG = menuAccent >> 8 & 0xFF;
      int accentB = menuAccent & 0xFF;
      int borderR = (int)((50.0F + 30.0F * anim) * (1.0F - anim) + accentR * anim);
      int borderG = (int)((50.0F + 30.0F * anim) * (1.0F - anim) + accentG * anim);
      int borderB = (int)((56.0F + 30.0F * anim) * (1.0F - anim) + accentB * anim);
      RenderUtils.drawRoundedRectOutline(matrices, x, y, width, height, 4.0F, 4.0F, 4.0F, 4.0F, 1.0F, ColorUtils.rgba(borderR, borderG, borderB, 220));
      Font buttonFont = Fonts.getFont("sf_regular", 17);
      buttonFont.drawCenteredString(matrices, label, x + width / 2, y + (height - buttonFont.getHeight()) / 2.0F, -1);
   }

   private void drawConfirmDialog(class_4587 matrices, int mouseX, int mouseY) {
      int boxWidth = 300;
      int boxHeight = 130;
      int boxX = (this.field_22789 - boxWidth) / 2;
      int boxY = (this.field_22790 - boxHeight) / 2;
      RenderUtils.drawRoundedRect(matrices, boxX, boxY, boxWidth, boxHeight, 6.0F, ColorUtils.rgba(18, 18, 22, 250));
      RenderUtils.drawRoundedRectOutline(matrices, boxX, boxY, boxWidth, boxHeight, 6.0F, 6.0F, 6.0F, 6.0F, 1.0F, MainMenuScreen.getReadableMenuAccent());
      Font titleFont = Fonts.getFont("semibold", 20);
      Font buttonFont = Fonts.getFont("sf_regular", 17);
      titleFont.drawCenteredString(matrices, "Clear all accounts?", boxX + boxWidth / 2, boxY + 22, -1);
      buttonFont.drawCenteredString(matrices, "This cannot be undone", boxX + boxWidth / 2, boxY + 48, ColorUtils.rgba(160, 160, 168, 255));
      int btnWidth = 90;
      int btnHeight = 28;
      int yesX = boxX + 35;
      int noX = boxX + boxWidth - 35 - btnWidth;
      int btnY = boxY + boxHeight - 50;
      boolean hoveredYes = MathUtil.isHovered(mouseX, mouseY, yesX, btnY, btnWidth, btnHeight);
      this.confirmHoverYes = this.confirmHoverYes + (hoveredYes ? 1.0F : 0.0F - this.confirmHoverYes) * 0.3F;
      int yesBg = ColorUtils.rgba(70 + (int)(20.0F * this.confirmHoverYes), 40, 44, 240);
      RenderUtils.drawRoundedRect(matrices, yesX, btnY, btnWidth, btnHeight, 4.0F, yesBg);
      buttonFont.drawCenteredString(matrices, "Yes", yesX + btnWidth / 2, btnY + (btnHeight - buttonFont.getHeight()) / 2.0F, -1);
      boolean hoveredNo = MathUtil.isHovered(mouseX, mouseY, noX, btnY, btnWidth, btnHeight);
      this.confirmHoverNo = this.confirmHoverNo + (hoveredNo ? 1.0F : 0.0F - this.confirmHoverNo) * 0.3F;
      int noBg = ColorUtils.rgba(44 + (int)(16.0F * this.confirmHoverNo), 44 + (int)(16.0F * this.confirmHoverNo), 50 + (int)(16.0F * this.confirmHoverNo), 240);
      RenderUtils.drawRoundedRect(matrices, noX, btnY, btnWidth, btnHeight, 4.0F, noBg);
      buttonFont.drawCenteredString(matrices, "No", noX + btnWidth / 2, btnY + (btnHeight - buttonFont.getHeight()) / 2.0F, -1);
   }

   private void drawFill(class_332 context, int x, int y, int width, int height, int color) {
      RenderUtils.drawRoundedRect(context.method_51448(), x, y, width, height, 0.0F, color);
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (button != 0) {
         return super.method_25402(mouseX, mouseY, button);
      }

      int mx = (int)mouseX;
      int my = (int)mouseY;
      int centerX = this.field_22789 / 2;
      int inputWidth = 322;
      int inputHeight = 23;
      int inputX = centerX - inputWidth / 2;
      int inputY = (int)(this.field_22790 / 2.0F - 147.0F);
      int listX = inputX;
      int listY = (int)(this.field_22790 / 2.0F - 109.0F);
      int listHeight = 224;
      int buttonWidth = 106;
      int buttonsY = listY + listHeight + 14;
      int createX = centerX - buttonWidth - 8;
      int clearX = centerX - buttonWidth / 2;
      int randomX = centerX + buttonWidth - 36;
      if (MathUtil.isHovered(mx, my, inputX, inputY, inputWidth, inputHeight)) {
         this.typing = true;
         return true;
      }

      if (this.typing
         && !MathUtil.isHovered(mx, my, inputX, inputY, inputWidth, inputHeight)
         && !MathUtil.isHovered(mx, my, createX, buttonsY, buttonWidth, inputHeight)) {
         this.typing = false;
         return true;
      }

      if (MathUtil.isHovered(mx, my, createX, buttonsY, buttonWidth, inputHeight)) {
         this.createAccount();
         return true;
      }

      if (MathUtil.isHovered(mx, my, clearX, buttonsY, buttonWidth, inputHeight)) {
         this.showConfirmDialog = true;
         return true;
      }

      if (MathUtil.isHovered(mx, my, randomX, buttonsY, buttonWidth, inputHeight)) {
         this.addAccount(this.randomName());
         return true;
      }

      List<String> accounts = this.storage.getAccounts();
      float itemHeight = 56.0F;
      int entryWidth = 196;
      int entryHeight = 44;
      int btnWidth = 47;
      int btnHeight = 18;
      float rowY = listY + 5 - this.scrollOffset;

      for (int i = 0; i < accounts.size(); i++) {
         float y = rowY + i * itemHeight;
         if (!(y >= listY + listHeight) && !(y + itemHeight <= listY)) {
            int selectBtnX = listX + 6 + entryWidth + 14 + 4;
            int selectBtnY = (int)y;
            int deleteBtnX = selectBtnX + btnWidth + 4;
            int deleteBtnY = selectBtnY + btnHeight + 5;
            if (MathUtil.isHovered(mx, my, selectBtnX, selectBtnY, btnWidth, btnHeight)) {
               this.selectAccount(accounts.get(i));
               return true;
            }

            if (MathUtil.isHovered(mx, my, deleteBtnX, deleteBtnY, btnWidth, btnHeight)) {
               this.removeAccount(i);
               return true;
            }

            if (MathUtil.isHovered(mx, my, listX + 6, y, entryWidth + 14.0, entryHeight)) {
               this.selectedAccountIndex = i;
               return true;
            }
         }
      }

      if (this.showConfirmDialog) {
         int boxWidth = 300;
         int boxHeight = 130;
         int boxX = (this.field_22789 - boxWidth) / 2;
         int boxY = (this.field_22790 - boxHeight) / 2;
         int btnWidth2 = 90;
         int btnHeight2 = 28;
         int yesX = boxX + 35;
         int noX = boxX + boxWidth - 35 - btnWidth2;
         int btnY2 = boxY + boxHeight - 50;
         if (MathUtil.isHovered(mx, my, yesX, btnY2, btnWidth2, btnHeight2)) {
            this.storage.clear();
            this.selectedAccountIndex = -1;
            this.showConfirmDialog = false;
            return true;
         } else if (MathUtil.isHovered(mx, my, noX, btnY2, btnWidth2, btnHeight2)) {
            this.showConfirmDialog = false;
            return true;
         } else {
            return true;
         }
      } else {
         float titleBaseY = this.field_22790 / 7.0F + this.shakeOffsetY;
         Font titleFont = Fonts.getFont("semibold", 38);
         String title = "AltManager";
         float titleWidth = titleFont.getWidth(title);
         float titleX = centerX - titleWidth / 2.0F;
         if (mouseX >= titleX && mouseX <= titleX + titleWidth && mouseY >= titleBaseY && mouseY <= titleBaseY + 25.0F) {
            this.shakeTime = 20;
            return true;
         } else {
            return super.method_25402(mouseX, mouseY, button);
         }
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      this.targetScrollOffset = (float)(this.targetScrollOffset - verticalAmount * 28.0);
      return true;
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256) {
         if (this.showConfirmDialog) {
            this.showConfirmDialog = false;
            return true;
         } else if (this.typing) {
            this.typing = false;
            return true;
         } else {
            mc.method_1507(this.parent);
            return true;
         }
      } else {
         if (this.typing && keyCode == 257) {
            this.createAccount();
            return true;
         }

         if (this.typing && keyCode == 259) {
            if (this.inputText.length() > 0) {
               this.inputText.setLength(this.inputText.length() - 1);
            }

            return true;
         } else if (this.typing && (keyCode == 86 || keyCode == 118) && (modifiers & 2) != 0) {
            try {
               String clipboard = GLFW.glfwGetClipboardString(mc.method_22683().method_4490());
               if (clipboard != null) {
                  String cleaned = clipboard.trim().replaceAll("\\s+", "_");
                  if (this.inputText.length() + cleaned.length() <= 16) {
                     this.inputText.append(cleaned);
                  }
               }
            } catch (Exception var6) {
            }

            return true;
         } else {
            return super.method_25404(keyCode, scanCode, modifiers);
         }
      }
   }

   public boolean method_25400(char chr, int modifiers) {
      if (this.typing && Character.isDefined(chr) && this.inputText.length() < 16) {
         String valid = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_";
         if (valid.indexOf(chr) >= 0) {
            this.inputText.append(chr);
            return true;
         }
      }

      return super.method_25400(chr, modifiers);
   }

   private void createAccount() {
      String name = this.inputText.toString().trim();
      if (!name.isEmpty()) {
         this.addAccount(name);
         this.inputText.setLength(0);
         this.typing = false;
      }
   }

   private void addAccount(String name) {
      int before = this.storage.getAccounts().size();
      this.storage.add(name);
      if (this.storage.getAccounts().size() > before) {
         this.selectedAccountIndex = this.storage.getAccounts().size() - 1;
      }
   }

   private void removeAccount(int index) {
      List<String> accounts = this.storage.getAccounts();
      if (index >= 0 && index < accounts.size()) {
         this.storage.remove(accounts.get(index));
         if (this.selectedAccountIndex >= this.storage.getAccounts().size()) {
            this.selectedAccountIndex = -1;
         }
      }
   }

   private void selectAccount(String name) {
      this.storage.select(name);

      try {
         UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
         class_320 session = new class_320(name, uuid, "", Optional.empty(), Optional.empty(), class_321.field_1990);
         ((IMinecraftClientAccessor)mc).setSession(session);
         if (mc.method_1562() != null && mc.method_1562().method_48296() != null) {
            mc.method_1562().method_48296().method_10747(class_2561.method_43470("Switched account to " + name + " - rejoin the server"));
         }
      } catch (Exception var4) {
      }
   }

   private String randomName() {
      Random rand = new Random();
      int numWords = rand.nextInt(2) + 1;
      StringBuilder name = new StringBuilder();

      for (int w = 0; w < numWords; w++) {
         String word = RANDOM_WORDS[rand.nextInt(RANDOM_WORDS.length)];
         if (rand.nextBoolean()) {
            word = word.toLowerCase();
         }

         if (Math.random() < 0.3 && word.length() > 2) {
            int insertPos = rand.nextInt(word.length() - 2) + 1;
            int digit = rand.nextInt(10);
            word = word.substring(0, insertPos) + digit + word.substring(insertPos + 1);
         }

         name.append(word);
         if (w < numWords - 1) {
            name.append("_");
         }
      }

      if (rand.nextBoolean()) {
         name.append(rand.nextInt(100));
      }

      return name.toString();
   }

   public void method_25432() {
      super.method_25432();
   }
}
