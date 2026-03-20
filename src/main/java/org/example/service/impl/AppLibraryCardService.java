package org.example.service.impl;

import org.example.domain.LibraryCard;
import org.example.domain.LibraryCardCategory;
import org.example.repository.LibraryCardCategoryRepository;
import org.example.repository.LibraryCardRepository;
import org.example.service.LibraryCardService;

import java.time.LocalDate;

public class AppLibraryCardService implements LibraryCardService {

    private final LibraryCardRepository         cardRepo;
    private final LibraryCardCategoryRepository categoryRepo;

    public AppLibraryCardService(LibraryCardRepository cardRepo,
                                 LibraryCardCategoryRepository categoryRepo) {
        this.cardRepo     = cardRepo;
        this.categoryRepo = categoryRepo;
    }

    @Override
    public LibraryCard add(LocalDate startDate, LocalDate expirationDate, int categoryId) {
        if (startDate == null || expirationDate == null)
            throw new IllegalArgumentException("Даты билета не могут быть пустыми.");
        if (expirationDate.isBefore(startDate))
            throw new IllegalArgumentException("Дата окончания не может быть раньше даты начала.");

        LibraryCardCategory cat = categoryRepo.findById(categoryId);
        if (cat == null)
            throw new IllegalArgumentException("Категория с id=" + categoryId + " не найдена.");

        LibraryCard card = new LibraryCard();
        card.setStartDate(startDate);
        card.setExpirationDate(expirationDate);
        card.setCategoryId(categoryId);
        cardRepo.add(card);
        return card;
    }

    @Override
    public void remove(int id) {
        cardRepo.remove(id);
    }

    @Override
    public LibraryCard findById(int id) {
        return cardRepo.findById(id);
    }
}