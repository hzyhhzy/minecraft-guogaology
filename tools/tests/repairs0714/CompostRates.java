package dev.guogaology.world;

import dev.guogaology.survival.OrchardCompost;
import java.io.PrintWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import static dev.guogaology.world.Regression.*;
import static dev.guogaology.world.Fixture.*;

/** Test the real block away from the guaranteed first layer, independently of viewers. */
public final class CompostRates {
    static final int TRIALS=512;
    static void measure(MinecraftServer server, PrintWriter out, Item material, double chance) {
        var level=server.overworld();
        var pos=new BlockPos(6,207,6);
        var start=Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL,1);
        int passed=0;
        for(int i=0;i<TRIALS;i++){
            level.setBlock(pos,start,2);
            var stack=new ItemStack(material);
            var next=ComposterBlock.insertItem(null,start,level,stack,pos);
            if(next.getValue(ComposterBlock.LEVEL)==2) passed++;
            check(stack.isEmpty(),"consumed "+material);
        }
        out.println(material+" "+passed+"/"+TRIALS+" expected "+chance);
        check(chance==1?passed==TRIALS:Math.abs(passed-chance*TRIALS)<TRIALS*.14,"rate "+material);
    }
    public static void run(MinecraftServer server,PrintWriter out) {
        measure(server,out,Items.CAKE,1);
        measure(server,out,Items.PUMPKIN_PIE,1);
        measure(server,out,Items.WHEAT_SEEDS,.30);
        measure(server,out,Items.BREAD,.85);
        for(var tier:OrchardCompost.values())
            for(String name:tier.items) measure(server,out,item(name),tier.chance);
        measure(server,out,item("dread_leaves"),.50);
    }
}
