package it.studyhub.model.domain.decorator;

/**
 * Interfaccia Component del Design Pattern GoF Decorator per il calcolo dinamico
 * dell'importo e della descrizione riepilogativa di una prenotazione.
 */
public interface PrenotazioneComponent {

    double calcolaImporto();

    String getDescrizione();
}
