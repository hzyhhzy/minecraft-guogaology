package dev.guogaology.outer.hydra;

import java.util.*;

/** Server-authoritative finite tree. No Minecraft objects, clocks or random choices. */
public final class HydraTree {
    public static final int INITIAL_HP=1024, Q=4, HEAD_LIMIT=200, NODE_LIMIT=800;
    public static final class Node {
        public final int id;
        public double hp;
        public final List<Node> children=new ArrayList<>();
        Node(int id,double hp){this.id=id;this.hp=hp;}
        public double mass(){double n=hp;for(Node c:children)n+=c.mass();return n;}
        public int heads(){if(children.isEmpty())return 1;int n=0;for(Node c:children)n+=c.heads();return n;}
    }
    public record Hit(boolean accepted,boolean severed,boolean grafted,boolean overload,int graftId){}
    public final List<Node> roots=new ArrayList<>();
    public int cuts,phase=1,nextId=1;
    public double baseline=INITIAL_HP;
    public boolean overloaded;
    /** Ephemeral animation provenance; not part of the gameplay/save format. */
    private final Map<Integer,Integer> copySources=new HashMap<>();
    public Map<Integer,Integer> copySources(){return Map.copyOf(copySources);}
    public HydraTree(){reset();}
    public void reset(){roots.clear();cuts=0;phase=1;nextId=1;baseline=INITIAL_HP;overloaded=false;Node a=node(768),b=node(192),c=node(64);a.children.add(b);b.children.add(c);roots.add(a);}
    private Node node(double hp){return new Node(nextId++,hp);}
    public int copies(){return 2+cuts/Q;}
    public double mass(){double n=0;for(Node r:roots)n+=r.mass();return n;}
    public int heads(){int n=0;for(Node r:roots)n+=r.heads();return n;}
    public List<Node> nodes(){List<Node> out=new ArrayList<>();for(Node r:roots)collect(r,out);return out;}
    private static void collect(Node n,List<Node> out){out.add(n);for(Node c:n.children)collect(c,out);}
    public Node find(int id){for(Node n:nodes())if(n.id==id)return n;return null;}
    private record Location(Node node,Node parent,List<Node> siblings,int index){}
    private Location locate(List<Node> list,Node parent,int id){for(int i=0;i<list.size();i++){Node n=list.get(i);if(n.id==id)return new Location(n,parent,list,i);Location l=locate(n.children,n,id);if(l!=null)return l;}return null;}
    private Node copy(Node source,double divisor,boolean retainIds){
        Node n=new Node(retainIds?source.id:nextId++,Math.ceil(source.hp/divisor));
        if(!retainIds)copySources.put(n.id,source.id);
        for(Node c:source.children)n.children.add(copy(c,divisor,retainIds));
        return n;
    }
    public Hit hit(int id,double damage){
        copySources.clear();
        if(overloaded||!Double.isFinite(damage)||damage<=0)return new Hit(false,false,false,false,0);
        Location l=locate(roots,null,id);if(l==null||!l.node.children.isEmpty())return new Hit(false,false,false,false,0);
        if(l.node.hp>damage){l.node.hp-=damage;return new Hit(true,false,false,false,0);}
        int q=copies();l.siblings.remove(l.index);
        if(l.parent!=null){
            Location p=locate(roots,null,l.parent.id);
            int per=l.parent.heads(),other=heads()-per;long predicted=(long)other+(long)per*q;
            overloaded=predicted>HEAD_LIMIT;
            // An overshooting cut is retained, but its replication is not performed at all.
            if(predicted<=HEAD_LIMIT){
                p.siblings.remove(p.index);List<Node> shares=new ArrayList<>();
                for(int i=0;i<q;i++)shares.add(copy(l.parent,q,i==0));
                p.siblings.addAll(p.index,shares);
            }
        }
        cuts++;
        boolean graft=false;int graftId=0;
        if(l.parent==null&&phase==1){
            phase=2;double h=mass();
            if(!roots.isEmpty()){
                int existing=heads();
                overloaded|=existing*2>HEAD_LIMIT;
                if(existing*2<=HEAD_LIMIT){
                    Node branch=node(h/2);graftId=branch.id;
                    // New neck H/2 + copied forest H/2; surviving original H stays unchanged.
                    // Preserve fractional wounds here; only ordinary splitting rounds upward.
                    for(Node r:List.copyOf(roots))branch.children.add(phaseCopy(r));
                    roots.add(branch);graft=true;
                }
            }
            baseline=Math.max(1,mass());
        }
        return new Hit(true,true,graft,overloaded,graftId);
    }
    private Node phaseCopy(Node source){
        Node n=node(source.hp/2);copySources.put(n.id,source.id);for(Node c:source.children)n.children.add(phaseCopy(c));return n;
    }
    public float healthFraction(){return baseline<=0?0:(float)Math.max(0,Math.min(1,mass()/baseline));}
    public static double sonicPerHead(int totalHeads){double x=Math.max(0,totalHeads-50);return .25+.0002*x*x;}
    public String encode(){StringBuilder s=new StringBuilder().append(cuts).append('/').append(phase).append('/').append(baseline).append('/').append(nextId).append('/').append(overloaded?1:0).append(';');for(Node r:roots)write(r,0,s);return s.toString();}
    private static void write(Node n,int parent,StringBuilder s){s.append(n.id).append(',').append(parent).append(',').append(n.hp).append(';');for(Node c:n.children)write(c,n.id,s);}
    public static HydraTree decode(String text){
        if(text==null||text.length()>30000)throw new IllegalArgumentException("Hydra data too large");
        String[] rows=text.split(";");if(rows.length>NODE_LIMIT+1)throw new IllegalArgumentException("Too many nodes");
        String[] h=rows[0].split("/");if(h.length!=5)throw new IllegalArgumentException("Hydra header");
        HydraTree t=new HydraTree();t.roots.clear();t.cuts=Integer.parseInt(h[0]);t.phase=Integer.parseInt(h[1]);t.baseline=Double.parseDouble(h[2]);t.nextId=Integer.parseInt(h[3]);t.overloaded=h[4].equals("1");
        if(!h[4].equals("0")&&!h[4].equals("1"))throw new IllegalArgumentException("Hydra flag");
        if(t.cuts<0||t.cuts>1000000||(t.phase!=1&&t.phase!=2)||!Double.isFinite(t.baseline)||t.baseline<=0||t.baseline>1e12)throw new IllegalArgumentException("Hydra header bounds");
        Map<Integer,Node> map=new HashMap<>();Map<Integer,Integer> depth=new HashMap<>();int maxId=0;
        for(int i=1;i<rows.length;i++){String[] f=rows[i].split(",");if(f.length!=3)throw new IllegalArgumentException("Hydra node");int id=Integer.parseInt(f[0]),parent=Integer.parseInt(f[1]);double hp=Double.parseDouble(f[2]);if(id<=0||map.containsKey(id)||!Double.isFinite(hp)||hp<=0||hp>1e12)throw new IllegalArgumentException("Hydra node bounds");Node n=new Node(id,hp);int d=parent==0?1:depth.getOrDefault(parent,99)+1;if(d>4)throw new IllegalArgumentException("Hydra depth");if(parent==0)t.roots.add(n);else map.get(parent).children.add(n);map.put(id,n);depth.put(id,d);maxId=Math.max(maxId,id);}
        if(t.heads()>HEAD_LIMIT||t.nextId<=maxId||t.nextId<1)throw new IllegalArgumentException("Hydra capacity");return t;
    }
}
