package org.example.repository;

import org.example.domain.LibraryCard;

public interface LibraryCardRepository {
    void add(LibraryCard card);
    void remove(int id);
    LibraryCard findById(int id);
}
