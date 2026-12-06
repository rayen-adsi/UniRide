package tn.fss.uniride.dto;

/** Réponse simple { action, message } (ex. suppression ou annulation). */
public class Resultat {

    private String action;
    private String message;

    public Resultat() { }

    public Resultat(String action, String message) {
        this.action = action;
        this.message = message;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
