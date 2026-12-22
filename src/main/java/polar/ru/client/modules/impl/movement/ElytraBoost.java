package polar.ru.client.modules.impl.movement;

import net.minecraft.class_241;
import net.minecraft.class_3532;
import polar.ru.api.utils.chat.ChatUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;
import polar.ru.client.modules.settings.implement.ModeSetting;

public class ElytraBoost extends Module {
   private static final String[] RANGE_LABELS = new String[]{"0 - 5", "5 - 10", "10 - 15", "15 - 20", "20 - 25", "25 - 30", "30 - 35", "35 - 40", "40 - 45"};
   private static final int[] AI_YAW_VECTORS = new int[]{-45, 45, 135, -135};
   private static final int[] AI_PITCH_VECTORS = new int[]{-45, 45};
   public static ElytraBoost INSTANCE = new ElytraBoost();
   private final ModeSetting mode = new ModeSetting("Mode", "ReallyWorld", "ReallyWorld", "Bravo", "Custom");
   private final BooleanSetting autoDecrease = new BooleanSetting("Auto shrink on flag", false).visible(() -> this.mode.is("Custom"));
   private final FloatSetting[] xzSpeeds = new FloatSetting[9];
   private final FloatSetting[] yUpSpeeds = new FloatSetting[9];
   private final FloatSetting[] yDownSpeeds = new FloatSetting[9];
   private String lastAngleRangeXZ = "";
   private String lastAngleRangeY = "";
   private boolean lastYUp = true;
   private double lastX = 0.0;
   private double lastY = 0.0;
   private double lastZ = 0.0;

   public ElytraBoost() {
      super("ElytraBoost", "Speeds up on elytra", Module.ModuleCategory.MOVEMENT);
      String[] xzNames = new String[]{"XZ 0-5", "XZ 5-10", "XZ 10-15", "XZ 15-20", "XZ 20-25", "XZ 25-30", "XZ 30-35", "XZ 35-40", "XZ 40-45"};
      String[] yUpNames = new String[]{
         "Y Up 0-5", "Y Up 5-10", "Y Up 10-15", "Y Up 15-20", "Y Up 20-25", "Y Up 25-30", "Y Up 30-35", "Y Up 35-40", "Y Up 40-45"
      };
      String[] yDownNames = new String[]{
         "Y Down 0-5", "Y Down 5-10", "Y Down 10-15", "Y Down 15-20", "Y Down 20-25", "Y Down 25-30", "Y Down 30-35", "Y Down 35-40", "Y Down 40-45"
      };

      for (int i = 0; i < 9; i++) {
         this.xzSpeeds[i] = new FloatSetting(xzNames[i], 1.6F, 1.5F, 2.5F, 0.01F).visible(() -> this.mode.is("Custom"));
         this.yUpSpeeds[i] = new FloatSetting(yUpNames[i], 1.6F, 1.5F, 2.5F, 0.01F).visible(() -> this.mode.is("Custom"));
         this.yDownSpeeds[i] = new FloatSetting(yDownNames[i], 1.6F, 1.5F, 2.5F, 0.01F).visible(() -> this.mode.is("Custom"));
      }

      this.addSettings(this.mode, this.autoDecrease);
      this.addSettings(this.xzSpeeds);
      this.addSettings(this.yUpSpeeds);
      this.addSettings(this.yDownSpeeds);
      this.applyReallyWorldPreset();
   }

   public class_241 computeBoost(float yaw, float pitch) {
      if (this.mode.is("Custom")) {
         float xz = this.getCustomSpeedXZ(yaw);
         float y = this.getCustomSpeedY(pitch);
         return new class_241(xz, y);
      } else if (this.mode.is("Bravo")) {
         float xz = this.getBravoSpeedXZ(pitch, yaw);
         float y = this.getBravoSpeedY(pitch);
         return new class_241(xz, y);
      } else {
         float speed = this.getAiBoost(pitch, yaw, false, true);
         return new class_241(speed, speed);
      }
   }

   public void handleFlag(double px, double py, double pz) {
      if (this.autoDecrease.isState() && this.mode.is("Custom")) {
         double deltaX = Math.abs(px - this.lastX);
         double deltaY = Math.abs(py - this.lastY);
         double deltaZ = Math.abs(pz - this.lastZ);
         double deltaXZ = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         if (deltaXZ < 0.01 && deltaY < 0.01) {
            this.lastX = px;
            this.lastY = py;
            this.lastZ = pz;
         } else {
            if (deltaXZ > deltaY) {
               FloatSetting target = this.getSliderForRangeXZ(this.lastAngleRangeXZ);
               if (target != null) {
                  float newVal = Math.max(1.5F, target.getValue().floatValue() - 0.01F);
                  target.setValue(newVal);
                  ChatUtils.sendMessage("Flagged XZ: " + this.lastAngleRangeXZ + "° (auto-reduced by 0.01)");
               }
            } else {
               FloatSetting target = this.getSliderForRangeY(this.lastAngleRangeY, this.lastYUp);
               if (target != null) {
                  float newVal = Math.max(1.5F, target.getValue().floatValue() - 0.01F);
                  target.setValue(newVal);
                  ChatUtils.sendMessage("Flagged Y: " + this.lastAngleRangeY + "° (auto-reduced by 0.01)");
               }
            }

            this.lastX = px;
            this.lastY = py;
            this.lastZ = pz;
         }
      }
   }

   public void saveLastPos(double x, double y, double z) {
      this.lastX = x;
      this.lastY = y;
      this.lastZ = z;
   }

   private float getCustomSpeedXZ(float yaw) {
      float converted = this.convertAngleToRange(yaw);
      if (converted <= 5.0F) {
         this.lastAngleRangeXZ = "0-5";
         return this.xzSpeeds[0].getValue().floatValue();
      } else if (converted <= 10.0F) {
         this.lastAngleRangeXZ = "5-10";
         return this.xzSpeeds[1].getValue().floatValue();
      } else if (converted <= 15.0F) {
         this.lastAngleRangeXZ = "10-15";
         return this.xzSpeeds[2].getValue().floatValue();
      } else if (converted <= 20.0F) {
         this.lastAngleRangeXZ = "15-20";
         return this.xzSpeeds[3].getValue().floatValue();
      } else if (converted <= 25.0F) {
         this.lastAngleRangeXZ = "20-25";
         return this.xzSpeeds[4].getValue().floatValue();
      } else if (converted <= 30.0F) {
         this.lastAngleRangeXZ = "25-30";
         return this.xzSpeeds[5].getValue().floatValue();
      } else if (converted <= 35.0F) {
         this.lastAngleRangeXZ = "30-35";
         return this.xzSpeeds[6].getValue().floatValue();
      } else if (converted <= 40.0F) {
         this.lastAngleRangeXZ = "35-40";
         return this.xzSpeeds[7].getValue().floatValue();
      } else {
         this.lastAngleRangeXZ = "40-45";
         return this.xzSpeeds[8].getValue().floatValue();
      }
   }

   private float getCustomSpeedY(float pitch) {
      float converted = this.convertAngleToRange(pitch);
      boolean up = pitch < 0.0F;
      this.lastYUp = up;
      FloatSetting[] arr = up ? this.yUpSpeeds : this.yDownSpeeds;
      if (converted <= 5.0F) {
         this.lastAngleRangeY = "0-5";
         return arr[0].getValue().floatValue();
      } else if (converted <= 10.0F) {
         this.lastAngleRangeY = "5-10";
         return arr[1].getValue().floatValue();
      } else if (converted <= 15.0F) {
         this.lastAngleRangeY = "10-15";
         return arr[2].getValue().floatValue();
      } else if (converted <= 20.0F) {
         this.lastAngleRangeY = "15-20";
         return arr[3].getValue().floatValue();
      } else if (converted <= 25.0F) {
         this.lastAngleRangeY = "20-25";
         return arr[4].getValue().floatValue();
      } else if (converted <= 30.0F) {
         this.lastAngleRangeY = "25-30";
         return arr[5].getValue().floatValue();
      } else if (converted <= 35.0F) {
         this.lastAngleRangeY = "30-35";
         return arr[6].getValue().floatValue();
      } else if (converted <= 40.0F) {
         this.lastAngleRangeY = "35-40";
         return arr[7].getValue().floatValue();
      } else {
         this.lastAngleRangeY = "40-45";
         return arr[8].getValue().floatValue();
      }
   }

   private float getAiBoost(float pitch, float yaw, boolean isBravo, boolean applyRwCap) {
      if (Math.abs(pitch) > 55.0F) {
         return 1.55F;
      }

      float boost = this.adjustBoostForYaw(yaw, applyRwCap);
      boost = this.adjustBoostForPitch(pitch, boost);
      boost = Math.max(isBravo ? 1.65F : 1.6F, boost);
      return Math.min(boost, isBravo ? 1.9F : 2.2F);
   }

   private float adjustBoostForYaw(float yaw, boolean applyRwCap) {
      int idx = findClosestVector(yaw, AI_YAW_VECTORS);
      if (idx == -1) {
         return 1.6F;
      }

      float dist = Math.abs(class_3532.method_15393(yaw) - AI_YAW_VECTORS[idx]);
      float maxBoost = 2.2F;
      float minBoostVal = 1.6F;
      float maxDistance = 12.0F;
      float smartBoost = 0.0F;
      if (dist <= maxDistance) {
         float ratio = dist / maxDistance;
         smartBoost = maxBoost - (maxBoost - minBoostVal) * ratio;
      }

      float variableSpeed = getVariableSpeed(dist);
      float finalSpeed = Math.max(smartBoost, variableSpeed);
      return applyRwCap ? Math.min(finalSpeed, 1.8F) : finalSpeed;
   }

   private float adjustBoostForPitch(float pitch, float boost) {
      int idx = findClosestVector(pitch, AI_PITCH_VECTORS);
      if (idx == -1) {
         return boost;
      }

      float dist = Math.abs(Math.abs(pitch) - Math.abs(AI_PITCH_VECTORS[idx]));
      if (dist < 30.0F) {
         boost += 0.4F * (1.0F - dist / 30.0F);
      }

      return boost;
   }

   private static float getVariableSpeed(float dist) {
      float[] thresholds = new float[]{4.0F, 8.0F, 11.0F, 15.0F, 21.0F, 28.0F};
      float[] speeds = new float[]{2.2F, 2.1F, 2.0F, 1.9F, 1.8F, 1.7F, 1.6F};
      int level = 0;

      while (level < thresholds.length && dist >= thresholds[level]) {
         level++;
      }

      return speeds[level];
   }

   private static int findClosestVector(float angle, int[] vectors) {
      int minIdx = -1;
      float minDist = Float.MAX_VALUE;

      for (int i = 0; i < vectors.length; i++) {
         float d = Math.abs(class_3532.method_15393(angle) - vectors[i]);
         if (d < minDist) {
            minDist = d;
            minIdx = i;
         }
      }

      return minIdx;
   }

   private float getBravoSpeedXZ(float pitch, float yaw) {
      float absPitch = Math.abs(pitch);
      float absYaw = Math.abs(class_3532.method_15393(yaw) % 90.0F);
      float speed;
      if (absPitch >= 38.0F && absPitch <= 52.0F) {
         speed = 2.0F;
      } else if (absPitch >= 32.0F && absPitch <= 58.0F) {
         speed = 1.96F;
      } else if (absPitch >= 28.0F && absPitch <= 62.0F) {
         speed = 1.95F;
      } else if ((!(absYaw >= 29.0F) || !(absYaw <= 61.0F)) && (!(absPitch >= 29.0F) || !(absPitch <= 61.0F))) {
         if ((!(absYaw >= 28.0F) || !(absYaw <= 60.0F)) && (!(absPitch >= 28.0F) || !(absPitch <= 60.0F))) {
            if ((!(absYaw >= 26.0F) || !(absYaw <= 64.0F)) && (!(absPitch >= 26.0F) || !(absPitch <= 64.0F))) {
               if ((!(absYaw >= 24.0F) || !(absYaw <= 66.0F)) && (!(absPitch >= 24.0F) || !(absPitch <= 66.0F))) {
                  if ((!(absYaw >= 15.0F) || !(absYaw <= 75.0F)) && (!(absPitch >= 15.0F) || !(absPitch <= 75.0F))) {
                     if ((!(absYaw >= 13.0F) || !(absYaw <= 77.0F)) && (!(absPitch >= 13.0F) || !(absPitch <= 77.0F))) {
                        if ((!(absYaw >= 12.0F) || !(absYaw <= 78.0F)) && (!(absPitch >= 12.0F) || !(absPitch <= 78.0F))) {
                           if ((!(absYaw >= 8.0F) || !(absYaw <= 82.0F)) && (!(absPitch >= 11.0F) || !(absPitch <= 79.0F))) {
                              if ((!(absYaw >= 5.0F) || !(absYaw <= 85.0F)) && (!(absPitch >= 8.0F) || !(absPitch <= 82.0F))) {
                                 speed = 1.71F;
                              } else {
                                 speed = 1.67F;
                              }
                           } else {
                              speed = 1.72F;
                           }
                        } else {
                           speed = 1.72F;
                        }
                     } else {
                        speed = 1.72F;
                     }
                  } else {
                     speed = 1.72F;
                  }
               } else {
                  speed = 1.72F;
               }
            } else {
               speed = 1.874F;
            }
         } else {
            speed = 1.954F;
         }
      } else {
         speed = 1.963F;
      }

      return pitch > 15.0F ? speed - 0.068F : speed;
   }

   private float getBravoSpeedY(float pitch) {
      float absPitch = Math.abs(pitch);
      if (absPitch >= 37.0F && absPitch <= 38.0F) {
         return 2.03F;
      } else if (absPitch >= 25.0F && absPitch <= 30.0F) {
         return 2.0F;
      } else if (absPitch >= 35.0F && absPitch <= 45.0F) {
         return 1.99F;
      } else if (absPitch >= 40.0F && absPitch <= 50.0F) {
         return 1.97F;
      } else if (absPitch >= 50.0F && absPitch <= 60.0F) {
         return 1.96F;
      } else if (absPitch >= 51.0F && absPitch <= 61.0F) {
         return 1.85F;
      } else {
         return absPitch >= 52.0F && absPitch <= 65.0F ? 1.8F : 1.59F;
      }
   }

   private float convertAngleToRange(float angle) {
      float abs = Math.abs(angle);
      if (abs > 90.0F) {
         abs = 180.0F - abs;
      }

      if (abs > 45.0F) {
         abs = 90.0F - abs;
      }

      return abs;
   }

   private FloatSetting getSliderForRangeXZ(String range) {
      switch (range) {
         case "0-5":
            return this.xzSpeeds[0];
         case "5-10":
            return this.xzSpeeds[1];
         case "10-15":
            return this.xzSpeeds[2];
         case "15-20":
            return this.xzSpeeds[3];
         case "20-25":
            return this.xzSpeeds[4];
         case "25-30":
            return this.xzSpeeds[5];
         case "30-35":
            return this.xzSpeeds[6];
         case "35-40":
            return this.xzSpeeds[7];
         case "40-45":
            return this.xzSpeeds[8];
         default:
            return null;
      }
   }

   private FloatSetting getSliderForRangeY(String range, boolean up) {
      FloatSetting[] arr = up ? this.yUpSpeeds : this.yDownSpeeds;
      switch (range) {
         case "0-5":
            return arr[0];
         case "5-10":
            return arr[1];
         case "10-15":
            return arr[2];
         case "15-20":
            return arr[3];
         case "20-25":
            return arr[4];
         case "25-30":
            return arr[5];
         case "30-35":
            return arr[6];
         case "35-40":
            return arr[7];
         case "40-45":
            return arr[8];
         default:
            return null;
      }
   }

   private void applyReallyWorldPreset() {
      float[] xz = new float[]{1.61F, 1.61F, 1.64F, 1.68F, 1.74F, 1.8F, 1.8F, 1.8F, 1.79F};
      float[] yUp = new float[]{1.61F, 1.58F, 1.6F, 1.61F, 1.68F, 1.7F, 1.77F, 1.66F, 1.94F};
      float[] yDown = new float[]{1.87F, 2.06F, 2.09F, 2.12F, 2.2F, 2.2F, 2.23F, 2.06F, 2.08F};

      for (int i = 0; i < 9; i++) {
         this.xzSpeeds[i].setValue(xz[i]);
         this.yUpSpeeds[i].setValue(yUp[i]);
         this.yDownSpeeds[i].setValue(yDown[i]);
      }
   }

   private void applyGrimPreset() {
      float[] xz = new float[]{1.61F, 1.63F, 1.66F, 1.69F, 1.77F, 1.83F, 1.93F, 2.08F, 2.24F};
      float[] yUp = new float[]{1.61F, 1.63F, 1.66F, 1.69F, 1.77F, 1.83F, 1.93F, 2.03F, 2.24F};
      float[] yDown = new float[]{1.61F, 1.63F, 1.66F, 1.68F, 1.77F, 1.83F, 1.93F, 2.08F, 2.24F};

      for (int i = 0; i < 9; i++) {
         this.xzSpeeds[i].setValue(xz[i]);
         this.yUpSpeeds[i].setValue(yUp[i]);
         this.yDownSpeeds[i].setValue(yDown[i]);
      }
   }

   private void applyLonyGriefPreset() {
      float[] xz = new float[]{1.61F, 1.63F, 1.65F, 1.7F, 1.73F, 1.83F, 1.94F, 2.07F, 2.18F};
      float[] yUp = new float[]{1.63F, 1.61F, 1.61F, 1.63F, 1.66F, 1.7F, 1.78F, 2.03F, 2.03F};
      float[] yDown = new float[]{1.63F, 1.63F, 1.66F, 1.68F, 1.77F, 1.83F, 1.93F, 2.08F, 2.24F};

      for (int i = 0; i < 9; i++) {
         this.xzSpeeds[i].setValue(xz[i]);
         this.yUpSpeeds[i].setValue(yUp[i]);
         this.yDownSpeeds[i].setValue(yDown[i]);
      }
   }

   public ModeSetting getMode() {
      return this.mode;
   }

   public BooleanSetting getAutoDecrease() {
      return this.autoDecrease;
   }

   public FloatSetting[] getXzSpeeds() {
      return this.xzSpeeds;
   }

   public FloatSetting[] getYUpSpeeds() {
      return this.yUpSpeeds;
   }

   public FloatSetting[] getYDownSpeeds() {
      return this.yDownSpeeds;
   }

   public String getLastAngleRangeXZ() {
      return this.lastAngleRangeXZ;
   }

   public String getLastAngleRangeY() {
      return this.lastAngleRangeY;
   }

   public boolean isLastYUp() {
      return this.lastYUp;
   }

   public double getLastX() {
      return this.lastX;
   }

   public double getLastY() {
      return this.lastY;
   }

   public double getLastZ() {
      return this.lastZ;
   }

   public void setLastAngleRangeXZ(String lastAngleRangeXZ) {
      this.lastAngleRangeXZ = lastAngleRangeXZ;
   }

   public void setLastAngleRangeY(String lastAngleRangeY) {
      this.lastAngleRangeY = lastAngleRangeY;
   }

   public void setLastYUp(boolean lastYUp) {
      this.lastYUp = lastYUp;
   }

   public void setLastX(double lastX) {
      this.lastX = lastX;
   }

   public void setLastY(double lastY) {
      this.lastY = lastY;
   }

   public void setLastZ(double lastZ) {
      this.lastZ = lastZ;
   }
}
