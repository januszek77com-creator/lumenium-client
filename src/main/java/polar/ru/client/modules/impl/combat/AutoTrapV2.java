package polar.ru.client.modules.impl.combat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_10142;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2199;
import net.minecraft.class_2231;
import net.minecraft.class_2237;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2269;
import net.minecraft.class_2272;
import net.minecraft.class_2281;
import net.minecraft.class_2286;
import net.minecraft.class_2288;
import net.minecraft.class_2309;
import net.minecraft.class_2315;
import net.minecraft.class_2323;
import net.minecraft.class_2325;
import net.minecraft.class_2328;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2377;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2387;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2480;
import net.minecraft.class_2515;
import net.minecraft.class_2530;
import net.minecraft.class_2533;
import net.minecraft.class_2596;
import net.minecraft.class_2626;
import net.minecraft.class_2680;
import net.minecraft.class_2824;
import net.minecraft.class_286;
import net.minecraft.class_2868;
import net.minecraft.class_287;
import net.minecraft.class_2879;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_3726;
import net.minecraft.class_3865;
import net.minecraft.class_3965;
import net.minecraft.class_4587;
import net.minecraft.class_8042;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import polar.ru.polar;
import polar.ru.api.events.EventLink;
import polar.ru.api.events.implement.Event3DRender;
import polar.ru.api.events.implement.EventPacket;
import polar.ru.api.events.implement.EventUpdate;
import polar.ru.api.storages.implement.RotationStorage;
import polar.ru.api.utils.color.ColorUtils;
import polar.ru.api.utils.render.GhostRenderUtils;
import polar.ru.api.utils.rotate.Rotation;
import polar.ru.api.utils.rotate.RotationUtils;
import polar.ru.client.modules.Module;
import polar.ru.client.modules.settings.implement.BlockSelectSetting;
import polar.ru.client.modules.settings.implement.BooleanSetting;
import polar.ru.client.modules.settings.implement.FloatSetting;

public final class AutoTrapV2 extends Module {
   public static final AutoTrapV2 INSTANCE = new AutoTrapV2();
   private final BlockSelectSetting blocks = new BlockSelectSetting("Block Filter", "minecraft:obsidian");
   private final BooleanSetting multitask = new BooleanSetting("Multitask", true);
   private final FloatSetting placeRange = new FloatSetting("PlaceRange", 4.0F, 0.0F, 6.0F, 0.1F);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", false);
   private final BooleanSetting attack = new BooleanSetting("Attack", true);
   private final BooleanSetting extend = new BooleanSetting("Extend", true);
   private final BooleanSetting support = new BooleanSetting("Support", false);
   private final BooleanSetting head = new BooleanSetting("Head", true);
   private final BooleanSetting preventStep = new BooleanSetting("PreventStep", false);
   private final FloatSetting shiftTicks = new FloatSetting("ShiftTicks", 2.0F, 1.0F, 10.0F, 1.0F);
   private final FloatSetting shiftDelay = new FloatSetting("ShiftDelay", 1.0F, 0.0F, 5.0F, 0.1F);
   private final BooleanSetting autoDisable = new BooleanSetting("AutoDisable", true);
   private final BooleanSetting render = new BooleanSetting("Render", false);
   private final FloatSetting fadeTime = new FloatSetting("Fade-Time", 250.0F, 0.0F, 1000.0F, 10.0F);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);
   private int visibleSwitchSlot = -1;
   private int visibleRestoreSlot = -1;
   private long visibleRestoreAt = 0L;
   private List<class_2338> surround = new ArrayList<>();
   private List<class_2338> placements = new ArrayList<>();
   private final Map<class_2338, Long> packets = new HashMap<>();
   private final List<AutoTrapV2.PlacedBlock> fadeList = new ArrayList<>();
   private int blocksPlaced;
   private static final float[] FILL_RGBA = new float[4];
   private static final float[] LINE_RGBA = new float[4];

   private AutoTrapV2() {
      super("AutoTrapV2", "Fully traps enemies with blocks", Module.ModuleCategory.COMBAT);
      this.addSettings(
         this.blocks,
         this.multitask,
         this.placeRange,
         this.rotate,
         this.attack,
         this.extend,
         this.support,
         this.head,
         this.preventStep,
         this.shiftTicks,
         this.shiftDelay,
         this.autoDisable,
         this.render,
         this.fadeTime,
         this.swing
      );
   }

   private boolean isValidBlockItem(class_1792 item) {
      return item instanceof class_1747 blockItem ? isAllowedAnyBlock(blockItem.method_7711()) : false;
   }

   private static boolean isAllowedAnyBlock(class_2248 block) {
      return !(block instanceof class_2237) && !(block instanceof class_2530);
   }

   private boolean isBlockAllowed(class_2248 block) {
      return isAllowedAnyBlock(block) && this.blocks.allows(block);
   }

   private class_2680 defaultState() {
      if (mc.field_1724 != null) {
         for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack.method_7909() instanceof class_1747 blockItem && this.isBlockAllowed(blockItem.method_7711())) {
               return blockItem.method_7711().method_9564();
            }
         }
      }

      return class_2246.field_10540.method_9564();
   }

   @Override
   public void onEnable() {
      this.surround = new ArrayList<>();
      this.placements = new ArrayList<>();
      this.packets.clear();
      this.fadeList.clear();
      this.blocksPlaced = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.surround = new ArrayList<>();
      this.placements = new ArrayList<>();
      this.packets.clear();
      this.fadeList.clear();
      this.blocksPlaced = 0;
      this.restoreVisibleSwitch();
      super.onDisable();
   }

   private void sendSlotPacket(int slot) {
      try {
         if (mc.field_1724 != null && mc.field_1724.field_3944 != null) {
            mc.field_1724.field_3944.method_52787(new class_2868(slot));
         }
      } catch (Throwable var3) {
      }
   }

   private void restoreVisibleSwitch() {
      if (this.visibleRestoreSlot != -1 && mc.field_1724 != null) {
         if (mc.field_1724.method_31548().field_7545 == this.visibleSwitchSlot) {
            mc.field_1724.method_31548().field_7545 = this.visibleRestoreSlot;
            this.sendSlotPacket(this.visibleRestoreSlot);
         }

         this.visibleRestoreSlot = -1;
         this.visibleSwitchSlot = -1;
      }
   }

   @EventLink
   public void onUpdate(EventUpdate event) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (this.visibleRestoreSlot != -1 && System.currentTimeMillis() >= this.visibleRestoreAt) {
            this.restoreVisibleSwitch();
         }

         this.blocksPlaced = 0;
         if (!this.multitask.isState() && mc.field_1724.method_6115()) {
            this.surround = new ArrayList<>();
            this.placements = new ArrayList<>();
         } else {
            Integer blockSlot = this.findBlockHotbarSlot();
            if (blockSlot == null) {
               this.surround = new ArrayList<>();
               this.placements = new ArrayList<>();
            } else {
               class_1657 trapTarget = this.getTrapTarget();
               if (trapTarget == null) {
                  this.surround = new ArrayList<>();
                  this.placements = new ArrayList<>();
               } else {
                  class_2338 targetBlockPos = class_2338.method_49637(trapTarget.method_23317(), trapTarget.method_23318(), trapTarget.method_23321());
                  this.surround = this.getSurround(targetBlockPos, trapTarget);
                  if (!this.surround.isEmpty()) {
                     if (this.attack.isState()) {
                        this.attackBlockingCrystals(this.surround);
                     }

                     this.placements = this.getPlacementsFromSurround(this.surround);
                     if (this.placements.isEmpty()) {
                        if (this.autoDisable.isState()) {
                           this.setEnabled(false);
                        }
                     } else {
                        if (this.support.isState()) {
                           for (class_2338 block : new ArrayList<>(this.placements)) {
                              if (block.method_10264() <= targetBlockPos.method_10264() && this.tryBuildPlacementHit(block) == null) {
                                 this.placements.add(block.method_10074());
                              }
                           }
                        }

                        this.placements.sort(Comparator.comparingInt(class_2382::method_10264));
                        int toPlace = Math.max(1, Math.round(this.shiftTicks.get()));

                        for (class_2338 targetPos : new ArrayList<>(this.placements)) {
                           if (this.blocksPlaced >= toPlace) {
                              break;
                           }

                           this.blocksPlaced++;
                           this.placeBlock(targetPos, blockSlot);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventLink
   public void onPacket(EventPacket event) {
      if (event.getType() == EventPacket.Type.RECEIVE && mc.field_1724 != null && mc.field_1687 != null) {
         class_2596 packet = event.getPacket();
         if (packet instanceof class_8042 bundle) {
            for (class_2596 inner : bundle.method_48324()) {
               this.handleBlockUpdate(inner);
            }
         } else {
            this.handleBlockUpdate(packet);
         }
      }
   }

   private void handleBlockUpdate(class_2596<?> serverPacket) {
      if (serverPacket instanceof class_2626 packet) {
         class_2680 blockState = packet.method_11308();
         class_2338 targetPos = packet.method_11309();
         if (this.surround.contains(targetPos)) {
            if (blockState.method_45474() && mc.field_1687.method_8628(this.defaultState(), targetPos, class_3726.method_16194())) {
               Integer slot = this.findBlockHotbarSlot();
               if (slot != null) {
                  this.placeBlock(targetPos, slot);
               }
            } else {
               this.packets.remove(targetPos);
            }
         }
      }
   }

   private void placeBlock(class_2338 pos, int slot) {
      class_3965 bhr = this.tryBuildPlacementHit(pos);
      if (bhr != null) {
         int prevSlot = mc.field_1724.method_31548().field_7545;
         if (!this.isValidBlockItem(mc.field_1724.method_31548().method_5438(slot).method_7909())) {
            Integer newSlot = this.findBlockHotbarSlot();
            if (newSlot == null) {
               return;
            }

            slot = newSlot;
         }

         if (mc.field_1724.method_31548().field_7545 != slot) {
            mc.field_1724.method_31548().field_7545 = slot;
            this.sendSlotPacket(slot);
            this.visibleSwitchSlot = slot;
            this.visibleRestoreSlot = prevSlot;
            this.visibleRestoreAt = System.currentTimeMillis() + 250L;
         }

         if (this.rotate.isState()) {
            class_243 faceAim = this.faceCenter(bhr.method_17777(), bhr.method_17780());
            Rotation angle = RotationUtils.fromVec3d(faceAim.method_1020(mc.field_1724.method_33571()));
            RotationStorage.update(angle, 360.0F, 360.0F, 360.0F, 360.0F, 0, 3, false);
         }

         class_1269 result = mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, bhr);
         if (result.method_23665()) {
            if (this.swing.isState()) {
               mc.field_1724.method_6104(class_1268.field_5808);
            }

            this.packets.put(pos, System.currentTimeMillis());
            if (this.render.isState()) {
               this.addPlacedBlock(pos);
            }
         }
      }
   }

   private class_1657 getTrapTarget() {
      class_1657 best = null;
      double bestDist = Double.MAX_VALUE;

      for (class_1657 e : mc.field_1687.method_18456()) {
         if (e != mc.field_1724
            && !e.method_7325()
            && e.method_5805()
            && !GhostRenderUtils.isGhostEntity(e)
            && !polar.INSTANCE.friendStorage.isFriend(e.method_5477().getString())) {
            double d = mc.field_1724.method_5858(e);
            if (d <= this.placeRange.get() * this.placeRange.get() && d < bestDist) {
               bestDist = d;
               best = e;
            }
         }
      }

      return best;
   }

   public void attackBlockingCrystals(List<class_2338> posList) {
      for (class_2338 pos : posList) {
         class_238 box = new class_238(pos);
         class_1511 crystalEntity = mc.field_1687
            .method_8333(null, box, e -> e instanceof class_1511 && e.method_5805())
            .stream()
            .map(e -> (class_1511)e)
            .findFirst()
            .orElse(null);
         if (crystalEntity != null) {
            mc.field_1724.field_3944.method_52787(class_2824.method_34206(crystalEntity, mc.field_1724.method_5715()));
            mc.field_1724.field_3944.method_52787(new class_2879(class_1268.field_5808));
            return;
         }
      }
   }

   public List<class_2338> getPlacementsFromSurround(List<class_2338> surround) {
      List list = new ArrayList();

      for (class_2338 surroundPos : surround) {
         Long placed = this.packets.get(surroundPos);
         if ((!(this.shiftDelay.get() > 0.0F) || placed == null || !((float)(System.currentTimeMillis() - placed) < this.shiftDelay.get() * 50.0F))
            && mc.field_1687.method_8320(surroundPos).method_45474()) {
            double dist = mc.field_1724.method_5707(surroundPos.method_46558());
            if (!(dist > this.placeRange.get() * this.placeRange.get())
               && mc.field_1687.method_8628(this.defaultState(), surroundPos, class_3726.method_16194())) {
               list.add(surroundPos);
            }
         }
      }

      return list;
   }

   public List<class_2338> getSurround(class_2338 playerPos, class_1657 player) {
      List<class_2338> surroundBlocks = new ArrayList<>();
      List<class_2338> playerBlocks = this.getPlayerBlocks(playerPos, player);

      for (class_2338 pos : playerBlocks) {
         for (class_2350 dir : class_2350.values()) {
            if (dir.method_10166().method_10179()) {
               class_2338 pos1 = pos.method_10093(dir);
               if (!surroundBlocks.contains(pos1) && !playerBlocks.contains(pos1)) {
                  surroundBlocks.add(pos1);
                  surroundBlocks.add(pos1.method_10084());
               }
            }
         }
      }

      if (this.head.isState()) {
         boolean supportNeeded = false;
         List headBlocks = new ArrayList();

         for (class_2338 pos : playerBlocks) {
            class_2338 headPos = pos.method_10086(2);
            if (!mc.field_1687.method_8320(headPos).method_45474()) {
               supportNeeded = true;
            }

            headBlocks.add(headPos);
            if (this.preventStep.isState()) {
               headBlocks.add(pos.method_10086(3));
            }
         }

         class_2338 supportingPos = null;
         double min = Double.MAX_VALUE;

         for (class_2338 pos : surroundBlocks) {
            class_2338 pos1 = pos.method_10086(2);
            if (!mc.field_1687.method_8320(pos1).method_45474()) {
               supportNeeded = true;
               break;
            }

            double dist = mc.field_1724.method_5707(pos1.method_46558());
            if (dist < min) {
               supportingPos = pos1;
               min = dist;
            }
         }

         if (supportingPos != null && !supportNeeded) {
            surroundBlocks.add(supportingPos);
         }

         surroundBlocks.addAll(headBlocks);
      }

      int minX = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxZ = Integer.MIN_VALUE;
      int baseY = Integer.MAX_VALUE;

      for (class_2338 pos : playerBlocks) {
         minX = Math.min(minX, pos.method_10263());
         maxX = Math.max(maxX, pos.method_10263());
         minZ = Math.min(minZ, pos.method_10260());
         maxZ = Math.max(maxZ, pos.method_10260());
         baseY = Math.min(baseY, pos.method_10264());
      }

      int centerX = (minX + maxX) / 2;
      int centerZ = (minZ + maxZ) / 2;
      int helperX = centerX;
      int helperZ = centerZ;
      if (mc.field_1724 != null) {
         double dx = centerX + 0.5 - mc.field_1724.method_23317();
         double dz = centerZ + 0.5 - mc.field_1724.method_23321();
         if (Math.abs(dx) > Math.abs(dz)) {
            helperX = dx > 0.0 ? maxX + 1 : minX - 1;
         } else {
            helperZ = dz > 0.0 ? maxZ + 1 : minZ - 1;
         }
      } else {
         helperZ = minZ - 1;
      }

      class_2338 helper = new class_2338(helperX, baseY + 2, helperZ);
      class_2338 topAboveHead = new class_2338(centerX, baseY + 2, centerZ);
      if (!surroundBlocks.contains(helper)) {
         surroundBlocks.add(helper);
      }

      if (!surroundBlocks.contains(topAboveHead)) {
         surroundBlocks.add(topAboveHead);
      }

      for (int x = minX; x <= maxX; x++) {
         for (int z = minZ; z <= maxZ; z++) {
            if (x != centerX || z != centerZ) {
               class_2338 roofPos = new class_2338(x, baseY + 2, z);
               if (!surroundBlocks.contains(roofPos)) {
                  surroundBlocks.add(roofPos);
               }
            }
         }
      }

      return surroundBlocks;
   }

   public List<class_2338> getPlayerBlocks(class_2338 playerPos, class_1657 entity) {
      List<class_2338> playerBlocks = new ArrayList<>();
      if (this.extend.isState()) {
         class_2338.method_29715(entity.method_5829()).forEach(pos -> {
            class_2338 immutable = pos.method_10062();
            if (!playerBlocks.contains(immutable)) {
               playerBlocks.add(immutable);
            }
         });
      } else {
         playerBlocks.add(playerPos);
      }

      return playerBlocks;
   }

   private void addPlacedBlock(class_2338 pos) {
      if (this.fadeList.size() >= 128) {
         this.fadeList.remove(0);
      }

      this.fadeList.add(new AutoTrapV2.PlacedBlock(pos.method_10062(), System.currentTimeMillis()));
   }

   @EventLink
   public void onRender3D(Event3DRender event) {
      if (mc.field_1724 != null && mc.field_1687 != null && this.render.isState()) {
         long now = System.currentTimeMillis();
         if (!this.fadeList.isEmpty()) {
            this.fadeList.removeIf(placed -> this.fadeTime.get() <= 0.0F || now - placed.time() > (long)this.fadeTime.get());
         }

         int baseColor = this.getSafeThemeColor();
         if (!this.placements.isEmpty() || !this.fadeList.isEmpty()) {
            this.drawBatch(event.getMatrices(), baseColor, now);
         }
      }
   }

   private void drawBatch(class_4587 matrices, int baseColor, long now) {
      class_243 camera = mc.field_1773.method_19418().method_19326();
      matrices.method_22903();
      matrices.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);
      Matrix4f matrix = matrices.method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.setShader(class_10142.field_53876);
      class_289 tessellator = class_289.method_1348();
      class_287 fill = tessellator.method_60827(class_5596.field_27382, class_290.field_1576);

      for (class_2338 pos : this.placements) {
         storeRgba(applyAlpha(baseColor, 0.16F), FILL_RGBA);
         this.boxFaces(fill, matrix, FILL_RGBA, pos);
      }

      for (AutoTrapV2.PlacedBlock placed : this.fadeList) {
         float fade = this.fadeTime.get() <= 0.0F ? 1.0F : Math.max(0.0F, 1.0F - (float)(now - placed.time()) / (float)((long)this.fadeTime.get()));
         if (!(fade <= 0.0F)) {
            storeRgba(applyAlpha(baseColor, 0.16F * fade), FILL_RGBA);
            this.boxFaces(fill, matrix, FILL_RGBA, placed.pos());
         }
      }

      class_286.method_43433(fill.method_60800());
      RenderSystem.lineWidth(2.0F);
      class_287 lines = tessellator.method_60827(class_5596.field_29344, class_290.field_1576);

      for (class_2338 pos : this.placements) {
         storeRgba(applyAlpha(baseColor, 0.4F), LINE_RGBA);
         this.boxEdges(lines, matrix, LINE_RGBA, pos);
      }

      for (AutoTrapV2.PlacedBlock placedx : this.fadeList) {
         float fade = this.fadeTime.get() <= 0.0F ? 1.0F : Math.max(0.0F, 1.0F - (float)(now - placedx.time()) / (float)((long)this.fadeTime.get()));
         if (!(fade <= 0.0F)) {
            storeRgba(applyAlpha(baseColor, 0.4F * fade), LINE_RGBA);
            this.boxEdges(lines, matrix, LINE_RGBA, placedx.pos());
         }
      }

      class_286.method_43433(lines.method_60800());
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
      matrices.method_22909();
   }

   private void boxFaces(class_287 buffer, Matrix4f matrix, float[] c, class_2338 pos) {
      float x0 = pos.method_10263();
      float y0 = pos.method_10264();
      float z0 = pos.method_10260();
      float x1 = x0 + 1.0F;
      float y1 = y0 + 1.0F;
      float z1 = z0 + 1.0F;
      quad(buffer, matrix, c, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
      quad(buffer, matrix, c, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
      quad(buffer, matrix, c, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
      quad(buffer, matrix, c, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
      quad(buffer, matrix, c, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
      quad(buffer, matrix, c, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
   }

   private void boxEdges(class_287 buffer, Matrix4f matrix, float[] c, class_2338 pos) {
      float x0 = pos.method_10263();
      float y0 = pos.method_10264();
      float z0 = pos.method_10260();
      float x1 = x0 + 1.0F;
      float y1 = y0 + 1.0F;
      float z1 = z0 + 1.0F;
      line(buffer, matrix, c, x0, y0, z0, x1, y0, z0);
      line(buffer, matrix, c, x1, y0, z0, x1, y0, z1);
      line(buffer, matrix, c, x1, y0, z1, x0, y0, z1);
      line(buffer, matrix, c, x0, y0, z1, x0, y0, z0);
      line(buffer, matrix, c, x0, y1, z0, x1, y1, z0);
      line(buffer, matrix, c, x1, y1, z0, x1, y1, z1);
      line(buffer, matrix, c, x1, y1, z1, x0, y1, z1);
      line(buffer, matrix, c, x0, y1, z1, x0, y1, z0);
      line(buffer, matrix, c, x0, y0, z0, x0, y1, z0);
      line(buffer, matrix, c, x1, y0, z0, x1, y1, z0);
      line(buffer, matrix, c, x1, y0, z1, x1, y1, z1);
      line(buffer, matrix, c, x0, y0, z1, x0, y1, z1);
   }

   private class_243 faceCenter(class_2338 neighbor, class_2350 face) {
      class_243 center = class_243.method_24953(neighbor);
      class_243 offset = new class_243(face.method_10148(), face.method_10164(), face.method_10165()).method_1021(0.499);
      return center.method_1019(offset);
   }

   private static boolean isUnsafeSupportBlock(class_2680 state) {
      class_2248 block = state.method_26204();
      return block instanceof class_2231
         || block instanceof class_2199
         || block instanceof class_3708
         || block instanceof class_2244
         || block instanceof class_3709
         || block instanceof class_2260
         || block instanceof class_2269
         || block instanceof class_2272
         || block instanceof class_2281
         || block instanceof class_2288
         || block instanceof class_2286
         || block instanceof class_2309
         || block instanceof class_2315
         || block instanceof class_2323
         || block instanceof class_2328
         || block instanceof class_2325
         || block instanceof class_2349
         || block instanceof class_3865
         || block instanceof class_2377
         || block instanceof class_2387
         || block instanceof class_2428
         || block instanceof class_2462
         || block instanceof class_2480
         || block instanceof class_2515
         || block instanceof class_2530
         || block instanceof class_2533;
   }

   private class_3965 tryBuildPlacementHit(class_2338 target) {
      class_2350[] order = new class_2350[]{
         class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11036, class_2350.field_11033
      };
      class_243 eye = mc.field_1724.method_33571();

      for (class_2350 face : order) {
         class_2338 neighbor = target.method_10093(face.method_10153());
         class_2680 neighborState = mc.field_1687.method_8320(neighbor);
         if (!neighborState.method_26215()
            && !isUnsafeSupportBlock(neighborState)
            && !neighborState.method_26220(mc.field_1687, neighbor).method_1110()
            && this.isPositionPlaceVisible(neighbor, face, eye)) {
            class_243 hit = this.faceCenter(neighbor, face);
            return new class_3965(hit, face, neighbor, false);
         }
      }

      return null;
   }

   private boolean isPositionPlaceVisible(class_2338 neighbor, class_2350 face, class_243 eye) {
      double eps = 0.0311;

      return switch (face) {
         case field_11043 -> eye.field_1350 <= neighbor.method_10260() + eps;
         case field_11035 -> eye.field_1350 >= neighbor.method_10260() + 1.0 - eps;
         case field_11034 -> eye.field_1352 >= neighbor.method_10263() + 1.0 - eps;
         case field_11039 -> eye.field_1352 <= neighbor.method_10263() + eps;
         case field_11036 -> eye.field_1351 >= neighbor.method_10264() + 1.0 - eps;
         case field_11033 -> eye.field_1351 <= neighbor.method_10264() + eps;
         default -> throw new MatchException(null, null);
      };
   }

   private Integer findBlockHotbarSlot() {
      for (int i = 0; i < 9; i++) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(i);
         if (stack.method_7909() instanceof class_1747 blockItem && this.isBlockAllowed(blockItem.method_7711())) {
            return i;
         }
      }

      return null;
   }

   private int getSafeThemeColor() {
      return polar.INSTANCE != null && polar.INSTANCE.themeStorage != null ? ColorUtils.getThemeColor(0) : -1;
   }

   private static int applyAlpha(int color, float alpha) {
      int a = Math.max(0, Math.min(255, (int)(255.0F * alpha)));
      return a << 24 | color & 16777215;
   }

   private static void storeRgba(int color, float[] out) {
      out[0] = (color >> 16 & 0xFF) / 255.0F;
      out[1] = (color >> 8 & 0xFF) / 255.0F;
      out[2] = (color & 0xFF) / 255.0F;
      out[3] = (color >>> 24) / 255.0F;
   }

   private static void quad(
      class_287 buffer,
      Matrix4f matrix,
      float[] c,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4
   ) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x3, y3, z3).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x4, y4, z4).method_22915(c[0], c[1], c[2], c[3]);
   }

   private static void line(class_287 buffer, Matrix4f matrix, float[] c, float x1, float y1, float z1, float x2, float y2, float z2) {
      buffer.method_22918(matrix, x1, y1, z1).method_22915(c[0], c[1], c[2], c[3]);
      buffer.method_22918(matrix, x2, y2, z2).method_22915(c[0], c[1], c[2], c[3]);
   }

   public boolean isPlacing() {
      return !this.placements.isEmpty();
   }

   private record PlacedBlock(class_2338 pos, long time) {
   }
}
