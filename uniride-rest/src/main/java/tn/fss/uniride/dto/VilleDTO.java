package tn.fss.uniride.dto;

/** Ville du référentiel (reçue du service SOAP Tarification). */
public class VilleDTO {

    private String code;
    private String nom;
    private java.util.List<String> pointsRdv;

    public VilleDTO() { }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public java.util.List<String> getPointsRdv() { return pointsRdv; }
    public void setPointsRdv(java.util.List<String> pointsRdv) { this.pointsRdv = pointsRdv; }
}
