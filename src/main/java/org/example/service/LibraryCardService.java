package org.example.service;

import org.example.domain.LibraryCard;

import java.time.LocalDate;

public interface LibraryCardService {
    LibraryCard add(LocalDate startDate, LocalDate expirationDate, int categoryId);
    void remove(int id);
    LibraryCard findById(int id);
}
