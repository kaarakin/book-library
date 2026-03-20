package org.example.service;

import org.example.domain.LibraryCardCategory;

import java.util.List;

public interface LibraryCardCategoryService {
    LibraryCardCategory add(String name, int bookLimit);
    void remove(int id);
    List<LibraryCardCategory> getAll();
}
