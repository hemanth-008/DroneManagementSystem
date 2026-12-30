package com.smartdrone.tests;

import com.smartdrone.model.Drone;
import com.smartdrone.model.LightDrone;

public class TestRunner {
    private static int passed;
    private static int failed;

    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) {
        Drone light = new LightDrone(1, "Light 1");
        check(light.getCapacity() == 2, "Light capacity");
        check(light.outboundCost(5, 1) + light.returnCost(5) == 45, "Light flight cost");
        System.out.println("Passed: " + passed + ", failed: " + failed);
        if (failed > 0) { System.exit(1); }
    }
}
