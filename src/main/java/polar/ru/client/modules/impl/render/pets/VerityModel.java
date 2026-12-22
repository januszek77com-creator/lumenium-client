package polar.ru.client.modules.impl.render.pets;

import net.minecraft.class_1921;
import net.minecraft.class_3532;
import net.minecraft.class_3879;
import net.minecraft.class_5603;
import net.minecraft.class_5606;
import net.minecraft.class_5607;
import net.minecraft.class_5609;
import net.minecraft.class_5610;
import net.minecraft.class_630;

public final class VerityModel extends class_3879 {
   private final class_630 head;
   private final class_630 body;
   private final class_630 legFrontLeft;
   private final class_630 legFrontRight;
   private final class_630 legBackLeft;
   private final class_630 legBackRight;
   private final class_630 earLeft;
   private final class_630 earRight;
   private final class_630 tail;

   public VerityModel(class_630 var1) {
      super(var1, class_1921::method_23578);
      this.body = var1.method_32086("body");
      this.head = var1.method_32086("head");
      this.earLeft = var1.method_32086("ear_left");
      this.earRight = var1.method_32086("ear_right");
      this.legFrontLeft = var1.method_32086("leg_front_left");
      this.legFrontRight = var1.method_32086("leg_front_right");
      this.legBackLeft = var1.method_32086("leg_back_left");
      this.legBackRight = var1.method_32086("leg_back_right");
      this.tail = var1.method_32086("tail");
   }

   public static class_5607 getTexturedModelData() {
      class_5609 var0 = new class_5609();
      class_5610 var1 = var0.method_32111();
      var1.method_32117(
         "body",
         class_5606.method_32108().method_32101(0, 0).method_32097(-6.0F, -12.0F, -9.0F, 12.0F, 12.0F, 18.0F),
         class_5603.method_32090(0.0F, 22.0F, 0.0F)
      );
      var1.method_32117(
         "head", class_5606.method_32108().method_32101(0, 42).method_32097(-4.5F, -9.0F, -8.0F, 9.0F, 9.0F, 8.0F), class_5603.method_32090(0.0F, 19.0F, -8.0F)
      );
      var1.method_32117(
         "ear_left",
         class_5606.method_32108().method_32101(14, 26).method_32097(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F),
         class_5603.method_32090(-3.0F, 11.0F, -1.0F)
      );
      var1.method_32117(
         "ear_right",
         class_5606.method_32108().method_32101(20, 26).method_32097(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F),
         class_5603.method_32090(3.0F, 11.0F, -1.0F)
      );
      var1.method_32117(
         "leg_front_left",
         class_5606.method_32108().method_32101(0, 26).method_32097(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
         class_5603.method_32090(-3.5F, 12.0F, -6.0F)
      );
      var1.method_32117(
         "leg_front_right",
         class_5606.method_32108().method_32101(12, 26).method_32097(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
         class_5603.method_32090(3.5F, 12.0F, -6.0F)
      );
      var1.method_32117(
         "leg_back_left",
         class_5606.method_32108().method_32101(0, 26).method_32097(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
         class_5603.method_32090(-3.5F, 12.0F, 6.0F)
      );
      var1.method_32117(
         "leg_back_right",
         class_5606.method_32108().method_32101(12, 26).method_32097(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
         class_5603.method_32090(3.5F, 12.0F, 6.0F)
      );
      var1.method_32117(
         "tail", class_5606.method_32108().method_32101(30, 26).method_32097(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 2.0F), class_5603.method_32090(0.0F, 13.0F, 9.0F)
      );
      return class_5607.method_32110(var0, 64, 64);
   }

   public void setAngles(float var1, float var2, float var3, float var4, float var5) {
      float var6 = var1 * 0.6662F;
      float var7 = Math.min(1.35F, var2 * 1.6F);
      this.legFrontLeft.field_3654 = class_3532.method_15362(var6) * 1.1F * var7;
      this.legFrontRight.field_3654 = class_3532.method_15362(var6 + (float) Math.PI) * 1.1F * var7;
      this.legBackLeft.field_3654 = class_3532.method_15362(var6 + 0.3F) * 1.1F * var7;
      this.legBackRight.field_3654 = class_3532.method_15362(var6 + (float) Math.PI + 0.3F) * 1.1F * var7;
      this.head.field_3675 = var3 * 0.008726646F;
      this.head.field_3654 = var4 * (float) (Math.PI / 180.0) + (float)Math.sin(var5 * 0.067F) * 0.05F;
      this.earLeft.field_3654 = -0.15F + (float)Math.sin(var5 * 0.11F) * 0.06F;
      this.earRight.field_3654 = -0.15F - (float)Math.sin(var5 * 0.11F) * 0.06F;
      this.tail.field_3654 = -0.7F + (float)Math.sin(var5 * 0.09F) * 0.25F;
      this.tail.field_3675 = (float)Math.sin(var5 * 0.07F) * 0.2F;
      float var8 = var2 > 0.02F ? (float)Math.abs(Math.cos(var6)) * 0.06F * var2 : (float)Math.sin(var5 * 0.1F) * 0.012F;
      this.body.field_3654 = var8;
      this.head.field_3654 += var8 * 0.4F;
   }
}
