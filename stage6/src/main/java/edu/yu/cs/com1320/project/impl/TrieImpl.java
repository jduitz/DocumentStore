package edu.yu.cs.com1320.project.impl;

import edu.yu.cs.com1320.project.Trie;

import java.util.*;

public class TrieImpl<Value> implements Trie<Value> {
    private static final int alphabetSize = 128; // ASCII
    private Node<Value> root; // root of trie

    public static class Node<Value> {
        protected Set<Value> vals;
        protected Node[] links = new Node[TrieImpl.alphabetSize];
    }

    //Constructor for TrieImpl
    public TrieImpl(){}

    /**
     * add the given value at the given key
     *
     * @param key
     * @param val
     */
    @Override
    public void put(String key, Value val) {
        //deleteAll the values from this key
        if (val == null){
            this.deleteAll(key);
        }
        else{
            this.root = put(this.root, key, val, 0);
        }
    }

    /**
     * @param x
     * @param key
     * @param val
     * @param d
     * @return Node
     */
    private Node put(Node x, String key, Value val, int d) {
        //create a new node
        if (x == null){
            x = new Node();
        }
        //we've reached the last node in the key,
        //set the value for the key and return the node
        if (d == key.length()){
            if (x.vals == null){
                x.vals = new HashSet<Value>();
            }
            x.vals.add(val);
            return x;
        }
        //proceed to the next node in the chain of nodes that
        //forms the desired key
        char c = key.charAt(d);
        x.links[c] = this.put(x.links[c], key, val, d + 1);
        return x;
    }

    /**
     * Get all exact matches for the given key, sorted in descending order, where "descending" is defined by the comparator.
     * NOTE FOR COM1320 PROJECT: FOR PURPOSES OF A *KEYWORD* SEARCH, THE COMPARATOR SHOULD DEFINE ORDER AS HOW MANY TIMES THE KEYWORD APPEARS IN THE DOCUMENT.
     * Search is CASE SENSITIVE.
     *
     * @param key
     * @param comparator used to sort values
     * @return a List of matching Values. Empty List if no matches.
     */
    @Override
    public List<Value> getSorted(String key, Comparator<Value> comparator) {
        List<Value> result = new ArrayList<>();
        result.addAll(this.get(key));
        if (result.isEmpty()){
            return result;
        }
        else{
            result.sort(comparator);
            return result;
        }
    }

    /**
     * get all exact matches for the given key.
     * Search is CASE SENSITIVE.
     *
     * @param key
     * @return a Set of matching Values. Empty set if no matches.
     */
    @Override
    public Set<Value> get(String key) {
        Set<Value> result = new HashSet<>();
        Node x = this.get(this.root, key, 0);
        if (x == null){
            return result;
        }
        else if (x.vals == null){
            return result;
        }
        else{
            result.addAll((Set<Value>) x.vals);
            return result;
        }
    }

    /**
     * A char in java has an int value.
     * see http://docs.oracle.com/javase/8/docs/api/java/lang/Character.html#getNumericValue-char-
     * see http://docs.oracle.com/javase/specs/jls/se7/html/jls-5.html#jls-5.1.2
     */
    private Node get(Node x, String key, int d) {
        //link was null - return null, indicating a miss
        if (x == null){
            return null;
        }
        //we've reached the last node in the key,
        //return the node
        if (d == key.length()){
            return x;
        }
        //proceed to the next node in the chain of nodes that
        //forms the desired key
        char c = key.charAt(d);
        return this.get(x.links[c], key, d + 1);
    }

    /**
     * get all matches which contain a String with the given prefix, sorted in descending order, where "descending" is defined by the comparator.
     * NOTE FOR COM1320 PROJECT: FOR PURPOSES OF A *KEYWORD* SEARCH, THE COMPARATOR SHOULD DEFINE ORDER AS HOW MANY TIMES THE KEYWORD APPEARS IN THE DOCUMENT.
     * For example, if the key is "Too", you would return any value that contains "Tool", "Too", "Tooth", "Toodle", etc.
     * Search is CASE SENSITIVE.
     *
     * @param prefix
     * @param comparator used to sort values
     * @return a List of all matching Values containing the given prefix, in descending order. Empty List if no matches.
     */
    @Override
    public List<Value> getAllWithPrefixSorted(String prefix, Comparator<Value> comparator) {
        //start with a set to make sure there are no duplicates
        Set<Value> setResult = new HashSet<>();
        List<Value> result = new ArrayList<>();
        //find node which represents the prefix
        Node x = this.get(this.root, prefix, 0);
        //collect all values for this prefix
        if(x != null){
            this.collect(x, setResult);
        }
        if (setResult.isEmpty()){
            return result;
        }
        else{
            result.addAll(setResult);
            result.sort(comparator);
            return result;
        }
    }

    private void collect(Node x, Set<Value> setResult) {
        //if this node has at least one value, add all its values to result.
        if (x.vals != null){
            setResult.addAll((Set<Value>) x.vals);
        }
        //visit each non-null child/link via recursive call
        for (char c = 0; c < TrieImpl.alphabetSize; c++){
            if(x.links[c] != null){
                this.collect(x.links[c], setResult);
            }
        }
    }

    /**
     * Delete the subtree rooted at the last character of the prefix.
     * Search is CASE SENSITIVE.
     *
     * @param prefix
     * @return a Set of all Values that were deleted.
     */
    @Override
    public Set<Value> deleteAllWithPrefix(String prefix) {
        Set<Value> result = new HashSet<>();
        //find node which represents the prefix
        Node x = this.get(this.root, prefix, 0);
        if (x == null){
            return result;
        }
        //add all values which are going to be deleted to result
        this.collect(x, result);
        //get the parent of node "x"
        Node parent = this.getSecondToLastNode(this.root, prefix, 0);
        //remove the link to node "x"
        int lastCharIndex = prefix.length()-1;
        parent.links[prefix.charAt(lastCharIndex)] = null;
        //if parent node has no values, clean up the trie using deleteAll method.
        if (parent.vals == null || parent.vals.isEmpty()){
            this.deleteAll(prefix.substring(0,lastCharIndex));
        }
        return result;
    }

    private Node getSecondToLastNode(Node x, String prefix, int d){
        //reached the second to last node
        //return it
        if (d == prefix.length()-1){
            return x;
        }
        //proceed to the next node in the chain of nodes that forms the desired prefix
        char c = prefix.charAt(d);
        return this.getSecondToLastNode(x.links[c], prefix, d + 1);
    }

    /**
     * Delete all values from the node of the given key (do not remove the values from other nodes in the Trie)
     *
     * @param key
     * @return a Set of all Values that were deleted.
     */
    @Override
    public Set<Value> deleteAll(String key) {
        Set<Value> result = this.get(key);
        this.root = deleteAll(this.root, key, 0);
        return result;
    }

    private Node deleteAll(Node x, String key, int d) {
        if (x == null){
            return null;
        }
        //we're at the node to delete - set the val to null
        if (d == key.length()){
            x.vals = null;
        }
        //continue down the trie to the target node
        else{
            char c = key.charAt(d);
            x.links[c] = this.deleteAll(x.links[c], key, d + 1);
        }
        //this node has a val – do nothing, return the node
        if (x.vals != null){
            return x;
        }
        //remove subtrie rooted at x if it is completely empty
        for (int c = 0; c <TrieImpl.alphabetSize; c++){
            if (x.links[c] != null){
                return x; //not empty
            }
        }
        //empty - set this link to null in the parent
        return null;
    }

    /**
     * Remove the given value from the node of the given key (do not remove the value from other nodes in the Trie)
     *
     * @param key
     * @param val
     * @return the value which was deleted. If the key did not contain the given value, return null.
     */
    @Override
    public Value delete(String key, Value val) {
        //get the node representing the key
        Node x = this.get(this.root, key, 0);
        //if there are no values, return null.
        if (x == null || x.vals == null){
            return null;
        }
        //if this value was present, remove it and return it.
        else if (x.vals.remove(val)){
            //if this was the last value in the list of vals, clean up the trie using deleteAll method.
            if (x.vals == null || x.vals.isEmpty()){
                this.deleteAll(key);
            }
            return val;
        }
        //if this value was not present, return null.
        else{
            return null;
        }
    }
}