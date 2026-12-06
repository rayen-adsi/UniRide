package tn.fss.uniride.model;

/** Statistiques affichées sur le profil (dont l'impact écologique). */
public class EtudiantStats {

    private int trajetsPublies;
    private int trajetsPassager;   // trajets où l'étudiant a été passager accepté
    private int passagersTransportes;
    private int kmPartages;
    private Double co2EconomiseKg;
    private int demandesEnAttente;

    public EtudiantStats() { }

    public int getTrajetsPublies() { return trajetsPublies; }
    public void setTrajetsPublies(int trajetsPublies) { this.trajetsPublies = trajetsPublies; }
    public int getTrajetsPassager() { return trajetsPassager; }
    public void setTrajetsPassager(int trajetsPassager) { this.trajetsPassager = trajetsPassager; }
    public int getPassagersTransportes() { return passagersTransportes; }
    public void setPassagersTransportes(int passagersTransportes) { this.passagersTransportes = passagersTransportes; }
    public int getKmPartages() { return kmPartages; }
    public void setKmPartages(int kmPartages) { this.kmPartages = kmPartages; }
    public Double getCo2EconomiseKg() { return co2EconomiseKg; }
    public void setCo2EconomiseKg(Double co2EconomiseKg) { this.co2EconomiseKg = co2EconomiseKg; }
    public int getDemandesEnAttente() { return demandesEnAttente; }
    public void setDemandesEnAttente(int demandesEnAttente) { this.demandesEnAttente = demandesEnAttente; }
}
