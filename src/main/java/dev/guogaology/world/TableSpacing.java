package dev.guogaology.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static dev.guogaology.world.NaturalScenery.Site;
import static dev.guogaology.world.NaturalScenery.Table;

/**
 * Reserve playable triangles before probing complete objects at their final sites.
 * Tables use fixed grid anchors. Architecture can veto a table but cannot displace
 * one across a cell boundary, so the dependency graph ends at the table lottery.
 */
final class TableSpacing {
    private TableSpacing() {}
    private static final Map<Site,Boolean> WINNERS=new ConcurrentHashMap<>();
    private static final int CELL=SceneryDistribution.TABLE_CELL;
    private static final int PAD=2;
    static void clear(){WINNERS.clear();}

    static boolean wins(Site s) {
        if(s.kind()!=4 || s.floor()==Integer.MIN_VALUE)return false;
        if(WINNERS.size()>16384)clear();
        return WINNERS.computeIfAbsent(s,TableSpacing::winner);
    }
    private static boolean winner(Site s){
        Table t=NaturalScenery.table(s);
        if(t.base()==Integer.MIN_VALUE)return false;
        int radius=radius(t)+SceneryDistribution.TABLE_REACH;
        for(int i=Math.floorDiv(s.x()-radius,CELL);i<=Math.floorDiv(s.x()+radius,CELL);i++)
            for(int j=Math.floorDiv(s.z()-radius,CELL);j<=Math.floorDiv(s.z()+radius,CELL);j++){
                var other=NaturalScenery.site(s.seed(),CELL,i,j,false);
                if(other.kind()!=4||other.floor()==Integer.MIN_VALUE)continue;
                int order=Long.compareUnsigned(other.salt(),s.salt());
                if(order>0 || order==0 && (other.x()>s.x() || other.x()==s.x() && other.z()>=s.z()))continue;
                int separation=radius(t)+radius(NotationCatalog.table(other.salt()).size());
                if(Math.abs(s.x()-other.x())<=separation && Math.abs(s.z()-other.z())<=separation
                        && NaturalScenery.table(other).base()!=Integer.MIN_VALUE)return false;
            }
        return true;
    }
    private static int radius(int n){return (n+1)/2+1+PAD;}
    private static int radius(Table t){return radius(t.pattern().size());}

    static List<Table> nearby(Site site,int reach) {
        int span=reach+SceneryDistribution.TABLE_REACH;
        List<Table> matches=null;
        for(int i=Math.floorDiv(site.x()-span,CELL);i<=Math.floorDiv(site.x()+span,CELL);i++)
            for(int j=Math.floorDiv(site.z()-span,CELL);j<=Math.floorDiv(site.z()+span,CELL);j++){
                var s=NaturalScenery.site(site.seed(),CELL,i,j,false);
                if(!wins(s))continue;
                var table=NaturalScenery.table(s);
                if(Math.abs(site.x()-s.x())>radius(table)+reach || Math.abs(site.z()-s.z())>radius(table)+reach)continue;
                if(SceneryPlacement.architectural(s,SceneryDistribution.TABLE_PASS)==null)continue;
                if(matches==null)matches=new ArrayList<>();
                matches.add(table);
            }
        return matches==null?List.of():matches;
    }

    // Inverse of tableCell: do not reserve a giant square on either side of a
    // one-block-thick upright diagram. Include the rim, digits, walking room and legs.
    static boolean reserved(Table t,int x,int y,int z){
        int n=t.pattern().size(),u=x-t.site().x(),v=z-t.site().z();
        for(int i=0;i<t.turn();i++){int old=u;u=v;v=-old;}
        int col=n/2+(t.mirror()?-u:u);
        int row=t.vertical()?t.base()+n-y:n/2+v;
        if(t.vertical()?Math.abs(v)>PAD:y>t.base()+3)return false;
        if(t.vertical()&&row>n+PAD) {
            if(Math.abs(v)>1)return false;
            for(int i=col-1;i<=col+1;i++)if(LaverTableShape.uprightPost(n,i))return true;
            return false;
        }
        if(row<1-PAD || row>n+PAD || col< -1-PAD || col>Math.min(n,row+PAD)+1+PAD)return false;
        if(t.vertical()||y>=t.base()-3)return true;
        // Only supports need a reservation all the way down to the ground.
        int back=n-1;
        return Math.abs(row-1)<=1 && Math.abs(col)<=1 ||
                Math.abs(row-back)<=1 && (Math.abs(col-1)<=1 || Math.abs(col-(back-1))<=1);
    }

    /** Raise the complete diagram over small interpolated bumps. Reject a steep
     * cliff, a blocked front or a low ceiling instead of clipping part of a row. */
    static int clearBase(Table t,int roof) {
        int n=t.pattern().size(),y=t.base(),top=Math.min(y+12,roof-4-(t.vertical()?n:1));
        if(y>top)return Integer.MIN_VALUE;
        var terrain=new TerrainSamples(t.site().seed(),false);
        for(int row=1;row<=n;row++)for(int col=-1;col<=row+1;col++){
            var p=NaturalScenery.tableCell(t,row,col);
            int x=p.getX(),z=p.getZ(),dy=p.getY()-t.base();
            if(y<65 && WaterField.sample(t.site().seed(),x,z,false,BiomeRegions.weights(t.site().seed(),x,z)).fluid())
                y=Math.max(y,65-dy);
            if(y>top)return Integer.MIN_VALUE;
            if(t.vertical()) {
                int dx=t.turn()&1;
                for(int side=-1;side<=1;side++) {
                    while(terrain.density(x+dx*side,y+dy,z+(1-dx)*side)>0)
                        if(++y>top)return Integer.MIN_VALUE;
                }
            } else {
                while(terrain.density(x,y-1,z)>0 || terrain.density(x,y,z)>0)
                    if(++y>top)return Integer.MIN_VALUE;
            }
        }
        for(int row=1;row<=n;row++)for(int col=-1;col<=row+1;col++){
            var p=NaturalScenery.tableCell(t,row,col);
            int x=p.getX(),z=p.getZ();
            if(t.vertical()){
                int dx=t.turn()&1;
                for(int side=-1;side<=1;side++)
                    if(terrain.density(x+dx*side,y+n-row,z+(1-dx)*side)>0)return Integer.MIN_VALUE;
            }else for(int k=-1;k<=2;k++)if(terrain.density(x,y+k,z)>0)return Integer.MIN_VALUE;
        }
        // A table on an island lip can appear level but lack ground under a post.
        for(var foot:LaverTableShape.supports(n,t.vertical())){
            var p=NaturalScenery.tableCell(t,foot[0],foot[1]);
            int x=p.getX(),z=p.getZ(),bottom=y-2;
            while(bottom>=Math.max(-61,y-60) && (terrain.density(x,bottom,z)<=0 || terrain.density(x,bottom-1,z)<=0))bottom--;
            if(bottom<Math.max(-61,y-60))return Integer.MIN_VALUE;
        }
        return y;
    }
}
