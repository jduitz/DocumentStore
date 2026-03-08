package edu.yu.cs.com1320.project.impl;

import edu.yu.cs.com1320.project.Stack;

public class StackImpl<T> implements Stack<T> {
    private class LinkedItem {
        T data;
        LinkedItem next;

        LinkedItem(T data){
            this.data = data;
            this.next = null;
        }
    }

    //Instance variable for StackImpl
    private LinkedItem head;

    //Constructor for StackImpl
    public StackImpl(){}

    /**
     * @param element object to add to the Stack
     */
    @Override
    public void push(T element) {
        LinkedItem newElement = new LinkedItem(element);
        newElement.next = head;
        head = newElement;
    }

    /**
     * removes and returns element at the top of the stack
     *
     * @return element at the top of the stack, null if the stack is empty
     */
    @Override
    public T pop() {
        if (this.size() == 0){
            return null;
        }
        else{
            T element = head.data;
            head = head.next;
            return element;
        }
    }

    /**
     * @return the element at the top of the stack without removing it
     */
    @Override
    public T peek() {
        if (this.size() == 0){
            return null;
        }
        else{
            return head.data;
        }
    }

    /**
     * @return how many elements are currently in the stack
     */
    @Override
    public int size() {
        if (head == null){
            return 0;
        }
        else{
            int result = 1;
            LinkedItem current = head;
            while (current.next != null){
                current = current.next;
                result++;
            }
            return result;
        }
    }
}