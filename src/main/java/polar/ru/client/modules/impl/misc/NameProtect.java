package polar.ru.client.modules.impl.misc;

import net.minecraft.class_2561;
import polar.ru.polar;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;

public final class NameProtect extends Module {
   public static final NameProtect INSTANCE = new NameProtect();
   private static final String PROTECTED_NAME = "Lumenium Client";
   private final BooleanSetting hideFriends = new BooleanSetting("Hide Friends", false);

   private NameProtect() {
      super("NameProtect", "Protects player names", Module.ModuleCategory.MISC);
      this.addSettings(this.hideFriends);
   }

   public static String getCustomName() {
      if (INSTANCE.isEnable()) {
         return "Lumenium Client";
      } else {
         return mc != null && mc.field_1724 != null ? mc.field_1724.method_5820() : "";
      }
   }

   public static String getCustomName(String originalName) {
      return INSTANCE.patch(originalName);
   }

   public String patch(String originalName) {
      if (originalName != null && this.isEnable() && mc != null && mc.field_1724 != null) {
         String localName = mc.field_1724.method_5820();
         if (this.contains(originalName, localName)) {
            return originalName.replace(localName, "Lumenium Client");
         }

         if (this.hideFriends.isState() && polar.INSTANCE != null && polar.INSTANCE.friendStorage != null) {
            for (String friend : polar.INSTANCE.friendStorage.getFriends()) {
               if (this.contains(originalName, friend)) {
                  return originalName.replace(friend, "Lumenium Client");
               }
            }
         }

         return originalName;
      } else {
         return originalName;
      }
   }

   public String patchIncomingText(String text) {
      return this.patch(text);
   }

   public class_2561 patchText(class_2561 text) {
      if (text == null) {
         return null;
      }

      String patched = this.patch(text.getString());
      return (class_2561)(patched.equals(text.getString()) ? text : class_2561.method_43470(patched).method_10862(text.method_10866()));
   }

   public boolean shouldHideGrief() {
      return false;
   }

   private boolean contains(String text, String name) {
      return name != null && !name.isEmpty() && text.contains(name);
   }
}
