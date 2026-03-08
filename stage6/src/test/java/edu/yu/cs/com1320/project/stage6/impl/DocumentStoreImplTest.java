package edu.yu.cs.com1320.project.stage6.impl;

import edu.yu.cs.com1320.project.stage6.Document;
import edu.yu.cs.com1320.project.stage6.DocumentStore;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DocumentStoreImplTest {
    @Test
    public void putMethodWithNoPreviousDoc() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        String data = "Hello";
        InputStream inputStream = new ByteArrayInputStream(data.getBytes());
        assertEquals(0, myStore.put(inputStream, uri, DocumentStore.DocumentFormat.TXT), "should return 0");
    }

    @Test
    public void putMethodWithPreviousDoc() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        String data = "Hello";
        InputStream inputStream = new ByteArrayInputStream(data.getBytes());
        String data2 = "Hi";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.TXT);
        assertNotEquals(0, myStore.put(inputStream2, uri, DocumentStore.DocumentFormat.TXT), "should not return 0");
    }

    @Test
    public void putDeleteDocThatDoesNotExist() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        assertEquals(0, myStore.put(null, uri, DocumentStore.DocumentFormat.TXT), "should return 0");
    }

    @Test
    public void putDeleteDocThatExists() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        String data = "Hello";
        InputStream inputStream = new ByteArrayInputStream(data.getBytes());
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.TXT);
        assertNotEquals(0, myStore.put(null, uri, DocumentStore.DocumentFormat.TXT), "should not return 0");
    }

    @Test
    public void putDeleteDocThatWasOnDisk() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(1);

        URI uri1 = new URI("http://www.yu.edu/putDeletesDocOnDisk/doc1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        int doc1HashCode = doc1.hashCode();

        URI uri2 = new URI("http://www.yu.edu/putDeletesDocOnDisk/doc2");
        String data2 = "Hi there";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        assertEquals(doc1HashCode, myStore.put(null, uri1, DocumentStore.DocumentFormat.TXT), "hashcodes should be equal");
    }

    @Test
    public void putWithBadURIOrFormat() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        URI emptyURI = new URI("");
        String data = "Hello";
        InputStream inputStream = new ByteArrayInputStream(data.getBytes());
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.put(inputStream, null, DocumentStore.DocumentFormat.TXT);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.put(inputStream, emptyURI, DocumentStore.DocumentFormat.TXT);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.put(inputStream, emptyURI, null);
        });
    }

    @Test
    public void getDocWithText() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        String data = "Hello";
        InputStream inputStream = new ByteArrayInputStream(data.getBytes());
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.TXT);
        DocumentImpl doc = new DocumentImpl(uri, data, null);
        assertTrue(doc.equals(myStore.get(uri)));
    }

    @Test
    public void getDocWithBinaryData() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc = new DocumentImpl(uri, data);
        assertTrue(doc.equals(myStore.get(uri)));
    }

    @Test
    public void deleteDocThatExists() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        assertTrue(myStore.delete(uri));
    }

    @Test
    public void deleteDocThatDoesNotExist() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        URI newURI = new URI("https://newexample");
        assertFalse(myStore.delete(newURI));
    }

    @Test
    public void setMetaDataURINullOrBlank() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI emptyURI = new URI("");
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.setMetadata(null, "key", "value");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.setMetadata(emptyURI, "key", "value");
        });
    }

    @Test
    public void setMetaDataNoDocAtURI() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        URI newURI = new URI("https://newexample");
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.setMetadata(newURI, "key", "value");
        });
    }

    @Test
    public void setMetaDataKeyNullOrBlank() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.setMetadata(uri, "", "value");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.setMetadata(uri, null, "value");
        });
    }

    @Test
    public void setMetaDataReturnsNull() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        assertNull(myStore.setMetadata(uri, "key", "value"));
    }

    @Test
    public void setMetaDataReturnsPreviousValue() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri, "key", "value1");
        assertEquals("value1", myStore.setMetadata(uri, "key", "value2"));
    }

    @Test
    public void getMetaDataURINullOrBlank() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI emptyURI = new URI("");
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.getMetadata(emptyURI, "key");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.getMetadata(null, "key");
        });
    }

    @Test
    public void getMetaDataNoDocAtURI() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        URI newURI = new URI("https://newexample");
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.getMetadata(newURI, "key");
        });
    }

    @Test
    public void getMetaDataKeyNullOrBlank() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.getMetadata(uri, "");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            myStore.getMetadata(uri, null);
        });
    }

    @Test
    public void getMetaDataReturnsNull() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        assertNull(myStore.getMetadata(uri, "key"));
    }

    @Test
    public void getMetaDataReturnsValue1() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri, "key", "value1");
        assertEquals("value1", myStore.getMetadata(uri, "key"));
    }

    @Test
    public void setMaxDocCountTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("http://www.yu.edu/setMaxDocCount/doc1");
        String data1 = "First doc";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/setMaxDocCount/doc2");
        String data2 = "Second doc";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/setMaxDocCount/doc3");
        String data3 = "Third doc";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        myStore.setMaxDocumentCount(2);

        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
    }

    @Test
    public void getMethodHasToBringDocFromDiskToMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/getmethod/doc1");
        String data1 = "First doc";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/getmethod/doc2");
        String data2 = "Second doc";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/getmethod/doc3");
        String data3 = "Third doc";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
    }

    @Test
    public void setMetadataHasToBringDocFromDiskToMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        myStore.setMaxDocumentCount(2);
        myStore.setMaxDocumentBytes(10);

        URI uri1 = new URI("http://www.yu.edu/setmetadata/doc1");
        String data1 = "hellohello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key", "value1");

        URI uri2 = new URI("http://www.yu.edu/setmetadata/doc2");
        String data2 = "hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/setmetadata/doc3");
        String data3 = "shoes";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals("value1",  myStore.setMetadata(uri1, "key", "value2"));
    }

    @Test
    public void setMaxDocBytesTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl(null);

        URI uri1 = new URI("http://www.yu.edu/setMaxDocBytes/mydoc1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/setMaxDocBytes/mydoc2");
        byte[] data2 = {66, 67, 68, 67, 70};
        InputStream inputStream = new ByteArrayInputStream(data2);
        myStore.put(inputStream, uri2, DocumentStore.DocumentFormat.BINARY);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/setMaxDocBytes/mydoc3");
        String data3 = "hello";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        myStore.setMaxDocumentBytes(9);

        assertEquals(doc3, myStore.get(uri3));
    }

    @Test
    public void undoThrowsException() {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        assertThrows(IllegalStateException.class, () -> {
            myStore.undo();
        });
    }

    @Test
    public void undoPut() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("http://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri);
        assertEquals(doc1, myStore.get(uri));

        byte[] newData = {44, 45, 46};
        InputStream newInputStream = new ByteArrayInputStream(newData);
        myStore.put(newInputStream, uri, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc2 = (DocumentImpl) myStore.get(uri);
        assertEquals(doc2, myStore.get(uri));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri));
    }

    @Test
    public void undoPutThatResultsInDeletingDoc() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("http://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri);
        assertEquals(doc1, myStore.get(uri));

        myStore.undo();
        assertNull(myStore.get(uri));
    }

    @Test
    public void undoURIDeletesDoc() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri1 = new URI("https://example1");
        byte[] data1 = {66, 67, 68};
        InputStream inputStream1 = new ByteArrayInputStream(data1);
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri1);

        assertEquals(doc1, myStore.get(uri1));

        URI uri2 = new URI("https://example2");
        byte[] data2 = {3, 4, 5};
        InputStream inputStream2 = new ByteArrayInputStream(data2);
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        myStore.undo(uri1);

        assertNull(myStore.get(uri1));
    }

    @Test
    public void undoURIThrowsException() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri1 = new URI("https://example1");
        byte[] data1 = {66, 67, 68};
        InputStream inputStream1 = new ByteArrayInputStream(data1);
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri1);
        assertEquals(doc1, myStore.get(uri1));
        myStore.setMetadata(uri1, "key", "value1");

        URI uri2 = new URI("https://example2");

        assertThrows(IllegalStateException.class, () -> {
            myStore.undo(uri2);
        });
    }

    @Test
    public void undoSetMetadata() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);
        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri, "key", "value1");
        myStore.setMetadata(uri, "key", "value2");

        myStore.undo();
        assertEquals("value1", myStore.getMetadata(uri, "key"));
    }

    @Test
    public void undoURIRevertsMetadata() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri1 = new URI("https://example1");
        byte[] data1 = {66, 67, 68};
        InputStream inputStream1 = new ByteArrayInputStream(data1);
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri1);
        assertEquals(doc1, myStore.get(uri1));
        myStore.setMetadata(uri1, "key", "value1");
        myStore.setMetadata(uri1, "key", "value2");
        myStore.setMetadata(uri1, "key", "value3");
        assertEquals("value3", myStore.getMetadata(uri1, "key"));

        URI uri2 = new URI("https://example2");
        byte[] data2 = {3, 4, 5};
        InputStream inputStream2 = new ByteArrayInputStream(data2);
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri2, "apple", "red");
        myStore.setMetadata(uri2, "apple", "green");
        myStore.setMetadata(uri2, "banana", "yellow");

        myStore.undo(uri1);

        assertEquals("value2", myStore.getMetadata(uri1, "key"));
    }

    @Test
    public void undoURIBringsDocBackIntoMemoryAndRevertsMetadata() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        myStore.setMaxDocumentCount(1);

        URI uri1 = new URI("http://www.yu.edu/revertmetadata/mydoc1");
        byte[] data1 = {66, 67, 68};
        InputStream inputStream1 = new ByteArrayInputStream(data1);
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri1);
        assertEquals(doc1, myStore.get(uri1));
        myStore.setMetadata(uri1, "key", "value1");
        myStore.setMetadata(uri1, "key", "value2");
        myStore.setMetadata(uri1, "key", "value3");
        assertEquals("value3", myStore.getMetadata(uri1, "key"));

        URI uri2 = new URI("http://www.yu.edu/revertmetadata/mydoc2");
        byte[] data2 = {3, 4, 5};
        InputStream inputStream2 = new ByteArrayInputStream(data2);
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.BINARY);
        myStore.setMetadata(uri2, "apple", "red");
        myStore.setMetadata(uri2, "apple", "green");
        myStore.setMetadata(uri2, "banana", "yellow");

        myStore.undo(uri1);

        assertEquals("value2", myStore.getMetadata(uri1, "key"));
    }

    @Test
    public void undoDelete() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        URI uri = new URI("https://example");
        byte[] data = {66, 67, 68};
        InputStream inputStream = new ByteArrayInputStream(data);

        myStore.put(inputStream, uri, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc = (DocumentImpl) myStore.get(uri);

        myStore.delete(uri);
        assertNull(myStore.get(uri));

        myStore.undo();
        assertEquals(doc, myStore.get(uri));
    }

    @Test
    public void undoURIPutsDocBackInStore() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        byte[] data1 = {66, 67, 68};
        InputStream inputStream1 = new ByteArrayInputStream(data1);
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc1 = (DocumentImpl) myStore.get(uri1);
        assertEquals(doc1, myStore.get(uri1));

        URI uri2 = new URI("https://example2");
        byte[] data2 = {3, 4, 5};
        InputStream inputStream2 = new ByteArrayInputStream(data2);
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.BINARY);
        DocumentImpl doc2 = (DocumentImpl) myStore.get(uri2);
        assertEquals(doc2, myStore.get(uri2));

        myStore.delete(uri2);
        assertNull(myStore.get(uri2));

        myStore.setMetadata(uri1, "key", "value");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        myStore.undo(uri2);

        assertEquals(doc2, myStore.get(uri2));
    }

    @Test
    public void searchTestMultipleDocs() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Nice to meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        List<Document> listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        List<Document> listTwo = myStore.search("you");
        assertTrue(listTwo.contains(doc1));
        assertTrue(listTwo.contains(doc3));
        assertFalse(listTwo.contains(doc2));
    }

    @Test
    public void searchTestAfterDeletingDoc() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        List<Document> listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        List<Document> listTwo = myStore.search("you");
        assertTrue(listTwo.contains(doc1));

        myStore.delete(uri1);
        listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        listTwo = myStore.search("you");
        assertFalse(listTwo.contains(doc1));
    }

    @Test
    public void searchTestCheckingOrder() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Hello Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        List<Document> list = myStore.search("Hello");
        assertEquals(0, list.indexOf(doc2));
        assertEquals(1, list.indexOf(doc1));
    }

    @Test
    public void searchTestBringsDocBackIntoMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/search/doc1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/search/doc2");
        String data2 = "Hello Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/search/doc3");
        String data3 = "third document";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        List<Document> list = myStore.search("Hello");
        assertEquals(0, list.indexOf(doc2));
        assertEquals(1, list.indexOf(doc1));
    }

    @Test
    public void searchByPrefixTestCheckingOrder() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Too Tool Tooth Toodle hey what's up";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Too Tool Tooth Toodle Too Tool hi i'm Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        List<Document> list = myStore.searchByPrefix("Too");
        assertEquals(0,list.indexOf(doc2));
        assertEquals(1, list.indexOf(doc1));
    }

    @Test
    public void searchByPrefixBringDocBackIntoMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/searchbyprefix/doc1");
        String data1 = "Too Tool Tooth Toodle hey what's up";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/searchbyprefix/doc2");
        String data2 = "Too Tool Tooth Toodle Too Tool hi i'm Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/searchbyprefix/doc3");
        String data3 = "hi";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        List<Document> list = myStore.searchByPrefix("Too");
        assertEquals(0,list.indexOf(doc2));
        assertEquals(1, list.indexOf(doc1));
    }

    @Test
    public void searchByMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hi";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "val");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list = myStore.searchByMetadata(keysValues);

        assertTrue(list.contains(doc1));
        assertFalse(list.contains(doc2));
    }

    @Test
    public void searchByMetadataBringsDocBackIntoMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/searchbymetadata/doc1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("http://www.yu.edu/searchbymetadata/doc2");
        String data2 = "Hi";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "val");

        URI uri3 = new URI("http://www.yu.edu/searchbymetadata/doc3");
        String data3 = "What's up";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list = myStore.searchByMetadata(keysValues);

        assertTrue(list.contains(doc1));
        assertFalse(list.contains(doc2));
        assertFalse(list.contains(doc3));
    }

    @Test
    public void deleteAllTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Nice to meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        List<Document> listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));

        myStore.deleteAll("Hello");

        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
    }

    @Test
    public void deleteAllTestWhereOneOfTheDocsIsOnDisk() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/deleteall/doc1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/deleteall/doc2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/deleteall/doc3");
        String data3 = "Nice to meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        myStore.deleteAll("Hello");

        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        List<Document> listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
    }

    @Test
    public void undoDeleteAllTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Nice to meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        List<Document> listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));

        myStore.deleteAll("Hello");
        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
    }

    @Test
    public void undoDeleteAllTestWhereADocWasDeletedFromDisk() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/deleteallv2/doc1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/deleteallv2/doc2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/deleteallv2/doc3");
        String data3 = "Nice to meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        myStore.deleteAll("Hello");
        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        List<Document> listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));

        myStore.undo();
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
    }

    @Test
    public void undoURIDeleteAllTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Hello my name is David";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        URI uri4 = new URI("https://example4");
        String data4 = "Nice to meet you";
        InputStream inputStream4 = new ByteArrayInputStream(data4.getBytes());
        myStore.put(inputStream4, uri4, DocumentStore.DocumentFormat.TXT);
        Document doc4 = myStore.get(uri4);

        List<Document> listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
        assertTrue(listOne.contains(doc3));

        myStore.deleteAll("Hello");
        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertNull(myStore.get(uri3));
        assertEquals(doc4, myStore.get(uri4));
        listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.undo(uri1);
        assertEquals(doc1, myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertNull(myStore.get(uri3));
        assertEquals(doc4, myStore.get(uri4));
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.undo(uri2);
        assertEquals(doc2, myStore.get(uri2));
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc2));
    }

    @Test
    public void undoURIDeleteAllTestWhereADocWasDeletedFromDisk() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(3);

        URI uri1 = new URI("http://www.yu.edu/deleteallv3/doc1");
        String data1 = "Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/deleteallv3/doc2");
        String data2 = "Hello my name is Jack";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/deleteallv3/doc3");
        String data3 = "Hello my name is David";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        URI uri4 = new URI("http://www.yu.edu/deleteallv3/doc4");
        String data4 = "Nice to meet you";
        InputStream inputStream4 = new ByteArrayInputStream(data4.getBytes());
        myStore.put(inputStream4, uri4, DocumentStore.DocumentFormat.TXT);
        Document doc4 = myStore.get(uri4);

        myStore.deleteAll("Hello");
        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertNull(myStore.get(uri3));
        assertEquals(doc4, myStore.get(uri4));
        List<Document> listOne = myStore.search("Hello");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.undo(uri1);
        assertEquals(doc1, myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertNull(myStore.get(uri3));
        assertEquals(doc4, myStore.get(uri4));
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.undo(uri2);
        assertEquals(doc2, myStore.get(uri2));
        listOne = myStore.search("Hello");
        assertTrue(listOne.contains(doc2));
    }

    @Test
    public void deleteAllByPrefixTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Too Tooth Toodle Tool";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Toop Toom Toor Tood";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Nice too meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        List<Document> listOne = myStore.searchByPrefix("Too");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.deleteAllWithPrefix("Too");

        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        listOne = myStore.searchByPrefix("Too");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));
    }

    @Test
    public void undoDeleteAllByPrefixTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Too Tooth Toodle Tool";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("https://example2");
        String data2 = "Toop Toom Toor Tood";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("https://example3");
        String data3 = "Nice too meet you";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        List<Document> listOne = myStore.searchByPrefix("Too");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.deleteAllWithPrefix("Too");
        assertNull(myStore.get(uri1));
        assertNull(myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        listOne = myStore.searchByPrefix("Too");
        assertFalse(listOne.contains(doc1));
        assertFalse(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        listOne = myStore.searchByPrefix("Too");
        assertTrue(listOne.contains(doc1));
        assertTrue(listOne.contains(doc2));
        assertFalse(listOne.contains(doc3));
    }

    @Test
    public void deleteAllWithMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key", "value");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithMetadata(keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));
    }

    @Test
    public void undoDeleteAllWithMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key", "value");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithMetadata(keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        list = myStore.search("Hello");
        assertTrue(list.contains(doc1));
        assertTrue(list.contains(doc2));
    }

    @Test
    public void searchByKeywordAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello Hello Hello. I'm doing well.";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("https://example3");
        String data3 = "Hello";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);
        myStore.setMetadata(uri3, "key", "val");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list1 = myStore.search("Hello");
        List<Document> list2 = myStore.searchByKeywordAndMetadata("Hello", keysValues);

        assertEquals(1, list1.indexOf(doc1));
        assertEquals(0, list1.indexOf(doc2));
        assertEquals(2, list1.indexOf(doc3));

        assertEquals(1, list2.indexOf(doc1));
        assertEquals(0, list2.indexOf(doc2));
        assertFalse(list2.contains(doc3));
    }

    @Test
    public void searchByKeywordAndMetadataTestBringsDocBackIntoMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/searchbykeywordandmetadata/doc1");
        String data1 = "Hello Hello how are you";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("http://www.yu.edu/searchbykeywordandmetadata/doc2");
        String data2 = "Hello Hello Hello. I'm doing well.";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("http://www.yu.edu/searchbykeywordandmetadata/doc3");
        String data3 = "Hello";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);
        myStore.setMetadata(uri3, "key", "val");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list = myStore.searchByKeywordAndMetadata("Hello", keysValues);

        assertEquals(1, list.indexOf(doc1));
        assertEquals(0, list.indexOf(doc2));
        assertFalse(list.contains(doc3));
    }

    @Test
    public void searchByPrefixAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Too Tool Tooth Toodle";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Tool Tool Tooth Toodle Tool Tool";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("https://example3");
        String data3 = "Tool";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);
        myStore.setMetadata(uri3, "key", "val");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list1 = myStore.searchByPrefix("Too");
        List<Document> list2 = myStore.searchByPrefixAndMetadata("Too", keysValues);

        assertEquals(1, list1.indexOf(doc1));
        assertEquals(0, list1.indexOf(doc2));
        assertEquals(2, list1.indexOf(doc3));

        assertEquals(1, list2.indexOf(doc1));
        assertEquals(0, list2.indexOf(doc2));
        assertFalse(list2.contains(doc3));
    }

    @Test
    public void searchByPrefixAndMetadataTestBringsDocBackIntoMemory() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();
        myStore.setMaxDocumentCount(2);

        URI uri1 = new URI("http://www.yu.edu/searchbyprefixandmetadata/doc1");
        String data1 = "Too Tool Tooth Toodle";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("http://www.yu.edu/searchbyprefixandmetadata/doc2");
        String data2 = "Tool Tool Tooth Toodle Tool Tool";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("http://www.yu.edu/searchbyprefixandmetadata/doc3");
        String data3 = "Tool";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);
        myStore.setMetadata(uri3, "key", "val");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        List<Document> list = myStore.searchByPrefixAndMetadata("Too", keysValues);

        assertEquals(1, list.indexOf(doc1));
        assertEquals(0, list.indexOf(doc2));
        assertFalse(list.contains(doc3));
    }

    @Test
    public void deleteAllWithKeywordAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key", "value");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithKeywordAndMetadata("Hello", keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));
    }

    @Test
    public void undoDeleteAllWithKeywordAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key", "value");

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithKeywordAndMetadata("Hello", keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        list = myStore.search("Hello");
        assertTrue(list.contains(doc1));
        assertTrue(list.contains(doc2));
    }

    @Test
    public void deleteAllWithPrefixAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello tooth";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key", "value");
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("https://example3");
        String data3 = "tool";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithPrefixAndMetadata("too", keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertFalse(set.contains(doc3.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));
        assertFalse(list.contains(doc3));
    }

    @Test
    public void undoDeleteAllWithPrefixAndMetadataTest() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("https://example1");
        String data1 = "Hello tooth";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);
        myStore.setMetadata(uri1, "key", "value");
        myStore.setMetadata(uri1, "key1", "value1");
        myStore.setMetadata(uri1, "key2", "value2");
        myStore.setMetadata(uri1, "key3", "value3");

        URI uri2 = new URI("https://example2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);
        myStore.setMetadata(uri2, "key1", "value1");
        myStore.setMetadata(uri2, "key2", "value2");
        myStore.setMetadata(uri2, "key3", "value3");

        URI uri3 = new URI("https://example3");
        String data3 = "tool";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        Map<String, String> keysValues = new HashMap<>();
        keysValues.put("key1", "value1");
        keysValues.put("key2", "value2");
        keysValues.put("key3", "value3");

        Set<URI> set = myStore.deleteAllWithPrefixAndMetadata("too", keysValues);
        assertTrue(set.contains(doc1.getKey()));
        assertFalse(set.contains(doc2.getKey()));
        assertFalse(set.contains(doc3.getKey()));
        assertNull(myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        List<Document> list = myStore.search("Hello");
        assertFalse(list.contains(doc1));
        assertTrue(list.contains(doc2));
        assertFalse(list.contains(doc3));

        myStore.undo();
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));
        list = myStore.search("Hello");
        assertTrue(list.contains(doc1));
        assertTrue(list.contains(doc2));
        assertFalse(list.contains(doc3));
    }

    @Test
    public void undoThatCausesDocBytesToGetTooHigh() throws URISyntaxException, IOException {
        DocumentStoreImpl myStore = new DocumentStoreImpl();

        URI uri1 = new URI("http://www.yu.edu/undoCausesByteOverflow/doc1");
        String data1 = "Hello";
        InputStream inputStream1 = new ByteArrayInputStream(data1.getBytes());
        myStore.put(inputStream1, uri1, DocumentStore.DocumentFormat.TXT);
        Document doc1 = myStore.get(uri1);

        URI uri2 = new URI("http://www.yu.edu/undoCausesByteOverflow/doc2");
        String data2 = "Hello";
        InputStream inputStream2 = new ByteArrayInputStream(data2.getBytes());
        myStore.put(inputStream2, uri2, DocumentStore.DocumentFormat.TXT);
        Document doc2 = myStore.get(uri2);

        URI uri3 = new URI("http://www.yu.edu/undoCausesByteOverflow/doc3");
        String data3 = "HelloHelloHello";
        InputStream inputStream3 = new ByteArrayInputStream(data3.getBytes());
        myStore.put(inputStream3, uri3, DocumentStore.DocumentFormat.TXT);

        String data4 = "Hello";
        InputStream inputStream4 = new ByteArrayInputStream(data4.getBytes());
        myStore.put(inputStream4, uri3, DocumentStore.DocumentFormat.TXT);
        Document doc3 = myStore.get(uri3);

        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        myStore.setMaxDocumentBytes(15);
        assertEquals(doc1, myStore.get(uri1));
        assertEquals(doc2, myStore.get(uri2));
        assertEquals(doc3, myStore.get(uri3));

        myStore.undo();
    }
}