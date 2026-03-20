package org.example.service.impl;

import org.example.domain.LibraryCardCategory;
import org.example.repository.LibraryCardCategoryRepository;
import org.example.service.LibraryCardCategoryService;

import java.util.List;

public class AppLibraryCardCategoryService implements LibraryCardCategoryService {

    private final LibraryCardCategoryRepository repo;

    public AppLibraryCardCategoryService(LibraryCardCategoryRepository repo) {
        this.repo = repo;
    }

    @Override
    public LibraryCardCategory add(String name, int bookLimit) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Название категории не может быть пустым.");
        if (bookLimit <= 0)
            throw new IllegalArgumentException("Лимит книг должен быть больше нуля.");

        LibraryCardCategory cat = new LibraryCardCategory();
        cat.setName(name.trim());
        cat.setBookLimit(bookLimit);
        repo.add(cat);
        return cat;
    }

    @Override
    public void remove(int id) {
        repo.remove(id);
    }

    @Override
    public List<LibraryCardCategory> getAll() {
        return repo.findAll();
    }
}