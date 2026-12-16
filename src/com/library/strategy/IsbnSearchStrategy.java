package com.library.strategy;

import com.library.model.Book;
import java.util.Collection;
import java.util.List;

public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(query))
                .toList();
    }
}
