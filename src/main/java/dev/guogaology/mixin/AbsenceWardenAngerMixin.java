package dev.guogaology.mixin;

import dev.guogaology.mining.OrdinaryTargeting;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.WardenAngerManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WardenAngerManager.class)
abstract class AbsenceWardenAngerMixin implements OrdinaryTargeting.WardenSuspects {
    @Shadow @Final protected ArrayList<Entity> suspects;
    @Shadow @Final protected Object2IntMap<UUID> suspectUuidsToAngerLevel;
    @Shadow public abstract void removeSuspect(Entity entity);

    @Override
    public void guogaology$forgetSuspects(ServerWorld world) {
        // Saved suspects can still be UUIDs even after both players have logged in.
        if (!suspectUuidsToAngerLevel.isEmpty()) suspectUuidsToAngerLevel.keySet().removeIf(id -> OrdinaryTargeting.concealed(world, id));
        // Native removal re-sorts suspects; take a snapshot only when there is a matching player.
        if (suspects.stream().anyMatch(OrdinaryTargeting::concealed)) {
            for (var suspect : suspects.stream().filter(OrdinaryTargeting::concealed).toList()) removeSuspect(suspect);
        }
    }

    @Inject(method = "increaseAngerAt", at = @At("HEAD"), cancellable = true)
    private void guogaology$rejectAnger(Entity candidate, int amount, CallbackInfoReturnable<Integer> result) {
        if (OrdinaryTargeting.concealed(candidate)) result.setReturnValue(0);
    }
}
