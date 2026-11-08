package dev.guogaology.outer.hydra;

import java.util.*;

/** A three-dimensional shell with a lower opening for the broad rooted body. */
public final class HydraLayout {
    public record Point(double x,double y,double z){
        public Point mix(Point b,double t){return new Point(x+(b.x-x)*t,y+(b.y-y)*t,z+(b.z-z)*t);}
        public double distanceSquared(Point b){double a=x-b.x,c=y-b.y,d=z-b.z;return a*a+c*c+d*d;}
        double axis(int axis){return axis==0?x:axis==1?y:z;}
    }
    public record Part(int id,int parent,Point point,boolean head,double hp){}
    public static final Point ROOT=new Point(0,3.2,0);
    public static List<Part> of(HydraTree tree){
        int heads=tree.heads();if(heads==0)return List.of();
        List<Point> shell;
        if(heads==1)shell=List.of(new Point(0,4.0,4.5));
        else{
            double radius=Math.max(4.5,.58*Math.sqrt(heads));
            // Leave space for both phase silhouettes, including horns and jaws.
            do{shell=shell(heads,radius);radius+=.1;}while(shell.stream().anyMatch(HydraLayout::insideBodyClearance));
        }
        List<Part> out=new ArrayList<>();siblings(tree.roots,0,1,shell,out);return List.copyOf(out);
    }
    public static boolean insideBodyClearance(Point p){return Math.abs(p.x)<3.5&&Math.abs(p.z)<3.2&&p.y<5.3;}
    private static List<Point> shell(int count,double radius){
        List<Point> points=new ArrayList<>(count);double golden=Math.PI*(3-Math.sqrt(5));
        for(int i=0;i<count;i++){
            double vertical=1-1.8*(i+.5)/count,horizontal=Math.sqrt(1-vertical*vertical),angle=i*golden;
            points.add(new Point(Math.sin(angle)*horizontal*radius,radius+1.8+vertical*radius,Math.cos(angle)*horizontal*radius));
        }return points;
    }
    private static void siblings(List<HydraTree.Node> nodes,int parent,int depth,List<Point> points,List<Part> out){
        List<Point> ordered=new ArrayList<>(points);
        if(nodes.size()>1){
            int axis=0;double longest=-1;
            for(int a=0;a<3;a++){double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;for(Point p:points){lo=Math.min(lo,p.axis(a));hi=Math.max(hi,p.axis(a));}if(hi-lo>longest){longest=hi-lo;axis=a;}}
            final int sortAxis=axis;ordered.sort(Comparator.comparingDouble(p->p.axis(sortAxis)));
        }
        int offset=0;for(HydraTree.Node node:nodes){int size=node.heads();List<Point> group=ordered.subList(offset,offset+size);place(node,parent,depth,group,out);offset+=size;}
    }
    private static int height(HydraTree.Node n){int height=0;for(var c:n.children)height=Math.max(height,height(c));return height+1;}
    private static void place(HydraTree.Node n,int parent,int depth,List<Point> group,List<Part> out){
        boolean head=n.children.isEmpty();Point p;
        if(head)p=group.getFirst();
        else{double x=0,y=0,z=0;for(Point v:group){x+=v.x;y+=v.y;z+=v.z;}Point center=new Point(x/group.size(),y/group.size(),z/group.size());p=ROOT.mix(center,depth/(double)(depth+height(n)-1));}
        out.add(new Part(n.id,parent,p,head,n.hp));if(!head)siblings(n.children,n.id,depth+1,group,out);
    }
    private HydraLayout(){}
}
