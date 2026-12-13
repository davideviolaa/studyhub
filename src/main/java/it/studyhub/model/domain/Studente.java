package it.studyhub.model.domain;

public class Studente extends Utente {

    public static final String RUOLO = "STUDENTE";

    public Studente(String nome, String cognome, String email, String password, boolean attivo) {
        super(nome, cognome, email, password, attivo);
    }

    public Studente(String nome, String cognome, String email, String password) {
        this(nome, cognome, email, password, true);
    }

    @Override
    public String determinaRuolo() {
        return RUOLO;
    }

    public String getEmailContatto() {
        return getEmail();
    }

    public boolean haUsufruitoDi(Prenotazione prenotazione) {
        return prenotazione != null && prenotazione.appartieneA(this) && prenotazione.isCompletata();
    }
}
