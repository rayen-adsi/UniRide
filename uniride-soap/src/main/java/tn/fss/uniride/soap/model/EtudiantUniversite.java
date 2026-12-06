package tn.fss.uniride.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Objet métier échangé par le service SOAP RegistreUniversite.
 * JAXB le convertit automatiquement en XML dans l'enveloppe SOAP (et inversement côté client).
 */
@XmlRootElement(name = "etudiantUniversite")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"numInscription", "nom", "prenom", "email", "genre",
        "niveau", "filiere", "codeEtablissement", "nomEtablissement", "statut"})
public class EtudiantUniversite {

    private String numInscription;
    private String nom;
    private String prenom;
    private String email;
    private String genre;            // F ou M
    private String niveau;           // L1..M2, ING1..ING3, DOC
    private String filiere;
    private String codeEtablissement;
    private String nomEtablissement;
    private String statut;           // INSCRIT, SUSPENDU, DIPLOME

    public EtudiantUniversite() { }  // constructeur vide obligatoire pour JAXB

    public String getNumInscription() { return numInscription; }
    public void setNumInscription(String numInscription) { this.numInscription = numInscription; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getCodeEtablissement() { return codeEtablissement; }
    public void setCodeEtablissement(String codeEtablissement) { this.codeEtablissement = codeEtablissement; }
    public String getNomEtablissement() { return nomEtablissement; }
    public void setNomEtablissement(String nomEtablissement) { this.nomEtablissement = nomEtablissement; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + numInscription + ", " + codeEtablissement + ", " + statut + ")";
    }
}
