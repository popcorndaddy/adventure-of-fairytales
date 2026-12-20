import com.aof.industry.wrench.*;

/** The Artificer's Wrench: each face's mode, how it cycles, what it lets through, and how six faces are saved. */
public class WrenchTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] a) {
        ok("a new face is Both", new Faces().get(0) == FaceMode.BOTH && new Faces().get(5) == FaceMode.BOTH, new Faces().get(0));
        ok("cycle order: Both -> In -> Out -> Closed -> Both", FaceMode.BOTH.next() == FaceMode.IN && FaceMode.IN.next() == FaceMode.OUT
                && FaceMode.OUT.next() == FaceMode.CLOSED && FaceMode.CLOSED.next() == FaceMode.BOTH, "");
        ok("Both lets items in and out", FaceMode.BOTH.in() && FaceMode.BOTH.out(), "");
        ok("In only lets items in", FaceMode.IN.in() && !FaceMode.IN.out(), "");
        ok("Out only lets items out", !FaceMode.OUT.in() && FaceMode.OUT.out(), "");
        ok("Closed lets nothing through", !FaceMode.CLOSED.in() && !FaceMode.CLOSED.out(), "");
        ok("frame colours: green, blue, orange, grey", FaceMode.BOTH.rgb == 0x5FD068 && FaceMode.IN.rgb == 0x4C9BE8
                && FaceMode.OUT.rgb == 0xF0922E && FaceMode.CLOSED.rgb == 0x8C8C8C, "");

        Faces f = new Faces();
        FaceMode m = f.cycle(2);
        ok("cycling one face changes only that face", m == FaceMode.IN && f.get(2) == FaceMode.IN && f.get(1) == FaceMode.BOTH && f.get(3) == FaceMode.BOTH, f.get(2));
        f.cycle(5); f.cycle(5); f.cycle(5);
        ok("three cycles close a face", f.get(5) == FaceMode.CLOSED, f.get(5));
        Faces g = Faces.unpack(f.pack());
        boolean same = true; for (int i = 0; i < 6; i++) same &= g.get(i) == f.get(i);
        ok("saving and loading keeps all six faces", same, f.pack());
        ok("an all-Both block saves as 0 (old worlds load as Both)", new Faces().pack() == 0 && Faces.unpack(0).get(4) == FaceMode.BOTH, "");
        ok("all faces Both reads as plain", new Faces().plain() && !f.plain(), "");

        // a crate feeding a touching machine: items leave the crate's face and enter the machine's face
        ok("feeding needs the crate face to let out and the machine face to let in",
                FaceMode.flows(FaceMode.BOTH, FaceMode.IN) && FaceMode.flows(FaceMode.OUT, FaceMode.BOTH)
                && !FaceMode.flows(FaceMode.IN, FaceMode.BOTH) && !FaceMode.flows(FaceMode.BOTH, FaceMode.OUT)
                && !FaceMode.flows(FaceMode.CLOSED, FaceMode.BOTH), "");
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
