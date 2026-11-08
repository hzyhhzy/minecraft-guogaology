package dev.guogaology.outer.hydra;

import java.util.*;

/** Depth-indexed spherical shells, spread over a quarter-sphere cap facing the player. */
public final class HydraLayout {
    public record Point(double x,double y,double z){
        public Point mix(Point b,double t){return add(b.subtract(this).scale(t));}
        public Point add(Point b){return new Point(x+b.x,y+b.y,z+b.z);}
        public Point subtract(Point b){return new Point(x-b.x,y-b.y,z-b.z);}
        public Point scale(double n){return new Point(x*n,y*n,z*n);}
        public double dot(Point b){return x*b.x+y*b.y+z*b.z;}
        public Point cross(Point b){return new Point(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
        public double length(){return Math.sqrt(dot(this));}
        public Point unit(){double d=length();return d<1e-9?new Point(0,0,1):scale(1/d);}
        public double distanceSquared(Point b){return subtract(b).dot(subtract(b));}
    }
    public record Part(int id,int parent,Point point,boolean head,double hp){}
    public static final Point ROOT=new Point(0,3.2,0);
    public static final double LINK=.5, SPACING=2.0;
    // Hexagonal centre spacing d has cell area sqrt(3)*d²/2. A quarter sphere is pi*r².
    // The five-block torso plus rotating head clearance requires room around its corners.
    public static int sections(int heads){return 4;}
    public static double length(int heads){return Math.max(4.8,1+Math.sqrt(Math.max(1,heads)*Math.sqrt(3)*SPACING*SPACING/(2*Math.PI)));}
    public static List<Part> of(HydraTree tree){return of(tree,new Point(0,0,1),length(tree.heads()));}
    public static List<Part> of(HydraTree tree,Point facing,double length){
        int count=tree.heads();if(count==0)return List.of();
        Point axis=facing.unit(),right=Math.abs(axis.y())>.999?new Point(1,0,0):new Point(axis.z(),0,-axis.x()).unit();
        Point up=axis.cross(right).unit();List<Point> cap=new ArrayList<>();
        // A 60-degree cap has solid angle pi. Both yaw and pitch follow the player.
        for(int i=0;i<count;i++){
            double forward=count==1?1:.5+.5*(i+.5)/count,side=Math.sqrt(1-forward*forward),angle=i*Math.PI*(3-Math.sqrt(5));
            cap.add(axis.scale(forward).add(right.scale(side*Math.cos(angle))).add(up.scale(side*Math.sin(angle))));
        }
        List<Part> out=new ArrayList<>();int offset=0;
        for(var node:tree.roots){place(node,0,1,cap.subList(offset,offset+node.heads()),length,out);offset+=node.heads();}
        return List.copyOf(out);
    }
    private static void place(HydraTree.Node n,int parent,int depth,List<Point> dirs,double length,List<Part> out){
        Point sum=new Point(0,0,0);for(Point d:dirs)sum=sum.add(d);
        Point p=ROOT.add(aboveFloor(sum.unit(),length*depth).scale(length*depth));
        out.add(new Part(n.id,parent,p,n.children.isEmpty(),n.hp));int offset=0;
        for(var child:n.children){place(child,n.id,depth+1,dirs.subList(offset,offset+child.heads()),length,out);offset+=child.heads();}
    }
    /** Preserve layer radius while keeping a target head above the root's ground plane. */
    public static Point aboveFloor(Point direction,double radius){
        double floor=(1.2-ROOT.y())/Math.max(.001,radius);
        if(direction.y()>=floor||floor<=-1)return direction;
        double horizontal=Math.sqrt(1-floor*floor);Point side=new Point(direction.x(),0,direction.z()).unit();
        return new Point(side.x()*horizontal,floor,side.z()*horizontal);
    }
    private HydraLayout(){}
}
