package com.library.service;

import com.library.enums.BookStatus;
import com.library.model.*;
import com.library.strategy.SearchStrategy;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class LibraryService {
    private static final Logger LOGGER = Logger.getLogger(LibraryService.class.getName());
    private static final int LOAN_DURATION_DAYS = 14;

    private final Map<String, Book> catalog = new HashMap<>();
    private final Map<String, LibraryBranch> branches = new HashMap<>();
    private final Map<String, Patron> patrons = new HashMap<>();
    private final Map<String, LoanRecord> activeLoans = new HashMap<>();
    private final Map<String, Queue<Patron>> reservationQueues = new HashMap<>();

    // --- Branch & Book Management ---
    public void addBranch(LibraryBranch branch) {
        branches.put(branch.getBranchId(), branch);
        LOGGER.info("Added branch: " + branch.getBranchName());
    }

    public void addBookCopy(BookItem item) {
        LibraryBranch branch = branches.get(item.getBranchId());
        if (branch == null) {
            LOGGER.warning("Branch not found: " + item.getBranchId());
            throw new IllegalArgumentException("Invalid branch ID");
        }
        catalog.putIfAbsent(item.getBook().getIsbn(), item.getBook());
        branch.addItem(item);
        LOGGER.info("Added copy [" + item.getBarcode() + "] of '" + item.getBook().getTitle() + "' to " + branch.getBranchName());
    }

    public void updateBookDetails(String isbn, String newTitle, String newAuthor, int newYear) {
        Book book = catalog.get(isbn);
        if (book != null) {
            book.setTitle(newTitle);
            book.setAuthor(newAuthor);
            book.setPublicationYear(newYear);
            LOGGER.info("Updated book metadata for ISBN: " + isbn);
        }
    }

    public void removeBookCopy(String branchId, String barcode) {
        LibraryBranch branch = branches.get(branchId);
        if (branch != null && branch.removeItem(barcode) != null) {
            LOGGER.info("Removed book copy [" + barcode + "] from branch " + branchId);
        }
    }

    public List<Book> searchBooks(SearchStrategy strategy, String query) {
        return strategy.search(catalog.values(), query);
    }

    // --- Multi-Branch Transfer ---
    public boolean transferBook(String barcode, String fromBranchId, String toBranchId) {
        LibraryBranch from = branches.get(fromBranchId);
        LibraryBranch to = branches.get(toBranchId);
        if (from == null || to == null) return false;

        BookItem item = from.getItem(barcode);
        if (item == null || item.getStatus() != BookStatus.AVAILABLE) {
            LOGGER.warning("Transfer failed for barcode " + barcode + ": unavailable or not found.");
            return false;
        }

        from.removeItem(barcode);
        to.addItem(item);
        LOGGER.info("Transferred copy [" + barcode + "] from " + from.getBranchName() + " to " + to.getBranchName());
        return true;
    }

    // --- Patron Management ---
    public void addPatron(Patron patron) {
        patrons.put(patron.getPatronId(), patron);
        LOGGER.info("Registered patron: " + patron.getName());
    }

    public void updatePatron(String patronId, String newName, String newEmail) {
        Patron patron = patrons.get(patronId);
        if (patron != null) {
            patron.setName(newName);
            patron.setEmail(newEmail);
            LOGGER.info("Updated patron info for ID: " + patronId);
        }
    }

    // --- Lending Process ---
    public boolean checkoutBook(String branchId, String barcode, String patronId) {
        LibraryBranch branch = branches.get(branchId);
        Patron patron = patrons.get(patronId);
        if (branch == null || patron == null) return false;

        BookItem item = branch.getItem(barcode);
        if (item == null || item.getStatus() != BookStatus.AVAILABLE) {
            LOGGER.warning("Checkout failed: copy [" + barcode + "] is not available.");
            return false;
        }

        item.setStatus(BookStatus.LOANED);
        LoanRecord record = new LoanRecord(item, patron, LOAN_DURATION_DAYS);
        activeLoans.put(barcode, record);
        patron.addLoanRecord(record);
        LOGGER.info("Patron '" + patron.getName() + "' checked out '" + item.getBook().getTitle() + "' [" + barcode + "]");
        return true;
    }

    public void returnBook(String barcode) {
        LoanRecord record = activeLoans.remove(barcode);
        if (record == null) {
            LOGGER.warning("Return failed: no active loan for barcode " + barcode);
            return;
        }

        record.markReturned();
        BookItem item = record.getBookItem();
        String isbn = item.getBook().getIsbn();

        Queue<Patron> queue = reservationQueues.get(isbn);
        if (queue != null && !queue.isEmpty()) {
            Patron nextPatron = queue.poll();
            item.setStatus(BookStatus.RESERVED);
            LOGGER.info("Book '" + item.getBook().getTitle() + "' reserved for " + nextPatron.getName());
            nextPatron.notifyAvailability("Your reserved book '" + item.getBook().getTitle() + "' is now available at branch " + item.getBranchId());
        } else {
            item.setStatus(BookStatus.AVAILABLE);
            LOGGER.info("Book '" + item.getBook().getTitle() + "' [" + barcode + "] returned and available.");
        }
    }

    // --- Reservation System ---
    public void reserveBook(String isbn, String patronId) {
        Patron patron = patrons.get(patronId);
        if (patron == null || !catalog.containsKey(isbn)) {
            LOGGER.warning("Reservation failed: invalid patron or ISBN.");
            return;
        }
        reservationQueues.computeIfAbsent(isbn, k -> new LinkedList<>()).offer(patron);
        LOGGER.info("Patron '" + patron.getName() + "' reserved ISBN: " + isbn);
    }

    // --- Inventory Reporting ---
    public long countBooksByStatus(BookStatus status) {
        return branches.values().stream()
                .flatMap(b -> b.getAllItems().stream())
                .filter(item -> item.getStatus() == status)
                .count();
    }

    // --- Recommendation System ---
    public List<Book> recommendBooks(String patronId) {
        Patron patron = patrons.get(patronId);
        if (patron == null) return Collections.emptyList();

        Set<String> borrowedIsbns = patron.getBorrowingHistory().stream()
                .map(r -> r.getBookItem().getBook().getIsbn())
                .collect(Collectors.toSet());

        Set<String> preferredGenres = patron.getPreferredGenres();

        return catalog.values().stream()
                .filter(book -> !borrowedIsbns.contains(book.getIsbn()))
                .filter(book -> preferredGenres.contains(book.getGenre()))
                .toList();
    }
}

