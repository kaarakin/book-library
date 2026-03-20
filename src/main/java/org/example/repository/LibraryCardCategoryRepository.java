package org.example.repository;

import org.example.domain.LibraryCardCategory;

import java.util.List;

public interface LibraryCardCategoryRepository {
    void add(LibraryCardCategory category);
    void remove(int id);
    List<LibraryCardCategory> findAll();
    LibraryCardCategory findById(int id);
}
