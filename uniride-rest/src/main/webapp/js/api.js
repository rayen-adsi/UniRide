/* =====================================================================
   api.js — communication avec le service REST UniRide (fetch + JSON)
   Toutes les requêtes passent par la fonction api(), qui :
     - ajoute l'en-tête Authorization: Bearer <jeton> si l'étudiant est connecté
     - convertit le corps en JSON
     - transforme les erreurs HTTP en exceptions avec le message du serveur
   ===================================================================== */

// Si la page est servie par Tomcat (/uniride/...), on appelle l'API sur la même origine.
// Sinon (fichier ouvert directement ou Live Server), on vise Tomcat sur le port 8080.
const API_BASE = location.pathname.startsWith("/uniride")
    ? "/uniride/api"
    : "http://localhost:8080/uniride/api";

const Session = {
    lire(cle) {
        try { return JSON.parse(localStorage.getItem("uniride." + cle)); } catch (e) { return null; }
    },
    ecrire(cle, valeur) {
        try { localStorage.setItem("uniride." + cle, JSON.stringify(valeur)); } catch (e) { /* stockage indisponible */ }
    },
    effacer() {
        try { localStorage.removeItem("uniride.token"); localStorage.removeItem("uniride.etudiant"); } catch (e) { }
    },
    get token() { return this.lire("token"); },
    get etudiant() { return this.lire("etudiant"); },
    get connecte() { return !!this.lire("token"); },
    ouvrir(reponse) {           // reponse = { token, etudiant } renvoyé par /auth/connexion ou /auth/inscription
        this.ecrire("token", reponse.token);
        this.ecrire("etudiant", reponse.etudiant);
    }
};

class ApiErreur extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

async function api(methode, chemin, corps) {
    const options = { method: methode, headers: { "Accept": "application/json" } };
    if (corps !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(corps);
    }
    if (Session.token) {
        options.headers["Authorization"] = "Bearer " + Session.token;
    }

    let reponse;
    try {
        reponse = await fetch(API_BASE + chemin, options);
    } catch (e) {
        throw new ApiErreur(0, "Serveur injoignable. Vérifie que Tomcat est démarré.");
    }

    if (reponse.status === 204) return null;                       // No Content
    const texte = await reponse.text();
    let donnees = null;
    try { donnees = texte ? JSON.parse(texte) : null; } catch (e) { donnees = { message: texte }; }

    if (!reponse.ok) {
        if (reponse.status === 401 && Session.connecte && !chemin.startsWith("/auth/")) {
            Session.effacer();                                       // jeton expiré -> retour à la connexion
            setTimeout(() => { location.hash = "#/connexion"; }, 50);
        }
        throw new ApiErreur(reponse.status, (donnees && donnees.message) || ("Erreur HTTP " + reponse.status));
    }
    return donnees;
}

/* Raccourcis lisibles, un par endpoint REST */
const API = {
    // Authentification
    inscription: (d) => api("POST", "/auth/inscription", d),
    connexion: (d) => api("POST", "/auth/connexion", d),
    deconnexion: () => api("POST", "/auth/deconnexion"),
    moi: () => api("GET", "/auth/moi"),
    // Profil
    modifierProfil: (d) => api("PUT", "/etudiants/moi", d),
    supprimerCompte: () => api("DELETE", "/etudiants/moi"),
    stats: () => api("GET", "/etudiants/moi/stats"),
    profilPublic: (id) => api("GET", "/etudiants/" + id),
    // Référentiels (fournis par les services SOAP, exposés en JSON)
    villes: () => api("GET", "/referentiel/villes"),
    etablissements: () => api("GET", "/referentiel/etablissements"),
    prix: (dep, dest, places) => api("GET", `/referentiel/prix?depart=${encodeURIComponent(dep)}&destination=${encodeURIComponent(dest)}&places=${places}`),
    // Trajets
    rechercher: (f) => api("GET", "/trajets?" + new URLSearchParams(Object.entries(f).filter(([, v]) => v !== "" && v != null)).toString()),
    trajet: (id) => api("GET", "/trajets/" + id),
    mesTrajets: () => api("GET", "/trajets/mes"),
    publier: (t) => api("POST", "/trajets", t),
    modifierTrajet: (id, t) => api("PUT", "/trajets/" + id, t),
    supprimerTrajet: (id) => api("DELETE", "/trajets/" + id),
    // Demandes
    demandesDuTrajet: (id) => api("GET", `/trajets/${id}/demandes`),
    demander: (id, d) => api("POST", `/trajets/${id}/demandes`, d),
    mesDemandes: () => api("GET", "/demandes/mes"),
    demande: (id) => api("GET", "/demandes/" + id),
    repondre: (id, statut) => api("PUT", "/demandes/" + id, { statut }),
    annulerDemande: (id) => api("DELETE", "/demandes/" + id),
    // Messagerie
    conversations: () => api("GET", "/conversations"),
    messages: (demandeId, apres) => api("GET", `/demandes/${demandeId}/messages?apres=${apres || 0}`),
    envoyer: (demandeId, contenu) => api("POST", `/demandes/${demandeId}/messages`, { contenu }),
    // Notifications
    notifications: (nonLues) => api("GET", "/notifications" + (nonLues ? "?nonLues=true" : "")),
    compteur: () => api("GET", "/notifications/compteur"),
    lireNotif: (id) => api("PUT", "/notifications/" + id),
    toutLire: () => api("PUT", "/notifications/lues"),
    supprimerNotif: (id) => api("DELETE", "/notifications/" + id)
};
