package edu.yu.cs.com1320.project.stage6.impl;

import edu.yu.cs.com1320.project.stage6.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

class DocumentPersistenceManagerTest {
    @Test
    public void serializeAndDeserializeTxtDoc() throws URISyntaxException, IOException {
        URI uri = new URI("https://www.yu.edu.pm/serializeTxtDoc/doc1");
        DocumentImpl doc = new DocumentImpl(uri, "My Doc", null);
        doc.setMetadataValue("key1", "value1");
        doc.setMetadataValue("key2", "value2");
        doc.setMetadataValue("key3", "value3");

        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        pm.serialize(uri, doc);

        Document newDoc = pm.deserialize(uri);
        assertEquals(doc, newDoc);
        System.out.println("URI: " + newDoc.getKey());
        System.out.println("Text: " + newDoc.getDocumentTxt());
        System.out.println("BinaryData: " + newDoc.getDocumentBinaryData());
        System.out.println("Metadata: " + newDoc.getMetadata().toString());
        System.out.println("WordMap: " + newDoc.getWordMap().toString());
        System.out.println("LastUseTime: " + newDoc.getLastUseTime() + "\n");
    }

    @Test
    public void serializeAndDeserializeBinaryDoc() throws URISyntaxException, IOException {
        URI uri = new URI("http://www.yu.edu.pm/serializeBinaryDoc/doc2");
        byte[] data = {66,67,68};
        DocumentImpl doc = new DocumentImpl(uri, data);
        doc.setMetadataValue("key", "value");

        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        pm.serialize(uri, doc);

        Document newDoc = pm.deserialize(uri);
        assertEquals(doc, newDoc);
        System.out.println("URI: " + newDoc.getKey());
        System.out.println("Text: " + newDoc.getDocumentTxt());
        System.out.println("BinaryData: " + new String (newDoc.getDocumentBinaryData()));
        System.out.println("Metadata: " + newDoc.getMetadata().toString());
        System.out.println("WordMap: " +  newDoc.getWordMap().toString());
        System.out.println("LastUseTime: " + newDoc.getLastUseTime() + "\n");
    }

    /*
    @Test
    public void serializeAndDeserializeTxtDocCustomDir() throws URISyntaxException, IOException {
        //System.out.println("Base Directory: " + System.getProperty("user.dir"));
        File myFile = new File("/Users/jackduitz/CS");

        URI uri = new URI("http://www.yu.edu.pm/serializeTxtDoc/doc3");
        DocumentImpl doc = new DocumentImpl(uri, "This is a new doc", null);

        DocumentPersistenceManager pm = new DocumentPersistenceManager(myFile);
        pm.serialize(uri, doc);

        Document newDoc = pm.deserialize(uri);
        assertEquals(doc, newDoc);
        System.out.println("URI: " + newDoc.getKey());
        System.out.println("Text: " + newDoc.getDocumentTxt());
        System.out.println("BinaryData: " + newDoc.getDocumentBinaryData());
        System.out.println("Metadata: " + newDoc.getMetadata().toString());
        System.out.println("WordMap: " + newDoc.getWordMap().toString());
        System.out.println("LastUseTime: " + newDoc.getLastUseTime() + "\n");
    }
    */

    @Test
    public void deleteTxtDocReturnsTrue() throws URISyntaxException, IOException {
        URI uri = new URI("http://www.yu.edu.pm/deleteTxtDoc/doc4");
        DocumentImpl doc = new DocumentImpl(uri, "Doc I want to delete", null);

        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        pm.serialize(uri, doc);

        assertTrue(pm.delete(uri));
    }

    @Test
    public void deleteTxtDocReturnsFalse() throws URISyntaxException, IOException {
        URI uri = new URI("http://www.yu.edu.pm/deleteTxtDocv2/doc5");
        DocumentPersistenceManager pm = new DocumentPersistenceManager(null);
        assertFalse(pm.delete(uri));
    }
}