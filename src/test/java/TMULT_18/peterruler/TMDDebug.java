package TMULT_18.peterruler;

import TMULT_18.multiplication.Tape;
import TMULT_18.multiplication.Rules;
import com.fasterxml.jackson.databind.JsonNode;

/** Debug helper to trace TM execution */
public class TMDDebug {
    public static void main(String[] args) {
        debugRun(2, 3);
        System.out.println("\n---\n");
        debugRun(0, 0);
    }

    private static void debugRun(int first, int second) {
        Tape tape1 = new Tape();
        Tape tape2 = new Tape();
        Tape tape3 = new Tape();
        String[] stateArr = {"q0"};

        System.out.println("=== init(" + first + ", " + second + ") ===");
        boolean ok = tape1.init(first, second);
        System.out.println("init returned: " + ok);
        System.out.println("tape1 head: " + tape1.getHeadPosition());
        System.out.println("tape2 head: " + tape2.getHeadPosition());
        System.out.println("tape3 head: " + tape3.getHeadPosition());

        // Show content at current positions
        String[] t1Content = tape1.getContentArray();
        String[] t2Content = tape2.getContentArray();
        String[] t3Content = tape3.getContentArray();

        System.out.println("tape1[h]='" + tape1.getChar() + "'");
        System.out.println("tape2[h]='" + tape2.getChar() + "'");
        System.out.println("tape3[h]='" + tape3.getChar() + "'");

        String combined = tape1.getChar() + tape2.getChar() + tape3.getChar();
        System.out.println("combined: " + combined);

        Rules rules = new Rules();
        int step = 0;
        while (!stateArr[0].equals("q4") && step < 20) {
            String symbols = tape1.getChar() + tape2.getChar() + tape3.getChar();
            System.out.println("step=" + step + " state=" + stateArr[0] + " sym='" + symbols + "'");

            JsonNode rule = rules.getRule(stateArr[0], symbols);

            if (rule == null || !rule.isObject()) {
                System.out.println("  NO RULE! halting at " + stateArr[0]);
                break;
            }

            tape1.writeChar(Rules.getWrite(rule, "tape1"));
            tape1.moveHead(Rules.getDirection(rule, "tape1"));

            tape2.writeChar(Rules.getWrite(rule, "tape2"));
            tape2.moveHead(Rules.getDirection(rule, "tape2"));

            tape3.writeChar(Rules.getWrite(rule, "tape3"));
            tape3.moveHead(Rules.getDirection(rule, "tape3"));

            stateArr[0] = Rules.getNextState(rule);
            step++;
        }
        System.out.println("Final state: " + stateArr[0]);

        long count = 0;
        for (String c : tape3.getContentArray()) {
            if ("0".equals(c)) count++;
        }
        System.out.println("Result (zeros on tape3): " + count);
    }
}
