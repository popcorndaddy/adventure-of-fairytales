import com.aof.mysticalbees.species.jobs.CropJobs;

/** The crop bees' jobs (rework batch 1, owner 27 Dec): the pure rules, no Minecraft. */
public class CropJobsTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] a) {
        check("19 crop bees have a job", CropJobs.JOB.size() == 19);
        check("a crop bee type maps to its job", "cow".equals(CropJobs.jobOf("mysticalbees:cow"))
                && "nether_quartz".equals(CropJobs.jobOf("mysticalbees:nether_quartz")));
        check("other bees have none", CropJobs.jobOf("mysticalbees:steeleaf") == null && CropJobs.jobOf("productivebees:iron") == null
                && CropJobs.jobOf(null) == null && CropJobs.jobOf("mysticalbees:honeybloom") == null);
        check("a baby grows an extra pass, never past adult", CropJobs.babyAge(-24000) == -24000 + CropJobs.PASS && CropJobs.babyAge(-50) == 0
                && CropJobs.babyAge(0) == 0);
        check("an adult's breeding wait drops an extra pass, never below 0", CropJobs.breedingWait(6000) == 6000 - CropJobs.PASS
                && CropJobs.breedingWait(40) == 0 && CropJobs.breedingWait(0) == 0 && CropJobs.breedingWait(-10) == -10);
        check("a chicken's egg comes a pass sooner, never below 1", CropJobs.eggTime(6000) == 6000 - CropJobs.PASS && CropJobs.eggTime(30) == 1);
        check("a composter gains a level up to 7 only, never from empty", CropJobs.compostNext(3) == 4 && CropJobs.compostNext(6) == 7
                && CropJobs.compostNext(7) == 7 && CropJobs.compostNext(8) == 8 && CropJobs.compostNext(0) == 0);
        check("a vanilla hive fills to 5 at most", CropJobs.honeyNext(2) == 3 && CropJobs.honeyNext(5) == 5);
        check("a hook waits one tick less a tick, never below 1", CropJobs.luredTime(40) == 39 && CropJobs.luredTime(1) == 1 && CropJobs.luredTime(0) == 0);
        check("a web goes when its mob dies or after 5 seconds", CropJobs.webGoes(0, 10, false) && CropJobs.webGoes(0, CropJobs.WEB_TICKS, true)
                && !CropJobs.webGoes(0, CropJobs.WEB_TICKS - 1, true));
        check("chances stay modest", CropJobs.EXTRA_DROP <= 0.5 && CropJobs.SHEEP_REGROW <= 0.1 && CropJobs.SQUID_TREASURE <= 0.2
                && CropJobs.COMPOST <= 0.1 && CropJobs.HONEY <= 0.05);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
