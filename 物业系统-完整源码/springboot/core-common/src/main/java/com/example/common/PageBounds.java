package com.example.common;

/** Central bounds for every PageHelper request. */
public final class PageBounds {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;

    private PageBounds() {
    }

    public static int page(Integer value) {
        return value == null || value < 1 ? DEFAULT_PAGE : value;
    }

    public static int size(Integer value) {
        if (value == null || value < 1) return DEFAULT_SIZE;
        return Math.min(value, MAX_SIZE);
    }
}
