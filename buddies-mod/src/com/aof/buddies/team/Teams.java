package com.aof.buddies.team;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Team;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * The shared "same team?" question for everything Buddies does, on the server. FTB Teams is read through reflection
 * so Buddies still loads and works without it.
 */
public final class Teams {
    private Teams() {}

    public static boolean same(UUID a, UUID b) {
        return TeamRule.same(a, b, Teams::ftb, Teams::vanilla);
    }

    // ---- FTB Teams -------------------------------------------------------------------------------------------
    private static boolean ftbLooked;
    private static Method api, managerLoaded, manager, sameTeam;

    private static Boolean ftb(UUID a, UUID b) {
        try {
            if (!ftbLooked) {
                ftbLooked = true;
                Class<?> root = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI");
                Class<?> apiType = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI$API");
                Class<?> managerType = Class.forName("dev.ftb.mods.ftbteams.api.TeamManager");
                api = root.getMethod("api");
                managerLoaded = apiType.getMethod("isManagerLoaded");
                manager = apiType.getMethod("getManager");
                sameTeam = managerType.getMethod("arePlayersInSameTeam", UUID.class, UUID.class);
            }
            if (api == null) return null;
            Object instance = api.invoke(null);
            if (instance == null || !(Boolean) managerLoaded.invoke(instance)) return null;
            return (Boolean) sameTeam.invoke(manager.invoke(instance), a, b);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            api = null;                                   // FTB Teams isn't installed (or changed its API): skip it
            return null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    // ---- Minecraft's scoreboard teams --------------------------------------------------------------------------
    private static Boolean vanilla(UUID a, UUID b) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        ServerPlayer pa = server.getPlayerList().getPlayer(a), pb = server.getPlayerList().getPlayer(b);
        if (pa == null || pb == null) return null;
        Team ta = pa.getTeam(), tb = pb.getTeam();
        if (ta == null && tb == null) return null;
        return ta != null && ta.isAlliedTo(tb);
    }
}
