package com.example.lab.core;

public final class SplitCalculator {
    private SplitCalculator() {
    }

    public static double perPerson(double bill, int people, double tipPercent) {
        double total = bill * (1 + tipPercent / 100.0);
        return total / people;
    }
}
