package dev.guogaology.outer.hydra;

import java.nio.file.*;
import java.util.*;

/** Executable rules/geometry regression, no game bootstrap required. */
public final class HydraRulesCheck {
    static int checks;
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);checks++;}
    static boolean separateHeads(HydraLayout.Point a,HydraLayout.Point b){
        if(Math.abs(a.y()-b.y())>=.98)return true;
        double ya=Math.atan2(a.x(),a.z()),yb=Math.atan2(b.x(),b.z());
        double[] ar={Math.cos(ya),-Math.sin(ya)},af={Math.sin(ya),Math.cos(ya)},br={Math.cos(yb),-Math.sin(yb)},bf={Math.sin(yb),Math.cos(yb)};
        double dx=a.x()+.132*af[0]-b.x()-.132*bf[0],dz=a.z()+.132*af[1]-b.z()-.132*bf[1];
        for(double[] axis:new double[][]{ar,af,br,bf}){
            double ra=.54*Math.abs(ar[0]*axis[0]+ar[1]*axis[1])+.604*Math.abs(af[0]*axis[0]+af[1]*axis[1]);
            double rb=.54*Math.abs(br[0]*axis[0]+br[1]*axis[1])+.604*Math.abs(bf[0]*axis[0]+bf[1]*axis[1]);
            if(Math.abs(dx*axis[0]+dz*axis[1])>=ra+rb)return true;
        }return false;
    }
    static String shape(HydraTree.Node n){return (n.hp==(long)n.hp?Long.toString((long)n.hp):Double.toString(n.hp))+"["+String.join(",",n.children.stream().map(HydraRulesCheck::shape).toList())+"]";}
    static String shape(HydraTree t){return String.join(",",t.roots.stream().map(HydraRulesCheck::shape).toList());}
    static HydraTree fixture(int count,int cuts,boolean fork){
        StringBuilder b=new StringBuilder(cuts+"/1/1024/1000/0;");int id=1;
        if(fork){b.append("1,0,50;2,1,1;");id=3;count--;}
        for(int i=0;i<count;i++)b.append(id++).append(",0,4;");
        return HydraTree.decode(b.toString());
    }
    public static void main(String[] args)throws Exception{
        HydraTree t=new HydraTree();check(t.mass()==1024&&t.heads()==1,"initial 1024/one head");
        check(!t.hit(1,100000).accepted(),"neck unattackable");
        check(!t.hit(3,Double.NaN).accepted(),"NaN rejected");
        check(t.hit(3,16).accepted()&&t.cuts==0&&t.find(3).hp==48,"wound only");
        check(t.hit(3,48).severed()&&t.cuts==1&&shape(t).equals("768[96[],96[]]"),"first lethal split");
        var ids=t.nodes().stream().filter(n->n.children.isEmpty()).map(n->n.id).toList();
        t.hit(ids.get(0),.5);t.hit(ids.get(1),.25);
        check(t.find(ids.get(0)).hp==95.5&&t.find(ids.get(1)).hp==95.75,"multiple persistent wounds");
        check(HydraTree.decode(t.encode()).encode().equals(t.encode()),"fractional save roundtrip");
        t=fixture(199,0,true);var h=t.hit(2,1);
        check(!h.overload()&&!t.overloaded&&t.heads()==200,"exactly 200 ordinary copy remains active");
        t=fixture(200,0,true);int next=t.nextId;h=t.hit(2,1);
        check(h.overload()&&t.heads()==200&&t.find(2)==null&&t.find(1).hp==50&&t.nextId==next,"201 preflight: retain cut, no copy allocation");
        t=fixture(101,0,false);h=t.hit(1,4);
        check(h.grafted()&&!h.overload()&&t.heads()==200&&t.mass()==800,"200 phase copy remains active, total 2H");
        check(t.baseline==800&&t.healthFraction()==1,"phase baseline");
        t=HydraTree.decode("0/1/1024/10/0;1,0,1;2,0,1;");t.hit(1,1);
        check(t.mass()==2&&t.roots.get(0).hp==1&&t.roots.get(1).hp==.5&&t.roots.get(1).children.get(0).hp==.5,"phase halves both new neck and copy, no upward rounding");
        t=fixture(102,0,false);next=t.nextId;h=t.hit(1,4);
        check(h.overload()&&!h.grafted()&&t.heads()==101&&t.nextId==next,"202 phase copy preflight");
        check(!t.hit(2,4).accepted(),"overload invulnerable tree");
        t.reset();check(t.mass()==1024&&t.phase==1&&!t.overloaded&&t.cuts==0,"reset all state");
        t.baseline=1;check(t.healthFraction()==1,"bar clamps surplus HP");
        check(HydraTree.sonicPerHead(1)==.25&&HydraTree.sonicPerHead(50)==.25&&Math.abs(HydraTree.sonicPerHead(200)-4.75)<1e-8,"sonic total-head curve");
        for(String bad:List.of("", "0/1/1024/3/0;1,9,2;", "0/1/1024/3/0;1,0,NaN;", "0/1/1024/3/7;1,0,2;", "0/1/1024/1/0;1,0,2;")){
            boolean rejected=false;try{HydraTree.decode(bad);}catch(RuntimeException ex){rejected=true;}check(rejected,"reject malformed persisted tree");
        }
        for(int count=1;count<=200;count++){
            t=fixture(count,0,false);var parts=HydraLayout.of(t);check(parts.size()==count,"all heads rendered");
            for(var p:parts)check(!HydraLayout.insideBodyClearance(p.point())&&p.point().y()>1,"head clears body and ground");
            for(int i=0;i<parts.size();i++)for(int j=0;j<i;j++){
                check(parts.get(i).point().distanceSquared(parts.get(j).point())>2.25,"disjoint head positions at "+count);
                check(separateHeads(parts.get(i).point(),parts.get(j).point()),"disjoint rotated head geometry at "+count);
            }
        }
        // Oracle derives from the delivered HTML engine with only the documented half-phase changes.
        for(String row:new String(new java.util.zip.GZIPInputStream(Files.newInputStream(Path.of(args[0]))).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).split("\n")){
            String[] cells=row.split("\t",-1);if(cells[0].equals("reset")){t=new HydraTree();continue;}
            var leaf=t.nodes().stream().filter(n->n.children.isEmpty()).toList().get(Integer.parseInt(cells[0]));
            t.hit(leaf.id,16);check(shape(t).equals(cells[1]),"HTML golden branch/HP");check(t.cuts==Integer.parseInt(cells[2])&&t.phase==Integer.parseInt(cells[3]),"HTML golden phase/counter");
            check(HydraTree.decode(t.encode()).encode().equals(t.encode()),"golden persistence");
        }
        System.out.println("PASS "+checks);
    }
}
