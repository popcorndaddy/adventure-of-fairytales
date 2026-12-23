package com.aof.industry.client;

import com.aof.industry.runecore.CoreRules;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Client side of the Rune Core: whether you're close enough for it to turn to you (counted in ticks, for CoreRules.attention). */
public final class CoreClient {
    private CoreClient() {}
    public static void tick(RuneCoreBlockEntity e) {
        MultiblockGhost.seen(e);
        var me = Minecraft.getInstance().player;
        boolean near = e.state() == RuneCoreBlockEntity.State.AWAKE && me != null && me.distanceToSqr(Vec3.atCenterOf(e.getBlockPos())) < CoreRules.NOTICE * CoreRules.NOTICE;
        if (near) { if (e.noticeSince < 0) { e.noticeSince = 0; e.noticeGone = -1; } else e.noticeSince++; }
        else if (e.noticeSince >= 0) { e.noticeHeld = CoreRules.attention(e.noticeSince, -1, 0); e.noticeSince = -1; e.noticeGone = 0; }
        else if (e.noticeGone >= 0 && ++e.noticeGone > 40) e.noticeGone = -1;
    }
}
