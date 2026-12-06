package tn.fss.uniride.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/** Résultat du calcul de prix renvoyé par le service SOAP Tarification. */
@XmlRootElement(name = "prixConseille")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"villeDepart", "destination", "distanceKm", "methode",
        "coutCarburantTotal", "nbPlaces", "prixParPlace", "co2EconomiseKgParPassager"})
public class PrixConseille {
    private String villeDepart;
    private String destination;
    private int distanceKm;
    private String methode;                 // DIRECTE (distance connue) ou ESTIMEE (calcul GPS)
    private double coutCarburantTotal;      // en dinars
    private int nbPlaces;
    private double prixParPlace;            // en dinars, arrondi à 0,5 DT
    private double co2EconomiseKgParPassager;

    public PrixConseille() { }

    public String getVilleDepart() { return villeDepart; }
    public void setVilleDepart(String villeDepart) { this.villeDepart = villeDepart; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }
    public String getMethode() { return methode; }
    public void setMethode(String methode) { this.methode = methode; }
    public double getCoutCarburantTotal() { return coutCarburantTotal; }
    public void setCoutCarburantTotal(double coutCarburantTotal) { this.coutCarburantTotal = coutCarburantTotal; }
    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }
    public double getPrixParPlace() { return prixParPlace; }
    public void setPrixParPlace(double prixParPlace) { this.prixParPlace = prixParPlace; }
    public double getCo2EconomiseKgParPassager() { return co2EconomiseKgParPassager; }
    public void setCo2EconomiseKgParPassager(double v) { this.co2EconomiseKgParPassager = v; }
}
