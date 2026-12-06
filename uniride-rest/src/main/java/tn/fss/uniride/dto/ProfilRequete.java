package tn.fss.uniride.dto;

/** Corps JSON de PUT /api/etudiants/moi (champs modifiables du profil). */
public class ProfilRequete {

    private String telephone;
    private boolean estConducteur;
    private String voiture;
    private String bio;

    public ProfilRequete() { }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public boolean isEstConducteur() { return estConducteur; }
    public void setEstConducteur(boolean estConducteur) { this.estConducteur = estConducteur; }
    public String getVoiture() { return voiture; }
    public void setVoiture(String voiture) { this.voiture = voiture; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}
