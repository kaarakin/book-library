package org.example.domain;

import java.time.LocalDate;

public class Reader {
    private int id;
    private int libraryCardId;
    private String fullName;
    private LocalDate registrationDate;
    private String email;
    private String phoneNumber;

    public Reader() {}

    public Reader(int id, int libraryCardId, String fullName,
                  LocalDate registrationDate, String email, String phoneNumber) {
        this.id               = id;
        this.libraryCardId    = libraryCardId;
        this.fullName         = fullName;
        this.registrationDate = registrationDate;
        this.email            = email;
        this.phoneNumber      = phoneNumber;
    }

    public int getId()                              { return id; }
    public void setId(int id)                       { this.id = id; }

    public int getLibraryCardId()                   { return libraryCardId; }
    public void setLibraryCardId(int id)            { this.libraryCardId = id; }

    public String getFullName()                     { return fullName; }
    public void setFullName(String fullName)        { this.fullName = fullName; }

    public LocalDate getRegistrationDate()          { return registrationDate; }
    public void setRegistrationDate(LocalDate d)    { this.registrationDate = d; }

    public String getEmail()                        { return email; }
    public void setEmail(String email)              { this.email = email; }

    public String getPhoneNumber()                  { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber)  { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Билет: #%d | Email: %s | Тел: %s | Зарег: %s",
                id, fullName, libraryCardId, email, phoneNumber, registrationDate);
    }
}
