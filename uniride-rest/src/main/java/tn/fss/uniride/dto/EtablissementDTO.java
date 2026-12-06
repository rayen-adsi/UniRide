package tn.fss.uniride.dto;

/** Établissement (reçu du service SOAP RegistreUniversite). */
public class EtablissementDTO {

    private String code;
    private String nom;
    private String domaineEmail;
    private int nombreEtudiants;

    public EtablissementDTO() { }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDomaineEmail() { return domaineEmail; }
    public void setDomaineEmail(String domaineEmail) { this.domaineEmail = domaineEmail; }
    public int getNombreEtudiants() { return nombreEtudiants; }
    public void setNombreEtudiants(int nombreEtudiants) { this.nombreEtudiants = nombreEtudiants; }
}
