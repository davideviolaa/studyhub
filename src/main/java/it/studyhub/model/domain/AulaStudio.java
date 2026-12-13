package it.studyhub.model.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Entity aggregata di dominio che rappresenta un'aula studio, le sue postazioni,
 * fasce orarie, servizi extra, prenotazioni e recensioni.
 */
public class AulaStudio {

    private static final String MSG_POSTAZIONE_NULL = "La postazione non puo' essere null";
    private static final String MSG_FASCIA_NULL = "La fascia oraria non puo' essere null";

    private final String codiceAula;
    private String nome;
    private String indirizzo;
    private int capienzaMassima;
    private double tariffaOraria;
    private final List<String> serviziInclusi;
    private boolean attiva;

    private final List<Postazione> postazioni;
    private final List<FasciaOraria> fasceOrarie;
    private final List<ServizioExtra> serviziExtra;
    private final List<Prenotazione> prenotazioni;
    private final List<Recensione> recensioni;
    private final Map<SlotOccupazione, Set<String>> occupazioniPerSlot;

    private record SlotOccupazione(LocalDate data, FasciaOraria fascia) {
    }

    public AulaStudio(String codiceAula, String nome, String indirizzo,
                      int capienzaMassima, double tariffaOraria,
                      List<String> serviziInclusi, boolean attiva) {
        this.codiceAula = Objects.requireNonNull(codiceAula, "Il codice aula non puo' essere null")
                .trim().toUpperCase(Locale.ROOT);
        this.nome = Objects.requireNonNull(nome, "Il nome aula non puo' essere null").trim();
        this.indirizzo = Objects.requireNonNull(indirizzo, "L'indirizzo non puo' essere null").trim();
        if (capienzaMassima <= 0) {
            throw new IllegalArgumentException("La capienza massima deve essere positiva");
        }
        if (tariffaOraria < 0.0) {
            throw new IllegalArgumentException("La tariffa oraria non puo' essere negativa");
        }
        this.capienzaMassima = capienzaMassima;
        this.tariffaOraria = arrotondaEuro(tariffaOraria);
        this.serviziInclusi = new ArrayList<>();
        if (serviziInclusi != null) {
            this.serviziInclusi.addAll(serviziInclusi);
        }
        this.attiva = attiva;
        this.postazioni = new ArrayList<>();
        this.fasceOrarie = new ArrayList<>();
        this.serviziExtra = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
        this.recensioni = new ArrayList<>();
        this.occupazioniPerSlot = new HashMap<>();
    }

    public AulaStudio(String codiceAula, String nome, String indirizzo,
                      int capienzaMassima, double tariffaOraria, List<String> serviziInclusi) {
        this(codiceAula, nome, indirizzo, capienzaMassima, tariffaOraria, serviziInclusi, true);
    }

    public boolean verificaDisponibilita(LocalDate data, FasciaOraria fascia) {
        return trovaPostazioneLibera(data, fascia) != null;
    }

    public Postazione trovaPostazioneLibera(LocalDate data, FasciaOraria fascia) {
        if (!attiva || data == null || fascia == null || !fasceOrarie.contains(fascia)) {
            return null;
        }
        Set<String> occupate = occupazioniPerSlot.getOrDefault(
                new SlotOccupazione(data, fascia), Collections.emptySet());
        for (Postazione postazione : postazioni) {
            if (postazione.isDisponibile()
                    && !occupate.contains(postazione.getCodicePostazione().toUpperCase(Locale.ROOT))) {
                return postazione;
            }
        }
        return null;
    }

    public void registraOccupazionePostazione(Postazione postazione, LocalDate data, FasciaOraria fascia) {
        Objects.requireNonNull(postazione, MSG_POSTAZIONE_NULL);
        Objects.requireNonNull(data, "La data non puo' essere null");
        Objects.requireNonNull(fascia, MSG_FASCIA_NULL);
        if (!verificaAppartenenzaPostazione(postazione)) {
            throw new IllegalArgumentException("La postazione non appartiene all'aula " + codiceAula);
        }
        SlotOccupazione key = new SlotOccupazione(data, fascia);
        occupazioniPerSlot.computeIfAbsent(key, k -> new HashSet<>())
                .add(postazione.getCodicePostazione().toUpperCase(Locale.ROOT));
    }

    public void liberaOccupazionePostazione(Postazione postazione, LocalDate data, FasciaOraria fascia) {
        if (postazione == null || data == null || fascia == null) {
            return;
        }
        SlotOccupazione key = new SlotOccupazione(data, fascia);
        Set<String> occupate = occupazioniPerSlot.get(key);
        if (occupate != null) {
            occupate.remove(postazione.getCodicePostazione().toUpperCase(Locale.ROOT));
            if (occupate.isEmpty()) {
                occupazioniPerSlot.remove(key);
            }
        }
    }

    public double calcolaTariffaBase(FasciaOraria fascia) {
        Objects.requireNonNull(fascia, MSG_FASCIA_NULL);
        return arrotondaEuro(tariffaOraria * fascia.calcolaDurataOre() * fascia.getCoefficienteTariffa());
    }

    public List<ServizioExtra> recuperaServiziExtraDisponibili() {
        List<ServizioExtra> disponibili = new ArrayList<>();
        for (ServizioExtra servizio : serviziExtra) {
            if (servizio.isDisponibile()) {
                disponibili.add(servizio);
            }
        }
        return Collections.unmodifiableList(disponibili);
    }

    public String getDettagliLogistici() {
        return nome + " - " + indirizzo + " (Capienza: " + capienzaMassima + " posti)";
    }

    public double calcolaValutazioneMedia() {
        if (recensioni.isEmpty()) {
            return 0.0;
        }
        int somma = 0;
        for (Recensione recensione : recensioni) {
            somma += recensione.getPunteggio();
        }
        return arrotondaEuro((double) somma / recensioni.size());
    }

    public void aggiornaConfigurazione(String nuovoNome, String nuovoIndirizzo, int nuovaCapienza,
                                       double nuovaTariffa, List<String> nuoviServiziInclusi) {
        if (nuovaCapienza <= 0) {
            throw new IllegalArgumentException("La capienza massima deve essere positiva");
        }
        if (nuovaTariffa < 0.0) {
            throw new IllegalArgumentException("La tariffa oraria non puo' essere negativa");
        }
        this.nome = Objects.requireNonNull(nuovoNome, "Il nome aula non puo' essere null").trim();
        this.indirizzo = Objects.requireNonNull(nuovoIndirizzo, "L'indirizzo non puo' essere null").trim();
        this.capienzaMassima = nuovaCapienza;
        this.tariffaOraria = arrotondaEuro(nuovaTariffa);
        this.serviziInclusi.clear();
        if (nuoviServiziInclusi != null) {
            this.serviziInclusi.addAll(nuoviServiziInclusi);
        }
    }

    public void aggiungiOAggiornaPostazione(Postazione postazione) {
        Objects.requireNonNull(postazione, MSG_POSTAZIONE_NULL);
        int idx = postazioni.indexOf(postazione);
        if (idx >= 0) {
            postazioni.set(idx, postazione);
        } else {
            postazioni.add(postazione);
        }
    }

    public void aggiungiOAggiornaFasciaOraria(FasciaOraria fascia) {
        Objects.requireNonNull(fascia, MSG_FASCIA_NULL);
        int idx = fasceOrarie.indexOf(fascia);
        if (idx >= 0) {
            fasceOrarie.set(idx, fascia);
        } else {
            fasceOrarie.add(fascia);
        }
    }

    public void aggiungiOAggiornaServizioExtra(ServizioExtra servizio) {
        Objects.requireNonNull(servizio, "Il servizio extra non puo' essere null");
        int idx = serviziExtra.indexOf(servizio);
        if (idx >= 0) {
            serviziExtra.set(idx, servizio);
        } else {
            serviziExtra.add(servizio);
        }
    }

    public void disattiva() {
        this.attiva = false;
    }

    public void attiva() {
        this.attiva = true;
    }

    public void registraPrenotazione(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione non puo' essere null");
        int idx = prenotazioni.indexOf(prenotazione);
        if (idx >= 0) {
            prenotazioni.set(idx, prenotazione);
        } else {
            prenotazioni.add(prenotazione);
        }
    }

    public void aggiungiRecensione(Recensione recensione) {
        Objects.requireNonNull(recensione, "La recensione non puo' essere null");
        recensioni.add(recensione);
    }

    public List<Prenotazione> recuperaPrenotazioniCronologiche() {
        List<Prenotazione> ordinate = new ArrayList<>(prenotazioni);
        ordinate.sort(Comparator.comparing(Prenotazione::getDataSessione)
                .thenComparing(p -> p.getFasciaOraria().getOraInizio())
                .thenComparing(Prenotazione::getTimestampCreazione));
        return Collections.unmodifiableList(ordinate);
    }

    public boolean verificaAppartenenzaPostazione(Postazione postazione) {
        return postazione != null && postazioni.contains(postazione);
    }

    private static double arrotondaEuro(double valore) {
        return Math.round(valore * 100.0) / 100.0;
    }

    public String getCodiceAula() {
        return codiceAula;
    }

    public String getNome() {
        return nome;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public int getCapienzaMassima() {
        return capienzaMassima;
    }

    public double getTariffaOraria() {
        return tariffaOraria;
    }

    public List<String> getServiziInclusi() {
        return Collections.unmodifiableList(serviziInclusi);
    }

    public boolean isAttiva() {
        return attiva;
    }

    public List<Postazione> getPostazioni() {
        return Collections.unmodifiableList(postazioni);
    }

    public List<FasciaOraria> getFasceOrarie() {
        return Collections.unmodifiableList(fasceOrarie);
    }

    public List<ServizioExtra> getServiziExtra() {
        return Collections.unmodifiableList(serviziExtra);
    }

    public List<Recensione> getRecensioni() {
        return Collections.unmodifiableList(recensioni);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AulaStudio that)) {
            return false;
        }
        return Objects.equals(codiceAula, that.codiceAula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codiceAula);
    }
}
