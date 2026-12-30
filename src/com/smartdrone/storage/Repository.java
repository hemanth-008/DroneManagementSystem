package com.smartdrone.storage;

import java.io.IOException;

public interface Repository<T> {
    T load() throws IOException;
    void save(T value) throws IOException;
}
