package it.studyhub.bean;

/**
 * Bean dati per una postazione configurabile dal Gestore (UC Gestisci Aule Studio).
 */
public record PostazioneBean(
        String codicePostazione,
        String zona,
        String dotazioneBase,
        String stato) {
}
