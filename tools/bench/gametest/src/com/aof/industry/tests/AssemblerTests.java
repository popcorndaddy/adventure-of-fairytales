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

    @InGame(ticks = 360)
    public static void craftsAChainFromStorage(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.OAK_LOG, 3), new ItemStack(Items.COAL, 1));
        h.runAfterDelay(2, () -> is(a.request(Items.TORCH, 4, h.makeMockPlayer()), "torches can be made"));
        h.runAfterDelay(340,   // ingredients float in before each part now (owner, 25 Dec), so a job takes longer
                () -> {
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

    @InGame(ticks = 340)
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
        h.runAfterDelay(320, () -> {   // the gathering show before each part adds time
            is(c.countItem(Items.TORCH) == 4, "Start made 4 torches: " + c.countItem(Items.TORCH));
            is(a.saveWithoutMetadata().getList("Saved", 8).size() == 1, "the saved recipe is kept");
            h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: a machine nowhere near the Assembler's storage joins by itself when it's within 24 blocks. */
    @InGame(ticks = 20, batch = "machines")
    public static void aMachineNearbyJoinsByItself(GameTestHelper h) {
        var a = place(h); BlockPos far = new BlockPos(6, 1, 6);
        h.setBlock(far, Blocks.FURNACE);
        h.runAfterDelay(2, () -> { is(a.storage().machines().stream().anyMatch(m -> m.pos().equals(h.absolutePos(far))), "the furnace 4 blocks off should join: " + a.storage().machines()); h.succeed(); });
    }

    @InGame(ticks = 640, batch = "machines")
    public static void aTouchingFurnaceSmeltsForTheChain(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.RAW_IRON, 1), new ItemStack(Items.COAL, 1));
        h.setBlock(new BlockPos(1, 1, 1), Blocks.FURNACE);                   // touching the chest, not the Assembler
        h.runAfterDelay(2, () -> {
            is(a.storage().machines().stream().anyMatch(m -> m.pos().equals(h.absolutePos(new BlockPos(1, 1, 1)))), "the furnace joins: " + a.storage().machines());
            is(a.request(Items.IRON_NUGGET, 9, h.makeMockPlayer()), "nuggets can be planned through the furnace");
        });
        h.runAfterDelay(30, () -> is(a.state() == AssemblerBlockEntity.State.MACHINE, "smelting first: " + a.state() + " " + a.missing()));
        h.runAfterDelay(50, () -> {                                           // the raw iron floats over from the chest
            is(a.flights().size() == 1 && !a.flights().get(0).home() && a.flights().get(0).stack().is(Items.RAW_IRON), "raw iron in the air: " + a.flights());
            var held = a.saveWithoutMetadata().getList("Held", 10);
            is(held.stream().anyMatch(t -> ItemStack.of((net.minecraft.nbt.CompoundTag) t).is(Items.RAW_IRON)), "saving mid-air keeps it: " + held);
        });
        h.runAfterDelay(620, () -> {
            is(a.flights().isEmpty(), "nothing left in the air: " + a.flights());
            is(c.countItem(Items.IRON_NUGGET) == 9 && c.countItem(Items.RAW_IRON) == 0, "9 nuggets from smelted raw iron: " + c.countItem(Items.IRON_NUGGET));
            is(c.countItem(Items.COAL) == 0, "the coal went in as fuel");
            h.succeed();
        });
    }

    @InGame(ticks = 700, batch = "machines")
    public static void itWaitsForFuel(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.RAW_GOLD, 1));
        h.setBlock(new BlockPos(1, 1, 1), Blocks.FURNACE);
        h.runAfterDelay(2, () -> a.request(Items.GOLD_INGOT, 1, h.makeMockPlayer()));
        h.runAfterDelay(40, () -> is(a.missing().containsKey(Items.COAL) && a.state() == AssemblerBlockEntity.State.MACHINE, "no fuel shown: " + a.missing()));
        h.runAfterDelay(50, () -> c.setItem(5, new ItemStack(Items.CHARCOAL)));
        h.runAfterDelay(680, () -> { is(c.countItem(Items.GOLD_INGOT) == 1, "goes on once there's fuel: " + c.countItem(Items.GOLD_INGOT)); h.succeed(); });
    }

    @InGame(ticks = 900, batch = "machines")
    public static void ourHearthSmelterWorksToo(GameTestHelper h) {
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.RAW_COPPER, 2), new ItemStack(Items.COAL, 2));
        h.setBlock(new BlockPos(0, 1, 2), Registry.HEARTH_SMELTER.get());     // touching the Assembler's boiler end
        h.runAfterDelay(2, () -> is(a.request(Items.COPPER_INGOT, 2, h.makeMockPlayer()), "copper can be planned through the Hearth Smelter"));
        h.runAfterDelay(880, () -> { is(c.countItem(Items.COPPER_INGOT) == 2, "2 copper ingots: " + c.countItem(Items.COPPER_INGOT) + " " + a.state() + " " + a.missing()); h.succeed(); });
    }

    @InGame(ticks = 560, batch = "machines")
    public static void createsPressOnADepotWorks(GameTestHelper h) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("create")) { h.succeed(); return; }
        var a = place(h);
        var c = chest(h, FRONT, new ItemStack(Items.IRON_INGOT, 2));
        h.setBlock(new BlockPos(1, 1, 1), com.simibubi.create.AllBlocks.DEPOT.getDefaultState());
        h.setBlock(new BlockPos(1, 3, 1), com.simibubi.create.AllBlocks.MECHANICAL_PRESS.getDefaultState()
                .setValue(com.simibubi.create.content.kinetics.base.HorizontalKineticBlock.HORIZONTAL_FACING, net.minecraft.core.Direction.EAST));
        h.setBlock(new BlockPos(0, 3, 1), com.simibubi.create.AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING, net.minecraft.core.Direction.EAST));
        var sheet = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "iron_sheet"));
        h.runAfterDelay(5, () -> is(a.request(sheet, 2, h.makeMockPlayer()), "iron sheets can be planned through the depot and press: " + a.storage().machines()));
        h.runAfterDelay(540, () -> { is(c.countItem(sheet) == 2, "2 sheets pressed: " + c.countItem(sheet) + " " + a.state() + " stuck " + a.stuck()); h.succeed(); });
    }

    private static net.minecraft.world.level.block.state.BlockState tryPlace(GameTestHelper h, net.minecraft.world.entity.player.Player p, BlockPos at) {
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(at)), Direction.UP, h.absolutePos(at), false);
        return Registry.ASSEMBLER.get().getStateForPlacement(new net.minecraft.world.item.context.BlockPlaceContext(p, net.minecraft.world.InteractionHand.MAIN_HAND,
                new ItemStack(Registry.ASSEMBLER.get()), hit));
    }

    @InGame(ticks = 60)
    public static void onePerPlayer(GameTestHelper h) {
        var p = h.makeMockPlayer();
        BlockState s = Registry.ASSEMBLER.get().defaultBlockState().setValue(AssemblerBlock.FACING, Direction.NORTH);
        h.setBlock(C, s);
        Registry.ASSEMBLER.get().setPlacedBy(h.getLevel(), h.absolutePos(C), s, p, new ItemStack(Registry.ASSEMBLER.get()));
        var rec = com.aof.industry.assembler.AssemblerRecords.of(h.getLevel().getServer());
        is(h.absolutePos(C).equals(rec.where(p.getUUID()).pos()), "recorded as theirs");
        is(tryPlace(h, p, new BlockPos(2, 1, 4)) == null, "a second one is refused");
        is(tryPlace(h, h.makeMockPlayer(), new BlockPos(2, 1, 4)) != null, "someone else can still build their own");
        h.getLevel().destroyBlock(h.absolutePos(C), false);
        h.runAfterDelay(2, () -> {
            is(rec.where(p.getUUID()) == null, "breaking it frees them to build another");
            is(tryPlace(h, p, new BlockPos(2, 1, 4)) != null, "and they can");
            h.succeed();
        });
    }

    @InGame(ticks = 60)
    public static void jeisSaveButtonSavesToYourAssembler(GameTestHelper h) {
        var p = h.makeMockPlayer(); var server = h.getLevel().getServer();
        var torch = new net.minecraft.resources.ResourceLocation("minecraft:torch");
        var rec = com.aof.industry.assembler.AssemblerRecords.of(h.getLevel().getServer());
        is(com.aof.industry.assembler.AssemblerSync.toggle(server, p.getUUID(), torch) == com.aof.industry.assembler.AssemblerSync.Result.NO_ASSEMBLER && rec.saved(p.getUUID()).isEmpty(), "nothing saved without an Assembler");
        BlockState s = Registry.ASSEMBLER.get().defaultBlockState().setValue(AssemblerBlock.FACING, Direction.NORTH);
        h.setBlock(C, s);
        Registry.ASSEMBLER.get().setPlacedBy(h.getLevel(), h.absolutePos(C), s, p, new ItemStack(Registry.ASSEMBLER.get()));
        var a = (AssemblerBlockEntity) h.getBlockEntity(C);
        com.aof.industry.assembler.AssemblerSync.toggle(server, p.getUUID(), torch);
        is(a.saved().contains(torch), "saved, and the Assembler shows it");
        com.aof.industry.assembler.AssemblerSync.toggle(server, p.getUUID(), new net.minecraft.resources.ResourceLocation("minecraft:iron_ingot_from_smelting_raw_iron"));
        is(a.saved().size() == 2, "a furnace recipe can be saved too");
        com.aof.industry.assembler.AssemblerSync.toggle(server, p.getUUID(), new net.minecraft.resources.ResourceLocation("minecraft:map_cloning"));
        is(a.saved().size() == 2, "special recipes can't");
        com.aof.industry.assembler.AssemblerSync.toggle(server, p.getUUID(), torch);
        is(!a.saved().contains(torch), "pressing again takes it off");
        h.getLevel().destroyBlock(h.absolutePos(C), false);
        h.runAfterDelay(2, () -> { is(rec.saved(p.getUUID()).size() == 1, "saved recipes stay with the player"); h.succeed(); });
    }

    @InGame(ticks = 80)
    public static void aSavedFurnaceRecipeNeedsAFurnace(GameTestHelper h) {
        var a = place(h);
        chest(h, FRONT, new ItemStack(Items.RAW_IRON, 2), new ItemStack(Items.COAL, 1));
        var m = new com.aof.industry.assembler.AssemblerMenu(1, h.makeMockPlayer().getInventory(), a);
        h.runAfterDelay(2, () -> {
            m.pick(new net.minecraft.resources.ResourceLocation("minecraft:iron_ingot_from_smelting_raw_iron"));
            is(m.view().result().is(Items.IRON_INGOT) && !m.view().canMake(), "picked, but no furnace yet: " + m.view().status().getString());
            h.setBlock(new BlockPos(1, 1, 1), Blocks.FURNACE);
        });
        h.runAfterDelay(50, () -> {                                      // after the Assembler looks again (every 2 seconds)
            is(m.view().canMake(), "with a furnace touching it can: " + m.view().status().getString() + " " + m.view().plan());
            h.succeed();
        });
    }
}
