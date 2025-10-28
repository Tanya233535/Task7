package com.example.calculators.dao;

public class VoltageDividerSolution {
    private final double vOut;
    private final double error;
    private final double[] resistors;
    private final String schemeType; // новый параметр

    public VoltageDividerSolution(double vOut, double error, double[] resistors, String schemeType) {
        this.vOut = vOut;
        this.error = error;
        this.resistors = resistors;
        this.schemeType = schemeType;
    }

    public double getVOut() { return vOut; }
    public double getError() { return error; }
    public double[] getResistors() { return resistors; }
    public String getSchemeType() { return schemeType; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < resistors.length; i++) {
            sb.append("R").append(i + 1).append("=").append(resistors[i]).append(" Ом ");
        }
        sb.append(String.format("(%s, Vout=%.3f В, ошибка=%.2f%%)", schemeType, vOut, error * 100));
        return sb.toString();
    }
}