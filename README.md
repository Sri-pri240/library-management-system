# Library Management System (LLD in Java)

An Object-Oriented Library Management System built in Java demonstrating **OOP principles**, **SOLID design**, **Design Patterns**, and clean domain modeling.

## Features
- **Book & Inventory Management:** Distinguishes between abstract book metadata (`Book`) and physical copies (`BookItem`) with real-time status tracking (`AVAILABLE`, `LOANED`, `RESERVED`).
- **Flexible Search:** Search books by title, author, or ISBN using interchangeable search strategies.
- **Patron & Lending Operations:** Register/update patrons, manage book checkouts and returns, and maintain complete borrowing history.
- **Multi-Branch Support:** Manage multiple library branches and transfer available book copies between branches.
- **Reservation & Notification System:** Queue patrons for checked-out titles and automatically notify the next patron when a copy is returned.
- **Book Recommendations:** Suggest unread titles matching a patron's borrowing history and genre preferences.
- **Logging:** Uses `java.util.logging.Logger` to track inventory, lending, transfers, and errors.

## Design Patterns & SOLID Principles
- **Strategy Pattern (`SearchStrategy`):** Encapsulates Title, Author, and ISBN search algorithms so new search filters can be added without modifying `LibraryService` (Open/Closed Principle).
- **Observer Pattern (`ReservationObserver`):** Decouples book return events from patron notifications.
- **Factory Pattern (`LibraryEntityFactory`):** Centralizes creation of `Book`, `BookItem`, and `Patron` instances.
- **Single Responsibility Principle (SRP):** Separates domain models, search strategies, notifications, and business workflows into dedicated packages.

## Class Diagram

```mermaid
classDiagram
    class Book {
        -String isbn
        -String title
        -String author
        -String genre
        -int publicationYear
    }

    class BookItem {
        -String barcode
        -Book book
        -BookStatus status
        -String branchId
    }

    class LibraryBranch {
        -String branchId
        -String branchName
        -Map~String, BookItem~ items
        +addItem(BookItem)
        +removeItem(String) BookItem
    }

    class Patron {
        -String patronId
        -String name
        -String email
        -Set~String~ preferredGenres
        -List~LoanRecord~ borrowingHistory
        +notifyAvailability(String)
    }

    class LoanRecord {
        -String loanId
        -BookItem bookItem
        -Patron patron
        -LocalDate checkoutDate
        -LocalDate dueDate
        -LocalDate returnDate
    }

    class LibraryService {
        -Map~String, Book~ catalog
        -Map~String, LibraryBranch~ branches
        -Map~String, Patron~ patrons
        -Map~String, LoanRecord~ activeLoans
        -Map~String, Queue~Patron~~ reservationQueues
        +checkoutBook(String, String, String) boolean
        +returnBook(String)
        +reserveBook(String, String)
        +transferBook(String, String, String) boolean
        +recommendBooks(String) List~Book~
    }

    class SearchStrategy {
        <<interface>>
        +search(Collection~Book~, String) List~Book~
    }

    class ReservationObserver {
        <<interface>>
        +notifyAvailability(String)
    }

    Book "1" *-- "many" BookItem : has copies
    LibraryBranch "1" o-- "many" BookItem : holds
    Patron "1" o-- "many" LoanRecord : borrows
    BookItem "1" -- "0..1" LoanRecord : tracked in
    Patron ..|> ReservationObserver : implements
    LibraryService --> SearchStrategy : uses
    LibraryService o-- LibraryBranch : manages
    LibraryService o-- Patron : manages
```

## How to Run
1. Clone the repository and open it in Eclipse or IntelliJ IDEA with JDK 17+.
2. Run `src/com/library/Main.java`.
