package dev.guogaology.outer.hydra;

import java.util.*;
import static dev.guogaology.outer.hydra.HydraLayout.*;

/** Soft contact of heads, collars and all four neck sections. No hard length constraints. */
public final class HydraAvoidance {
    private record Cell(int x,int y,int z){}
    private record Probe(int owner,int parent,Point p,double radius,double weight){}
    private final Map<Cell,List<Probe>> cells=new HashMap<>();
    private final Map<Integer,List<Probe>> probes=new HashMap<>();
    private static Cell cell(Point p){return new Cell((int)Math.floor(p.x()/2.5),(int)Math.floor(p.y()/2.5),(int)Math.floor(p.z()/2.5));}
    public HydraAvoidance(List<Part> parts,HydraMotion.Frame frame){
        for(Part part:parts){
            var pose=frame.byId().get(part.id());if(pose==null)continue;
            var parent=frame.byId().get(part.parent());Point a=parent==null?ROOT:parent.p(),b=pose.p();
            double grown=Math.max(b.subtract(a).length()*1.035,frame.length()*pose.size());
            var curve=HydraNeck.curve(a,b,grown,pose.curveSeed());List<Probe> list=new ArrayList<>();
            for(int i=1;i<=4;i++){
                Point p=curve.get(i);if(p.subtract(ROOT).length()<3.5)continue;
                Probe probe=new Probe(part.id(),part.parent(),p,i==4?(part.head()?1.15:.75):.52,i/4.0);
                list.add(probe);cells.computeIfAbsent(cell(p),key->new ArrayList<>()).add(probe);
            }
            probes.put(part.id(),list);
        }
    }
    public Point force(int id,Point endpoint){
        Point force=new Point(0,0,0),radial=endpoint.subtract(ROOT).unit();
        for(Probe a:probes.getOrDefault(id,List.of())){
            Cell c=cell(a.p);
            for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){
                for(Probe b:cells.getOrDefault(new Cell(c.x+x,c.y+y,c.z+z),List.of())){
                    if(a.owner==b.owner||a.parent==b.owner||b.parent==a.owner)continue;
                    Point delta=a.p.subtract(b.p);double d=delta.length(),range=a.radius+b.radius;if(d>=range)continue;
                    if(d<.001)delta=seed(a.owner).subtract(seed(b.owner)).unit();else delta=delta.scale(1/d);
                    delta=delta.subtract(radial.scale(delta.dot(radial)));
                    force=force.add(delta.scale((range-d)*.055*a.weight*b.weight));
                }
            }
        }
        double n=force.length();return n>.15?force.scale(.15/n):force;
    }
    private static Point seed(int id){double a=id*2.3999632297;return new Point(Math.cos(a),Math.sin(id*1.618),Math.sin(a)).unit();}
}
