package com.library.factory;

import com.library.model.*;

public class LibraryEntityFactory {
    public static Book createBook(String isbn, String title, String author, String genre, int year) {
        return new Book(isbn, title, author, genre, year);
    }

    public static BookItem createBookItem(String barcode, Book book, String branchId) {
        return new BookItem(barcode, book, branchId);
    }

    public static Patron createPatron(String patronId, String name, String email) {
        return new Patron(patronId, name, email);
    }
}

