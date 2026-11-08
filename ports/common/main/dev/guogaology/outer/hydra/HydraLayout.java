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
        Point axis=new Point(facing.x,0,facing.z).unit(),right=new Point(axis.z,0,-axis.x);
        List<Point> cap=new ArrayList<>();
        // Forward half of the upper hemisphere: solid angle exactly pi, not a floor-clipped cap.
        for(int i=0;i<count;i++){
            double vertical=count==1?0:(i+.5)/count,horizontal=Math.sqrt(1-vertical*vertical);
            double angle=count==1?0:((i*Math.PI*(3-Math.sqrt(5)))%(2*Math.PI)-Math.PI)/2;
            cap.add(axis.scale(horizontal*Math.cos(angle)).add(right.scale(horizontal*Math.sin(angle))).add(new Point(0,vertical,0)));
        }
        List<Part> out=new ArrayList<>();int offset=0;
        for(var node:tree.roots){place(node,0,1,cap.subList(offset,offset+node.heads()),length,out);offset+=node.heads();}
        return List.copyOf(out);
    }
    private static void place(HydraTree.Node n,int parent,int depth,List<Point> dirs,double length,List<Part> out){
        Point sum=new Point(0,0,0);for(Point d:dirs)sum=sum.add(d);
        Point p=ROOT.add(sum.unit().scale(length*depth));
        out.add(new Part(n.id,parent,p,n.children.isEmpty(),n.hp));int offset=0;
        for(var child:n.children){place(child,n.id,depth+1,dirs.subList(offset,offset+child.heads()),length,out);offset+=child.heads();}
    }
    public static boolean insideBodyClearance(Point p){return Math.abs(p.x)<3.35&&Math.abs(p.z)<3.05&&p.y<5.6;}
    public static Point clearBody(Point p){
        p=new Point(p.x,Math.max(1.2,p.y),p.z);
        if(!insideBodyClearance(p))return p;
        double x=3.35-Math.abs(p.x),z=3.05-Math.abs(p.z),y=5.6-p.y;
        if(y<=x&&y<=z)return new Point(p.x,5.6,p.z);
        return x<z?new Point(Math.copySign(3.35,p.x),p.y,p.z):new Point(p.x,p.y,Math.copySign(3.05,p.z));
    }
    private HydraLayout(){}
}
