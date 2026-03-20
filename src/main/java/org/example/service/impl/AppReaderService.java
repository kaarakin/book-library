package org.example.service.impl;

import org.example.domain.Reader;
import org.example.repository.ReaderRepository;
import org.example.service.ReaderService;

import java.util.List;

public class AppReaderService implements ReaderService {

    private final ReaderRepository readerRepository;

    public AppReaderService(ReaderRepository readerRepository) {
        this.readerRepository = readerRepository;
    }

    @Override
    public Reader add(String fullName, String email, String phone, int libraryCardId) {
        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("ФИО читателя не может быть пустым.");

        Reader reader = new Reader();
        reader.setFullName(fullName.trim());
        reader.setEmail(email == null ? "" : email.trim());
        reader.setPhoneNumber(phone == null ? "" : phone.trim());
        reader.setLibraryCardId(libraryCardId);

        readerRepository.add(reader);
        return reader;
    }

    @Override
    public void remove(int id) {
        readerRepository.remove(id);
    }

    @Override
    public List<Reader> getAll() {
        return readerRepository.getAll();
    }

    @Override
    public Reader getByName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Введите имя для поиска.");
        return readerRepository.getByName(name.trim());
    }
}