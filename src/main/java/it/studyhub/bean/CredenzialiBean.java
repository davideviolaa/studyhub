package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

public record CredenzialiBean(String email, String password) {

    public void validaSintassi() throws ValidazioneException {
        if (!EmailValidator.isValid(email)) {
            throw new ValidazioneException("Formato email non valido");
        }
        if (password == null || password.isBlank()) {
            throw new ValidazioneException("La password e' obbligatoria");
        }
    }
}
