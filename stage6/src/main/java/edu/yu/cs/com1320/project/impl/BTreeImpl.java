package edu.yu.cs.com1320.project.impl;

import edu.yu.cs.com1320.project.BTree;
import edu.yu.cs.com1320.project.stage6.PersistenceManager;

import java.io.FileNotFoundException;
import java.io.IOException;

public class BTreeImpl<Key extends Comparable<Key>, Value> implements BTree<Key, Value> {
    private static final int MAX = 6;
    private Node root; //root of the B-tree
    private int height; //height of the B-tree
    private int n; //number of key-value pairs in the B-tree
    private PersistenceManager<Key, Value> pm;

    private class Node {
        int entryCount; // number of non-null entries
        Entry<Key, Value>[] entries = new Entry[BTreeImpl.MAX]; // the array of children

        // create a node with k entries
        Node(int k) {
            this.entryCount = k;
        }
    }

    //internal nodes: only use key and child
    //external nodes: only use key and value
    private class Entry<Key, Value> {
        Key key;
        Value val;
        Node child;

        Entry(Key key, Value val, Node child) {
            this.key = key;
            this.val = val;
            this.child = child;
        }
    }

    //Constructor for BTreeImpl
    public BTreeImpl() {
        this.root = new Node(0);
    }

    @Override
    public Value get(Key key) {
        if (key == null){throw new IllegalArgumentException("argument to get() is null");}
        Value result;
        Entry entry = this.get(this.root, key, this.height);
        if(entry != null){
            if (entry.val == null && pm != null){
                try{
                    result = pm.deserialize(key);
                    return result;
                } catch (FileNotFoundException e) {
                    return null;
                } catch (IOException e){
                    throw new RuntimeException(e);
                }
            }
            return (Value) entry.val;
        }
        return null;
    }

    private Entry get(Node currentNode, Key key, int height){
        Entry[] entries = currentNode.entries;
        //current node is external (i.e. height == 0)
        if (height == 0){
            for (int j = 0; j < currentNode.entryCount; j++){
                if(this.isEqual(key, (Key) entries[j].key)){
                    //found desired key. Return its value
                    return entries[j];
                }
            }
            //didn't find the key
            return null;
        }
        //current node is internal (height > 0)
        else{
            for (int j = 0; j < currentNode.entryCount; j++){
                //if (we are at the last key in this node OR the key we
                //are looking for is less than the next key, i.e. the
                //desired key must be in the subtree below the current entry),
                //then recurse into the current entry’s child
                if (j + 1 == currentNode.entryCount || this.less(key, (Key) entries[j + 1].key)){
                    return this.get(entries[j].child, key, height - 1);
                }
            }
            //didn't find the key
            return null;
        }
    }

    @Override
    public Value put(Key key, Value val) {
        if (key == null){throw new IllegalArgumentException("argument key to put() is null");}
        //if the key already exists in the b-tree, simply replace the value
        Entry<Key, Value> alreadyThere = this.get(this.root, key, this.height);
        if (alreadyThere != null) {
            Value oldValue = alreadyThere.val;
            alreadyThere.val = val;
            if (oldValue == null && pm != null) {
                try {
                    oldValue = pm.deserialize(key);
                    return oldValue;
                } catch (FileNotFoundException e) {
                    return null;
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            return oldValue;
        }
        Node newNode = this.put(this.root, key, val, this.height);
        this.n++;
        if (newNode == null){
            return null;
        }
        //split the root:
        //Create a new node to be the root.
        //Set the old root to be new root's first entry.
        //Set the node returned from the call to put to be new root's second entry
        Node newRoot = new Node(2);
        newRoot.entries[0] = new Entry<>(this.root.entries[0].key, null, this.root);
        newRoot.entries[1] = new Entry<>(newNode.entries[0].key, null, newNode);
        this.root = newRoot;
        //a split at the root always increases the tree height by 1
        this.height++;
        return null;
    }

    private Node put(Node currentNode, Key key, Value val, int height){
        int j;
        Entry<Key, Value> newEntry = new Entry<>(key, val, null);
        //external node
        if (height == 0){
            //find index in currentNode’s entry[] to insert new entry
            //we look for key < entry.key since we want to leave j
            //pointing to the slot where we want to insert the new entry,
            //hence we want to find the first entry in the current node
            //that key is LESS THAN
            for (j = 0; j < currentNode.entryCount; j++){
                if (less(key, currentNode.entries[j].key)){
                    break;
                }
            }
        }
        // internal node
        else{
            //find index in node entry array to insert the new entry
            for (j = 0; j < currentNode.entryCount; j++){
                //if (we are at the last key in this node OR the key we
                //are looking for is less than the next key, i.e. the
                //desired key must be added to the subtree below the current entry),
                //then do a recursive call to put on the current entry’s child
                if ((j + 1 == currentNode.entryCount) || this.less(key, currentNode.entries[j + 1].key)){
                    //increment j (j++) after the call so that a new entry created by a split
                    //will be inserted in the next slot
                    Node newNode = this.put(currentNode.entries[j++].child, key, val, height - 1);
                    if (newNode == null){
                        return null;
                    }
                    //if the call to put returned a node, it means I need to add a new entry to
                    //the current node
                    newEntry.key = newNode.entries[0].key;
                    newEntry.val = null;
                    newEntry.child = newNode;
                    break;
                }
            }
        }
        //shift entries over one place to make room for new entry
        for (int i = currentNode.entryCount; i > j; i--){
            currentNode.entries[i] = currentNode.entries[i - 1];
        }
        //add new entry
        currentNode.entries[j] = newEntry;
        currentNode.entryCount++;
        if (currentNode.entryCount < BTreeImpl.MAX){
            //no structural changes needed in the tree
            //so just return null
            return null;
        }
        else{
            //will have to create new entry in the parent due
            //to the split, so return the new node, which is
            //the node for which the new entry will be created
            return this.split(currentNode, height);
        }
    }

    private Node split(Node currentNode, int height){
        Node newNode = new Node(BTreeImpl.MAX / 2);
        //copy top half of currentNode into newNode
        for (int j = 0; j < BTreeImpl.MAX / 2; j++){
            newNode.entries[j] = currentNode.entries[BTreeImpl.MAX / 2 + j];
            //set reference in top half of currentNode to null to avoid memory leaks
            currentNode.entries[BTreeImpl.MAX / 2 + j] = null;
        }
        //divide currentNode.entryCount by 2
        currentNode.entryCount = BTreeImpl.MAX / 2;
        return newNode;
    }

    @Override
    public void moveToDisk(Key key) throws IOException {
        if (key == null){throw new IllegalArgumentException("argument to moveToDisk() is null");}
        this.pm.serialize(key, this.get(key));
        this.put(key, null);
    }

    @Override
    public void setPersistenceManager(PersistenceManager<Key, Value> pm) {
        if (pm == null){throw new IllegalArgumentException("argument to setPersistenceManager() is null");}
        this.pm = pm;
    }

    // comparison functions - make Comparable instead of Key to avoid casts
    private boolean less(Comparable k1, Comparable k2) {
        return k1.compareTo(k2) < 0;
    }

    private boolean isEqual(Comparable k1, Comparable k2) {
        return k1.compareTo(k2) == 0;
    }
}
