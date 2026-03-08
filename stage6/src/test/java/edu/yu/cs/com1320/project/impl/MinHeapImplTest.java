package edu.yu.cs.com1320.project.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MinHeapImplTest {
    MinHeapImpl<Integer> heap;

    @BeforeEach
    public void setUp() {
        heap = new MinHeapImpl<>();
    }

    @Test
    public void insertTest(){
        heap.insert(5);
        assertEquals(5, heap.peek());
        heap.insert(2);
        assertEquals(2, heap.peek());
        heap.insert(10);
        assertEquals(2, heap.peek());
        heap.insert(13);
        assertEquals(2, heap.peek());
        heap.insert(1);
        assertEquals(1, heap.peek());
    }

    @Test
    public void removeTest(){
        heap.insert(5);
        heap.insert(29);
        heap.insert(16);
        heap.insert(3);
        heap.insert(1);
        assertEquals(1, heap.remove());
        assertEquals(3, heap.remove());
        assertEquals(5, heap.remove());
        assertEquals(16, heap.remove());
        assertEquals(29, heap.remove());
    }

    @Test
    public void removeThrowsException(){
        assertThrows(NoSuchElementException.class, () -> {
            heap.remove();
        });
    }
}