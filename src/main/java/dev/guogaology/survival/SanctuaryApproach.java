package dev.guogaology.survival;

import dev.guogaology.world.TerrainField;
import dev.guogaology.world.VoxelBrush;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static dev.guogaology.survival.SanctuaryLayout.*;

/**
 * A gateway fitted to the real surface just beyond the old door. The first
 * and last two rows are level landings. An odd number of alternating flights
 * ends on the street side, even when the stairs climb out of a buried hall.
 */
public record SanctuaryApproach(int x,int z,int rotation,int door,int street){
    private record Key(long seed,int x,int y,int z,SurvivalTheme theme,int rotation){}
    private static final ConcurrentHashMap<Key,Optional<SanctuaryApproach>> CACHE=new ConcurrentHashMap<>();
    private static final int RUN=7,END=10;

    public static SanctuaryApproach plan(long seed,int x,int y,int z,SurvivalTheme theme,int rotation){
        if(theme==SurvivalTheme.ABSENCE||theme.underworld())return null;
        if(CACHE.size()>2048)CACHE.clear();
        return CACHE.computeIfAbsent(new Key(seed,x,y,z,theme,rotation),SanctuaryApproach::create).orElse(null);
    }
    private static Optional<SanctuaryApproach> create(Key k){
        var layout=SanctuaryLayout.of(k.theme);
        int door=k.y+layout.entrance.y(),d=layout.depth/2;
        var base=new SanctuaryApproach(k.x,k.z,k.rotation,door,door);
        var column=TerrainField.column(k.seed,base.wx(0,d+END+1),base.wz(0,d+END+1),false);
        int top=column.surface(false,door+1);
        if(top==Integer.MIN_VALUE||top< -56||top>309)return Optional.empty();
        int street=column.water.submerged(top-1)?column.water.level():top-1;
        return Optional.of(new SanctuaryApproach(base.wx(0,d),base.wz(0,d),k.rotation,door,street));
    }
    private int wx(int u,int v){return x+switch(rotation){case 1->-v;case 2->-u;case 3->v;default->u;};}
    private int wz(int u,int v){return z+switch(rotation){case 1->u;case 2->-v;case 3->-u;default->v;};}
    public SanctuarySpace.Bounds bounds(){
        int a=wx(-5,1),b=wx(5,END),c=wz(-5,1),d=wz(5,END);
        return new SanctuarySpace.Bounds(Math.min(a,b),Math.min(door,street)-2,Math.min(c,d),
                Math.max(a,b),Math.max(door,street)+7,Math.max(c,d));
    }
    private void box(VoxelBrush b,int u,int y,int v,int uu,int yy,int vv,byte material){
        int a=wx(u,v),d=wx(uu,vv),e=wz(u,v),f=wz(uu,vv);
        b.box(Math.min(a,d),y,Math.min(e,f),Math.max(a,d),yy,Math.max(e,f),material);
    }
    private int step(int i,int n){return door+(int)Math.round((street-door)*i/(double)n);}
    public void draw(VoxelBrush b){
        int lo=Math.min(street,door),hi=Math.max(street,door);
        int flights=Math.max(1,(hi-lo+RUN-1)/RUN)|1;
        // The retaining walls keep a cut dry. Leave the upper end open to the sky.
        box(b,-4,lo-2,1,4,lo-1,END,MAIN);
        box(b,-3,lo,1,3,hi+7,END,AIR);
        for(int sign:new int[]{-1,1}){
            int x=sign*4;
            box(b,x,lo-2,1,x,hi,END,MAIN);
            for(int v:new int[]{1,END}){
                box(b,x,lo-1,v,x,hi+5,v,TRIM);
                box(b,x-1,hi+4,v,x+1,hi+4,v,TRIM);
                box(b,x,hi+5,v,x,hi+5,v,LIGHT);
            }
            for(int y=lo+3;y<hi;y+=8){
                box(b,x,y,2,x,y,9,TRIM);
                box(b,x,y,5,x,y,6,LIGHT);
            }
        }
        if(flights>1){
            box(b,0,lo-1,3,0,hi,8,TRIM);
            if(door<street)box(b,-3,lo+5,1,3,hi,1,MAIN);
            else box(b,-3,lo+5,END,3,hi,END,MAIN);
        }
        for(int i=0;i<=flights;i++){
            int y=step(i,flights),v=i%2==0?1:9;
            box(b,-3,y,v,3,y,v+1,FLOOR);
            if(i==flights)break;
            int x=i%2==0?-3:1;
            for(int j=1;j<RUN;j++){
                int h=step(i*RUN+j,flights*RUN),s=i%2==0?2+j:9-j;
                box(b,flights==1?-3:x,h,s,flights==1?3:x+2,h,s,FLOOR);
                if(flights==1)box(b,-3,lo-1,s,3,h-1,s,MAIN);
            }
        }
        // Two coloured lintels anchor the outer mouth in its own palette.
        int end=street>=door?END:1;
        box(b,-4,hi+5,end,4,hi+5,end,TRIM);
        box(b,-1,hi+5,end,1,hi+5,end,LIGHT);
        box(b,-2,hi+6,end,2,hi+6,end,MAIN);
    }
}
