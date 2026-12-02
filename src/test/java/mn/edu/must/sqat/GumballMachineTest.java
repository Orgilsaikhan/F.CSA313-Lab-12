package mn.edu.must.sqat;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: тухайн төлөвт хүргэх богино бэлтгэл + event + assert.
 * Oracle = диаграмын шошго: очих төлөв, буцаах утга, үлдэгдэл, dispensed;
 * activity-д hasCoin нэрлэгдсэн бол (T1, T6) hasCoin.
 */
class GumballMachineTest {

    // ---- Бэлтгэл (төлөвт хүргэх хамгийн богино зам) ----

    private static GumballMachine idle(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertEquals(IDLE, m.getState());
        return m;
    }

    private static GumballMachine ready(int gumballs) {
        GumballMachine m = idle(gumballs);
        m.insertCoin();
        assertEquals(READY, m.getState());
        return m;
    }

    private static GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        return m;
    }

    private static void assertMachine(GumballMachine m, GumballMachine.State state,
                                      int gumballs, int dispensed) {
        assertEquals(state, m.getState(), "state");
        assertEquals(gumballs, m.getGumballs(), "gumballs");
        assertEquals(dispensed, m.getDispensed(), "dispensed");
    }

    // ---- Эхлэлийн 2 шилжилт ----

    @Test
    void s1_init_positive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, IDLE, 3, 0);
    }

    @Test
    void s2_init_zero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, SOLD_OUT, 0, 0);
    }

    // ---- IDLE (4) ----

    @Test
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertMachine(m, READY, 3, 0);
        assertTrue(m.hasCoin(), "activity: hasCoin=true");
    }

    @Test
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertMachine(m, IDLE, 3, 0);
    }

    @Test
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertMachine(m, IDLE, 3, 0);
    }

    @Test
    void t04_idle_refill_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertMachine(m, IDLE, 5, 0);
    }

    // ---- READY (5) ----

    @Test
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertMachine(m, READY, 3, 0);
    }

    @Test
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin(), "activity: hasCoin=false");
    }

    @Test
    void t07_ready_turnCrank_moreThanOne_toIdle() {
        GumballMachine m = ready(3);           // guard: gumballs > 1
        assertTrue(m.turnCrank());
        assertMachine(m, IDLE, 2, 1);
    }

    @Test
    void t08_ready_turnCrank_lastGumball_toSoldOut() {
        GumballMachine m = ready(1);           // guard: gumballs == 1
        assertTrue(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 1);
    }

    @Test
    void t09_ready_refill_staysReady() {
        GumballMachine m = ready(1);
        assertTrue(m.refill(2));
        assertMachine(m, READY, 3, 0);
    }

    // ---- SOLD_OUT (4) ----

    @Test
    void t10_soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertMachine(m, SOLD_OUT, 0, 0);
    }

    @Test
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertMachine(m, SOLD_OUT, 0, 0);
    }

    @Test
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 0);
    }

    @Test
    void t13_soldOut_refill_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertMachine(m, IDLE, 2, 0);
    }

    // ---- refill(n <= 0): аль ч төлөвт өөрчлөлтгүй, false (хүснэгтийн нэг мөр) ----

    @Test
    void r_refill_nonPositive_noChange_inEveryState() {
        for (int n : new int[] {0, -1}) {
            GumballMachine i = idle(3);
            assertFalse(i.refill(n));
            assertMachine(i, IDLE, 3, 0);

            GumballMachine r = ready(3);
            assertFalse(r.refill(n));
            assertMachine(r, READY, 3, 0);

            GumballMachine s = soldOut();
            assertFalse(s.refill(n));
            assertMachine(s, SOLD_OUT, 0, 0);
        }
    }

    // Байгуулагчийн урьдчилсан нөхцөл (FSM-ийн шилжилт биш)
    @Test
    void ctor_negative_throws() {
        assertThrows(IllegalArgumentException.class, () -> new GumballMachine(-1));
    }

    // ---- Хэсэг D1: регресс тест — checker-ийн ХАМГИЙН БОГИНО сөрөг жишээ ----
    // results/checker-bug.txt: эхний бохь=1, [insertCoin, turnCrank] -> SOLD_OUT, hasCoin=true (I3 зөрчигдсөн)
    @Test
    void regression_oneGumball_insertCoin_turnCrank_soldOutWithoutCoin() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin(), "I3: hasCoin <=> state == READY — SOLD_OUT-д зоос үлдэх ёсгүй");
    }
}
