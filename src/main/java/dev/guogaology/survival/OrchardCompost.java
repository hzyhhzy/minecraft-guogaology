package dev.guogaology.survival;

import java.util.List;

/** Vanilla compost tiers for produce registered by both the host and the outer module. */
public enum OrchardCompost {
    SEEDLING("low", .30f, "laver_sapling", "dread_sapling", "loquat_sapling", "hell_loquat_sapling",
            "graham", "graham_vine", "laver_ribbon"),
    FOLIAGE("low_medium", .50f, "loquat_leaves", "hell_loquat_leaves", "christmas_leaves"),
    PRODUCE("medium", .65f, "graham_flower", "hydra_sprig", "nuke_mushroom", "loquat",
            "guogao_slice", "white_rice");

    public final String vanillaProvider;
    public final float chance;
    public final List<String> items;

    OrchardCompost(String provider, float chance, String... items) {
        this.vanillaProvider = provider;
        this.chance = chance;
        this.items = List.of(items);
    }
}
