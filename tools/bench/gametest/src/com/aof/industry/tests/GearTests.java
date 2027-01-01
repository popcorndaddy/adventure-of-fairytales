package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.anvil.ArtificersAnvilBlockEntity;
import com.aof.industry.bin.BinBlockEntity;
import com.aof.industry.gear.BuildersWandItem;
import com.aof.industry.gear.GrappleGunItem;
import com.aof.industry.gear.GrappleHook;
import com.aof.industry.gear.ToolBeltItem;
import com.aof.industry.pouch.PouchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.aof.industry.tests.FullPassTests.*;

/** The full pass, batch 6: gear on the anvil, the pouch feeding it, the wand, the belt and the Grapple. */
public class GearTests {
    private static ItemEntity popped(GameTestHelper h) { var l = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at(1, 2, 1))).inflate(2)); return l.isEmpty() ? null : l.get(0); }
    private static void lay(ArtificersAnvilBlockEntity a, Player p, net.minecraft.world.level.ItemLike i) { ItemStack s = new ItemStack(i); is(a.takes(s), "it should take " + s); a.lay(s, p); }
    private static void strike(ArtificersAnvilBlockEntity a) { for (int i = 0; i < 40 && !a.bare(); i++) a.strike(com.aof.industry.anim.AnvilWork.Hammer.values()[0]); }

    @InGame(ticks = 30)
    public static void theAnvilMakesAWand(GameTestHelper h) {
        h.setBlock(at(1, 1, 1), Registry.ARTIFICERS_ANVIL.get()); ArtificersAnvilBlockEntity a = be(h, at(1, 1, 1)); var p = h.makeMockPlayer();
        lay(a, p, Registry.MOONSILVER_INGOT.get()); lay(a, p, Items.STICK);
        for (int i = 0; i < 20; i++) a.strike(com.aof.industry.anim.AnvilWork.Hammer.values()[0]);
        is(!a.bare(), "a stick short, it shouldn't finish"); is(!a.takes(new ItemStack(Items.DIRT)), "dirt is no part of it");
        lay(a, p, Items.STICK); is(!a.takes(new ItemStack(Items.STICK)), "nor is a third stick"); strike(a);
        h.runAfterDelay(2, () -> { var e = popped(h); is(e != null && e.getItem().is(Registry.BUILDERS_WAND.get()), "a wand: " + e); h.succeed(); });
    }
    @InGame(ticks = 30)
    public static void anIngotAloneStillMakesAPlate(GameTestHelper h) {
        h.setBlock(at(1, 1, 1), Registry.ARTIFICERS_ANVIL.get()); ArtificersAnvilBlockEntity a = be(h, at(1, 1, 1)); lay(a, h.makeMockPlayer(), Items.IRON_INGOT); strike(a);
        h.runAfterDelay(2, () -> { var e = popped(h); is(e != null && e.getItem().is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "plates/iron"))), "a plate: " + e); h.succeed(); });
    }
    @InGame(ticks = 30)
    public static void aPouchFeedsTheAnvil(GameTestHelper h) {
        h.setBlock(at(1, 1, 1), Registry.ARTIFICERS_ANVIL.get()); ArtificersAnvilBlockEntity a = be(h, at(1, 1, 1)); var p = h.makeMockPlayer();
        ItemStack pouch = new ItemStack(Registry.PARTS_POUCH.get()); p.getInventory().setItem(5, pouch); PouchMenu.insert(pouch, new ItemStack(Registry.CLOCKWORK.get(), 2)); PouchMenu.insert(pouch, new ItemStack(Registry.VOIDSTONE_SHARD.get(), 4));
        for (int i = 0; i < 3; i++) lay(a, p, Items.IRON_INGOT); lay(a, p, Items.STICK);
        is(a.parts().size() == 5 && PouchMenu.count(pouch) == 5, "the clockwork came from the pouch: " + a.parts() + PouchMenu.count(pouch)); strike(a);
        h.runAfterDelay(2, () -> {
            var e = popped(h); is(e != null && e.getItem().is(Registry.GRAPPLE_GUN.get()), "a Grapple Gun: " + e); ItemStack gun = e.getItem().copy(); e.discard();
            gun.enchant(Registry.REACH.get(), 2); a.lay(gun, p); is(a.parts().size() == 5 && PouchMenu.count(pouch) == 1, "all four shards from the pouch"); strike(a);
        });
        h.runAfterDelay(6, () -> { var e = popped(h); is(e != null && e.getItem().is(Registry.VOID_GRAPPLE_GUN.get()) && e.getItem().getEnchantmentLevel(Registry.REACH.get()) == 2, "the Voidstone gun keeps Reach II: " + e); h.succeed(); });
    }
    @InGame(ticks = 30)
    public static void theWandPlacesASquare(GameTestHelper h) {
        for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) h.setBlock(at(x, 2, z), Blocks.AIR);
        h.setBlock(at(3, 1, 3), Blocks.STONE_BRICKS); var p = h.makeMockPlayer(); p.setPos(Vec3.atCenterOf(h.absolutePos(at(0, 3, 0))));
        h.setBlock(at(0, 1, 0), Registry.BLOCKS.getEntries().stream().filter(b -> b.getId().getPath().equals("oak_bin_1")).findFirst().orElseThrow().get()); BinBlockEntity bin = be(h, at(0, 1, 0)); bin.put(new ItemStack(Items.STONE_BRICKS, 20), -1, false);
        p.getInventory().setItem(3, new ItemStack(Items.STONE_BRICKS, 4)); ItemStack w = new ItemStack(Registry.BUILDERS_WAND.get()); p.setItemInHand(InteractionHand.MAIN_HAND, w);
        w.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(h.absolutePos(at(3, 1, 3))).add(0, .5, 0), Direction.UP, h.absolutePos(at(3, 1, 3)), false)));
        int n = 0; for (int x = 1; x <= 5; x++) for (int z = 1; z <= 5; z++) if (h.getBlockState(at(x, 2, z)).is(Blocks.STONE_BRICKS)) n++;
        is(n == 9, "3x3: " + n); is(p.getInventory().countItem(Items.STONE_BRICKS) == 0 && bin.drawers[0].count == 15, "4 from the inventory, 5 from the Bin: " + bin.drawers[0].count); h.succeed();
    }
    @InGame(ticks = 20)
    public static void theBeltSwapsWithYourHand(GameTestHelper h) {
        var p = player(h); ItemStack belt = new ItemStack(Registry.TOOL_BELT.get()); p.getInventory().setItem(8, belt); ToolBeltItem.open(belt).setStackInSlot(2, new ItemStack(Items.TORCH, 30));
        p.getInventory().selected = 0; p.getInventory().setItem(0, new ItemStack(Items.IRON_PICKAXE)); ToolBeltItem.swap(p, 2);
        boolean ok = p.getMainHandItem().is(Items.TORCH) && ToolBeltItem.open(belt).getStackInSlot(2).is(Items.IRON_PICKAXE);
        p.getInventory().setItem(0, new ItemStack(Registry.TOOL_BELT.get())); ToolBeltItem.swap(p, 3); boolean kept = p.getMainHandItem().is(Registry.TOOL_BELT.get());
        h.getLevel().removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); is(ok, "torches in hand, pickaxe on the belt"); is(kept, "no belts in belts"); h.succeed();
    }
    /** A player that's really in the world (the game test's own has no connection to send to). */
    private static net.minecraft.server.level.ServerPlayer player(GameTestHelper h) {
        var p = new net.minecraftforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "gear_test")); h.getLevel().addNewPlayer(p); return p;
    }
    private static net.minecraft.server.level.ServerPlayer shooter(GameTestHelper h, ItemStack gun) {
        var p = player(h); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); BlockPos at = h.absolutePos(at(0, 2, 2)); p.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, -90, 0);
        p.getInventory().clearContent(); p.getInventory().selected = 0; p.getInventory().setItem(0, gun); p.getInventory().setItem(4, new ItemStack(Registry.GRAPPLE_ROPE.get())); return p;
    }
    private static GrappleHook hook(GameTestHelper h) { var l = h.getLevel().getEntitiesOfClass(GrappleHook.class, new AABB(h.absolutePos(at(3, 3, 3))).inflate(8)); return l.isEmpty() ? null : l.get(0); }
    @InGame(ticks = 60, batch = "grapple1")
    public static void theGrappleBitesAndTheRopeComesBack(GameTestHelper h) {
        for (int y = 1; y <= 5; y++) for (int z = 0; z < 5; z++) h.setBlock(at(6, y, z), Blocks.STONE);
        var p = shooter(h, new ItemStack(Registry.GRAPPLE_GUN.get())); ItemStack gun = p.getMainHandItem(); gun.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        is(p.getInventory().countItem(Registry.GRAPPLE_ROPE.get()) == 0 && gun.getDamageValue() == 1, "the rope is out, one shot used");
        h.runAfterDelay(10, () -> { var k = hook(h); is(k != null && k.bit() >= 0, "it bit the wall: " + k); k.release(); });
        h.runAfterDelay(14, () -> { int n = p.getInventory().countItem(Registry.GRAPPLE_ROPE.get()); h.getLevel().removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); is(n == 1 && hook(h) == null, "the rope came back: " + n); h.succeed(); });
    }
    @InGame(ticks = 60, batch = "grapple2")
    public static void aCutLineLeavesTheRope(GameTestHelper h) {
        for (int y = 1; y <= 5; y++) for (int z = 0; z < 5; z++) h.setBlock(at(6, y, z), Blocks.STONE);
        var p = shooter(h, new ItemStack(Registry.GRAPPLE_GUN.get())); p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.runAfterDelay(10, () -> p.getInventory().selected = 1);
        h.runAfterDelay(14, () -> {
            h.getLevel().removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); var l = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at(5, 3, 2))).inflate(2.5));
            is(l.size() == 1 && l.get(0).getItem().is(Registry.GRAPPLE_ROPE.get()), "the rope lies by the wall: " + l); h.succeed();
        });
    }
    @InGame(ticks = 80, batch = "grapple3")
    public static void theVoidstoneGunPullsItems(GameTestHelper h) {
        var p = shooter(h, new ItemStack(Registry.VOID_GRAPPLE_GUN.get())); BlockPos b = h.absolutePos(at(5, 3, 2));
        var e = new ItemEntity(h.getLevel(), b.getX() + .5, p.getEyeY() - .15, b.getZ() + .5, new ItemStack(Items.DIAMOND)); e.setNoGravity(true); e.setDeltaMovement(Vec3.ZERO); e.setPickUpDelay(200); h.getLevel().addFreshEntity(e);
        double was = e.distanceTo(p); p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.runAfterDelay(50, () -> { double now = e.distanceTo(p); h.getLevel().removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); is(now < was - 2, "the diamond came closer: " + was + " to " + now); h.succeed(); });
    }
    @InGame(ticks = 10)
    public static void theRopeSetsTheLimit(GameTestHelper h) {
        ItemStack gun = new ItemStack(Registry.GRAPPLE_GUN.get()), rope = new ItemStack(Registry.GRAPPLE_ROPE.get()), chain = new ItemStack(Registry.CHAIN_LINE.get());
        is(GrappleGunItem.reach(gun, rope) == 24, "24 to start"); gun.enchant(Registry.REACH.get(), 3); is(GrappleGunItem.reach(gun, rope) == 32 && GrappleGunItem.reach(gun, chain) == 48, "Reach III: 32 on a rope, 48 on a Chain Line"); h.succeed();
    }
}
