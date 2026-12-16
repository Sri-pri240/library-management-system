package com.library.model;

import java.time.LocalDate;
import java.util.UUID;

public class LoanRecord {
    private final String loanId;
    private final BookItem bookItem;
    private final Patron patron;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LoanRecord(BookItem bookItem, Patron patron, int loanDays) {
        this.loanId = UUID.randomUUID().toString();
        this.bookItem = bookItem;
        this.patron = patron;
        this.checkoutDate = LocalDate.now();
        this.dueDate = checkoutDate.plusDays(loanDays);
    }

    public void markReturned() {
        this.returnDate = LocalDate.now();
    }

    public String getLoanId() { return loanId; }
    public BookItem getBookItem() { return bookItem; }
    public Patron getPatron() { return patron; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
}

