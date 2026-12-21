package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.assembler.AssemblerBlock;
import com.aof.industry.assembler.AssemblerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Owner, 20 Dec: the Assembler is placed whole, reaches storage by touching (the Sophisticated Storage route) and crafts chains. */
public final class AssemblerTests {
    private AssemblerTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    /** Facing north: parts run east from the boiler (x 1) to the dome (x 3), the controller in the middle. */
    private static final BlockPos C = new BlockPos(2, 1, 2), FRONT = new BlockPos(2, 1, 1);
    private static AssemblerBlockEntity place(GameTestHelper h) {
        BlockState s = Registry.ASSEMBLER.get().defaultBlockState().setValue(AssemblerBlock.FACING, Direction.NORTH);
        h.setBlock(C, s);
        Registry.ASSEMBLER.get().setPlacedBy(h.getLevel(), h.absolutePos(C), s, null, new ItemStack(Registry.ASSEMBLER.get()));
        return (AssemblerBlockEntity) h.getBlockEntity(C);
    }
    private static Container chest(GameTestHelper h, BlockPos p, ItemStack... in) {
        h.setBlock(p, Blocks.CHEST); var c = (Container) h.getBlockEntity(p); for (int i = 0; i < in.length; i++) c.setItem(i, in[i]); return c;
    }

    @InGame(ticks = 40)
    public static void placedWholeAndBrokenWhole(GameTestHelper h) {
        place(h);
        for (int x = 1; x <= 3; x++) for (int y = 1; y <= 2; y++) {
            BlockState s = h.getBlockState(new BlockPos(x, y, 2));
            is(s.is(Registry.ASSEMBLER.get()) && s.getValue(AssemblerBlock.PART) == (x - 1) * 2 + (y - 1), "part at x" + x + " y" + y + ": " + s);
        }
        h.getLevel().destroyBlock(h.absolutePos(new BlockPos(3, 2, 2)), true);
        h.runAfterDelay(5, () -> {
            for (int x = 1; x <= 3; x++) for (int y = 1; y <= 2; y++) is(h.getBlockState(new BlockPos(x, y, 2)).isAir(), "every part goes with it");
            int items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(3), e -> e.getItem().is(Registry.ASSEMBLER.get().asItem()))
                    .stream().mapToInt(e -> e.getItem().getCount()).sum();
            is(items == 1, "one Assembler back, not one per part: " + items);
            h.succeed();
        });
    }

    @InGame(ticks = 40)
    public static void storageJoinsByTouching(GameTestHelper h) {
        var a = place(h);
        chest(h, FRONT); chest(h, new BlockPos(1, 1, 1));                     // touching it, and touching that
        h.setBlock(new BlockPos(0, 1, 1), Registry.STORAGE_BRIDGE.get());       // a bridge carries on to...
        chest(h, new BlockPos(0, 1, 0));                                        // ...this one
        chest(h, new BlockPos(4, 1, 0));                                        // alone, touching nothing it reaches
        h.setBlock(new BlockPos(4, 1, 2), Blocks.FURNACE);                     // a machine is never storage
        h.runAfterDelay(2, () -> {
            var net = a.storage();
            is(net.size() == 3, "three chests reached (two touching, one over the bridge), not the lone one or the furnace: " + net.size());
            h.succeed();
        });
    }

    @InGame(ticks = 260)
    public static void craftsAChainFromStorage(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.OAK_LOG, 3), new ItemStack(Items.COAL, 1));
        h.runAfterDelay(2, () -> is(a.request(Items.TORCH, 4, h.makeMockPlayer()), "torches can be made"));
        h.runAfterDelay(240, () -> {
            is(a.state() == AssemblerBlockEntity.State.IDLE, "done by now: " + a.state() + " " + a.missing());
            is(c.countItem(Items.TORCH) == 4, "4 torches in the chest: " + c.countItem(Items.TORCH));
            is(c.countItem(Items.OAK_LOG) == 2 && c.countItem(Items.COAL) == 0, "one log and the coal used");
            is(c.countItem(Items.OAK_PLANKS) == 2 && c.countItem(Items.STICK) == 3, "the spare planks and sticks go back: "
                    + c.countItem(Items.OAK_PLANKS) + " planks, " + c.countItem(Items.STICK) + " sticks");
            h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void waitsForMissingItems(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.STICK, 1));
        h.runAfterDelay(2, () -> a.request(Items.TORCH, 4, h.makeMockPlayer()));
        h.runAfterDelay(20, () -> is(a.state() == AssemblerBlockEntity.State.WAITING && a.missing().containsKey(Items.COAL), "waits, missing coal: " + a.missing()));
        h.runAfterDelay(30, () -> c.setItem(1, new ItemStack(Items.COAL)));
        h.runAfterDelay(280, () -> { is(c.countItem(Items.TORCH) == 4, "carries on once the coal is there: " + c.countItem(Items.TORCH)); h.succeed(); });
    }

    @InGame(ticks = 60)
    public static void neverUsesItemsWithData(GameTestHelper h) {
        var a = place(h);
        ItemStack named = new ItemStack(Items.OAK_LOG, 4); named.setHoverName(Component.literal("Grandpa's log"));
        var c = chest(h, FRONT, named);
        h.runAfterDelay(2, () -> a.request(Items.OAK_PLANKS, 4, h.makeMockPlayer()));
        h.runAfterDelay(40, () -> {
            is(c.countItem(Items.OAK_LOG) == 4 && a.missing().containsKey(Items.OAK_LOG), "named logs aren't used: " + a.missing());
            h.succeed();
        });
    }

    @InGame(ticks = 240)
    public static void theScreenPlansSavesAndStarts(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.OAK_LOG, 1));
        var player = h.makeMockPlayer();
        var m = new com.aof.industry.assembler.AssemblerMenu(1, player.getInventory(), a);
        h.runAfterDelay(2, () -> {
            m.pick(new net.minecraft.resources.ResourceLocation("minecraft:torch"));
            var v = m.view();
            is(v.result().is(Items.TORCH) && !v.canMake(), "torch picked, can't start without coal");
            is(v.plan().get(0).kind() == com.aof.industry.assembler.AssemblerMenu.Cell.MISSING && v.plan().get(0).item().is(Items.COAL), "missing coal listed first: " + v.plan());
            is(v.plan().stream().anyMatch(l -> l.kind() == com.aof.industry.assembler.AssemblerMenu.Cell.NEED && l.item().is(Items.STICK)), "sticks to be made first");
            m.clickMenuButton(player, com.aof.industry.assembler.AssemblerMenu.SAVE);
            is(a.saved().size() == 1 && m.view().isSaved(), "saved");
            c.setItem(1, new ItemStack(Items.COAL));
        });
        h.runAfterDelay(6, () -> {
            is(m.view().canMake(), "with coal it can start: " + m.view().plan());
            m.clickMenuButton(player, com.aof.industry.assembler.AssemblerMenu.MAKE);
        });
        h.runAfterDelay(220, () -> {
            is(c.countItem(Items.TORCH) == 4, "Start made 4 torches: " + c.countItem(Items.TORCH));
            is(a.saveWithoutMetadata().getList("Saved", 8).size() == 1, "the saved recipe is kept");
            h.succeed();
        });
    }
}
