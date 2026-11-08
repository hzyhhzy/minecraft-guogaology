package dev.guogaology.outer.hydra;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;

public final class HydraClient {
    public static void initialize(){
        EntityRendererRegistry.register(HydraContent.HYDRA,HydraRenderer::new);
        EntityRendererRegistry.register(HydraContent.HEAD,c->new EntityRenderer<HydraHeadEntity,EntityRenderState>(c){@Override public EntityRenderState createRenderState(){return new EntityRenderState();}});
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,dev.guogaology.outer.GuogaologyMod.id("hydra"),(g,t)->draw(g));
    }
    public static void draw(GuiGraphics g){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        HydraEntity boss=null;double distance=80*80;
        for(var e:mc.level.getEntitiesOfClass(HydraEntity.class,mc.player.getBoundingBox().inflate(80))){double d=e.distanceToSqr(mc.player);if(d<distance){boss=e;distance=d;}}
        if(boss==null)return;var tree=boss.tree();int width=Math.min(240,g.guiWidth()-24),x=(g.guiWidth()-width)/2,y=10;
        Component title=Component.translatable("entity.guogaology.hydra").append(" · ").append(Component.translatable(boss.mode()==HydraEntity.OVERLOAD?"hud.guogaology.hydra.overload":boss.mode()==HydraEntity.GRAFT?"hud.guogaology.hydra.transition":tree.phase==1?"hud.guogaology.hydra.first":"hud.guogaology.hydra.second"));
        g.drawString(mc.font,title,(g.guiWidth()-mc.font.width(title))/2,y,0xffe7efd2,true);
        bar(g,x,y+12,width,9,tree.healthFraction(),tree.phase==1?0xff72b4d1:0xffb7ce8d);
        int shortWidth=(width-8)/2;
        bar(g,x,y+35,shortWidth,5,(tree.cuts%4)/4f,0xffc9dba6);
        bar(g,x+shortWidth+8,y+35,shortWidth,5,tree.heads()/200f,tree.heads()>150?0xffdf976a:0xff82b5b0);
        g.drawString(mc.font,Component.translatable("hud.guogaology.hydra.copies",tree.copies()),x,y+24,0xffd7e4d0,true);
        g.drawString(mc.font,Component.translatable("hud.guogaology.hydra.heads",tree.heads()),x+shortWidth+8,y+24,0xffd7e4d0,true);
    }
    private static void bar(GuiGraphics g,int x,int y,int w,int h,float value,int color){g.fill(x-1,y-1,x+w+1,y+h+1,0xbb071315);g.fill(x,y,x+w,y+h,0xff2a3b3b);g.fill(x,y,x+Math.round(w*Math.max(0,Math.min(1,value))),y+h,color);}
    private HydraClient(){}
}
