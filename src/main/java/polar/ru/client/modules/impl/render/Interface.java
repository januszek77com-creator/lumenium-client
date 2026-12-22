package polar.ru.client.modules.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_4587;
import polar.ru.polar;
import polar.ru.api.events.EventInvoker;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.EventRender;
import polar.ru.api.utils.animation.AnimationUtils;
import polar.ru.api.utils.animation.Easings;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.math.HoveringUtils;
import polar.ru.api.utils.render.RenderUtils;
import polar.ru.api.utils.render.fonts.msdf.Font;
import polar.ru.api.utils.render.fonts.msdf.Fonts;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.hud.ArmorModule;
import polar.ru.client.modules.impl.hud.ArrayListModule;
import polar.ru.client.modules.impl.hud.CooldownsModule;
import polar.ru.client.modules.impl.hud.CustomHotbarModule;
import polar.ru.client.modules.impl.hud.InformationModule;
import polar.ru.client.modules.impl.hud.InventoryModule;
import polar.ru.client.modules.impl.hud.KeybindsModule;
import polar.ru.client.modules.impl.hud.NotificationsModule;
import polar.ru.client.modules.impl.hud.PotionsModule;
import polar.ru.client.modules.impl.hud.ServerBindsModule;
import polar.ru.client.modules.impl.hud.StaffModule;
import polar.ru.client.modules.impl.hud.SwettieFoxModule;
import polar.ru.client.modules.impl.hud.TungTungSahurModule;
import polar.ru.client.modules.impl.hud.WatermarkModule;
import polar.ru.client.modules.impl.render.base.InterfaceProcessing;
import polar.ru.client.modules.impl.render.base.implement.ArmorHud;
import polar.ru.client.modules.impl.render.base.implement.ArrayListHud;
import polar.ru.client.modules.impl.render.base.implement.Cooldowns;
import polar.ru.client.modules.impl.render.base.implement.CustomHotbar;
import polar.ru.client.modules.impl.render.base.implement.GifHud;
import polar.ru.client.modules.impl.render.base.implement.HelperBinds;
import polar.ru.client.modules.impl.render.base.implement.ImageHud;
import polar.ru.client.modules.impl.render.base.implement.Information;
import polar.ru.client.modules.impl.render.base.implement.InventoryHud;
import polar.ru.client.modules.impl.render.base.implement.KeyBinds;
import polar.ru.client.modules.impl.render.base.implement.Notifications;
import polar.ru.client.modules.impl.render.base.implement.Potions;
import polar.ru.client.modules.impl.render.base.implement.StaffList;
import polar.ru.client.modules.impl.render.base.implement.WaterMark;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.ListSetting;

public class Interface extends Module {
   public static Interface INSTANCE = new Interface();
   private static final ConcurrentHashMap<String, Long> PERF_WARNINGS = new ConcurrentHashMap<>();
   private static final boolean PERF_DEBUG = Boolean.parseBoolean(System.getProperty("polar.perf.debug", "false"));
   private static final long SLOW_HUD_ELEMENT_NANOS = Long.getLong("polar.perf.hudMs", 5L) * 1000000L;
   private static final long PERF_WARN_COOLDOWN_NANOS = Long.getLong("polar.perf.cooldownMs", 1000L) * 1000000L;
   private final WaterMark waterMark;
   private final KeyBinds keyBinds;
   private final HelperBinds helperBinds;
   private final Potions potions;
   private final Cooldowns cooldowns;
   private final Notifications notifications;
   private final ArmorHud armorHud;
   private final Information information;
   private final StaffList staffList;
   private final ArrayListHud arrayListHud;
   private final ImageHud imageHud;
   private final GifHud gifHud;
   private final CustomHotbar customHotbar;
   private final InventoryHud inventoryHud;
   private boolean targetHudMenuOpen;
   private float targetHudMenuX;
   private float targetHudMenuY;
   private InterfaceProcessing hudContextElement;
   private InterfaceProcessing pendingHudContextElement;
   private float pendingTargetHudMenuX;
   private float pendingTargetHudMenuY;
   private final AnimationUtils targetHudMenuAnimation = new AnimationUtils(0.0F, 12.5F, Easings.CUBIC_OUT);
   private final AnimationUtils waterMarkFpsBgAnimation = new AnimationUtils(1.0F, 15.0F, Easings.CUBIC_OUT);
   private final AnimationUtils waterMarkFpsCircleAnimation = new AnimationUtils(1.0F, 8.2F, Easings.BACK_OUT);
   private final AnimationUtils waterMarkMsBgAnimation = new AnimationUtils(1.0F, 15.0F, Easings.CUBIC_OUT);
   private final AnimationUtils waterMarkMsCircleAnimation = new AnimationUtils(1.0F, 8.2F, Easings.BACK_OUT);
   private static final String HUD_HINT_TEXT = "RMB - on an element to open settings";
   private final ListSetting hudModules = new ListSetting(
      "Elements",
      new BooleanSetting("Watermark", false),
      new BooleanSetting("Array List", false),
      new BooleanSetting("Keybinds", false),
      new BooleanSetting("Server Binds", false),
      new BooleanSetting("Potions", false),
      new BooleanSetting("Cooldowns", false),
      new BooleanSetting("Armor", false),
      new BooleanSetting("Notifications", false),
      new BooleanSetting("Staff", false),
      new BooleanSetting("Information", false),
      new BooleanSetting("Swettie Fox", false),
      new BooleanSetting("Tung Tung Sahur", false),
      new BooleanSetting("Custom Hotbar", false),
      new BooleanSetting("Inventory", false)
   );

   public Interface() {
      super("HUD", "Client HUD", Module.ModuleCategory.HUD);
      this.waterMark = new WaterMark(
         polar.draggable(
            WatermarkModule.INSTANCE, WatermarkModule.INSTANCE.getDragName(), WatermarkModule.INSTANCE.getDragX(), WatermarkModule.INSTANCE.getDragY()
         )
      );
      this.keyBinds = new KeyBinds(
         polar.draggable(KeybindsModule.INSTANCE, KeybindsModule.INSTANCE.getDragName(), KeybindsModule.INSTANCE.getDragX(), KeybindsModule.INSTANCE.getDragY())
      );
      this.helperBinds = new HelperBinds(
         polar.draggable(
            ServerBindsModule.INSTANCE, ServerBindsModule.INSTANCE.getDragName(), ServerBindsModule.INSTANCE.getDragX(), ServerBindsModule.INSTANCE.getDragY()
         )
      );
      this.potions = new Potions(
         polar.draggable(PotionsModule.INSTANCE, PotionsModule.INSTANCE.getDragName(), PotionsModule.INSTANCE.getDragX(), PotionsModule.INSTANCE.getDragY())
      );
      this.cooldowns = new Cooldowns(
         polar.draggable(
            CooldownsModule.INSTANCE, CooldownsModule.INSTANCE.getDragName(), CooldownsModule.INSTANCE.getDragX(), CooldownsModule.INSTANCE.getDragY()
         )
      );
      this.staffList = new StaffList(
         polar.draggable(StaffModule.INSTANCE, StaffModule.INSTANCE.getDragName(), StaffModule.INSTANCE.getDragX(), StaffModule.INSTANCE.getDragY())
      );
      this.information = new Information(
         polar.draggable(
            InformationModule.INSTANCE, InformationModule.INSTANCE.getDragName(), InformationModule.INSTANCE.getDragX(), InformationModule.INSTANCE.getDragY()
         )
      );
      this.notifications = new Notifications(
         polar.draggable(
            NotificationsModule.INSTANCE,
            NotificationsModule.INSTANCE.getDragName(),
            NotificationsModule.INSTANCE.getDragX(),
            NotificationsModule.INSTANCE.getDragY()
         )
      );
      this.armorHud = new ArmorHud(
         polar.draggable(ArmorModule.INSTANCE, ArmorModule.INSTANCE.getDragName(), ArmorModule.INSTANCE.getDragX(), ArmorModule.INSTANCE.getDragY())
      );
      this.arrayListHud = new ArrayListHud(
         polar.draggable(
            ArrayListModule.INSTANCE, ArrayListModule.INSTANCE.getDragName(), ArrayListModule.INSTANCE.getDragX(), ArrayListModule.INSTANCE.getDragY()
         )
      );
      this.imageHud = new ImageHud(
         polar.draggable(
            SwettieFoxModule.INSTANCE, SwettieFoxModule.INSTANCE.getDragName(), SwettieFoxModule.INSTANCE.getDragX(), SwettieFoxModule.INSTANCE.getDragY()
         ),
         () -> SwettieFoxModule.INSTANCE.getImageSize()
      );
      this.gifHud = new GifHud(
         polar.draggable(
            TungTungSahurModule.INSTANCE,
            TungTungSahurModule.INSTANCE.getDragName(),
            TungTungSahurModule.INSTANCE.getDragX(),
            TungTungSahurModule.INSTANCE.getDragY()
         ),
         () -> TungTungSahurModule.INSTANCE.getImageSize()
      );
      this.customHotbar = new CustomHotbar(
         polar.draggable(
            CustomHotbarModule.INSTANCE,
            CustomHotbarModule.INSTANCE.getDragName(),
            CustomHotbarModule.INSTANCE.getDragX(),
            CustomHotbarModule.INSTANCE.getDragY()
         )
      );
      this.inventoryHud = new InventoryHud(
         polar.draggable(
            InventoryModule.INSTANCE, InventoryModule.INSTANCE.getDragName(), InventoryModule.INSTANCE.getDragX(), InventoryModule.INSTANCE.getDragY()
         )
      );
      this.addSettings(this.hudModules);
   }

   public void forceEnable() {
      if (!this.isEnable()) {
         this.setEnable(true);

         try {
            EventInvoker.register(this);
         } catch (Throwable var2) {
         }

         this.syncHudModules();
      }
   }

   public void syncHudModules() {
      this.setHudElement("Watermark", WatermarkModule.INSTANCE.isEnable());
      this.setHudElement("Array List", ArrayListModule.INSTANCE.isEnable());
      this.setHudElement("Keybinds", KeybindsModule.INSTANCE.isEnable());
      this.setHudElement("Server Binds", ServerBindsModule.INSTANCE.isEnable());
      this.setHudElement("Potions", PotionsModule.INSTANCE.isEnable());
      this.setHudElement("Cooldowns", CooldownsModule.INSTANCE.isEnable());
      this.setHudElement("Armor", ArmorModule.INSTANCE.isEnable());
      this.setHudElement("Notifications", NotificationsModule.INSTANCE.isEnable());
      this.setHudElement("Staff", StaffModule.INSTANCE.isEnable());
      this.setHudElement("Information", InformationModule.INSTANCE.isEnable());
      this.setHudElement("Swettie Fox", SwettieFoxModule.INSTANCE.isEnable());
      this.setHudElement("Tung Tung Sahur", TungTungSahurModule.INSTANCE.isEnable());
      this.setHudElement("Custom Hotbar", CustomHotbarModule.INSTANCE.isEnable());
      this.setHudElement("Inventory", InventoryModule.INSTANCE.isEnable());
   }

   public void setHudElement(String key, boolean state) {
      try {
         for (BooleanSetting setting : this.hudModules.getSettings()) {
            if (key.equals(setting.name())) {
               setting.setState(state);
               return;
            }
         }
      } catch (Throwable var5) {
      }
   }

   private Font issue(int var1) {
      return Fonts.getFont("suisse", var1);
   }

   private int fadeColorSafe(int var1, float var2, int var3) {
      int var4 = ColorUtils.applyAlpha(var1, var2);
      int var5 = ColorUtils.getAlpha(var4);
      return var5 == 0 && var2 > 0.001F ? ColorUtils.setAlphaColor(var4, var3) : var4;
   }

   private int fadeTextAlphaSafe(float var1, int var2, int var3) {
      int var4 = class_3532.method_15340((int)(var2 * var1), 0, var2);
      return var4 == 0 && var1 > 0.001F ? var3 : var4;
   }

   private int getThemeColor() {
      return !polar.INSTANCE.themeStorage.getThemes().getTheme().getName().equals("Rainbow")
         ? polar.INSTANCE.themeStorage.getThemes().getTheme().color[0]
         : ColorUtils.getThemeColor();
   }

   private boolean isHudElementHovered(InterfaceProcessing var1, double var2, double var4) {
      float var6 = var1.draggable.getWidth();
      float var7 = var1.draggable.getHeight();
      return !(var6 <= 1.0F) && !(var7 <= 1.0F) ? HoveringUtils.isHovered(var2, var4, var1.draggable.getX(), var1.draggable.getY(), var6, var7) : false;
   }

   private boolean isHudElementEnabled(InterfaceProcessing var1) {
      return var1 != null
         && var1.draggable.getModule() != null
         && var1.draggable.getModule().isEnable()
         && var1.draggable.getWidth() > 1.0F
         && var1.draggable.getHeight() > 1.0F;
   }

   private InterfaceProcessing getHoveredHudElement(double var1, double var3) {
      if (this.isHudElementEnabled(this.waterMark) && this.isHudElementHovered(this.waterMark, var1, var3)) {
         return this.waterMark;
      } else if (this.isHudElementEnabled(this.keyBinds) && this.isHudElementHovered(this.keyBinds, var1, var3)) {
         return this.keyBinds;
      } else if (this.isHudElementEnabled(this.helperBinds) && this.isHudElementHovered(this.helperBinds, var1, var3)) {
         return this.helperBinds;
      } else if (this.isHudElementEnabled(this.potions) && this.isHudElementHovered(this.potions, var1, var3)) {
         return this.potions;
      } else if (this.isHudElementEnabled(this.cooldowns) && this.isHudElementHovered(this.cooldowns, var1, var3)) {
         return this.cooldowns;
      } else if (this.isHudElementEnabled(this.armorHud) && this.isHudElementHovered(this.armorHud, var1, var3)) {
         return this.armorHud;
      } else if (this.isHudElementEnabled(this.information) && this.isHudElementHovered(this.information, var1, var3)) {
         return this.information;
      } else if (this.isHudElementEnabled(this.staffList) && this.isHudElementHovered(this.staffList, var1, var3)) {
         return this.staffList;
      } else if (this.isHudElementEnabled(this.arrayListHud) && this.isHudElementHovered(this.arrayListHud, var1, var3)) {
         return this.arrayListHud;
      } else if (this.isHudElementEnabled(this.customHotbar) && this.isHudElementHovered(this.customHotbar, var1, var3)) {
         return this.customHotbar;
      } else if (this.isHudElementEnabled(this.inventoryHud) && this.isHudElementHovered(this.inventoryHud, var1, var3)) {
         return this.inventoryHud;
      } else {
         return this.isHudElementEnabled(this.notifications) && this.isHudElementHovered(this.notifications, var1, var3) ? this.notifications : null;
      }
   }

   private float getTargetHudMenuWidth() {
      return 100.0F;
   }

   private boolean hasHudContextSettings(InterfaceProcessing var1) {
      return var1 == this.waterMark || var1 == this.information;
   }

   private float getMenuHeightForElement(InterfaceProcessing var1) {
      if (var1 == this.waterMark) {
         return 30.0F;
      } else {
         return var1 == this.information ? 24.0F : 0.0F;
      }
   }

   private float getTargetHudMenuHeight() {
      return this.getMenuHeightForElement(this.hudContextElement);
   }

   private void clampTargetHudMenuToWindow(float var1, float var2) {
      if (mc != null && mc.method_22683() != null) {
         float var3 = Math.max(2.0F, mc.method_22683().method_4486() - var1 - 2.0F);
         float var4 = Math.max(2.0F, mc.method_22683().method_4502() - var2 - 2.0F);
         this.targetHudMenuX = class_3532.method_15363(this.targetHudMenuX, 2.0F, var3);
         this.targetHudMenuY = class_3532.method_15363(this.targetHudMenuY, 2.0F, var4);
      }
   }

   public boolean handleHudContextClick(double var1, double var3, int var5) {
      InterfaceProcessing var6 = this.getHoveredHudElement(var1, var3);
      if (var5 == 1 && var6 != null && this.hasHudContextSettings(var6)) {
         if (this.targetHudMenuOpen && this.hudContextElement == var6) {
            this.targetHudMenuOpen = false;
            this.pendingHudContextElement = null;
         } else if (this.targetHudMenuOpen && this.hudContextElement != null && this.hudContextElement != var6) {
            this.pendingHudContextElement = var6;
            float var25 = this.getTargetHudMenuWidth();
            float var27 = this.getMenuHeightForElement(var6);
            this.pendingTargetHudMenuX = var6.draggable.getX() + var6.draggable.getWidth() + 4.0F;
            this.pendingTargetHudMenuY = var6.draggable.getY() + 1.5F;
            float var28 = this.targetHudMenuX;
            float var29 = this.targetHudMenuY;
            this.targetHudMenuX = this.pendingTargetHudMenuX;
            this.targetHudMenuY = this.pendingTargetHudMenuY;
            this.clampTargetHudMenuToWindow(var25, var27);
            this.pendingTargetHudMenuX = this.targetHudMenuX;
            this.pendingTargetHudMenuY = this.targetHudMenuY;
            this.targetHudMenuX = var28;
            this.targetHudMenuY = var29;
            this.targetHudMenuOpen = false;
         } else {
            this.hudContextElement = var6;
            this.pendingHudContextElement = null;
            this.targetHudMenuOpen = true;
            float var24 = this.getTargetHudMenuWidth();
            float var26 = this.getTargetHudMenuHeight();
            this.targetHudMenuX = var6.draggable.getX() + var6.draggable.getWidth() + 4.0F;
            this.targetHudMenuY = var6.draggable.getY() + 1.5F;
            this.clampTargetHudMenuToWindow(var24, var26);
         }

         return true;
      } else if (this.targetHudMenuOpen && this.hudContextElement != null) {
         float var7 = this.getTargetHudMenuWidth();
         float var8 = this.getTargetHudMenuHeight();
         this.clampTargetHudMenuToWindow(var7, var8);
         float var10 = this.targetHudMenuX + 5.0F;
         boolean var14 = this.hudContextElement == this.information;
         boolean var16 = HoveringUtils.isHovered(var1, var3, this.targetHudMenuX, this.targetHudMenuY, var7, var8);
         if (var5 == 0 && !var16 && var6 == this.hudContextElement) {
            this.targetHudMenuOpen = false;
            this.pendingHudContextElement = null;
            return false;
         }

         if (this.hudContextElement == this.waterMark) {
            float var30 = this.targetHudMenuY + 4.5F;
            float var32 = this.targetHudMenuX + var7 - 21.0F;
            boolean var34 = HoveringUtils.isHovered(var1, var3, var32, var30, 16.0, 9.0);
            boolean var36 = HoveringUtils.isHovered(var1, var3, var32, var30 + 10.0F, 16.0, 9.0);
            if (var5 == 0 && var34) {
               this.waterMark.setShowFps(!this.waterMark.isShowFps());
               return true;
            }

            if (var5 == 0 && var36) {
               this.waterMark.setShowMs(!this.waterMark.isShowMs());
               return true;
            }
         } else if (var14) {
            float var31 = this.targetHudMenuY + 4.5F;
            float var33 = this.targetHudMenuX + 5.0F;
            float var35 = var7 - 10.0F;
            float var37 = 10.0F;
            boolean var38 = HoveringUtils.isHovered(var1, var3, var33, var31, var35, var37);
            if (var5 == 0 && var38) {
               this.information.handleCopyClick();
               this.targetHudMenuOpen = false;
               return true;
            }
         }

         if (var5 == 0 || var5 == 1) {
            if (var16) {
               return true;
            }

            if (var6 != this.hudContextElement) {
               this.targetHudMenuOpen = false;
               this.pendingHudContextElement = null;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void renderHudContextMenu(class_332 var1, int var2, int var3) {
      if (this.hudContextElement != null && !this.isHudElementEnabled(this.hudContextElement)) {
         this.targetHudMenuOpen = false;
         this.hudContextElement = null;
         this.pendingHudContextElement = null;
      }

      this.targetHudMenuAnimation.update(this.targetHudMenuOpen ? 1.0F : 0.0F);
      float var4 = class_3532.method_15363(this.targetHudMenuAnimation.getValue(), 0.0F, 1.0F);
      if (!this.targetHudMenuOpen && var4 <= 0.01F) {
         if (this.pendingHudContextElement != null) {
            this.hudContextElement = this.pendingHudContextElement;
            this.pendingHudContextElement = null;
            this.targetHudMenuX = this.pendingTargetHudMenuX;
            this.targetHudMenuY = this.pendingTargetHudMenuY;
            this.targetHudMenuOpen = true;
         } else {
            this.hudContextElement = null;
         }
      }

      if ((this.targetHudMenuOpen || !(var4 <= 0.01F) || this.hudContextElement != null) && this.hudContextElement != null) {
         boolean var6 = this.hudContextElement == this.waterMark;
         boolean var7 = this.hudContextElement == this.information;
         float var8 = this.getTargetHudMenuWidth();
         float var9 = this.getTargetHudMenuHeight();
         this.clampTargetHudMenuToWindow(var8, var9);
         float var10 = this.targetHudMenuX;
         float var11 = this.targetHudMenuY;
         int var12 = this.getThemeColor();
         float var13 = class_3532.method_15363((var4 - 0.06F) / 0.94F, 0.0F, 1.0F);
         int var14 = this.fadeTextAlphaSafe(var13, 255, 2);
         class_4587 var15 = var1.method_51448();
         var15.method_22903();
         RenderUtils.drawDefaultHudPanel(
            var15,
            var10,
            var11,
            var8,
            var9,
            5.0F,
            5.0F,
            ColorUtils.applyAlpha(ColorUtils.rgba(50, 50, 50, 255), var4),
            ColorUtils.applyAlpha(ColorUtils.darken(var12, 0.15F), var4),
            ColorUtils.applyAlpha(ColorUtils.darken(var12, 0.05F), var4)
         );
         if (var13 <= 0.02F) {
            var15.method_22909();
         } else {
            if (var6) {
               float var43 = var10 + var8 - 21.0F;
               float var45 = var11 + 3.5F;
               float var47 = var10 + 5.0F;
               this.drawWaterMarkToggle(
                  var15,
                  "Show FPS",
                  var47,
                  var43,
                  var45,
                  this.waterMark.isShowFps(),
                  this.waterMarkFpsBgAnimation,
                  this.waterMarkFpsCircleAnimation,
                  var12,
                  var13,
                  var14
               );
               this.drawWaterMarkToggle(
                  var15,
                  "Show Ping",
                  var47,
                  var43,
                  var45 + 10.0F,
                  this.waterMark.isShowMs(),
                  this.waterMarkMsBgAnimation,
                  this.waterMarkMsCircleAnimation,
                  var12,
                  var13,
                  var14
               );
            } else if (var7) {
               float var44 = var10 + 5.0F;
               float var46 = var11 + 4.5F;
               float var48 = var8 - 10.0F;
               float var49 = 10.0F;
               double var50 = mc.field_1729.method_1603() / mc.method_22683().method_4495();
               double var51 = mc.field_1729.method_1604() / mc.method_22683().method_4495();
               boolean var52 = HoveringUtils.isHovered(var50, var51, var44, var46, var48, var49);
               int var53 = var52 ? this.fadeColorSafe(var12, var13, 2) : ColorUtils.applyAlpha(ColorUtils.rgba(70, 70, 70, 255), var13);
               RenderUtils.drawRoundedRect(var15, var44, var46, var48, var49, 1.5F, var53);
               String var54 = "Copy coordinates.";
               float var55 = var44 + (var48 - this.issue(12).getWidth(var54)) * 0.5F;
               this.issue(12).draw(var15, var54, var55, var46 + 3.8F, ColorUtils.rgba(255, 255, 255, var14));
            }

            var15.method_22909();
         }
      }
   }

   private void renderHudElement(InterfaceProcessing var1, EventRender.Default var2) {
      long var3 = PERF_DEBUG ? System.nanoTime() : 0L;
      var1.draggable.beginRenderTilt(var2.getContext().method_51448());

      try {
         var1.onRender(var2);
      } finally {
         var1.draggable.endRenderTilt(var2.getContext().method_51448());
         if (PERF_DEBUG) {
            long var8 = System.nanoTime() - var3;
            if (var8 >= SLOW_HUD_ELEMENT_NANOS) {
               this.logSlowHudElement(var1, var8);
            }
         }
      }
   }

   private void logSlowHudElement(InterfaceProcessing var1, long var2) {
      String var4 = var1.getClass().getSimpleName();
      long var5 = System.nanoTime();
      Long var7 = PERF_WARNINGS.get(var4);
      if (var7 == null || var5 - var7 >= PERF_WARN_COOLDOWN_NANOS) {
         PERF_WARNINGS.put(var4, var5);
         System.out.println(String.format(Locale.ROOT, "[PerfDebug] Slow HUD element: Interface -> %s took %.2f ms", var4, var2 / 1000000.0));
      }
   }

   private void drawWaterMarkToggle(
      class_4587 var1,
      String var2,
      float var3,
      float var4,
      float var5,
      boolean var6,
      AnimationUtils var7,
      AnimationUtils var8,
      int var9,
      float var10,
      int var11
   ) {
      this.issue(12).draw(var1, var2, var3, var5 + 3.0F, ColorUtils.rgba(255, 255, 255, var11));
      var7.update(var6 ? 1.0F : 0.0F);
      var8.update(var6 ? 1.0F : 0.0F);
      float var12 = var7.getValue();
      float var13 = var8.getValue();
      int var14 = ColorUtils.darken(var9, 0.05F);
      int var15 = ColorUtils.interpolateColor(var14, var9, var12);
      RenderUtils.drawGradientRect(
         var1, var4, var5, 16.0F, 9.0F, 3.0F, this.fadeColorSafe(var15, var10, 2), this.fadeColorSafe(ColorUtils.darken(var15, 0.65F), var10, 2)
      );
      float var16 = var4 + 4.5F + var13 * 6.2F;
      RenderUtils.drawRoundCircle(var1, var16 + 0.5F, var5 + 4.5F, 6.85F, ColorUtils.rgba(255, 255, 255, var11));
   }

   public Map<String, InterfaceProcessing> getConfigurableHudElements() {
      LinkedHashMap var1 = new LinkedHashMap();
      var1.put("waterMark", this.waterMark);
      var1.put("keyBinds", this.keyBinds);
      var1.put("helperBinds", this.helperBinds);
      var1.put("potions", this.potions);
      var1.put("cooldowns", this.cooldowns);
      var1.put("armorHud", this.armorHud);
      var1.put("notifications", this.notifications);
      var1.put("information", this.information);
      var1.put("staffList", this.staffList);
      var1.put("arrayList", this.arrayListHud);
      var1.put("customHotbar", this.customHotbar);
      var1.put("inventoryHud", this.inventoryHud);
      return var1;
   }

   @EventLink(priority = -200)
   public void onEvent(EventRender.Default var1) {
      boolean var2 = WatermarkModule.INSTANCE.isEnable();
      boolean var3 = KeybindsModule.INSTANCE.isEnable();
      boolean var4 = ServerBindsModule.INSTANCE.isEnable();
      boolean var5 = PotionsModule.INSTANCE.isEnable();
      boolean var6 = CooldownsModule.INSTANCE.isEnable();
      boolean var7 = ArmorModule.INSTANCE.isEnable();
      boolean var8 = InformationModule.INSTANCE.isEnable();
      boolean var9 = StaffModule.INSTANCE.isEnable();
      boolean var10 = NotificationsModule.INSTANCE.isEnable();
      boolean var13 = SwettieFoxModule.INSTANCE.isEnable();
      boolean var14 = TungTungSahurModule.INSTANCE.isEnable();
      boolean var15 = ArrayListModule.INSTANCE.isEnable();
      boolean customHotbarOn = CustomHotbarModule.INSTANCE.isEnable();
      boolean inventoryOn = InventoryModule.INSTANCE.isEnable();
      if (mc != null && mc.method_22683() != null && mc.field_1755 instanceof class_408) {
         Font var16 = this.issue(18);
         float var17 = mc.method_22683().method_4486() * 0.5F - var16.getWidth("RMB - on an element to open settings") * 0.5F;
         var16.draw(var1.getContext().method_51448(), "RMB - on an element to open settings", var17, 40.0F, -1);
      }

      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);

      try {
         if (var15) {
            this.renderHudElement(this.arrayListHud, var1);
         }

         if (var2) {
            this.renderHudElement(this.waterMark, var1);
         }

         if (var3) {
            this.renderHudElement(this.keyBinds, var1);
         }

         if (var4) {
            this.renderHudElement(this.helperBinds, var1);
         }

         if (var5) {
            this.renderHudElement(this.potions, var1);
         }

         if (var6) {
            this.renderHudElement(this.cooldowns, var1);
         }

         if (var7) {
            this.renderHudElement(this.armorHud, var1);
         }

         if (var8) {
            this.renderHudElement(this.information, var1);
         }

         if (var9) {
            this.renderHudElement(this.staffList, var1);
         }

         if (var10) {
            this.renderHudElement(this.notifications, var1);
         }

         if (var13) {
            this.renderHudElement(this.imageHud, var1);
         }

         if (var14) {
            this.renderHudElement(this.gifHud, var1);
         }

         if (customHotbarOn) {
            this.renderHudElement(this.customHotbar, var1);
         }

         if (inventoryOn) {
            this.renderHudElement(this.inventoryHud, var1);
         }
      } finally {
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
      }

      if (!(mc.field_1755 instanceof class_408)) {
         this.targetHudMenuOpen = false;
         this.pendingHudContextElement = null;
      }
   }
}
