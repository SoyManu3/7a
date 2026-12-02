package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void executesTxtInputsIndependently() throws IOException {
        new Main();
        String sizeOutput = runWithInput("src/test/resources/com/example/psp/prueba-1-tamano.txt");
        String hoursOutput = runWithInput("src/test/resources/com/example/psp/prueba-2-horas.txt");

        assertTrue(sizeOutput.contains("644.429383764")
                && hoursOutput.contains("60.858005280"));
    }

    @Test
    void requiresAnInputFileArgument() {
        assertThrows(IllegalArgumentException.class, () -> Main.main(new String[0]));
    }

    private static String runWithInput(String fileName) throws IOException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            Main.main(new String[]{fileName});
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
