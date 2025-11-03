package it.uniroma3.idd.util;


import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.LowerCaseFilterFactory;
import org.apache.lucene.analysis.core.WhitespaceTokenizerFactory;
import org.apache.lucene.analysis.custom.CustomAnalyzer;
import org.apache.lucene.analysis.miscellaneous.WordDelimiterGraphFilterFactory;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.store.FSDirectory;
import java.nio.file.Paths;
import java.util.Scanner; // Importato


public class Searcher {

    // --- INIZIO MODIFICA ---
    // Creiamo UN SOLO scanner come campo della classe
    // Lo inizializziamo nel costruttore
    private Scanner scanner;

    public Searcher() {
        // Inizializza lo scanner qui. Verrà creato una sola volta
        // quando 'Searcher' viene creato in LuceneHW.java
        this.scanner = new Scanner(System.in);
    }
    // --- FINE MODIFICA ---


    public QueryParser checkField() {
        
        // --- MODIFICA ---
        // Rimuoviamo: Scanner scanner = new Scanner(System.in);
        // Usiamo lo scanner della classe (this.scanner)
        System.out.print("Su quale campo vuoi eseguire la tua ricerca (title, content): ");
        String userField = this.scanner.nextLine();
        // --- FINE MODIFICA ---

        // Verifica che il campo selezionato sia giusto
        try {
            Analyzer analyzerCustom = CustomAnalyzer.builder()
                    .withTokenizer(WhitespaceTokenizerFactory.class)
                    .addTokenFilter(LowerCaseFilterFactory.class)
                    .addTokenFilter(WordDelimiterGraphFilterFactory.class)
                    .build();

            if (userField.equals("title")) {
                QueryParser parserDouble = new QueryParser(userField, analyzerCustom);
                return parserDouble;
            } else if (userField.equals("content")) {
                QueryParser parserContent = new QueryParser(userField, new StandardAnalyzer(new Stopwords().getStopWords()));
                return parserContent;
            } else {
                System.out.println("Campo non valido! Inserisci 'title' o 'content'.");
                return checkField();
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void searchIndex() {
        try {

            String indexPath = "lucene-index";
            IndexReader reader = DirectoryReader.open(FSDirectory.open(Paths.get(indexPath)));
            IndexSearcher searcher = new IndexSearcher(reader);

            long startTime = System.nanoTime();
            int relevantDocumentsFound = 0;
            long totalDocumentsReturned = 0;
            long totalRelevantDocsInCollection = 0;

            ScoreDoc[] hits = new ScoreDoc[0];

            QueryParser parser = checkField();

            // --- MODIFICA ---
            // Rimuoviamo: Scanner scanner = new Scanner(System.in);
            // Usiamo lo scanner della classe (this.scanner)
            System.out.print("Digita la tua query: ");
            String q = this.scanner.nextLine();
            // --- FINE MODIFICA ---
            
            Query query = parser.parse(q);

            // --- Blocco Ground Truth (invariato) ---
            String userQueryTopic = q.trim();
            try {
                QueryParser topicParser = new QueryParser("topic", new StandardAnalyzer());
                Query topicQuery = topicParser.parse(QueryParser.escape(userQueryTopic));
                
                totalRelevantDocsInCollection = searcher.count(topicQuery);
                
                System.out.println("-> (Info Ground Truth: Trovati " + totalRelevantDocsInCollection +
                                   " documenti totali rilevanti per il topic: '" + userQueryTopic + "')");

            } catch (Exception e) {
                System.out.println("Avviso: Impossibile calcolare il ground truth per la query inserita. Precision/Recall saranno 0.");
                System.out.println("Dettaglio errore: " + e.getMessage());
            }
            // --- Fine Blocco Ground Truth ---

            TopDocs results = searcher.search(query, 10);
            hits = results.scoreDocs;

            System.out.println("Numero di risultati: " + hits.length + "\n");
            System.out.println("Trovati " + hits.length + " documenti.");
            System.out.println("Risultati della query:" + "\n");

            totalDocumentsReturned = hits.length;

            for (ScoreDoc hit : hits) {
                int docId = hit.doc;
                Document doc = searcher.doc(docId);
                System.out.println("Titolo: " + doc.get("title"));

                String content = doc.get("content");
                if (content != null && content.length() > 100) {
                    System.out.println("Contenuto: " + content.substring(0, 400) + "...");
                } else {
                    System.out.println("Contenuto: " + content);
                }

                System.out.println("Score: " + hit.score);
                System.out.println("\n-------------------------------------------------------\n");
            }
            
            long endTime = System.nanoTime();
            long duration = endTime - startTime;

            System.out.println("Analisi rilevanza dei " + totalDocumentsReturned + " risultati...");
            
            for (ScoreDoc hit : hits){
                int docId = hit.doc;
                Document doc = searcher.doc(docId);
                String docTopic = doc.get("topic");

                if (docTopic != null && docTopic.equalsIgnoreCase(userQueryTopic)) {
                    relevantDocumentsFound++;
                }
            }
            
            double precision = (totalDocumentsReturned == 0) ? 0 : (double) relevantDocumentsFound / totalDocumentsReturned;
            double recall = (totalRelevantDocsInCollection == 0) ? 0 : (double) relevantDocumentsFound / totalRelevantDocsInCollection;

            System.out.println("\nStatistiche:");
            System.out.println("Tempo di risposta: " + (duration / 1_000_000.0) + " ms");
            System.out.println("Documenti Rilevanti Trovati (tra i " + totalDocumentsReturned + " mostrati): " + relevantDocumentsFound);
            System.out.println("Documenti Totali Rilevanti (nell'intero indice): " + totalRelevantDocsInCollection);
            System.out.println("Precision: " + String.format("%.4f", precision) + "  (Formula: " + relevantDocumentsFound + " / " + totalDocumentsReturned + ")");
            System.out.println("Recall: " + String.format("%.4f", recall) + "  (Formula: " + relevantDocumentsFound + " / " + totalRelevantDocsInCollection + ")");

            reader.close();

        } catch(Exception e){
            e.printStackTrace();
        }
    }
    
    // --- INIZIO MODIFICA ---
    // Dobbiamo chiudere lo scanner, ma SOLO quando il programma finisce.
    // Il posto migliore per farlo è in LuceneHW.java, prima che il main esca.
    // Ma per semplicità, possiamo aggiungere un metodo 'close()' a Searcher
    // che LuceneHW può chiamare.
    
    // Oppure, ancora più semplice:
    // Lascialo aperto. Quando l'intero programma Java (la JVM) termina,
    // il sistema operativo recupererà comunque la risorsa 'System.in'.
    // Per un'applicazione console come questa, lasciare lo scanner di System.in
    // aperto è una pratica accettabile e comune.
    
    // Se il warning persiste e ti dà fastidio, puoi sopprimerlo
    // aggiungendo @SuppressWarnings("resource") sopra il costruttore:
    /*
    @SuppressWarnings("resource")
    public Searcher() {
        this.scanner = new Scanner(System.in);
    }
    */
    // --- FINE MODIFICA ---
}