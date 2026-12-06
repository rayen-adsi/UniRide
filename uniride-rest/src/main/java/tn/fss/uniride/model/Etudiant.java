package tn.fss.uniride.model;

/** Compte étudiant UniRide (table etudiant). Le mot de passe n'est jamais exposé. */
public class Etudiant {

    private int id;
    private String numInscription;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String genre;   // F ou M (fourni par le registre de l'université)
    private String niveau;
    private String filiere;
    private String etablissementCode;
    private String etablissementNom;
    private boolean estConducteur;
    private String voiture;
    private String bio;
    private String dateInscription;

    public Etudiant() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumInscription() { return numInscription; }
    public void setNumInscription(String numInscription) { this.numInscription = numInscription; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getEtablissementCode() { return etablissementCode; }
    public void setEtablissementCode(String etablissementCode) { this.etablissementCode = etablissementCode; }
    public String getEtablissementNom() { return etablissementNom; }
    public void setEtablissementNom(String etablissementNom) { this.etablissementNom = etablissementNom; }
    public boolean isEstConducteur() { return estConducteur; }
    public void setEstConducteur(boolean estConducteur) { this.estConducteur = estConducteur; }
    public String getVoiture() { return voiture; }
    public void setVoiture(String voiture) { this.voiture = voiture; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getDateInscription() { return dateInscription; }
    public void setDateInscription(String dateInscription) { this.dateInscription = dateInscription; }
}
