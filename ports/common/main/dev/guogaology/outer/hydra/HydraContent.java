package dev.guogaology.outer.hydra;

import dev.guogaology.outer.GuogaologyMod;
import dev.guogaology.outer.registry.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;

public final class HydraContent {
    public static final EntityType<HydraEntity> HYDRA=register("hydra",EntityType.Builder.of(HydraEntity::new,MobCategory.MONSTER).sized(5.2f,4.6f).clientTrackingRange(10).updateInterval(2));
    public static final EntityType<HydraHeadEntity> HEAD=register("hydra_head",EntityType.Builder.of(HydraHeadEntity::new,MobCategory.MISC).sized(1.3f,1.05f).clientTrackingRange(10).updateInterval(2));
    public static Item EGG;
    private static <T extends Entity> EntityType<T> register(String name,EntityType.Builder<T> builder){var key=ResourceKey.create(Registries.ENTITY_TYPE,GuogaologyMod.id(name));return Registry.register(BuiltInRegistries.ENTITY_TYPE,key,builder.build(key));}
    public static void initialize(){FabricDefaultAttributeRegistry.register(HYDRA,HydraEntity.attributes());FabricDefaultAttributeRegistry.register(HEAD,HydraHeadEntity.attributes());EGG=ModItems.registerTracked("hydra_spawn_egg",SpawnEggItem::new,new Item.Properties().spawnEgg(HYDRA));}
    private HydraContent(){}
}
