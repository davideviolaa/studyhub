package it.studyhub.bean;

/**
 * Bean di output restituito dal LoginController alla Boundary a seguito dell'autenticazione,
 * senza mai esporre l'Entity Utente o l'oggetto Sessione verso la View (BCE).
 */
public record SessioneBean(
        String sessionId,
        String email,
        String ruoloAutenticato,
        boolean autenticato) {
}
