package com.aof.buddies.knights;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/** Errant knights' bounties: slay so many of something, or bring so much of something; any errant knight pays out. */
public class Bounties {
    static final String KEY = "aof_bounty";
    // kill: entity id, plural name, min, max
    private static final Object[][] HUNTS = {
            {"minecraft:zombie", "zombies", 6, 10}, {"minecraft:skeleton", "skeletons", 5, 8}, {"minecraft:spider", "spiders", 5, 8},
            {"minecraft:pillager", "pillagers", 3, 6}, {"minecraft:witch", "witches", 1, 3}, {"minecraft:husk", "husks", 5, 8},
            {"minecraft:stray", "strays", 4, 7}, {"minecraft:drowned", "drowned", 4, 7}, {"minecraft:vindicator", "vindicators", 2, 3},
            {"aof_buddies:deserter", "deserters", 2, 4}};
    // fetch: item id, name, min, max
    private static final Object[][] FETCH = {
            {"minecraft:iron_ingot", "iron ingots", 8, 16}, {"minecraft:wheat", "wheat", 16, 32}, {"minecraft:leather", "leather", 6, 12},
            {"minecraft:arrow", "arrows", 24, 48}, {"minecraft:cooked_beef", "cooked beef", 8, 16}, {"minecraft:coal", "coal", 16, 32},
            {"minecraft:oak_log", "oak logs", 24, 48}};
    private static final String[] INTRO = {"The roads aren't safe. ", "I've a task, if you've the stomach for it. ", "There's coin in it for you. ",
            "The camp needs help, and I can't leave my post. "};

    static CompoundTag newOffer(RandomSource r) {
        CompoundTag t = new CompoundTag();
        boolean hunt = r.nextFloat() < .65f;
        Object[] o = (hunt ? HUNTS : FETCH)[r.nextInt((hunt ? HUNTS : FETCH).length)];
        int need = (int) o[2] + r.nextInt((int) o[3] - (int) o[2] + 1);
        t.putString("Kind", hunt ? "hunt" : "fetch"); t.putString("Target", (String) o[0]); t.putString("Name", (String) o[1]);
        t.putInt("Need", need); t.putInt("Have", 0);
        t.putInt("Reward", hunt ? 3 + need : 2 + need / 3);
        return t;
    }
    static String describe(CompoundTag b) {
        return (b.getString("Kind").equals("hunt") ? "Slay " : "Bring me ") + b.getInt("Need") + " " + b.getString("Name") + ". " + b.getInt("Reward") + " emeralds when it's done.";
    }

    static void talk(KnightEntity k, ServerPlayer p) {
        CompoundTag b = p.getPersistentData().getCompound(KEY);
        if (!b.isEmpty()) { turnIn(k, p, b); return; }
        if (k.offer == null) k.offer = newOffer(k.getRandom());
        p.sendSystemMessage(k.say(INTRO[k.getRandom().nextInt(INTRO.length)] + describe(k.offer) + " ")
                .append(KnightEntity.button("Accept", "/aofknight accept " + k.getUUID(), "Take the bounty")));
    }

    static void turnIn(KnightEntity k, ServerPlayer p, CompoundTag b) {
        boolean hunt = b.getString("Kind").equals("hunt");
        int need = b.getInt("Need");
        if (hunt && b.getInt("Have") < need) {
            p.sendSystemMessage(k.say("Not done yet. " + b.getInt("Have") + " of " + need + " " + b.getString("Name") + "."));
            return;
        }
        if (!hunt) {
            Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(b.getString("Target")));
            int have = 0;
            for (ItemStack s : p.getInventory().items) if (s.is(it)) have += s.getCount();
            if (have < need) { p.sendSystemMessage(k.say("I asked for " + need + " " + b.getString("Name") + ". You've " + have + ".")); return; }
            int left = need;
            for (ItemStack s : p.getInventory().items) if (left > 0 && s.is(it)) { int n = Math.min(left, s.getCount()); s.shrink(n); left -= n; }
        }
        // paid
        p.getPersistentData().remove(KEY);
        k.offer = null;
        int pay = b.getInt("Reward");
        give(p, new ItemStack(Items.EMERALD, pay));
        RandomSource r = p.getRandom();
        if (r.nextFloat() < .25f) {
            String[] gear = {"iron_heatershield", "iron_kiteshield", "iron_bastardsword", "iron_heavymace", "kettlehat", "brigandine_chestplate"};
            Item g = ForgeRegistries.ITEMS.getValue(new ResourceLocation("magistuarmory", gear[r.nextInt(gear.length)]));
            if (g != null && g != Items.AIR) give(p, new ItemStack(g));
        }
        ((ServerLevel) p.level()).addFreshEntity(new ExperienceOrb(p.level(), p.getX(), p.getY(), p.getZ(), 10 + pay * 2));
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1, .8f);
        p.sendSystemMessage(k.say(new String[]{"Good work. The road's a little safer for it.", "Well done. Take this, you've earned it.",
                "I'll see your name gets mentioned at the fire tonight."}[r.nextInt(3)]));
    }

    private static void give(ServerPlayer p, ItemStack s) { if (!p.getInventory().add(s)) p.drop(s, false); }

    @SubscribeEvent
    public void onKill(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        CompoundTag b = p.getPersistentData().getCompound(KEY);
        if (b.isEmpty() || !b.getString("Kind").equals("hunt")) return;
        if (!String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType())).equals(b.getString("Target"))) return;
        int have = b.getInt("Have") + 1; b.putInt("Have", have);
        p.getPersistentData().put(KEY, b);
        int need = b.getInt("Need");
        if (have < need) p.displayClientMessage(Component.literal("Bounty: " + have + "/" + need + " " + b.getString("Name")).withStyle(ChatFormatting.GOLD), true);
        else if (have == need) p.sendSystemMessage(Component.literal("Bounty complete. Any errant knight will pay you.").withStyle(ChatFormatting.GOLD));
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("aofknight")
                .then(Commands.literal("accept").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    KnightEntity k = find(p, StringArgumentType.getString(c, "id"));
                    if (k == null || k.offer == null) return 0;
                    if (!p.getPersistentData().getCompound(KEY).isEmpty()) { p.sendSystemMessage(k.say("Finish the task you have first.")); return 0; }
                    p.getPersistentData().put(KEY, k.offer.copy());
                    p.sendSystemMessage(k.say("Good. Come back to any of us when it's done."));
                    return 1;
                })))
                .then(Commands.literal("hire").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    KnightEntity k = find(p, StringArgumentType.getString(c, "id"));
                    return k != null && k.hire(p) ? 1 : 0;
                })))
                .then(Commands.literal("dismiss").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    KnightEntity k = find(p, StringArgumentType.getString(c, "id"));
                    return k != null && k.dismiss(p) ? 1 : 0;
                })))
                .then(Commands.literal("bounty").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    CompoundTag b = p.getPersistentData().getCompound(KEY);
                    p.sendSystemMessage(Component.literal(b.isEmpty() ? "You have no bounty. Errant knights at camps hand them out."
                            : describe(b) + (b.getString("Kind").equals("hunt") ? " (" + b.getInt("Have") + "/" + b.getInt("Need") + ")" : "")).withStyle(ChatFormatting.GOLD));
                    return 1;
                })));
    }

    private static KnightEntity find(ServerPlayer p, String id) {
        try {
            Entity e = ((ServerLevel) p.level()).getEntity(UUID.fromString(id));
            return e instanceof KnightEntity k && k.distanceToSqr(p) < 100 ? k : null;
        } catch (IllegalArgumentException ex) { return null; }
    }

    public Bounties() {}
}
