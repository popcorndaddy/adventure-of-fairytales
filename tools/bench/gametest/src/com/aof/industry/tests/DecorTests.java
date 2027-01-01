package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.decor.Decor;
import com.aof.industry.decor.MetalCutterMenu;
import com.aof.industry.decor.Pieces;
import com.aof.industry.decor.TwoWide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import static com.aof.industry.tests.FullPassTests.*;

/** The full pass, batch 9: decor and the working pieces. */
public class DecorTests {
    static FakePlayer hand(GameTestHelper h, ItemStack s) { FakePlayer p = FakePlayerFactory.getMinecraft(h.getLevel()); p.getInventory().clearContent(); p.getAbilities().instabuild = false; p.setShiftKeyDown(false); p.setItemInHand(InteractionHand.MAIN_HAND, s); return p; }
    /** Right-clicks a block at a spot within it (0 to 1 each way). */
    static void click(GameTestHelper h, FakePlayer who, BlockPos p, Direction face, double x, double y, double z) {
        BlockPos q = h.absolutePos(p); h.getLevel().getBlockState(q).use(h.getLevel(), who, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(q.getX() + x, q.getY() + y, q.getZ() + z), face, q, false));
    }
    /** Places what's in hand against a face, looking the given way. */
    static void place(GameTestHelper h, FakePlayer who, BlockPos on, Direction face, double x, double y, double z, float yaw) {
        who.setYRot(yaw); who.setXRot(0); who.setYHeadRot(yaw); BlockPos q = h.absolutePos(on); ItemStack s = who.getMainHandItem();
        s.useOn(new net.minecraft.world.item.context.UseOnContext(who, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(q.getX() + x, q.getY() + y, q.getZ() + z), face, q, false)));
    }
    private static Block b(String n) { return Decor.BLOCKS.get(n).get(); }

    @InGame(ticks = 20)
    public static void theMetalCutterCutsAnyMetal(GameTestHelper h) {
        for (int x = 1; x < 5; x++) h.setBlock(at(x, 0, 2), Blocks.STONE);
        var p = hand(h, new ItemStack(Registry.METAL_CUTTER.get())); place(h, p, at(2, 0, 2), Direction.UP, .5, 1, .5, 0);
        BlockState s = h.getBlockState(at(2, 1, 2)); is(s.is(Registry.METAL_CUTTER.get()), "placed"); BlockPos o = at(2, 1, 2).relative(TwoWide.across(s)); is(h.getBlockState(o).is(Registry.METAL_CUTTER.get()) && h.getBlockState(o).getValue(TwoWide.OTHER) != s.getValue(TwoWide.OTHER), "both halves");
        var m = new MetalCutterMenu(1, p.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(at(2, 1, 2))));
        for (var in : new ItemStack[]{new ItemStack(Items.IRON_BLOCK, 2), new ItemStack(Registry.EMBERBRASS_INGOT.get(), 2), new ItemStack(Items.COPPER_INGOT, 2), new ItemStack(Registry.STEEL_BLOCK.get(), 2), new ItemStack(Registry.RUNESTEEL_INGOT.get(), 2)}) {
            m.box.setItem(0, in.copy()); is(m.recipes().size() >= 6, in + " has its patterns: " + m.recipes().size());
            m.clickMenuButton(p, 0); ItemStack out = m.getSlot(1).getItem(); is(!out.isEmpty(), "something is cut from " + in); m.quickMoveStack(p, 1); is(p.getInventory().countItem(out.getItem()) >= out.getCount(), "and taken"); p.getInventory().clearContent();
        }
        m.box.setItem(0, new ItemStack(Items.STONE)); is(m.recipes().isEmpty(), "stone isn't metal"); m.box.setItem(0, ItemStack.EMPTY);
        h.getLevel().destroyBlock(h.absolutePos(o), true); is(h.getBlockState(at(2, 1, 2)).isAir(), "the other half goes with it");
        h.runAfterDelay(5, () -> { h.assertItemEntityCountIs(Registry.METAL_CUTTER.get().asItem(), at(2, 1, 2), 3, 1); h.succeed(); });
    }
    @InGame(ticks = 20)
    public static void railingsStandOnEdgesAndCatwalks(GameTestHelper h) {
        h.setBlock(at(2, 0, 2), Blocks.STONE); Block r = b("iron_railing"), c = b("iron_catwalk");
        var p = hand(h, new ItemStack(r, 8)); place(h, p, at(2, 0, 2), Direction.UP, .5, 1, .1, 0); place(h, p, at(2, 1, 2), Direction.UP, .95, .5, .5, 0);
        BlockState s = h.getBlockState(at(2, 1, 2)); is(s.is(r) && s.getValue(BlockStateProperties.NORTH) && s.getValue(BlockStateProperties.EAST) && !s.getValue(BlockStateProperties.SOUTH), "two edges of one block: " + s); is(p.getMainHandItem().getCount() == 6, "two used");
        h.setBlock(at(4, 2, 2), c); click(h, p, at(4, 2, 2), Direction.UP, .05, .1, .5); s = h.getBlockState(at(4, 2, 2)); is(s.getValue(BlockStateProperties.WEST), "on the catwalk"); is(p.getMainHandItem().getCount() == 5, "one more");
        p = hand(h, ItemStack.EMPTY); p.setShiftKeyDown(true); click(h, p, at(4, 2, 2), Direction.UP, .05, .1, .5); is(!h.getBlockState(at(4, 2, 2)).getValue(BlockStateProperties.WEST) && p.getInventory().countItem(r.asItem()) == 1, "taken off again"); p.setShiftKeyDown(false);
        h.getLevel().destroyBlock(h.absolutePos(at(2, 1, 2)), true); h.runAfterDelay(5, () -> { h.assertItemEntityCountIs(r.asItem(), at(2, 1, 2), 3, 2); h.succeed(); });
    }
    @InGame(ticks = 20)
    public static void framedGlassJoinsUp(GameTestHelper h) {
        Block g = b("copper_framed_glass"); h.setBlock(at(2, 1, 2), g); h.setBlock(at(3, 1, 2), g); h.setBlock(at(2, 2, 2), b("iron_framed_glass"));
        BlockState s = h.getBlockState(at(2, 1, 2)); is(s.getValue(BlockStateProperties.EAST) && !s.getValue(BlockStateProperties.UP), "to its own kind only"); h.setBlock(at(3, 1, 2), Blocks.AIR); is(!h.getBlockState(at(2, 1, 2)).getValue(BlockStateProperties.EAST), "and lets go"); h.succeed();
    }
    @InGame(ticks = 20)
    public static void theToolRackHangsTools(GameTestHelper h) {
        for (int x = 1; x < 6; x++) h.setBlock(at(x, 2, 4), Blocks.STONE);
        var p = hand(h, new ItemStack(Registry.TOOL_RACK.get())); p.setPos(Vec3.atCenterOf(h.absolutePos(at(3, 2, 1)))); place(h, p, at(3, 2, 4), Direction.NORTH, .5, .5, 0, 0);
        BlockPos main = at(3, 2, 3); is(h.getBlockState(main).is(Registry.TOOL_RACK.get()), "hung"); BlockPos other = main.relative(TwoWide.across(h.getBlockState(main))); BlockPos holds = h.getBlockState(main).getValue(TwoWide.OTHER) ? other : main;
        Pieces.ToolRackEntity r = be(h, holds);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD); sword.setDamageValue(7); p.setItemInHand(InteractionHand.MAIN_HAND, sword); click(h, p, holds, Direction.NORTH, .1, .5, .9); is(p.getMainHandItem().isEmpty() && r.tools.get(0).getDamageValue() == 7, "the sword's up: " + r.tools);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE)); click(h, p, holds.east(), Direction.NORTH, .9, .5, .9); is(r.tools.get(3).is(Items.IRON_PICKAXE), "the pickaxe is on the far peg: " + r.tools);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT)); click(h, p, holds, Direction.NORTH, .6, .5, .9); is(r.tools.get(1).isEmpty(), "not dirt");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); click(h, p, holds, Direction.NORTH, .1, .5, .9); is(p.getMainHandItem().is(Items.DIAMOND_SWORD), "and down again");
        h.setBlock(holds.south(), Blocks.AIR); is(h.getBlockState(holds).isAir() && h.getBlockState(holds.east()).isAir(), "it falls with the wall");
        h.runAfterDelay(5, () -> { h.assertItemEntityCountIs(Items.IRON_PICKAXE, holds, 3, 1); h.assertItemEntityCountIs(Registry.TOOL_RACK.get().asItem(), holds, 3, 1); h.succeed(); });
    }
    @InGame(ticks = 20)
    public static void theRainBarrelFillsAndPours(GameTestHelper h) {
        h.setBlock(at(2, 1, 2), Registry.RAIN_BARREL.get()); Pieces.RainBarrelEntity r = be(h, at(2, 1, 2)); var s = h.getBlockState(at(2, 1, 2));
        for (int i = 0; i < 2; i++) s.getBlock().handlePrecipitation(h.getBlockState(at(2, 1, 2)), h.getLevel(), h.absolutePos(at(2, 1, 2)), Biome.Precipitation.RAIN); s.getBlock().handlePrecipitation(h.getBlockState(at(2, 1, 2)), h.getLevel(), h.absolutePos(at(2, 1, 2)), Biome.Precipitation.SNOW);
        is(r.tank.getFluidAmount() == 2000 && h.getBlockState(at(2, 1, 2)).getValue(Pieces.RainBarrel.FULL) == 2, "two showers");
        var p = hand(h, new ItemStack(Items.BUCKET)); click(h, p, at(2, 1, 2), Direction.NORTH, .5, .5, 0); is(p.getMainHandItem().is(Items.WATER_BUCKET) && r.tank.getFluidAmount() == 1000, "a bucket");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE)); click(h, p, at(2, 1, 2), Direction.NORTH, .5, .5, 0); is(p.getMainHandItem().is(Items.POTION) && r.tank.getFluidAmount() == 750, "a bottle"); h.succeed();
    }
    @InGame(ticks = 20)
    public static void skyLanternsKeepTheirColour(GameTestHelper h) {
        var lamp = Registry.SKY_LANTERNS.get(1).get(); ItemStack red = Pieces.LanternItem.of(lamp, DyeColor.RED); h.setBlock(at(2, 0, 2), Blocks.STONE); h.setBlock(at(4, 2, 2), lamp);
        var p = hand(h, red.copy()); place(h, p, at(2, 0, 2), Direction.UP, .5, 1, .5, 0); is(h.getBlockState(at(2, 1, 2)).getValue(Pieces.SkyLantern.COLOUR) == DyeColor.RED, "red stays red");
        h.getLevel().destroyBlock(h.absolutePos(at(2, 1, 2)), true); h.getLevel().destroyBlock(h.absolutePos(at(4, 2, 2)), true);
        var grid = new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) { public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player q, int i) { return ItemStack.EMPTY; } public boolean stillValid(net.minecraft.world.entity.player.Player q) { return true; } }, 3, 3);
        grid.setItem(0, red); grid.setItem(4, new ItemStack(Items.BLUE_DYE)); var r = h.getLevel().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, h.getLevel());
        is(r.isPresent() && Pieces.LanternItem.colour(r.get().assemble(grid, h.getLevel().registryAccess())) == DyeColor.BLUE, "dyed in the grid");
        h.runAfterDelay(5, () -> { var all = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(at(3, 1, 2))).inflate(3)).stream().map(net.minecraft.world.entity.item.ItemEntity::getItem).filter(i -> i.is(lamp.asItem())).toList();
            is(all.stream().anyMatch(i -> ItemStack.isSameItemSameTags(i, Pieces.LanternItem.of(lamp, DyeColor.RED))) && all.stream().anyMatch(i -> !i.hasTag()), "both drop as they were: " + all); h.succeed(); });
    }
    @InGame(ticks = 20)
    public static void theWallClockSwitches(GameTestHelper h) {
        h.setBlock(at(2, 1, 4), Blocks.STONE); h.setBlock(at(2, 1, 3), Registry.WALL_CLOCK.get().defaultBlockState().setValue(Pieces.WallClock.FACING, Direction.NORTH));
        click(h, hand(h, ItemStack.EMPTY), at(2, 1, 3), Direction.NORTH, .5, .5, .9); is(h.getBlockState(at(2, 1, 3)).getValue(Pieces.WallClock.GAME), "to game time"); h.setBlock(at(2, 1, 4), Blocks.AIR); is(h.getBlockState(at(2, 1, 3)).isAir(), "and needs its wall"); h.succeed();
    }
    @InGame(ticks = 20)
    public static void everyDecorBlockCanBeMade(GameTestHelper h) {
        var made = new java.util.HashSet<net.minecraft.world.item.Item>(); for (var r : h.getLevel().getRecipeManager().getRecipes()) { var o = r.getResultItem(h.getLevel().registryAccess()); if (!o.isEmpty()) made.add(o.getItem()); }
        var not = new java.util.ArrayList<String>(); Decor.BLOCKS.forEach((n, x) -> { if (!made.contains(x.get().asItem())) not.add(n); }); Registry.GLOBES.forEach((n, x) -> { if (Registry.GLOBE_PLACES.get(n).isEmpty() && !made.contains(x.get().asItem())) not.add(n); });
        is(not.isEmpty(), "no recipe: " + not); h.succeed();
    }
}
