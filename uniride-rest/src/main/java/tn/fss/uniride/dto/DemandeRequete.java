package tn.fss.uniride.dto;

/** Corps JSON de POST /api/trajets/{id}/demandes. */
public class DemandeRequete {

    private int nbPlaces;
    private String message;

    public DemandeRequete() { }

    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
