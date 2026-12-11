package it.studyhub.model.domain;

import java.util.Locale;
import java.util.Objects;

/**
 * Superclasse astratta di dominio per gli utenti registrati sulla piattaforma StudyHub.
 */
public abstract class Utente {

    private String nome;
    private String cognome;
    private String email;
    private String password;
    private boolean attivo;

    protected Utente(String nome, String cognome, String email, String password, boolean attivo) {
        this.nome = Objects.requireNonNull(nome, "Il nome non puo' essere null").trim();
        this.cognome = Objects.requireNonNull(cognome, "Il cognome non puo' essere null").trim();
        this.email = normalizzaEmail(email);
        this.password = Objects.requireNonNull(password, "La password non puo' essere null");
        this.attivo = attivo;
    }

    private static String normalizzaEmail(String email) {
        Objects.requireNonNull(email, "L'email non puo' essere null");
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean haEmail(String emailConfronto) {
        if (emailConfronto == null) {
            return false;
        }
        return this.email.equals(emailConfronto.trim().toLowerCase(Locale.ROOT));
    }

    public boolean verificaCredenziali(String emailInserita, String passwordInserita) {
        if (!attivo || emailInserita == null || passwordInserita == null) {
            return false;
        }
        return haEmail(emailInserita) && this.password.equals(passwordInserita);
    }

    public abstract String determinaRuolo();

    public String getNominativo() {
        return nome + " " + cognome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = Objects.requireNonNull(nome, "Il nome non puo' essere null").trim();
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = Objects.requireNonNull(cognome, "Il cognome non puo' essere null").trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizzaEmail(email);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Objects.requireNonNull(password, "La password non puo' essere null");
    }

    public boolean isAttivo() {
        return attivo;
    }

    public void setAttivo(boolean attivo) {
        this.attivo = attivo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Utente other = (Utente) o;
        return Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
