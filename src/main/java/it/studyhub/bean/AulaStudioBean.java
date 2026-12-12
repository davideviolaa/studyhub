package it.studyhub.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bean dati per un'aula studio scambiato tra Boundary e Controller (BCE).
 */
public class AulaStudioBean {

    private String codiceAula;
    private String nome;
    private String indirizzo;
    private int capienzaMassima;
    private double tariffaOraria;
    private List<String> serviziInclusi = new ArrayList<>();
    private List<FasciaOrariaBean> fasceOrarie = new ArrayList<>();
    private boolean attiva;

    public String getCodiceAula() {
        return codiceAula;
    }

    public void setCodiceAula(String codiceAula) {
        this.codiceAula = codiceAula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    public int getCapienzaMassima() {
        return capienzaMassima;
    }

    public void setCapienzaMassima(int capienzaMassima) {
        this.capienzaMassima = capienzaMassima;
    }

    public double getTariffaOraria() {
        return tariffaOraria;
    }

    public void setTariffaOraria(double tariffaOraria) {
        this.tariffaOraria = tariffaOraria;
    }

    public List<String> getServiziInclusi() {
        return Collections.unmodifiableList(serviziInclusi);
    }

    public void setServiziInclusi(List<String> serviziInclusi) {
        this.serviziInclusi = serviziInclusi == null ? new ArrayList<>() : new ArrayList<>(serviziInclusi);
    }

    public List<FasciaOrariaBean> getFasceOrarie() {
        return Collections.unmodifiableList(fasceOrarie);
    }

    public void setFasceOrarie(List<FasciaOrariaBean> fasceOrarie) {
        this.fasceOrarie = fasceOrarie == null ? new ArrayList<>() : new ArrayList<>(fasceOrarie);
    }

    public boolean isAttiva() {
        return attiva;
    }

    public void setAttiva(boolean attiva) {
        this.attiva = attiva;
    }
}
