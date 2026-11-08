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
    @Override protected AABB getBoundingBoxForCulling(HydraEntity e){return e.getBoundingBox().inflate(68,72,68);}
    @Override public void extractRenderState(HydraEntity e,State s,float delta){super.extractRenderState(e,s,delta);String tree=e.tree().encode();long frame=(long)Math.floor((e.tickCount+delta)*2);Cache old=cache.get(e);if(old==null||old.mode()!=e.mode()||old.frame()!=frame||!old.tree().equals(tree)){old=new Cache(tree,e.mode(),frame,HydraGeometry.mesh(e,delta));cache.put(e,old);}s.mesh=old.mesh();}
    @Override public void submit(State s,PoseStack matrices,SubmitNodeCollector collector,CameraRenderState camera){
        collector.submitCustomGeometry(matrices,RenderTypes.entityCutout(dev.guogaology.outer.GuogaologyMod.id("textures/entity/hydra.png")),(pose,out)->{HydraGeometry.emit(s.mesh,pose,out,s.lightCoords);});
    }
}
