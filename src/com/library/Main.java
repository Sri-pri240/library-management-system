package com.library;

import com.library.enums.BookStatus;
import com.library.factory.LibraryEntityFactory;
import com.library.model.*;
import com.library.service.LibraryService;
import com.library.strategy.*;

public class Main {
    public static void main(String[] args) {
        LibraryService library = new LibraryService();

        // 1. Setup Branches
        LibraryBranch central = new LibraryBranch("B1", "Central Library");
        LibraryBranch west = new LibraryBranch("B2", "Westside Branch");
        library.addBranch(central);
        library.addBranch(west);

        // 2. Add Books & Copies (Factory Pattern)
        Book cleanCode = LibraryEntityFactory.createBook("978-0132350884", "Clean Code", "Robert C. Martin", "Software", 2008);
        Book designPatterns = LibraryEntityFactory.createBook("978-0201633610", "Design Patterns", "Erich Gamma", "Software", 1994);
        Book dune = LibraryEntityFactory.createBook("978-0441172719", "Dune", "Frank Herbert", "Sci-Fi", 1965);

        BookItem copy1 = LibraryEntityFactory.createBookItem("BC-101", cleanCode, "B1");
        BookItem copy2 = LibraryEntityFactory.createBookItem("BC-102", designPatterns, "B1");
        BookItem copy3 = LibraryEntityFactory.createBookItem("BC-103", dune, "B2");

        library.addBookCopy(copy1);
        library.addBookCopy(copy2);
        library.addBookCopy(copy3);

        // 3. Register Patrons
        Patron alice = LibraryEntityFactory.createPatron("P1", "Alice", "alice@example.com");
        Patron bob = LibraryEntityFactory.createPatron("P2", "Bob", "bob@example.com");
        library.addPatron(alice);
        library.addPatron(bob);

        // 4. Search Books (Strategy Pattern)
        System.out.println("\n--- Search by Author 'Martin' ---");
        library.searchBooks(new AuthorSearchStrategy(), "Martin").forEach(System.out::println);

        // 5. Checkout & Reservation (Observer Pattern)
        System.out.println("\n--- Lending & Reservations ---");
        library.checkoutBook("B1", "BC-101", "P1"); // Alice borrows Clean Code
        library.reserveBook("978-0132350884", "P2"); // Bob reserves Clean Code
        library.returnBook("BC-101"); // Triggers notification to Bob

        // 6. Multi-branch Transfer
        System.out.println("\n--- Multi-Branch Transfer ---");
        library.transferBook("BC-103", "B2", "B1");

        // 7. Recommendations
        System.out.println("\n--- Recommendations for Alice ---");
        library.recommendBooks("P1").forEach(System.out::println);

        // 8. Inventory Summary
        System.out.println("\nAvailable copies: " + library.countBooksByStatus(BookStatus.AVAILABLE));
        System.out.println("Reserved copies: " + library.countBooksByStatus(BookStatus.RESERVED));
    }
}

