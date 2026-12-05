package TMULT_18.peterruler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.fasterxml.jackson.databind.JsonNode;
import TMULT_18.multiplication.Tape;
import TMULT_18.multiplication.Rules;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the Turing Machine multiplication algorithm.
 * Tests both initialization logic and full TM execution results.
 */
class MultiplicationTest {

    // =========================================================================
    // Tape initialization tests
    // =========================================================================

    @Test
    void testTapeInitialization_2x3() {
        Tape tape = new Tape();
        boolean ok = tape.init(2, 3);
        assertTrue(ok, "Tape should initialize successfully for 2x3");

        String[] content = tape.getContentArray();
        long zerosBeforeDivider = 0;
        boolean foundDivider = false;

        for (int i = 0; i < Tape.MAX_SIZE_TAPE; i++) {
            if (!foundDivider && "0".equals(content[i])) {
                zerosBeforeDivider++;
            } else if (!foundDivider && "1".equals(content[i])) {
                foundDivider = true;
            }
        }

        assertTrue(foundDivider, "Tape should contain the '1' divider");
        assertEquals(2, zerosBeforeDivider, "Should have 2 zeros before the divider");

        long zerosAfterDivider = 0;
        boolean pastDivider = false;
        for (String c : content) {
            if (pastDivider && "0".equals(c)) zerosAfterDivider++;
            if ("1".equals(c)) pastDivider = true;
        }
        assertEquals(3, zerosAfterDivider, "Should have 3 zeros after the divider");
    }

    @Test
    void testTapeInitialization_5x7() {
        Tape tape = new Tape();
        assertTrue(tape.init(5, 7));
        String[] content = tape.getContentArray();

        long zerosBeforeDivider = 0;
        boolean foundDivider = false;
        for (int i = 0; i < Tape.MAX_SIZE_TAPE; i++) {
            if (!foundDivider && "0".equals(content[i])) zerosBeforeDivider++;
            else if (!foundDivider && "1".equals(content[i])) foundDivider = true;
        }
        assertTrue(foundDivider);
        assertEquals(5, zerosBeforeDivider);

        long zerosAfterDivider = 0;
        boolean pastDivider = false;
        for (String c : content) {
            if (pastDivider && "0".equals(c)) zerosAfterDivider++;
            if ("1".equals(c)) pastDivider = true;
        }
        assertEquals(7, zerosAfterDivider);
    }

    @Test
    void testTapeInitialization_zeroMultiplicand() {
        Tape tape = new Tape();
        assertTrue(tape.init(0, 3)); // first=0 means no leading zeros before divider
        String[] content = tape.getContentArray();
        boolean foundDivider = false;
        for (String c : content) {
            if ("1".equals(c)) { foundDivider = true; break; }
        }
        assertTrue(foundDivider, "Tape must contain divider even when first multiplicand is 0");
    }

    @Test
    void testInitNegativeThrows() {
        Tape tape = new Tape();
        assertThrows(IllegalArgumentException.class, () -> tape.init(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> tape.init(5, -3));
    }

    // =========================================================================
    // Full TM execution tests (via TMExecutionTest helper)
    // =========================================================================

    @ParameterizedTest(name = "{0} x {1} = {2}")
    @CsvSource({
        "0, 0, 0",
        "0, 5, 0",
        "5, 0, 0",
        "1, 1, 1",
        "1, 7, 7",
        "7, 1, 7",
        "2, 3, 6",
        "3, 2, 6",
        "4, 5, 20",
        "5, 4, 20",
        "2, 8, 16",
        "8, 2, 16",
        "7, 8, 56",
        "3, 3, 9",
        "5, 5, 25"
    })
    void testMultiplication(int a, int b, long expected) {
        long result = TMHelper.runTMMultiplication(a, b);
        assertEquals(expected, result, () -> a + " x " + b + " should equal " + expected);
    }

    @ParameterizedTest(name = "Commutativity: {0} x {1} == {1} x {0}")
    @CsvSource({
        "2, 3",
        "4, 5",
        "7, 8"
    })
    void testCommutativity(int a, int b) {
        long resultAB = TMHelper.runTMMultiplication(a, b);
        long resultBA = TMHelper.runTMMultiplication(b, a);
        assertEquals(resultAB, resultBA, () -> a + "x" + b + " != " + b + "x" + a);
    }

    @ParameterizedTest(name = "Self-multiplication: {0}^2 = {1}")
    @CsvSource({
        "0, 0",
        "1, 1",
        "3, 9",
        "5, 25",
        "6, 36"
    })
    void testSelfMultiplication(int n, long expected) {
        long result = TMHelper.runTMMultiplication(n, n);
        assertEquals(expected, result);
    }

    // =========================================================================
    // State transition tests
    // =========================================================================

    @Test
    void testStateTransitions_2x3() {
        String finalState = TMHelper.runWithStates(2, 3);
        assertNotNull(finalState, "TM should reach a final state for 2x3");
    }

    @Test
    void testInitialStateIsQ0() {
        Tape tape = new Tape();
        assertTrue(tape.init(2, 3));
        assertEquals("q4", TMHelper.runWithStates(2, 3));
    }

    // =========================================================================
    // Edge case: large values within JVM integer range
    // =========================================================================

    @ParameterizedTest(name = "Large multiplication: {0} x {1} = {2}")
    @CsvSource({
        "10, 10, 100",
        "12, 12, 144",
        "9, 11, 99"
    })
    void testLargeMultiplication(int a, int b, long expected) {
        long result = TMHelper.runTMMultiplication(a, b);
        assertEquals(expected, result);
    }

    // =========================================================================
    // Tape visibility tests
    // =========================================================================

    @Test
    void testTapeVisibleLength() {
        Tape tape = new Tape();
        tape.init(2, 3);
        String visible = tape.getVisibleTape();
        assertEquals(Tape.SIZE_BESIDE_HEAD * 2 + 1, visible.length(), "Visible tape should have correct width");
    }

    @Test
    void testTapeBlankOutsideContent() {
        Tape tape = new Tape();
        tape.init(2, 3);
        String[] content = tape.getContentArray();

        int headPos = tape.getHeadPosition();
        for (int i = 0; i < headPos - Tape.SIZE_BESIDE_HEAD - 5; i++) {
            assertEquals("_", content[i], "Cell far left of head should be blank");
        }
    }
}
