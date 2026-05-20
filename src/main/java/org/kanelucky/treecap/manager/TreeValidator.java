package org.kanelucky.treecap.manager;

import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.world.Dimension;
import org.kanelucky.treecap.TreeCap;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TreeValidator {

    private TreeValidator() {
    }

    public static boolean isValidTree(Block startBlock, HashSet<Block> logs) {
        if (!checkSoil(startBlock)) {
            return false;
        }
        int minLeaves = TreeCap.getInstance()
                               .getConfig()
                               .getMinLeaves();
        if (minLeaves > 0) {
            if (!checkLeaves(logs, minLeaves)) {
                return false;
            }
        }
        if (!checkTopLeaf(logs)) {
            return false;
        }
        return true;
    }

    private static boolean checkSoil(Block block) {
        Dimension dim = block.getDimension();

        int x = block.getLocation().x;
        int y = block.getLocation().y - 1;
        int z = block.getLocation().z;

        BlockState soilState = dim.getBlockState(x, y, z);

        String soilId = soilState.getBlockType()
                                 .getIdentifier()
                                 .toString();

        List<String> allowedSoils = TreeCap.getInstance()
                                           .getConfig()
                                           .getAllowedSoils();

        if (allowedSoils.isEmpty()) {
            return true;
        }

        if (soilState.getBlockType()
                     .hasBlockTag(BlockTags.DIRT)) {
            return true;
        }

        return allowedSoils.stream()
                           .anyMatch(id -> id.equalsIgnoreCase(soilId));
    }

    private static boolean checkLeaves(Set<Block> logs, int minLeaves) {
        int leafCount = 0;
        Set<String> checked = new HashSet<>();
        for (Block log : logs) {
            Dimension dim = log.getDimension();
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 2; y++) {
                    for (int z = -2; z <= 2; z++) {

                        int nx = log.getLocation().x + x;
                        int ny = log.getLocation().y + y;
                        int nz = log.getLocation().z + z;
                        if (!checked.add(nx + ":" + ny + ":" + nz)) {
                            continue;
                        }
                        BlockState nearby = dim.getBlockState(nx, ny, nz);
                        var type = nearby.getBlockType();
                        boolean isLeaves = type.hasBlockTag(BlockTags.LEAVES);
                        boolean isNetherLeaves = type.getIdentifier()
                                                     .toString()
                                                     .contains("wart_block");
                        if (isLeaves || isNetherLeaves) {
                            leafCount++;
                            if (leafCount >= minLeaves) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean checkTopLeaf(Set<Block> logs) {
        int maxY = Integer.MIN_VALUE;
        Block topLog = null;
        for (Block log : logs) {
            if (log.getLocation().y > maxY) {
                maxY = log.getLocation().y;
                topLog = log;
            }
        }
        if (topLog == null) {
            return false;
        }
        Dimension dimension = topLog.getDimension();
        int radius = 2;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int nx = topLog.getLocation().x + x;
                    int ny = topLog.getLocation().y + y;
                    int nz = topLog.getLocation().z + z;
                    BlockState nearby = dimension.getBlockState(nx, ny, nz);
                    var type = nearby.getBlockType();
                    boolean isLeaves = type.hasBlockTag(BlockTags.LEAVES);
                    boolean isNetherLeaves = type.getIdentifier()
                                                 .toString()
                                                 .contains("wart_block");
                    if (isLeaves || isNetherLeaves) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
