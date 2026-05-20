package org.kanelucky.treecap.listener;

import org.allaymc.api.block.data.BlockTags;
import org.allaymc.api.block.dto.Block;
import org.allaymc.api.block.type.BlockTypes;
import org.allaymc.api.entity.Entity;
import org.allaymc.api.entity.interfaces.EntityPlayer;
import org.allaymc.api.eventbus.EventHandler;
import org.allaymc.api.eventbus.event.block.BlockBreakEvent;
import org.allaymc.api.item.ItemStack;
import org.allaymc.api.player.GameMode;
import org.allaymc.api.world.Dimension;
import org.joml.Vector3d;
import org.kanelucky.treecap.TreeCap;
import org.kanelucky.treecap.manager.LeavesManager;
import org.kanelucky.treecap.manager.TreeValidator;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class BlockBreakListener {

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) {
            return;
        }
        if (!TreeCap.getInstance()
                    .getConfig()
                    .isEnabled()) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity == null || !entity.isPlayer()) {
            return;
        }
        EntityPlayer player = event.getEntity()
                                   .asPlayer();
        Block block = event.getBlock();
        ItemStack usedItem = event.getUsedItem();
        if (usedItem == null) {
            return;
        }
        if (TreeCap.getInstance()
                   .getConfig()
                   .isSneakRequired() && !player.isSneaking()) {
            return;
        }
        Dimension dimension = player.getDimension();
        String itemID = usedItem.getItemType()
                                .getIdentifier()
                                .toString();
        List<String> allowedTools = TreeCap.getInstance()
                                           .getConfig()
                                           .getAllowedTools();
        if (!allowedTools.isEmpty()) {
            boolean allowed = allowedTools.stream()
                                          .anyMatch(id -> id.equalsIgnoreCase(
                                                  itemID));

            if (!allowed) return;
        }

        List<String> logBlocks = TreeCap.getInstance()
                                        .getConfig()
                                        .getLogBlocks();
        boolean isLog = isConfiguredLog(block, logBlocks);
        if (!isLog) return;
        String targetLogId = block.getBlockState()
                                  .getBlockType()
                                  .getIdentifier()
                                  .toString();
        var upState = dimension.getBlockState(block.getLocation().x,
                                              block.getLocation().y + 1,
                                              block.getLocation().z);

        if (!upState.getBlockType()
                    .getIdentifier()
                    .toString()
                    .equalsIgnoreCase(targetLogId)) {
            return;
        }
        int maxBlocks = TreeCap.getInstance()
                               .getConfig()
                               .getMaxBlocks();
        HashSet<Block> logsToBreak = new HashSet<>();
        Queue<Block> queue = new ArrayDeque<>();
        queue.add(block);
        while (!queue.isEmpty() && logsToBreak.size() < maxBlocks) {
            Block current = queue.poll();
            if (!isSameLog(current, targetLogId, logBlocks)) {
                continue;
            }
            if (!logsToBreak.add(current)) continue;
            for (int y = -1; y <= 1; y++) {
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        Block neighbor = current.offsetPos(x, y, z);
                        if (isSameLog(neighbor, targetLogId, logBlocks)) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }
        if (!TreeValidator.isValidTree(block, logsToBreak)) {
            return;
        }

        int logsBrokenCount = 0;

        boolean breakLeaves = TreeCap.getInstance()
                                     .getConfig()
                                     .isBreakLeaves();
        if (breakLeaves) {
            LeavesManager.processLeaves(logsToBreak,
                                        usedItem,
                                        player,
                                        logBlocks);
        }
        for (Block log : logsToBreak) {
            if (log.equals(block)) {
                continue;
            }
            if (!(player.getGameMode() == GameMode.CREATIVE)) {
                Set<ItemStack> drops = log.getBlockState()
                                          .getBehavior()
                                          .getDrops(log, usedItem, player);

                var pos = log.getPosition();
                Vector3d dropPos = new Vector3d(pos.x(), pos.y(), pos.z());

                for (ItemStack drop : drops) {
                    player.getDimension()
                          .dropItem(drop, dropPos);
                }
            }
            if (player.getDimension()
                      .setBlockState(log.getPosition(),
                                     BlockTypes.AIR.getDefaultState())) {
                logsBrokenCount++;
            }
        }
    }

    private static boolean isSameLog(
            Block block,
            String targetLogId,
            List<String> logBlocks
                                    ) {
        return block.getBlockType()
                    .getIdentifier()
                    .toString()
                    .equalsIgnoreCase(targetLogId) && isConfiguredLog(block,
                                                                      logBlocks);
    }

    private static boolean isConfiguredLog(
            Block block,
            List<String> logBlocks
                                          ) {
        if (block.getBlockType()
                 .hasBlockTag(BlockTags.LOG)) {
            return true;
        }
        String blockID = block.getBlockType()
                              .getIdentifier()
                              .toString();
        return logBlocks.stream()
                        .anyMatch(id -> id.equalsIgnoreCase(blockID));
    }
}
