package com.aof.industry.assembler;

import com.aof.industry.Net;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Keeps each player's game told what JEI's "Save recipe to Assembler" button needs (owner, 21 Dec): which recipe types the
 * Assembler can make (crafting, plus every type in the machine files), the player's saved recipes, and whether they have an
 * Assembler. Also handles the button's click.
 */
public final class AssemblerSync {
    private AssemblerSync() {}

    public static List<ResourceLocation> types() {
        Set<ResourceLocation> out = new LinkedHashSet<>();
        out.add(BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.CRAFTING));
        for (MachineKinds.Kind k : MachineKinds.all()) out.addAll(k.types());
        return new ArrayList<>(out);
    }

    public static void send(ServerPlayer p) {
        if (p instanceof net.minecraftforge.common.util.FakePlayer) return;
        AssemblerRecords r = AssemblerRecords.of(p.server);
        Net.to(p, new Net.AssemblerState(types(), r.saved(p.getUUID()), r.where(p.getUUID()) != null, com.aof.industry.ServerConfig.ASSEMBLER_SAVED.get()));
    }

    /** Whether the Assembler can plan this recipe at all (it may still need the right machine touching it). */
    public static boolean usable(Recipe<?> r) {
        if (r instanceof CraftingRecipe c) return !c.isSpecial();
        return types().contains(BuiltInRegistries.RECIPE_TYPE.getKey(r.getType()));
    }

    public enum Result { SAVED, REMOVED, FULL, NO_ASSEMBLER, NOT_USABLE }
    /** Saves the recipe to the player's Assembler, or takes it off if it's already saved. */
    public static Result toggle(net.minecraft.server.MinecraftServer server, java.util.UUID player, ResourceLocation id) {
        var r = server.getRecipeManager().byKey(id).orElse(null);
        if (r == null || !usable(r)) return Result.NOT_USABLE;
        AssemblerRecords rec = AssemblerRecords.of(server);
        if (rec.where(player) == null) return Result.NO_ASSEMBLER;
        boolean had = rec.saved(player).contains(id);
        if (!rec.toggle(player, id, com.aof.industry.ServerConfig.ASSEMBLER_SAVED.get())) return Result.FULL;
        return had ? Result.REMOVED : Result.SAVED;
    }
    /** JEI's button, from a player's game: does it and tells them. */
    public static void toggle(ServerPlayer p, ResourceLocation id) {
        Result res = toggle(p.server, p.getUUID(), id);
        if (res == Result.NOT_USABLE) return;
        var name = p.server.getRecipeManager().byKey(id).map(r -> r.getResultItem(p.server.registryAccess()).getHoverName()).orElse(Component.empty());
        p.displayClientMessage(switch (res) {
            case SAVED -> Component.translatable("message.aof_industry.assembler.saved", name);
            case REMOVED -> Component.translatable("message.aof_industry.assembler.unsaved", name);
            case FULL -> Component.translatable("message.aof_industry.assembler.full");
            default -> Component.translatable("message.aof_industry.assembler.none");
        }, true);
        send(p);
    }
}
