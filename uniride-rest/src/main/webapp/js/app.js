/* =====================================================================
   app.js — routeur (navigation par #hash), barre de navigation
   et actualisation périodique des compteurs (notifications / messages).
   ===================================================================== */

const ROUTES = [
    // [motif, fonction de page, connexion requise ?]
    [/^\/?$/, pageAccueil, false],
    [/^\/connexion$/, pageConnexion, false],
    [/^\/inscription$/, pageInscription, false],
    [/^\/trajets$/, pageTrajets, false],
    [/^\/trajet\/(\d+)$/, pageTrajet, false],
    [/^\/publier$/, pagePublier, true],
    [/^\/publier\/(\d+)$/, pagePublier, true],
    [/^\/mes-trajets$/, pageMesTrajets, true],
    [/^\/mes-demandes$/, pageMesDemandes, true],
    [/^\/messages$/, pageMessages, true],
    [/^\/messages\/(\d+)$/, pageMessages, true],
    [/^\/notifications$/, pageNotifications, true],
    [/^\/profil$/, pageProfil, true]
];

const App = {
    nettoyage: null,            // fonction fournie par la page courante (arrêt des minuteries)
    derniersCompteurs: { notifications: -1, messages: -1 },
    minuterie: null,

    async router() {
        if (this.nettoyage) { try { this.nettoyage(); } catch (e) { } this.nettoyage = null; }
        $("#nav").classList.remove("ouvert");

        const brut = location.hash.slice(1) || "/";
        const [chemin, chaineQuery = ""] = brut.split("?");
        const query = Object.fromEntries(new URLSearchParams(chaineQuery));
        const racine = $("#app");

        for (const [motif, page, protegee] of ROUTES) {
            const m = chemin.match(motif);
            if (!m) continue;
            if (protegee && !Session.connecte) {
                toast("info", "Connecte-toi d'abord 🔐");
                location.hash = "#/connexion";
                return;
            }
            if ((page === pageConnexion || page === pageInscription) && Session.connecte) {
                location.hash = "#/trajets";
                return;
            }
            this.majNav(chemin);
            window.scrollTo({ top: 0, behavior: "instant" });
            // On remplace le contenu par un nouvel élément pour repartir sans écouteurs d'événements
            const conteneur = document.createElement("div");
            racine.replaceChildren(conteneur);
            try {
                const r = await page(conteneur, m.slice(1), query);
                if (typeof r === "function") this.nettoyage = r;
            } catch (e) {
                console.error(e);
                conteneur.innerHTML = blocVide("💥", "Erreur d'affichage", e.message);
            }
            return;
        }
        racine.innerHTML = blocVide("🗺️", "Page introuvable", "Cette route n'existe pas (encore).", `<a href="#/" class="btn btn-lime">Accueil</a>`);
    },

    recharger() { this.router(); },

    majNav(chemin = (location.hash.slice(1) || "/").split("?")[0]) {
        const e = Session.etudiant;
        const lien = (href, texte, extra = "") =>
            `<a href="#${href}" class="${chemin === href || (href !== "/" && chemin.startsWith(href + "/")) ? "actif" : ""}" ${extra}>${texte}</a>`;
        $("#nav").innerHTML = e ? `
            ${lien("/trajets", "🔎 Trajets")}
            ${e.estConducteur ? lien("/publier", "➕ Publier") + lien("/mes-trajets", "🚘 Mes trajets") : ""}
            ${lien("/mes-demandes", "🎟️ Réservations")}
            ${lien("/messages", `<span class="icone-nav">💬</span><span class="pastille" id="nb-msg" data-n="0"></span>`, 'title="Messages"')}
            ${lien("/notifications", `<span class="icone-nav" id="cloche">🔔</span><span class="pastille" id="nb-notif" data-n="0"></span>`, 'title="Notifications"')}
            ${lien("/profil", avatar(e.prenom + " " + e.nom, e.id), 'title="Mon profil"')}`
            : `${lien("/trajets", "🔎 Trajets")}${lien("/connexion", "Connexion")}
               <a href="#/inscription" class="btn btn-lime btn-petit">S'inscrire</a>`;
        if (e) this.afficherCompteurs(this.derniersCompteurs);
    },

    afficherCompteurs(c) {
        const n = $("#nb-notif"), m = $("#nb-msg");
        if (n) { n.textContent = c.notifications > 0 ? c.notifications : ""; n.dataset.n = Math.max(0, c.notifications); }
        if (m) { m.textContent = c.messages > 0 ? c.messages : ""; m.dataset.n = Math.max(0, c.messages); }
    },

    /** Actualisation périodique : GET /api/notifications/compteur toutes les 8 secondes. */
    async majCompteurs() {
        if (!Session.connecte) return;
        try {
            const c = await API.compteur();
            const avant = this.derniersCompteurs;
            if (avant.notifications >= 0 && c.notifications > avant.notifications) {
                const cloche = $("#cloche");
                if (cloche) { cloche.classList.remove("secoue"); void cloche.offsetWidth; cloche.classList.add("secoue"); }
                try {
                    const [derniere] = await API.notifications(true);
                    if (derniere && !location.hash.startsWith("#/messages")) {
                        toast("info", derniere.titre, derniere.contenu, () => location.hash = lienNotif(derniere));
                        if (derniere.type === "DEMANDE_ACCEPTEE") confettis(40);
                    }
                } catch (e) { }
            }
            this.derniersCompteurs = c;
            this.afficherCompteurs(c);
        } catch (e) { /* serveur momentanément indisponible : on réessaiera */ }
    },

    async deconnecter() {
        try { await API.deconnexion(); } catch (e) { }
        Session.effacer();
        this.derniersCompteurs = { notifications: -1, messages: -1 };
        this.majNav();
        toast("info", "À bientôt 👋");
        location.hash = "#/";
    },

    demarrer() {
        $("#burger").addEventListener("click", () => $("#nav").classList.toggle("ouvert"));
        window.addEventListener("hashchange", () => this.router());
        this.router();
        this.majCompteurs();
        this.minuterie = setInterval(() => this.majCompteurs(), 8000);
    }
};

App.demarrer();
