package polar.ru.api.storages.implement.helpertstorages;

import polar.ru.api.QClient;
import polar.ru.api.utils.color.ColorUtils;

public class Theme implements QClient {
   private String name;
   public int[] color;

   public Theme(String name, int... color) {
      this.name = name;
      this.color = color;
   }

   public int getColor(int index) {
      return this.name.equals("Rainbow") ? ColorUtils.rainbow(10, index, 0.6F, 1.0F, 1.0F) : this.color[0];
   }

   public String getName() {
      return this.name;
   }

   public int[] getColor() {
      return this.color;
   }

   public void setName(String name) {
      this.name = name;
   }

   public void setColor(int[] color) {
      this.color = color;
   }
}
