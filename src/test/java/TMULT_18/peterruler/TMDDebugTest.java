package TMULT_18.peterruler;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

class TMDDebugTest {
    @Test
    void debugTM() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);
        try {
            TMULT_18.peterruler.TMDDebug.main(new String[]{});
        } finally {
            System.setOut(old);
        }
        System.out.println("=== DEBUG OUTPUT ===");
        System.out.println(baos.toString());
        System.out.println("====================");
    }
}
