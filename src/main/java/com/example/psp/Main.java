package com.example.psp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Uso: Main <archivo.txt> (estimacion en la primera linea, luego x|y por linea)");
        }

        Path inputFile = Path.of(args[0]);
        List<String> dataLines = Files.readAllLines(inputFile, StandardCharsets.UTF_8).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        double estimate = Double.parseDouble(dataLines.get(0));
        List<Double> xValues = new ArrayList<>();
        List<Double> yValues = new ArrayList<>();
        for (String line : dataLines.subList(1, dataLines.size())) {
            String[] values = line.split("\\|");
            xValues.add(Double.parseDouble(values[0]));
            yValues.add(Double.parseDouble(values[1]));
        }

        double[] x = xValues.stream().mapToDouble(Double::doubleValue).toArray();
        double[] y = yValues.stream().mapToDouble(Double::doubleValue).toArray();
        ProbeCalculator.Analysis analysis = new ProbeCalculator().analyze(x, y, estimate);

        System.out.printf(Locale.ROOT, "Resultado PROBE: %s%n", inputFile.getFileName());
        printAnalysis(analysis);
    }

    private static void printAnalysis(ProbeCalculator.Analysis analysis) {
        System.out.printf(Locale.ROOT, "r = %.9f, r^2 = %.9f, significancia = %.9g%n",
                analysis.correlation(),
                analysis.coefficientOfDetermination(),
                analysis.significanceTailArea());
        System.out.printf(Locale.ROOT, "a = %.9f, b = %.9f, predicción = %.9f%n",
                analysis.intercept(),
                analysis.slope(),
                analysis.prediction());
        System.out.printf(Locale.ROOT, "Rango 70%% = %.9f, LPI = %.9f, UPI = %.9f%n",
                analysis.predictionRange(),
                analysis.lowerPredictionInterval(),
                analysis.upperPredictionInterval());
    }
}
