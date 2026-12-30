package com.smartdrone.storage;

import java.util.ArrayList;

public class StartupResult {
    public final DataStore store;
    public final ArrayList<String> messages = new ArrayList<String>();

    public StartupResult(DataStore store) { this.store = store; }
}
