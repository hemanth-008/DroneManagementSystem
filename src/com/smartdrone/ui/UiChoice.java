package com.smartdrone.ui;

class UiChoice {
    final long id;
    final String label;

    UiChoice(long id, String label) {
        this.id = id;
        this.label = label;
    }

    public String toString() { return label; }
}
