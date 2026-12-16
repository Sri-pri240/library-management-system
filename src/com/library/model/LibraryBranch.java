package com.library.model;

import java.util.*;

public class LibraryBranch {
    private final String branchId;
    private final String branchName;
    private final Map<String, BookItem> items = new HashMap<>();

    public LibraryBranch(String branchId, String branchName) {
        this.branchId = branchId;
        this.branchName = branchName;
    }

    public void addItem(BookItem item) {
        item.setBranchId(branchId);
        items.put(item.getBarcode(), item);
    }

    public BookItem removeItem(String barcode) {
        return items.remove(barcode);
    }

    public BookItem getItem(String barcode) {
        return items.get(barcode);
    }

    public Collection<BookItem> getAllItems() {
        return Collections.unmodifiableCollection(items.values());
    }

    public String getBranchId() { return branchId; }
    public String getBranchName() { return branchName; }
}

