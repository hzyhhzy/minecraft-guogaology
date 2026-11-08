package dev.guogaology.outer.hydra;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
public final class HydraRenderer extends EntityRenderer<HydraEntity>{
    public HydraRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=0;}
    @Override public ResourceLocation getTextureLocation(HydraEntity e){return dev.guogaology.outer.GuogaologyMod.id("textures/entity/hydra.png");}
    @Override public boolean shouldRender(HydraEntity e,Frustum f,double x,double y,double z){return f.isVisible(e.getBoundingBox().inflate(68,72,68));}
    @Override public void render(HydraEntity e,float yaw,float delta,PoseStack matrices,MultiBufferSource buffers,int light){
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(e)));var pose=matrices.last();
        HydraGeometry.emit(HydraGeometry.mesh(e,delta),pose,out,light);
    }
}
