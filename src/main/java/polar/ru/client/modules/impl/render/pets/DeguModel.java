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

public final class DeguModel extends class_3879 {
   private final class_630 backLeftLeg;
   private final class_630 backRightLeg;
   private final class_630 frontLeftLeg;
   private final class_630 frontRightLeg;
   private final class_630 tail;
   private final class_630 tail2;
   private final class_630 head;
   private final class_630 body;

   public DeguModel(class_630 root) {
      super(root, class_1921::method_23580);
      this.head = root.method_32086("head");
      this.body = root.method_32086("body");
      this.tail = root.method_32086("tail");
      this.tail2 = root.method_32086("tail2");
      this.backLeftLeg = root.method_32086("left_hind_leg");
      this.backRightLeg = root.method_32086("right_hind_leg");
      this.frontLeftLeg = root.method_32086("left_front_leg");
      this.frontRightLeg = root.method_32086("right_front_leg");
   }

   public static class_5607 getTexturedModelData() {
      class_5609 modelData = new class_5609();
      class_5610 root = modelData.method_32111();
      root.method_32117(
         "left_hind_leg",
         class_5606.method_32108()
            .method_32101(21, 11)
            .method_32097(-0.65F, 2.0F, 0.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(23, 0)
            .method_32097(-0.65F, 3.0F, -1.0F, 1.0F, 1.0F, 1.0F)
            .method_32101(8, 19)
            .method_32097(-0.5F, -0.4F, -1.5F, 1.0F, 3.0F, 3.0F),
         class_5603.method_32090(2.9F, 20.0F, 2.0F)
      );
      root.method_32117(
         "right_hind_leg",
         class_5606.method_32108()
            .method_32101(0, 18)
            .method_32097(-0.5F, -0.4F, -1.5F, 1.0F, 3.0F, 3.0F)
            .method_32101(0, 12)
            .method_32097(-0.35F, 2.0F, 0.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(4, 24)
            .method_32097(-0.35F, 3.0F, -1.0F, 1.0F, 1.0F, 1.0F),
         class_5603.method_32090(-2.9F, 20.0F, 2.0F)
      );
      root.method_32117(
         "left_front_leg",
         class_5606.method_32108()
            .method_32101(20, 22)
            .method_32097(-0.55F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(12, 12)
            .method_32097(-1.55F, 2.0F, -2.0F, 3.0F, 0.0F, 2.0F),
         class_5603.method_32090(1.8F, 22.0F, -2.0F)
      );
      root.method_32117(
         "right_front_leg",
         class_5606.method_32108()
            .method_32101(22, 5)
            .method_32097(-0.45F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(15, 0)
            .method_32097(-1.45F, 2.0F, -2.0F, 3.0F, 0.0F, 2.0F),
         class_5603.method_32090(-1.8F, 22.0F, -2.0F)
      );
      root.method_32117(
         "tail",
         class_5606.method_32108().method_32101(16, 22).method_32097(-0.5F, 0.1F, 0.0F, 1.0F, 4.0F, 1.0F),
         class_5603.method_32091(0.0F, 20.5F, 4.0F, 0.9F, 0.0F, 0.0F)
      );
      class_5610 tail2 = root.method_32117(
         "tail2", class_5606.method_32108().method_32101(0, 0).method_32097(-0.5F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F), class_5603.method_32090(0.0F, 22.0F, 7.0F)
      );
      tail2.method_32117(
         "tail3", class_5606.method_32108().method_32101(21, 2).method_32097(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F), class_5603.method_32090(0.0F, 4.0F, 0.0F)
      );
      root.method_32117(
         "head",
         class_5606.method_32108()
            .method_32101(14, 14)
            .method_32097(-2.0F, -1.4F, -4.0F, 4.0F, 4.0F, 4.0F)
            .method_32101(14, 14)
            .method_32097(-0.5F, 0.75F, -4.3F, 1.0F, 1.0F, 1.0F)
            .method_32101(0, 24)
            .method_32097(-1.25F, -3.25F, -1.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(5, 18)
            .method_32097(-2.0F, -3.25F, -1.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(22, 8)
            .method_32097(0.25F, -3.25F, -1.0F, 1.0F, 2.0F, 1.0F)
            .method_32101(17, 2)
            .method_32097(1.0F, -3.25F, -1.0F, 1.0F, 2.0F, 1.0F),
         class_5603.method_32090(0.0F, 19.0F, -4.0F)
      );
      class_5610 body = root.method_32117("body", class_5606.method_32108(), class_5603.method_32090(0.0F, 19.0F, -1.9F));
      body.method_32117(
         "body",
         class_5606.method_32108()
            .method_32101(0, 12)
            .method_32097(-3.25F, 1.9F, -2.1F, 5.0F, 2.0F, 4.0F)
            .method_32101(0, 0)
            .method_32097(-3.75F, -4.1F, -2.5F, 6.0F, 7.0F, 5.0F),
         class_5603.method_32091(0.75F, 1.0F, 2.0F, 1.5708F, 0.0F, 0.0F)
      );
      return class_5607.method_32110(modelData, 32, 32);
   }

   public void setAngles(float ageInTicks, float partialTicks, DogBrain brain, int activeClickAnimation) {
      this.body.method_2851(0.0F, 19.0F, -1.9F);
      this.head.method_2851(0.0F, 19.0F, -4.0F);
      this.backLeftLeg.method_2851(2.9F, 20.0F, 2.0F);
      this.backRightLeg.method_2851(-2.9F, 20.0F, 2.0F);
      this.frontLeftLeg.method_2851(1.8F, 22.0F, -2.0F);
      this.frontRightLeg.method_2851(-1.8F, 22.0F, -2.0F);
      this.tail.method_2851(0.0F, 20.5F, 4.0F);
      this.tail2.method_2851(0.0F, 22.0F, 7.0F);
      this.body.field_3654 = 0.0F;
      this.body.field_3675 = 0.0F;
      this.body.field_3674 = 0.0F;
      this.head.field_3674 = 0.0F;
      this.backLeftLeg.field_3675 = 0.0F;
      this.backRightLeg.field_3675 = 0.0F;
      this.frontLeftLeg.field_3675 = 0.0F;
      this.frontRightLeg.field_3675 = 0.0F;
      this.tail.field_3654 = 0.9F;
      this.tail.field_3675 = 0.0F;
      this.tail.field_3674 = 0.0F;
      this.tail2.field_3675 = 0.0F;
      this.tail2.field_3674 = 0.0F;
      this.tail2.field_3654 = 1.7278761F + (float) (Math.PI / 10) * class_3532.method_15374(ageInTicks * 0.25F);
      this.head.field_3654 = brain.getRenderPitch(partialTicks) * (float) (Math.PI / 180.0);
      this.head.field_3675 = brain.getRenderYaw(partialTicks) * 0.008726646F;
      float limbSwing = brain.getRenderLimbSwing(partialTicks);
      float limbSwingAmount = brain.getRenderLimbSwingAmount(partialTicks);
      this.backLeftLeg.field_3654 = class_3532.method_15362(limbSwing * 0.6662F) * limbSwingAmount;
      this.backRightLeg.field_3654 = class_3532.method_15362(limbSwing * 0.6662F + 0.3F) * limbSwingAmount;
      this.frontLeftLeg.field_3654 = class_3532.method_15362(limbSwing * 0.6662F + (float) Math.PI + 0.3F) * limbSwingAmount;
      this.frontRightLeg.field_3654 = class_3532.method_15362(limbSwing * 0.6662F + (float) Math.PI) * limbSwingAmount;
      this.applyIdleAnimation(brain.getIdleAnimationTicks(partialTicks));
      this.applyClickAnimation(
         brain.getHypeAnimationTicks(partialTicks), brain.getHypeAnimationProgress(partialTicks), brain, activeClickAnimation, partialTicks
      );
   }

   private void applyIdleAnimation(float ticks) {
      if (!(ticks <= 0.0F)) {
         float blend = class_3532.method_15363(ticks / 18.0F, 0.0F, 1.0F);
         blend = blend * blend * (3.0F - 2.0F * blend);
         float cycle = ticks * 0.13F;
         float breathe = 0.5F + 0.5F * class_3532.method_15374(cycle);
         float headBob = class_3532.method_15374(cycle * 1.7F + 0.4F);
         float tailWave = class_3532.method_15374(cycle * 2.4F);
         float pawShift = 0.5F + 0.5F * class_3532.method_15374(cycle * 1.35F + 1.3F);
         this.body.field_3654 += (0.035F + 0.045F * breathe) * blend;
         this.body.field_3674 += 0.018F * headBob * blend;
         this.head.field_3654 += (0.1F + 0.12F * breathe) * blend;
         this.head.field_3675 += 0.1F * headBob * blend;
         this.frontLeftLeg.field_3654 -= (0.12F + 0.08F * pawShift) * blend;
         this.frontRightLeg.field_3654 -= (0.1F + 0.08F * (1.0F - pawShift)) * blend;
         this.backLeftLeg.field_3654 += 0.035F * breathe * blend;
         this.backRightLeg.field_3654 += 0.035F * breathe * blend;
         this.tail.field_3654 += 0.06F * breathe * blend;
         this.tail2.field_3654 += 0.22F * tailWave * blend;
         this.tail2.field_3675 = this.tail2.field_3675 + 0.22F * class_3532.method_15374(cycle * 2.4F + 1.4F) * blend;
      }
   }

   private void applyClickAnimation(float ticks, float progress, DogBrain brain, int activeClickAnimation, float partialTicks) {
      if (activeClickAnimation == 1) {
         this.applyBurnoutAnimation(ticks, progress);
      } else if (activeClickAnimation == 2) {
         this.applyBurnout2Animation(ticks, brain.getBurnout2WarmupProgress(partialTicks), brain.getBurnout2FlipProgress(partialTicks));
      } else {
         this.applyHypeAnimation(ticks, progress);
      }
   }

   private void applyHypeAnimation(float ticks, float progress) {
      if (!(ticks <= 0.0F) && !(progress <= 0.0F) && !(progress >= 1.0F)) {
         float amount = class_3532.method_15374(progress * (float) Math.PI);
         float beat = class_3532.method_15374(ticks * 0.72F);
         float fastBeat = class_3532.method_15374(ticks * 1.44F);
         float side = class_3532.method_15374(ticks * 0.36F);
         this.body.field_3654 += (0.16F + 0.08F * beat) * amount;
         this.body.field_3674 += 0.18F * side * amount;
         this.head.field_3654 += (-0.24F + 0.18F * fastBeat) * amount;
         this.head.field_3675 += 0.24F * side * amount;
         this.head.field_3674 += 0.16F * beat * amount;
         this.frontLeftLeg.field_3654 = -0.78F * amount + 0.26F * fastBeat * amount;
         this.frontRightLeg.field_3654 = -0.78F * amount - 0.26F * fastBeat * amount;
         this.frontLeftLeg.field_3675 += 0.28F * amount;
         this.frontRightLeg.field_3675 -= 0.28F * amount;
         this.backLeftLeg.field_3654 += 0.18F * beat * amount;
         this.backRightLeg.field_3654 -= 0.18F * beat * amount;
         this.tail.field_3654 += 0.32F * amount;
         this.tail2.field_3654 += 0.55F * fastBeat * amount;
         this.tail2.field_3675 += 0.46F * side * amount;
      }
   }

   private void applyBurnoutAnimation(float ticks, float progress) {
      if (!(ticks <= 0.0F) && !(progress <= 0.0F) && !(progress >= 1.0F)) {
         float amount = class_3532.method_15374(progress * (float) Math.PI);
         float launch = class_3532.method_15363(progress / 0.22F, 0.0F, 1.0F);
         launch = launch * launch * (3.0F - 2.0F * launch);
         float spinPose = class_3532.method_15363((progress - 0.1F) / 0.7F, 0.0F, 1.0F);
         spinPose = class_3532.method_15374(spinPose * (float) Math.PI);
         float landing = class_3532.method_15363((progress - 0.72F) / 0.28F, 0.0F, 1.0F);
         this.body.field_3654 += (-0.42F * launch + 0.24F * landing) * amount;
         this.head.field_3654 += (-0.3F * launch + 0.18F * landing) * amount;
         this.frontLeftLeg.field_3654 = -1.18F * spinPose * amount;
         this.frontRightLeg.field_3654 = -1.18F * spinPose * amount;
         this.backLeftLeg.field_3654 = 0.82F * spinPose * amount;
         this.backRightLeg.field_3654 = 0.82F * spinPose * amount;
         this.frontLeftLeg.field_3675 += 0.22F * spinPose * amount;
         this.frontRightLeg.field_3675 -= 0.22F * spinPose * amount;
         this.tail.field_3654 += (0.46F * spinPose + 0.18F * landing) * amount;
         this.tail2.field_3654 += 0.72F * spinPose * amount;
      }
   }

   private void applyBurnout2Animation(float ticks, float warmupProgress, float flipProgress) {
      if (!(ticks <= 0.0F)) {
         if (warmupProgress > 0.0F && flipProgress <= 0.0F) {
            float warmup = warmupProgress * warmupProgress * (3.0F - 2.0F * warmupProgress);
            float rev = class_3532.method_15374(ticks * 1.85F);
            float revFast = class_3532.method_15374(ticks * 3.7F);
            this.body.field_3654 += 0.18F * warmup;
            this.body.field_3674 += 0.035F * revFast * warmup;
            this.head.field_3654 += 0.16F * warmup;
            this.head.field_3675 += 0.08F * rev * warmup;
            this.frontLeftLeg.field_3654 = (-0.42F + 0.1F * rev) * warmup;
            this.frontRightLeg.field_3654 = (-0.42F - 0.1F * rev) * warmup;
            this.backLeftLeg.field_3654 = 0.95F * Math.max(0.0F, rev) * warmup;
            this.backRightLeg.field_3654 = 0.95F * Math.max(0.0F, -rev) * warmup;
            this.backLeftLeg.field_3675 += -0.18F * warmup;
            this.backRightLeg.field_3675 += 0.18F * warmup;
            this.tail.field_3654 += 0.18F * warmup;
            this.tail2.field_3654 += 0.42F * rev * warmup;
            this.tail2.field_3675 += 0.3F * revFast * warmup;
         } else {
            this.applyBurnoutAnimation(ticks, flipProgress);
         }
      }
   }
}
