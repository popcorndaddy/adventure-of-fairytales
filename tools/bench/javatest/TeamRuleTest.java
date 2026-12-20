import com.aof.buddies.team.TeamRule;
import java.util.UUID;

/** The team rule from docs/superpowers/specs/2026-12-19-teams-design.md: FTB Teams decides when it's installed,
 *  otherwise vanilla scoreboard teams, otherwise each player is a team of one. */
public class TeamRuleTest {
    static int pass, fail;
    static void check(String name, boolean got, boolean want) {
        if (got == want) pass++; else { fail++; System.out.println("FAIL " + name + ": got " + got + ", want " + want); }
    }
    public static void main(String[] a) {
        UUID me = UUID.randomUUID(), mate = UUID.randomUUID(), stranger = UUID.randomUUID();
        TeamRule.Lookup none = (x, y) -> null;
        TeamRule.Lookup ftbParty = (x, y) -> (x.equals(me) || x.equals(mate)) && (y.equals(me) || y.equals(mate));
        TeamRule.Lookup vanillaSame = (x, y) -> true;
        TeamRule.Lookup vanillaApart = (x, y) -> false;

        check("you are always on your own team", TeamRule.same(me, me, none, none), true);
        check("nobody else without any team mod", TeamRule.same(me, mate, none, none), false);
        check("FTB party mates are a team", TeamRule.same(me, mate, ftbParty, none), true);
        check("FTB outsider is not", TeamRule.same(me, stranger, ftbParty, none), false);
        check("FTB answer wins over vanilla", TeamRule.same(me, stranger, ftbParty, vanillaSame), false);
        check("vanilla team used without FTB", TeamRule.same(me, mate, none, vanillaSame), true);
        check("vanilla different teams", TeamRule.same(me, mate, none, vanillaApart), false);
        check("missing owner is nobody's team", TeamRule.same(null, mate, ftbParty, vanillaSame), false);
        check("missing player is nobody's team", TeamRule.same(me, null, ftbParty, vanillaSame), false);
        System.out.println("TeamRuleTest: " + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
