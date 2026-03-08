package edu.yu.cs.com1320.project.stage6.impl;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import edu.yu.cs.com1320.project.stage6.Document;
import edu.yu.cs.com1320.project.stage6.PersistenceManager;
import jakarta.xml.bind.DatatypeConverter;

import java.io.*;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class DocumentPersistenceManager implements PersistenceManager<URI, Document> {
    private File baseDir;

    public DocumentPersistenceManager(File baseDir){
        this.baseDir = baseDir;
    }

    private class DocumentSerializer implements JsonSerializer<Document> {
        @Override
        public JsonElement serialize(Document document, Type type, JsonSerializationContext context) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("uri", document.getKey().toString());
            if (document.getDocumentTxt() != null){
                jsonObject.addProperty("txt", document.getDocumentTxt());
                JsonObject wordMapJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : document.getWordMap().entrySet()) {
                    wordMapJson.addProperty(entry.getKey(), entry.getValue());
                }
                jsonObject.add("wordMap", wordMapJson);
            }
            else{
                jsonObject.addProperty("binaryData", DatatypeConverter.printBase64Binary(document.getDocumentBinaryData()));
            }
            JsonObject metaDataJson = new JsonObject();
            for (Map.Entry<String, String> entry : document.getMetadata().entrySet()) {
                metaDataJson.addProperty(entry.getKey(), entry.getValue());
            }
            jsonObject.add("metaData", metaDataJson);
            return jsonObject;
        }
    }

    @Override
    public void serialize(URI uri, Document val) throws IOException {
        if (uri == null || val == null){throw new IllegalArgumentException("either uri or val argument to serialize() is null");}
        Gson gson = new GsonBuilder().registerTypeAdapter(DocumentImpl.class, new DocumentSerializer()).create();
        String json = gson.toJson(val);
        //System.out.println("json: " + json);
        String uriString = uri.toString();
        int startIndex = 7;
        if (uriString.charAt(4) == 's'){startIndex++;}
        String directoryPath = uriString.substring(startIndex, uriString.lastIndexOf("/"));
        if (this.baseDir != null){
            directoryPath = baseDir + "/" + directoryPath;
        }
        String filePath = directoryPath + uriString.substring(uriString.lastIndexOf("/")) + ".json";
        directoryPath = directoryPath.replace("/", File.separator);
        filePath = filePath.replace("/", File.separator);
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        try (FileWriter writer = new FileWriter(filePath)){
            writer.write(json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private class DocumentDeserializer implements JsonDeserializer<Document> {
        @Override
        public Document deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
            DocumentImpl doc;
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            URI uri = URI.create(jsonObject.get("uri").getAsString());
            if (jsonObject.has("txt")){
                String txt = jsonObject.get("txt").getAsString();
                Type mapTypeOne = new TypeToken<HashMap<String, Integer>>(){}.getType();
                Map<String, Integer> wordMap = context.deserialize(jsonObject.get("wordMap"), mapTypeOne);
                doc = new DocumentImpl(uri, txt, wordMap);
            }
            else{
                byte[] binaryData = DatatypeConverter.parseBase64Binary(jsonObject.get("binaryData").getAsString());
                doc = new DocumentImpl(uri, binaryData);
            }
            Type mapTypeTwo = new TypeToken<HashMap<String, String>>(){}.getType();
            Map<String, String> metaData = context.deserialize(jsonObject.get("metaData"), mapTypeTwo);
            doc.setMetadata((HashMap<String, String>) metaData);
            doc.setLastUseTime(System.nanoTime());
            return doc;
        }
    }

    @Override
    public Document deserialize(URI uri) throws IOException {
        if (uri == null){throw new IllegalArgumentException("uri argument to deserialize() is null");}
        Gson gson = new GsonBuilder().registerTypeAdapter(DocumentImpl.class, new DocumentDeserializer()).create();
        String uriString = uri.toString();
        int startIndex = 7;
        if (uriString.charAt(4) == 's'){startIndex++;}
        String filePath = uriString.substring(startIndex) + ".json";
        if (this.baseDir != null){
            filePath = baseDir + "/" + filePath;
        }
        filePath = filePath.replace("/", File.separator);
        DocumentImpl doc;
        try (FileReader reader = new FileReader(filePath)){
            doc = gson.fromJson(reader, DocumentImpl.class);
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.delete(uri);
        return doc;
    }

    /**
     * delete the file stored on disk that corresponds to the given key
     *
     * @param uri
     * @return true or false to indicate if deletion occurred or not
     * @throws IOException
     */
    @Override
    public boolean delete(URI uri) throws IOException {
        boolean result = false;
        String uriString = uri.toString();
        int startIndex = 7;
        if (uriString.charAt(4) == 's'){startIndex++;}
        String filePath = uriString.substring(startIndex) + ".json";
        if (this.baseDir != null){
            filePath = baseDir + "/" + filePath;
        }
        filePath = filePath.replace("/", File.separator);
        File file = new File(filePath);
        if (file.delete()){
            result = true;
        }
        return result;
    }
}