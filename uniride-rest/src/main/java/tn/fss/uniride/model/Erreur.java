package tn.fss.uniride.model;

/** Corps JSON renvoyé en cas d'erreur. */
public class Erreur {

    private int status;
    private String message;
    private String date;

    public Erreur() { }

    public Erreur(int status, String message) {
        this.status = status;
        this.message = message;
        this.date = java.time.LocalDateTime.now().withNano(0).toString();
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
