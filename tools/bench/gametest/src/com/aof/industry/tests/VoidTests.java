package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.heat.EmberBoilerBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import com.aof.industry.voidlink.VoidLinkBlock;
import com.aof.industry.voidlink.VoidLinkBlockEntity;
import com.aof.industry.voidlink.VoidLinkItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import static com.aof.industry.tests.FullPassTests.*;

/** The full pass, batch 5: Void Links in every use, and the Void Pouch. */
public class VoidTests {
    private static ItemStack pair() { ItemStack s = new ItemStack(Registry.VOID_LINK.get(), 2); VoidLinkItem.mark(s, java.util.UUID.randomUUID(), DyeColor.RED); return s; }
    private static VoidLinkBlockEntity clip(Level l, BlockPos p, Direction out, ItemStack s) {
        var st = Registry.VOID_LINK.get().defaultBlockState().setValue(VoidLinkBlock.FACING, out).setValue(VoidLinkBlock.COLOUR, DyeColor.RED);
        l.setBlock(p, st, 3); st.getBlock().setPlacedBy(l, p, st, null, s); return (VoidLinkBlockEntity) l.getBlockEntity(p);
    }
    private static VoidLinkBlockEntity clip(GameTestHelper h, BlockPos p, Direction out, ItemStack s) { return clip(h.getLevel(), h.absolutePos(p), out, s); }

    @InGame(ticks = 200)
    public static void aPipeFillsAChestAcrossTheGap(GameTestHelper h) {
        ItemStack s = pair();
        h.setBlock(at(0, 1, 0), Blocks.CHEST); h.setBlock(at(5, 1, 5), Blocks.CHEST);
        h.setBlock(at(1, 1, 0), Registry.ITEM_PIPE.get());
        clip(h, at(2, 1, 0), Direction.EAST, s); var b = clip(h, at(5, 2, 5), Direction.UP, s);
        is(b.other() != null, "the two should know each other");
        ((ItemPipeBlockEntity) be(h, at(1, 1, 0))).setMode(Direction.WEST, SideMode.OUTPUT);
        ((Container) be(h, at(0, 1, 0))).setItem(0, new ItemStack(Items.APPLE, 20));
        h.runAfterDelay(190, () -> { is(((Container) be(h, at(5, 1, 5))).countItem(Items.APPLE) == 20, "all 20: " + ((Container) be(h, at(5, 1, 5))).countItem(Items.APPLE)); h.succeed(); });
    }
    @InGame(ticks = 260)
    public static void twoPipesJoinThroughAPair(GameTestHelper h) {
        ItemStack s = pair();
        h.setBlock(at(0, 1, 0), Blocks.CHEST); h.setBlock(at(1, 1, 0), Registry.ITEM_PIPE.get()); clip(h, at(2, 1, 0), Direction.EAST, s);
        h.setBlock(at(0, 1, 4), Blocks.BARREL); h.setBlock(at(1, 1, 4), Registry.ITEM_PIPE.get()); clip(h, at(2, 1, 4), Direction.EAST, s);
        ((ItemPipeBlockEntity) be(h, at(1, 1, 0))).setMode(Direction.WEST, SideMode.OUTPUT);
        ((Container) be(h, at(0, 1, 0))).setItem(0, new ItemStack(Items.APPLE, 20));
        h.runAfterDelay(250, () -> { is(((Container) be(h, at(0, 1, 4))).countItem(Items.APPLE) == 20, "all 20: " + ((Container) be(h, at(0, 1, 4))).countItem(Items.APPLE)); h.succeed(); });
    }
    @InGame(ticks = 100)
    public static void aLinkSetToTakeEmptiesItsBlock(GameTestHelper h) {
        ItemStack s = pair(); h.setBlock(at(0, 1, 0), Registry.COPPER_TANK.get()); h.setBlock(at(4, 1, 4), Registry.EMBERBRASS_TANK.get());
        var a = clip(h, at(1, 1, 0), Direction.EAST, s); clip(h, at(5, 1, 4), Direction.EAST, s);
        fluid(h, at(0, 1, 0)).fill(new FluidStack(Fluids.LAVA, 8000), IFluidHandler.FluidAction.EXECUTE);
        h.runAfterDelay(30, () -> { is(fluid(h, at(4, 1, 4)).getFluidInTank(0).isEmpty(), "nothing moves until it's told to"); h.useBlock(at(1, 1, 0)); is(a.draws(), "a click sets it to take"); });
        h.runAfterDelay(90, () -> { is(fluid(h, at(4, 1, 4)).getFluidInTank(0).getAmount() == 8000, "all the lava went over: " + fluid(h, at(4, 1, 4)).getFluidInTank(0).getAmount()); h.succeed(); });
    }
    @InGame(ticks = 200)
    public static void itReachesTheNether(GameTestHelper h) {
        ItemStack s = pair(); var nether = h.getLevel().getServer().getLevel(Level.NETHER); BlockPos far = new BlockPos(8, 100, 8);
        nether.getChunkAt(far); nether.setBlock(far, Blocks.BARREL.defaultBlockState(), 3); var b = clip(nether, far.above(), Direction.UP, s);
        h.setBlock(at(1, 1, 1), Blocks.CHEST); var a = clip(h, at(1, 2, 1), Direction.UP, s); ((Container) be(h, at(1, 1, 1))).setItem(0, new ItemStack(Items.DIAMOND, 5));
        h.useBlock(at(1, 2, 1));
        h.runAfterDelay(150, () -> {
            is(a.other() != null && nether.getForcedChunks() != null, "linked"); int n = ((Container) nether.getBlockEntity(far)).countItem(Items.DIAMOND);
            nether.removeBlock(far.above(), false); nether.setBlock(far, Blocks.AIR.defaultBlockState(), 3);
            is(n == 5, "5 diamonds in the Nether: " + n); is(a.other() == null, "a broken link leaves the other alone"); h.succeed();
        });
    }
    @InGame(ticks = 260)
    public static void heatGoesThrough(GameTestHelper h) {
        ItemStack s = pair(); h.setBlock(at(0, 1, 0), face(Registry.EMBER_BOILER.get(), Direction.NORTH)); EmberBoilerBlockEntity f = be(h, at(0, 1, 0)); f.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 4));
        h.setBlock(at(1, 1, 0), Registry.HEAT_PIPE.get()); clip(h, at(2, 1, 0), Direction.EAST, s);
        h.setBlock(at(5, 1, 5), face(Registry.HEARTH_SMELTER.get(), Direction.NORTH)); clip(h, at(5, 2, 5), Direction.UP, s);
        MachineBlockEntity m = be(h, at(5, 1, 5)); m.setItem(0, new ItemStack(Items.RAW_IRON));
        h.runAfterDelay(80, () -> is(m.isHeated() && f.isBurning(), "the smelter should be heated through the pair"));
        h.runAfterDelay(90, h::succeed);
    }
    @InGame(ticks = 260)
    public static void turningGoesThrough(GameTestHelper h) {
        ItemStack s = pair(); h.setBlock(at(0, 1, 1), face(Registry.EMBER_BOILER.get(), Direction.WEST)); h.setBlock(at(1, 1, 1), along(Registry.FLYWHEEL.get(), Direction.Axis.X));
        EmberBoilerBlockEntity f = be(h, at(0, 1, 1)); f.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 2));
        h.setBlock(at(2, 1, 1), along(Registry.WOODEN_SHAFT.get(), Direction.Axis.X)); clip(h, at(3, 1, 1), Direction.EAST, s);
        h.setBlock(at(5, 1, 5), along(Registry.WOODEN_SHAFT.get(), Direction.Axis.Z)); clip(h, at(5, 1, 6), Direction.SOUTH, s);
        h.setBlock(at(5, 1, 4), face(Registry.MECHANICAL_PRESS.get(), Direction.NORTH)); MechanicalPressBlockEntity p = be(h, at(5, 1, 4)); p.setItem(0, new ItemStack(Items.IRON_INGOT));
        h.runAfterDelay(240, () -> { is(p.made() == 1, "a plate pressed through the pair: " + p.made()); h.succeed(); });
    }
    @InGame(ticks = 20)
    public static void aVoidPouchTakesPartsYouWalkOver(GameTestHelper h) {
        var p = h.makeMockPlayer(); ItemStack pouch = new ItemStack(Registry.VOID_POUCH.get()); p.getInventory().setItem(3, pouch);
        var e = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(Registry.STEEL_PLATE.get(), 7));
        com.aof.industry.pouch.PartsPouchItem.pickUp(new net.minecraftforge.event.entity.player.EntityItemPickupEvent(p, e));
        is(com.aof.industry.pouch.PouchMenu.count(pouch) == 7, "7 plates in the pouch: " + com.aof.industry.pouch.PouchMenu.count(pouch));
        var d = new net.minecraft.world.entity.item.ItemEntity(h.getLevel(), 0, 0, 0, new ItemStack(Items.DIRT)); com.aof.industry.pouch.PartsPouchItem.pickUp(new net.minecraftforge.event.entity.player.EntityItemPickupEvent(p, d));
        is(com.aof.industry.pouch.PouchMenu.count(pouch) == 7, "dirt isn't a part"); h.succeed();
    }
}
