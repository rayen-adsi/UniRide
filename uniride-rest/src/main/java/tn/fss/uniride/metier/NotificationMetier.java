package tn.fss.uniride.metier;

import tn.fss.uniride.dao.MessageDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dto.Compteur;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Notification;
import tn.fss.uniride.util.Transaction;

import java.sql.SQLException;
import java.util.List;

/** Notifications internes : lecture, compteurs, marquage comme lue, suppression. */
public class NotificationMetier {

    private final NotificationDao notificationDao = new NotificationDao();
    private final MessageDao messageDao = new MessageDao();

    public List<Notification> lister(int etudiantId, boolean nonLues) throws SQLException {
        return Transaction.lecture(c -> notificationDao.lister(c, etudiantId, nonLues));
    }

    /** Appelé toutes les quelques secondes par l'interface (actualisation périodique). */
    public Compteur compteur(int etudiantId) throws SQLException {
        return Transaction.lecture(c -> new Compteur(
                notificationDao.compterNonLues(c, etudiantId),
                messageDao.compterNonLus(c, etudiantId)));
    }

    public void marquerLue(int etudiantId, int notificationId) throws SQLException {
        int n = Transaction.executer(c -> notificationDao.marquerLue(c, notificationId, etudiantId));
        if (n == 0) {
            throw MetierException.notFound("Notification introuvable.");
        }
    }

    public int toutMarquerLu(int etudiantId) throws SQLException {
        return Transaction.executer(c -> notificationDao.toutMarquerLu(c, etudiantId));
    }

    public void supprimer(int etudiantId, int notificationId) throws SQLException {
        int n = Transaction.executer(c -> notificationDao.supprimer(c, notificationId, etudiantId));
        if (n == 0) {
            throw MetierException.notFound("Notification introuvable.");
        }
    }
}
