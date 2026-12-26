import com.aof.mysticalbees.frost.ChakramMotion;
import com.aof.mysticalbees.frost.FrostRules;

/** Prints the Frost Chakram's flight tick by tick, as ThrownChakram flies it, for a throw straight ahead from a player who
 *  stands still: tick, mode, distance from the hand, speed (blocks a tick), spin (degrees, summed as the client sums it). */
public class ChakramSample {
    public static void main(String[] a) {
        double R = FrostRules.THROW_RANGE, pos = 0, spin = 0, last = 0;
        int t = 0;
        String mode = "out";
        for (int k = 1; k <= ChakramMotion.OUT_TICKS; k++) {
            pos = ChakramMotion.outDistance(k, R);
            double v = pos - last; last = pos; spin += ChakramMotion.spinRate(v); t++;
            System.out.printf("%d out %.3f %.3f %.1f%n", t, pos, v, spin);
        }
        for (int k = 1; k <= ChakramMotion.HANG_TICKS; k++) { spin += ChakramMotion.spinRate(0); t++; System.out.printf("%d hang %.3f 0 %.1f%n", t, pos, spin); }
        // the hand is 0.6 blocks ahead of the chest-height catch point; back toward the chest at distance 0
        int k = 0;
        while (true) {
            k++;
            double v = ChakramMotion.returnSpeed(k);
            if (pos <= Math.max(ChakramMotion.CATCH, v)) { t++; System.out.printf("%d caught %.3f %.3f %.1f%n", t, 0.0, pos, spin); break; }
            pos -= v; spin += ChakramMotion.spinRate(v); t++;
            System.out.printf("%d back %.3f %.3f %.1f%n", t, pos, v, spin);
        }
    }
}
