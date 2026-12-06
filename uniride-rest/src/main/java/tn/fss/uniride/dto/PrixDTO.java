package tn.fss.uniride.dto;

/** Prix conseillé (reçu du service SOAP Tarification). */
public class PrixDTO {

    private String villeDepart;
    private String destination;
    private int distanceKm;
    private String methode;
    private Double coutCarburantTotal;
    private int nbPlaces;
    private Double prixParPlace;
    private Double co2EconomiseKgParPassager;

    public PrixDTO() { }

    public String getVilleDepart() { return villeDepart; }
    public void setVilleDepart(String villeDepart) { this.villeDepart = villeDepart; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }
    public String getMethode() { return methode; }
    public void setMethode(String methode) { this.methode = methode; }
    public Double getCoutCarburantTotal() { return coutCarburantTotal; }
    public void setCoutCarburantTotal(Double coutCarburantTotal) { this.coutCarburantTotal = coutCarburantTotal; }
    public int getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(int nbPlaces) { this.nbPlaces = nbPlaces; }
    public Double getPrixParPlace() { return prixParPlace; }
    public void setPrixParPlace(Double prixParPlace) { this.prixParPlace = prixParPlace; }
    public Double getCo2EconomiseKgParPassager() { return co2EconomiseKgParPassager; }
    public void setCo2EconomiseKgParPassager(Double co2EconomiseKgParPassager) { this.co2EconomiseKgParPassager = co2EconomiseKgParPassager; }
}
