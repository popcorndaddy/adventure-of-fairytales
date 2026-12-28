package com.aof.mysticalbees.shrine;

import com.aof.mysticalbees.species.MysticalBee;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The shrine's heart: the caged bee and its Nursery Wax, whether the shrine is built, and the ritual under way. The
 * server runs the ritual (checks, sounds, the change at the peak); every client draws it from the start time it is sent
 * (ShrineRenderers, ShrineFx), so all players see it in step.
 */
public class ShrineCoreBlockEntity extends BlockEntity {
    ItemStack cage = ItemStack.EMPTY;
    int wax;
    /** The caged bee's kind, for drawing it in the jar ("" with none). */
    String beeType = "";
    /** The ritual under way ("" at rest) and when it began. */
    String ritual = "";
    long started = -1;
    /** Every block of the shrine is in place (the circle glows; the outline hides). */
    boolean formed;
    private boolean boosted;

    public ShrineCoreBlockEntity(BlockPos p, BlockState s) { super(Shrine.CORE_BE.get(), p, s); }

    public ItemStack cage() { return cage; }
    public String beeType() { return beeType; }
    public String ritual() { return ritual; }
    public long started() { return started; }
    public boolean formed() { return formed; }

    // ---------------------------------------------------------------- the shrine's blocks
    public static Block blockFor(ShrineRules.Part part) {
        return switch (part) {
            case FLAGSTONE -> Shrine.FLAGSTONE.get();
            case PILLAR -> Shrine.PILLAR.get();
            case BOWL -> Shrine.BOWL.get();
            case CRYSTAL -> Shrine.CRYSTAL.get();
            case SET_BLOCK -> null;   // any of the set's blocks, checked when a ritual starts
        };
    }

    /** The first part that is missing, or null when the shrine is built (the set blocks aside). */
    public static ShrineRules.Placed missing(Level level, BlockPos core) {
        for (ShrineRules.Placed p : ShrineRules.layout()) {
            Block want = blockFor(p.part());
            if (want == null) continue;
            BlockState s = level.getBlockState(core.offset(p.x(), p.y(), p.z()));
            if (!s.is(want)) return p;
            if (want == Shrine.PILLAR.get() && s.getValue(TallShrineBlock.HALF) != DoubleBlockHalf.LOWER) return p;
        }
        return null;
    }

    private List<BlockPos> at(ShrineRules.Part part) {
        List<BlockPos> out = new ArrayList<>();
        for (ShrineRules.Placed p : ShrineRules.layout()) if (p.part() == part) out.add(worldPosition.offset(p.x(), p.y(), p.z()));
        return out;
    }

    // ---------------------------------------------------------------- using it
    InteractionResult use(Player p) {
        ItemStack held = p.getMainHandItem();
        if (!ritual.isEmpty()) { say(p, "busy"); return InteractionResult.CONSUME; }
        if (held.getItem() instanceof BeeCage && BeeCage.isFilled(held)) {
            if (!cage.isEmpty()) { say(p, "has_bee"); return InteractionResult.CONSUME; }
            var bee = BeeCage.getEntityFromStack(held, level, false);
            String id = bee == null ? "" : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(bee.getType()));
            if (ShrineRules.forBase(id) == null) { say(p, "wrong_bee"); return InteractionResult.CONSUME; }
            cage = held.copyWithCount(1);
            held.shrink(1);
            beeType = id;
            sound(SoundEvents.BEEHIVE_ENTER, 1.0f, 1.0f);
            changed();
            return InteractionResult.SUCCESS;
        }
        if (held.is(com.aof.mysticalbees.MysticalBees.NURSERY_WAX.get())) {
            if (wax >= ShrineRules.WAX) { say(p, "wax_full"); return InteractionResult.CONSUME; }
            wax++;
            held.shrink(1);
            sound(SoundEvents.HONEYCOMB_WAX_ON, 1.0f, 1.0f);
            changed();
            return InteractionResult.SUCCESS;
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (p.isShiftKeyDown()) {
            if (!cage.isEmpty() && !p.getInventory().add(cage)) p.drop(cage, false);
            if (wax > 0) { ItemStack w = new ItemStack(com.aof.mysticalbees.MysticalBees.NURSERY_WAX.get(), wax); if (!p.getInventory().add(w)) p.drop(w, false); }
            cage = ItemStack.EMPTY; wax = 0; beeType = "";
            changed();
            return InteractionResult.SUCCESS;
        }
        start(p);
        return InteractionResult.SUCCESS;
    }

    /** Checks everything in the order a player sets it up, says the first thing missing, or starts the ritual. */
    private void start(Player p) {
        ShrineRules.Ritual r = ShrineRules.forBase(beeType);
        if (cage.isEmpty() || r == null) { say(p, "no_bee"); return; }
        if (wax < ShrineRules.WAX) { say(p, "no_wax"); return; }
        if (missing(level, worldPosition) != null) { say(p, "not_built"); return; }
        var setTag = Shrine.blockTag(r.blockTag());
        for (BlockPos b : at(ShrineRules.Part.SET_BLOCK))
            if (!level.getBlockState(b).is(setTag)) { p.displayClientMessage(Component.translatable("message.mysticalbees.shrine.set_block",
                    Component.translatable("ritual.mysticalbees." + r.key())), true); return; }
        List<ShrineRules.Ingredient> gone = ShrineRules.missing(bowlContents(r));
        if (!gone.isEmpty()) {
            p.displayClientMessage(Component.translatable("message.mysticalbees.shrine.bowls",
                    Component.translatable("message.mysticalbees.shrine.need." + (ShrineRules.isDragon(r) && gone.get(0) == ShrineRules.Ingredient.ESSENCE
                            ? "blood" : gone.get(0).name().toLowerCase(java.util.Locale.ROOT)),
                            Component.translatable("ritual.mysticalbees." + r.key()))), true);
            return;
        }
        ritual = r.key();
        started = level.getGameTime();
        boosted = ShrineRules.boosted(r.key(), conditions());
        for (BlockPos c : at(ShrineRules.Part.CRYSTAL)) {
            level.setBlock(c, Shrine.CRYSTAL.get().defaultBlockState().setValue(ShrineCrystalBlock.GLOW, ShrineCrystalBlock.Glow.of(r.key())), 3);
            if (level.getBlockEntity(c) instanceof ShrineCrystalBlockEntity ce) ce.begin(started);
        }
        for (BlockPos b : at(ShrineRules.Part.BOWL)) if (level.getBlockEntity(b) instanceof HoneyBowlBlockEntity be) be.begin(started);
        sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7f, 1.0f);
        changed();
    }

    private ShrineRules.Ingredient classify(ItemStack s, ShrineRules.Ritual r) {
        if (s.isEmpty()) return ShrineRules.Ingredient.OTHER;
        String id = String.valueOf(ForgeRegistries.ITEMS.getKey(s.getItem()));
        if (id.equals(r.essence())) return ShrineRules.Ingredient.ESSENCE;
        if (id.equals(ShrineRules.TERTIUM_ID)) return ShrineRules.Ingredient.TERTIUM;
        if (s.is(Shrine.itemTag(r.runeTag()))) return ShrineRules.Ingredient.RUNE;
        if (s.is(Shrine.itemTag(ShrineRules.JELLY_TAG))) return ShrineRules.Ingredient.JELLY;
        return ShrineRules.Ingredient.OTHER;
    }

    private List<Map.Entry<ShrineRules.Ingredient, Integer>> bowlContents(ShrineRules.Ritual r) {
        List<Map.Entry<ShrineRules.Ingredient, Integer>> out = new ArrayList<>();
        for (BlockPos b : at(ShrineRules.Part.BOWL))
            if (level.getBlockEntity(b) instanceof HoneyBowlBlockEntity be) out.add(Map.entry(classify(be.stack(), r), be.stack().getCount()));
        return out;
    }

    /** What the look-alike boosts look at (ShrineRules.boosted). */
    private ShrineRules.Conditions conditions() {
        boolean rod = false, soul = false;
        for (BlockPos q : BlockPos.betweenClosed(worldPosition.offset(-2, -1, -2), worldPosition.offset(2, 2, 2))) {
            BlockState s = level.getBlockState(q);
            rod |= s.is(Blocks.LIGHTNING_ROD);
            soul |= s.is(Blocks.SOUL_CAMPFIRE) || s.is(Blocks.SOUL_LANTERN) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH) || s.is(Blocks.SOUL_FIRE);
        }
        return new ShrineRules.Conditions(level.isThundering(), rod, level.dimension() == Level.NETHER,
                java.time.LocalDate.now().getMonth() == java.time.Month.DECEMBER, com.aof.mysticalbees.compat.Seasons.spring(level),
                level.isNight(), soul);
    }

    // ---------------------------------------------------------------- the ritual
    public static void tick(Level level, BlockPos pos, BlockState state, ShrineCoreBlockEntity be) {
        if (level.isClientSide) {
            com.aof.mysticalbees.client.ShrineFx.tick(be);
            return;
        }
        if (be.ritual.isEmpty()) {
            if (level.getGameTime() % 20 == Math.floorMod(pos.asLong(), 20)) {
                boolean now = missing(level, pos) == null;
                if (now != be.formed) { be.formed = now; be.changed(); }
            }
            return;
        }
        long t = level.getGameTime() - be.started;
        ShrineRules.Ritual r = ShrineRules.byKey(be.ritual);
        if (r == null || missing(level, pos) != null || t < 0) { be.end(); return; }
        be.beats(r, (int) t);
        if (t == ShrineRules.CHANGE_AT) {
            if (!ShrineRules.missing(be.bowlContents(r)).isEmpty() || !be.change(r)) { be.end(); return; }
        }
        if (t >= ShrineRules.LENGTH) be.end();
    }

    /** The sounds at each ritual's beats, in step with its set piece (ShrineScenes; the drawing is the clients'). */
    private void beats(ShrineRules.Ritual r, int t) {
        int peak = ShrineRules.CHANGE_AT;
        switch (r.key()) {
            case "thunder" -> {
                if (t == 10 || t == 50 || t == 80) sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6f, 0.35f);   // the storm gathering, far off
                if (t == 32) sound(SoundEvents.WEATHER_RAIN_ABOVE, 0.9f, 0.7f);
                for (int s : new int[]{100, 106, 112, 118}) if (t == s) sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 0.8f);
                if (t == peak - 1 && level instanceof ServerLevel sl) {   // a harmless bolt (no fire, no damage) onto the jar
                    var bolt = EntityType.LIGHTNING_BOLT.create(sl);
                    if (bolt != null) { bolt.moveTo(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5); bolt.setVisualOnly(true); sl.addFreshEntity(bolt); }
                }
            }
            case "ember" -> {
                if (t == 18) sound(SoundEvents.LAVA_AMBIENT, 0.8f, 1.0f);                                    // the floor cracking
                for (int i = 0; i < 4; i++) if (t == 52 + i * 6) sound(SoundEvents.BASALT_BREAK, 0.7f, 1.0f);  // the columns bursting up
                if (t == 34) sound(SoundEvents.FIRECHARGE_USE, 0.7f, 0.8f);
                if (t == 62) sound(SoundEvents.BLAZE_BURN, 0.6f, 1.0f);                                      // the fire tornado
                if (t == peak) { sound(SoundEvents.GENERIC_EXPLODE, 0.8f, 0.9f); sound(SoundEvents.BLAZE_SHOOT, 0.7f, 1.0f); }
            }
            case "frost" -> {
                if (t == 8 || t == 40) sound(SoundEvents.POWDER_SNOW_STEP, 0.9f, 0.8f);
                for (int i = 0; i < 8; i += 2) if (t == 50 + i * 3) sound(SoundEvents.GLASS_PLACE, 0.7f, 0.9f);   // the spikes
                if (t == 70) sound(SoundEvents.ELYTRA_FLYING, 0.5f, 0.6f);                                   // the blizzard's wind
                if (t == peak) { sound(SoundEvents.GLASS_BREAK, 0.8f, 1.2f); sound(SoundEvents.POWDER_SNOW_BREAK, 1.0f, 1.0f); }
            }
            case "grove" -> {
                if (t == 6 || t == 22 || t == 40 || t == 80) sound(SoundEvents.WARDEN_DIG, 0.9f, 0.4f);          // the earthquake's rumble
                for (int i = 0; i < 4; i++) if (t == 52 + i * 6) sound(SoundEvents.STONE_BREAK, 0.6f, 0.9f);   // the rock pillars
                if (t == 20) sound(SoundEvents.MOSS_PLACE, 0.8f, 1.0f);
                if (t == 76) sound(SoundEvents.ROOTED_DIRT_BREAK, 0.7f, 1.0f);                               // the roots reaching out
                if (t == peak) { sound(SoundEvents.WARDEN_DIG, 0.7f, 1.0f); sound(SoundEvents.ROOTED_DIRT_BREAK, 0.6f, 1.0f); }
            }
            case "wraith" -> {
                if (t == 8 || t == 30 || t == 52 || t == 80) sound(SoundEvents.SOUL_ESCAPE, 0.6f, 1.0f);        // whispers
                if (t == 18) sound(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), 0.5f, 1.0f);
                if (t == 66) sound(SoundEvents.CHAIN_PLACE, 0.6f, 1.0f);                                     // the chains
                if (t == peak) sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.0f, 1.0f);
            }
            default -> { if (ShrineRules.isDragon(r)) dragonBeats(r.key().substring(0, r.key().length() - 7), t); }
        }
        if (t == ShrineRules.LENGTH - 2) sound(SoundEvents.AMETHYST_CLUSTER_PLACE, 1.0f, 1.0f);
    }

    /** The Dragon ritual's sounds: its wing beats (far off over the pass, close as it hovers), its growls, its breath. */
    private void dragonBeats(String kind, int t) {
        if (ShrineDragon.downstroke(t)) sound(SoundEvents.ENDER_DRAGON_FLAP, 0.9f, t < 64 ? 0.35f : 0.8f);
        if (t == 8) sound(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD.value(), 0.7f, 0.6f);   // the sky darkening
        if (t == 54) sound(SoundEvents.ENDER_DRAGON_GROWL, 1.1f, 0.4f);                   // a growl overhead as it passes
        if (t == 104) sound(SoundEvents.ENDER_DRAGON_GROWL, 0.8f, 0.9f);                  // the rear
        if (t == 118) {
            switch (kind) {
                case "fire" -> { sound(SoundEvents.BLAZE_SHOOT, 0.6f, 1.0f); sound(SoundEvents.FIRECHARGE_USE, 0.7f, 0.9f); }
                case "ice" -> { sound(SoundEvents.POWDER_SNOW_BREAK, 0.7f, 1.0f); sound(SoundEvents.GLASS_BREAK, 0.6f, 0.7f); }
                case "lightning" -> sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.0f);
                case "dune" -> { sound(SoundEvents.SAND_BREAK, 0.6f, 1.0f); sound(SoundEvents.ELYTRA_FLYING, 0.8f, 0.5f); }
                case "astral" -> { sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, 1.0f); sound(SoundEvents.FIRECHARGE_USE, 1.2f, 0.7f); }
                case "thorn" -> { sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 0.7f, 1.0f); sound(SoundEvents.ROOTED_DIRT_BREAK, 0.6f, 0.9f); }
                default -> { sound(SoundEvents.SCULK_CLICKING, 0.6f, 1.0f); sound(SoundEvents.SOUL_ESCAPE, 0.6f, 1.0f); }
            }
        }
        if (t == ShrineRules.CHANGE_AT) sound(SoundEvents.GENERIC_EXPLODE, 0.9f, 0.6f);
    }

    /** Uses up the ingredients and wax and puts the new bee in the cage. */
    private boolean change(ShrineRules.Ritual r) {
        if (!(level instanceof ServerLevel sl)) return false;
        var old = BeeCage.getEntityFromStack(cage, sl, true);
        @SuppressWarnings("unchecked")
        var type = (EntityType<MysticalBee>) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(r.result()));
        if (!(old instanceof MysticalBee bee) || type == null) return false;
        MysticalBee made = bee.changedInto(sl, type, boosted);
        if (made == null) return false;
        ItemStack out = new ItemStack(cage.getItem());
        BeeCage.captureEntity(made, out);
        for (BlockPos b : at(ShrineRules.Part.BOWL))
            if (level.getBlockEntity(b) instanceof HoneyBowlBlockEntity be) {
                ShrineRules.Ingredient i = classify(be.stack(), r);
                if (i != ShrineRules.Ingredient.OTHER) be.use(ShrineRules.needed(i));
            }
        wax -= ShrineRules.WAX;
        cage = out;
        beeType = r.result();
        changed();
        return true;
    }

    /** Back to rest (the ritual ended, or was broken off before the change and used nothing). */
    private void end() {
        for (BlockPos c : at(ShrineRules.Part.CRYSTAL))
            if (level.getBlockState(c).is(Shrine.CRYSTAL.get())) {
                level.setBlock(c, Shrine.CRYSTAL.get().defaultBlockState(), 3);
                if (level.getBlockEntity(c) instanceof ShrineCrystalBlockEntity ce) ce.begin(-1);
            }
        for (BlockPos b : at(ShrineRules.Part.BOWL)) if (level.getBlockEntity(b) instanceof HoneyBowlBlockEntity be) be.begin(-1);
        ritual = "";
        started = -1;
        changed();
    }

    // ---------------------------------------------------------------- helpers
    private void say(Player p, String what) { p.displayClientMessage(Component.translatable("message.mysticalbees.shrine." + what), true); }

    private void sound(SoundEvent s, float pitch, float volume) {
        level.playSound(null, worldPosition, s, SoundSource.BLOCKS, volume, pitch);
    }

    void dropContents() {
        if (level == null) return;
        Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, cage);
        if (wax > 0) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5,
                new ItemStack(com.aof.mysticalbees.MysticalBees.NURSERY_WAX.get(), wax));
        cage = ItemStack.EMPTY; wax = 0;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        cage = ItemStack.of(t.getCompound("Cage"));
        wax = t.getInt("Wax");
        beeType = t.getString("BeeType");
        ritual = t.getString("Ritual");
        started = t.contains("Started") ? t.getLong("Started") : -1;
        formed = t.getBoolean("Formed");
        boosted = t.getBoolean("Boosted");
    }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Cage", cage.save(new CompoundTag()));
        t.putInt("Wax", wax);
        t.putString("BeeType", beeType);
        t.putString("Ritual", ritual);
        t.putLong("Started", started);
        t.putBoolean("Formed", formed);
        t.putBoolean("Boosted", boosted);
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(ShrineDragon.is(ritual) ? 30 : 6, ShrineDragon.is(ritual) ? 24 : 9, ShrineDragon.is(ritual) ? 30 : 6); }   // the set pieces: the storm cloud at 7 blocks up, the shards and rings across the floor
}
