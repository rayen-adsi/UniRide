package tn.fss.uniride.metier;

import tn.fss.uniride.dao.EtudiantDao;
import tn.fss.uniride.dao.JetonDao;
import tn.fss.uniride.dao.NotificationDao;
import tn.fss.uniride.dto.AuthReponse;
import tn.fss.uniride.dto.ConnexionRequete;
import tn.fss.uniride.dto.InscriptionRequete;
import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.model.Etudiant;
import tn.fss.uniride.service.soap.RegistreClient;
import tn.fss.uniride.soapclient.universite.EtudiantUniversite;
import tn.fss.uniride.util.Config;
import tn.fss.uniride.util.MotDePasseUtil;
import tn.fss.uniride.util.Transaction;
import tn.fss.uniride.util.Verif;

import java.sql.SQLException;

/** Inscription (avec vérification SOAP), connexion et déconnexion. */
public class AuthMetier {

    private final EtudiantDao etudiantDao = new EtudiantDao();
    private final JetonDao jetonDao = new JetonDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public AuthReponse inscrire(InscriptionRequete r) throws SQLException {
        if (r == null) {
            throw MetierException.badRequest("Corps de la requête manquant.");
        }
        String num = Verif.requis(r.getNumInscription(), "numéro d'inscription");
        String email = Verif.requis(r.getEmail(), "email").toLowerCase();
        String mdp = Verif.requis(r.getMotDePasse(), "mot de passe");
        if (!num.matches("[0-9]{8}")) {
            throw MetierException.badRequest("Le numéro d'inscription doit contenir exactement 8 chiffres.");
        }
        if (!email.matches("[a-z0-9._\\-]+@[a-z0-9\\-]+(\\.[a-z0-9\\-]+)+")) {
            throw MetierException.badRequest("Adresse email invalide.");
        }
        Verif.longueur(mdp, 6, 64, "mot de passe");
        String tel = validerTelephone(r.getTelephone());
        String voiture = Verif.optionnel(r.getVoiture(), 80, "voiture");
        if (r.isEstConducteur() && voiture == null) {
            throw MetierException.badRequest("Indique ta voiture (marque, modèle, couleur) pour être conducteur.");
        }

        if (Transaction.lecture(c -> etudiantDao.existe(c, num, email))) {
            throw MetierException.conflict("Un compte UniRide existe déjà avec ce numéro d'inscription ou cet email.");
        }

        // ===== Appel du service SOAP de l'université (via le proxy généré) =====
        EtudiantUniversite officiel = RegistreClient.verifierEtudiant(num, email);

        Etudiant e = new Etudiant();
        e.setNumInscription(officiel.getNumInscription());
        e.setNom(officiel.getNom());
        e.setPrenom(officiel.getPrenom());
        e.setEmail(officiel.getEmail());
        e.setGenre(officiel.getGenre());
        e.setNiveau(officiel.getNiveau());
        e.setFiliere(officiel.getFiliere());
        e.setEtablissementCode(officiel.getCodeEtablissement());
        e.setEtablissementNom(officiel.getNomEtablissement());
        e.setTelephone(tel);
        e.setEstConducteur(r.isEstConducteur());
        e.setVoiture(r.isEstConducteur() ? voiture : null);

        return Transaction.executer(c -> {
            int id = etudiantDao.inserer(c, e, MotDePasseUtil.hacher(mdp));
            notificationDao.inserer(c, id, "BIENVENUE", "Bienvenue sur UniRide " + e.getPrenom() + " ! 🚗",
                    "Ton statut d'étudiant(e) à " + e.getEtablissementCode()
                            + " a été vérifié par l'université. Bonne route !", null);
            String token = jetonDao.creer(c, id, Config.getInt("jeton.duree.jours", 7));
            return new AuthReponse(token, etudiantDao.trouverParId(c, id));
        });
    }

    public AuthReponse connecter(ConnexionRequete r) throws SQLException {
        if (r == null) {
            throw MetierException.badRequest("Corps de la requête manquant.");
        }
        String email = Verif.requis(r.getEmail(), "email").toLowerCase();
        String mdp = Verif.requis(r.getMotDePasse(), "mot de passe");
        return Transaction.executer(c -> {
            Etudiant e = etudiantDao.trouverParEmail(c, email);
            if (e == null || !MotDePasseUtil.verifier(mdp, etudiantDao.motDePasseHache(c, e.getId()))) {
                throw MetierException.unauthorized("Email ou mot de passe incorrect.");
            }
            String token = jetonDao.creer(c, e.getId(), Config.getInt("jeton.duree.jours", 7));
            return new AuthReponse(token, e);
        });
    }

    public void deconnecter(String token) throws SQLException {
        Transaction.executer(c -> {
            jetonDao.supprimer(c, token);
            return null;
        });
    }

    /** Utilisé par le filtre d'authentification. */
    public Integer etudiantDuJeton(String token) throws SQLException {
        return Transaction.lecture(c -> jetonDao.trouverEtudiantId(c, token));
    }

    static String validerTelephone(String tel) {
        String t = Verif.optionnel(tel, 20, "téléphone");
        if (t != null && !t.matches("[0-9 +]{8,20}")) {
            throw MetierException.badRequest("Numéro de téléphone invalide (8 chiffres minimum).");
        }
        return t;
    }
}
