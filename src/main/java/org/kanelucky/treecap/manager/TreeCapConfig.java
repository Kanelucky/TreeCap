package org.kanelucky.treecap.manager;

import eu.okaeri.configs.OkaeriConfig;
import eu.okaeri.configs.annotation.Comment;
import eu.okaeri.configs.annotation.CustomKey;
import eu.okaeri.configs.annotation.Header;
import lombok.Getter;

import java.util.List;

@Getter
@Header("TreeCap Configuration")
public class TreeCapConfig extends OkaeriConfig {

    @Comment("Enable/Disable the plugin")
    private boolean enabled = true;

    @Comment("If enabled, players must sneak to activate tree cutting")
    @CustomKey("sneak-required")
    private boolean sneakRequired = false;

    @CustomKey("max-blocks")
    private int maxBlocks = 500;

    @Comment("Tools allowed to trigger TreeCap")
    @CustomKey("allowed-tools")
    private List<String> allowedTools = List.of("minecraft:wooden_axe",
                                                "minecraft:stone_axe",
                                                "minecraft:iron_axe",
                                                "minecraft:golden_axe",
                                                "minecraft:diamond_axe",
                                                "minecraft:netherite_axe",
                                                "minecraft:copper_axe");

    @Comment("One of these blocks must be under the tree")
    @CustomKey("allowed-soil")
    private List<String> allowedSoils = List.of("minecraft:dirt",
                                                "minecraft:grass_block",
                                                "minecraft:podzol",
                                                "minecraft:coarse_dirt",
                                                "minecraft:dirt_with_roots",
                                                "minecraft:mud",
                                                "minecraft:crimson_nylium",
                                                "minecraft:warped_nylium",
                                                "minecraft:moss_block");

    @Comment("Extra blocks considered tree logs. Vanilla logs are detected automatically.")
    @CustomKey("log-blocks")
    private List<String> logBlocks = List.of();

    @Comment("If enabled, leaves will be automatically broken when a tree is cut")
    @CustomKey("break-leaves")
    private boolean breakLeaves = true;

    @Comment("Minimum number of leaves required around the tree? (0 = Check disabled)")
    @CustomKey("min-leaves")
    private int minLeaves = 5;
}
