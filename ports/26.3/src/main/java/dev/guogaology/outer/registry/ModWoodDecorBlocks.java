package dev.guogaology.outer.registry;

import dev.guogaology.outer.GuogaologyMod;
import dev.guogaology.outer.block.ModButtonBlock;
import dev.guogaology.outer.block.ModDoorBlock;
import dev.guogaology.outer.block.ModPressurePlateBlock;
import dev.guogaology.outer.block.ModTrapDoorBlock;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public final class ModWoodDecorBlocks {
   public static final List<String> DECOR_SHAPES = List.of("fence", "fence_gate", "door", "trapdoor", "button", "pressure_plate");
   private static final int WOODEN_BUTTON_TICKS_TO_STAY_PRESSED = 30;
   private static boolean registered;

   private ModWoodDecorBlocks() {
   }

   public static void initialize() {
      if (!registered) {
         registered = true;
         ModWoodTypes.initialize();

         for (String var1 : ModBlocks.WOOD_IDS) {
            for (String var3 : DECOR_SHAPES) {
               registerDecor(var1, var3);
            }
         }

         for (String var5 : ModBlocks.WOOD_IDS) {
            registerSign(var5);
            registerHangingSign(var5);
         }
      }
   }

   private static void registerSign(String var0) {
      String var1 = ModBlocks.woodBlockId(var0, "sign");
      String var2 = ModBlocks.woodBlockId(var0, "wall_sign");
      WoodType var3 = ModWoodTypes.woodType(var0);
      Block var4 = register(ResourceKey.create(Registries.BLOCK, GuogaologyMod.id(var2)), var1x -> new WallSignBlock(var3, var1x), signProperties(var0, false));
      ModBlocks.registerExternal(var2, var4);
      BlockItemId var5 = BlockItemId.create(GuogaologyMod.id(var1), GuogaologyMod.id(var1));
      Block var6 = register(var5.block(), var1x -> new StandingSignBlock(var3, var1x), signProperties(var0, false));
      StandingAndWallBlockItem var7 = new StandingAndWallBlockItem(var6, var4, Direction.DOWN, ModBlocks.woodItemProperties(var1).useBlockDescriptionPrefix().setId(var5.item()));
      Registry.register(BuiltInRegistries.ITEM, var5.item(), var7);
       // 26.3 opens the editor in SignBlock.setPlacedBy; keep its native entity valid.
       BlockEntityTypes.SIGN.addValidBlock(var6);
       BlockEntityTypes.SIGN.addValidBlock(var4);
      ModBlocks.registerExternal(var1, var6);
   }

   private static void registerHangingSign(String family) {
      String name = ModBlocks.woodBlockId(family, "hanging_sign");
      String wallName = ModBlocks.woodBlockId(family, "wall_hanging_sign");
      WoodType wood = ModWoodTypes.woodType(family);
      Block wall = register(ResourceKey.create(Registries.BLOCK, GuogaologyMod.id(wallName)),
         settings -> new WallHangingSignBlock(wood, settings), signProperties(family, true));
      ModBlocks.registerExternal(wallName, wall);
      BlockItemId var5 = BlockItemId.create(GuogaologyMod.id(name), GuogaologyMod.id(name));
      Block ceiling = register(var5.block(), settings -> new CeilingHangingSignBlock(wood, settings), signProperties(family, true));
      HangingSignItem item = new HangingSignItem(ceiling, wall,
         ModBlocks.woodItemProperties(name).stacksTo(16).useBlockDescriptionPrefix().setId(var5.item()));
      Registry.register(BuiltInRegistries.ITEM, var5.item(), item);
      BlockEntityTypes.HANGING_SIGN.addValidBlock(ceiling);
      BlockEntityTypes.HANGING_SIGN.addValidBlock(wall);
      ModBlocks.registerExternal(name, ceiling);
   }

   private static net.minecraft.world.level.block.state.BlockBehaviour.Properties signProperties(String family, boolean hanging) {
      // Copy the native item-bearing form, whose loot/description names remain ID-dependent.
      // Wall variants retain this mod's own separate loot tables and native block classes.
      Block original = hanging ? (family.equals("dread") ? Blocks.CRIMSON_HANGING_SIGN : Blocks.OAK_HANGING_SIGN)
         : (family.equals("dread") ? Blocks.CRIMSON_SIGN : Blocks.OAK_SIGN);
      return net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(original).sound(SoundType.WOOD);
   }

   private static void registerDecor(String var0, String var1) {
      String var2 = ModBlocks.woodBlockId(var0, var1);
      BlockSetType var3 = ModWoodTypes.blockSetType(var0);
      WoodType var4 = ModWoodTypes.woodType(var0);
      var properties = decorProperties(var0, var1);
      switch (var1) {
         case "fence":
            registerItem(var2, FenceBlock::new, properties);
            break;
         case "fence_gate":
            registerItem(var2, var1x -> new FenceGateBlock(var4, var1x), properties);
            break;
         case "door":
            registerItem(var2, var1x -> new ModDoorBlock(var3, var1x), properties);
            break;
         case "trapdoor":
            registerItem(var2, var1x -> new ModTrapDoorBlock(var3, var1x), properties);
            break;
         case "button":
            registerItem(var2, var1x -> new ModButtonBlock(var3, 30, var1x), properties);
            break;
         case "pressure_plate":
            registerItem(var2, var1x -> new ModPressurePlateBlock(var3, var1x), properties);
            break;
         default:
            throw new IllegalArgumentException("Unknown wood decoration shape: " + var1);
      }
   }

   private static net.minecraft.world.level.block.state.BlockBehaviour.Properties decorProperties(String family, String shape) {
      boolean dread = family.equals("dread");
      Block original = switch (shape) {
         case "fence" -> dread ? Blocks.CRIMSON_FENCE : Blocks.OAK_FENCE;
         case "fence_gate" -> dread ? Blocks.CRIMSON_FENCE_GATE : Blocks.OAK_FENCE_GATE;
         case "door" -> dread ? Blocks.CRIMSON_DOOR : Blocks.OAK_DOOR;
         case "trapdoor" -> dread ? Blocks.CRIMSON_TRAPDOOR : Blocks.OAK_TRAPDOOR;
         case "button" -> dread ? Blocks.CRIMSON_BUTTON : Blocks.OAK_BUTTON;
         case "pressure_plate" -> dread ? Blocks.CRIMSON_PRESSURE_PLATE : Blocks.OAK_PRESSURE_PLATE;
         default -> throw new IllegalArgumentException("Unknown wood decoration shape: " + shape);
      };
      // Preserve this family's sounds/IDs while inheriting native pressure-plate solidity,
      // piston reactions, note instruments and trapdoor spawn predicates. Crimson supplies
      // the existing nonflammable Dread policy, so copying Oak cannot reintroduce fire.
      return net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(original).sound(SoundType.WOOD);
   }

   private static Block registerItem(
      String var0,
      Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, Block> var1,
      net.minecraft.world.level.block.state.BlockBehaviour.Properties var2
   ) {
      BlockItemId var3 = BlockItemId.create(GuogaologyMod.id(var0), GuogaologyMod.id(var0));
      Block var4 = register(var3.block(), var1, var2);
      var properties = ModBlocks.woodItemProperties(var0).useBlockDescriptionPrefix().setId(var3.item());
      // As with oak/crimson doors, clear the replaceable upper cell before placing the lower half.
      BlockItem var5 = var4 instanceof ModDoorBlock ? new DoubleHighBlockItem(var4, properties) : new BlockItem(var4, properties);
      Registry.register(BuiltInRegistries.ITEM, var3.item(), var5);
      ModBlocks.registerExternal(var0, var4);
      return var4;
   }

   private static Block register(
      ResourceKey<Block> var0,
      Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, Block> var1,
      net.minecraft.world.level.block.state.BlockBehaviour.Properties var2
   ) {
      Block var3 = (Block)var1.apply(ModBlocks.woodProperties(var0.identifier().getPath(),var2).setId(var0));
      return (Block)Registry.register(BuiltInRegistries.BLOCK, var0, var3);
   }
}
