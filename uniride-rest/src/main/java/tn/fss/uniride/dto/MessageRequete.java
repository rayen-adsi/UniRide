package tn.fss.uniride.dto;

/** Corps JSON de POST /api/demandes/{id}/messages. */
public class MessageRequete {

    private String contenu;

    public MessageRequete() { }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
}
