package it.studyhub.model.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta una comunicazione operativa inviata da un Gestore agli Studenti.
 */
public class Comunicazione {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String oggetto;
    private final String testoMessaggio;
    private final String tipologiaAvviso;
    private final LocalDateTime dataInvio;
    private final Gestore mittente;
    private final AulaStudio aulaDestinataria;

    public Comunicazione(String oggetto, String testoMessaggio, String tipologiaAvviso,
                         LocalDateTime dataInvio, Gestore mittente, AulaStudio aulaDestinataria) {
        this.oggetto = oggetto != null ? oggetto.trim() : "";
        this.testoMessaggio = testoMessaggio != null ? testoMessaggio.trim() : "";
        this.tipologiaAvviso = tipologiaAvviso != null ? tipologiaAvviso.trim() : "";
        this.dataInvio = Objects.requireNonNull(dataInvio, "La data di invio non puo' essere null");
        this.mittente = Objects.requireNonNull(mittente, "Il gestore mittente non puo' essere null");
        this.aulaDestinataria = aulaDestinataria;
    }

    public boolean validaContenuto() {
        return !oggetto.isBlank() && !testoMessaggio.isBlank() && !tipologiaAvviso.isBlank();
    }

    public String formattaTestoNotifica() {
        String ambito = aulaDestinataria != null
                ? "Aula " + aulaDestinataria.getNome()
                : "Tutte le sedi StudyHub";
        return "[" + tipologiaAvviso + " - " + ambito + "] " + oggetto + "\n"
                + testoMessaggio + "\n"
                + "Inviato da " + mittente.getNominativo() + " il " + dataInvio.format(DATE_TIME_FORMAT);
    }

    public String getOggetto() {
        return oggetto;
    }

    public String getTestoMessaggio() {
        return testoMessaggio;
    }

    public String getTipologiaAvviso() {
        return tipologiaAvviso;
    }

    public LocalDateTime getDataInvio() {
        return dataInvio;
    }

    public Gestore getMittente() {
        return mittente;
    }

    public AulaStudio getAulaDestinataria() {
        return aulaDestinataria;
    }
}
