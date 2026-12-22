package polar.ru.client.modules.impl.render.pets;

import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import polar.ru.api.QClient;
import polar.ru.api.utils.math.MathUtil;
import polar.ru.api.utils.math.TimerUtils;
import polar.ru.client.modules.impl.combat.Aura;

public final class DogBrain implements QClient {
   private static final double STOP_ANIMATION_MOVE_THRESHOLD_SQ = 0.0025;
   private static final double COLLISION_RADIUS = 0.32;
   private static final double COLLISION_HEIGHT = 0.82;
   private static final double GROUND_CHECK_OFFSET = 0.04;
   private static final long HYPE_ANIMATION_DURATION_MS = 2300L;
   private static final long BURNOUT_ANIMATION_DURATION_MS = 900L;
   private static final long BURNOUT_2_ANIMATION_DURATION_MS = 3400L;
   private static final float BURNOUT_2_WARMUP_PART = 0.72F;
   private static final double BLOCK_JUMP_VELOCITY = 0.42;
   public static final int CLICK_ANIMATION_HYPE = 0;
   public static final int CLICK_ANIMATION_BURNOUT = 1;
   public static final int CLICK_ANIMATION_BURNOUT_2 = 2;
   private class_243 pos;
   private class_243 motion = class_243.field_1353;
   private float direction = MathUtil.random(0.0, 360.0);
   private float yaw;
   private float body;
   private int speed = 50;
   private final DogBrain.SmoothFloat x = new DogBrain.SmoothFloat();
   private final DogBrain.SmoothFloat y = new DogBrain.SmoothFloat();
   private final DogBrain.SmoothFloat z = new DogBrain.SmoothFloat();
   private final DogBrain.SmoothFloat bodyAnim = new DogBrain.SmoothFloat();
   private final DogBrain.SmoothFloat yawAnim = new DogBrain.SmoothFloat();
   private final DogBrain.SmoothFloat pitchAnim = new DogBrain.SmoothFloat();
   private float prevX;
   private float prevY;
   private float prevZ;
   private float prevBody;
   private float prevYaw;
   private float prevPitch;
   private boolean lay;
   private final TimerUtils staying = new TimerUtils();
   public float prevLimbSwing;
   public float prevLimbSwingAmount;
   public float limbSwingAmount;
   public float limbSwing;
   private boolean wasMoving;
   private int movingTicks;
   private int idleAnimationTicks;
   private float prevIdleAnimationTicks;
   private boolean idleAnimating;
   private boolean hypeAnimationActive;
   private long hypeAnimationStartMs;
   private long hypeAnimationDurationMs = 2300L;
   private int clickAnimationMode = 0;
   private class_1657 entity;

   public void setEntity(class_1657 entity) {
      this.entity = entity;
   }

   public void reset() {
      this.pos = null;
      this.motion = class_243.field_1353;
      this.staying.reset();
      this.prevZ = 0.0F;
      this.prevY = 0.0F;
      this.prevX = 0.0F;
      this.prevPitch = 0.0F;
      this.prevYaw = 0.0F;
      this.prevBody = 0.0F;
      this.prevLimbSwing = 0.0F;
      this.limbSwing = 0.0F;
      this.limbSwingAmount = 0.0F;
      this.prevLimbSwingAmount = 0.0F;
      this.wasMoving = false;
      this.movingTicks = 0;
      this.idleAnimationTicks = 0;
      this.prevIdleAnimationTicks = 0.0F;
      this.idleAnimating = false;
      this.hypeAnimationActive = false;
      this.hypeAnimationStartMs = 0L;
      this.hypeAnimationDurationMs = 2300L;
      this.clickAnimationMode = 0;
   }

   public void tick() {
      if (this.entity != null && mc.field_1687 != null) {
         this.prevX = this.x.get();
         this.prevY = this.y.get();
         this.prevZ = this.z.get();
         this.prevBody = this.bodyAnim.get();
         this.prevYaw = this.yawAnim.get();
         this.prevPitch = this.pitchAnim.get();
         this.prevLimbSwing = this.limbSwing;
         this.prevLimbSwingAmount = this.limbSwingAmount;
         this.prevIdleAnimationTicks = this.idleAnimationTicks;
         this.updateHypeAnimation();
         class_243 playerPos = this.entity.method_19538();
         if (this.pos == null || this.pos.method_1022(playerPos) > 10.0) {
            this.pos = playerPos;
            this.x.set((float)this.pos.field_1352);
            this.y.set((float)this.pos.field_1351);
            this.z.set((float)this.pos.field_1350);
         }

         boolean frozenForBurnout;
         if (frozenForBurnout = this.isBurnoutAnimationActive()) {
            this.motion = new class_243(0.0, this.motion.field_1351, 0.0);
         }

         class_243 requestedMotion = this.motion = this.motion.method_1031(0.0, -0.2F, 0.0);
         class_243 newPos = this.moveWithCollision(this.pos, this.motion);
         boolean horizontalBlocked = Math.abs(requestedMotion.field_1352) > 0.001
               && Math.abs(newPos.field_1352 - this.pos.field_1352) < Math.abs(requestedMotion.field_1352) * 0.35
            || Math.abs(requestedMotion.field_1350) > 0.001 && Math.abs(newPos.field_1350 - this.pos.field_1350) < Math.abs(requestedMotion.field_1350) * 0.35;
         this.motion = new class_243(this.motion.field_1352, 0.0, this.motion.field_1350);
         class_1309 target = Aura.INSTANCE.getTarget();
         if (!frozenForBurnout && target != null && this.entity instanceof class_746) {
            if (this.isOnGround(newPos)) {
               this.motion = this.motion.method_1031(0.0, 0.62F, 0.0);
            }

            class_243 p2 = this.getPos();
            class_238 box = new class_238(
               p2.field_1352 - 0.4, p2.field_1351, p2.field_1350 - 0.4, p2.field_1352 + 0.4, p2.field_1351 + 0.4, p2.field_1350 + 0.4
            );
            class_238 targetBox = target.method_5829().method_1009(-0.1, 0.0, -0.1);
            this.motion = this.motion.method_1019(target.method_19538().method_1020(newPos).method_1029());
            if (box.method_994(targetBox)) {
               this.motion = new class_243(-this.motion.field_1352, this.motion.field_1351, -this.motion.field_1350);
            }
         } else if (!frozenForBurnout && newPos.method_1022(playerPos) > 2.0) {
            this.motion = this.motion.method_1019(playerPos.method_1020(newPos).method_1029());
         }

         if (!frozenForBurnout && horizontalBlocked && this.isOnGround(newPos) && this.canJumpOverBlock(newPos, this.motion)) {
            this.motion = new class_243(this.motion.field_1352, 0.42, this.motion.field_1350);
         }

         this.handleRotation();
         double horizontalMoveSq = class_3532.method_33723(newPos.field_1352 - this.pos.field_1352)
            + class_3532.method_33723(newPos.field_1350 - this.pos.field_1350);
         this.pos = newPos;
         if (!frozenForBurnout && this.pos.method_1022(playerPos) < 0.1F) {
            this.direction = MathUtil.random(0.0, 360.0);
            double xMot = -Math.sin(Math.toRadians(this.direction)) * 0.1;
            double zMot = Math.cos(Math.toRadians(this.direction)) * 0.1;
            this.motion = this.motion.method_1031(xMot, 0.0, zMot);
         }

         this.motion = frozenForBurnout ? class_243.field_1353 : this.motion.method_18805(0.5, 0.5, 0.5);
         this.speed = 150;
         this.x.animate((float)this.pos.field_1352, this.speed);
         this.y.animate((float)this.pos.field_1351, this.speed);
         this.z.animate((float)this.pos.field_1350, this.speed);
         this.limbTick();
         this.updateStopAnimation(horizontalMoveSq > 0.0025 || this.limbSwingAmount > 0.08F);
         if (Math.abs(this.pos.field_1352 - this.x.get()) > 0.1F || Math.abs(this.pos.field_1350 - this.z.get()) > 0.1F) {
            this.staying.reset();
         }

         this.lay = false;
      }
   }

   private void handleRotation() {
      if (this.motion.field_1352 != 0.0 || this.motion.field_1350 != 0.0) {
         double angle = Math.atan2(this.motion.field_1350, this.motion.field_1352);
         this.yaw = (float)Math.toDegrees(angle) - 90.0F;
         this.yaw %= 360.0F;
         if (this.yaw < 0.0F) {
            this.yaw += 360.0F;
         }
      }

      class_241 rotation = this.getRotations(this.pos, this.entity.method_33571());
      class_1309 target = Aura.INSTANCE.getTarget();
      if (target != null && this.entity instanceof class_746) {
         rotation = this.getRotations(this.pos, target.method_19538());
      }

      float gradus = this.lay ? 200.0F : 150.0F;
      float gradus1 = this.lay ? 100.0F : 50.0F;
      if (rotation.field_1343 - this.yaw < -gradus || rotation.field_1343 - this.yaw > gradus) {
         this.yaw = rotation.field_1343;
      }

      float shortestYawPath = ((this.yaw - this.body) % 360.0F + 540.0F) % 360.0F - 180.0F;
      if (!this.lay) {
         this.bodyAnim.animate(this.body + shortestYawPath, 150.0F);
      }

      this.yawAnim.animate(class_3532.method_15363(rotation.field_1343 - this.yaw, -gradus1, gradus1), 150.0F);
      this.pitchAnim.animate(rotation.field_1342, 150.0F);
      this.body += shortestYawPath;
   }

   private class_241 getRotations(class_243 from, class_243 to) {
      class_243 delta = to.method_1020(from);
      double distanceXZ = Math.hypot(delta.field_1352, delta.field_1350);
      float yaw = (float)(Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(delta.field_1351, distanceXZ)));
      return new class_241(yaw, pitch);
   }

   public void limbTick() {
      double d0 = this.x.get() - this.pos.field_1352;
      double d2;
      float f2 = class_3532.method_15355((float)(d0 * d0 + (d2 = this.z.get() - this.pos.field_1350) * d2)) * 4.0F;
      if (f2 > 1.0F) {
         f2 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (f2 - this.limbSwingAmount) * 0.4F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
   }

   public class_243 getRenderPos(float partialTicks) {
      float rx = class_3532.method_16439(partialTicks, this.prevX, this.x.get());
      float ry = class_3532.method_16439(partialTicks, this.prevY, this.y.get());
      float rz = class_3532.method_16439(partialTicks, this.prevZ, this.z.get());
      return new class_243(rx, ry, rz);
   }

   public float getRenderBody(float partialTicks) {
      return class_3532.method_16439(partialTicks, this.prevBody, this.bodyAnim.get());
   }

   public float getRenderYaw(float partialTicks) {
      return class_3532.method_16439(partialTicks, this.prevYaw, this.yawAnim.get());
   }

   public float getRenderPitch(float partialTicks) {
      return class_3532.method_16439(partialTicks, this.prevPitch, this.pitchAnim.get());
   }

   public float getRenderLimbSwing(float partialTicks) {
      return class_3532.method_16439(partialTicks, this.prevLimbSwing, this.limbSwing);
   }

   public float getRenderLimbSwingAmount(float partialTicks) {
      return class_3532.method_16439(partialTicks, this.prevLimbSwingAmount, this.limbSwingAmount);
   }

   public float getIdleAnimationTicks(float partialTicks) {
      return this.idleAnimating ? class_3532.method_16439(partialTicks, this.prevIdleAnimationTicks, this.idleAnimationTicks) : 0.0F;
   }

   public float getHypeAnimationTicks(float partialTicks) {
      return !this.hypeAnimationActive ? 0.0F : (float)(System.currentTimeMillis() - this.hypeAnimationStartMs) / 50.0F;
   }

   public float getHypeAnimationProgress(float partialTicks) {
      return !this.hypeAnimationActive
         ? 0.0F
         : class_3532.method_15363((float)(System.currentTimeMillis() - this.hypeAnimationStartMs) / (float)this.hypeAnimationDurationMs, 0.0F, 1.0F);
   }

   public boolean playHypeAnimation(int mode) {
      if (this.hypeAnimationActive) {
         return false;
      }

      this.clickAnimationMode = mode;

      this.hypeAnimationDurationMs = switch (mode) {
         case 1 -> 900L;
         case 2 -> 3400L;
         default -> 2300L;
      };
      this.hypeAnimationStartMs = System.currentTimeMillis();
      this.hypeAnimationActive = true;
      if (this.isBurnoutMode(mode)) {
         this.motion = class_243.field_1353;
      }

      return true;
   }

   public boolean isBurnoutAnimationActive() {
      return this.hypeAnimationActive && this.isBurnoutMode(this.clickAnimationMode);
   }

   public int getClickAnimationMode() {
      return this.hypeAnimationActive ? this.clickAnimationMode : 0;
   }

   public float getBurnout2WarmupProgress(float partialTicks) {
      if (this.hypeAnimationActive && this.clickAnimationMode == 2) {
         float progress = this.getHypeAnimationProgress(partialTicks);
         return class_3532.method_15363(progress / 0.72F, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public float getBurnout2FlipProgress(float partialTicks) {
      if (this.hypeAnimationActive && this.clickAnimationMode == 2) {
         float progress = this.getHypeAnimationProgress(partialTicks);
         return class_3532.method_15363((progress - 0.72F) / 0.27999997F, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public class_238 getInteractionBox() {
      class_243 position = this.getPos();
      return this.getCollisionBox(position.field_1352, position.field_1351, position.field_1350).method_1009(0.14, 0.18, 0.14);
   }

   public class_243 getPos() {
      return new class_243(this.x.get(), this.y.get(), this.z.get());
   }

   public boolean isLay() {
      return this.lay;
   }

   private boolean isBlockSolid(double x2, double y2, double z2) {
      if (mc.field_1687 == null) {
         return false;
      }

      class_2338 pos = class_2338.method_49637(x2, y2, z2);
      class_2680 state = mc.field_1687.method_8320(pos);
      return !state.method_26215() && state.method_26212(mc.field_1687, pos);
   }

   private class_243 moveWithCollision(class_243 start, class_243 velocity) {
      double x2 = start.field_1352;
      double y2 = start.field_1351;
      double z2 = start.field_1350;
      double vx = velocity.field_1352;
      double vy = velocity.field_1351;
      double vz = velocity.field_1350;
      if (vy != 0.0) {
         double nextY = y2 + vy;
         if (!this.collidesAt(x2, nextY, z2)) {
            y2 = nextY;
         } else {
            vy = 0.0;
         }
      }

      if (vx != 0.0) {
         double nextX = x2 + vx;
         if (!this.collidesAt(nextX, y2, z2)) {
            x2 = nextX;
         } else {
            vx = 0.0;
         }
      }

      if (vz != 0.0) {
         double nextZ = z2 + vz;
         if (!this.collidesAt(x2, y2, nextZ)) {
            z2 = nextZ;
         } else {
            vz = 0.0;
         }
      }

      this.motion = new class_243(vx, vy, vz);
      return new class_243(x2, y2, z2);
   }

   private boolean isOnGround(class_243 position) {
      return this.collidesAt(position.field_1352, position.field_1351 - 0.04, position.field_1350);
   }

   private boolean canJumpOverBlock(class_243 position, class_243 velocity) {
      double length = Math.hypot(velocity.field_1352, velocity.field_1350);
      if (length < 0.001) {
         return false;
      }

      double stepX = velocity.field_1352 / length * 0.38;
      double targetX = position.field_1352 + stepX;
      double stepZ = velocity.field_1350 / length * 0.38;
      double targetZ = position.field_1350 + stepZ;
      return this.collidesAt(targetX, position.field_1351, targetZ) && !this.collidesAt(targetX, position.field_1351 + 1.0, targetZ);
   }

   private boolean collidesAt(double x2, double y2, double z2) {
      return this.intersectsBlocks(this.getCollisionBox(x2, y2, z2));
   }

   private class_238 getCollisionBox(double x2, double y2, double z2) {
      return new class_238(x2 - 0.32, y2, z2 - 0.32, x2 + 0.32, y2 + 0.82, z2 + 0.32);
   }

   private boolean intersectsBlocks(class_238 box) {
      if (mc.field_1687 == null) {
         return false;
      }

      int minX = class_3532.method_15357(box.field_1323);
      int minY = class_3532.method_15357(box.field_1322);
      int minZ = class_3532.method_15357(box.field_1321);
      int maxX = class_3532.method_15357(box.field_1320);
      int maxY = class_3532.method_15357(box.field_1325);
      int maxZ = class_3532.method_15357(box.field_1324);

      for (int blockX = minX; blockX <= maxX; blockX++) {
         for (int blockY = minY; blockY <= maxY; blockY++) {
            for (int blockZ = minZ; blockZ <= maxZ; blockZ++) {
               class_2338 blockPos = new class_2338(blockX, blockY, blockZ);
               class_2680 state = mc.field_1687.method_8320(blockPos);
               class_265 shape;
               if (!state.method_26215() && !(shape = state.method_26220(mc.field_1687, blockPos)).method_1110()) {
                  for (class_238 blockBox : shape.method_1090()) {
                     if (blockBox.method_989(blockX, blockY, blockZ).method_994(box)) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private void updateStopAnimation(boolean moving) {
      if (moving) {
         this.movingTicks = Math.min(this.movingTicks + 1, 20);
         this.wasMoving = true;
         this.idleAnimating = false;
         this.idleAnimationTicks = 0;
      } else {
         if (this.wasMoving && this.movingTicks >= 4) {
            this.idleAnimating = true;
            this.idleAnimationTicks = 0;
         }

         this.wasMoving = false;
         this.movingTicks = 0;
         if (this.idleAnimating) {
            this.idleAnimationTicks++;
         }
      }
   }

   private void updateHypeAnimation() {
      if (this.hypeAnimationActive && System.currentTimeMillis() - this.hypeAnimationStartMs >= this.hypeAnimationDurationMs) {
         this.hypeAnimationActive = false;
         this.clickAnimationMode = 0;
         this.hypeAnimationDurationMs = 2300L;
      }
   }

   private boolean isBurnoutMode(int mode) {
      return mode == 1 || mode == 2;
   }

   private static final class SmoothFloat {
      private float value;
      private boolean initialized;

      void set(float value) {
         this.value = value;
         this.initialized = true;
      }

      void animate(float target, float speed) {
         if (!this.initialized) {
            this.set(target);
         } else if (speed <= 1.0F) {
            this.value = target;
         } else {
            float factor = class_3532.method_15363(speed / 1200.0F, 0.02F, 0.35F);
            this.value = this.value + (target - this.value) * factor;
         }
      }

      float get() {
         return this.value;
      }
   }
}
