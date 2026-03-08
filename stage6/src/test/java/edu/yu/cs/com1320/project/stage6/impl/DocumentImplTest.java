package edu.yu.cs.com1320.project.stage6.impl;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

public class DocumentImplTest {
    @Test
    public void TextConstructorWithNullURI(){
        assertThrows(IllegalArgumentException.class, () -> {
            new DocumentImpl(null, "Hello", null);
        });
    }

    @Test
    public void TextConstructorWithBlankURI() throws URISyntaxException{
        URI uri = new URI("");
        assertThrows(IllegalArgumentException.class, () -> {
            new DocumentImpl(uri, "Hello", null);
        });
    }

    @Test
    public void TextConstructorWithNullText() throws URISyntaxException{
        URI uri = new URI("https://example");
        String nullString = null;
        assertThrows(IllegalArgumentException.class, () -> {
            new DocumentImpl(uri, nullString, null);
        });
    }

    @Test
    public void ByteConstructorWithNullURI(){
        byte[] data = {66,67,68};
        assertThrows(IllegalArgumentException.class, () -> {
            new DocumentImpl(null, data);
        });
    }

    @Test
    public void ByteConstructorWithNullBytes() throws URISyntaxException{
        URI uri = new URI("https://example");
        byte[] nullBytes = null;
        assertThrows(IllegalArgumentException.class, () -> {
            new DocumentImpl(uri, nullBytes);
        });
    }

    @Test
    public void getKeyTest() throws URISyntaxException{
        URI uri = new URI("https://example");
        DocumentImpl doc = new DocumentImpl(uri, "My Doc", null);
        assertEquals(uri, doc.getKey(), "should return this document's uri");
    }

    @Test
    public void getDocumentBinaryDataTest() throws URISyntaxException{
        URI uri = new URI("https://example");
        byte[] data = {66,67,68};
        DocumentImpl doc = new DocumentImpl(uri, data);
        assertEquals(data, doc.getDocumentBinaryData(), "should return this document's binary data");
    }

    @Test
    public void getDocumentTxtTest() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertEquals(data, doc.getDocumentTxt(), "should return this document's text");
    }

    @Test
    public void setMetadataValueWithNullKey() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertThrows(IllegalArgumentException.class, () -> {
            doc.setMetadataValue(null, "value");
        });
    }

    @Test
    public void setMetadataValueReturnsNull() throws URISyntaxException {
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertNull(doc.setMetadataValue("key", "value"), "should return null");
    }

    @Test
    public void setMetadataValueReturnsValue1() throws URISyntaxException {
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        doc.setMetadataValue("key", "value1");
        assertEquals("value1", doc.setMetadataValue("key", "value2"), "should value1");
    }

    @Test
    public void getMetadataValueWithNullKey() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertThrows(IllegalArgumentException.class, () -> {
            doc.getMetadataValue(null);
        });
    }

    @Test
    public void getMetadataValueWithNonexistantKey() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        doc.setMetadataValue("key", "value1");
        assertNull(doc.getMetadataValue("myKey"), "should return null");
    }

    @Test
    public void getMetadataValueReturnsValue1() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        doc.setMetadataValue("key", "value1");
        assertEquals("value1", doc.getMetadataValue("key"), "should return value1");
    }

    @Test
    public void getMetadataTestForKeys() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        doc.setMetadataValue("key1", "value1");
        doc.setMetadataValue("key2", "value2");
        doc.setMetadataValue("key3", "value3");
        Set<String> keySetOne = doc.getMetadata().keySet();

        HashMap<String, String> myTable = new HashMap<>();
        myTable.put("key1", "value1");
        myTable.put("key2", "value2");
        myTable.put("key3", "value3");
        Set<String> keySetTwo = myTable.keySet();

        assertEquals(keySetOne, keySetTwo, "keySets should be equal");
    }

    @Test
    public void getMetadataTestForValues() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        doc.setMetadataValue("key1", "value1");
        doc.setMetadataValue("key2", "value2");
        doc.setMetadataValue("key3", "value3");
        Collection<String> valueCollectionOne = doc.getMetadata().values();
        List<String> valueListOne = new ArrayList<>();
        for (String value : valueCollectionOne){
            valueListOne.add(value);
        }

        HashMap<String, String> myTable = new HashMap<>();
        myTable.put("key1", "value1");
        myTable.put("key2", "value2");
        myTable.put("key3", "value3");
        Collection<String> valueCollectionTwo = myTable.values();
        List<String> valueListTwo = new ArrayList<>();
        for (String value : valueCollectionTwo){
            valueListTwo.add(value);
        }

        assertEquals(valueListOne, valueListTwo, "valueLists should be equal");
    }

    @Test
    public void equalDocsTrue() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc1 = new DocumentImpl(uri, data, null);
        DocumentImpl doc2 = new DocumentImpl(uri, data, null);
        assertTrue(doc1.equals(doc2));
    }

    @Test
    public void equalDocsFalse() throws URISyntaxException{
        URI uri = new URI("https://example");
        DocumentImpl doc1 = new DocumentImpl(uri, "hello", null);
        DocumentImpl doc2 = new DocumentImpl(uri, "hi", null);
        assertFalse(doc1.equals(doc2));
    }

    @Test
    public void wordCountTest() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello";
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertEquals(data, doc.getDocumentTxt(), "should return this document's text");
        assertEquals(1, doc.wordCount("hello"));
        assertEquals(0, doc.wordCount("Hello"));
    }

    @Test
    public void creatingDocWithAPreMadeWordMap() throws URISyntaxException{
        URI uri = new URI("https://example");
        String data = "hello hello how are you";
        HashMap<String, Integer> wordMap = new HashMap<>();
        wordMap.put("hello", 2);
        wordMap.put("how", 1);
        wordMap.put("are", 1);
        wordMap.put("you", 1);
        DocumentImpl doc = new DocumentImpl(uri, data, wordMap);
        assertEquals(data, doc.getDocumentTxt(), "should return this document's text");
        assertEquals(2, doc.wordCount("hello"));
        assertEquals(1, doc.wordCount("how"));
        assertEquals(1, doc.wordCount("are"));
        assertEquals(1, doc.wordCount("you"));
        assertEquals(0, doc.wordCount("Hello"));
    }
}