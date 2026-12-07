package com.aof.buddies.leafy;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

/**
 * How Leafy finds and reads a sorting crate, with no code link to the mod that makes it: the block is in the tag
 * {@code #aof_buddies:leafy_inbox}; its top face is the inbox he empties, its bottom face the "unsure" row he fills.
 */
public final class CrateFaces {
    private CrateFaces() {}
    public static final TagKey<Block> INBOX = BlockTags.create(new ResourceLocation("aof_buddies", "leafy_inbox"));

    public static boolean isCrate(BlockEntity be) { return be != null && be.getBlockState().is(INBOX); }
    public static IItemHandler inbox(BlockEntity be) { return be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null); }
    public static IItemHandler unsure(BlockEntity be) { return be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).orElse(null); }
    public static boolean empty(IItemHandler h) {
        if (h == null) return true;
        for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) return false;
        return true;
    }
}
