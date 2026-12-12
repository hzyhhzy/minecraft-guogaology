package dev.guogaology.portal;

import dev.guogaology.GuogaologyBlocks;
import dev.guogaology.GuogaologyMod;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class PortalRitual {
    private static final ThreadLocal<Collapse> COLLAPSING=new ThreadLocal<>();
    private PortalRitual() {}
    public static void initialize(){net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(PortalActivationPayload.ID,PortalActivationPayload.CODEC);}

    public static boolean isFrameOffset(int x,int z) {
        return Math.abs(x)==2 && Math.abs(z)<=1 || Math.abs(z)==2 && Math.abs(x)<=1;
    }
    public static boolean isFruit(ItemStack stack) {
        for(Block jelly:GuogaologyBlocks.ALL_JELLIES) if(stack.is(jelly.asItem())) return true;
        return false;
    }
    public static boolean isOffering(ItemStack stack) { return stack.is(GuogaologyBlocks.RETURN_TOKEN)||stack.is(Items.APPLE)||isFruit(stack)||stack.is(dev.guogaology.mining.MiningContent.MATERIALS[3]); }

    public static PortalKind ritualKind(ServerLevel world,ItemStack stack){
        var source=world.dimension();
        if(source.equals(net.minecraft.world.level.Level.OVERWORLD))return stack.is(Items.APPLE)?PortalKind.OUTER:null;
        if(source.equals(GuogaologyMod.OUTER))return stack.is(GuogaologyBlocks.RETURN_TOKEN)?PortalKind.OUTER:stack.is(dev.guogaology.mining.MiningContent.MATERIALS[3])?PortalKind.INNER:null;
        if(source.equals(GuogaologyMod.DIMENSION))return stack.is(GuogaologyBlocks.RETURN_TOKEN)?PortalKind.INNER:isFruit(stack)?PortalKind.GUOGAO:null;
        return source.equals(GuogaologyMod.GUOGAO)&&stack.is(GuogaologyBlocks.RETURN_TOKEN)?PortalKind.GUOGAO:null;
    }

    /** The offering selects the route before any frame is accepted. */
    public static boolean isFrameMaterial(ServerLevel world,BlockState state,PortalKind kind) {
        var source=world.dimension();
        if(source.equals(net.minecraft.world.level.Level.OVERWORLD)) {
            if(kind!=PortalKind.OUTER)return false;
            if(state.is(Blocks.CAKE))return state.getValue(CakeBlock.BITES)==0;
            for(Block jelly:GuogaologyBlocks.ALL_JELLIES)if(state.is(jelly))return true;
            return false;
        }
        if(source.equals(GuogaologyMod.OUTER)&&kind==PortalKind.INNER) {
            for(Block mineral:dev.guogaology.mining.MiningContent.STORAGE)if(state.is(mineral))return true;
            return false;
        }
        if(source.equals(GuogaologyMod.DIMENSION)&&kind==PortalKind.GUOGAO) {
            for(Block jelly:GuogaologyBlocks.ALL_JELLIES)if(state.is(jelly))return true;
            return false;
        }
        if(source.equals(GuogaologyMod.OUTER)&&kind==PortalKind.OUTER)return state.is(GuogaologyBlocks.OUTER_RETURN_FRAME);
        if(source.equals(GuogaologyMod.DIMENSION)&&kind==PortalKind.INNER)return state.is(GuogaologyBlocks.INNER_RETURN_FRAME);
        return source.equals(GuogaologyMod.GUOGAO)&&kind==PortalKind.GUOGAO&&state.is(GuogaologyBlocks.GUOGAO_RETURN_FRAME);
    }
    public static boolean isValidRing(ServerLevel world,BlockPos center,PortalKind kind) {
        if(!world.getWorldBorder().isWithinBounds(center.offset(-2,0,-2)) || !world.getWorldBorder().isWithinBounds(center.offset(2,0,2))) return false;
        for(int x=-2;x<=2;x+=4)for(int z=-2;z<=2;z+=4)if(!world.hasChunkAt(center.offset(x,0,z)))return false;
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            var state=world.getBlockState(center.offset(x,0,z));
            if(isFrameOffset(x,z)) { if(!isFrameMaterial(world,state,kind)) return false; }
            else if(Math.abs(x)<=1 && Math.abs(z)<=1 && (!state.canBeReplaced() || !state.getFluidState().isEmpty())) return false;
        }
        return true;
    }
    public static boolean tryActivate(ServerLevel world,ItemEntity offering) {
        if(offering.isRemoved() || offering.getItem().isEmpty() || !isOffering(offering.getItem())) return false;
        PortalKind kind=ritualKind(world,offering.getItem());
        if(kind==null||world.getServer().getLevel(PortalTravel.destination(world.dimension(),kind))==null)return false;
        // React over the entire frame, without waiting for the thrown item to drift into the inner 3x3.
        for(int dy=0;dy>=-4;dy--) for(int dx=-2;dx<=2;dx++) for(int dz=-2;dz<=2;dz++) {
            BlockPos center=offering.blockPosition().offset(dx,dy,dz);
            if(offering.getY()<center.getY()-.1 || offering.getY()>center.getY()+4 || !isValidRing(world,center,kind)) continue;
            fillPortal(world,center,kind);
            dev.guogaology.advancement.GuideProgress.portalActivated(world,offering,kind);
            offering.getItem().shrink(1);
            if(offering.getItem().isEmpty()) offering.discard();
            world.sendParticles(kind==PortalKind.OUTER?ParticleTypes.END_ROD:ParticleTypes.SOUL_FIRE_FLAME,center.getX()+.5,center.getY()+.3,center.getZ()+.5,65,1.3,.4,1.3,.03);
            world.playSound(null,center,SoundEvents.END_PORTAL_SPAWN,SoundSource.BLOCKS,.65f,kind==PortalKind.OUTER?1.1f:.7f);
            return true;
        }
        return false;
    }
    public static void fillPortal(ServerLevel world,BlockPos center) { fillPortal(world,center,PortalKind.OUTER); }
    public static void fillPortal(ServerLevel world,BlockPos center,PortalKind kind) {
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            if(isFrameOffset(x,z)) world.setBlock(center.offset(x,0,z),GuogaologyBlocks.PORTAL_FRAME.defaultBlockState().setValue(dev.guogaology.block.GuogaologyPortalFrameBlock.STYLE,kind.appearance(world.dimension().identifier().toString())),Block.UPDATE_ALL);
            else if(Math.abs(x)<=1 && Math.abs(z)<=1) world.setBlock(center.offset(x,0,z),kind.block().defaultBlockState().setValue(dev.guogaology.block.GuogaologyPortalBlock.STYLE,kind.appearance(world.dimension().identifier().toString())),Block.UPDATE_ALL);
        }
        PortalState.get(world.getServer()).addGate(new PortalState.Gate(world.dimension().identifier().toString(),center.immutable(),kind));
        var appearance=new PortalActivationPayload(world.dimension().identifier().toString(),center.immutable(),kind.ordinal());
        for(var player:world.players())if(player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(center))<=64*64&&net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player,PortalActivationPayload.ID))
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,appearance);

    }
    public static boolean complete(ServerLevel world,PortalState.Gate gate) {
        return completeExcept(world,gate,null);
    }

    private static boolean completeExcept(ServerLevel world,PortalState.Gate gate,BlockPos missing) {
        if(!PortalTravel.loaded(world,gate.center().offset(-2,0,-2),gate.center().offset(2,0,2)))return false;
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            if(!member(x,z))continue;
            var pos=gate.center().offset(x,0,z);
            if(pos.equals(missing))continue;
            var expected=isFrameOffset(x,z)?GuogaologyBlocks.PORTAL_FRAME:gate.kind().block();
            if(!world.getBlockState(pos).is(expected))return false;
        }
        return true;
    }

    // Corners are not in either the ritual or the active 21-block portal.
    private static boolean member(int x,int z) {
        return isFrameOffset(x,z)||(Math.abs(x)<=1&&Math.abs(z)<=1);
    }

    /** Recognize a hand-built or legacy gate without forcing its neighbours to load. */
    private static PortalState.Gate untracked(ServerLevel world,String dimension,BlockPos center,BlockPos missing) {
        var sample=center.equals(missing)?center.east():center;
        if(!PortalTravel.loaded(world,sample,sample))return null;
        var state=world.getBlockState(sample);
        if(!PortalKind.isPortal(state))return null;
        var gate=new PortalState.Gate(dimension,center,PortalKind.of(state));
        return completeExcept(world,gate,missing)?gate:null;
    }

    public static PortalState.Gate gateAt(ServerLevel world,BlockPos position) {
        var data=PortalState.get(world.getServer());
        String dimension=world.dimension().identifier().toString();
        var gate=data.gateAt(dimension,position);
        if(gate!=null) return gate;
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            if(!member(x,z))continue;
            var candidate=untracked(world,dimension,position.offset(x,0,z),null);
            if(candidate!=null) { data.addGate(candidate);return candidate; }
        }
        return null;
    }

    /** Removal callbacks discover all gates at the first shared cell, before removing the next one.
     * Use a queue instead of nesting a block-update stack for each gate in a long creative chain. */
    private static final class Collapse {
        final ServerLevel world;
        final String dimension;
        final PortalState data;
        final Set<BlockPos> seen=new HashSet<>();
        final ArrayDeque<PortalState.Gate> pending=new ArrayDeque<>();
        Collapse(ServerLevel world) {
            this.world=world;
            this.dimension=world.dimension().identifier().toString();
            this.data=PortalState.get(world.getServer());
        }
        void collect(BlockPos missing) {
            for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
                if(!member(x,z))continue;
                var center=missing.offset(x,0,z).immutable();
                if(seen.contains(center))continue;
                var gate=data.centeredAt(dimension,center);
                if(gate==null)gate=untracked(world,dimension,center,missing);
                if(gate!=null&&seen.add(center))pending.addLast(gate);
            }
        }
        void drain() {
            while(!pending.isEmpty()){
                var gate=pending.removeFirst();
                PortalTravel.cancelGate(world,gate);
                // A damaged edge gate is rechecked on contact after its other chunk loads.
                if(!PortalTravel.loaded(world,gate.center().offset(-2,0,-2),gate.center().offset(2,0,2)))continue;
                data.removeGate(gate);
                for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
                    if(!member(x,z))continue;
                    var pos=gate.center().offset(x,0,z);
                    var state=world.getBlockState(pos);
                    if(state.is(GuogaologyBlocks.PORTAL_FRAME)||PortalKind.isPortal(state))
                        world.setBlock(pos,Blocks.AIR.defaultBlockState(),Block.UPDATE_ALL);
                }
            }
        }
    }

    public static void collapseAt(ServerLevel world,BlockPos position) {
        var previous=COLLAPSING.get();
        if(previous!=null&&previous.world==world) {
            previous.collect(position);
            return;
        }
        var cascade=new Collapse(world);
        COLLAPSING.set(cascade);
        try {
            cascade.collect(position);
            cascade.drain();
        } finally {
            if(previous==null)COLLAPSING.remove();
            else COLLAPSING.set(previous);
        }
    }
}
