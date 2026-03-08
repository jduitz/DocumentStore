package edu.yu.cs.com1320.project.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackImplTest {
    StackImpl<Integer> stack;

    @BeforeEach
    public void setUp() {
        stack = new StackImpl<>();
    }

    @Test
    public void pushTest(){
        stack.push(8);
        stack.push(238);
        stack.push(54);
        assertEquals(3, stack.size());
    }

    @Test
    public void popTest(){
        stack.push(8);
        stack.push(238);
        stack.push(54);
        assertEquals(54, stack.pop());
        assertEquals(2, stack.size());
    }

    @Test
    public void peekTest(){
        stack.push(8);
        stack.push(238);
        stack.push(54);
        assertEquals(54, stack.peek());
        assertEquals(3, stack.size());
    }

    @Test
    public void sizeWithZeroItemsTest(){
        assertEquals(0, stack.size());
    }
}