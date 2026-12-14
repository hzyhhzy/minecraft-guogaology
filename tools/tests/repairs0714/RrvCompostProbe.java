package dev.guogaology.releaseqa263;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Isolated 26.3 integrated client probe. No RRV dependency in the production JAR. */
public final class RrvCompostProbe {
    public static String check(boolean baseline) throws Exception {
        var cls=Class.forName("cc.cassian.rrv.common.builtin.composting.CompostingClientRecipe");
        var create=cls.getConstructor(ItemStack.class,float.class);
        var field=cls.getDeclaredField("compostingChance");
        field.setAccessible(true);
        var resolve=Class.forName("cc.cassian.rrv.common.recipe.util.RrvUtil")
                .getMethod("getNumberProvidedInt",ResolvableInt.class);
        StringBuilder r=new StringBuilder();
        for (String id: new String[]{"minecraft:cake","minecraft:pumpkin_pie","minecraft:wheat_seeds",
                "minecraft:bread","guogaology:dread_leaves","guogaology:loquat","guogaology:graham"}) {
            var stack=BuiltInRegistries.ITEM.getValue(Identifier.parse(id)).getDefaultInstance();
            var layers=stack.get(DataComponents.COMPOSTABLE).layers();
            int raw=(Integer)resolve.invoke(null,layers);
            int displayed=field.getInt(create.newInstance(stack,(float)raw));
            int expected=switch(id){
                case "minecraft:cake","minecraft:pumpkin_pie" -> baseline?1:100;
                case "minecraft:wheat_seeds","guogaology:graham" ->30;
                case "minecraft:bread" ->85;
                case "guogaology:dread_leaves" ->50;
                default ->65;
            };
            r.append(id+" "+layers+" raw="+raw+" display="+displayed+"%\n");
            if(displayed!=expected)throw new AssertionError(r+" expected "+expected);
            if(field.getInt(create.newInstance(stack,100f))!=100)throw new AssertionError("double conversion");
            if(expected<100&&raw>1&&field.getInt(create.newInstance(stack,1f))!=1)throw new AssertionError("changed 1%");
        }
        return r.toString();
    }
}
