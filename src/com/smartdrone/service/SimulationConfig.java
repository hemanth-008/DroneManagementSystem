package com.smartdrone.service;

public class SimulationConfig {
    private final int tickMillis;
    private final int ticksPerKm;
    private final double chargePerTick;

    public SimulationConfig(int tickMillis, int ticksPerKm, double chargePerTick) {
        if (tickMillis < 1 || tickMillis > 60000 || ticksPerKm < 1 || ticksPerKm > 1000
                || !Double.isFinite(chargePerTick) || chargePerTick <= 0 || chargePerTick > 100) {
            throw new IllegalArgumentException("Simulation timing values are outside the supported range.");
        }
        this.tickMillis = tickMillis;
        this.ticksPerKm = ticksPerKm;
        this.chargePerTick = chargePerTick;
    }

    public int getTickMillis() { return tickMillis; }
    public int getTicksPerKm() { return ticksPerKm; }
    public double getChargePerTick() { return chargePerTick; }
}
