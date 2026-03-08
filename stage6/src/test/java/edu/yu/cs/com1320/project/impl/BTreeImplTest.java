package edu.yu.cs.com1320.project.impl;

import edu.yu.cs.com1320.project.stage6.Document;
import edu.yu.cs.com1320.project.stage6.impl.DocumentImpl;
import edu.yu.cs.com1320.project.stage6.impl.DocumentPersistenceManager;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

class BTreeImplTest {
    @Test
    public void putAndGetTest() {
        BTreeImpl<String, Integer> btree = new BTreeImpl<>();
        btree.put("A", 1);
        btree.put("B", 2);
        btree.put("C", 3);

        assertEquals(1, btree.get("A"));
        assertEquals(2, btree.get("B"));
        assertEquals(3, btree.get("C"));
        assertNull(btree.get("p"));

        assertEquals(3, btree.put("C", 4));
        assertEquals(4, btree.get("C"));

        btree.put("D", 5);
        btree.put("E", 6);
        btree.put("F", 7);

        assertEquals(5, btree.get("D"));
        assertEquals(6, btree.get("E"));
        assertEquals(7, btree.get("F"));

        btree.put("Q", 20);
        btree.put("P", 38);
        btree.put("J", 16);

        assertEquals(20, btree.get("Q"));
        assertEquals(38, btree.get("P"));
        assertEquals(16, btree.get("J"));

        btree.put("D", null);
        assertNull(btree.get("D"));
    }

    @Test
    public void moveToDiskTestWithBtreeOfUrisAndDocs() throws URISyntaxException, IOException {
        BTreeImpl<URI, Document> btree = new BTreeImpl<>();

        URI uri1 = new URI("http://www.yu.edu.btree/documents/doc1");
        DocumentImpl doc1 = new DocumentImpl(uri1, "First document", null);
        URI uri2 = new URI("http://www.yu.edu.btree/documents/doc2");
        DocumentImpl doc2 = new DocumentImpl(uri2, "Second document", null);
        URI uri3 = new URI("http://www.yu.edu.btree/documents/doc3");
        DocumentImpl doc3 = new DocumentImpl(uri3, "Third document", null);

        btree.put(uri1, doc1);
        btree.put(uri2, doc2);
        btree.put(uri3, doc3);

        assertEquals(doc1, btree.get(uri1));
        assertEquals(doc2, btree.get(uri2));
        assertEquals(doc3, btree.get(uri3));

        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        btree.setPersistenceManager(pm);

        btree.moveToDisk(uri2);
        assertEquals(doc2, btree.get(uri2));

        URI uri4 = new URI("http://www.yu.edu.btree/documents/doc4");
        assertNull(btree.get(uri4));

        btree.put(uri3, null);
        assertNull(btree.get(uri3));
    }
}