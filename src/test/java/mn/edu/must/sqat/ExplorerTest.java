package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 * Гүнийг 0, 1, ..., 5 гэж ӨСГӨЖ (iterative deepening) 3 эхлэл × 4 event-ийн
 * БҮХ дарааллыг бүрэн гүйцэтгэж, төгсгөлийн төлөв бүр дээр I1-I3-ыг шалгана.
 * Эхний олдсон зөрчил = хамгийн богино сөрөг жишээ. Зөрчил олдсон ч хайлт үргэлжилнэ.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] STARTS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static boolean apply(GumballMachine m, int e) {
        switch (e) {
            case 0:  return m.insertCoin();
            case 1:  return m.ejectCoin();
            case 2:  return m.turnCrank();
            default: return m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантуудын жагсаалт (хоосон = зөрчилгүй). */
    static List<String> violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (m.getGumballs() < 0) v.add("I1");
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2");
        if (m.hasCoin() != (m.getState() == READY)) v.add("I3");
        return v;
    }

    static String show(GumballMachine m) {
        return m.getState() + " gumballs=" + m.getGumballs() + " hasCoin=" + m.hasCoin()
                + " dispensed=" + m.getDispensed();
    }

    /** code-ийг 4-тын тооллын depth оронтой тоо гэж задлана → event-ийн дараалал. */
    static int[] sequence(int code, int depth) {
        int[] seq = new int[depth];
        for (int i = depth - 1; i >= 0; i--) { seq[i] = code % 4; code /= 4; }
        return seq;
    }

    static String names(int[] seq) {
        List<String> s = new ArrayList<>();
        for (int e : seq) s.add(EVENTS[e]);
        return s.toString();
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        int checked = 0, violating = 0, i1 = 0, i2 = 0, i3 = 0;
        int shortestStart = -1;
        int[] shortest = null;
        List<String> shortestViolated = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int depthChecked = 0, depthViolating = 0;
            for (int start : STARTS) {
                for (int code = 0; code < (int) Math.pow(4, depth); code++) {
                    int[] seq = sequence(code, depth);
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);
                    checked++;
                    depthChecked++;
                    List<String> v = violations(m);
                    if (v.isEmpty()) continue;
                    violating++;
                    depthViolating++;
                    if (v.contains("I1")) i1++;
                    if (v.contains("I2")) i2++;
                    if (v.contains("I3")) i3++;
                    if (shortest == null) { shortest = seq; shortestStart = start; shortestViolated = v; }
                }
            }
            System.out.printf("гүн %d: шалгасан %4d дараалал, зөрчилтэй %4d%n",
                    depth, depthChecked, depthViolating);
        }

        System.out.println("------------------------------------------------------------");
        System.out.printf("НИЙТ шалгасан дараалал: %d (хоосон дарааллыг хасвал %d)%n",
                checked, checked - STARTS.length);
        System.out.printf("Зөрчилтэй дараалал: %d  (I1: %d, I2: %d, I3: %d)%n", violating, i1, i2, i3);

        String counterexample = "гүн " + MAX_DEPTH + " хүртэл зөрчилгүй";
        if (shortest != null) {
            counterexample = "эхний бохь=" + shortestStart + ", дараалал=" + names(shortest)
                    + ", зөрчсөн инвариант=" + shortestViolated;
            System.out.println("ХАМГИЙН БОГИНО сөрөг жишээ (гүн " + shortest.length + "): " + counterexample);
            GumballMachine m = new GumballMachine(shortestStart);
            System.out.println("  new GumballMachine(" + shortestStart + ")  -> " + show(m));
            for (int e : shortest) {
                boolean r = apply(m, e);
                System.out.println("  " + EVENTS[e] + " = " + r + "  -> " + show(m)
                        + (violations(m).isEmpty() ? "" : "   <-- " + violations(m) + " ЗӨРЧИГДСӨН"));
            }
        } else {
            System.out.println("Сөрөг жишээ олдсонгүй: " + counterexample);
        }

        assertEquals(4095, checked, "гүн 0-5 × 3 эхлэлийн бүх дарааллыг шалгаагүй");
        assertEquals(0, violating, "Инвариант зөрчигдсөн. Хамгийн богино сөрөг жишээ: " + counterexample);
    }
}
