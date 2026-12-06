package tn.fss.uniride.dto;

/** Corps JSON de POST /api/auth/connexion. */
public class ConnexionRequete {

    private String email;
    private String motDePasse;

    public ConnexionRequete() { }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
