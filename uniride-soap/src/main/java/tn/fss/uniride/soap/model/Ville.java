package tn.fss.uniride.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ville", propOrder = {"code", "nom", "latitude", "longitude", "pointsRdv"})
public class Ville {
    private String code;
    private String nom;
    private double latitude;
    private double longitude;
    @XmlElement(name = "pointRdv")
    private List<String> pointsRdv = new ArrayList<>();

    public Ville() { }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public List<String> getPointsRdv() { return pointsRdv; }
    public void setPointsRdv(List<String> pointsRdv) { this.pointsRdv = pointsRdv; }
}
