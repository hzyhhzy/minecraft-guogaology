package dev.guogaology.outer.hydra;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
public final class HydraRenderer extends EntityRenderer<HydraEntity>{
    public HydraRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=0;}
    @Override public ResourceLocation getTextureLocation(HydraEntity e){return ResourceLocation.withDefaultNamespace("textures/misc/white.png");}
    @Override public boolean shouldRender(HydraEntity e,Frustum f,double x,double y,double z){return f.isVisible(e.getBoundingBox().inflate(16,28,16));}
    @Override public void render(HydraEntity e,float yaw,float delta,PoseStack matrices,MultiBufferSource buffers,int light){
        var out=buffers.getBuffer(RenderType.debugQuads());var pose=matrices.last();
        for(var q:HydraGeometry.mesh(e))for(int i=0;i<4;i++)out.addVertex(pose,q.xyz()[i*3],q.xyz()[i*3+1],q.xyz()[i*3+2]).setColor(q.color());
    }
}
