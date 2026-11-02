package io.github.dirtyredz.evileyeclient.screens.settings.layout;
public final class NumericValueMath {
    private NumericValueMath() {}
    public static double fraction(double value, double min, double max) {
        return max == min ? 0 : Math.clamp((value - min) / (max - min), 0, 1);
    }
    public static double value(double fraction, double min, double max, boolean integral) {
        double value = fraction <= 0 ? min : fraction >= 1 ? max : min + fraction * (max - min);
        return integral ? Math.rint(value) : value;
    }
}

