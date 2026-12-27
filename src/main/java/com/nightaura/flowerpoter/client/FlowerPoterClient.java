package com.nightaura.flowerpoter.client;

import com.nightaura.flowerpoter.config.FlowerPoterConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Client-side rail watcher. A newly placed rail triggers TNT minecart placement. */
public final class FlowerPoterClient implements ClientModInitializer {
    private static final int SCAN_RADIUS = 6;
    private static final Set<BlockPos> knownRails = new HashSet<>();
    private static BlockPos pendingRail;
    private static long placeAtTick;
    private static long reselectAtTick = -1;
    private static long lastPlacedTick = Long.MIN_VALUE;
    private static boolean initialized;

    @Override
    public void onInitializeClient() {
        FlowerPoterConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(FlowerPoterClient::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) {
            initialized = false;
            knownRails.clear();
            pendingRail = null;
            reselectAtTick = -1;
            return;
        }

        long now = client.level.getGameTime();
        Set<BlockPos> currentRails = scanRails(client);
        if (!initialized) {
            knownRails.addAll(currentRails);
            initialized = true;
        } else {
            for (BlockPos pos : currentRails) {
                if (!knownRails.contains(pos) && pendingRail == null) {
                    pendingRail = pos;
                    placeAtTick = now + FlowerPoterConfig.railPlaceCooldown();
                }
            }
            knownRails.clear();
            knownRails.addAll(currentRails);
        }

        if (pendingRail != null && now >= placeAtTick) {
            BlockPos rail = pendingRail;
            pendingRail = null;
            placeMinecart(client, rail, now);
        }

        // This is the functional equivalent of middle-click Pick Block: select the
        // remaining TNT minecart stack after the previous cart has been placed.
        if (reselectAtTick >= 0 && now >= reselectAtTick) {
            selectRemainingMinecart(client);
            reselectAtTick = -1;
        }
    }

    private static Set<BlockPos> scanRails(Minecraft client) {
        Set<BlockPos> found = new HashSet<>();
        BlockPos center = client.player.blockPosition();
        BlockPos.betweenClosedStream(center.offset(-SCAN_RADIUS, -3, -SCAN_RADIUS),
                center.offset(SCAN_RADIUS, 3, SCAN_RADIUS)).forEach(pos -> {
            if (client.level.getBlockState(pos).getBlock() instanceof BaseRailBlock) {
                found.add(pos.immutable());
            }
        });
        return found;
    }

    private static void placeMinecart(Minecraft client, BlockPos rail, long now) {
        if (!(client.level.getBlockState(rail).getBlock() instanceof BaseRailBlock)) return;
        if (now - lastPlacedTick < 1) return;

        Inventory inventory = client.player.getInventory();
        int slot = findMinecart(inventory);
        if (slot < 0) return; // No TNT minecarts left: do nothing.

        int selected = inventory.getSelectedSlot();
        if (slot >= 9) {
            // Swap the inventory stack into the selected hotbar slot using the normal
            // container click packet, so the server and client stay synchronized.
            client.gameMode.handleInventoryMouseClick(client.player.containerMenu.containerId,
                    slot, selected, ClickType.SWAP, client.player);
        } else {
            inventory.setSelectedSlot(slot);
        }

        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(rail), Direction.UP, rail, false);
        client.gameMode.useItemOn(client.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        lastPlacedTick = now;
        reselectAtTick = now + FlowerPoterConfig.middleClickCooldown();
    }

    private static void selectRemainingMinecart(Minecraft client) {
        if (client.player == null) return;
        int slot = findMinecart(client.player.getInventory());
        if (slot < 0) return;
        client.player.getInventory().setSelectedSlot(slot < 9 ? slot : client.player.getInventory().getSelectedSlot());
        // If the remaining stack is in the main inventory, swap it into the held slot.
        if (slot >= 9 && client.gameMode != null) {
            client.gameMode.handleInventoryMouseClick(client.player.containerMenu.containerId,
                    slot, client.player.getInventory().getSelectedSlot(), ClickType.SWAP, client.player);
        }
    }

    private static int findMinecart(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(Items.TNT_MINECART)) return i;
        }
        return -1;
    }
}
