package tn.fss.uniride.model;

/** Résumé d'une conversation (une demande acceptée) pour la liste des messages. */
public class Conversation {

    private int demandeId;
    private int trajetId;
    private String villeDepart;
    private String destination;
    private String dateDepart;
    private String heureDepart;
    private int autreId;   // id de l'autre participant
    private String autreNom;
    private String monRole;   // CONDUCTEUR ou PASSAGER
    private String statut;   // statut de la demande
    private String dernierMessage;
    private String dateDernierMessage;
    private int nonLus;

    public Conversation() { }

    public int getDemandeId() { return demandeId; }
    public void setDemandeId(int demandeId) { this.demandeId = demandeId; }
    public int getTrajetId() { return trajetId; }
    public void setTrajetId(int trajetId) { this.trajetId = trajetId; }
    public String getVilleDepart() { return villeDepart; }
    public void setVilleDepart(String villeDepart) { this.villeDepart = villeDepart; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDateDepart() { return dateDepart; }
    public void setDateDepart(String dateDepart) { this.dateDepart = dateDepart; }
    public String getHeureDepart() { return heureDepart; }
    public void setHeureDepart(String heureDepart) { this.heureDepart = heureDepart; }
    public int getAutreId() { return autreId; }
    public void setAutreId(int autreId) { this.autreId = autreId; }
    public String getAutreNom() { return autreNom; }
    public void setAutreNom(String autreNom) { this.autreNom = autreNom; }
    public String getMonRole() { return monRole; }
    public void setMonRole(String monRole) { this.monRole = monRole; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getDernierMessage() { return dernierMessage; }
    public void setDernierMessage(String dernierMessage) { this.dernierMessage = dernierMessage; }
    public String getDateDernierMessage() { return dateDernierMessage; }
    public void setDateDernierMessage(String dateDernierMessage) { this.dateDernierMessage = dateDernierMessage; }
    public int getNonLus() { return nonLus; }
    public void setNonLus(int nonLus) { this.nonLus = nonLus; }
}
