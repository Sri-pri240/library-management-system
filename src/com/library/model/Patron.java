package com.library.model;

import com.library.observer.ReservationObserver;
import java.util.*;

public class Patron implements ReservationObserver {
    private final String patronId;
    private String name;
    private String email;
    private final Set<String> preferredGenres = new HashSet<>();
    private final List<LoanRecord> borrowingHistory = new ArrayList<>();

    public Patron(String patronId, String name, String email) {
        this.patronId = patronId;
        this.name = name;
        this.email = email;
    }

    public void addPreference(String genre) {
        preferredGenres.add(genre);
    }

    public void addLoanRecord(LoanRecord record) {
        borrowingHistory.add(record);
        preferredGenres.add(record.getBookItem().getBook().getGenre());
    }

    @Override
    public void notifyAvailability(String message) {
        System.out.println(">> [NOTIFICATION -> " + name + " <" + email + ">]: " + message);
    }

    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Set<String> getPreferredGenres() { return Collections.unmodifiableSet(preferredGenres); }
    public List<LoanRecord> getBorrowingHistory() { return Collections.unmodifiableList(borrowingHistory); }
}

