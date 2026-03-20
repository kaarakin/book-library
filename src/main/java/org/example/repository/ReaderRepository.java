package org.example.repository;

import org.example.domain.Reader;

import java.util.List;

public interface ReaderRepository {
    void add(Reader reader);
    void remove(int id);
    List<Reader> getAll();
    Reader getByName(String name);
    Reader findById(int id);
}
