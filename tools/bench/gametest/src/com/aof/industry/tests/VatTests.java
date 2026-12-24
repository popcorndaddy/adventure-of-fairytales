package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.vat.MixingVatBlock;
import com.aof.industry.vat.MixingVatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** The Mixing Vat: mounts from its neighbours, brewing at a brewing stand's cost, dyeing in water, heat from below, no metal. */
public class VatTests {
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static void vat(GameTestHelper h) { if (!h.getBlockState(AT).is(Registry.MIXING_VAT.get())) h.setBlock(AT, Registry.MIXING_VAT.get()); }
    private static MixingVatBlockEntity be(GameTestHelper h) { return (MixingVatBlockEntity) h.getBlockEntity(AT); }
    /** Right-click the vat with this; returns the player, holding what's left. */
    private static Player use(GameTestHelper h, ItemStack s, boolean sneak) {
        vat(h);
        Player p = h.makeMockPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.setShiftKeyDown(sneak);
        BlockPos at = h.absolutePos(AT);
        h.getLevel().getBlockState(at).use(h.getLevel(), p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        return p;
    }
    private static Player use(GameTestHelper h, ItemStack s) { return use(h, s, false); }
    private static int held(Player p, Item i) { int n = 0; for (ItemStack s : p.getInventory().items) if (s.is(i)) n += s.getCount(); return n; }

    @InGame(ticks = 10, batch = "vat")
    public static void itPicksItsMountFromItsNeighbours(GameTestHelper h) {
        vat(h);
        is(h.getBlockState(AT).getValue(MixingVatBlock.MOUNT) == MixingVatBlock.Mount.STAND, "on the floor it stands");
        h.setBlock(AT.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        is(h.getBlockState(AT).getValue(MixingVatBlock.MOUNT) == MixingVatBlock.Mount.CAMPFIRE_LIT, "on a lit campfire it sits on the logs");
        h.setBlock(AT.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        is(h.getBlockState(AT).getValue(MixingVatBlock.MOUNT) == MixingVatBlock.Mount.CAMPFIRE, "an unlit campfire shows unlit");
        h.setBlock(AT.below(), Blocks.AIR); h.setBlock(AT.above(), Blocks.CHAIN);
        is(h.getBlockState(AT).getValue(MixingVatBlock.MOUNT) == MixingVatBlock.Mount.HANG, "with a chain above it hangs");
        h.succeed();
    }

    @InGame(ticks = 10, batch = "vat2")
    public static void heatComesFromBelow(GameTestHelper h) {
        vat(h);
        is(!be(h).heated(), "no heat on the floor");
        h.setBlock(AT.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        is(!be(h).heated(), "an unlit campfire gives no heat");
        h.setBlock(AT.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        is(be(h).heated(), "a lit campfire heats it");
        h.setBlock(AT.below(), Blocks.MAGMA_BLOCK);
        is(be(h).heated(), "magma heats it");
        h.succeed();
    }

    @InGame(ticks = 460, batch = "vat3")
    public static void itBrewsLikeABrewingStand(GameTestHelper h) {
        use(h, new ItemStack(Items.WATER_BUCKET));
        is(be(h).fluid().getAmount() == 1000, "a bucket of water goes in");
        use(h, new ItemStack(Items.NETHER_WART)); use(h, new ItemStack(Items.BLAZE_POWDER));
        h.runAfterDelay(420, () -> {
            for (int i = 0; i < 3; i++) {
                ItemStack got = use(h, new ItemStack(Items.GLASS_BOTTLE)).getMainHandItem();
                is(got.is(Items.POTION) && PotionUtils.getPotion(got) == Potions.AWKWARD, "bottle " + (i + 1) + ": a bucket of water and one nether wart brew awkward potions");
            }
            is(be(h).fill() == 0, "a bucket makes three bottles, no more");
            h.succeed();
        });
    }

    /** Owner, 24 Dec: throw in everything a potion needs at once and it works out the order (wart before the carrot). */
    @InGame(ticks = 900, batch = "vat3b")
    public static void itWorksOutTheOrder(GameTestHelper h) {
        use(h, new ItemStack(Items.WATER_BUCKET));
        use(h, new ItemStack(Items.GOLDEN_CARROT)); use(h, new ItemStack(Items.BLAZE_POWDER)); use(h, new ItemStack(Items.NETHER_WART));
        h.runAfterDelay(860, () -> {
            ItemStack got = use(h, new ItemStack(Items.GLASS_BOTTLE)).getMainHandItem();
            is(got.is(Items.POTION) && PotionUtils.getPotion(got) == Potions.NIGHT_VISION, "night vision, not mundane: " + PotionUtils.getPotion(got));
            h.succeed();
        });
    }

    @InGame(ticks = 460, batch = "vat4")
    public static void moreBottlesNeedMoreIngredients(GameTestHelper h) {
        for (int i = 0; i < 3; i++) use(h, new ItemStack(Items.WATER_BUCKET));      // nine bottles: three brews
        use(h, new ItemStack(Items.NETHER_WART, 2)); use(h, new ItemStack(Items.BLAZE_POWDER));
        h.runAfterDelay(440, () -> {
            is(be(h).brew().isEmpty(), "two nether wart can't brew nine bottles: nothing happens");
            h.succeed();
        });
    }

    @InGame(ticks = 120, batch = "vat5")
    public static void itDyesInWaterWithoutUsingIt(GameTestHelper h) {
        use(h, new ItemStack(Items.WATER_BUCKET));
        use(h, new ItemStack(Items.WHITE_WOOL, 4)); use(h, new ItemStack(Items.PINK_DYE, 4));
        h.runAfterDelay(100, () -> {
            Player p = use(h, ItemStack.EMPTY);
            is(held(p, Items.PINK_WOOL) == 4, "four dye and four wool make four pink wool: " + held(p, Items.PINK_WOOL));
            is(be(h).fluid().getAmount() == 1000, "the water stays");
            h.succeed();
        });
    }

    @InGame(ticks = 260, batch = "vat6")
    public static void itNeverMakesMetal(GameTestHelper h) {
        Item zinc = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "zinc_ingot"));
        h.setBlock(AT.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
        use(h, new ItemStack(Items.COPPER_INGOT)); if (zinc != null) use(h, new ItemStack(zinc));
        h.runAfterDelay(240, () -> {
            Player p = use(h, ItemStack.EMPTY);
            Item brass = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "brass_ingot"));
            is(brass == null || held(p, brass) == 0, "Create's brass is alloying: the vat leaves it to Create");
            h.succeed();
        });
    }

    @InGame(ticks = 10, batch = "vat7")
    public static void sneakingTakesBackTheLastThing(GameTestHelper h) {
        use(h, new ItemStack(Items.SUGAR, 3)); use(h, new ItemStack(Items.COCOA_BEANS, 2));
        Player p = use(h, ItemStack.EMPTY, true);
        is(held(p, Items.COCOA_BEANS) == 2 && held(p, Items.SUGAR) == 0, "the cocoa came back, the sugar stayed");
        h.succeed();
    }
}
