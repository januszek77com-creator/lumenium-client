package polar.ru.api.storages.implement;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1309;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import polar.ru.api.QClient;
import polar.ru.api.utils.rotate.Rotation;

public class NeuroAuraStorage implements QClient {
   private static final int MAX_SAMPLES = 100000;
   private static final int SAMPLES_PER_ATTACK = 10;
   private static final File DIRECTORY = new File("config/neuro");
   private static final String EXTENSION = ".neuro";
   private final List<NeuroAuraStorage.AttackSample> samples = new CopyOnWriteArrayList<>();
   private boolean isRecording;
   private boolean isUsingNeuro;
   private String currentPatternName;
   private boolean showStats = true;
   private int recordedThisSession;
   private String lastDebugMessage = "Ready";
   private long lastAttackTime;
   private float lastAttackYaw;
   private float lastAttackPitch;
   private int playbackIndex;
   private NeuroAuraStorage.AttackSample activePlaybackSample;
   private final Deque<NeuroAuraStorage.RotationSnapshot> rotationHistory = new ArrayDeque<>();

   public void recordTick(class_1309 target, float currentYaw, float currentPitch) {
      if (this.isRecording && mc.field_1724 != null) {
         this.rotationHistory.addLast(new NeuroAuraStorage.RotationSnapshot(currentYaw, currentPitch, System.currentTimeMillis()));

         while (this.rotationHistory.size() > 10) {
            this.rotationHistory.removeFirst();
         }
      }
   }

   public void recordAttack(class_1309 target, float yaw, float pitch) {
      if (this.isRecording && mc.field_1724 != null && target != null) {
         long now = System.currentTimeMillis();
         List<NeuroAuraStorage.RotationSnapshot> trajectory = new ArrayList<>(this.rotationHistory);
         if (trajectory.isEmpty() || trajectory.get(trajectory.size() - 1).yaw != yaw || trajectory.get(trajectory.size() - 1).pitch != pitch) {
            trajectory.add(new NeuroAuraStorage.RotationSnapshot(yaw, pitch, now));
         }

         NeuroAuraStorage.RotationSnapshot previous = this.lastAttackTime == 0L
            ? null
            : new NeuroAuraStorage.RotationSnapshot(this.lastAttackYaw, this.lastAttackPitch, this.lastAttackTime);

         for (int index = 0; index < trajectory.size(); index++) {
            NeuroAuraStorage.RotationSnapshot snapshot = trajectory.get(index);
            float[] hitPoint = this.getHitRatios(target, snapshot.yaw, snapshot.pitch);
            NeuroAuraStorage.Aim aim = this.getAim(target, hitPoint[0], hitPoint[1], hitPoint[2]);
            long elapsed = previous == null ? 50L : Math.max(1L, snapshot.time - previous.time);
            float yawDelta = previous == null ? 0.0F : class_3532.method_15393(snapshot.yaw - previous.yaw);
            float pitchDelta = previous == null ? 0.0F : snapshot.pitch - previous.pitch;
            float ticks = Math.max(1.0F, (float)elapsed / 50.0F);
            this.samples
               .add(
                  new NeuroAuraStorage.AttackSample(
                     snapshot.yaw,
                     snapshot.pitch,
                     class_3532.method_15393(snapshot.yaw - aim.yaw),
                     snapshot.pitch - aim.pitch,
                     yawDelta,
                     pitchDelta,
                     Math.abs(yawDelta) / ticks,
                     Math.abs(pitchDelta) / ticks,
                     elapsed,
                     aim.distance,
                     hitPoint[0],
                     hitPoint[1],
                     hitPoint[2],
                     index == trajectory.size() - 1
                  )
               );
            previous = snapshot;
         }

         while (this.samples.size() > 100000) {
            this.samples.remove(0);
         }

         this.lastAttackTime = now;
         this.lastAttackYaw = yaw;
         this.lastAttackPitch = pitch;
         this.recordedThisSession++;
         this.lastDebugMessage = "Recorded attack sample " + this.recordedThisSession;
      }
   }

   public Rotation getNeuroRotation(class_1309 target, float currentYaw, float currentPitch, boolean focusRotation) {
      if (this.isUsingNeuro && target != null && mc.field_1724 != null && !this.samples.isEmpty()) {
         if (this.activePlaybackSample == null) {
            this.playbackIndex = this.findNextAttackSample(this.playbackIndex);
            this.activePlaybackSample = this.samples.get(this.playbackIndex);
            this.lastDebugMessage = String.format(
               "Neuro point %d/%d, %.3f/%.3f deg/tick",
               this.playbackIndex + 1,
               this.samples.size(),
               this.activePlaybackSample.yawSpeed,
               this.activePlaybackSample.pitchSpeed
            );
         }

         NeuroAuraStorage.Aim aim = this.getAim(target, this.activePlaybackSample.aimX, this.activePlaybackSample.aimY, this.activePlaybackSample.aimZ);
         return new Rotation(aim.yaw, aim.pitch);
      } else {
         return null;
      }
   }

   public void onPlaybackAttack() {
      if (this.isUsingNeuro && !this.samples.isEmpty()) {
         this.playbackIndex = (this.playbackIndex + 1) % this.samples.size();
         this.activePlaybackSample = null;
      }
   }

   public float getPlaybackYawSpeed() {
      return this.samples.isEmpty()
         ? 360.0F
         : Math.max(
            0.01F,
            (this.activePlaybackSample != null ? this.activePlaybackSample : this.samples.get(Math.floorMod(this.playbackIndex, this.samples.size()))).yawSpeed
         );
   }

   public float getPlaybackPitchSpeed() {
      return this.samples.isEmpty()
         ? 360.0F
         : Math.max(
            0.01F,
            (this.activePlaybackSample != null ? this.activePlaybackSample : this.samples.get(Math.floorMod(this.playbackIndex, this.samples.size()))).pitchSpeed
         );
   }

   public void startRecording() {
      this.samples.clear();
      this.isRecording = true;
      this.isUsingNeuro = false;
      this.currentPatternName = null;
      this.recordedThisSession = 0;
      this.lastAttackTime = 0L;
      this.rotationHistory.clear();
      this.resetState();
      this.lastDebugMessage = "Recording attack samples";
   }

   public void stopRecording() {
      this.isRecording = false;
   }

   public boolean savePatterns(String profileName) {
      if (this.samples.isEmpty() || !this.isValidName(profileName)) {
         return false;
      }

      if (!DIRECTORY.exists() && !DIRECTORY.mkdirs()) {
         return false;
      }

      try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(this.profileFile(profileName)))) {
         out.writeObject(new ArrayList<>(this.samples));
         this.currentPatternName = profileName;
         this.lastDebugMessage = "Saved " + this.samples.size() + " attack samples";
         return true;
      } catch (IOException var8) {
         this.lastDebugMessage = "Could not save profile";
         return false;
      }
   }

   public boolean loadPatterns(String profileName) {
      File file = this.profileFile(profileName);
      if (this.isValidName(profileName) && file.isFile()) {
         try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            if (!(in.readObject() instanceof List list && !list.stream().anyMatch(value -> !(value instanceof NeuroAuraStorage.AttackSample)))) {
               return false;
            } else {
               this.samples.clear();
               this.samples.addAll(list);
               this.currentPatternName = profileName;
               this.resetState();
               this.lastDebugMessage = "Loaded " + this.samples.size() + " attack samples";
               return !this.samples.isEmpty();
            }
         } catch (IOException | ClassNotFoundException var9) {
            this.lastDebugMessage = "Could not load profile";
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean deletePatterns(String profileName) {
      File file = this.profileFile(profileName);
      return this.isValidName(profileName) && file.isFile() && file.delete();
   }

   public void clearPatterns() {
      this.samples.clear();
      this.resetState();
   }

   public int getPatternCount() {
      return this.samples.size();
   }

   public int getFrameCount() {
      return this.samples.size();
   }

   public void resetState() {
      this.playbackIndex = 0;
      this.activePlaybackSample = null;
   }

   public String getStatusString() {
      return "§8[§bNeuro§8] §f" + this.samples.size() + (this.isRecording ? " §a[REC]" : "") + (this.isUsingNeuro ? " §b[ON]" : "");
   }

   public List<String> getPatternNames() {
      if (!DIRECTORY.isDirectory()) {
         return List.of();
      }

      File[] files = DIRECTORY.listFiles((dir, name) -> name.endsWith(".neuro"));
      if (files == null) {
         return List.of();
      }

      List names = new ArrayList();

      for (File file : files) {
         names.add(file.getName().substring(0, file.getName().length() - ".neuro".length()));
      }

      return names;
   }

   private int findClosestDistanceSample(double distance) {
      int best = 0;
      double difference = Double.MAX_VALUE;

      for (int i = 0; i < this.samples.size(); i++) {
         double candidate = Math.abs(this.samples.get(i).distance - distance);
         if (candidate < difference) {
            difference = candidate;
            best = i;
         }
      }

      return best;
   }

   private int findNextAttackSample(int start) {
      for (int offset = 0; offset < this.samples.size(); offset++) {
         int index = Math.floorMod(start + offset, this.samples.size());
         if (this.samples.get(index).attackSample) {
            return index;
         }
      }

      return Math.floorMod(start, this.samples.size());
   }

   private NeuroAuraStorage.Aim getAim(class_1309 target, float aimX, float aimY, float aimZ) {
      class_243 eye = mc.field_1724.method_33571();
      class_238 box = target.method_5829();
      class_243 point = new class_243(
         box.field_1323 + box.method_17939() * class_3532.method_15363(aimX, 0.02F, 0.98F),
         box.field_1322 + box.method_17940() * class_3532.method_15363(aimY, 0.02F, 0.98F),
         box.field_1321 + box.method_17941() * class_3532.method_15363(aimZ, 0.02F, 0.98F)
      );
      double dx = point.field_1352 - eye.field_1352;
      double dy = point.field_1351 - eye.field_1351;
      double dz = point.field_1350 - eye.field_1350;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      return new NeuroAuraStorage.Aim((float)Math.toDegrees(Math.atan2(-dx, dz)), (float)Math.toDegrees(Math.atan2(-dy, horizontal)), eye.method_1022(point));
   }

   private float[] getHitRatios(class_1309 target, float yaw, float pitch) {
      class_238 box = target.method_5829();
      class_243 eye = mc.field_1724.method_33571();
      class_243 end = eye.method_1019(class_243.method_1030(pitch, yaw).method_1021(6.0));
      class_243 point = box.method_992(eye, end).orElse(box.method_1005());
      return new float[]{
         box.method_17939() < 1.0E-6 ? 0.5F : (float)((point.field_1352 - box.field_1323) / box.method_17939()),
         box.method_17940() < 1.0E-6 ? 0.6F : (float)((point.field_1351 - box.field_1322) / box.method_17940()),
         box.method_17941() < 1.0E-6 ? 0.5F : (float)((point.field_1350 - box.field_1321) / box.method_17941())
      };
   }

   private boolean isValidName(String name) {
      return name != null && !name.isBlank() && !name.contains("/") && !name.contains("\\") && !name.contains("..");
   }

   private File profileFile(String name) {
      return new File(DIRECTORY, name + ".neuro");
   }

   public List<NeuroAuraStorage.AttackSample> getSamples() {
      return this.samples;
   }

   public boolean isRecording() {
      return this.isRecording;
   }

   public void setRecording(boolean isRecording) {
      this.isRecording = isRecording;
   }

   public boolean isUsingNeuro() {
      return this.isUsingNeuro;
   }

   public void setUsingNeuro(boolean isUsingNeuro) {
      this.isUsingNeuro = isUsingNeuro;
   }

   public String getCurrentPatternName() {
      return this.currentPatternName;
   }

   public void setCurrentPatternName(String currentPatternName) {
      this.currentPatternName = currentPatternName;
   }

   public boolean isShowStats() {
      return this.showStats;
   }

   public void setShowStats(boolean showStats) {
      this.showStats = showStats;
   }

   public int getRecordedThisSession() {
      return this.recordedThisSession;
   }

   public String getLastDebugMessage() {
      return this.lastDebugMessage;
   }

   private record Aim(float yaw, float pitch, double distance) {
   }

   private static final class AttackSample implements Serializable {
      private static final long serialVersionUID = 1L;
      final float yaw;
      final float pitch;
      final float yawOffset;
      final float pitchOffset;
      final float yawDelta;
      final float pitchDelta;
      final float yawSpeed;
      final float pitchSpeed;
      final long attackDelay;
      final double distance;
      final float aimX;
      final float aimY;
      final float aimZ;
      final boolean attackSample;

      AttackSample(
         float yaw,
         float pitch,
         float yawOffset,
         float pitchOffset,
         float yawDelta,
         float pitchDelta,
         float yawSpeed,
         float pitchSpeed,
         long attackDelay,
         double distance,
         float aimX,
         float aimY,
         float aimZ,
         boolean attackSample
      ) {
         this.yaw = yaw;
         this.pitch = pitch;
         this.yawOffset = yawOffset;
         this.pitchOffset = pitchOffset;
         this.yawDelta = yawDelta;
         this.pitchDelta = pitchDelta;
         this.yawSpeed = yawSpeed;
         this.pitchSpeed = pitchSpeed;
         this.attackDelay = attackDelay;
         this.distance = distance;
         this.aimX = aimX;
         this.aimY = aimY;
         this.aimZ = aimZ;
         this.attackSample = attackSample;
      }
   }

   private record RotationSnapshot(float yaw, float pitch, long time) {
   }
}
