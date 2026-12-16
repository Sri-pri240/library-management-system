package com.library.model;

import com.library.enums.BookStatus;

public class BookItem {
    private final String barcode;
    private final Book book;
    private BookStatus status;
    private String branchId;

    public BookItem(String barcode, Book book, String branchId) {
        this.barcode = barcode;
        this.book = book;
        this.branchId = branchId;
        this.status = BookStatus.AVAILABLE;
    }

    public String getBarcode() { return barcode; }
    public Book getBook() { return book; }
    public BookStatus getStatus() { return status; }
    public void setStatus(BookStatus status) { this.status = status; }
    public String getBranchId() { return branchId; }
    public void setBranchId(String branchId) { this.branchId = branchId; }
}
