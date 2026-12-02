package com.example.psp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProbeCalculatorTest {
    private final ProbeCalculator calculator = new ProbeCalculator();

    @Test
    void pdfTest1CalculatesAddedModifiedSize() throws IOException {
        ProbeCalculator.Analysis result = analyzeInputFile("prueba-1-tamano.txt");

        assertTrue(matches(result, new double[]{
                0.954496574, 0.91106371, 1.77517e-5, -22.55253275,
                1.727932426, 644.4293838, 230.0017197, 874.4311035, 414.427664
        }));
    }

    @Test
    void pdfTest2CalculatesDevelopmentHours() throws IOException {
        ProbeCalculator.Analysis result = analyzeInputFile("prueba-2-horas.txt");

        assertTrue(matches(result, new double[]{
                0.933306898, 0.871061766, 7.98203e-5, -4.038881575,
                0.16812665, 60.85800528, 27.55764748, 88.41565276, 33.3003578
        }));
    }

    @Test
    void pdfTest3CalculatesAddedModifiedSizeFromProgramsThreeToSix() throws IOException {
        ProbeCalculator.Analysis result = analyzeInputFile("prueba-3-tamano.txt");

        assertTrue(matches(result, new double[]{
                0.995402446, 0.990826030, 0.00459755365, 42.5, 0.815,
                119.925, 22.611080379, 142.536080379, 97.313919621
        }));
    }

    @Test
    void pdfTest4CalculatesDevelopmentHoursFromProgramsThreeToSix() throws IOException {
        ProbeCalculator.Analysis result = analyzeInputFile("prueba-4-horas.txt");

        assertTrue(matches(result, new double[]{
                0.994915409, 0.989856670, 0.00508459136, 0.4, 0.0067,
                1.0365, 0.195552185, 1.232052185, 0.840947815
        }));
    }

    @Test
    void rejectsInvalidInputsAndConstantData() {
        assertTrue(allThrowIllegalArgument(
                () -> calculator.analyze(null, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, null, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2}, new double[]{1, 2}, 1),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{1, 2, 3}, Double.NaN),
                () -> calculator.analyze(
                        new double[]{1, Double.POSITIVE_INFINITY, 3}, new double[]{1, 2, 3}, 1),
                () -> calculator.analyze(
                        new double[]{1, 2, 3}, new double[]{1, Double.NEGATIVE_INFINITY, 3}, 1),
                () -> calculator.analyze(new double[]{2, 2, 2}, new double[]{1, 2, 3}, 4),
                () -> calculator.analyze(new double[]{1, 2, 3}, new double[]{2, 2, 2}, 4)));
    }

    @Test
    void handlesPerfectCorrelation() {
        ProbeCalculator.Analysis result = calculator.analyze(
                new double[]{1, 2, 3}, new double[]{3, 5, 7}, 4);

        assertTrue(matches(result, new double[]{1.0, 1.0, 0.0, 1.0, 2.0, 9.0, 0.0, 9.0, 9.0}));
    }

    private ProbeCalculator.Analysis analyzeInputFile(String fileName) throws IOException {
        InputStream resource = ProbeCalculatorTest.class.getResourceAsStream(fileName);
        if (resource == null) {
            throw new IllegalStateException("Missing test input file: " + fileName);
        }

        List<String> lines;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            lines = reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();
        }

        double estimate = Double.parseDouble(lines.get(0));
        List<Double> xValues = new ArrayList<>();
        List<Double> yValues = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] values = line.split("\\|");
            xValues.add(Double.parseDouble(values[0]));
            yValues.add(Double.parseDouble(values[1]));
        }
        double[] x = xValues.stream().mapToDouble(Double::doubleValue).toArray();
        double[] y = yValues.stream().mapToDouble(Double::doubleValue).toArray();
        return calculator.analyze(x, y, estimate);
    }

    private static boolean allThrowIllegalArgument(Runnable... actions) {
        boolean allThrown = true;
        for (Runnable action : actions) {
            boolean thrown = false;
            try {
                action.run();
            } catch (IllegalArgumentException expected) {
                thrown = true;
            }
            allThrown = allThrown && thrown;
        }
        return allThrown;
    }

    private static boolean matches(ProbeCalculator.Analysis actual, double[] expected) {
        double[] values = {
                actual.correlation(),
                actual.coefficientOfDetermination(),
                actual.significanceTailArea(),
                actual.intercept(),
                actual.slope(),
                actual.prediction(),
                actual.predictionRange(),
                actual.upperPredictionInterval(),
                actual.lowerPredictionInterval()
        };
        double[] tolerances = {1e-8, 1e-8, 2e-8, 1e-7, 1e-8, 1e-6, 1e-6, 1e-6, 1e-6};
        for (int i = 0; i < values.length; i++) {
            if (Math.abs(values[i] - expected[i]) > tolerances[i]) {
                return false;
            }
        }
        return true;
    }
}
