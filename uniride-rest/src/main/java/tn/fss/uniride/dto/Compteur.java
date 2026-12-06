package tn.fss.uniride.dto;

/** Compteurs affichés sur la cloche et l'icône messages. */
public class Compteur {

    private int notifications;
    private int messages;

    public Compteur() { }

    public Compteur(int notifications, int messages) {
        this.notifications = notifications;
        this.messages = messages;
    }

    public int getNotifications() { return notifications; }
    public void setNotifications(int notifications) { this.notifications = notifications; }
    public int getMessages() { return messages; }
    public void setMessages(int messages) { this.messages = messages; }
}
