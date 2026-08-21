package com.example.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageBoundsTest {
    @Test
    void normalizesPageAndCapsPageSize() {
        assertEquals(1, PageBounds.page(null));
        assertEquals(1, PageBounds.page(0));
        assertEquals(2, PageBounds.page(2));
        assertEquals(10, PageBounds.size(null));
        assertEquals(10, PageBounds.size(0));
        assertEquals(100, PageBounds.size(1000));
    }
}
