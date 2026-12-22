package polar.ru.api.utils.input;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.lwjgl.glfw.GLFW;
import polar.ru.api.QClient;
import polar.ru.api.events.implement.EventBinding;
import polar.ru.api.storages.implement.helpertstorages.enumvar.ModuleClass;
import polar.ru.api.utils.client.ClientSoundPlayer;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.impl.misc.SelfDestruct;
import polar.ru.client.ui.AltManagerScreen;
import polar.ru.client.ui.MenuPanel;

public final class KeyBoardUtils implements QClient {
   public static final int MOUSE_BUTTON_OFFSET = 1000;

   public static void call(int var0, int var1) {
      if (!SelfDestruct.isActive() && var0 > -1 && var1 == 1) {
         if (var0 == 344) {
            ClientSoundPlayer.playSound("opengui.wav", 0.6, 1.0F);
            mc.method_1507(new MenuPanel());
         }

         if (var0 == 346) {
            ClientSoundPlayer.playSound("opengui.wav", 0.6, 1.0F);
            mc.method_1507(new AltManagerScreen(null));
         }

         if (ModuleClass.searchHelper.isEnable() && var0 == ModuleClass.searchHelper.bind.getKey()) {
            ModuleClass.searchHelper.onBindPressed();
         }

         new EventBinding(var0, EventBinding.BindType.KEYBOARD).call();
         ObjectArrayList var6 = ModuleClass.INSTANCE.getObject();
         int var3 = 0;

         for (int var4 = var6.size(); var3 < var4; var3++) {
            Module var5 = (Module)var6.get(var3);
            if (var5.getKey() == var0) {
               var5.toggle();
            }
         }
      }
   }

   public static String getKeyName(int var0) {
      if (var0 == -1) {
         return "None";
      }

      String var1 = GLFW.glfwGetKeyName(var0, 0);
      if (var1 != null) {
         return var1.toUpperCase();
      }

      return switch (var0) {
         case 32 -> "SPACE";
         case 256 -> "ESC";
         case 340 -> "LSHIFT";
         case 341 -> "LCTRL";
         case 344 -> "RSHIFT";
         case 345 -> "RCTRL";
         default -> "KEY" + var0;
      };
   }

   public static void callMouse(int var0, int var1) {
      if (mc.field_1755 == null && var0 >= 0 && var1 == 1) {
         int var2 = 1000 + var0;
         if (ModuleClass.searchHelper.isEnable() && var2 == ModuleClass.searchHelper.bind.getKey()) {
            ModuleClass.searchHelper.onBindPressed();
         }

         new EventBinding(var2, EventBinding.BindType.MOUSE).call();
         ObjectArrayList var3 = ModuleClass.INSTANCE.getObject();
         int var4 = 0;

         for (int var5 = var3.size(); var4 < var5; var4++) {
            Module var6 = (Module)var3.get(var4);
            if (var6.getKey() == var2) {
               var6.toggle();
            }
         }
      }
   }

   public static boolean isBindHeld(int var0) {
      if (var0 == -1) {
         return false;
      } else {
         long var1 = mc.method_22683().method_4490();
         if (var0 >= 1000) {
            int var3 = var0 - 1000;
            return GLFW.glfwGetMouseButton(var1, var3) == 1;
         } else {
            return GLFW.glfwGetKey(var1, var0) == 1;
         }
      }
   }

   public static boolean isBindPressed(int var0) {
      return isBindHeld(var0);
   }

   public static String getBindName(int var0) {
      if (var0 == -1) {
         return "n/a";
      }

      if (var0 >= 1000) {
         int var2 = var0 - 1000;

         return switch (var2) {
            case 0 -> "LMB";
            case 1 -> "RMB";
            case 2 -> "MMB";
            case 3 -> "MOUSE4";
            case 4 -> "MOUSE5";
            default -> "MOUSE" + (var2 + 1);
         };
      } else {
         if (var0 >= 65 && var0 <= 90) {
            return String.valueOf((char)(65 + (var0 - 65)));
         }

         if (var0 >= 48 && var0 <= 57) {
            return String.valueOf((char)(48 + (var0 - 48)));
         }

         String var1 = switch (var0) {
            case 39 -> "'";
            case 44 -> ",";
            case 45 -> "-";
            case 46 -> ".";
            case 47 -> "/";
            case 59 -> ";";
            case 61 -> "=";
            case 91 -> "[";
            case 92 -> "\\";
            case 93 -> "]";
            case 96 -> "`";
            default -> null;
         };
         if (var1 != null) {
            return var1;
         }

         return switch (var0) {
            case 32 -> "SPACE";
            case 256 -> "ESC";
            case 257 -> "ENTER";
            case 258 -> "TAB";
            case 259 -> "BACKSPACE";
            case 260 -> "INSERT";
            case 261 -> "DELETE";
            case 262 -> "RIGHT";
            case 263 -> "LEFT";
            case 264 -> "DOWN";
            case 265 -> "UP";
            case 266 -> "PAGEUP";
            case 267 -> "PAGEDOWN";
            case 268 -> "HOME";
            case 269 -> "END";
            case 280 -> "CAPS";
            case 290 -> "F1";
            case 291 -> "F2";
            case 292 -> "F3";
            case 293 -> "F4";
            case 294 -> "F5";
            case 295 -> "F6";
            case 296 -> "F7";
            case 297 -> "F8";
            case 298 -> "F9";
            case 299 -> "F10";
            case 300 -> "F11";
            case 301 -> "F12";
            case 320 -> "NUM0";
            case 321 -> "NUM1";
            case 322 -> "NUM2";
            case 323 -> "NUM3";
            case 324 -> "NUM4";
            case 325 -> "NUM5";
            case 326 -> "NUM6";
            case 327 -> "NUM7";
            case 328 -> "NUM8";
            case 329 -> "NUM9";
            case 330 -> "NUM.";
            case 331 -> "NUM/";
            case 332 -> "NUM*";
            case 333 -> "NUM-";
            case 334 -> "NUM+";
            case 335 -> "NUMENTER";
            case 340 -> "LSHIFT";
            case 341 -> "LCTRL";
            case 342 -> "LALT";
            case 344 -> "RSHIFT";
            case 345 -> "RCTRL";
            case 346 -> "RALT";
            default -> "KEY" + var0;
         };
      }
   }

   public static boolean isMouseButton(int var0) {
      return var0 >= 1000;
   }

   public static int getMouseButtonFromKey(int var0) {
      return isMouseButton(var0) ? var0 - 1000 : -1;
   }

   public static int createMouseBind(int var0) {
      return 1000 + var0;
   }

   private KeyBoardUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
