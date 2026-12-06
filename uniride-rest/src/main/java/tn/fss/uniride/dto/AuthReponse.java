package tn.fss.uniride.dto;

/** Réponse d'inscription / connexion : le jeton à renvoyer dans l'en-tête Authorization. */
public class AuthReponse {

    private String token;
    private tn.fss.uniride.model.Etudiant etudiant;

    public AuthReponse() { }

    public AuthReponse(String token, tn.fss.uniride.model.Etudiant etudiant) {
        this.token = token;
        this.etudiant = etudiant;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public tn.fss.uniride.model.Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(tn.fss.uniride.model.Etudiant etudiant) { this.etudiant = etudiant; }
}
