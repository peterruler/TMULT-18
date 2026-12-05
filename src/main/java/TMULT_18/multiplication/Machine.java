package TMULT_18.multiplication;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The 3-tape Turing machine M_mult. Holds tapes, state and step counter and
 * executes one transition at a time, so UI and tests share one implementation.
 */
public class Machine {

    public static final String START_STATE = "q0";
    public static final String FINAL_STATE = "q4";

    private final Tape[] tapes = {new Tape(), new Tape(), new Tape()};
    private final Rules rules = new Rules();
    private String state = START_STATE;
    private int steps;
    private boolean stuck;

    /** @throws IllegalArgumentException if the input does not fit on the tape */
    public Machine(int first, int second) {
        if (!tapes[0].init(first, second)) {
            throw new IllegalArgumentException("Band zu klein fuer diese Eingabe.");
        }
    }

    public boolean isHalted() {
        return stuck || FINAL_STATE.equals(state);
    }

    /** Executes one transition. @return false if the machine halted (no rule or final state) */
    public boolean step() {
        if (isHalted()) return false;
        JsonNode rule = rules.getRule(state, currentSymbols());
        if (rule == null || !rule.isObject()) {
            stuck = true;
            return false;
        }
        for (int i = 0; i < tapes.length; i++) {
            String name = "tape" + (i + 1);
            tapes[i].writeChar(Rules.getWrite(rule, name));
            tapes[i].moveHead(Rules.getDirection(rule, name));
        }
        state = Rules.getNextState(rule);
        steps++;
        return true;
    }

    /** Runs until the machine halts. */
    public void run() {
        while (step()) { /* keep stepping */ }
    }

    /** Result = number of '0' symbols on tape 3. */
    public long getResult() {
        return tapes[2].countZeros();
    }

    public String currentSymbols() {
        return tapes[0].getChar() + tapes[1].getChar() + tapes[2].getChar();
    }

    public Tape getTape(int index) { return tapes[index]; }
    public String getState() { return state; }
    public int getSteps() { return steps; }
    public boolean isStuck() { return stuck; }

    /** Convenience: full multiplication on the machine. */
    public static long multiply(int first, int second) {
        Machine m = new Machine(first, second);
        m.run();
        return m.getResult();
    }
}
