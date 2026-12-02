package com.example.psp;

import org.apache.commons.math3.distribution.TDistribution;

public class ProbeCalculator {
    public Analysis analyze(double[] x, double[] y, double estimate) {
        if (x == null || y == null) {
            throw new IllegalArgumentException("Los conjuntos x e y son obligatorios.");
        }
        if (x.length != y.length) {
            throw new IllegalArgumentException("x e y deben tener la misma cantidad de datos.");
        }
        if (x.length < 3) {
            throw new IllegalArgumentException("Se requieren al menos 3 pares de datos.");
        }
        if (!Double.isFinite(estimate)) {
            throw new IllegalArgumentException("La estimación debe ser un número finito.");
        }

        int n = x.length;
        double meanX = 0.0;
        double meanY = 0.0;
        for (int i = 0; i < n; i++) {
            if (!Double.isFinite(x[i]) || !Double.isFinite(y[i])) {
                throw new IllegalArgumentException("Todos los datos deben ser números finitos.");
            }
            meanX += x[i];
            meanY += y[i];
        }
        meanX /= n;
        meanY /= n;

        double sumSquaresX = 0.0;
        double sumSquaresY = 0.0;
        double sumProducts = 0.0;
        for (int i = 0; i < n; i++) {
            double deviationX = x[i] - meanX;
            double deviationY = y[i] - meanY;
            sumSquaresX += deviationX * deviationX;
            sumSquaresY += deviationY * deviationY;
            sumProducts += deviationX * deviationY;
        }
        if (sumSquaresX == 0.0 || sumSquaresY == 0.0) {
            throw new IllegalArgumentException("La correlación requiere variación en x e y.");
        }

        double correlation = sumProducts / Math.sqrt(sumSquaresX * sumSquaresY);
        correlation = Math.max(-1.0, Math.min(1.0, correlation));
        double coefficientOfDetermination = correlation * correlation;
        double slope = sumProducts / sumSquaresX;
        double intercept = meanY - slope * meanX;
        double prediction = intercept + slope * estimate;

        double tailArea;
        if (Math.abs(correlation) == 1.0) {
            tailArea = 0.0;
        } else {
            double tStatistic = Math.abs(correlation)
                    * Math.sqrt((n - 2.0) / (1.0 - coefficientOfDetermination));
            TDistribution distribution = new TDistribution(n - 2.0);
            tailArea = 2.0 * (1.0 - distribution.cumulativeProbability(tStatistic));
        }

        double residualSumSquares = 0.0;
        for (int i = 0; i < n; i++) {
            double residual = y[i] - (intercept + slope * x[i]);
            residualSumSquares += residual * residual;
        }
        double predictionStandardError = Math.sqrt(
                residualSumSquares / (n - 2.0)
                        * (1.0 + 1.0 / n + (estimate - meanX) * (estimate - meanX) / sumSquaresX));
        double intervalMultiplier = new TDistribution(n - 2.0).inverseCumulativeProbability(0.85);
        double predictionRange = intervalMultiplier * predictionStandardError;

        return new Analysis(
                correlation,
                coefficientOfDetermination,
                tailArea,
                intercept,
                slope,
                prediction,
                predictionRange,
                prediction + predictionRange,
                prediction - predictionRange);
    }

    public record Analysis(
            double correlation,
            double coefficientOfDetermination,
            double significanceTailArea,
            double intercept,
            double slope,
            double prediction,
            double predictionRange,
            double upperPredictionInterval,
            double lowerPredictionInterval) {
    }
}
