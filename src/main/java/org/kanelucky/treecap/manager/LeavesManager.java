package org.kanelucky.treecap.manager;

import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockState;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.item.ItemStack;
import org.allaymc.api.player.GameMode;
import org.allaymc.api.world.Dimension;
import org.joml.Vector3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LeavesManager {

    public static void processLeaves(
            Set<Block> logsToBreak,
            ItemStack itemStack,
            EntityPlayer player,
            List<String> logTypes
                                    ) {
        HashSet<Block> leavesToBreak = new HashSet<>();
        int searchRadius = 4;

        for (Block log : logsToBreak) {
            for (int x = -searchRadius; x <= searchRadius; x++) {
                for (int y = -searchRadius; y <= searchRadius; y++) {
                    for (int z = -searchRadius; z <= searchRadius; z++) {
                        Block leaf = log.offsetPos(x, y, z);
                        if (!isLeaf(leaf)) {
                            continue;
                        }
                        if (shouldBreakLeaf(leaf, logsToBreak, logTypes)) {
                            leavesToBreak.add(leaf);
                        }
                    }
                }
            }
        }

        for (Block leaf : leavesToBreak) {
            if (player.getGameMode() != GameMode.CREATIVE) {
                Set<ItemStack> drops = leaf.getBlockState()
                                           .getBehavior()
                                           .getDrops(leaf, itemStack, player);
                var pos = leaf.getPosition();
                Vector3d dropPos = new Vector3d(pos.x(), pos.y(), pos.z());
                for (ItemStack drop : drops) {
                    player.getDimension()
                          .dropItem(drop, dropPos);
                }
            }
            player.getDimension()
                  .setBlockState(leaf.getPosition(),
                                 BlockTypes.AIR.getDefaultState());
        }
    }

    private static boolean shouldBreakLeaf(
            Block leaf,
            Set<Block> logsBeingBroken,
            List<String> logTypes
                                          ) {
        double minDistToOur = 999.0;
        double minDistToForeign = 999.0;
        int checkRadius = 4;
        Dimension dimension = leaf.getPosition()
                                  .dimension();
        int lx = leaf.getPosition()
                     .x();
        int ly = leaf.getPosition()
                     .y();
        int lz = leaf.getPosition()
                     .z();
        for (int x = -checkRadius; x <= checkRadius; x++) {
            for (int y = -checkRadius; y <= checkRadius; y++) {
                for (int z = -checkRadius; z <= checkRadius; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    int bx = lx + x;
                    int by = ly + y;
                    int bz = lz + z;
                    BlockState state = dimension.getBlockState(bx, by, bz);
                    String id = state.getBlockType()
                                     .getIdentifier()
                                     .toString();
                    boolean isLog = state.getBlockType()
                                         .hasBlockTag(BlockTags.LOG) || logTypes.stream()
                                                                                .anyMatch(
                                                                                        type -> id.equalsIgnoreCase(
                                                                                                type));
                    if (!isLog) {
                        continue;
                    }
                    double dist = Math.sqrt(Math.pow(bx - lx,
                                                     2) + Math.pow(by - ly,
                                                                   2) + Math.pow(
                            bz - lz,
                            2));

                    boolean isOurs = logsBeingBroken.stream()
                                                    .anyMatch(log -> log.getPosition()
                                                                        .x() == bx && log.getPosition()
                                                                                         .y() == by && log.getPosition()
                                                                                                          .z() == bz);
                    if (isOurs) {
                        if (dist < minDistToOur) {
                            minDistToOur = dist;
                        }
                    } else {
                        if (dist < minDistToForeign) {
                            minDistToForeign = dist;
                        }
                    }
                }
            }
        }

        if (minDistToOur == 999.0 && minDistToForeign == 999.0) {
            return true;
        }

        if (minDistToForeign == 999.0) {
            return true;
        }

        if (minDistToOur == 999.0) {
            return false;
        }

        return minDistToOur < minDistToForeign;
    }

    private static boolean isLeaf(Block block) {
        var type = block.getBlockType();
        return type.hasBlockTag(BlockTags.LEAVES) || type.getIdentifier()
                                                         .toString()
                                                         .contains("wart_block");
    }
}
