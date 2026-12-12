package it.studyhub.controller;

import it.studyhub.bean.RegistrazioneBean;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.Studente;

/**
 * Controller applicativo stateless per il caso d'uso Registrati (VOPC 01).
 */
public class RegistrazioneController {

    public void registraNuovoStudente(RegistrazioneBean bean) throws ValidazioneException {
        if (bean == null) {
            throw new ValidazioneException("I dati di registrazione sono obbligatori");
        }
        bean.validaSintassi();

        UtenteDAO utenteDAO = DAOFactory.getInstance().createUtenteDAO();
        verificaUnicitaEmailEMatricola(utenteDAO, bean.email(), bean.matricola());

        Studente nuovoStudente = new Studente(
                bean.nome(),
                bean.cognome(),
                bean.email(),
                bean.password(),
                bean.matricola(),
                bean.universita());
        utenteDAO.save(nuovoStudente);
    }

    private static void verificaUnicitaEmailEMatricola(UtenteDAO utenteDAO, String email, String matricola)
            throws ValidazioneException {
        if (utenteDAO.findByEmail(email) != null) {
            throw new ValidazioneException("Esiste gia' un account registrato con l'email: " + email);
        }
        if (utenteDAO.existsByMatricola(matricola)) {
            throw new ValidazioneException("Esiste gia' uno studente registrato con la matricola: " + matricola);
        }
    }
}
