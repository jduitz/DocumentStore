package edu.yu.cs.com1320.project.stage6.impl;

import edu.yu.cs.com1320.project.stage6.Document;

import java.net.URI;
import java.util.*;

public class DocumentImpl implements Document {
    private URI uri;
    private String txt;
    private byte[] binaryData;
    private HashMap<String, String> metaData = new HashMap<>();
    private HashMap<String, Integer> wordMap = new HashMap<>();
    private long lastUseTime;

    public DocumentImpl(URI uri, String txt, Map<String, Integer> wordMap){
        if ((uri == null || uri.toString().isBlank()) || (txt == null || txt.isBlank())){
            throw new IllegalArgumentException("uri or text is null/blank");
        }
        this.uri = uri;
        this.txt = txt;
        if (wordMap != null){
            this.setWordMap((HashMap<String, Integer>) wordMap);
        }
        else{
            this.createWordMap();
        }
    }

    private void createWordMap(){
        Set<String> wordSet = new HashSet<>();
        String contents = this.getDocumentTxt();
        String cleanedContents = contents.replaceAll("[\\p{Punct}]", "");
        String[] words = cleanedContents.split("\\s+");
        for (String word : words){
            if (wordSet.add(word)){
                this.wordMap.put(word, 1);
            }
            else{
                this.wordMap.put(word, this.wordMap.get(word)+1);
            }
        }
    }

    public DocumentImpl(URI uri, byte[] binaryData){
        if ((uri == null || uri.toString().isBlank()) || (binaryData == null || binaryData.length == 0)){
            throw new IllegalArgumentException("uri or binaryData is null/blank");
        }
        this.uri = uri;
        this.binaryData = binaryData;
    }

    /**
     * @param key   key of document metadata to store a value for
     * @param value value to store
     * @return old value, or null if there was no old value
     * @throws IllegalArgumentException if the key is null or blank
     */
    @Override
    public String setMetadataValue(String key, String value) {
        if (key == null || key.isBlank()){
            throw new IllegalArgumentException("key is null/blank");
        }
        return this.metaData.put(key, value);
    }

    /**
     * @param key metadata key whose value we want to retrieve
     * @return corresponding value, or null if there is no such key
     * @throws IllegalArgumentException if the key is null or blank
     */
    @Override
    public String getMetadataValue(String key) {
        if (key == null || key.isBlank()){
            throw new IllegalArgumentException("key is null/blank");
        }
        return this.metaData.get(key);
    }

    /**
     * @return a COPY of the metadata saved in this document
     */
    @Override
    public HashMap<String, String> getMetadata() {
        HashMap<String, String> result = new HashMap<>();
        Set<String> keys = this.metaData.keySet();
        for (String key : keys){
            String value = this.metaData.get(key);
            result.put(key, value);
        }
        return result;
    }

    @Override
    public void setMetadata(HashMap<String, String> metadata) {
        if (metadata == null){
            this.metaData = new HashMap<>();
        }
        else{
            this.metaData = metadata;
        }
    }

    /**
     * @return content of text document
     */
    @Override
    public String getDocumentTxt() {
        return this.txt;
    }

    /**
     * @return content of binary data document
     */
    @Override
    public byte[] getDocumentBinaryData() {
        return this.binaryData;
    }

    /**
     * @return URI which uniquely identifies this document
     */
    @Override
    public URI getKey() {
        return this.uri;
    }

    /**
     * how many times does the given word appear in the document?
     *
     * @param word
     * @return the number of times the given words appears in the document. If it's a binary document, return 0.
     */
    @Override
    public int wordCount(String word) {
        if (this.txt == null){
            return 0;
        }
        return this.wordMap.get(word) == null ? 0 : this.wordMap.get(word);
    }

    /**
     * @return all the words that appear in the document
     */
    @Override
    public Set<String> getWords() {
        Set<String> result = new HashSet<>();
        if (this.getDocumentTxt() == null){
            return result;
        }
        String contents = this.getDocumentTxt();
        String cleanedContents = contents.replaceAll("[\\p{Punct}]", "");
        String[] words = cleanedContents.split("\\s+");
        for (String word : words){
            result.add(word);
        }
        return result;
    }

    /**
     * return the last time this document was used, via put/get or via a search result
     * (for stage 4 of project)
     */
    @Override
    public long getLastUseTime() {
        return this.lastUseTime;
    }

    @Override
    public void setLastUseTime(long timeInNanoseconds) {
        this.lastUseTime = timeInNanoseconds;
    }

    /**
     * @return a copy of the word to count map so it can be serialized
     */
    @Override
    public HashMap<String, Integer> getWordMap() {
        HashMap<String, Integer> result = new HashMap<>();
        Set<String> keys = this.wordMap.keySet();
        for (String key : keys){
            Integer value = this.wordMap.get(key);
            result.put(key, value);
        }
        return result;
    }

    /**
     * This must set the word to count map during deserialization
     *
     * @param wordMap
     */
    @Override
    public void setWordMap(HashMap<String, Integer> wordMap) {
        this.wordMap = wordMap;
    }

    @Override
    public int hashCode(){
        int result = this.uri.hashCode();
        result = 31 * result + (this.txt != null ? this.txt.hashCode() : 0);
        result = 31 * result + Arrays.hashCode(binaryData);
        return Math.abs(result);
    }

    @Override
    public boolean equals(Object obj){
        if (!(obj instanceof Document)){
            return false;
        }
        else{
            Document other = (Document) obj;
            if (this.hashCode() == other.hashCode()){
                return true;
            }
            else{
                return false;
            }
        }
    }

    @Override
    public int compareTo(Document o) {
        if (o == null){
            throw new NullPointerException();
        }
        if (this.getLastUseTime() > o.getLastUseTime()){
            return 1;
        }
        else if (this.getLastUseTime() < o.getLastUseTime()){
            return -1;
        }
        else{
            return 0;
        }
    }
}
