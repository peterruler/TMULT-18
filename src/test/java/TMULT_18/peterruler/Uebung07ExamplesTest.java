package TMULT_18.peterruler;

import TMULT_18.multiplication.Machine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/** The four example calculations from Uebungsblatt 7 (2*4, 13*17, 1*27, 23*0). */
class Uebung07ExamplesTest {

    @ParameterizedTest(name = "{0} x {1} = {2}")
    @CsvSource({"2, 4, 8", "13, 17, 221", "1, 27, 27", "23, 0, 0"})
    void pdfExamples(int a, int b, long expected) {
        Machine m = new Machine(a, b);
        m.run();
        assertEquals(Machine.FINAL_STATE, m.getState());
        assertFalse(m.isStuck());
        assertEquals(expected, m.getResult());
    }

    @Test
    void stepModeAndRunModeAgree() {
        Machine stepped = new Machine(2, 4);
        int n = 0;
        while (stepped.step()) n++;
        Machine ran = new Machine(2, 4);
        ran.run();
        assertEquals(n, ran.getSteps());
        assertEquals(ran.getResult(), stepped.getResult());
    }

    @Test
    void headStartsOnFirstInputCell() {
        assertEquals("0", new Machine(2, 4).getTape(0).getChar());
    }
}
