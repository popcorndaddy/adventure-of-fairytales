package com.aof.buddies.team;

import java.util.UUID;

/**
 * Who counts as "your team" (docs/superpowers/specs/2026-12-19-teams-design.md). No Minecraft classes here, so the
 * rule can be unit-tested on its own; {@link Teams} supplies the real lookups.
 * <ol>
 *   <li>FTB Teams, when installed: its party is the team.</li>
 *   <li>Otherwise Minecraft's own scoreboard teams ({@code /team}).</li>
 *   <li>Otherwise each player is a team of one.</li>
 * </ol>
 */
public final class TeamRule {
    private TeamRule() {}

    /** Answers whether two players share a team, or null when this source can't tell (not installed, offline). */
    public interface Lookup {
        Boolean same(UUID a, UUID b);
    }

    public static boolean same(UUID a, UUID b, Lookup ftb, Lookup vanilla) {
        if (a == null || b == null) return false;
        if (a.equals(b)) return true;
        Boolean answer = ftb == null ? null : ftb.same(a, b);
        if (answer != null) return answer;
        answer = vanilla == null ? null : vanilla.same(a, b);
        return answer != null && answer;
    }
}
