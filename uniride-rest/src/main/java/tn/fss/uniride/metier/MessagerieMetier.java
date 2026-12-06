package tn.fss.uniride.metier;

import tn.fss.uniride.dao.DemandeDao;
import tn.fss.uniride.dao.MessageDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dto.MessageRequete;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Demande;
import tn.fss.uniride.model.Message;
import tn.fss.uniride.util.Transaction;
import tn.fss.uniride.util.Verif;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Messagerie privée conducteur <-> passager, ouverte uniquement après acceptation de la demande.
 * L'interface interroge régulièrement GET /demandes/{id}/messages?apres=X (actualisation périodique, sans WebSocket).
 */
public class MessagerieMetier {

    private final DemandeDao demandeDao = new DemandeDao();
    private final MessageDao messageDao = new MessageDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public List<Message> lister(int etudiantId, int demandeId, int apresId) throws SQLException {
        return Transaction.executer(c -> {
            Demande d = verifierAcces(c, etudiantId, demandeId);
            if ("EN_ATTENTE".equals(d.getStatut()) || "REFUSEE".equals(d.getStatut())) {
                throw MetierException.forbidden("La messagerie s'ouvre quand le conducteur accepte la demande.");
            }
            List<Message> messages = messageDao.lister(c, demandeId, apresId);
            messageDao.marquerLus(c, demandeId, etudiantId);
            notificationDao.marquerMessagesLus(c, etudiantId, demandeId);
            return messages;
        });
    }

    public Message envoyer(int etudiantId, int demandeId, MessageRequete r) throws SQLException {
        String contenu = Verif.requis(r == null ? null : r.getContenu(), "message");
        Verif.longueur(contenu, 1, 1000, "message");
        return Transaction.executer(c -> {
            Demande d = verifierAcces(c, etudiantId, demandeId);
            if (!"ACCEPTEE".equals(d.getStatut())) {
                throw MetierException.conflict("Cette conversation est fermée (demande " + Verif.libelle(d.getStatut()) + ").");
            }
            int id = messageDao.inserer(c, demandeId, etudiantId, contenu);

            boolean jeSuisConducteur = d.getConducteurId() == etudiantId;
            int destinataire = jeSuisConducteur ? d.getPassagerId() : d.getConducteurId();
            String moi = jeSuisConducteur ? d.getConducteurNom() : d.getPassagerNom();
            notificationDao.supprimerMessagesNonLus(c, destinataire, demandeId);
            notificationDao.inserer(c, destinataire, "NOUVEAU_MESSAGE", "Nouveau message 💬",
                    moi.split(" ")[0] + " : " + (contenu.length() > 80 ? contenu.substring(0, 80) + "…" : contenu),
                    demandeId);

            return messageDao.lister(c, demandeId, id - 1).get(0);
        });
    }

    private Demande verifierAcces(Connection c, int etudiantId, int demandeId) throws SQLException {
        Demande d = demandeDao.trouverParId(c, demandeId);
        if (d == null) {
            throw MetierException.notFound("Conversation introuvable.");
        }
        if (d.getPassagerId() != etudiantId && d.getConducteurId() != etudiantId) {
            throw MetierException.forbidden("Tu ne participes pas à cette conversation.");
        }
        return d;
    }
}
