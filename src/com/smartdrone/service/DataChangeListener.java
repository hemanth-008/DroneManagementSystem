package com.smartdrone.service;

public interface DataChangeListener {
    void dataChanged();
    void saveFailed(String message);
}
