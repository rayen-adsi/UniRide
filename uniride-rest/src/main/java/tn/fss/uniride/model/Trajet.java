package tn.fss.uniride.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/** Annonce de covoiturage (table trajet + infos du conducteur). */
@XmlRootElement(name = "trajet")   // permet aussi une réponse en XML (JAXB)
@XmlAccessorType(XmlAccessType.FIELD)
public class Trajet {

    private int id;
    private int conducteurId;
    private String conducteurNom;
    private String conducteurGenre;
    private String conducteurVoiture;
    private String conducteurEtablissement;
    private String villeDepart;
    private String destination;
    private String pointRdv;
    private String dateDepart;   // AAAA-MM-JJ
    private String heureDepart;   // HH:MM
    private int placesTotal;
    private int placesDisponibles;
    private Double prix;   // null = gratuit / à discuter
    private Double prixConseille;   // calculé par le service SOAP Tarification
    private Integer distanceKm;
    private String description;
    private boolean entreEtudiantes;   // trajet réservé aux étudiantes
    private String statut;   // ACTIF, ANNULE, TERMINE
    private String dateCreation;
    private int demandesEnAttente;   // utile pour le tableau de bord conducteur

    public Trajet() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getConducteurId() { return conducteurId; }
    public void setConducteurId(int conducteurId) { this.conducteurId = conducteurId; }
    public String getConducteurNom() { return conducteurNom; }
    public void setConducteurNom(String conducteurNom) { this.conducteurNom = conducteurNom; }
    public String getConducteurGenre() { return conducteurGenre; }
    public void setConducteurGenre(String conducteurGenre) { this.conducteurGenre = conducteurGenre; }
    public String getConducteurVoiture() { return conducteurVoiture; }
    public void setConducteurVoiture(String conducteurVoiture) { this.conducteurVoiture = conducteurVoiture; }
    public String getConducteurEtablissement() { return conducteurEtablissement; }
    public void setConducteurEtablissement(String conducteurEtablissement) { this.conducteurEtablissement = conducteurEtablissement; }
    public String getVilleDepart() { return villeDepart; }
    public void setVilleDepart(String villeDepart) { this.villeDepart = villeDepart; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getPointRdv() { return pointRdv; }
    public void setPointRdv(String pointRdv) { this.pointRdv = pointRdv; }
    public String getDateDepart() { return dateDepart; }
    public void setDateDepart(String dateDepart) { this.dateDepart = dateDepart; }
    public String getHeureDepart() { return heureDepart; }
    public void setHeureDepart(String heureDepart) { this.heureDepart = heureDepart; }
    public int getPlacesTotal() { return placesTotal; }
    public void setPlacesTotal(int placesTotal) { this.placesTotal = placesTotal; }
    public int getPlacesDisponibles() { return placesDisponibles; }
    public void setPlacesDisponibles(int placesDisponibles) { this.placesDisponibles = placesDisponibles; }
    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }
    public Double getPrixConseille() { return prixConseille; }
    public void setPrixConseille(Double prixConseille) { this.prixConseille = prixConseille; }
    public Integer getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Integer distanceKm) { this.distanceKm = distanceKm; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isEntreEtudiantes() { return entreEtudiantes; }
    public void setEntreEtudiantes(boolean entreEtudiantes) { this.entreEtudiantes = entreEtudiantes; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getDateCreation() { return dateCreation; }
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }
    public int getDemandesEnAttente() { return demandesEnAttente; }
    public void setDemandesEnAttente(int demandesEnAttente) { this.demandesEnAttente = demandesEnAttente; }
}
