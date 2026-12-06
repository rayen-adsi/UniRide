package tn.fss.uniride.model;

/** Demande de réservation (table demande). ACCEPTEE = réservation confirmée. */
public class Demande {

    private int id;
    private int trajetId;
    private int passagerId;
    private String passagerNom;
    private String passagerGenre;
    private String passagerEtablissement;
    private String passagerTelephone;   // visible seulement si la demande est acceptée
    private int nbPlaces;
    private String message;
    private String statut;   // EN_ATTENTE, ACCEPTEE, REFUSEE, ANNULEE
    private String dateDemande;
    private String dateReponse;
    private String villeDepart;
    private String destination;
    private String dateDepart;
    private String heureDepart;
    private String pointRdv;
    private Double prix;
    private int conducteurId;
    private String conducteurNom;
    private String conducteurVoiture;
    private String conducteurTelephone;   // visible seulement si la demande est acceptée
    private String trajetStatut;

    public Demande() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTrajetId() { return trajetId; }
    public void setTrajetId(int trajetId) { this.trajetId = trajetId; }
    public int getPassagerId() { return passagerId; }
    public void setPassagerId(int passagerId) { this.passagerId = passagerId; }
    public String getPassagerNom() { return passagerNom; }
    public void setPassagerNom(String passagerNom) { this.passagerNom = passagerNom; }
    public String getPassagerGenre() { return passagerGenre; }
    public void setPassagerGenre(String passagerGenre) { this.passagerGenre = passagerGenre; }
    public String getPassagerEtablissement() { return passagerEtablissement; }
    public void setPassagerEtablissement(String passagerEtablissement) { this.passagerEtablissement = passagerEtablissement; }
    public String getPassagerTelephone() { return passagerTelephone; }
    public void setPassagerTelephone(String passagerTelephone) { this.passagerTelephone = passagerTelephone; }
    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getDateDemande() { return dateDemande; }
    public void setDateDemande(String dateDemande) { this.dateDemande = dateDemande; }
    public String getDateReponse() { return dateReponse; }
    public void setDateReponse(String dateReponse) { this.dateReponse = dateReponse; }
    public String getVilleDepart() { return villeDepart; }
    public void setVilleDepart(String villeDepart) { this.villeDepart = villeDepart; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDateDepart() { return dateDepart; }
    public void setDateDepart(String dateDepart) { this.dateDepart = dateDepart; }
    public String getHeureDepart() { return heureDepart; }
    public void setHeureDepart(String heureDepart) { this.heureDepart = heureDepart; }
    public String getPointRdv() { return pointRdv; }
    public void setPointRdv(String pointRdv) { this.pointRdv = pointRdv; }
    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }
    public int getConducteurId() { return conducteurId; }
    public void setConducteurId(int conducteurId) { this.conducteurId = conducteurId; }
    public String getConducteurNom() { return conducteurNom; }
    public void setConducteurNom(String conducteurNom) { this.conducteurNom = conducteurNom; }
    public String getConducteurVoiture() { return conducteurVoiture; }
    public void setConducteurVoiture(String conducteurVoiture) { this.conducteurVoiture = conducteurVoiture; }
    public String getConducteurTelephone() { return conducteurTelephone; }
    public void setConducteurTelephone(String conducteurTelephone) { this.conducteurTelephone = conducteurTelephone; }
    public String getTrajetStatut() { return trajetStatut; }
    public void setTrajetStatut(String trajetStatut) { this.trajetStatut = trajetStatut; }
}
