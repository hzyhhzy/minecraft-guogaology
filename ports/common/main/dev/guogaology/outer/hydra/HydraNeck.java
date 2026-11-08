package dev.guogaology.outer.hydra;
import java.util.*;
import static dev.guogaology.outer.hydra.HydraLayout.*;

/** A flexible vertebral chain with an exact polyline length, including its end points. */
public final class HydraNeck {
    public static List<Point> curve(Point a,Point b,double length,int salt){
        double chord=b.subtract(a).length();int count=4;
        // During birth the endpoint can be farther than the currently grown length.
        length=Math.max(chord,length);
        Point axis=b.subtract(a).unit();Point bend=axis.cross(new Point(Math.sin(salt*.7),.35,Math.cos(salt*.7))).unit();
        double lo=0,hi=length;
        for(int i=0;i<20;i++){double mid=(lo+hi)/2;if(arc(a,b,bend,mid,count)>length)hi=mid;else lo=mid;}
        List<Point> out=new ArrayList<>(count+1);for(int i=0;i<=count;i++){double t=i/(double)count;out.add(a.mix(b,t).add(bend.scale(Math.sin(Math.PI*t)*(lo+hi)/2)));}
        return List.copyOf(out);
    }
    private static double arc(Point a,Point b,Point bend,double bow,int count){double total=0;Point old=a;
        for(int i=1;i<=count;i++){double t=i/(double)count;Point next=a.mix(b,t).add(bend.scale(Math.sin(Math.PI*t)*bow));total+=next.subtract(old).length();old=next;}return total;}
    private HydraNeck(){}
}
