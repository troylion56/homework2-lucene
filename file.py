import wikipedia
import os
import random

# 1. Installazione (da eseguire una sola volta nel terminale): pip install wikipedia

def genera_contenuto_da_wiki(titolo_ricerca: str, numero_frasi: int = 5) -> str:
    """Ricerca un argomento e restituisce un estratto con senso logico."""
    try:
        # Imposta la lingua italiana
        wikipedia.set_lang("it")
        
        # Cerca la pagina e ne prende il riassunto
        pagina = wikipedia.page(titolo_ricerca, auto_suggest=False)
        riassunto = wikipedia.summary(titolo_ricerca, sentences=numero_frasi)
        
        return riassunto
    except wikipedia.exceptions.PageError:
        return f"Pagina non trovata per l'argomento: {titolo_ricerca}."
    except wikipedia.exceptions.DisambiguationError as e:
        # Se la ricerca è ambigua, scegli il primo suggerimento
        return genera_contenuto_da_wiki(e.options[0], numero_frasi)
    except Exception as e:
        return f"Si è verificato un errore: {e}"

# Lista di 10 argomenti da cui estrarre i contenuti
argomenti_wiki = [
    "Pitone (linguaggio di programmazione)", 
    "Intelligenza artificiale", 
    "Web scraping", 
    "Acqua",
    "Energia solare", 
    "Rivoluzione francese",
    "Pianeta Marte",
    "Invenzione della stampa",
    "Struttura del DNA",
    "Effetto serra",
    "Caffè",
    "Università"
]

def crea_file_wiki(cartella_output: str = "output_file_wiki", numero_file: int = 100):
    
    if not os.path.exists(cartella_output):
        os.makedirs(cartella_output)
    
    # Genera 100 file, prendendo casualmente da uno dei 10 argomenti
    for i in range(1, numero_file + 1):
        argomento = random.choice(argomenti_wiki)
        contenuto_logico = genera_contenuto_da_wiki(argomento, numero_frasi=random.randint(4, 7))
        
        id_univoco = ''.join(random.choices("0123456789", k=4))
        # Rimuove caratteri non validi dal nome del file
        nome_base = argomento.replace(' ', '_').replace('(', '').replace(')', '')[:20] 
        nome_file = os.path.join(cartella_output, f"{i:03d}_{nome_base}_{id_univoco}.txt")
        
        try:
            with open(nome_file, 'w', encoding='utf-8') as f:
                f.write(f"Contenuto estratto da Wikipedia per l'argomento: {argomento}\n")
                f.write("----------------------------------------------------------\n\n")
                f.write(contenuto_logico)
            
            # Stampa l'avanzamento ogni 10 file per non intasare
            if i % 10 == 0:
                 print(f"File {i}/{numero_file} creato ({argomento}).")

        except IOError as e:
            print(f"❌ Errore durante la creazione del file {nome_file}: {e}")

    print(f"\n🎉 Generazione completata! Creati {numero_file} file con contenuti da Wikipedia.")

if __name__ == "__main__":
    crea_file_wiki(numero_file=100)