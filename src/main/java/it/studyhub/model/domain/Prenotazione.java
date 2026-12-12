package it.studyhub.model.domain;

import it.studyhub.model.domain.decorator.CodiceScontoDecorator;
import it.studyhub.model.domain.decorator.PrenotazioneBase;
import it.studyhub.model.domain.decorator.PrenotazioneComponent;
import it.studyhub.model.domain.decorator.ServizioExtraFissoDecorator;
import it.studyhub.model.domain.decorator.ServizioExtraOrarioDecorator;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity centrale di dominio che modella il ciclo di vita di una prenotazione
 * (da bozza PROVVISORIA ad ATTIVA, fino a COMPLETATA o CANCELLATA).
 */
public class Prenotazione {

    private static final long ORE_LIMITE_CANCELLAZIONE = 2L;
    private static final String ALFABETO_CODICE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LUNGHEZZA_CODICE = 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final String idBozza;
    private String codiceUnivoco;
    private final Studente studente;
    private final AulaStudio aulaStudio;
    private final Postazione postazione;
    private final LocalDate dataSessione;
    private final FasciaOraria fasciaOraria;
    private final List<ServizioExtra> serviziExtra;
    private CodiceSconto codiceSconto;
    private double importoTotale;
    private StatoPrenotazione stato;
    private final LocalDateTime timestampCreazione;

    public Prenotazione(Studente studente, AulaStudio aulaStudio, Postazione postazione,
                        LocalDate dataSessione, FasciaOraria fasciaOraria) {
        this(builder(studente, aulaStudio, postazione, dataSessione, fasciaOraria));
    }

    private Prenotazione(Builder builder) {
        this.idBozza = builder.idBozza;
        this.codiceUnivoco = builder.codiceUnivoco;
        this.studente = builder.studente;
        this.aulaStudio = builder.aulaStudio;
        this.postazione = builder.postazione;
        this.dataSessione = builder.dataSessione;
        this.fasciaOraria = builder.fasciaOraria;
        this.stato = builder.stato;
        this.timestampCreazione = builder.timestampCreazione;
        this.serviziExtra = new ArrayList<>(builder.serviziExtra);
        this.codiceSconto = builder.codiceSconto;
        this.importoTotale = builder.importoTotaleOverride != null
                ? builder.importoTotaleOverride
                : calcolaImportoTotale();
    }

    public static Builder builder(Studente studente, AulaStudio aulaStudio, Postazione postazione,
                                  LocalDate dataSessione, FasciaOraria fasciaOraria) {
        return new Builder(studente, aulaStudio, postazione, dataSessione, fasciaOraria);
    }

    /**
     * Builder fluido utilizzato per ricostruire una Prenotazione dal layer di persistenza
     * evitando costruttori con un numero eccessivo di parametri.
     */
    public static final class Builder {

        private String idBozza;
        private String codiceUnivoco;
        private final Studente studente;
        private final AulaStudio aulaStudio;
        private final Postazione postazione;
        private final LocalDate dataSessione;
        private final FasciaOraria fasciaOraria;
        private final List<ServizioExtra> serviziExtra = new ArrayList<>();
        private CodiceSconto codiceSconto;
        private Double importoTotaleOverride;
        private StatoPrenotazione stato;
        private LocalDateTime timestampCreazione;

        private Builder(Studente studente, AulaStudio aulaStudio, Postazione postazione,
                        LocalDate dataSessione, FasciaOraria fasciaOraria) {
            this.studente = Objects.requireNonNull(studente, "Lo studente non puo' essere null");
            this.aulaStudio = Objects.requireNonNull(aulaStudio, "L'aula studio non puo' essere null");
            this.postazione = Objects.requireNonNull(postazione, "La postazione non puo' essere null");
            this.dataSessione = Objects.requireNonNull(dataSessione, "La data sessione non puo' essere null");
            this.fasciaOraria = Objects.requireNonNull(fasciaOraria, "La fascia oraria non puo' essere null");
            this.idBozza = "BOZZA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            this.stato = StatoPrenotazione.PROVVISORIA;
            this.timestampCreazione = LocalDateTime.now(ZoneId.systemDefault());
        }

        public Builder idBozza(String idBozza) {
            this.idBozza = Objects.requireNonNull(idBozza, "L'id bozza non puo' essere null").trim();
            return this;
        }

        public Builder codiceUnivoco(String codiceUnivoco) {
            this.codiceUnivoco = (codiceUnivoco == null || codiceUnivoco.isBlank()) ? null : codiceUnivoco.trim();
            return this;
        }

        public Builder serviziExtra(List<ServizioExtra> servizi) {
            this.serviziExtra.clear();
            if (servizi != null) {
                for (ServizioExtra servizio : servizi) {
                    if (servizio != null && !this.serviziExtra.contains(servizio)) {
                        this.serviziExtra.add(servizio);
                    }
                }
            }
            return this;
        }

        public Builder codiceSconto(CodiceSconto codiceSconto) {
            this.codiceSconto = codiceSconto;
            return this;
        }

        public Builder importoTotale(double importoTotale) {
            if (importoTotale < 0.0) {
                throw new IllegalArgumentException("L'importo totale non puo' essere negativo");
            }
            this.importoTotaleOverride = Math.round(importoTotale * 100.0) / 100.0;
            return this;
        }

        public Builder stato(StatoPrenotazione stato) {
            this.stato = Objects.requireNonNull(stato, "Lo stato prenotazione non puo' essere null");
            return this;
        }

        public Builder timestampCreazione(LocalDateTime timestampCreazione) {
            this.timestampCreazione = Objects.requireNonNull(timestampCreazione, "Il timestamp creazione non puo' essere null");
            return this;
        }

        public Prenotazione build() {
            return new Prenotazione(this);
        }
    }

    public double calcolaImportoBase() {
        return aulaStudio.calcolaTariffaBase(fasciaOraria);
    }

    public double calcolaImportoTotale() {
        PrenotazioneComponent componente = componiComponenteDecorata();
        this.importoTotale = componente.calcolaImporto();
        return this.importoTotale;
    }

    public String getDescrizioneRiepilogo() {
        return componiComponenteDecorata().getDescrizione();
    }

    private PrenotazioneComponent componiComponenteDecorata() {
        PrenotazioneComponent componente = new PrenotazioneBase(this);
        int durataOre = fasciaOraria.calcolaDurataOre();
        for (ServizioExtra servizio : serviziExtra) {
            if (servizio.isTariffaOraria()) {
                componente = new ServizioExtraOrarioDecorator(componente, servizio, durataOre);
            } else {
                componente = new ServizioExtraFissoDecorator(componente, servizio);
            }
        }
        if (codiceSconto != null) {
            componente = new CodiceScontoDecorator(componente, codiceSconto);
        }
        return componente;
    }

    public boolean isModificabile() {
        return stato == StatoPrenotazione.PROVVISORIA;
    }

    public void applicaServizioExtra(ServizioExtra servizio) {
        Objects.requireNonNull(servizio, "Il servizio extra non puo' essere null");
        if (!isModificabile()) {
            throw new IllegalStateException("Impossibile aggiungere servizi extra a una prenotazione non provvisoria");
        }
        if (!servizio.isDisponibile()) {
            throw new IllegalArgumentException("Il servizio extra selezionato non e' disponibile: " + servizio.getNome());
        }
        if (!serviziExtra.contains(servizio)) {
            serviziExtra.add(servizio);
            calcolaImportoTotale();
        }
    }

    public void applicaCodiceSconto(CodiceSconto nuovoCodice) {
        Objects.requireNonNull(nuovoCodice, "Il codice sconto non puo' essere null");
        if (!isModificabile()) {
            throw new IllegalStateException("Impossibile applicare un codice sconto a una prenotazione non provvisoria");
        }
        this.codiceSconto = nuovoCodice;
        calcolaImportoTotale();
    }

    public void azzeraPersonalizzazioni() {
        if (!isModificabile()) {
            throw new IllegalStateException("Impossibile azzerare personalizzazioni di una prenotazione non provvisoria");
        }
        this.serviziExtra.clear();
        this.codiceSconto = null;
        this.importoTotale = calcolaImportoBase();
    }

    public String attivaEGeneraCodice() {
        if (stato != StatoPrenotazione.PROVVISORIA) {
            throw new IllegalStateException("Solo una prenotazione provvisoria puo' essere attivata");
        }
        calcolaImportoTotale();
        this.codiceUnivoco = generaCodiceUnivoco();
        this.stato = StatoPrenotazione.ATTIVA;
        return this.codiceUnivoco;
    }

    private static String generaCodiceUnivoco() {
        StringBuilder sb = new StringBuilder("SH-");
        for (int i = 0; i < LUNGHEZZA_CODICE; i++) {
            int idx = SECURE_RANDOM.nextInt(ALFABETO_CODICE.length());
            sb.append(ALFABETO_CODICE.charAt(idx));
        }
        return sb.toString();
    }

    public boolean isAnnullabileEntroTermini(LocalDateTime istanteCorrente) {
        if (stato != StatoPrenotazione.ATTIVA || istanteCorrente == null) {
            return false;
        }
        LocalDateTime inizioSessione = LocalDateTime.of(dataSessione, fasciaOraria.getOraInizio());
        LocalDateTime limite = inizioSessione.minusHours(ORE_LIMITE_CANCELLAZIONE);
        return !istanteCorrente.isAfter(limite);
    }

    public void annulla() {
        if (stato != StatoPrenotazione.ATTIVA && stato != StatoPrenotazione.PROVVISORIA) {
            throw new IllegalStateException("La prenotazione in stato " + stato + " non puo' essere annullata");
        }
        this.stato = StatoPrenotazione.CANCELLATA;
        aulaStudio.liberaOccupazionePostazione(postazione, dataSessione, fasciaOraria);
    }

    public boolean validaIngresso(LocalDateTime istanteCorrente) {
        if (stato != StatoPrenotazione.ATTIVA || istanteCorrente == null) {
            return false;
        }
        if (!dataSessione.equals(istanteCorrente.toLocalDate())) {
            return false;
        }
        if (!fasciaOraria.includeOrario(istanteCorrente.toLocalTime())) {
            return false;
        }
        this.stato = StatoPrenotazione.COMPLETATA;
        return true;
    }

    public boolean appartieneA(Studente candidato) {
        return candidato != null && studente.equals(candidato);
    }

    public boolean isCompletata() {
        return stato == StatoPrenotazione.COMPLETATA;
    }

    public boolean verificaStato(StatoPrenotazione statoAtteso) {
        return statoAtteso != null && this.stato == statoAtteso;
    }

    public String getIdBozza() {
        return idBozza;
    }

    public String getCodiceUnivoco() {
        return codiceUnivoco;
    }

    public Studente getStudente() {
        return studente;
    }

    public AulaStudio getAulaStudio() {
        return aulaStudio;
    }

    public Postazione getPostazione() {
        return postazione;
    }

    public LocalDate getDataSessione() {
        return dataSessione;
    }

    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    public List<ServizioExtra> getServiziExtra() {
        return Collections.unmodifiableList(serviziExtra);
    }

    public CodiceSconto getCodiceSconto() {
        return codiceSconto;
    }

    public double getImportoTotale() {
        return importoTotale;
    }

    public StatoPrenotazione getStato() {
        return stato;
    }

    public LocalDateTime getTimestampCreazione() {
        return timestampCreazione;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Prenotazione that)) {
            return false;
        }
        return Objects.equals(idBozza, that.idBozza);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idBozza);
    }
}
