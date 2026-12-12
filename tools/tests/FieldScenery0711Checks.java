package dev.guogaology.world;
import java.util.*;
import static dev.guogaology.world.NaturalForms.*;

/** Compare independent chunk slices with a single unbounded draw at a negative seam. */
public final class FieldScenery0711Checks {
    private record Cell(int x,int y,int z) {}
    @FunctionalInterface interface Draw {void render(VoxelBrush b,long salt);}
    private static final int X=-17,Y=73,Z=16;
    private static int shapes;
    private static void check(boolean ok,Object message){if(!ok)throw new AssertionError(message);}
    private static VoxelBrush target(Map<Cell,Integer> dst,int x0,int x1,int z0,int z1){
        return new VoxelBrush(x0,x1,-64,319,z0,z1,(x,y,z,m)->dst.put(new Cell(x,y,z),m));
    }
    private static void compare(String name,int reach,Draw draw){
        var hashes=new HashSet<Integer>();
        for(int i=0;i<16;i++){
            long salt=WorldNoise.mix(711L+i);
            var full=new HashMap<Cell,Integer>();var chunks=new HashMap<Cell,Integer>();
            draw.render(target(full,-256,256,-256,256),salt);
            check(!full.isEmpty(),name);
            for(var p:full.keySet())check(Math.max(Math.abs(p.x-X),Math.abs(p.z-Z))<=reach,name+" exceeds reach "+p);
            for(int a=Math.floorDiv(X-reach,16);a<=Math.floorDiv(X+reach,16);a++)
                for(int b=Math.floorDiv(Z-reach,16);b<=Math.floorDiv(Z+reach,16);b++)
                    draw.render(target(chunks,a*16,a*16+15,b*16,b*16+15),salt);
            check(full.equals(chunks),name+" clipping at seed "+salt);
            hashes.add(full.hashCode());shapes++;
            if(name.equals("knot"))check(Collections.frequency(full.values(),CLOUD_PEARL)==1,name);
            if(name.equals("graham")){
                for(var entry:full.entrySet()){
                    var p=entry.getKey();
                    check(p.y>=Y-1&&p.y<=Y+15,"sapling height");
                    check(entry.getValue()==POWER_BRICK||entry.getValue()==CombinatorialForms.DIGIT+3,"graham ingredient");
                }
            }
            if(name.equals("reader"))for(var p:full.keySet()){
                int lane=(salt&1)==0?p.x-X:p.z-Z;
                check((lane!=0&&lane!=1)||p.y<Y||p.y>Y+2,"blocked tape or switch access");
            }
            if(name.equals("omega")){
                check(Collections.frequency(full.values(),HYDRA_SPRIG)==omegaSprigCount(salt),"sprig count");
                for(var e:full.entrySet())if(e.getValue()==HYDRA_SPRIG){
                    var p=e.getKey();check(full.containsKey(new Cell(p.x,p.y-1,p.z)),"unsupported bud");
                }
            }
            if(name.equals("mask"))check(full.values().stream().filter(v->v>=EMOJI&&v<EMOJI+12).count()==4,"four lamps");
        }
        check(hashes.size()>1,name+" has no variation");
    }
    public static void main(String[] args){
        compare("flags",14,(b,s)->FieldBotany.brackets(b,X,Y,Z,6+Math.floorMod(s,12),5,(int)(s&3),Y-4));
        compare("Y",32,(b,s)->yTree(b,X,Y,Z,s));
        compare("omega",8,(b,s)->omegaTree(b,X,Y,Z,s));
        compare("cap",8,(b,s)->omegaMushroom(b,X,Y,Z,s));
        compare("tower",8,(b,s)->CombinatorialForms.powerTower(b,X,Y,Z,s));
        compare("wave",98,(b,s)->FieldRelics.wave(b,X,Y,Z,s));
        compare("graham",8,(b,s)->CombinatorialForms.grahamTree(b,X,Y,Z,CombinatorialForms.grahamHeight(s),s));
        compare("absence",20,(b,s)->absence(b,X,Y,Z,s));
        compare("laver",10,(b,s)->laver(b,X,Y,Z,laverHeight(s),s));
        compare("loom",36,(b,s)->yarn(b,X,Y,Z,52,(s&1)==0,s));
        compare("knot",39,(b,s)->FieldRelics.astraKnot(b,X,Y,Z,.97,s));
        compare("shell",21,(b,s)->FieldInstruments.shell(b,X,Y,Z,18,s));
        compare("reader",62,(b,s)->{
            for(int i=0;i<122;i++)
                FieldInstruments.reader(b,X+((s&1)==0?0:i-61),Y,Z+((s&1)==0?i-61:0),(s&1)==0,i,122);
        });
        compare("mask",9,(b,s)->understoryTree(b,X,Y,Z,15,s&~1L,true));
        compare("roots",9,(b,s)->understoryTree(b,X,Y,Z,15,s,false));
        for(boolean scg:new boolean[]{false,true})for(int i=0;i<48;i++){
            long salt=WorldNoise.mix(i+821);
            int h=24+i%35;
            var graph=CombinatorialForms.resourceTree(salt,scg,h);
            var cells=new HashMap<Cell,Integer>();
            CombinatorialForms.drawGraph(target(cells,-256,256,-256,256),X,Y,Z,h,salt,scg);
            for(var node:graph.nodes()){
                var pos=new Cell(X+(int)Math.round(node.x()*h),Y+(int)Math.round(node.y()*h),Z+(int)Math.round(node.z()*h));
                check(cells.get(pos)==(scg?SCG_NODE:CombinatorialForms.LABEL+node.label()),"lost graph centre");
            }
        }
        System.out.println("FIELD_SCENERY_OK "+shapes+" whole / sliced drawings");
    }
}
