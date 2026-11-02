package dev.guogaology.mixin;
import dev.guogaology.mining.OrdinaryTargeting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(TargetingConditions.class)
public abstract class TargetPredicateMixin {
    @Shadow @Final private boolean isCombat;
    @Shadow private double range;
    @Inject(method="test",at=@At("HEAD"),cancellable=true)
    private void guogaology$normalCandidates(net.minecraft.server.level.ServerLevel world,LivingEntity source,LivingEntity candidate,CallbackInfoReturnable<Boolean> result){if(OrdinaryTargeting.blocked(source,candidate,range, isCombat))result.setReturnValue(false);}
}
