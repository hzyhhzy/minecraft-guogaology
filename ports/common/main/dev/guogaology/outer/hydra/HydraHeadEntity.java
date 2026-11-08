package dev.guogaology.outer.hydra;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.*;

/** No AI, loot, persistence or collision push. Native ray/arrow hits target this head only. */
public final class HydraHeadEntity extends Mob {
    private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(HydraHeadEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> NODE=SynchedEntityData.defineId(HydraHeadEntity.class,EntityDataSerializers.INT);
    private HydraEntity owner;
    private int node,cooldown;
    private float lastDamage;
    public HydraHeadEntity(EntityType<? extends HydraHeadEntity> type,Level level){super(type,level);setNoAi(true);setNoGravity(true);noPhysics=true;}
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(OWNER,0);b.define(NODE,0);}
    public void bind(HydraEntity owner,int node){this.owner=owner;this.node=node;entityData.set(OWNER,owner.getId());entityData.set(NODE,node);}
    public HydraEntity owner(){if(owner==null&&level().getEntity(entityData.get(OWNER)) instanceof HydraEntity h)owner=h;return owner;}
    public int nodeId(){return entityData.get(NODE);}
    @Override public void tick(){super.tick();setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);if(cooldown>0)cooldown--;if(level() instanceof ServerLevel w&&(owner()==null||owner.isRemoved()||w.getEntity(owner.getUUID())!=owner))discard();}
    @Override public boolean hurtServer(ServerLevel world,DamageSource source,float amount){
        HydraEntity h=owner();if(h==null||h.mode()!=HydraEntity.ACTIVE||h.headSize(nodeId())<.99||!Float.isFinite(amount)||amount<=0)return false;
        // Match native short hurt immunity, including stronger follow-up hits.
        float actual=amount;if(cooldown>10&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN)){if(amount<=lastDamage)return false;actual-=lastDamage;}
        var result=h.hitHead(node,source,actual);if(!result.accepted())return false;lastDamage=amount;cooldown=20;
        world.broadcastEntityEvent(this,(byte)2);return true;
    }
    @Override public boolean isPickable(){return !isRemoved()&&owner()!=null&&owner.headSize(nodeId())>=.99;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeCollidedWith(Entity entity){return false;}
    @Override public boolean shouldBeSaved(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
}
