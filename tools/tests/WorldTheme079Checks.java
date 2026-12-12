package dev.guogaology.world;

import dev.guogaology.survival.*;
import java.util.*;

/** Standalone Java 21 check. No Minecraft registries or existing save needed. */
public final class WorldTheme079Checks {
    private static final long FIELD_SEED=-1033774853888724552L; // 26.3 world 613025
    private static int checks;
    private static void require(boolean ok,String reason){
        if(!ok)throw new AssertionError(reason);
        checks++;
    }

    // Coordinates recorded from the 0.7.8 client. These positions predate the
    // new ground relief and must not slide when an adjacent chunk is revisited.
    private static void locations(){
        int[][] samples={
                {2036,53,300,2},{96,65,-1337,2},{539,108,1246,0},{-468,91,-111,1},
                {-273,75,2167,2},{673,74,3172,0},{-178,0,168,1},{-484,92,1691,2}};
        for(var theme:SurvivalTheme.values()){
            int[] v=samples[theme.ordinal()];
            int step=SanctuaryPlacement.SPACING;
            var site=new SanctuaryPlacement.Sampler(FIELD_SEED,theme.underworld())
                    .find(Math.floorDiv(v[0],step),Math.floorDiv(v[2],step));
            require(site!=null&&site.theme()==theme&&site.x()==v[0]&&site.y()==v[1]
                    &&site.z()==v[2]&&(site.hash()&3)==v[3],"siting: "+theme);
            var piers=SanctuaryFoundations.plan(FIELD_SEED,v[0],v[1],v[2],theme,v[3]);
            for(var p:piers){
                var bounds=p.bounds();
                p.draw(new VoxelBrush(v[0]-100,v[0]+100,-64,319,v[2]-100,v[2]+100,(x,y,z,m)->{
                    require(bounds.contains(x,y,z)&&y<v[1],"pier outside reservation");
                    require(Math.abs(x-v[0])<=70&&Math.abs(z-v[2])<=70,"pier outside render radius");
                }));
            }
        }
    }

    private record Voxel(int x,int y,int z){}
    private static final Set<Integer> BUILDING=Set.of(NaturalForms.SANDSTONE,NaturalForms.RED_SANDSTONE,
            NaturalForms.CRYSTAL,NaturalForms.Y_WOOD,NaturalForms.Y_LEAF,NaturalForms.YARN_CYAN,
            NaturalForms.YARN_WHITE,NaturalForms.ABSENCE_GLASS,NaturalForms.BIRCH_WOOD,NaturalForms.SCG_EDGE,
            NaturalForms.LAVER,NaturalForms.LAVER_VEIN,AstraCity.WHITE,AstraCity.MINT,AstraCity.MINT_GLASS,
            AstraCity.LIGHT,UnderworldScenery.SMOKED_GLASS);
    private static void figures(){
        int count=0;
        var pass=SceneryDistribution.passes(false).stream().filter(p->p.form()==SceneryDistribution.Form.FIGURE).findFirst().orElseThrow();
        for(int k:BiomeRegions.SUNNY_KINDS)for(int i=0;i<16;i++){
            int x=i-16,z=15-i;
            long salt=WorldNoise.mix(30469L+i);
            var whole=new HashMap<Voxel,Integer>();
            var tiles=new HashMap<Voxel,Integer>();
            WildFigures.draw(new VoxelBrush(-96,96,-64,319,-96,96,(a,b,c,m)->{
                require(BUILDING.contains(m),"unplanned material");
                require(Math.abs(a-x)<=pass.reach()&&Math.abs(c-z)<=pass.reach(),"outside reach");
                whole.put(new Voxel(a,b,c),m);
            }),k,x,100,z,salt);
            for(int a=32;a>=-48;a-=16)for(int c=-32;c<=32;c+=16)
                WildFigures.draw(new VoxelBrush(a,a+15,-64,319,c,c+15,
                        (u,v,w,m)->tiles.put(new Voxel(u,v,w),m)),k,x,100,z,salt);
            require(!whole.isEmpty()&&whole.equals(tiles),"chunk slices: "+k+"/"+i);
            count++;
        }
        System.out.println("tile comparisons="+count);
    }
    private static void relief(){
        long[] seeds={0,-303L,FIELD_SEED};
        for(int k:BiomeRegions.SUNNY_KINDS){
            double lo=0,hi=0;
            for(long seed:seeds)for(int x=-480;x<480;x+=9)for(int z=-480;z<480;z+=11){
                double a=ThemeRelief.offset(seed,k,x,z,.1,-.2,.3);
                double b=ThemeRelief.offset(seed,k,x,z,.1,-.2,.3);
                require(a==b&&Math.abs(a)<85,"terrain offset");
                lo=Math.min(a,lo);hi=Math.max(a,hi);
            }
            require(hi-lo>12,"flat biome: "+k);
        }
        for(int k:new int[]{0,4,5,6,8,-1}){
            double peak=0;
            for(int x=-480;x<480;x+=4)for(int z=-480;z<480;z+=4){
                double h=ThemeRelief.foothill(FIELD_SEED,k,x,z);
                require(h>=0&&h<18,"outer excursion");peak=Math.max(peak,h);
            }
            require(k<0?peak==0:peak>=4,"missing foothill or changed LHO");
        }
    }
    // Start at the height of the exterior terrain and walk back to the
    // existing doorway. Every step needs both a head cell and a foot cell.
    private static void entrances(){
        for(int rise=-128;rise<=128;rise++)for(int r=0;r<4;r++){
            var stairs=new SanctuaryApproach(-13,-29,r,140,140+rise);
            var reserved=stairs.bounds();
            var solid=new HashSet<Voxel>();
            stairs.draw(new VoxelBrush(-64,64,-64,319,-64,64,(x,y,z,m)->{
                require(reserved.contains(x,y,z),"unreserved stair");
                if(m!=SanctuaryLayout.AIR)solid.add(new Voxel(x,y,z));
            }));
            int dx=new int[]{0,-1,0,1}[r],dz=new int[]{1,0,-1,0}[r];
            var entrance=new Voxel(-13+dx,140,-29+dz);
            var landing=new Voxel(-13+dx*10,140+rise,-29+dz*10);
            var q=new ArrayDeque<Voxel>();
            var seen=new HashSet<Voxel>();
            q.add(landing);
            while(!q.isEmpty()){
                var here=q.remove();
                if(seen.contains(here)||!solid.contains(here)
                        ||solid.contains(new Voxel(here.x,here.y+1,here.z))
                        ||solid.contains(new Voxel(here.x,here.y+2,here.z)))continue;
                seen.add(here);
                for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)if(Math.abs(i)+Math.abs(j)==1)
                    for(int h=-1;h<=1;h++){
                        if(h>0&&solid.contains(new Voxel(here.x,here.y+3,here.z)))continue;
                        if(h<0&&solid.contains(new Voxel(here.x+i,here.y+2,here.z+j)))continue;
                        q.add(new Voxel(here.x+i,here.y+h,here.z+j));
                    }
            }
            require(seen.contains(entrance),"unreachable approach rise="+rise+" r="+r);
        }
    }
    public static void main(String[] args){
        locations();figures();relief();entrances();
        System.out.println("WORLD_THEME_079_OK checks="+checks);
    }
}
