package it.studyhub.model.domain;

import java.util.Objects;

/**
 * Entity di dominio che rappresenta uno Studente registrato su StudyHub.
 */
public class Studente extends Utente {

    public static final String RUOLO = "STUDENTE";

    private String matricola;
    private String universita;

    public Studente(String nome, String cognome, String email, String password,
                    String matricola, String universita, boolean attivo) {
        Objects.requireNonNull(matricola, "La matricola non puo' essere null");
        Objects.requireNonNull(universita, "L'universita' non puo' essere null");
        super(nome, cognome, email, password, attivo);
        this.matricola = matricola.trim();
        this.universita = universita.trim();
    }

    public Studente(String nome, String cognome, String email, String password,
                    String matricola, String universita) {
        this(nome, cognome, email, password, matricola, universita, true);
    }

    @Override
    public String determinaRuolo() {
        return RUOLO;
    }

    public String getEmailContatto() {
        return getEmail();
    }

    public boolean haMatricola(String matricolaConfronto) {
        if (matricolaConfronto == null) {
            return false;
        }
        return this.matricola.equalsIgnoreCase(matricolaConfronto.trim());
    }

    public boolean verificaConvenzione(String universitaRichiesta) {
        if (universitaRichiesta == null || universitaRichiesta.isBlank()) {
            return true;
        }
        return this.universita.equalsIgnoreCase(universitaRichiesta.trim());
    }

    public boolean haUsufruitoDi(Prenotazione prenotazione) {
        return prenotazione != null && prenotazione.appartieneA(this) && prenotazione.isCompletata();
    }

    public String getMatricola() {
        return matricola;
    }

    public void setMatricola(String matricola) {
        this.matricola = Objects.requireNonNull(matricola, "La matricola non puo' essere null").trim();
    }

    public String getUniversita() {
        return universita;
    }

    public void setUniversita(String universita) {
        this.universita = Objects.requireNonNull(universita, "L'universita' non puo' essere null").trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!super.equals(o)) {
            return false;
        }
        Studente other = (Studente) o;
        return Objects.equals(matricola, other.matricola);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), matricola);
    }
}
