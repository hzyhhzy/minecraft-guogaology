package dev.guogaology.outer.hydra;

import java.util.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.*;

/** Root owns the complete fight; parts are disposable native attack targets, never saved. */
public final class HydraEntity extends Monster {
    public static final int ACTIVE=0,GRAFT=1,OVERLOAD=2,GRAFT_TICKS=60,OVERLOAD_TICKS=80;
    private static final EntityDataAccessor<String> TREE=SynchedEntityData.defineId(HydraEntity.class,EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> MODE=SynchedEntityData.defineId(HydraEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START=SynchedEntityData.defineId(HydraEntity.class,EntityDataSerializers.LONG);
    private HydraTree tree=new HydraTree();
    private String cached="";
    private List<HydraLayout.Part> layout=List.of();
    private final Map<Integer,HydraHeadEntity> parts=new HashMap<>();
    private int pulse=40;
    public HydraEntity(EntityType<? extends HydraEntity> type,Level level){super(type,level);setPersistenceRequired();setNoAi(true);}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.ATTACK_DAMAGE,.25).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    @Override protected void registerGoals(){}
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(TREE,new HydraTree().encode());b.define(MODE,0);b.define(START,0L);}
    public int mode(){return entityData.get(MODE);}
    public long modeStart(){return entityData.get(START);}
    public double progress(){int length=mode()==GRAFT?GRAFT_TICKS:OVERLOAD_TICKS;return Math.max(0,Math.min(1,(level().getGameTime()-modeStart())/(double)length));}
    public HydraTree tree(){
        String data=entityData.get(TREE);if(!data.equals(cached)){tree=HydraTree.decode(data);cached=data;layout=HydraLayout.of(tree);}return tree;
    }
    public List<HydraLayout.Part> layout(){tree();return layout;}
    public Vec3 partPosition(HydraLayout.Part p){
        var v=p.point();double factor=mode()==GRAFT?smooth(progress()):1;
        // Whole crown rises smoothly for the one-time graft, while its new neck unfurls.
        return position().add(v.x()*factor,HydraLayout.ROOT.y()+(v.y()-HydraLayout.ROOT.y())*factor,v.z()*factor);
    }
    private static double smooth(double n){return n*n*(3-2*n);}
    private void publish(){cached=tree.encode();layout=HydraLayout.of(tree);entityData.set(TREE,cached);}
    private void begin(int m){entityData.set(MODE,m);entityData.set(START,level().getGameTime());pulse=40;}
    public HydraTree.Hit hitHead(int node,DamageSource source,float damage){
        if(!(level() instanceof ServerLevel)||mode()!=ACTIVE||isRemoved())return new HydraTree.Hit(false,false,false,false,0);
        tree();var hit=tree.hit(node,damage);if(!hit.accepted())return hit;
        publish();if(hit.overload())begin(OVERLOAD);else if(hit.grafted())begin(GRAFT);
        if(tree.roots.isEmpty()){level().playSound(null,getX(),getY(),getZ(),SoundEvents.ENDER_DRAGON_DEATH,SoundSource.HOSTILE,.8f,1.5f);discard();}
        else syncParts();return hit;
    }
    @Override public void tick(){
        super.tick();setDeltaMovement(0,getDeltaMovement().y,0);
        if(!(level() instanceof ServerLevel world))return;
        tree();
        if(mode()!=ACTIVE){
            if(tickCount%8==0)world.sendParticles(mode()==OVERLOAD?ParticleTypes.FLAME:ParticleTypes.END_ROD,getX(),getY()+1,getZ(),8,.8,1,.8,.03);
            if(progress()>=1){if(mode()==OVERLOAD){detonate(world);tree.reset();publish();}begin(ACTIVE);}
        }else if(--pulse<=0){pulse=40;sonic(world);}
        syncParts();
    }
    public int sonic(ServerLevel world){
        if(mode()!=ACTIVE)return 0;int hits=0;double per=HydraTree.sonicPerHead(tree().heads());
        for(var player:world.players()){
            if(!player.isAlive()||player.isCreative()||player.isSpectator()||!canAttack(player))continue;
            int count=0;List<Vec3> emit=new ArrayList<>();
            for(var part:layout())if(part.head()){Vec3 from=partPosition(part);if(from.distanceToSqr(player.getEyePosition())<25){count++;emit.add(from);}}
            if(count==0)continue;
            // Exactly one ordinary mob damage call, preserving native armor/difficulty/defenses.
            player.hurtServer(world,damageSources().mobAttack(this),(float)(count*per));hits++;
            for(Vec3 from:emit){Vec3 delta=player.getEyePosition().subtract(from);int n=Math.max(1,(int)Math.ceil(delta.length()));for(int i=0;i<n;i++){Vec3 p=from.add(delta.scale(i/(double)n));world.sendParticles(ParticleTypes.SONIC_BOOM,p.x,p.y,p.z,1,0,0,0,0);}}
        }
        if(hits>0)world.playSound(null,getX(),getY(),getZ(),SoundEvents.WARDEN_SONIC_BOOM,SoundSource.HOSTILE,1,.8f);return hits;
    }
    // Vanilla blast only: TNT power 4 peaks at 57 HP; power 16 peaks at 225 HP.
    // Native exposure, distance, armor, knockback and mobGriefing remain authoritative.
    public static final float BLAST_POWER=16f;
    private void detonate(ServerLevel world){
        world.explode(this,getX(),getY()+.6,getZ(),BLAST_POWER,Level.ExplosionInteraction.MOB);
    }
    private void syncParts(){
        if(!(level() instanceof ServerLevel world))return;Set<Integer> wanted=new HashSet<>();
        for(var p:layout())if(p.head()){
            wanted.add(p.id());Vec3 point=partPosition(p);HydraHeadEntity head=parts.get(p.id());
            if(head==null||head.isRemoved()){
                if(!world.hasChunkAt(net.minecraft.core.BlockPos.containing(point)))continue;
                head=new HydraHeadEntity(HydraContent.HEAD,world);head.bind(this,p.id());head.setPos(point.x,point.y-.45,point.z);
                if(world.addFreshEntity(head))parts.put(p.id(),head);else continue;
            }
            head.setPos(point.x,point.y-.45,point.z);head.setHealth((float)Math.min(1024,p.hp()));
        }
        var it=parts.entrySet().iterator();while(it.hasNext()){var p=it.next();if(!wanted.contains(p.getKey())){p.getValue().discard();it.remove();}}
    }
    @Override public boolean hurtServer(ServerLevel world,DamageSource source,float amount){if(source.is(DamageTypes.GENERIC_KILL)){discard();return true;}return false;}
    @Override public boolean isPickable(){return false;}
    @Override public boolean isPushable(){return false;}
    @Override public boolean removeWhenFarAway(double distance){return false;}
    @Override public void checkDespawn(){}
    @Override public void remove(Entity.RemovalReason reason){super.remove(reason);if(parts!=null){for(var p:parts.values())p.discard();parts.clear();}}
    @Override protected void addAdditionalSaveData(ValueOutput out){super.addAdditionalSaveData(out);out.putString("HydraTreeV1",tree().encode());out.putInt("HydraMode",mode());out.putInt("HydraElapsed",(int)Math.max(0,level().getGameTime()-modeStart()));out.putInt("HydraPulse",pulse);}
    @Override protected void readAdditionalSaveData(ValueInput in){super.readAdditionalSaveData(in);try{tree=HydraTree.decode(in.getStringOr("HydraTreeV1",new HydraTree().encode()));}catch(RuntimeException e){tree=new HydraTree();}publish();int m=in.getIntOr("HydraMode",0);begin(m>=0&&m<=2?m:0);entityData.set(START,level().getGameTime()-Math.max(0,Math.min(80,in.getIntOr("HydraElapsed",0))));pulse=Math.max(1,Math.min(40,in.getIntOr("HydraPulse",40)));if(tree.overloaded&&mode()!=OVERLOAD)begin(OVERLOAD);}
}
