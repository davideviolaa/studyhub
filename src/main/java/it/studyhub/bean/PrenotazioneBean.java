package it.studyhub.bean;

import it.studyhub.exception.ValidazioneException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bean dati per il flusso di prenotazione di una postazione (bozza e conferma).
 */
public class PrenotazioneBean {

    private String idBozza;
    private String codiceAula;
    private LocalDate dataSessione;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String codicePostazione;
    private String codiceUnivoco;
    private List<String> serviziExtraSelezionati = new ArrayList<>();
    private String codiceScontoApplicato;
    private double importoTotale;

    public void validaParametriSelezione() throws ValidazioneException {
        if (codiceAula == null || codiceAula.isBlank()) {
            throw new ValidazioneException("Selezionare un'aula studio");
        }
        if (dataSessione == null) {
            throw new ValidazioneException("Selezionare la data della sessione");
        }
        if (oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio)) {
            throw new ValidazioneException("Selezionare una fascia oraria valida");
        }
    }

    public String getIdBozza() {
        return idBozza;
    }

    public void setIdBozza(String idBozza) {
        this.idBozza = idBozza;
    }

    public String getCodiceAula() {
        return codiceAula;
    }

    public void setCodiceAula(String codiceAula) {
        this.codiceAula = codiceAula;
    }

    public LocalDate getDataSessione() {
        return dataSessione;
    }

    public void setDataSessione(LocalDate dataSessione) {
        this.dataSessione = dataSessione;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public String getCodicePostazione() {
        return codicePostazione;
    }

    public void setCodicePostazione(String codicePostazione) {
        this.codicePostazione = codicePostazione;
    }

    public String getCodiceUnivoco() {
        return codiceUnivoco;
    }

    public void setCodiceUnivoco(String codiceUnivoco) {
        this.codiceUnivoco = codiceUnivoco;
    }

    public List<String> getServiziExtraSelezionati() {
        return Collections.unmodifiableList(serviziExtraSelezionati);
    }

    public void setServiziExtraSelezionati(List<String> serviziExtraSelezionati) {
        this.serviziExtraSelezionati = serviziExtraSelezionati == null
                ? new ArrayList<>()
                : new ArrayList<>(serviziExtraSelezionati);
    }

    public String getCodiceScontoApplicato() {
        return codiceScontoApplicato;
    }

    public void setCodiceScontoApplicato(String codiceScontoApplicato) {
        this.codiceScontoApplicato = codiceScontoApplicato;
    }

    public double getImportoTotale() {
        return importoTotale;
    }

    public void setImportoTotale(double importoTotale) {
        this.importoTotale = importoTotale;
    }
}
