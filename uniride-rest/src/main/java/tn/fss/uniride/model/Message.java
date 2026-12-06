package tn.fss.uniride.model;

/** Message privé d'une conversation (table message). */
public class Message {

    private int id;
    private int demandeId;
    private int expediteurId;
    private String expediteurNom;
    private String contenu;
    private String dateEnvoi;
    private boolean lu;

    public Message() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getDemandeId() { return demandeId; }
    public void setDemandeId(int demandeId) { this.demandeId = demandeId; }
    public int getExpediteurId() { return expediteurId; }
    public void setExpediteurId(int expediteurId) { this.expediteurId = expediteurId; }
    public String getExpediteurNom() { return expediteurNom; }
    public void setExpediteurNom(String expediteurNom) { this.expediteurNom = expediteurNom; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(String dateEnvoi) { this.dateEnvoi = dateEnvoi; }
    public boolean isLu() { return lu; }
    public void setLu(boolean lu) { this.lu = lu; }
}
