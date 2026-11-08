package dev.guogaology.outer.hydra;
import java.util.*;
import static dev.guogaology.outer.hydra.HydraLayout.*;
public final class HydraMotionCheck {
 static int checks;
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);checks++;}
 static void near(double a,double b,double epsilon,String s){ok(Math.abs(a-b)<epsilon,s+" "+a+" vs "+b);}
 static HydraTree fixture(int count){StringBuilder s=new StringBuilder("0/2/1024/1000/0;");for(int i=1;i<=count;i++)s.append(i+",0,64;");return HydraTree.decode(s.toString());}
 static void inspect(HydraTree tree,HydraMotion.Frame before,HydraMotion.Frame after){
  var a=before.byId();var all=after.byId();var heads=new ArrayList<HydraMotion.Pose>();
  for(var n:tree.nodes())if(n.children.isEmpty())heads.add(all.get(n.id));
  for(var p:after.poses()){
   if(a.containsKey(p.id()))ok(p.p().subtract(a.get(p.id()).p()).length()<=HydraMotion.MAX_STEP+1e-7,"bounded node speed");
   ok(Double.isFinite(p.p().length()),"finite pose");
  }
  for(var p:after.poses())ok(p.p().subtract(ROOT).length()<=after.length()*4+1,"bounded shell footprint");

 }
 static void settled(HydraTree t,HydraMotion m){
  Map<Integer,Integer> depths=new HashMap<>();depths.put(0,0);var frame=m.frame();
  for(var p:HydraLayout.of(t)){
   int depth=depths.get(p.parent())+1;depths.put(p.id(),depth);
   near(frame.byId().get(p.id()).p().subtract(ROOT).length(),depth*frame.length(),.015,"priority r/2r/3r shell");
  }
 }
 static void run(HydraTree t,HydraMotion m,int ticks){
  for(int i=0;i<ticks;i++){var old=m.frame();double angle=i*.007;m.step(t,new Point(Math.sin(angle)*25,2,Math.cos(angle)*25),false);inspect(t,old,m.frame());}
 }
 public static void main(String[] args){
  for(int n=1;n<=200;n++){
   ok(sections(n)==4,"constant four vertebrae");double length=length(n);
   ok(length>=4&&length<=16,"quarter-sphere practical bound");
   if(n>=14)near(Math.PI*Math.pow(length-1,2),n*Math.sqrt(3)*2,1e-7,"quarter-sphere footprint plus one-block rim");
   var curve=HydraNeck.curve(ROOT,ROOT.add(new Point(length*.7,0,0)),length,n);ok(curve.size()==5,"four links five endpoints");
   double measured=0;for(int i=1;i<curve.size();i++)measured+=curve.get(i).subtract(curve.get(i-1)).length();near(measured,length,.0001,"exact curved logical length");
  }
  for(int n:new int[]{1,4,16,64,200}){
   var t=fixture(n);var m=new HydraMotion();m.sync(t,Map.of(),false);run(t,m,180);
   settled(t,m);var f=m.frame();for(var p:f.poses())ok(p.size()>.99,"heads complete growth count="+n+" id="+p.id()+" scale="+p.size());
   var wire=HydraMotion.encode(f);ok(wire.length()<17000,"bounded wire");var decoded=HydraMotion.decode(wire);
   for(var p:f.poses())ok(p.p().subtract(decoded.byId().get(p.id()).p()).length()<.007,"quantized position error");
   var restored=new HydraMotion();restored.restore(t,decoded);ok(restored.frame().poses().size()==f.poses().size(),"restored motion topology");
  }
  var t=HydraTree.decode("0/1/1024/20/0;1,0,100;2,1,50;3,2,1;4,0,20;5,4,1;");var m=new HydraMotion();m.sync(t,Map.of(),false);var old=m.frame();
  var h=t.hit(3,1);m.sync(t,t.copySources(),h.grafted());var next=m.frame();
  for(var p:next.poses())if(old.byId().containsKey(p.id()))near(p.p().subtract(old.byId().get(p.id()).p()).length(),0,1e-8,"copy never resets surviving position");
  for(var entry:t.copySources().entrySet())near(next.byId().get(entry.getKey()).p().subtract(old.byId().get(entry.getValue()).p()).length(),0,1e-8,"copy originates at source");
  run(t,m,180);
  t=HydraTree.decode("0/1/1024/20/0;1,0,1;2,0,192;3,2,64;");m=new HydraMotion();m.sync(t,Map.of(),false);old=m.frame();h=t.hit(1,1);m.sync(t,t.copySources(),h.grafted());
  near(m.frame().byId().get(h.graftId()).p().subtract(ROOT).length(),0,1e-8,"new phase neck starts at root");
  for(var entry:t.copySources().entrySet())near(m.frame().byId().get(entry.getKey()).p().subtract(old.byId().get(entry.getValue()).p()).length(),0,1e-8,"phase forest copies in place before new neck extends");
  for(int i=0;i<60;i++){
   var a=m.frame();m.step(t,new Point(20,2,-20),false);inspect(t,a,m.frame());
   for(int id:new int[]{2,3})ok(m.frame().byId().get(id).equals(old.byId().get(id)),"existing branch frozen through whole phase transition");
  }
  run(t,m,300);for(var p:m.frame().poses())ok(p.size()>.99,"graft finishes growth");
  for(int seed=0;seed<5;seed++){
   t=new HydraTree();m=new HydraMotion();m.sync(t,Map.of(),false);Random random=new Random(seed);
   for(int cut=0;cut<30&&!t.overloaded&&!t.roots.isEmpty();cut++){
    var heads=t.nodes().stream().filter(n->n.children.isEmpty()).toList();h=t.hit(heads.get(random.nextInt(heads.size())).id,100000);m.sync(t,t.copySources(),h.grafted());
    if(t.overloaded)break;
    for(int tick=0;tick<400;tick++){var previous=m.frame();m.step(t,new Point(15*Math.sin(cut*.4),2,15*Math.cos(cut*.4)),false);inspect(t,previous,m.frame());}
    settled(t,m);for(var pose:m.frame().poses())ok(pose.size()>.99,"random cuts cannot leave permanently invulnerable buds");
   }
  }
  for(String bad:List.of("","bad",Base64.getEncoder().encodeToString(new byte[50]))) {boolean rejected=false;try{HydraMotion.decode(bad);}catch(IllegalArgumentException e){rejected=true;}ok(rejected,"malformed motion rejected");}
  System.out.println("PASS motion "+checks);
 }
}
