package com.smartdrone.tests;

public class TestRunner {
    private static int passed;
    private static int failed;

    public static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) {
        try {
            ServiceTests.run();
            StorageTests.run();
            ConcurrencyTests.run();
            com.smartdrone.ui.UiTests.run();
        } catch (Exception error) {
            check(false, "Unexpected error: " + error.getMessage());
        }
        System.out.println("Passed: " + passed + ", failed: " + failed);
        if (failed > 0) { System.exit(1); }
    }
}
