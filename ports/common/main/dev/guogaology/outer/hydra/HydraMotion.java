package dev.guogaology.outer.hydra;

import java.io.*;
import java.util.*;
import static dev.guogaology.outer.hydra.HydraLayout.*;

/** Server-owned continuous poses. Copies inherit source positions; existing IDs never re-seed. */
public final class HydraMotion {
    public static final double HEAD_RADIUS=.96, MAX_STEP=.16;
    public record Pose(int id,Point p,double yaw,double pitch,double size){}
    public record Frame(double length,List<Pose> poses,Map<Integer,Pose> byId){
        public Frame(double length,List<Pose> poses){this(length,poses,index(poses));}
        private static Map<Integer,Pose> index(List<Pose> poses){Map<Integer,Pose> out=new HashMap<>();for(Pose p:poses)out.put(p.id,p);return Map.copyOf(out);}
    }
    private static final class Body {
        int id,parent;boolean head;Point p,velocity=new Point(0,0,0);double yaw,pitch,size;int age;
        Body(int id,int parent,boolean head,Point p,double size){this.id=id;this.parent=parent;this.head=head;this.p=p;this.size=size;age=size==1?100:0;}
    }
    private final LinkedHashMap<Integer,Body> bodies=new LinkedHashMap<>();
    private Set<Integer> frozen=Set.of();
    private int freezeTicks;
    private double length=4;
    private Frame frameCache;
    private Point facing=new Point(0,0,1);
    public void reset(){frameCache=null;bodies.clear();frozen=Set.of();freezeTicks=0;length=4;}
    public void sync(HydraTree tree,Map<Integer,Integer> sources,boolean graft){
        frameCache=null;
        if(bodies.isEmpty()){
            length=HydraLayout.length(tree.heads());
            for(Part p:HydraLayout.of(tree))bodies.put(p.id(),new Body(p.id(),p.parent(),p.head(),p.point(),p.head()?0:1));
            // Initial spawn/load without motion data settles before the first visible frame.
            for(int i=0;i<240;i++)step(tree,null,false);
            return;
        }
        Map<Integer,Body> old=new HashMap<>(bodies);Set<Integer> keep=new HashSet<>();
        if(graft){frozen=Set.copyOf(old.keySet());freezeTicks=60;}
        for(Part p:HydraLayout.of(tree)){
            keep.add(p.id());Body b=old.get(p.id());
            if(b==null){Body source=old.get(sources.getOrDefault(p.id(),-1));Point origin=source!=null?source.p:graft?ROOT:old.containsKey(p.parent())?old.get(p.parent()).p:ROOT;
                b=new Body(p.id(),p.parent(),p.head(),origin,0);if(source!=null){b.yaw=source.yaw;b.pitch=source.pitch;}bodies.put(p.id(),b);
            }else{if(!b.head&&p.head()){b.size=0;b.age=0;}b.head=p.head();b.parent=p.parent();}
        }
        bodies.keySet().retainAll(keep);
    }
    public void step(HydraTree tree,Point player,boolean stopped){
        if(stopped)return;frameCache=null;
        boolean graft=freezeTicks>0;
        if(!graft)length+=clamp(HydraLayout.length(tree.heads())-length,-.05,.08);
        if(player!=null)facing=facing.mix(player.subtract(ROOT).unit(),.035).unit();
        Map<Integer,Part> desired=new HashMap<>();for(Part p:HydraLayout.of(tree,facing,length))desired.put(p.id(),p);
        List<Body> heads=bodies.values().stream().filter(b->b.head).toList();
        for(Body b:bodies.values()){
            if(graft&&frozen.contains(b.id))continue;
            Part target=desired.get(b.id);if(target==null)continue;
            Point goal=target.point();
            Point toward=goal.subtract(b.p);Point force=toward.unit().scale(Math.min(.065,toward.length()*.018));
            Point radial=b.p.subtract(ROOT).unit();
            if(b.head)for(Body other:heads)if(other!=b){
                Point delta=b.p.subtract(other.p);double distance=delta.length();
                if(distance<2.3){
                    if(distance<.001)delta=seed(b.id).subtract(seed(other.id)).unit();else delta=delta.scale(1/distance);
                    // Soft sideways separation must never block the r / 2r / 3r shells.
                    delta=delta.subtract(radial.scale(delta.dot(radial)));
                    force=force.add(delta.scale((2.3-distance)*.06));
                }
            }
            b.velocity=b.velocity.scale(.72).add(force);double speed=b.velocity.length();if(speed>MAX_STEP)b.velocity=b.velocity.scale(MAX_STEP/speed);
            Point candidate=onGrowingShell(b.p,b.p.add(b.velocity),goal.subtract(ROOT).length());
            b.p=candidate;b.age++;
            if(b.head){
                Point look=player==null?facing:player.subtract(b.p).unit();
                b.yaw+=clamp(wrap(Math.atan2(look.x(),look.z())-b.yaw),-.10,.10);
                double pitch=Math.asin(clamp(look.y(),-1,1));b.pitch+=clamp(pitch-b.pitch,-.07,.07);
                b.size=Math.min(1,b.age/28.0);
            }else b.size=Math.min(1,b.age/28.0);
        }
        if(freezeTicks>0&&--freezeTicks==0)frozen=Set.of();
    }
    /** Preserve birth positions, then grow radially and turn smoothly on the shell.
     * Radius takes precedence over collision avoidance; no hard blockers or invisible buds. */
    private static Point onGrowingShell(Point start,Point candidate,double targetRadius){
        Point old=start.subtract(ROOT),desired=candidate.subtract(ROOT);double r=old.length();
        double next=r+clamp(targetRadius-r,-.12,.12);
        if(r<1e-8)return ROOT.add(desired.unit().scale(next));
        Point a=old.unit(),b=desired.unit();double dot=clamp(a.dot(b),-1,1),angle=Math.acos(dot);
        double maxAngle=Math.acos(clamp((r*r+next*next-MAX_STEP*MAX_STEP)/(2*r*next),-1,1));
        if(angle>maxAngle&&angle>1e-9){
            Point tangent=b.subtract(a.scale(dot));if(tangent.length()<1e-8)tangent=a.cross(new Point(0,1,0));
            b=a.scale(Math.cos(maxAngle)).add(tangent.unit().scale(Math.sin(maxAngle)));
        }
        return ROOT.add(b.scale(next));
    }
    private static Point seed(int id){double a=id*2.3999632297,z=Math.sin(id*1.618);return new Point(Math.cos(a),z,Math.sin(a)).unit();}
    private static double clamp(double n,double lo,double hi){return Math.max(lo,Math.min(hi,n));}
    public static double wrap(double a){return Math.atan2(Math.sin(a),Math.cos(a));}
    public Frame frame(){if(frameCache==null)frameCache=new Frame(length,bodies.values().stream().map(b->new Pose(b.id,b.p,b.yaw,b.pitch,b.size)).toList());return frameCache;}
    public void restore(HydraTree tree,Frame frame){
        reset();Map<Integer,Pose> map=frame.byId();length=frame.length;
        for(Part p:HydraLayout.of(tree)){Pose saved=map.get(p.id());if(saved==null){reset();sync(tree,Map.of(),false);return;}
            Body b=new Body(p.id(),p.parent(),p.head(),saved.p,saved.size);b.yaw=saved.yaw;b.pitch=saved.pitch;bodies.put(b.id,b);}
    }
    public String frozenIds(){return String.join(",",frozen.stream().sorted().map(String::valueOf).toList());}
    public void restoreFrozen(String data,int ticks){
        Set<Integer> ids=new HashSet<>();if(data.length()>8000)return;
        try{for(String id:data.split(","))if(!id.isBlank()&&bodies.containsKey(Integer.parseInt(id)))ids.add(Integer.parseInt(id));}catch(NumberFormatException e){return;}
        freezeExisting(ticks,ids);
    }
    public void freezeExisting(int ticks,Set<Integer> ids){freezeTicks=ticks;frozen=Set.copyOf(ids);}
    public static Frame blend(Frame a,Frame b,double t){
        Map<Integer,Pose> old=a.byId();List<Pose> list=new ArrayList<>();
        for(Pose p:b.poses){Pose from=old.get(p.id);if(from==null)from=new Pose(p.id,p.p,p.yaw,p.pitch,0);
            list.add(new Pose(p.id,from.p.mix(p.p,t),from.yaw+wrap(p.yaw-from.yaw)*t,from.pitch+(p.pitch-from.pitch)*t,from.size+(p.size-from.size)*t));}
        return new Frame(a.length+(b.length-a.length)*t,List.copyOf(list));
    }
    /** Quantized snapshot ~15 bytes/node; sent at 5Hz, interpolated client-side. */
    public static String encode(Frame frame){try{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);out.writeByte(1);out.writeFloat((float)frame.length);out.writeShort(frame.poses.size());
        for(Pose p:frame.poses){out.writeInt(p.id);out.writeShort((int)Math.round(p.p.x()*128));out.writeShort((int)Math.round(p.p.y()*128));out.writeShort((int)Math.round(p.p.z()*128));out.writeShort((int)Math.round(wrap(p.yaw)*10000));out.writeShort((int)Math.round(p.pitch*10000));out.writeByte((int)Math.round(p.size*255));}
        return Base64.getEncoder().encodeToString(bytes.toByteArray());
    }catch(IOException e){throw new IllegalStateException(e);}}
    public static Frame decode(String data){try{
        if(data.length()>17000)throw new IOException("motion size");DataInputStream in=new DataInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data)));if(in.readUnsignedByte()!=1)throw new IOException("motion version");
        double length=in.readFloat();int count=in.readUnsignedShort();if(!Double.isFinite(length)||length<4||length>16||count>800)throw new IOException("motion bounds");
        List<Pose> poses=new ArrayList<>();Set<Integer> ids=new HashSet<>();
        for(int i=0;i<count;i++){int id=in.readInt();if(id<=0||!ids.add(id))throw new IOException("motion id");Point p=new Point(in.readShort()/128.0,in.readShort()/128.0,in.readShort()/128.0);double yaw=in.readShort()/10000.0,pitch=in.readShort()/10000.0,size=in.readUnsignedByte()/255.0;
            if(p.length()>100||Math.abs(pitch)>Math.PI/2+.001)throw new IOException("motion pose");poses.add(new Pose(id,p,yaw,pitch,size));}
        if(in.available()!=0)throw new IOException("motion tail");return new Frame(length,List.copyOf(poses));
    }catch(IOException|IllegalArgumentException e){throw new IllegalArgumentException("Invalid Hydra motion",e);}}
}
