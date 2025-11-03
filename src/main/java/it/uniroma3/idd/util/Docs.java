package it.uniroma3.idd.util;

import java.util.List;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.nio.file.Files; // Importa Files
import java.nio.charset.StandardCharsets; // Importa StandardCharsets

public class Docs {

    // Metodo rinominato per chiarezza
    public static List<Document> parseTxtFilesInDirectory(String directoryPath) throws IOException {
        List<Document> docs = new ArrayList<>();

        // Carica tutti i file TXT dalla directory specificata
        File directory = new File(directoryPath);
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt")); // Modificato in .txt

        if (files == null) {
            throw new IOException("La directory non è accessibile oppure al suo interno non ci sono file di tipo .txt."); // Messaggio modificato
        }

        for (File file : files) {

            // Legge l'intero contenuto del file
            String fullContent = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);

            // Estrai il titolo dal nome del file
            String title = file.getName();
            
            // --- INIZIO MODIFICA ---
            
            String topic = "unknown"; // Default
            String content = fullContent; // Default

            // Dividi il contenuto in righe per trovare l'argomento (topic)
            String[] lines = fullContent.split("\n", 3); // Dividi in max 3 parti

            // La prima riga contiene l'argomento, come da file.py
            if (lines.length > 0 && lines[0].startsWith("Contenuto estratto da Wikipedia per l'argomento: ")) {
                topic = lines[0].replace("Contenuto estratto da Wikipedia per l'argomento: ", "").trim();
            }

            // Il contenuto "reale" è tutto ciò che viene dopo le prime due righe (argomento e "---")
            if (lines.length > 2) {
                content = lines[2]; 
            } else if (lines.length > 1) {
                // Se non ci sono i "---", prendi la seconda riga
                content = lines[1];
            }
            
            // --- FINE MODIFICA ---


            // Crea un oggetto Documento di Lucene
            Document document = new Document();

            document.add(new TextField("title", title, Field.Store.YES));
            
            // Usa il 'content' pulito (senza la prima riga)
            document.add(new TextField("content", content, Field.Store.YES)); 
            
            // Aggiungi il nuovo campo "topic"
            // Lo salviamo (Store.YES) così possiamo leggerlo durante la ricerca
            document.add(new TextField("topic", topic, Field.Store.YES));

            docs.add(document);
        }

        return docs;
    }

    // Il metodo extractAuthors non è più necessario e può essere eliminato
}