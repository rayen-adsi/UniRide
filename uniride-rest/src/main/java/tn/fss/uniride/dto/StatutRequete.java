package tn.fss.uniride.dto;

/** Corps JSON de PUT /api/demandes/{id} : { "statut": "ACCEPTEE" } ou "REFUSEE". */
public class StatutRequete {

    private String statut;

    public StatutRequete() { }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
