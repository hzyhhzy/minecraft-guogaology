package dev.guogaology.world;

import dev.guogaology.GuogaologyBlocks;
import dev.guogaology.lamp.*;
import dev.guogaology.mining.*;
import java.io.PrintWriter;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import static dev.guogaology.world.Regression.*;
import static dev.guogaology.world.Fixture.*;

/** Count only items a survivor can actually recover after a native respawn. */
public final class MenuOwnership {
    static final BlockPos work = new BlockPos(7,208,7);
    enum Case { BOOK_MAIN, BOOK_OFF, BOOK_BOX, LAMP_PREVIEW, LAMP_TAKEN, TABLE, PATTERN, TABLE_PICKUP }
    static void reset(ServerPlayer p) {
        p.setGameMode(GameType.SURVIVAL);
        p.setNoGravity(true);
        p.setPos(7.5,208,6.5);
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(2);
        p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
        p.hasChangedDimension();
        for (int i=0;i<80;i++)p.tick();
        check(p.isAlive()&&p.containerMenu==p.inventoryMenu,"fresh player");
    }
    static ItemStack named(ItemStack stack,String label) {
        stack.set(DataComponents.CUSTOM_NAME,Component.literal(label));
        return stack;
    }
    static AbstractContainerMenu setup(ServerPlayer p,Case c,boolean full) {
        var w=p.level();
        var inv=p.getInventory();
        if(full)for(int i=0;i<36;i++)inv.setItem(i,new ItemStack(Items.DIRT,64));
        if(c==Case.BOOK_MAIN||c==Case.BOOK_OFF||c==Case.BOOK_BOX){
            int slot=c==Case.BOOK_MAIN?2:40;
            var book=named(new ItemStack(item("true_omega_manuscript")),"bound");
            GearData.setCores(book,List.of(named(new ItemStack(item("sequence_core")),"one"),new ItemStack(item("sequence_core"))));
            inv.setItem(slot,book);
            var m=new ManuscriptMenu(81,inv,w,slot,book);
            p.containerMenu=m;
            if(c==Case.BOOK_BOX){
                var box=new ItemStack(Items.SHULKER_BOX);
                box.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND,31))));
                inv.setItem(9,named(box,"cargo"));
                m.clicked(EnhancementMenu.INVENTORY,0,ContainerInput.PICKUP,p);
                check(m.getCarried().is(Items.SHULKER_BOX),"box cursor");
            }else{
                inv.setItem(9,new ItemStack(item("laver_core"),4));
                m.clicked(EnhancementMenu.INVENTORY,0,ContainerInput.QUICK_MOVE,p);
                m.clicked(1,0,ContainerInput.PICKUP,p);
                check(m.getCarried().is(item("sequence_core"))&&GearData.cores(book).size()==5,"remove and install independently "+m.getCarried()+" book "+GearData.cores(book));
            }
            return m;
        }
        if(c==Case.LAMP_PREVIEW||c==Case.LAMP_TAKEN){
            w.setBlock(work,LampShapingContent.BLOCK.defaultBlockState(),3);
            var m=new LampShapingMenu(82,inv,w,work);
            p.containerMenu=m;
            inv.setItem(9,named(new ItemStack(GuogaologyBlocks.GUOGAO_LANTERN,19),"lantern"));
            m.quickMoveStack(p,LampShapingMenu.PLAYER);
            check(m.clickMenuButton(p,32),"shape selection");
            if(c==Case.LAMP_TAKEN)m.clicked(1,0,ContainerInput.PICKUP,p);
            check(m.getSlot(0).getItem().getCount()==(c==Case.LAMP_TAKEN?18:19)&&m.getSlot(1).hasItem(),"real lamp input");
            check(m.getCarried().getCount()==(c==Case.LAMP_TAKEN?1:0),"taken lamp cursor");
            if(full)inv.setItem(9,new ItemStack(Items.DIRT,64));
            return m;
        }
        w.setBlock(work,MiningContent.TABLES[2].defaultBlockState(),3);
        var m=new EnhancementMenu(83,inv,w,work,3);
        p.containerMenu=m;
        var pick=named(new ItemStack(MiningContent.TOOLS[4][0]),"pick");
        GearData.setCores(pick,List.of(new ItemStack(item("sequence_core_lv3")),new ItemStack(item("sequence_core"))));
        pick.setDamageValue(83);
        inv.setItem(9,pick);
        m.quickMoveStack(p,EnhancementMenu.INVENTORY);
        check(m.gear().is(MiningContent.TOOLS[4][0])&&m.installed()==2,"table gear and sockets");
        if(c==Case.PATTERN)check(m.clickMenuButton(p,1)&&m.patternEditorOpen(),"modal editor");
        if(c==Case.TABLE)m.clicked(2,0,ContainerInput.PICKUP,p);
        if(c==Case.TABLE_PICKUP)m.clicked(0,0,ContainerInput.PICKUP,p);
        if(full)inv.setItem(9,new ItemStack(Items.DIRT,64));
        return m;
    }
    // Compare complete stacks (including nested sockets, appearance and custom data), not just counts.
    static void add(List<ItemStack> all,ItemStack s) {
        if (s.isEmpty())return;
        for(var a:all)if(ItemStack.isSameItemSameComponents(a,s)){a.grow(s.getCount());return;}
        all.add(s.copy());
    }
    static List<ItemStack> owned(ServerPlayer p) {
        var list=new ArrayList<ItemStack>();
        for(int i=0;i<p.getInventory().getContainerSize();i++)add(list,p.getInventory().getItem(i));
        return list;
    }
    static boolean matches(List<ItemStack> a,List<ItemStack> b) {
        return a.size()==b.size() && a.stream().allMatch(s->b.stream().anyMatch(t->
                s.getCount()==t.getCount()&&ItemStack.isSameItemSameComponents(s,t)));
    }
    static List<ItemStack> expected(ServerPlayer p,AbstractContainerMenu m) {
        var list=owned(p);
        add(list,m.getCarried());
        if(!(m instanceof ManuscriptMenu))add(list,m.getSlot(0).getItem());
        return list;
    }
    static ServerPlayer respawn(ServerPlayer p) {
        p.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
        var next=p.connection.player;
        check(next!=p&&next.isAlive(),"actual new player");
        return next;
    }
    static void testClosures(ServerPlayer p,PrintWriter out) {
        var w=p.level();
        for(boolean full:List.of(false,true))for(Case c:Case.values()){
            reset(p);
            var m=setup(p,c,full);
            var before=expected(p,m);
            var area=p.getBoundingBox().inflate(8);
            var prior=new HashSet<UUID>();
            for(var e:w.getEntitiesOfClass(ItemEntity.class,area))prior.add(e.getUUID());
            if(!(m instanceof ManuscriptMenu)){
                w.setBlock(work,Blocks.AIR.defaultBlockState(),3);
                check(!m.stillValid(p),"removed table");
                p.tick();
            }else p.closeContainer();
            check(p.containerMenu==p.inventoryMenu,"closed "+c);
            m.removed(p);
            var recovered=owned(p);
            var loot=w.getEntitiesOfClass(ItemEntity.class,area,e->!prior.contains(e.getUUID())&&e.isAlive());
            for(var e:loot)add(recovered,e.getItem());
            check(matches(before,recovered),"ordinary or invalidated close "+c+" full="+full);
            loot.forEach(ItemEntity::discard);
        }
        out.println("Ordinary close / removed workstation: 16 passed");
        for(boolean lifted:List.of(false,true)){
            reset(p);
            var book=new ItemStack(item("true_omega_manuscript"));
            GearData.setCores(book,List.of(new ItemStack(Items.TOTEM_OF_UNDYING),new ItemStack(item("sequence_core"))));
            p.getInventory().setItem(40,book);
            var m=new ManuscriptMenu(84,p.getInventory(),w,40,book);
            p.containerMenu=m;
            if(lifted)m.clicked(1,0,ContainerInput.PICKUP,p);
            check(m.getCarried().is(Items.TOTEM_OF_UNDYING)==lifted,"rescue setup");
            p.hurtServer(w,p.damageSources().generic(),10000);
            check(p.isAlive()&&p.containerMenu==m&&m.getCarried().isEmpty(),"saved player keeps open menu");
            p.closeContainer();
            check(GearData.socketTotems(book)==0&&GearData.cores(book).size()==1&&
                GearData.cores(book).get(0).is(item("sequence_core"))&&owned(p).size()==1,"single consumption");
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
        }
        out.println("Totem prevention, socket and lifted cursor: 2 passed");
    }
    public static void run(MinecraftServer server,PrintWriter out){
        var w=server.overworld();
        var rules=w.getGameRules();
        boolean old=rules.get(GameRules.KEEP_INVENTORY);
        var p=player(w,"MenuFixture");
        int cases=0,loss=0;
        try{
            for(boolean keep:List.of(false,true))for(boolean full:List.of(false,true))for(Case c:Case.values()){
                String tag=c+" keep="+keep+" full="+full;
                rules.set(GameRules.KEEP_INVENTORY,keep,server);
                reset(p);
                var m=setup(p,c,full);
                var before=expected(p,m);
                var area=p.getBoundingBox().inflate(8);
                var prior=new HashSet<UUID>();
                for(var e:w.getEntitiesOfClass(ItemEntity.class,area))prior.add(e.getUUID());
                p.hurtServer(w,p.damageSources().generic(),10000);
                check(!p.isAlive(),"lethal "+tag+" loaded="+p.connection.hasClientLoaded()+" immune="+p.isInvulnerableTo(w,p.damageSources().generic())+" hp="+p.getHealth());
                // Death screen may close the menu for us, before respawn removes the old entity.
                if(!BASELINE)check(p.containerMenu==p.inventoryMenu,"settled before death screen "+tag);
                if(p.containerMenu==m)p.closeContainer();
                m.removed(p);
                var dead=p;
                p=respawn(p);
                var recovered=owned(p);
                var loot=w.getEntitiesOfClass(ItemEntity.class,area,e->!prior.contains(e.getUUID())&&e.isAlive());
                for(var e:loot)add(recovered,e.getItem());
                cases++;
                if(!matches(before,recovered)){
                    loss++;
                    out.println("Mismatch "+tag+" expected="+before+" recovered="+recovered+" discarded inventory="+owned(dead));
                }
                if(!BASELINE){
                    check(matches(before,recovered),tag+" conservation");
                    check(keep||owned(p).isEmpty(),tag+" native drops only");
                    check(!keep||full||loot.isEmpty(),tag+" retained in inventory");
                    check(m.getCarried().isEmpty()&&!m.getSlot(0).hasItem()&&!m.getSlot(1).hasItem(),"no stale cursor/preview/mirror");
                }
                loot.forEach(ItemEntity::discard);
            }
            out.println("Death and respawn: "+cases+" cases, "+loss+" mismatches");
            check(BASELINE?loss>0:loss==0,"baseline reproduces / fix prevents actual loss");
            if(!BASELINE)testClosures(p,out);
        }finally{rules.set(GameRules.KEEP_INVENTORY,old,server);}
    }
}
