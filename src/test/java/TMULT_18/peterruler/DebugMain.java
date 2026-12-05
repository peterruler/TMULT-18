package TMULT_18.peterruler;

import TMULT_18.multiplication.Tape;
import TMULT_18.multiplication.Rules;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.File;
import java.io.FileWriter;

/** Standalone debug */
public class DebugMain {
    public static void main(String[] args) throws Exception {
        File log = new File("/tmp/tm-debug.txt");
        FileWriter fw = new FileWriter(log);

        for (int first : new int[]{2, 3, 7, 0, 4, 10}) {
            for (int second : new int[]{3, 5, 8, 0, 5, 10}) {
                if (first > second) continue; // avoid duplicates
                debugRun(fw, first, second);
            }
        }

        fw.close();
        System.out.println("Log written to /tmp/tm-debug.txt");
    }

    private static void debugRun(FileWriter fw, int first, int second) throws Exception {
        fw.write("=== init(" + first + ", " + second + ") ===\n");

        Tape tape1 = new Tape();
        Tape tape2 = new Tape();
        Tape tape3 = new Tape();
        String[] stateArr = {"q0"};

        boolean ok = tape1.init(first, second);
        fw.write("init returned: " + ok + "\n");

        // Show content around initial head position
        fw.write("Head pos (t1/t2/t3): " + tape1.getHeadPosition() + "/" + tape2.getHeadPosition() + "/" + tape3.getHeadPosition() + "\n");
        fw.write("Under head: t1='" + tape1.getChar() + "' t2='" + tape2.getChar() + "' t3='" + tape3.getChar() + "'\n");

        String[] firstContent = new String[tape1.MAX_SIZE_TAPE];
        System.arraycopy(tape1.getContentArray(), 0, firstContent, 0, tape1.MAX_SIZE_TAPE);

        // Find content range on tape1
        int leftmost = -1, rightmost = -1;
        for (int i = 0; i < tape1.MAX_SIZE_TAPE; i++) {
            if (!"_".equals(firstContent[i])) {
                if (leftmost == -1) leftmost = i;
                rightmost = i;
            }
        }
        fw.write("Content range on t1: " + leftmost + "-" + rightmost + "\n");

        // What's at the head position after init?
        fw.write("At head position: content=" + (leftmost >= 0 && tape1.getHeadPosition() >= leftmost && tape1.getHeadPosition() <= rightmost ? "'"+tape1.getContentArray()[tape1.getHeadPosition()]+"'" : "outside") + "\n");

        Rules rules = new Rules();
        int step = 0;
        while (!stateArr[0].equals("q4") && step < 30) {
            String symbols = tape1.getChar() + tape2.getChar() + tape3.getChar();
            fw.write("step=" + step + " state='" + stateArr[0] + "' sym='" + symbols + "' t1h=" + tape1.getHeadPosition() + " t2h=" + tape2.getHeadPosition() + " t3h=" + tape3.getHeadPosition() + "\n");

            JsonNode rule = rules.getRule(stateArr[0], symbols);
            if (rule == null || !rule.isObject()) {
                fw.write("  >>> NO RULE! halting. Looking for " + stateArr[0] + "/" + symbols + "\n");

                // Show what keys are available for this state
                fw.write("  Looking for rule in '" + stateArr[0] + "' with key '" + symbols + "'\n");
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

        if (stateArr[0].equals("q4")) {
            long count = 0;
            for (String c : tape3.getContentArray()) {
                if ("0".equals(c)) count++;
            }
            fw.write("Result: " + count + " (expected: " + ((long)first * second) + ")\n");
        }
    }
}
