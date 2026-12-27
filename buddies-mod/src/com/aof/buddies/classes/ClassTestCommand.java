package com.aof.buddies.classes;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.UUID;

/** TEMPORARY, for testing abilities on the bench server without a client. Remove before release (with /aof_dragontest). */
public final class ClassTestCommand {
    private ClassTestCommand() {}
    public static void init() { MinecraftForge.EVENT_BUS.addListener(ClassTestCommand::register); }
    static ServerPlayer fake;

    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("aof_classtest").requires(s -> s.hasPermission(2))
                .then(Commands.argument("class", StringArgumentType.word())
                .then(Commands.argument("rank", IntegerArgumentType.integer(1, 5))
                .then(Commands.argument("which", StringArgumentType.word()).executes(ctx -> {
                    var src = ctx.getSource();
                    PlayerClass c = PlayerClass.byId(StringArgumentType.getString(ctx, "class"));
                    int r = IntegerArgumentType.getInteger(ctx, "rank");
                    boolean second = StringArgumentType.getString(ctx, "which").equals("second");
                    ServerPlayer p = FakePlayerFactory.get(src.getLevel(), new GameProfile(UUID.nameUUIDFromBytes("aoftest".getBytes()), "AofTester"));
                    p.moveTo(src.getPosition().x, src.getPosition().y, src.getPosition().z, src.getRotation().y, src.getRotation().x);
                    ClassData.set(p, c);
                    PathRanks.tag(p).putInt(c.id, PathRanks.AT[r - 1]);
                    p.getPersistentData().remove(ClassAbilities.READY); p.getPersistentData().remove(ClassAbilities.READY2);
                    fake = p;
                    ClassAbilities.use(p, second);
                    var near = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, p.getBoundingBox().inflate(60), x -> x != p);
                    long marked = near.stream().filter(x -> x.getPersistentData().contains(ClassAbilities.MARK)).count();
                    String dbg = near.stream().filter(x -> x instanceof net.minecraft.world.entity.monster.Enemy).map(x -> String.format("%.0f,%.0f los=%s dot=%.2f",
                            x.getX(), x.getZ(), p.hasLineOfSight(x), x.getEyePosition().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()))).toList().toString();
                    long ready = p.getPersistentData().getLong(second ? ClassAbilities.READY2 : ClassAbilities.READY);
                    src.sendSuccess(() -> Component.literal("TEST " + c.id + " r" + r + " " + (second ? c.ability2 : c.ability) + " used=" + (ready > 0)
                            + " cd=" + (ready > 0 ? (ready - p.level().getGameTime()) / 20 : 0) + " hp=" + p.getHealth() + " marked=" + marked + " near=" + dbg
                            + " effects=" + p.getActiveEffects().stream().map(x -> x.getDescriptionId().replace("effect.minecraft.", "") + x.getAmplifier() + "/" + x.getDuration()).toList()), false);
                    return 1;
                })))));
    }
}
