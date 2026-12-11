package it.studyhub.model.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entity di dominio che rappresenta un Gestore di una o piu' aule studio.
 */
public class Gestore extends Utente {

    public static final String RUOLO = "GESTORE";

    private String codiceOperatore;
    private String telefonoServizio;
    private final List<AulaStudio> auleGestite;

    public Gestore(String nome, String cognome, String email, String password,
                   String codiceOperatore, String telefonoServizio, boolean attivo) {
        Objects.requireNonNull(codiceOperatore, "Il codice operatore non puo' essere null");
        super(nome, cognome, email, password, attivo);
        this.codiceOperatore = codiceOperatore.trim();
        this.telefonoServizio = telefonoServizio != null ? telefonoServizio.trim() : "";
        this.auleGestite = new ArrayList<>();
    }

    public Gestore(String nome, String cognome, String email, String password,
                   String codiceOperatore, String telefonoServizio) {
        this(nome, cognome, email, password, codiceOperatore, telefonoServizio, true);
    }

    @Override
    public String determinaRuolo() {
        return RUOLO;
    }

    public boolean gestisceAula(AulaStudio aula) {
        if (aula == null) {
            return false;
        }
        return auleGestite.contains(aula);
    }

    public void registraAula(AulaStudio aula) {
        Objects.requireNonNull(aula, "L'aula studio non puo' essere null");
        if (!auleGestite.contains(aula)) {
            auleGestite.add(aula);
        }
    }

    public List<AulaStudio> getAuleGestite() {
        return Collections.unmodifiableList(auleGestite);
    }

    public String getCodiceOperatore() {
        return codiceOperatore;
    }

    public void setCodiceOperatore(String codiceOperatore) {
        this.codiceOperatore = Objects.requireNonNull(codiceOperatore, "Il codice operatore non puo' essere null").trim();
    }

    public String getTelefonoServizio() {
        return telefonoServizio;
    }

    public void setTelefonoServizio(String telefonoServizio) {
        this.telefonoServizio = telefonoServizio != null ? telefonoServizio.trim() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!super.equals(o)) {
            return false;
        }
        Gestore other = (Gestore) o;
        return Objects.equals(codiceOperatore, other.codiceOperatore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), codiceOperatore);
    }
}
