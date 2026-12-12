package dev.guogaology.outer.entity;

import dev.guogaology.outer.registry.ModEntities;
import dev.guogaology.outer.block.ChairBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class SeatEntity extends Entity {
   private static final double SEAT_HEIGHT = 0.55;
   // Seats are transient and never saved. A piston must not carry the rider
   // onto the next unrelated chair, or leave them floating over a missing one.
   private BlockPos anchor;
   private ChairBlock chair;

   public SeatEntity(EntityType<? extends SeatEntity> var1, Level var2) {
      super(var1, var2);
      this.noPhysics = true;
   }

   public static boolean sit(Level level, BlockPos pos, Player player) {
      if (!(level instanceof ServerLevel server) || player.isPassenger() || player.isSpectator()
            || !(level.getBlockState(pos).getBlock() instanceof ChairBlock chair)) return false;
      // Seats have a zero-sized AABB and can be absent from spatial queries
      // immediately after spawn. The rider link is authoritative in the same tick.
      for (Player rider : server.players()) {
         if (rider.getVehicle() instanceof SeatEntity other && pos.equals(other.anchor)) return false;
      }
      SeatEntity seat = new SeatEntity(ModEntities.SEAT, level);
      seat.anchor = pos.immutable();
      seat.chair = chair;
      seat.setPos(pos.getX()+0.5, pos.getY()+SEAT_HEIGHT, pos.getZ()+0.5);
      if (!server.addFreshEntity(seat)) return false;
      if (player.startRiding(seat)) return true;
      seat.discard();
      return false;
   }

   public void tick() {
      super.tick();
      this.setDeltaMovement(Vec3.ZERO);
      if (!this.level().isClientSide() && (!isVehicle() || anchor==null || !anchor.equals(blockPosition())
            || !level().getBlockState(anchor).is(chair))) {
         ejectPassengers();
         this.discard();
      }
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   protected void defineSynchedData(Builder var1) {
   }

   public boolean hurtServer(ServerLevel var1, DamageSource var2, float var3) {
      return false;
   }

   protected void readAdditionalSaveData(ValueInput var1) {
   }

   protected void addAdditionalSaveData(ValueOutput var1) {
   }

   public boolean shouldBeSaved() {
      return false;
   }
}
