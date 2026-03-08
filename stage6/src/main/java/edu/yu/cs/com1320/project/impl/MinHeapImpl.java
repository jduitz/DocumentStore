package edu.yu.cs.com1320.project.impl;
import edu.yu.cs.com1320.project.MinHeap;

import java.util.NoSuchElementException;

public class MinHeapImpl<E extends Comparable<E>> extends MinHeap<E> {
    //Constructor for MinHeapImpl
    public MinHeapImpl(){
        this.elements = (E[]) new Comparable[1];
    }

    @Override
    public void reHeapify(E element) {
        int index = this.getArrayIndex(element);
        this.upHeap(index);
        index = this.getArrayIndex(element);
        this.downHeap(index);
    }

    @Override
    protected int getArrayIndex(E element) {
        int index = -1;
        for (int i = 1; i < this.elements.length; i++){
            if (this.elements[i] == null){
                break;
            }
            if (this.elements[i].equals(element)){
                index = i;
                break;
            }
        }
        if (index == -1){
            throw new NoSuchElementException();
        }
        else{
            return index;
        }
    }

    @Override
    protected void doubleArraySize() {
        E[] temp = (E[]) new Comparable[this.elements.length*2];
        for (int i = 1; i < this.elements.length; i++){
            temp[i] = this.elements[i];
        }
        this.elements = temp;
    }
}