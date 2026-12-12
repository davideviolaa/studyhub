package it.studyhub.bean;

import java.time.LocalDate;

/**
 * Bean di sola lettura per gli elenchi cronologici delle prenotazioni
 * (usato da Gestisci Prenotazioni e Monitora Prenotazioni).
 */
public class DettaglioPrenotazioneBean {

    private String codiceUnivoco;
    private String nomeAula;
    private String indirizzoAula;
    private String codicePostazione;
    private LocalDate dataSessione;
    private String fasciaOraria;
    private String nominativoStudente;
    private String stato;
    private double importoTotale;

    public String getCodiceUnivoco() {
        return codiceUnivoco;
    }

    public void setCodiceUnivoco(String codiceUnivoco) {
        this.codiceUnivoco = codiceUnivoco;
    }

    public String getNomeAula() {
        return nomeAula;
    }

    public void setNomeAula(String nomeAula) {
        this.nomeAula = nomeAula;
    }

    public String getIndirizzoAula() {
        return indirizzoAula;
    }

    public void setIndirizzoAula(String indirizzoAula) {
        this.indirizzoAula = indirizzoAula;
    }

    public String getCodicePostazione() {
        return codicePostazione;
    }

    public void setCodicePostazione(String codicePostazione) {
        this.codicePostazione = codicePostazione;
    }

    public LocalDate getDataSessione() {
        return dataSessione;
    }

    public void setDataSessione(LocalDate dataSessione) {
        this.dataSessione = dataSessione;
    }

    public String getFasciaOraria() {
        return fasciaOraria;
    }

    public void setFasciaOraria(String fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    public String getNominativoStudente() {
        return nominativoStudente;
    }

    public void setNominativoStudente(String nominativoStudente) {
        this.nominativoStudente = nominativoStudente;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public double getImportoTotale() {
        return importoTotale;
    }

    public void setImportoTotale(double importoTotale) {
        this.importoTotale = importoTotale;
    }
}
