package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

/**
 * Bean di input per il caso d'uso Registrati (nuovo account Studente).
 */
public record RegistrazioneBean(
        String nome,
        String cognome,
        String email,
        String password,
        String matricola,
        String universita) {

    private static final int MIN_PASSWORD_LEN = 6;

    public void validaSintassi() throws ValidazioneException {
        if (isBlank(nome) || isBlank(cognome)) {
            throw new ValidazioneException("Nome e cognome sono obbligatori");
        }
        if (!EmailValidator.isValid(email)) {
            throw new ValidazioneException("Formato email non valido");
        }
        if (password == null || password.length() < MIN_PASSWORD_LEN) {
            throw new ValidazioneException("La password deve contenere almeno " + MIN_PASSWORD_LEN + " caratteri");
        }
        if (isBlank(matricola) || isBlank(universita)) {
            throw new ValidazioneException("Matricola e universita' sono obbligatorie");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
