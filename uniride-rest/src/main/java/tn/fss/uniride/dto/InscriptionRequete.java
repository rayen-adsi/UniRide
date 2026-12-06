package tn.fss.uniride.dto;

/** Corps JSON de POST /api/auth/inscription. */
public class InscriptionRequete {

    private String numInscription;
    private String email;
    private String motDePasse;
    private String telephone;
    private boolean estConducteur;
    private String voiture;

    public InscriptionRequete() { }

    public String getNumInscription() { return numInscription; }
    public void setNumInscription(String numInscription) { this.numInscription = numInscription; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public boolean isEstConducteur() { return estConducteur; }
    public void setEstConducteur(boolean estConducteur) { this.estConducteur = estConducteur; }
    public String getVoiture() { return voiture; }
    public void setVoiture(String voiture) { this.voiture = voiture; }
}
