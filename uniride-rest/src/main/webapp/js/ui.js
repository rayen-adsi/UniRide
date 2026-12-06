/* =====================================================================
   ui.js — petits outils d'interface réutilisables
   (échappement HTML, formatage des dates, toasts, modale, confettis,
    gabarits HTML des cartes trajet...)
   ===================================================================== */

const $ = (sel, racine = document) => racine.querySelector(sel);
const $$ = (sel, racine = document) => [...racine.querySelectorAll(sel)];

/** Échappe le texte venant du serveur avant de l'insérer en HTML (protection XSS). */
function esc(v) {
    return String(v ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

/* ---------- Dates ---------- */
function dateCourte(iso) {               // "2026-12-04" -> "jeu. 4 déc."
    if (!iso) return "";
    const d = new Date(iso + "T00:00:00");
    const auj = new Date(); auj.setHours(0, 0, 0, 0);
    const diff = Math.round((d - auj) / 86400000);
    if (diff === 0) return "Aujourd'hui";
    if (diff === 1) return "Demain";
    return d.toLocaleDateString("fr-FR", { weekday: "short", day: "numeric", month: "short" });
}
function dateLongue(iso) {
    return new Date(iso + "T00:00:00").toLocaleDateString("fr-FR", { weekday: "long", day: "numeric", month: "long" });
}
function ilYa(isoDateTime) {             // "2026-12-03T10:00" -> "il y a 2 h"
    if (!isoDateTime) return "";
    const s = Math.floor((Date.now() - new Date(isoDateTime)) / 1000);
    if (s < 60) return "à l'instant";
    if (s < 3600) return `il y a ${Math.floor(s / 60)} min`;
    if (s < 86400) return `il y a ${Math.floor(s / 3600)} h`;
    if (s < 604800) return `il y a ${Math.floor(s / 86400)} j`;
    return new Date(isoDateTime).toLocaleDateString("fr-FR", { day: "numeric", month: "short" });
}
function heureDe(isoDateTime) {
    return new Date(isoDateTime).toLocaleTimeString("fr-FR", { hour: "2-digit", minute: "2-digit" });
}
function aujourdhui() {
    const d = new Date(); d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
    return d.toISOString().slice(0, 10);
}
function prixTexte(p) {
    return p == null ? "Libre" : (Number.isInteger(p) ? p : p.toFixed(1)) + " DT";
}

/* ---------- Avatars colorés (initiales) ---------- */
const COULEURS_AVATAR = ["#d4ff3f", "#ff8fd1", "#4cc9f0", "#ffb627", "#b7a6ff", "#7ef0b5", "#ff9f87"];
function avatar(nom, id, classe = "") {
    const initiales = String(nom || "?").split(" ").filter(Boolean).slice(0, 2).map(m => m[0].toUpperCase()).join("");
    const couleur = COULEURS_AVATAR[(id || 0) % COULEURS_AVATAR.length];
    return `<span class="avatar ${classe}" style="background:${couleur}">${esc(initiales)}</span>`;
}

/* ---------- Statuts ---------- */
const LIBELLES = {
    EN_ATTENTE: "⏳ En attente", ACCEPTEE: "✅ Acceptée", REFUSEE: "❌ Refusée", ANNULEE: "🚫 Annulée",
    ACTIF: "🟢 Actif", ANNULE: "🚫 Annulé", TERMINE: "🏁 Terminé"
};
function puceStatut(statut) {
    return `<span class="puce statut-${statut}">${LIBELLES[statut] || statut}</span>`;
}

/* ---------- Toasts ---------- */
function toast(type, titre, message = "", action) {
    const icones = { succes: "🎉", erreur: "😬", info: "🔔" };
    const el = document.createElement("div");
    el.className = "toast " + type;
    el.innerHTML = `<span class="t-icone">${icones[type] || "💬"}</span>
        <div><div class="t-titre">${esc(titre)}</div>${message ? `<div>${esc(message)}</div>` : ""}</div>`;
    const fermer = () => { el.classList.add("sortie"); setTimeout(() => el.remove(), 350); };
    el.addEventListener("click", () => { if (action) action(); fermer(); });
    $("#toasts").appendChild(el);
    setTimeout(fermer, type === "erreur" ? 6000 : 4200);
}
function toastErreur(e) {
    toast("erreur", e.status ? `Erreur ${e.status}` : "Oups", e.message);
}

/* ---------- Modale de confirmation ---------- */
function confirmer(titre, texte, libelleOk = "Confirmer", classeOk = "btn-coral") {
    return new Promise(resolve => {
        const racine = $("#modal-root");
        racine.innerHTML = `<div class="modal-fond"><div class="modal carte">
            <h3>${esc(titre)}</h3><p class="sous-titre" style="margin:.8rem 0 1.4rem">${esc(texte)}</p>
            <div class="ligne" style="justify-content:flex-end">
              <button class="btn" data-r="non">Annuler</button>
              <button class="btn ${classeOk}" data-r="oui">${esc(libelleOk)}</button>
            </div></div></div>`;
        const fermer = (r) => { racine.innerHTML = ""; resolve(r); };
        racine.querySelector(".modal-fond").addEventListener("click", e => {
            if (e.target.classList.contains("modal-fond")) fermer(false);
            if (e.target.dataset.r) fermer(e.target.dataset.r === "oui");
        });
    });
}

/* ---------- Bouton en cours de chargement ---------- */
async function avecChargement(bouton, travail) {
    const html = bouton.innerHTML;
    bouton.disabled = true;
    bouton.innerHTML = `<span class="spin"></span> Patiente…`;
    try { return await travail(); }
    finally { bouton.disabled = false; bouton.innerHTML = html; }
}

/* ---------- Confettis ---------- */
function confettis(n = 70) {
    const couleurs = ["#d4ff3f", "#6d4aff", "#ff6a4d", "#4cc9f0", "#ff8fd1", "#ffb627"];
    for (let i = 0; i < n; i++) {
        const c = document.createElement("span");
        c.className = "confetti";
        c.style.left = Math.random() * 100 + "vw";
        c.style.background = couleurs[i % couleurs.length];
        c.style.animationDuration = 1.8 + Math.random() * 1.8 + "s";
        c.style.animationDelay = Math.random() * .4 + "s";
        c.style.borderRadius = Math.random() > .5 ? "50%" : "2px";
        document.body.appendChild(c);
        setTimeout(() => c.remove(), 4200);
    }
}

/* ---------- Gabarits HTML ---------- */
function sieges(total, dispo) {
    let h = "";
    for (let i = 0; i < total; i++) h += `<span class="siege ${i < total - dispo ? "pris" : ""}"></span>`;
    return `<span class="sieges" title="${dispo} place(s) libre(s) sur ${total}">${h}</span>`;
}

function itineraire(t) {
    return `<div class="itineraire">
        <div class="points"><span class="point"></span><span class="trait"></span><span class="point arrivee"></span></div>
        <div class="villes">
          <div><div class="ville-nom">${esc(t.villeDepart)}</div>${t.pointRdv ? `<div class="ville-rdv">📍 ${esc(t.pointRdv)}</div>` : ""}</div>
          <div><div class="ville-nom">${esc(t.destination)}</div>${t.distanceKm ? `<div class="ville-rdv">≈ ${t.distanceKm} km</div>` : ""}</div>
        </div></div>`;
}

function carteTrajet(t, index = 0) {
    return `<article class="carte cliquable trajet-carte apparait" style="animation-delay:${index * 70}ms" data-lien="#/trajet/${t.id}">
        <div class="trajet-haut">
            <div class="date-bloc"><span class="jour">${esc(dateCourte(t.dateDepart))}</span><span class="heure">${esc(t.heureDepart)}</span>
              ${t.entreEtudiantes ? `<span class="puce rose" style="margin-top:.4rem;align-self:flex-start">💜 Entre étudiantes</span>` : ""}</div>
            <span class="prix-bulle ${t.prix == null ? "libre" : ""}">${prixTexte(t.prix)}${t.prix != null ? "<small>/place</small>" : ""}</span>
        </div>
        ${itineraire(t)}
        <div class="trajet-bas">
            <div class="conducteur">${avatar(t.conducteurNom, t.conducteurId)}
              <div style="min-width:0"><div class="nom">${esc(t.conducteurNom)}</div><div class="verifie">✔ ${esc(t.conducteurEtablissement)} vérifié</div></div>
            </div>
            ${sieges(t.placesTotal, t.placesDisponibles)}
        </div>
    </article>`;
}

function squelettes(n = 3) {
    return `<div class="grille">${Array.from({ length: n }, () => `<div class="squelette"></div>`).join("")}</div>`;
}

function blocVide(emoji, titre, texte, cta = "") {
    return `<div class="carte vide"><span class="emoji">${emoji}</span><h3>${esc(titre)}</h3>
            <p class="sous-titre" style="margin:.4rem 0 1.2rem">${esc(texte)}</p>${cta}</div>`;
}

/* ---------- Villes (référentiel SOAP, gardé en mémoire) ---------- */
let _villes = null;
async function villes() {
    if (!_villes) {
        try { _villes = await API.villes(); } catch (e) { _villes = []; toast("erreur", "Villes indisponibles", e.message); }
    }
    return _villes;
}
function optionsVilles(liste, choisie = "", placeholder = "Choisir…") {
    return `<option value="">${placeholder}</option>` +
        liste.map(v => `<option ${v.nom === choisie ? "selected" : ""}>${esc(v.nom)}</option>`).join("");
}

/* Rend les cartes "data-lien" cliquables */
function activerLiens(racine) {
    $$("[data-lien]", racine).forEach(el => el.addEventListener("click", (e) => {
        if (e.target.closest("button, a, input, select, textarea")) return;
        location.hash = el.dataset.lien;
    }));
}
