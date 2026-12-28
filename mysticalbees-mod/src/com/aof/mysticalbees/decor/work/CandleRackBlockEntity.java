package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** The four hooks of a Candle Rack and what hangs on each. */
public class CandleRackBlockEntity extends SyncedBlockEntity {
    public static final int HOOKS = 4, DIPS = 2, SET_TICKS = 600;
    /** Stages: 0 empty, 1 a bare wick, 2 dipped once, 3 dipped twice and setting, 4 a finished candle. */
    public static final int EMPTY = 0, WICK = 1, ONCE = 2, SETTING = 3, DONE = 4;
    /** Wax kinds: plain beeswax (vanilla candles, dyeable), Glow Wax and Soul Wax. */
    public static final int BEESWAX = 0, GLOW = 1, SOUL = 2;
    public static final TagKey<Item> WAX = ItemTags.create(new ResourceLocation("forge", "wax"));
    public final int[] stage = new int[HOOKS], colour = new int[HOOKS], kind = new int[HOOKS];
    public final long[] setAt = new long[HOOKS], touched = new long[HOOKS];
    /** Client only: each candle's swing. */
    public final Motion.Pendulum[] swing = new Motion.Pendulum[HOOKS];
    /** Client only: the last change each candle was seen to swing for. */
    public final long[] seen = {-1, -1, -1, -1};

    public CandleRackBlockEntity(BlockPos pos, BlockState s) {
        super(Work.RACK_BE.get(), pos, s);
        for (int i = 0; i < HOOKS; i++) { colour[i] = -1; touched[i] = -100; swing[i] = new Motion.Pendulum(0.045f, 0.035f); }
    }

    static int waxKind(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        if (id != null && id.getNamespace().equals("mysticalbees")) {
            if (id.getPath().equals("glow_wax")) return GLOW;
            if (id.getPath().equals("soul_wax")) return SOUL;
        }
        return s.is(Items.HONEYCOMB) || s.is(WAX) ? BEESWAX : -1;
    }

    boolean use(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = level == null || level.isClientSide;
        if (held.is(Items.STRING)) {
            for (int i = 0; i < HOOKS; i++) if (stage[i] == EMPTY) {
                if (client) return true;
                stage[i] = WICK; colour[i] = -1; touch(i);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, worldPosition, SoundEvents.TRIPWIRE_ATTACH, SoundSource.BLOCKS, 0.5f, 1.4f);
                changed();
                return true;
            }
            return false;
        }
        int k = waxKind(held);
        if (k >= 0) {
            boolean any = false;
            for (int i = 0; i < HOOKS; i++) any |= stage[i] == WICK || stage[i] == ONCE;
            if (!any) return false;
            if (client) return true;
            for (int i = 0; i < HOOKS; i++) {
                if (stage[i] != WICK && stage[i] != ONCE) continue;
                kind[i] = k;
                if (k != BEESWAX) colour[i] = -1;
                stage[i]++;
                if (stage[i] == SETTING) setAt[i] = now();
                touch(i);
            }
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, worldPosition, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 0.8f, 0.9f);
            changed();
            return true;
        }
        if (held.getItem() instanceof DyeItem dye) {
            boolean any = false;
            for (int i = 0; i < HOOKS; i++) any |= (stage[i] == ONCE || stage[i] == SETTING) && kind[i] == BEESWAX && colour[i] != dye.getDyeColor().getId();
            if (!any) return false;
            if (client) return true;
            for (int i = 0; i < HOOKS; i++) if ((stage[i] == ONCE || stage[i] == SETTING) && kind[i] == BEESWAX) { colour[i] = dye.getDyeColor().getId(); touch(i); }
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, worldPosition, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1f, 1f);
            changed();
            return true;
        }
        if (!held.isEmpty()) return false;
        boolean took = false;
        for (int i = 0; i < HOOKS; i++) if (stage[i] == DONE) {
            if (client) return true;
            give(player, candle(i)); clear(i); took = true;
        }
        if (!took) for (int i = HOOKS - 1; i >= 0; i--) if (stage[i] == WICK) {   // nothing finished: take back the last bare wick
            if (client) return true;
            give(player, new ItemStack(Items.STRING)); clear(i); took = true; break;
        }
        if (took) { level.playSound(null, worldPosition, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1f, 1f); changed(); }
        return took;
    }

    ItemStack candle(int i) {
        if (kind[i] == GLOW || kind[i] == SOUL) {
            Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("mysticalbees", kind[i] == GLOW ? "glow_wax_candle" : "soul_wax_candle"));
            if (it != null && it != Items.AIR) return new ItemStack(it);
        }
        if (colour[i] < 0) return new ItemStack(Items.CANDLE);
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", DyeColor.byId(colour[i]).getName() + "_candle"));
        return new ItemStack(it == null ? Items.CANDLE : it);
    }

    void give(Player p, ItemStack s) { if (!p.getInventory().add(s)) p.drop(s, false); }
    void clear(int i) { stage[i] = EMPTY; colour[i] = -1; kind[i] = BEESWAX; touch(i); }
    void touch(int i) { touched[i] = now(); }

    void dropAll() {
        if (level == null) return;
        for (int i = 0; i < HOOKS; i++) {
            ItemStack s = stage[i] == DONE ? candle(i) : stage[i] != EMPTY ? new ItemStack(Items.STRING) : ItemStack.EMPTY;
            if (!s.isEmpty()) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, s);
        }
    }

    void serverTick(ServerLevel level) {
        boolean done = false;
        for (int i = 0; i < HOOKS; i++) {
            if (stage[i] != SETTING) continue;
            long t = level.getGameTime() - setAt[i];
            if (t >= SET_TICKS) { stage[i] = DONE; done = true; }
            else if (t % 30 == 0) {   // still soft: a bead of wax drips into the tray
                var d = getBlockState().getValue(CandleRackBlock.FACING);
                double off = (i - 1.5) * 3 / 16.0;
                level.sendParticles(ParticleTypes.FALLING_HONEY, worldPosition.getX() + 0.5 + d.getClockWise().getStepX() * off,
                        worldPosition.getY() + 0.35, worldPosition.getZ() + 0.5 + d.getClockWise().getStepZ() * off, 1, 0, 0, 0, 0);
            }
        }
        if (done) { level.playSound(null, worldPosition, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 0.4f, 1.6f); changed(); }
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        int[] a = t.getIntArray("Stage"), c = t.getIntArray("Colour"), k = t.getIntArray("Kind");
        long[] s = t.getLongArray("SetAt"), h = t.getLongArray("Touched");
        for (int i = 0; i < HOOKS; i++) {
            stage[i] = i < a.length ? a[i] : 0; colour[i] = i < c.length ? c[i] : -1; kind[i] = i < k.length ? k[i] : 0;
            setAt[i] = i < s.length ? s[i] : 0; touched[i] = i < h.length ? h[i] : -100;
        }
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putIntArray("Stage", stage); t.putIntArray("Colour", colour); t.putIntArray("Kind", kind);
        t.putLongArray("SetAt", setAt); t.putLongArray("Touched", touched);
    }
}
