package edu.yu.cs.com1320.project.stage6.impl;

import edu.yu.cs.com1320.project.BTree;
import edu.yu.cs.com1320.project.Stack;
import edu.yu.cs.com1320.project.Trie;
import edu.yu.cs.com1320.project.impl.BTreeImpl;
import edu.yu.cs.com1320.project.impl.MinHeapImpl;
import edu.yu.cs.com1320.project.impl.StackImpl;
import edu.yu.cs.com1320.project.impl.TrieImpl;
import edu.yu.cs.com1320.project.stage6.Document;
import edu.yu.cs.com1320.project.stage6.DocumentStore;
import edu.yu.cs.com1320.project.undo.CommandSet;
import edu.yu.cs.com1320.project.undo.GenericCommand;
import edu.yu.cs.com1320.project.undo.Undoable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Consumer;

public class DocumentStoreImpl implements DocumentStore {
    private BTree<URI, Document> btreeStore = new BTreeImpl<>();
    private Trie<URI> trie = new TrieImpl<>();
    private Trie<URI> metadataTrie = new TrieImpl<>();
    private MinHeapImpl<URIObject> heap = new MinHeapImpl<>();
    private Set<URI> uriSet = new HashSet<>();
    private Stack<Undoable> commandStack = new StackImpl<>();
    private int maxDocCount = Integer.MAX_VALUE;
    private int maxDocBytes = Integer.MAX_VALUE;
    private int docCount = 0;
    private int docBytes = 0;

    public DocumentStoreImpl(){
        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        this.btreeStore.setPersistenceManager(pm);
        try{
            this.btreeStore.put(new URI("http"), null);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public DocumentStoreImpl(File baseDir){
        DocumentPersistenceManager pm = new DocumentPersistenceManager(baseDir);
        this.btreeStore.setPersistenceManager(pm);
        try{
            this.btreeStore.put(new URI("http"), null);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private class URIObject implements Comparable<URIObject> {
        URI uri;

        URIObject(URI uri){
            this.uri = uri;
        }

        @Override
        public int compareTo(URIObject o) {
            if (o == null) {throw new NullPointerException();}
            if (btreeStore.get(this.uri).getLastUseTime() > btreeStore.get(o.uri).getLastUseTime()) {return 1;}
            else if (btreeStore.get(this.uri).getLastUseTime() < btreeStore.get(o.uri).getLastUseTime()) {return -1;}
            else {return 0;}
        }

        @Override
        public boolean equals(Object obj){
            if (!(obj instanceof URIObject)) {return false;}
            else{
                URIObject other = (URIObject) obj;
                if (this.uri.equals(other.uri)) {return true;}
                else {return false;}
            }
        }
    }

    /**
     * set the given key-value metadata pair for the document at the given uri
     *
     * @param uri
     * @param key
     * @param value
     * @return the old value, or null if there was no previous value
     * @throws IllegalArgumentException if the uri is null or blank, if there is no document stored at that uri, or if the key is null or blank
     */
    @Override
    public String setMetadata(URI uri, String key, String value) throws IOException {
        if (uri == null || uri.toString().isBlank()) {throw new IllegalArgumentException("uri is null/blank");}
        else if (key == null || key.isBlank()) {throw new IllegalArgumentException("key is null/blank");}
        Document doc = this.btreeStore.get(uri);
        //If the doc is null, throw IllegalArgumentException.
        if (doc == null){
            throw new IllegalArgumentException("no document stored at that uri");
        }
        //If this doc was just deserialized from disk, then add it to the store, heap, and uriSet and update storage.
        if (!this.uriSet.contains(uri)){
            this.makeRoomForDeserializedDoc(doc);
            this.btreeStore.put(uri, doc);
            doc.setLastUseTime(System.nanoTime());
            this.heap.insert(new URIObject(uri));
            this.uriSet.add(uri);
            this.increaseStorage(doc);
        }
        else{
            doc.setLastUseTime(System.nanoTime());
            this.heap.reHeapify(new URIObject(uri));
        }
        this.addSetMetadataToCommandStack(doc, key);
        String result = doc.setMetadataValue(key, value);
        if (result != null){
            this.removeDocFromMetadataTrie(doc);
        }
        this.addDocToMetadataTrie(doc);
        return result;
    }

    private void addSetMetadataToCommandStack(Document doc, String key){
        String value = doc.getMetadataValue(key);
        Consumer<URI> undo = uri -> {
            if (uriSet.contains(doc.getKey())){
                doc.setLastUseTime(System.nanoTime());
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            //If the doc was on disk, then bring it back into memory
            //and set its metadata value to the previous value.
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(System.nanoTime());
                this.heap.insert(new URIObject(doc.getKey()));
                uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
            String oldValue = doc.setMetadataValue(key, value);
            if (oldValue != null){
                this.removeDocFromMetadataTrie(doc);
            }
            this.addDocToMetadataTrie(doc);
        };
        GenericCommand<URI> command = new GenericCommand<>(doc.getKey(), undo);
        this.commandStack.push(command);
    }

    private void makeRoomForDeserializedDoc(Document doc){
        int newDocBytes = doc.getDocumentTxt() != null ? doc.getDocumentTxt().getBytes().length : doc.getDocumentBinaryData().length;
        if (newDocBytes > this.maxDocBytes){
            throw new IllegalArgumentException("can't add this doc to the store because it's data is too big");
        }
        if (this.docCount == this.maxDocCount){
            //Remove URIObject from heap
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                //Move the doc to disk
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //Decrease storage
            this.decreaseStorage(docToMoveToDisk);
            //Remove uri from uriSet
            this.uriSet.remove(uriToMoveToDisk);
        }
        while (this.docBytes + newDocBytes > this.maxDocBytes){
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            this.decreaseStorage(docToMoveToDisk);
            this.uriSet.remove(uriToMoveToDisk);
        }
    }

    /**
     * get the value corresponding to the given metadata key for the document at the given uri
     *
     * @param uri
     * @param key
     * @return the value, or null if there was no value
     * @throws IllegalArgumentException if the uri is null or blank, if there is no document stored at that uri, or if the key is null or blank
     */
    @Override
    public String getMetadata(URI uri, String key) throws IOException {
        if (uri == null || uri.toString().isBlank()) {throw new IllegalArgumentException("uri is null/blank");}
        else if (key == null || key.isBlank()) {throw new IllegalArgumentException("key is null/blank");}
        Document doc = this.btreeStore.get(uri);
        //If the doc is null, throw IllegalArgumentException.
        if (doc == null){
            throw new IllegalArgumentException("no document stored at that uri");
        }
        //If this doc was just deserialized from disk, then add it to the store, heap, and uriSet and update storage.
        if (!this.uriSet.contains(doc.getKey())){
            this.makeRoomForDeserializedDoc(doc);
            this.btreeStore.put(doc.getKey(), doc);
            doc.setLastUseTime(System.nanoTime());
            this.heap.insert(new URIObject(doc.getKey()));
            this.uriSet.add(doc.getKey());
            this.increaseStorage(doc);
        }
        else{
            doc.setLastUseTime(System.nanoTime());
            this.heap.reHeapify(new URIObject(doc.getKey()));
        }
        return doc.getMetadataValue(key);
    }

    /**
     * @param input  the document being put
     * @param url    unique identifier for the document
     * @param format indicates which type of document format is being passed
     * @return if there is no previous doc at the given URI, return 0. If there is a previous doc, return the hashCode of the previous doc.
     *         If InputStream is null, this is a delete, and thus return either the hashCode of the deleted doc or 0 if there is no doc to delete.
     * @throws IOException              if there is an issue reading input
     * @throws IllegalArgumentException if uri is null or empty, or format is null
     */
    @Override
    public int put(InputStream input, URI url, DocumentFormat format) throws IOException {
        if ((url == null || url.toString().isBlank()) || format == null) {throw new IllegalArgumentException("uri is null/blank or format is null");}
        if (input == null){
            if (uriSet.contains(url)){
                Document doc = this.btreeStore.get(url);
                this.delete(url);
                return doc.hashCode();
            }
            else{
                Document doc = this.btreeStore.get(url);
                if (doc != null){
                    this.btreeStore.put(doc.getKey(), doc);
                    try {this.btreeStore.moveToDisk(doc.getKey());}
                    catch (IOException e) {throw new RuntimeException(e);}
                }
                this.delete(url);
                if (doc != null) {return doc.hashCode();}
                else {return 0;}
            }
        }
        byte[] docBytes = input.readAllBytes();
        if (format == DocumentFormat.TXT){
            String docText = new String(docBytes);
            DocumentImpl document = new DocumentImpl(url, docText, null);
            return this.putDocInStore(url, document);
        }
        else{
            DocumentImpl document = new DocumentImpl(url, docBytes);
            return this.putDocInStore(url, document);
        }
    }

    private int putDocInStore(URI url, Document newDoc){
        //Make sure there is room for the new doc
        this.makeRoomForNewDoc(url, newDoc);
        //Put the new doc in the store
        //This method will either return a doc that was in memory or a doc that was on disk or null
        Document oldDoc = this.btreeStore.put(url, newDoc);
        //Update the trie
        this.removeDocFromTrie(oldDoc);
        this.removeDocFromMetadataTrie(oldDoc);
        this.addDocToTrie(newDoc);
        //Update the heap
        if (uriSet.contains(url)){
            this.removeDocFromHeap(oldDoc);
        }
        newDoc.setLastUseTime(System.nanoTime());
        this.heap.insert(new URIObject(newDoc.getKey()));
        //Update storage
        if (uriSet.contains(url)){
            this.decreaseStorage(oldDoc);
        }
        this.increaseStorage(newDoc);
        //Add uri to uriSet
        this.uriSet.add(url);
        //Add command to commandStack
        this.addPutToCommandStack(url, oldDoc, newDoc);
        //Return old doc's hashcode
        if (oldDoc != null) {return oldDoc.hashCode();}
        else {return 0;}
    }

    private void addPutToCommandStack(URI url, Document oldDoc, Document newDoc){
        Consumer<URI> undo = uri -> {
            this.removeDocFromTrie(newDoc);
            this.removeDocFromMetadataTrie(newDoc);
            if (uriSet.contains(url)){
                this.removeDocFromHeap(newDoc);
                this.decreaseStorage(newDoc);
                uriSet.remove(url);
            }
            if (oldDoc != null){
                this.makeRoomForNewDoc(url, oldDoc);
            }
            this.btreeStore.put(url, oldDoc);
            if (oldDoc != null){
                this.addDocToTrie(oldDoc);
                this.addDocToMetadataTrie(oldDoc);
                oldDoc.setLastUseTime(System.nanoTime());
                this.heap.insert(new URIObject(url));
                this.increaseStorage(oldDoc);
                uriSet.add(url);
            }
        };
        GenericCommand<URI> command = new GenericCommand<>(url, undo);
        this.commandStack.push(command);
    }

    private void makeRoomForNewDoc(URI url, Document newDoc){
        int newDocBytes = newDoc.getDocumentTxt() != null ? newDoc.getDocumentTxt().getBytes().length : newDoc.getDocumentBinaryData().length;
        if (newDocBytes > this.maxDocBytes){
            throw new IllegalArgumentException("can't add this doc to the store because it's data is too big");
        }
        //If we are at maxDocCount and there is not currently a doc in memory with this url, then...
        if (this.docCount == this.maxDocCount && !uriSet.contains(url)){
            //Remove URIObject from heap
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                //Move the doc to disk
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //Decrease storage
            this.decreaseStorage(docToMoveToDisk);
            //Remove uri from uriSet
            this.uriSet.remove(uriToMoveToDisk);
        }
        while (this.docBytes + newDocBytes > this.maxDocBytes){
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            this.decreaseStorage(docToMoveToDisk);
            this.uriSet.remove(uriToMoveToDisk);
        }
    }

    private void removeDocFromTrie(Document document){
        if (document == null){
            return;
        }
        Set<String> wordSet = document.getWords();
        for (String word : wordSet){
            this.trie.delete(word, document.getKey());
        }
    }

    private void addDocToTrie(Document document){
        if (document == null){
            return;
        }
        Set<String> wordSet = document.getWords();
        for (String word : wordSet){
            this.trie.put(word, document.getKey());
        }
    }

    private void removeDocFromMetadataTrie(Document doc){
        if (doc == null){
            return;
        }
        HashMap<String, String> metadataMap = doc.getMetadata();
        for (Map.Entry<String, String> entry : metadataMap.entrySet()){
            String metadataString = entry.getKey() + "=" + entry.getValue();
            this.metadataTrie.delete(metadataString, doc.getKey());
        }
    }

    private void addDocToMetadataTrie(Document doc){
        if (doc == null){
            return;
        }
        HashMap<String, String> metadataMap = doc.getMetadata();
        for (Map.Entry<String, String> entry : metadataMap.entrySet()){
            String metadataString = entry.getKey() + "=" + entry.getValue();
            this.metadataTrie.put(metadataString, doc.getKey());
        }
    }

    private void removeDocFromHeap(Document doc){
        if (doc == null){
            return;
        }
        doc.setLastUseTime(Long.MIN_VALUE);
        URIObject uriObject = new URIObject(doc.getKey());
        this.heap.reHeapify(uriObject);
        if (this.heap.peek().equals(uriObject)){
            this.heap.remove();
        }
        else{
            throw new IllegalArgumentException("URIObject to delete was not moved to the top of the heap");
        }
    }

    private void decreaseStorage(Document doc){
        if (doc == null){
            return;
        }
        this.docCount--;
        if (doc.getDocumentTxt() != null){
            this.docBytes -= doc.getDocumentTxt().getBytes().length;
        }
        else{
            this.docBytes -= doc.getDocumentBinaryData().length;
        }
    }

    private void increaseStorage(Document doc){
        if (doc == null){
            return;
        }
        this.docCount++;
        if (doc.getDocumentTxt() != null){
            this.docBytes += doc.getDocumentTxt().getBytes().length;
        }
        else{
            this.docBytes += doc.getDocumentBinaryData().length;
        }
    }

    /**
     * @param url the unique identifier of the document to get
     * @return the given document
     */
    @Override
    public Document get(URI url) throws IOException {
        Document doc = this.btreeStore.get(url);
        if (doc == null){
            return null;
        }
        //If this doc was just deserialized from disk, then add it to the store, heap, and uriSet and update storage.
        if (!this.uriSet.contains(doc.getKey())){
            this.makeRoomForDeserializedDoc(doc);
            this.btreeStore.put(doc.getKey(), doc);
            doc.setLastUseTime(System.nanoTime());
            this.heap.insert(new URIObject(doc.getKey()));
            this.uriSet.add(doc.getKey());
            this.increaseStorage(doc);
        }
        else{
            doc.setLastUseTime(System.nanoTime());
            this.heap.reHeapify(new URIObject(doc.getKey()));
        }
        return doc;
    }

    /**
     * @param url the unique identifier of the document to delete
     * @return true if the document is deleted, false if no document exists with that URI
     */
    @Override
    public boolean delete(URI url) {
        //If the doc is on disk, then a call to btree.get() will automatically delete it from disk.
        Document doc = this.btreeStore.get(url);
        if (doc == null){
            return false;
        }
        if (this.uriSet.contains(url)){
            this.removeDocFromHeap(doc);
            this.btreeStore.put(url, null);
            this.decreaseStorage(doc);
            this.uriSet.remove(url);
        }
        //Even if the doc was on disk, remove it from the trie.
        this.removeDocFromTrie(doc);
        this.removeDocFromMetadataTrie(doc);
        this.addDeleteToCommandStack(doc);
        return true;
    }

    private void addDeleteToCommandStack(Document doc){
        Consumer<URI> undo = uri -> {
            this.makeRoomForDeserializedDoc(doc);
            this.btreeStore.put(doc.getKey(), doc);
            this.addDocToTrie(doc);
            this.addDocToMetadataTrie(doc);
            doc.setLastUseTime(System.nanoTime());
            this.heap.insert(new URIObject(doc.getKey()));
            uriSet.add(doc.getKey());
            this.increaseStorage(doc);
        };
        GenericCommand<URI> command = new GenericCommand<>(doc.getKey(), undo);
        this.commandStack.push(command);
    }

    /**
     * undo the last put or delete command
     *
     * @throws IllegalStateException if there are no actions to be undone, i.e. the command stack is empty
     */
    @Override
    public void undo() throws IllegalStateException {
        if (this.commandStack.size() == 0){
            throw new IllegalStateException("command stack is empty");
        }
        Undoable undoable = this.commandStack.pop();
        if (undoable instanceof GenericCommand<?>){
            GenericCommand<URI> command = (GenericCommand<URI>) undoable;
            command.undo();
        }
        else{
            CommandSet<URI> commandSet = (CommandSet<URI>) undoable;
            commandSet.undo();
        }
    }

    /**
     * undo the last put or delete that was done with the given URI as its key
     *
     * @param url
     * @throws IllegalStateException if there are no actions on the command stack for the given URI
     */
    @Override
    public void undo(URI url) throws IllegalStateException {
        Stack<Undoable> tempStack = new StackImpl<>();
        boolean urlFound = false;
        while (this.commandStack.size() != 0 && !urlFound){
            Undoable undoable = this.commandStack.pop();
            if (undoable instanceof GenericCommand<?>){
                GenericCommand<URI> command = (GenericCommand<URI>) undoable;
                if (command.getTarget().equals(url)){
                    urlFound = true;
                    command.undo();
                }
                else{tempStack.push(command);}
            }
            else{
                CommandSet<URI> commandSet = (CommandSet<URI>) undoable;
                if (commandSet.containsTarget(url)){
                    urlFound = true;
                    commandSet.undo(url);
                }
                tempStack.push(commandSet);
            }
        }
        while (tempStack.size() != 0){
            this.commandStack.push(tempStack.pop());
        }
        if (!urlFound){
            throw new IllegalStateException("no actions found on command stack for the given uri");
        }
    }

    /**
     * Retrieve all documents whose text contains the given keyword.
     * Documents are returned in sorted, descending order, sorted by the number of times the keyword appears in the document.
     * Search is CASE SENSITIVE.
     *
     * @param keyword
     * @return a List of the matches. If there are no matches, return an empty list.
     */
    @Override
    public List<Document> search(String keyword) throws IOException {
        List<Document> result = new ArrayList<>();
        Comparator<URI> comparator = (uri1, uri2) -> {
            try{
                if (this.get(uri1).wordCount(keyword) > this.get(uri2).wordCount(keyword)) {return -1;}
                else if (this.get(uri1).wordCount(keyword) < this.get(uri2).wordCount(keyword)) {return 1;}
                else {return 0;}
            } catch (IOException e){
                throw new RuntimeException(e);
            }
        };
        List<URI> uris = this.trie.getSorted(keyword, comparator);
        if (uris.isEmpty()) {return result;}
        for(URI uri : uris){
            result.add(this.btreeStore.get(uri));
        }
        long lastUseTime = System.nanoTime();
        for (Document doc : result){
            if (uriSet.contains(doc.getKey())){
                doc.setLastUseTime(lastUseTime);
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(lastUseTime);
                this.heap.insert(new URIObject(doc.getKey()));
                this.uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
        }
        return result;
    }

    /**
     * Retrieve all documents containing a word that starts with the given prefix
     * Documents are returned in sorted, descending order, sorted by the number of times the prefix appears in the document.
     * Search is CASE SENSITIVE.
     *
     * @param keywordPrefix
     * @return a List of the matches. If there are no matches, return an empty list.
     */
    @Override
    public List<Document> searchByPrefix(String keywordPrefix) throws IOException {
        List<Document> result = new ArrayList<>();
        Comparator<URI> comparator = (uri1, uri2) -> {
            Document doc1;
            Document doc2;
            try{
                doc1 = this.get(uri1);
                doc2 = this.get(uri2);
            } catch (IOException e){
                throw new RuntimeException(e);
            }
            int doc1Count = 0;
            Set<String> doc1Words = doc1.getWords();
            for (String word : doc1Words){
                if (word.startsWith(keywordPrefix)) {doc1Count += doc1.wordCount(word);}
            }
            int doc2Count = 0;
            Set<String> doc2Words = doc2.getWords();
            for (String word : doc2Words){
                if (word.startsWith(keywordPrefix)) {doc2Count += doc2.wordCount(word);}
            }
            if (doc1Count > doc2Count){return -1;}
            else if (doc1Count < doc2Count){return 1;}
            else{return 0;}
        };
        List<URI> uris = this.trie.getAllWithPrefixSorted(keywordPrefix, comparator);
        if (uris.isEmpty()) {return result;}
        for(URI uri : uris){
            result.add(this.btreeStore.get(uri));
        }
        long lastUseTime = System.nanoTime();
        for (Document doc : result){
            if (uriSet.contains(doc.getKey())){
                doc.setLastUseTime(lastUseTime);
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(lastUseTime);
                this.heap.insert(new URIObject(doc.getKey()));
                this.uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
        }
        return result;
    }

    /**
     * Completely remove any trace of any document which contains the given keyword
     * Search is CASE SENSITIVE.
     *
     * @param keyword
     * @return a Set of URIs of the documents that were deleted.
     */
    @Override
    public Set<URI> deleteAll(String keyword) {
        Set<URI> uris = this.trie.deleteAll(keyword);
        CommandSet<URI> commandSet = new CommandSet<>();
        for (URI uri : uris){
            this.multiDelete(uri, commandSet);
        }
        this.commandStack.push(commandSet);
        return uris;
    }

    private void multiDelete(URI url, CommandSet<URI> commandSet) {
        //If the doc is on disk, then a call to btree.get() will automatically delete it from disk.
        Document doc = this.btreeStore.get(url);
        if (this.uriSet.contains(url)){
            this.removeDocFromHeap(doc);
            this.btreeStore.put(url, null);
            this.decreaseStorage(doc);
            this.uriSet.remove(url);
        }
        //Even if the doc was on disk, remove it from the trie.
        this.removeDocFromTrie(doc);
        this.removeDocFromMetadataTrie(doc);
        this.addCommandToCommandSet(doc, commandSet);
    }

    private void addCommandToCommandSet(Document doc, CommandSet<URI> commandSet){
        Consumer<URI> undo = uri -> {
            this.makeRoomForDeserializedDoc(doc);
            this.btreeStore.put(doc.getKey(), doc);
            this.addDocToTrie(doc);
            this.addDocToMetadataTrie(doc);
            doc.setLastUseTime(System.nanoTime());
            this.heap.insert(new URIObject(doc.getKey()));
            uriSet.add(doc.getKey());
            this.increaseStorage(doc);
        };
        GenericCommand<URI> command = new GenericCommand<>(doc.getKey(), undo);
        commandSet.addCommand(command);
    }

    /**
     * Completely remove any trace of any document which contains a word that has the given prefix
     * Search is CASE SENSITIVE.
     *
     * @param keywordPrefix
     * @return a Set of URIs of the documents that were deleted.
     */
    @Override
    public Set<URI> deleteAllWithPrefix(String keywordPrefix) {
        Set<URI> uris = this.trie.deleteAllWithPrefix(keywordPrefix);
        CommandSet<URI> commandSet = new CommandSet<>();
        for (URI uri : uris){
            this.multiDelete(uri, commandSet);
        }
        this.commandStack.push(commandSet);
        return uris;
    }

    /**
     * @param keysValues metadata key-value pairs to search for
     * @return a List of all documents whose metadata contains ALL OF the given values for the given keys. If no documents contain all the given key-value pairs, return an empty list.
     */
    @Override
    public List<Document> searchByMetadata(Map<String, String> keysValues) throws IOException {
        List<Document> result = new ArrayList<>();
        Set<URI> uris = new HashSet<>();
        boolean firstEntry = true;
        for (Map.Entry<String, String> entry : keysValues.entrySet()){
            String metadataString = entry.getKey() + "=" + entry.getValue();
            if (firstEntry){
                uris = this.metadataTrie.get(metadataString);
                firstEntry = false;
            }
            else{
                Set<URI> otherURISet = this.metadataTrie.get(metadataString);
                for (URI uri : uris){
                    if (!otherURISet.contains(uri)){
                        uris.remove(uri);
                    }
                }
            }
        }
        if (uris.isEmpty()) {return result;}
        for(URI uri : uris){
            result.add(this.btreeStore.get(uri));
        }
        long lastUseTime = System.nanoTime();
        for (Document doc : result){
            if (this.uriSet.contains(doc.getKey())){
                doc.setLastUseTime(lastUseTime);
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(lastUseTime);
                this.heap.insert(new URIObject(doc.getKey()));
                this.uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
        }
        return result;
    }

    /**
     * Retrieve all documents whose text contains the given keyword AND which has the given key-value pairs in its metadata
     * Documents are returned in sorted, descending order, sorted by the number of times the keyword appears in the document.
     * Search is CASE SENSITIVE.
     *
     * @param keyword
     * @param keysValues
     * @return a List of the matches. If there are no matches, return an empty list.
     */
    @Override
    public List<Document> searchByKeywordAndMetadata(String keyword, Map<String, String> keysValues) throws IOException {
        List<Document> result = new ArrayList<>();
        Set<URI> urisWithKeyword = this.trie.get(keyword);
        Set<URI> urisWithMetadata = this.privateSearchByMetadata(keysValues);
        Set<URI> urisToBeRemoved = new HashSet<>();
        for (URI uri : urisWithKeyword){
            if (!urisWithMetadata.contains(uri)){
                urisToBeRemoved.add(uri);
            }
        }
        for (URI uri : urisToBeRemoved){
            urisWithKeyword.remove(uri);
        }
        if (urisWithKeyword.isEmpty()) {return result;}
        for(URI uri : urisWithKeyword){
            result.add(this.btreeStore.get(uri));
        }
        Comparator<Document> comparator = (doc1, doc2) -> {
            if (doc1.wordCount(keyword) > doc2.wordCount(keyword)) {return -1;}
            else if (doc1.wordCount(keyword) < doc2.wordCount(keyword)) {return 1;}
            else {return 0;}
        };
        result.sort(comparator);
        long lastUseTime = System.nanoTime();
        for (Document doc : result){
            if (uriSet.contains(doc.getKey())){
                doc.setLastUseTime(lastUseTime);
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(lastUseTime);
                this.heap.insert(new URIObject(doc.getKey()));
                this.uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
        }
        return result;
    }

    /**
     * Retrieve all documents that contain text which starts with the given prefix AND which has the given key-value pairs in its metadata
     * Documents are returned in sorted, descending order, sorted by the number of times the prefix appears in the document.
     * Search is CASE SENSITIVE.
     *
     * @param keywordPrefix
     * @param keysValues
     * @return a List of the matches. If there are no matches, return an empty list.
     */
    @Override
    public List<Document> searchByPrefixAndMetadata(String keywordPrefix, Map<String, String> keysValues) throws IOException {
        List<Document> result = new ArrayList<>();
        List<URI> urisWithKeyword = this.privateSearchByPrefix(keywordPrefix);
        Set<URI> urisWithMetadata = this.privateSearchByMetadata(keysValues);
        Set<URI> urisToBeRemoved = new HashSet<>();
        for (URI uri : urisWithKeyword){
            if (!urisWithMetadata.contains(uri)){
                urisToBeRemoved.add(uri);
            }
        }
        for (URI uri : urisToBeRemoved){
            urisWithKeyword.remove(uri);
        }
        if (urisWithKeyword.isEmpty()) {return result;}
        for(URI uri : urisWithKeyword){
            result.add(this.btreeStore.get(uri));
        }
        long lastUseTime = System.nanoTime();
        for (Document doc : result){
            if (uriSet.contains(doc.getKey())){
                doc.setLastUseTime(lastUseTime);
                this.heap.reHeapify(new URIObject(doc.getKey()));
            }
            else{
                this.makeRoomForDeserializedDoc(doc);
                this.btreeStore.put(doc.getKey(), doc);
                doc.setLastUseTime(lastUseTime);
                this.heap.insert(new URIObject(doc.getKey()));
                this.uriSet.add(doc.getKey());
                this.increaseStorage(doc);
            }
        }
        return result;
    }

    private List<URI> privateSearchByPrefix(String keywordPrefix){
        Comparator<URI> comparator = (uri1, uri2) -> {
            Document doc1 = this.btreeStore.get(uri1);
            if (!this.uriSet.contains(uri1)){
                this.btreeStore.put(uri1, doc1);
            }
            Document doc2 = this.btreeStore.get(uri2);
            if (!this.uriSet.contains(uri2)){
                this.btreeStore.put(uri2, doc2);
            }
            int doc1Count = 0;
            Set<String> doc1Words = doc1.getWords();
            for (String word : doc1Words){
                if (word.startsWith(keywordPrefix)) {doc1Count += doc1.wordCount(word);}
            }
            int doc2Count = 0;
            Set<String> doc2Words = doc2.getWords();
            for (String word : doc2Words){
                if (word.startsWith(keywordPrefix)) {doc2Count += doc2.wordCount(word);}
            }
            if (!this.uriSet.contains(uri1)){
                try {this.btreeStore.moveToDisk(uri1);}
                catch (IOException e) {throw new RuntimeException(e);}
            }
            if (!this.uriSet.contains(uri2)){
                try {this.btreeStore.moveToDisk(uri2);}
                catch (IOException e) {throw new RuntimeException(e);}
            }
            if (doc1Count > doc2Count){return -1;}
            else if (doc1Count < doc2Count){return 1;}
            else{return 0;}
        };
        List<URI> uris = this.trie.getAllWithPrefixSorted(keywordPrefix, comparator);
        return uris;
    }

    /**
     * Completely remove any trace of any document which has the given key-value pairs in its metadata
     * Search is CASE SENSITIVE.
     *
     * @param keysValues
     * @return a Set of URIs of the documents that were deleted.
     */
    @Override
    public Set<URI> deleteAllWithMetadata(Map<String, String> keysValues) throws IOException {
        Set<URI> uris = this.privateSearchByMetadata(keysValues);
        CommandSet<URI> commandSet = new CommandSet<>();
        for (URI uri : uris){
            this.multiDelete(uri, commandSet);
        }
        this.commandStack.push(commandSet);
        return uris;
    }

    private Set<URI> privateSearchByMetadata(Map<String, String> keysValues){
        Set<URI> uris = new HashSet<>();
        boolean firstEntry = true;
        for (Map.Entry<String, String> entry : keysValues.entrySet()){
            String metadataString = entry.getKey() + "=" + entry.getValue();
            if (firstEntry){
                uris = this.metadataTrie.get(metadataString);
                firstEntry = false;
            }
            else{
                Set<URI> otherURISet = this.metadataTrie.get(metadataString);
                for (URI uri : uris){
                    if (!otherURISet.contains(uri)){
                        uris.remove(uri);
                    }
                }
            }
        }
        return uris;
    }

    /**
     * Completely remove any trace of any document which contains the given keyword AND which has the given key-value pairs in its metadata
     * Search is CASE SENSITIVE.
     *
     * @param keyword
     * @param keysValues
     * @return a Set of URIs of the documents that were deleted.
     */
    @Override
    public Set<URI> deleteAllWithKeywordAndMetadata(String keyword, Map<String, String> keysValues) throws IOException {
        Set<URI> urisWithKeyword = this.trie.get(keyword);
        Set<URI> urisWithMetadata = this.privateSearchByMetadata(keysValues);
        Set<URI> urisToBeRemoved = new HashSet<>();
        for (URI uri : urisWithKeyword){
            if (!urisWithMetadata.contains(uri)){
                urisToBeRemoved.add(uri);
            }
        }
        for (URI uri : urisToBeRemoved){
            urisWithKeyword.remove(uri);
        }
        if (urisWithKeyword.isEmpty()) {return urisWithKeyword;}
        CommandSet<URI> commandSet = new CommandSet<>();
        for (URI uri : urisWithKeyword){
            this.multiDelete(uri, commandSet);
        }
        this.commandStack.push(commandSet);
        return urisWithKeyword;
    }

    /**
     * Completely remove any trace of any document which contains a word that has the given prefix AND which has the given key-value pairs in its metadata
     * Search is CASE SENSITIVE.
     *
     * @param keywordPrefix
     * @param keysValues
     * @return a Set of URIs of the documents that were deleted.
     */
    @Override
    public Set<URI> deleteAllWithPrefixAndMetadata(String keywordPrefix, Map<String, String> keysValues) throws IOException {
        List<URI> urisWithKeyword = this.privateSearchByPrefix(keywordPrefix);
        Set<URI> urisWithMetadata = this.privateSearchByMetadata(keysValues);
        Set<URI> urisToBeRemoved = new HashSet<>();
        for (URI uri : urisWithKeyword){
            if (!urisWithMetadata.contains(uri)){
                urisToBeRemoved.add(uri);
            }
        }
        for (URI uri : urisToBeRemoved){
            urisWithKeyword.remove(uri);
        }
        Set<URI> result = new HashSet<>(urisWithKeyword);
        if (result.isEmpty()) {return result;}
        CommandSet<URI> commandSet = new CommandSet<>();
        for (URI uri : result){
            this.multiDelete(uri, commandSet);
        }
        this.commandStack.push(commandSet);
        return result;
    }

    /**
     * set maximum number of documents that may be stored
     *
     * @param limit
     * @throws IllegalArgumentException if limit < 1
     */
    @Override
    public void setMaxDocumentCount(int limit) {
        if (limit < 1){
            throw new IllegalArgumentException("limit must be >= 1");
        }
        this.maxDocCount = limit;
        while (this.docCount > this.maxDocCount){
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            this.decreaseStorage(docToMoveToDisk);
            this.uriSet.remove(uriToMoveToDisk);
        }
    }

    /**
     * set maximum number of bytes of memory that may be used by all the documents in memory combined
     *
     * @param limit
     * @throws IllegalArgumentException if limit < 1
     */
    @Override
    public void setMaxDocumentBytes(int limit) {
        if (limit < 1){
            throw new IllegalArgumentException("limit must be >= 1");
        }
        this.maxDocBytes = limit;
        while (this.docBytes > this.maxDocBytes){
            URIObject uriObject = this.heap.remove();
            URI uriToMoveToDisk = uriObject.uri;
            Document docToMoveToDisk = this.btreeStore.get(uriToMoveToDisk);
            try{
                this.btreeStore.moveToDisk(uriToMoveToDisk);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            this.decreaseStorage(docToMoveToDisk);
            this.uriSet.remove(uriToMoveToDisk);
        }
    }
}
