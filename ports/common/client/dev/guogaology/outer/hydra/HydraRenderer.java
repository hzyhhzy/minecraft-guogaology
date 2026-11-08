package dev.guogaology.outer.hydra;

import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.phys.AABB;

public final class HydraRenderer extends EntityRenderer<HydraEntity,HydraRenderer.State> {
    private record Cache(String tree,int mode,long frame,List<HydraGeometry.Quad> mesh){}
    private final Map<HydraEntity,Cache> cache=new WeakHashMap<>();
    public static final class State extends EntityRenderState {List<HydraGeometry.Quad> mesh=List.of();}
    public HydraRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=0;}
    @Override public State createRenderState(){return new State();}
    @Override protected AABB getBoundingBoxForCulling(HydraEntity e){return e.getBoundingBox().inflate(16,28,16);}
    @Override public void extractRenderState(HydraEntity e,State s,float delta){super.extractRenderState(e,s,delta);String tree=e.tree().encode();long frame=e.mode()==HydraEntity.ACTIVE?0:e.level().getGameTime();Cache old=cache.get(e);if(old==null||old.mode()!=e.mode()||old.frame()!=frame||!old.tree().equals(tree)){old=new Cache(tree,e.mode(),frame,HydraGeometry.mesh(e));cache.put(e,old);}s.mesh=old.mesh();}
    @Override public void submit(State s,PoseStack matrices,SubmitNodeCollector collector,CameraRenderState camera){
        collector.submitCustomGeometry(matrices,RenderTypes.debugQuads(),(pose,out)->{for(var q:s.mesh)for(int i=0;i<4;i++)out.addVertex(pose,q.xyz()[i*3],q.xyz()[i*3+1],q.xyz()[i*3+2]).setColor(q.color());});
    }
}
