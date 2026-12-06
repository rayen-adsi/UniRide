package tn.fss.uniride.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "etablissement", propOrder = {"code", "nom", "ville", "domaineEmail", "nombreEtudiants"})
public class Etablissement {
    private String code;
    private String nom;
    private String ville;
    private String domaineEmail;
    private int nombreEtudiants;   // calculé avec XPath count()

    public Etablissement() { }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getDomaineEmail() { return domaineEmail; }
    public void setDomaineEmail(String domaineEmail) { this.domaineEmail = domaineEmail; }
    public int getNombreEtudiants() { return nombreEtudiants; }
    public void setNombreEtudiants(int nombreEtudiants) { this.nombreEtudiants = nombreEtudiants; }
}
