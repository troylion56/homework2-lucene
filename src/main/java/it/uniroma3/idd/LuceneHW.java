package it.uniroma3.idd;
import it.uniroma3.idd.util.*;
import java.util.Scanner;

public class LuceneHW {

    private static Indexer creator = new Indexer();
    private static Searcher searcher = new Searcher();

    public static void main(String[] args) {

        creator.createIndex();

        new Stats().statsIndex();

        // Inizio loop di ricerche tramite prompt
        while(true){
            searcher.searchIndex();

            Scanner scanner = new Scanner(System.in);
            System.out.print("Vuoi continuare la ricerca? Y/N:  ");
            String exit = scanner.nextLine();

            if (exit.equalsIgnoreCase("N")) {
                System.out.println("Fine ricerca.");
                break;
            }
        }
    }
}