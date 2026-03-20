package org.example.service;

import org.example.domain.Reader;

import java.util.List;

public interface ReaderService {
    Reader add(String fullName, String email, String phone, int libraryCardId);
    void remove(int id);
    List<Reader> getAll();
    Reader getByName(String name);
}
