package TMULT_18.peterruler;

import TMULT_18.multiplication.Machine;

/** Test helper that runs the shared {@link Machine} to completion. */
final class TMHelper {

    private TMHelper() {}

    /** Run the full TM multiplication and return the result (count of zeros on tape3) */
    static long runTMMultiplication(int first, int second) {
        return Machine.multiply(first, second);
    }

    /** Run the full TM multiplication and return the final state */
    static String runWithStates(int first, int second) {
        Machine m = new Machine(first, second);
        m.run();
        return m.getState();
    }
}
